package com.mcmovilcare.auth.service;

import com.mcmovilcare.auth.api.AuthDtos.AdminLoginResponse;
import com.mcmovilcare.auth.api.AuthDtos.AccountLoginResponse;
import com.mcmovilcare.auth.api.AuthDtos.ProfileResponse;
import com.mcmovilcare.auth.api.AuthDtos.RecoveryResponse;
import com.mcmovilcare.auth.api.AuthDtos.SessionIdentity;
import com.mcmovilcare.auth.api.AuthDtos.StaffAccountRequest;
import com.mcmovilcare.auth.domain.AccountRole;
import com.mcmovilcare.auth.domain.AccountUser;
import com.mcmovilcare.auth.domain.AccountUserRepository;
import com.mcmovilcare.auth.domain.AdminSession;
import com.mcmovilcare.auth.domain.AdminSessionRepository;
import com.mcmovilcare.auth.domain.AdminUser;
import com.mcmovilcare.auth.domain.AdminUserRepository;
import com.mcmovilcare.auth.domain.PasswordRecoveryToken;
import com.mcmovilcare.auth.domain.PasswordRecoveryTokenRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mail.MailException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class AdminAuthService {
    private static final Logger LOGGER = Logger.getLogger(AdminAuthService.class.getName());
    private static final String RECOVERY_MESSAGE = "Si la cuenta existe, recibirás instrucciones de recuperación.";
    private final AdminUserRepository userRepository;
    private final AccountUserRepository accountRepository;
    private final AdminSessionRepository sessionRepository;
    private final PasswordRecoveryTokenRepository recoveryTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final long sessionDurationHours;
    private final long recoveryDurationMinutes;
    private final boolean exposeRecoveryToken;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final SecureRandom secureRandom = new SecureRandom();

    public AdminAuthService(AdminUserRepository userRepository,
                            AccountUserRepository accountRepository,
                            AdminSessionRepository sessionRepository,
                            PasswordRecoveryTokenRepository recoveryTokenRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.session.expiration-hours}") long sessionDurationHours,
                            @Value("${app.recovery.expiration-minutes:15}") long recoveryDurationMinutes,
                            @Value("${app.recovery.expose-token:true}") boolean exposeRecoveryToken,
                            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.sessionRepository = sessionRepository;
        this.recoveryTokenRepository = recoveryTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionDurationHours = sessionDurationHours;
        this.recoveryDurationMinutes = recoveryDurationMinutes;
        this.exposeRecoveryToken = exposeRecoveryToken;
        this.mailSenderProvider = mailSenderProvider;
    }

    public AdminLoginResponse iniciarSesion(String email, String password) {
        String normalizedEmail = normalizarEmail(email);
        AdminUser admin = userRepository.findById(normalizedEmail)
                .orElseThrow(this::credencialesInvalidas);
        if (!passwordEncoder.matches(password, admin.passwordHash())) {
            throw credencialesInvalidas();
        }
        String token = crearSesion(admin.email(), admin.fullName(), AccountRole.ADMINISTRADOR);
        return new AdminLoginResponse(token, admin.email());
    }

    public AccountLoginResponse iniciarSesionCuenta(String email, String password) {
        String normalizedEmail = normalizarEmail(email);
        AdminUser admin = userRepository.findById(normalizedEmail).orElse(null);
        if (admin != null && passwordEncoder.matches(password, admin.passwordHash())) {
            String token = crearSesion(admin.email(), admin.fullName(), AccountRole.ADMINISTRADOR);
            return new AccountLoginResponse(token, admin.email(), admin.fullName(), AccountRole.ADMINISTRADOR.name());
        }

        AccountUser user = accountRepository.findById(normalizedEmail)
                .orElseThrow(this::credencialesInvalidas);
        if (!passwordEncoder.matches(password, user.passwordHash())) {
            throw credencialesInvalidas();
        }
        String token = crearSesion(user.email(), user.fullName(), user.role());
        return new AccountLoginResponse(token, user.email(), user.fullName(), user.role().name());
    }

    public void registrarCliente(String fullName, String email, String password) {
        String normalizedEmail = normalizarEmail(email);
        if (fullName == null || fullName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (userRepository.existsById(normalizedEmail) || accountRepository.existsById(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        accountRepository.save(new AccountUser(normalizedEmail, fullName.trim(),
                passwordEncoder.encode(password), AccountRole.CLIENTE));
    }

    public ProfileResponse consultarPerfil(String token) {
        SessionIdentity identity = obtenerIdentidad(token);
        return new ProfileResponse(identity.email(), identity.fullName(), identity.role());
    }

    public ProfileResponse actualizarPerfil(String token, String fullName) {
        SessionIdentity identity = obtenerIdentidad(token);
        if (fullName == null || fullName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        String normalizedName = fullName.trim();
        AccountUser account = accountRepository.findById(identity.email()).orElse(null);
        if (account != null) {
            account.setFullName(normalizedName);
            accountRepository.save(account);
        } else {
            AdminUser admin = userRepository.findById(identity.email()).orElseThrow(this::sesionInvalida);
            admin.setFullName(normalizedName);
            userRepository.save(admin);
        }
        return new ProfileResponse(identity.email(), normalizedName, identity.role());
    }

    public void crearCuentaPersonal(String token, StaffAccountRequest request) {
        SessionIdentity identity = obtenerIdentidad(token);
        if (!AccountRole.ADMINISTRADOR.name().equals(identity.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo administración puede crear cuentas de personal");
        }
        AccountRole role;
        try {
            role = AccountRole.valueOf(request.role().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol de personal no válido");
        }
        if (role != AccountRole.RECEPCIONISTA && role != AccountRole.TECNICO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se pueden crear cuentas de recepción o técnico");
        }
        String email = normalizarEmail(request.email());
        if (userRepository.existsById(email) || accountRepository.existsById(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        accountRepository.save(new AccountUser(email, request.fullName().trim(),
                passwordEncoder.encode(request.password()), role));
    }

    public RecoveryResponse solicitarRecuperacion(String email) {
        String normalizedEmail = normalizarEmail(email);
        AdminUser admin = userRepository.findById(normalizedEmail).orElse(null);
        AccountUser account = accountRepository.findById(normalizedEmail).orElse(null);
        if (admin == null && account == null) {
            return new RecoveryResponse(RECOVERY_MESSAGE, null);
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String recoveryCode = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        recoveryTokenRepository.deleteByEmail(normalizedEmail);
        recoveryTokenRepository.save(new PasswordRecoveryToken(hash(recoveryCode), normalizedEmail,
                Instant.now().plus(Duration.ofMinutes(recoveryDurationMinutes))));
        enviarCodigoRecuperacion(normalizedEmail, recoveryCode);
        return new RecoveryResponse(RECOVERY_MESSAGE, exposeRecoveryToken ? recoveryCode : null);
    }

    @Transactional
    public void confirmarRecuperacion(String email, String recoveryCode, String newPassword) {
        String normalizedEmail = normalizarEmail(email);
        String tokenHash = hash(recoveryCode == null ? "" : recoveryCode);
        PasswordRecoveryToken challenge = recoveryTokenRepository.findById(tokenHash)
                .orElseThrow(this::recoveryInvalida);
        if (!challenge.email().equals(normalizedEmail) || !challenge.expiresAt().isAfter(Instant.now())) {
            recoveryTokenRepository.deleteById(tokenHash);
            throw recoveryInvalida();
        }

        AccountUser account = accountRepository.findById(normalizedEmail).orElse(null);
        if (account != null) {
            account.setPasswordHash(passwordEncoder.encode(newPassword));
            accountRepository.save(account);
        } else {
            AdminUser admin = userRepository.findById(normalizedEmail).orElseThrow(this::recoveryInvalida);
            admin.setPasswordHash(passwordEncoder.encode(newPassword));
            userRepository.save(admin);
        }
        recoveryTokenRepository.deleteByEmail(normalizedEmail);
        sessionRepository.deleteByEmail(normalizedEmail);
    }

    public SessionIdentity obtenerIdentidad(String token) {
        if (token == null || token.isBlank()) {
            throw sesionInvalida();
        }
        String hashedToken = hash(token);
        AdminSession session = sessionRepository.findById(hashedToken)
                .or(() -> sessionRepository.findById(token))
                .orElseThrow(this::sesionInvalida);
        if (!session.expiresAt().isAfter(Instant.now())) {
            sessionRepository.deleteById(hashedToken);
            sessionRepository.deleteById(token);
            throw sesionInvalida();
        }
        AccountUser account = accountRepository.findById(session.email()).orElse(null);
        AdminUser admin = account == null ? userRepository.findById(session.email()).orElse(null) : null;
        String name = account != null ? account.fullName() : admin != null ? admin.fullName() : session.email();
        return new SessionIdentity(session.email(), name, session.role().name());
    }

    public void validarToken(String token) {
        obtenerIdentidad(token);
    }

    public void cerrarSesion(String token) {
        if (token != null && !token.isBlank()) {
            sessionRepository.deleteById(hash(token));
            sessionRepository.deleteById(token);
        }
    }

    private String crearSesion(String email, String fullName, AccountRole role) {
        String token = UUID.randomUUID().toString();
        sessionRepository.save(new AdminSession(hash(token), email,
                Instant.now().plus(Duration.ofHours(sessionDurationHours)), role));
        return token;
    }

    private void enviarCodigoRecuperacion(String email, String recoveryCode) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Recuperación de cuenta MCmovil Care");
            message.setText("Tu código de recuperación expira en " + recoveryDurationMinutes
                    + " minutos. Código: " + recoveryCode);
            mailSender.send(message);
        } catch (MailException exception) {
            LOGGER.log(Level.WARNING, "No se pudo enviar el mensaje de recuperación", exception);
        }
    }

    private ResponseStatusException recoveryInvalida() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de recuperación inválido o vencido");
    }

    private static String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no está disponible", exception);
        }
    }

    private ResponseStatusException credencialesInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Credenciales de administrador incorrectas");
    }

    private ResponseStatusException sesionInvalida() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión de administrador no válida");
    }

    private static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}