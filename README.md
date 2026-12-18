# MCmovil Care

Aplicación móvil de servicio técnico para ingresar solicitudes de reparación, consultar y corregir el problema reportado, y gestionar las órdenes desde un perfil administrativo. El proyecto está alineado con el EFT como solución a la necesidad de trazabilidad y atención de equipos tecnológicos.

## Integrantes

- Anthony Alexander Romero Bracamonte (único integrante; desarrollo y documentación del proyecto).

## Funcionalidades

- Registro de solicitudes de diagnóstico desde Android con Kotlin y Jetpack Compose.
- Persistencia remota de órdenes en un microservicio Spring Boot con su propia base H2; Room mantiene una copia local de las solicitudes consultadas.
- Cuentas con registro de clientes, login, recuperación de contraseña de un solo uso y edición de perfil; las contraseñas usan BCrypt y las sesiones se almacenan como hashes.
- Cuatro roles con privilegios distintos: cliente (sus propias solicitudes), recepción (lectura), técnico (lectura y cambio de estado) y administrador (gestión completa y creación de personal).
- Consulta y edición de problemas protegidas por sesión y propiedad de la cuenta; no se usa el correo proporcionado por el cliente como autenticación.
- El administrador puede listar, cambiar estados y eliminar solicitudes; el panel solo muestra acciones permitidas al rol activo.
- Consumo Retrofit del catálogo externo de teléfonos desde DummyJSON, con miniaturas, precios de referencia y reintento ante fallos; las demás funciones siguen disponibles aunque la API externa no responda.
- Interfaz Jetpack Compose con paleta de marca estable en temas claro/oscuro, navegación clara y mensajes de estado; el inicio de sesión permite validar el correo y mostrar/ocultar la contraseña.
- Pruebas unitarias Android para validación, `UsuarioViewModel`, repositorio, contratos y mapeo, con umbral JaCoCo del 80% en la lógica de negocio móvil; backend también exige 80% en sus servicios principales.
- Configuración Gradle para generar un APK release firmado usando variables de entorno y un almacén de claves local.

## Arquitectura

- `app/`: cliente Android Kotlin/Compose, Retrofit, Room y navegación.
- `backend/`: microservicio Spring Boot REST para solicitudes, con JPA y base H2 exclusiva de tickets.
- `auth-service/`: microservicio Spring Boot para cuentas, autenticación, roles y recuperación, con JPA y base H2 exclusiva de identidad.
- Los servicios no comparten tablas ni base de datos; el backend de tickets consulta al servicio de autenticación para autorizar el panel.
- Contexto EFT: recepción de equipos y seguimiento de problemas de hardware/software, manteniendo separados los permisos del administrador y del cliente.

## APIs y endpoints

Microservicio propio (base URL Android por defecto: `http://10.0.2.2:8080/`):

| Método | Endpoint | Acceso | Propósito |
|---|---|---|---|
| `POST` | `/api/auth/accounts` | Público | Registrar cuenta de cliente (no acepta roles privilegiados) |
| `POST` | `/api/auth/login` | Público | Iniciar sesión para cualquiera de los cuatro roles |
| `POST` | `/api/auth/recovery` | Público | Solicitar código de recuperación (respuesta no revela si existe el correo) |
| `POST` | `/api/auth/recovery/confirm` | Público | Restablecer contraseña con código válido de un solo uso |
| `GET`, `PATCH` | `/api/auth/profile` | Sesión válida | Consultar/actualizar nombre de perfil |
| `POST` | `/api/admin/accounts` | Administrador | Crear cuenta de recepción o técnico |
| `POST` | `/api/tickets` | Cliente autenticado | Registrar solicitud bajo la identidad de la sesión |
| `GET` | `/api/tickets/{id}` | Cliente propietario | Consultar su solicitud mediante ID y Bearer token |
| `PUT` | `/api/tickets/{id}` | Cliente propietario | Modificar solo la descripción del problema |
| `POST` | `/api/auth/admin/logout` | Sesión válida | Invalidar token de sesión |
| `GET` | `/api/admin/tickets` | Recepción, técnico o administrador | Listar órdenes |
| `PATCH` | `/api/admin/tickets/{id}/status` | Técnico o administrador | Cambiar estado |
| `DELETE` | `/api/admin/tickets/{id}` | Administrador | Eliminar solicitud |

El servicio de autenticación también expone `GET /internal/sessions/current` y `POST /internal/sessions/validate` para el backend; no son endpoints para la app. Cada endpoint de cuenta/ticket protegido requiere `Authorization: Bearer <token>`.

En modo local, la recuperación puede incluir el código en la respuesta para facilitar la demostración. Para producción configura SMTP y `RECOVERY_EXPOSE_TOKEN=false`; en ese modo la app no revela el código en pantalla.

El microservicio de tickets usa H2 persistente en `backend/data/`; autenticación guarda usuarios, roles, sesiones y códigos de recuperación hasheados en `auth-service/data/`. Los códigos vencen en 15 minutos. El catálogo externo se consume desde `https://dummyjson.com/products/category/smartphones?limit=5`.

## Requisitos y ejecución local

Se requiere Android Studio, Android SDK y JDK 25 para el daemon de Gradle (versión indicada en `gradle/gradle-daemon-jvm.properties`). Los microservicios compilan con Java 17. El servicio de tickets usa el puerto `8080` y el servicio de autenticación `8081`. Configura `ADMIN_EMAIL` y `ADMIN_PASSWORD` solo en el proceso de autenticación.

### Preparar otro computador

1. Instala Android Studio, JDK 25, Android SDK Platform 36 y Android Build Tools 36.0.0. Si Android Studio usa otro JDK, configura JDK 25 como Gradle JDK; el resolver de Gradle también puede descargarlo durante la primera sincronización.
2. Si recibes esta carpeta, descarga/sincroniza todos sus archivos localmente y abre en Android Studio la carpeta raíz que contiene `settings.gradle.kts` y `gradlew.bat` (no abras solo `app/`). También puedes clonar el repositorio y abrir su raíz. Si OneDrive bloquea archivos al compilar, copia el proyecto a una carpeta local fuera de OneDrive antes de ejecutar Gradle.
3. `local.properties` es específico de cada computador y no se incluye en la entrega. Deja que Android Studio detecte el SDK local y lo genere; no copies el archivo de otro computador. Para compilar desde terminal, configura `ANDROID_HOME` o `ANDROID_SDK_ROOT` con la ruta del SDK.
4. Comprueba el entorno desde PowerShell con `.\gradlew.bat 'check'`.

La primera sincronización y compilación requieren internet para descargar Gradle, el JDK 25 si no está instalado y las dependencias. La app móvil funciona en un emulador Android; para usarla en un teléfono físico configura la IP LAN del computador como `apiBaseUrl` y permite la conexión en la red local.

El APK de cada compilación release se genera en `app/build/outputs/apk/release/app-release.apk`; verifica su firma antes de entregarlo. Esta carpeta del repositorio no incluye una carpeta `ENTREGA/` con un APK binario. Para ejecutar la aplicación con los microservicios, inicia ambos servicios siguiendo los pasos siguientes y usa un emulador en el mismo computador. En OneDrive, espera a que la carpeta esté descargada localmente antes de abrirla en Android Studio.

```powershell
$env:ADMIN_EMAIL = 'admin@tu-dominio.cl'
$env:ADMIN_PASSWORD = 'DefineUnaClaveLocalSegura'
.\gradlew.bat ':auth-service:bootRun'
```

En otro terminal ejecuta el servicio de tickets, apuntándolo al servicio de autenticación:

```powershell
$env:AUTH_SERVICE_URL = 'http://localhost:8081'
.\gradlew.bat ':backend:bootRun'
```

En un segundo terminal, abre el proyecto en Android Studio y ejecuta la app en un emulador Android. El host `10.0.2.2` apunta desde el emulador al computador donde corre Spring Boot. Para un dispositivo físico, compila con la IP LAN del computador:

```powershell
.\gradlew.bat ':app:installDebug' '-PapiBaseUrl=http://192.168.1.20:8080/'
```

Credenciales de desarrollo por defecto: `admin@mcmovilcare.local` / `AdminLocal2026!`. Cámbialas mediante variables de entorno; no uses HTTP ni estas credenciales en producción. Para recuperación local sin SMTP se muestra un código de demostración en la app (`RECOVERY_EXPOSE_TOKEN=true` por defecto); en producción configura SMTP y `RECOVERY_EXPOSE_TOKEN=false`. La evidencia de foto se conserva localmente con la solicitud; no se envía al servidor.

## Pruebas

```powershell
.\gradlew.bat ':app:testDebugUnitTest'
.\gradlew.bat ':app:jacocoDebugUnitTestReport' ':app:jacocoDebugUnitTestCoverageVerification'
.\gradlew.bat ':backend:check'
.\gradlew.bat ':auth-service:check'
```

`:app:check` incluye pruebas unitarias y exige 80% de cobertura de líneas en `UsuarioViewModel`, los validadores, el repositorio y el mapeo del ticket; el informe está en `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html`. `:backend:check` ejecuta las pruebas del servicio de tickets y falla si la cobertura de líneas de `TicketService` o su cliente de autenticación queda bajo 80%. `:auth-service:check` verifica el servicio de identidad y exige 80% de cobertura en `AdminAuthService`. Informes backend: `backend/build/reports/jacoco/test/html/index.html` y `auth-service/build/reports/jacoco/test/html/index.html`.

## APK release firmado

La llave de firma es privada: se mantiene local y está excluida de Git. No subas el `.jks`, las contraseñas ni `local.properties` al repositorio público. El almacén usado para la versión firmada más reciente es `app/signing/mcmovilcare-entrega-nueva.jks`, con alias `mcmovilcare-entrega-nueva`; conserva ese archivo y sus contraseñas para firmar futuras actualizaciones. En otro computador, transfiere ese `.jks` por un canal privado, o crea una llave nueva con nombre distinto (nunca sobrescribas una llave que no puedas recuperar). Exporta los datos al entorno antes de compilar:

```powershell
$keystore = 'app\signing\mcmovilcare-entrega-nueva.jks'
if (-not (Test-Path $keystore)) { throw 'No se encontró el almacén privado. Cópialo de forma segura o crea uno nuevo con otro nombre.' }
$env:RELEASE_KEYSTORE = (Resolve-Path $keystore).Path
$env:RELEASE_KEY_ALIAS = 'mcmovilcare-entrega-nueva'
$storeSecure = Read-Host 'Contraseña del almacén' -AsSecureString
$storeCredential = New-Object System.Net.NetworkCredential('', $storeSecure)
$env:RELEASE_STORE_PASSWORD = $storeCredential.Password
$keySecure = Read-Host 'Contraseña de la llave' -AsSecureString
$keyCredential = New-Object System.Net.NetworkCredential('', $keySecure)
$env:RELEASE_KEY_PASSWORD = $keyCredential.Password
.\gradlew.bat ':app:assembleRelease'
$releaseExitCode = $LASTEXITCODE
'RELEASE_KEYSTORE','RELEASE_KEY_ALIAS','RELEASE_STORE_PASSWORD','RELEASE_KEY_PASSWORD' |
    ForEach-Object { Remove-Item "Env:$_" -ErrorAction SilentlyContinue }
Remove-Variable storeSecure, storeCredential, keySecure, keyCredential -ErrorAction SilentlyContinue
if ($releaseExitCode -ne 0) { throw 'Falló la compilación del APK release.' }
```

El artefacto se genera en `app/build/outputs/apk/release/app-release.apk`. Conserva de forma segura una copia de respaldo de la llave: no es posible volver a firmar actualizaciones con una llave perdida. La configuración Gradle lee las variables anteriores y no contiene secretos. Para cambiar el endpoint del backend al crear el release, agrega `-PapiBaseUrl=https://<servidor>/`.

Android Gradle Plugin detiene el empaquetado release si falta la configuración de firma, evitando tratar un APK sin firmar como listo para entrega. Después de compilar, verifica la firma desde PowerShell con `apksigner verify --verbose --print-certs 'app\build\outputs\apk\release\app-release.apk'` (la herramienta está en `Android\Sdk\build-tools\36.0.0`). El APK y el almacén local están excluidos de Git: entrega el APK como artefacto y la llave por el canal privado que indique el docente; no publiques la llave privada en un repositorio público.

## Entrega colaborativa

El código fuente y los commits técnicos se publican en [GitHub](https://github.com/KrosTrag/AppMCMovilCare_GrupoRomero). Este trabajo fue realizado individualmente por Anthony Alexander Romero Bracamonte; no se atribuyen aportes a otras personas. La pauta menciona trabajo en parejas: el desarrollo individual no equivale a ese requisito y debe ser autorizado/confirmado por el docente; no se inventa una pareja. En Trello, las tareas reales se asignan al único integrante. `docs/PLANIFICACION_TRELLO.md` es una guía y no sustituye el tablero ni su evidencia.

Consulta [la declaración de trabajo individual](docs/TRABAJO_INDIVIDUAL.md) para el alcance y las responsabilidades asumidas.

## Documentación

- [Documentación técnica](docs/TECNICA.md): diseño, API, decisiones de seguridad y proceso de publicación.
- [Evidencias](docs/EVIDENCIAS.md): resultados de pruebas, cobertura y capturas disponibles.
- [Guía de estudio y defensa](docs/GUIA_ESTUDIO_DEFENSA.md): material para preparar la presentación.