# Documentación técnica — MCmovil Care

## Propósito y contexto EFT

MCmovil Care representa un servicio técnico de equipos TI: el cliente registra el equipo y sus síntomas; el personal autorizado administra el diagnóstico y el estado. El objetivo del EFT es demostrar una aplicación funcional que integra frontend Android, persistencia, microservicios, API externa y pruebas automatizadas.

## Componentes

### Android

- `MainActivity` configura rutas para inicio, registro, edición de solicitud, acceso de cuentas, perfil y panel.
- `UsuarioViewModel` valida formularios, coordina operaciones de red y sincroniza los resultados recibidos con Room.
- `TicketRepository` y `TicketApiService` encapsulan Retrofit para el backend; las llamadas protegidas envían el Bearer token de la sesión. `ExternalCatalogApi` consume DummyJSON por separado.
- El acceso incluye registro cliente, inicio de sesión, recuperación de contraseña y perfil; las pantallas de ticket requieren sesión de cliente.
- La pantalla principal prioriza registro y seguimiento, muestra tarjetas del catálogo y ofrece reintento; el panel oculta controles según rol.
- El tema Material 3 usa una paleta propia en modo claro y oscuro para conservar colores y contraste de marca independientemente de los colores dinámicos del dispositivo.
- `OrdenTrabajoEntity`/`OrdenDao` conservan localmente solicitudes consultadas/registradas, y no reemplazan a H2 como fuente remota.

### Spring Boot

- `backend/` ejecuta el microservicio de tickets en el puerto `8080`. `TicketController` exige rol `CLIENTE`, obtiene nombre/correo desde la sesión autenticada y verifica propiedad; `AdminTicketController` exige el rol apropiado en cada operación.
- `TicketService`: genera ID, verifica el correo de la identidad autenticada, valida transiciones de estado y delega persistencia en JPA.
- La base H2 exclusiva de tickets se guarda en `backend/data/tickets`; no almacena credenciales ni sesiones administrativas.
- `auth-service/` ejecuta el microservicio de identidad en el puerto `8081`. Gestiona cuentas, login, perfil, recuperación, roles y sesiones; `/internal/sessions/current` devuelve identidad/rol al backend.
- La base H2 exclusiva de identidad se guarda en `auth-service/data/authentication` y contiene usuarios, sesiones hasheadas y hashes de códigos de recuperación. Las contraseñas usan BCrypt; las sesiones expiran según `ADMIN_SESSION_HOURS`.
- El backend es la fachada Android para `/api/auth/*`, `/api/admin/accounts` y los tickets; reenvía operaciones de identidad a `AUTH_SERVICE_URL`.

## Contratos de datos y permisos

- El registro público siempre asigna `CLIENTE`; solo un administrador autenticado puede crear `RECEPCIONISTA` o `TECNICO`. El único administrador inicial se carga por variables de entorno.
- `CLIENTE` puede crear, consultar y cambiar el diagnóstico de sus propias solicitudes; `RECEPCIONISTA` puede listar; `TECNICO` puede listar y cambiar estados; `ADMINISTRADOR` puede listar, cambiar estados, eliminar y crear personal.
- La propiedad se deriva del usuario asociado al Bearer token, nunca de un correo elegido en la petición. Todas las rutas de tickets protegidas verifican el token con el microservicio de identidad.
- La creación requiere nombre, correo válido, modelo, número de serie y descripción no vacía; el backend toma nombre y correo de la sesión.
- La recuperación genera tokens aleatorios de un solo uso, almacena solo el hash, expira en 15 minutos y revoca sesiones anteriores al cambiar la contraseña. Si se configura SMTP, envía el código; en modo local de demostración puede devolverlo para completar el flujo.
- La foto tomada con cámara se guarda en almacenamiento local y queda asociada al registro en Room; no se carga al backend.
- Estados permitidos: `Ingresado`, `En Diagnóstico`, `Esperando Autorización`, `Reparado` y `Entregado`.
- Las respuestas de error usan estados HTTP: `400` entrada inválida, `401` sesión inválida, `403` rol no permitido/solicitud ajena y `404` solicitud inexistente.

## Pruebas y cobertura

Las pruebas Android cubren validación, creación autenticada, edición, cuenta, recuperación, perfil, panel y catálogo. El repositorio/DAO se inyectan en `UsuarioViewModel`; `:app:check` impone 80% de cobertura de líneas en la lógica seleccionada. Las pruebas backend verifican creación, propiedad, roles, estado y eliminación; las de identidad cubren registro seguro, roles, perfil, recuperación de un solo uso, vencimiento y sesiones. `:backend:check` y `:auth-service:check` mantienen el mínimo de 80% en sus servicios principales.

## Configuración de despliegue

- Android usa `apiBaseUrl` Gradle property; por defecto `http://10.0.2.2:8080/` para emulador.
- En un computador nuevo se requiere JDK 25 para el daemon de Gradle (o permitir que el resolver de Gradle lo descargue), Android SDK Platform 36 y Build Tools 36.0.0. Los microservicios usan Java 17. `local.properties` contiene la ruta local del SDK, se excluye de Git y debe generarse en cada equipo.
- Tickets acepta `PORT` y `AUTH_SERVICE_URL`; identidad acepta `AUTH_PORT`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_SESSION_HOURS`, SMTP (`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`) y `RECOVERY_EXPOSE_TOKEN`. En despliegues reales configura SMTP y `RECOVERY_EXPOSE_TOKEN=false`.
- Ejecuta `:auth-service:bootRun` y `:backend:bootRun` en terminales separados; para la app en un emulador Android, configura `AUTH_SERVICE_URL=http://localhost:8081` en el proceso backend.
- Las bases son ficheros separados y están excluidas de Git; H2 Console está deshabilitada. Android Gradle Plugin requiere configuración de firma para generar el APK release; verifica el archivo con `apksigner`. En producción usa HTTPS, secretos privados, límites de intentos y restringe por red el endpoint interno.
- El proyecto fue realizado solo por Anthony Alexander Romero Bracamonte, según lo informado. La pauta que exige parejas queda pendiente de autorización/aclaración docente; no se inventa un segundo integrante ni commits. El tablero Trello debe reflejar las tareas reales asignadas a Anthony.

## Generación y verificación del APK release

La variante `release` se firma con un almacén privado indicado por `RELEASE_KEYSTORE`, `RELEASE_KEY_ALIAS`, `RELEASE_STORE_PASSWORD` y `RELEASE_KEY_PASSWORD`. Gradle lee esos valores del entorno; no se guardan en el código, `gradle.properties`, capturas ni Git. Desde PowerShell en la raíz del proyecto, define la ruta y el alias, solicita las dos contraseñas con `Read-Host -AsSecureString` y ejecuta:

```powershell
.\gradlew.bat ':app:assembleRelease'
```

El artefacto queda en `app/build/outputs/apk/release/app-release.apk`. Verifica exactamente ese archivo con `apksigner verify --verbose --print-certs`; un resultado válido incluye `Verifies` y al menos un esquema de firma marcado `true` (por ejemplo, v2). La prueba de firma confirma integridad/autenticidad del archivo, no que sea el APK compilado desde el último código: conserva la fecha del archivo y genera/verifica el release después de los cambios finales. Entrega el APK por el medio solicitado y protege el `.jks` y sus contraseñas.