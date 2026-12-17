# Guía de estudio y defensa — MCmovil Care

**Proyecto:** aplicación móvil para gestionar solicitudes de reparación de equipos tecnológicos.<br>
**Estudiante:** Anthony Alexander Romero Bracamonte.<br>
**Propósito:** entender el código actual, relacionarlo con conceptos de programación y preparar la demostración EFT.

> Esta guía explica el código que existe y propone cómo presentarlo. No afirma que una función se haya probado en un dispositivo si no hay evidencia de esa prueba. La pauta resumida aquí corresponde a la rúbrica compartida en la conversación; los detalles exactos de cada nivel de logro los determina el documento oficial y el profesor.

## 1. Explicación breve del proyecto

MCmovil Care representa un servicio técnico: el cliente crea una cuenta, registra el equipo y describe el problema; puede consultar y corregir el problema de sus propias solicitudes. El personal del servicio técnico consulta las órdenes de acuerdo con su rol, y el administrador tiene permisos de gestión más amplios. La aplicación también muestra un catálogo de teléfonos de una API externa y permite adjuntar una foto de evidencia guardada localmente.

La solución tiene tres componentes principales:

1. **Aplicación Android (`app/`)**: Kotlin, Jetpack Compose, navegación, estado con `StateFlow`, llamadas HTTP con Retrofit y almacenamiento local con Room.
2. **Microservicio de tickets (`backend/`)**: API REST Spring Boot que valida las solicitudes y persiste órdenes en su propia base H2.
3. **Microservicio de identidad (`auth-service/`)**: Spring Boot para cuentas, inicio de sesión, perfiles, recuperación, roles y sesiones; usa una base H2 separada.

Además, Retrofit consume DummyJSON como API externa. Room es una base local del teléfono; no es un microservicio. La foto de evidencia se conserva en el dispositivo y no se envía al backend.

## 2. Mapa de arquitectura y recorrido de datos

### Registro de una solicitud

```text
RegistroScreen (Compose)
  → UsuarioViewModel (estado, validación, corrutina)
  → TicketDataSource / TicketRepository
  → TicketApiService (Retrofit, HTTP + JSON + Bearer token)
  → backend: TicketController → AdminAuthService valida sesión/rol
  → TicketService → TicketRepository (Spring Data JPA)
  → H2 de tickets
  ← DTO de respuesta → mapeo a OrdenTrabajoEntity → Room/DAO
  → ResumenScreen muestra resultado
```

El inicio de sesión sigue otra ruta: Android envía las credenciales al backend, `AccountAuthProxyController` las deriva a `auth-service`; este valida la contraseña y crea una sesión. El backend de tickets consulta la identidad/rol de esa sesión para autorizar las operaciones. Los dos microservicios no comparten tablas.

El catálogo es independiente del flujo de tickets:

```text
HomeScreenCompacta → UsuarioViewModel → TicketRepository
  → ExternalCatalogApi (Retrofit) → https://dummyjson.com/
  → estado de catálogo → tarjetas en Compose
```

### Responsabilidad por capa

| Capa | Responsabilidad en este proyecto | Archivos para estudiar |
|---|---|---|
| Interfaz | Dibujar pantallas, recoger acciones y mostrar errores/resultados. No debería hablar directamente con la base de datos. | `ui/screens/`, `ui/components/`, `ui/theme/` |
| Navegación | Define destinos y conecta pantallas. | `MainActivity.kt`, `navigation/Screen.kt` |
| Estado/lógica móvil | Valida entradas, lanza operaciones asíncronas y publica estados observables. | `viewmodel/UsuarioViewModel.kt`, `model/UsuarioUiState.kt` |
| Datos remotos | Define contratos, rutas HTTP, modelos, cliente y conversión entre capas. | `data.remote/` |
| Datos locales | Define tabla, base Room, consultas e inserciones locales. | `data.local/` |
| Controlador REST | Recibe HTTP, valida el contrato y llama al servicio de negocio. | `backend/.../api/`, `auth-service/.../api/` |
| Servicio de dominio | Aplica reglas de negocio y autorización; separa lógica del transporte HTTP. | `backend/.../service/`, `auth-service/.../service/` |
| Persistencia de servidor | Entidades y repositorios JPA para cada H2. | `.../domain/` |

## 3. Conceptos de clase aplicados

Los nombres exactos que cada curso da a las unidades pueden variar. La relación de abajo se basa en los conceptos visibles en la rúbrica y en el código del proyecto.

| Concepto | Qué significa | Ejemplo real en MCmovil Care |
|---|---|---|
| Programación orientada a objetos (POO) | Organizar el programa mediante tipos que agrupan datos y operaciones, y separar responsabilidades. | `Ticket`, `TicketService`, `TicketRepository`, `UsuarioViewModel`. |
| Encapsulamiento | Ocultar detalles mutables y exponer operaciones de forma controlada. | El `ViewModel` mantiene estados privados mutables (`_uiState`) y expone vistas de solo lectura como `uiState`. |
| Abstracción | Programar contra un contrato en vez de depender de una implementación concreta. | `TicketDataSource` es una interfaz; `TicketRepository` la implementa y las pruebas pueden usar un fake. |
| Herencia/tipos sellados | Compartir una base y restringir las variantes conocidas. | `Screen` es una clase sellada con destinos `Home`, `Registro`, `Perfil`, etc. |
| Clases de datos y enums | Modelar datos transferibles y conjuntos finitos de opciones. | `data class` en Kotlin para estados/DTO; `AccountRole` enum en Java para los cuatro roles. |
| MVVM | Separar interfaz (View), estado/lógica de presentación (ViewModel) y datos/modelos. | Pantallas Compose observan `UsuarioViewModel`; el ViewModel usa repositorio y DAO. |
| REST y HTTP | Exponer recursos mediante rutas y verbos estándar, con JSON y códigos de respuesta. | `POST /api/tickets`, `GET /api/tickets/{id}`, `PUT`, `PATCH` y `DELETE`. |
| Persistencia relacional | Guardar datos en tablas y mapear objetos a filas. | Room/SQLite en el teléfono; Spring Data JPA/H2 en cada servicio. |
| Asincronía | No bloquear la interfaz mientras se realiza red o almacenamiento. | Funciones `suspend`, corrutinas en `viewModelScope` y `Flow`/`StateFlow`. |
| Validación y excepciones | Rechazar entradas inválidas y comunicar errores esperables sin cerrar la app. | `TicketFormValidator`, `@Valid`, excepciones HTTP, y manejo de errores de red en el ViewModel. |
| Pruebas | Comprobar comportamiento esperado con casos normales y negativos. | Pruebas unitarias de ViewModel/servicios y pruebas de integración de APIs. |
| Versionado y automatización | Conservar el historial y reproducir compilación/pruebas. | Git/GitHub y Gradle Wrapper (`gradlew.bat`). |

### Kotlin y Android que conviene saber explicar

- `data class`: clase centrada en datos; Kotlin genera utilidades como `copy`, `equals` y `toString`.
- `object`: declara un objeto singleton; se usa, por ejemplo, para `ApiClient` y `TicketFormValidator`.
- `sealed class`: permite representar un conjunto cerrado de destinos de navegación.
- `?` y `?.`: indican que un valor puede ser nulo y permiten tratarlo con seguridad.
- `suspend`: función diseñada para ejecutarse desde una corrutina sin bloquear el hilo de la interfaz.
- `Flow`: flujo de valores asíncronos; Room lo usa para observar las órdenes locales.
- `StateFlow`: estado observable actual; Compose lo colecciona y se redibuja cuando cambia.
- `@Composable`: función de interfaz declarativa. Compose representa la pantalla a partir del estado.
- `rememberLauncherForActivityResult`: conecta una acción del sistema (cámara/selector) con el ciclo de vida de Compose.
- Animaciones: `AnimatedVisibility`, `fadeIn`, `fadeOut`, `slideInVertically` y `animateContentSize` aportan transiciones al adjunto, al resumen y al estado del catálogo.

### Java y Spring Boot que conviene saber explicar

- `@RestController` expone métodos como endpoints HTTP; `@RequestMapping` fija una ruta base.
- `@Service` identifica lógica de negocio que Spring administra.
- `@Entity` representa una tabla; `@Id` marca la clave primaria.
- `@Repository`/`JpaRepository` encapsula operaciones de persistencia.
- La inyección por constructor entrega dependencias administradas por Spring y facilita probar cada clase.
- `@Valid` ejecuta restricciones declaradas en DTO; el controlador transforma la petición y delega la regla al servicio.
- DTO significa objeto de transferencia: representa datos de entrada/salida de API y no es necesariamente la entidad persistida.

## 4. Qué hace cada parte del repositorio

### Raíz y configuración

- `settings.gradle.kts`: incluye los módulos `app`, `backend` y `auth-service`.
- `build.gradle.kts`, `gradle.properties` y `gradle/libs.versions.toml`: plugins, ajustes y versiones de dependencias.
- `gradle/wrapper/` y `gradlew.bat`: permiten invocar la versión fijada de Gradle sin instalarla manualmente.
- `app/build.gradle.kts`: Android, Kotlin, Compose, Retrofit, Room, pruebas, cobertura y configuración de la URL.
- `backend/build.gradle.kts` y `auth-service/build.gradle.kts`: plugins/dependencias Spring Boot, Java y pruebas.
- `local.properties`: ruta específica del Android SDK de un computador; es local y no se debe copiar a la entrega.

### Android (`app/`)

| Archivo/carpeta | Qué hace |
|---|---|
| `MainActivity.kt` | Punto de entrada; crea el tema, `NavController`, `NavHost`, ViewModel y asocia cada ruta a una pantalla. |
| `navigation/Screen.kt` | Declara rutas como objetos de una clase sellada. |
| `viewmodel/UsuarioViewModel.kt` | Coordina registro, catálogo, cuentas, perfil, edición, panel, errores, corrutinas y copia a Room. |
| `model/UsuarioUiState.kt` | Estados inmutables de pantallas: datos de formulario, carga, mensajes, autenticación, perfil y catálogo. |
| `model/TicketFormValidator.kt` | Valida campos locales y devuelve un error por campo más el indicador `esValido`. |
| `data.remote/ApiClient.kt` | Construye clientes Retrofit separados para el backend propio y DummyJSON. |
| `data.remote/TicketApiService.kt` | Define los verbos/rutas del backend y el encabezado Bearer para rutas protegidas. |
| `data.remote/ExternalCatalogApi.kt` | Declara la consulta externa del catálogo de smartphones. |
| `data.remote/RemoteModels.kt` | DTOs Kotlin de peticiones/respuestas y conversión `TicketDto` a entidad local. |
| `data.remote/TicketDataSource.kt` | Contrato de operaciones que usa el ViewModel. |
| `data.remote/TicketRepository.kt` | Implementación concreta del contrato; coordina APIs y transforma solicitudes/resultados. |
| `data.local/OrdenTrabajoEntity.kt` | Fila Room `ordenes_trabajo`; incluye metadatos de orden y URI local opcional de foto. |
| `data.local/OrdenDao.kt` | Consultas/inserciones/actualizaciones; publica `Flow` para observar las órdenes. |
| `data.local/AppDatabase.kt` | Configura la base Room local y su instancia singleton. |
| `ui/screens/HomeScreenCompacta.kt` | Inicio, acceso a flujos principales, catálogo y respuesta ante carga/error. |
| `ui/screens/RegistroScreen.kt` | Formulario, validaciones visibles, permiso y captura con cámara, selector de galería y adjunto local. |
| `ui/screens/ResumenScreen.kt` | Presenta la orden creada y las acciones posteriores. |
| `ui/screens/EditarSolicitudScreen.kt` | Busca la solicitud y permite editar el problema con sesión de cliente. |
| `ui/screens/AdminLoginScreen.kt` | Inicio de sesión, registro/recuperación según el flujo y selección de acceso por cuenta. |
| `ui/screens/AccountProfileScreen.kt` | Muestra/actualiza el perfil y permite cerrar sesión. |
| `ui/screens/AdminDashboardScreen.kt` | Panel de órdenes y acciones visibles según el rol. |
| `ui/screens/ListaSolicitudesScreen.kt` | Pantalla de solicitudes; la ruta administrativa en `MainActivity` actualmente renderiza `AdminDashboardScreen`. |
| `ui/components/ImagenInteligente.kt` | Componente reutilizable para representar imagen, carga o fallo. |
| `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` | Colores, tipografía y tema Material 3. |
| `AndroidManifest.xml` | Declara Internet, permiso/soporte de cámara, actividad y `FileProvider`. |
| `res/xml/file_paths.xml` y reglas de backup | Limita archivos compartibles por URI y configura respaldo/extracción de datos. |

`TicketDataSource` separa las operaciones de red de la lógica del ViewModel; el test sustituye su implementación con un fake para probar escenarios sin servidor real. `Room` conserva una copia local consultable, pero no se debe presentar como sincronización offline completa: las operaciones protegidas requieren los servicios.

### Microservicio de tickets (`backend/`)

| Archivo/carpeta | Qué hace |
|---|---|
| `McmovilCareBackendApplication.java` | Arranque Spring Boot del servicio. |
| `api/TicketController.java` | Crear, consultar y editar problema; obtiene rol/identidad de la sesión y aplica propiedad del cliente. |
| `api/AdminTicketController.java` | Listar órdenes, cambiar estado y eliminar, con roles diferentes por operación. |
| `api/AccountAuthProxyController.java`, `api/AdminAuthController.java` | Fachada de autenticación usada por Android; delega en el servicio de identidad. |
| `api/TicketDtos.java` | DTOs de creación, edición, estado, identidad y respuesta. |
| `domain/Ticket.java` | Entidad JPA de la tabla `tickets`; define campos persistidos y fecha de creación. |
| `domain/TicketRepository.java` | Acceso a datos JPA/H2. |
| `service/TicketService.java` | Reglas: crear ID, validar propiedad, catálogo de estados, guardar/editar/listar/eliminar. |
| `service/AdminAuthService.java` | Cliente interno para validar token/rol consultando `auth-service`. |
| `src/main/resources/application.properties` | Puerto, H2 de tickets y URL del servicio de autenticación. |

### Microservicio de identidad (`auth-service/`)

| Archivo/carpeta | Qué hace |
|---|---|
| `AuthServiceApplication.java` | Arranque Spring Boot. |
| `api/AccountAuthController.java` | Endpoints de registro cliente, login, perfil, recuperación y creación de personal. |
| `api/AdminAuthController.java` | Login/logout administrativo. |
| `api/InternalSessionController.java` | Validación interna de sesión e identidad para el servicio de tickets; no está pensado como API directa de la app. |
| `api/AuthDtos.java` | Contratos HTTP para cuentas, sesiones, recuperación y perfil. |
| `domain/AccountRole.java` | Enum `CLIENTE`, `RECEPCIONISTA`, `TECNICO`, `ADMINISTRADOR`. |
| `domain/AccountUser.java`, `AdminUser.java` | Entidades de usuarios/cuentas. |
| `domain/AdminSession.java` | Sesión persistida con vencimiento y referencia del token protegido. |
| `domain/PasswordRecoveryToken.java` | Registro de recuperación de un solo uso y vencimiento. |
| `domain/*Repository.java` | Interfaces Spring Data JPA para buscar/guardar usuarios, sesiones y tokens. |
| `service/AdminAuthService.java` | Registro/login, BCrypt, sesiones, permisos, perfiles y recuperación. |
| `service/AdminDataInitializer.java` | Inicializa la cuenta administrativa desde configuración/variables de entorno. |
| `src/main/resources/application.properties` | Puerto 8081, H2 independiente, expiraciones y ajustes de correo/recuperación. |

## 5. Funciones, datos y permisos

| Rol | Acciones principales autorizadas en el servidor |
|---|---|
| `CLIENTE` | Crear solicitud, consultar su propia solicitud y editar la descripción de su problema. |
| `RECEPCIONISTA` | Consultar/listar solicitudes. |
| `TECNICO` | Consultar/listar y cambiar estado de solicitudes. |
| `ADMINISTRADOR` | Consultar/listar, cambiar estado, eliminar y crear cuentas de personal. |

La UI puede ocultar botones por rol para orientar al usuario, pero la seguridad real está en backend: cada endpoint protegido valida Bearer token y rol. Para una solicitud de cliente, el backend toma nombre/correo desde la sesión autenticada, no confía en un correo arbitrario del cuerpo. La propiedad se vuelve a verificar al consultar/editar.

### Datos y bases

- `auth-service/data/authentication`: usuarios, roles, sesiones y datos hasheados de recuperación.
- `backend/data/tickets`: órdenes de servicio; no contiene credenciales de usuario.
- Room/SQLite de Android (`mcmovil_care_db`): copia local de órdenes para observarlas y consultarlas en el teléfono.
- Cada microservicio tiene su propia conexión y fichero H2. Las bases se crean/actualizan al arrancar; no son las mismas que Room.
- Las imágenes quedan en almacenamiento privado Android y Room guarda su URI; la API de tickets no recibe el archivo.

### Endpoints principales

| Método | Ruta | Para qué sirve |
|---|---|---|
| `POST` | `/api/auth/accounts` | Registrar cliente; el servicio fuerza rol cliente. |
| `POST` | `/api/auth/login` | Iniciar sesión y recibir token/rol. |
| `POST` | `/api/auth/recovery` | Solicitar recuperación. |
| `POST` | `/api/auth/recovery/confirm` | Cambiar clave con código válido y de un solo uso. |
| `GET`, `PATCH` | `/api/auth/profile` | Consultar/actualizar perfil con Bearer token. |
| `POST` | `/api/admin/accounts` | Administrador crea técnico/recepción. |
| `POST` | `/api/tickets` | Crear orden autenticada. |
| `GET`, `PUT` | `/api/tickets/{id}` | Consultar o editar problema propio. |
| `GET` | `/api/admin/tickets` | Listar para roles de personal autorizados. |
| `PATCH` | `/api/admin/tickets/{id}/status` | Cambiar estado con técnico/administrador. |
| `DELETE` | `/api/admin/tickets/{id}` | Eliminar con administrador. |
| `GET` (externa) | `https://dummyjson.com/products/category/smartphones?limit=5` | Catálogo de referencia. |

`401` normalmente significa que falta/expiró una sesión; `403`, que el rol o propietario no tiene permiso; `404`, que no existe el ID; `400`, que los datos/regla de negocio son inválidos; `201` indica creación exitosa.

## 6. Validaciones, errores y recursos nativos

### Formularios

`TicketFormValidator` es lógica pura: recibe texto y devuelve un `FormValidation` con error individual para nombre, correo, modelo y serie, además de `esValido`. La pantalla muestra ese resultado junto al campo. Antes de guardar también se exige que el problema esté descrito. El servidor repite la validación porque nunca debe confiar solo en una app cliente que podría ser modificada.

### Errores de red y excepciones

El ViewModel ejecuta tareas en corrutinas para no bloquear Compose. Trata `IOException` como problemas de conectividad, interpreta `HttpException` para respuestas HTTP y actualiza el estado de interfaz con mensajes. En catálogo externo, error/carga/productos son estados diferenciados y existe opción de reintentar. Esto evita que un fallo de DummyJSON impida usar las solicitudes.

### Cámara

1. `AndroidManifest.xml` declara `CAMERA`; la pantalla solicita permiso al tocar el botón.
2. Se crea archivo en almacenamiento privado; `FileProvider` genera una URI segura, sin exponer una ruta de archivo pública.
3. `ActivityResultContracts.TakePicture()` entrega éxito/cancelación; se valida que el archivo exista y no esté vacío.
4. Se añade la URI al estado, se muestra la foto y se conserva la referencia local en Room.

La galería es alternativa. Si el criterio exige uso de cámara, la evidencia debe ser una foto tomada con la cámara y visible adjunta; no se debe describir una selección de galería como captura de cámara.

## 7. Pruebas y cómo explicarlas

- **Unitarias Android:** prueban validador, ViewModel y repositorio usando implementaciones fake/mock; no necesitan levantar los servidores reales.
- **Integración backend/auth:** prueban controladores HTTP junto con reglas y persistencia de prueba, incluidos permisos y casos negativos.
- **Instrumentada Android:** corre en dispositivo/emulador; valida aspectos que requieren Android real, no equivale a las unitarias JVM.
- **JaCoCo:** mide qué código cubrieron las pruebas. Un umbral configurado de 80% aplica a clases/lógica seleccionada, no demuestra que 80% de cada archivo o de toda la aplicación esté cubierto.

La última ejecución documentada en `docs/EVIDENCIAS.md` es del 16-12-2026: 42 pruebas (18 Android, 8 autenticación, 16 tickets), sin fallos/omisiones y con reglas de cobertura configuradas aprobadas. Esto es el resultado registrado; antes de una entrega posterior vuelve a ejecutar `check` y consulta los reportes generados.

Comandos útiles desde PowerShell, en la raíz:

```powershell
.\gradlew.bat ':app:testDebugUnitTest'
.\gradlew.bat ':auth-service:test'
.\gradlew.bat ':backend:test'
.\gradlew.bat 'check'
```

Al defender una prueba explica: **arreglo (Arrange)**, preparar ViewModel/repositorio/entrada; **acción (Act)**, ejecutar el método; **aserción (Assert)**, comprobar valor/efecto/error. Ejemplo: un cliente modifica el ID de otro; se espera `403` y no se cambia la orden.

## 8. Rúbrica: qué mostrar y dónde está

Los porcentajes siguientes son los de la rúbrica compartida en la conversación. La demostración debe ser real; una clase en el código no demuestra por sí sola el flujo ejecutándose.

| Criterio y peso | Código/concepto | Demostración recomendada |
|---|---|---|
| Manejo de excepciones — 4% | Errores controlados en ViewModel, HTTP/IO y estados de pantalla. | Provocar formulario inválido o desconectar un servicio y mostrar mensaje; no bloquear la app. |
| Almacenamiento local — 5% | `OrdenTrabajoEntity`, `OrdenDao`, `AppDatabase`. | Crear/consultar una orden y explicar tabla, clave y `Flow`. |
| Arquitectura + almacenamiento local — 5% | `MainActivity`, ViewModel, repositorio, DAO, Room. | Seguir un dato desde pantalla hasta persistencia; mostrar estructura/Git/Trello sin inventar aportes. |
| Recurso nativo y permisos — 5% | Manifest y `RegistroScreen`. | Explicar permiso y URI de `FileProvider`; demostrar el diálogo cuando proceda. |
| Resultado del recurso nativo — 5% | Estado de imagen y persistencia de URI local. | Tomar una foto real y mostrarla adjunta en el formulario. La evidencia de emulador puede no sustituir la captura física si falla su cámara. |
| Diseño, navegación y formularios — 5% | Compose, `Screen`, pantallas, validadores. | Recorrer rutas y mostrar errores por campo/estado dinámico. |
| Backend y endpoints — 7% | Controladores, DTO, servicios, entidades y Retrofit. | Explicar una ruta completa y mostrar respuesta autorizada/denegada. |
| Crear formulario/componente con validaciones — 12% | Compose + `UsuarioUiState` + validador + test. | Practicar un pequeño cambio en vivo; probar caso inválido y válido, incluyendo mensaje comprensible. |
| Cambio con impacto en app y backend/base — 20% | Contrato Android/DTO HTTP/servicio/entidad JPA. | Practicar un cambio de extremo a extremo (ver ejercicio abajo), ejecutar prueba y demostrar dato guardado. |
| Aporte de las pruebas — 5% | Tests y JaCoCo. | Explicar qué regresión evita cada prueba y por qué se prueba el caso negativo. |
| Ejecutar prueba unitaria — 15% | Gradle y test concreto. | Ejecutar una prueba durante la presentación, explicar Arrange/Act/Assert y resultado. |
| APK firmado — 5% | `assembleRelease`, almacén privado, `apksigner`. | Mostrar APK de la versión final y salida de firma válida; no mostrar la llave/contraseñas. Firma no demuestra que la app funcione. |
| Aporte técnico y evidencia de equipo — 7% | GitHub, historial y planificación. | Mostrar commits reales de Anthony y explicar honestamente el trabajo individual; pedir al profesor cómo aplica el requisito de parejas. |

### Ejercicio de modificación en vivo

La pauta da peso alto a construir y cambiar código durante la presentación. Practica antes en una rama o copia, no improvises por primera vez frente al profesor.

**Cambio pequeño sugerido:** agregar una regla de longitud máxima para la descripción del problema y mantenerla coherente de Android hasta la base.

1. En Android, agregar la regla al validador/estado y mostrar el mensaje junto al campo.
2. Añadir/ajustar la restricción del DTO de entrada del endpoint para rechazar una petición manipulada fuera de la app.
3. Comprobar que la entidad `Ticket` y su columna soportan el límite (actualmente `diagnostico` tiene longitud 2000); no reducir el límite persistido sin considerar datos existentes.
4. Agregar una prueba para entrada demasiado larga y otra para una entrada válida.
5. Ejecutar el test móvil y uno del backend; crear/editar una orden de prueba y demostrar que el valor persistido/respuesta coincide.

Esto es una **propuesta para practicar**, no un cambio ya implementado por esta guía. Si la consigna del profesor exige alterar literalmente la base de datos/esquema, confirma antes cómo evaluar la migración y el dato existente.

## 9. Guion de presentación (máximo 15 minutos)

Adáptalo al orden que indique el profesor. Ten previamente los servicios arrancados, la app abierta y un usuario de prueba; no gastes tiempo buscando archivos.

1. **0:00–1:00 — Caso y solución:** problema de trazabilidad y objetivo del sistema.
2. **1:00–3:00 — Interfaz:** inicio, navegación, formulario y errores de validación.
3. **3:00–4:30 — Recurso nativo:** pedir permiso, tomar foto y mostrar adjunto.
4. **4:30–6:00 — API externa:** señalar catálogo DummyJSON y explicar su estado de error/reintento.
5. **6:00–8:00 — Arquitectura:** dibujar Compose → ViewModel → repository → Retrofit → controllers/services → H2; distinguir Room y bases de cada microservicio.
6. **8:00–9:00 — Seguridad/roles:** login, Bearer, autorización por rol y propiedad.
7. **9:00–10:30 — Prueba en vivo:** ejecutar un test elegido y leer su aserción/resultado.
8. **10:30–13:30 — Modificación en vivo:** componente/validación y el cambio conectado a persistencia previamente practicado; mostrar test.
9. **13:30–14:15 — Release:** mostrar variante `release`, ubicación y firma del mismo APK final.
10. **14:15–15:00 — Cierre:** resumir decisiones, evidencia de GitHub/Trello y mencionar con transparencia la modalidad individual.

Si el profesor ordena hacer la modificación o test en otro momento, prioriza sus instrucciones. No presentes un APK anterior como si fuera el compilado después del cambio en vivo.

## 10. Preguntas posibles y respuestas modelo

Responde con tus palabras y, cuando puedas, menciona clase y archivo. No memorices una frase si no puedes explicarla.

1. **¿Qué problema resuelve MCmovil Care?**<br>
   Registra equipos y síntomas, permite dar seguimiento a órdenes y restringe las acciones según el rol, para dar trazabilidad al trabajo del servicio técnico.

2. **¿Cómo se organiza la aplicación?**<br>
   Compose dibuja, `UsuarioViewModel` expone estado y coordina operaciones, el repositorio encapsula datos remotos y DAO/Room gestiona la copia local. `MainActivity` configura navegación.

3. **¿Qué significa MVVM aquí?**<br>
   La View son pantallas Compose; el ViewModel mantiene estado y lógica de presentación; los repositorios/DAO son la capa de datos. Así la pantalla no accede directamente a la red o SQL.

4. **¿Qué diferencia hay entre `TicketRepository` y `TicketController`?**<br>
   El repositorio Android hace las llamadas HTTP desde el cliente. `TicketController` es un endpoint Spring en el servidor que recibe HTTP y delega al servicio de negocio.

5. **¿Por qué hay dos microservicios?**<br>
   Separan dominios: identidad/roles en `auth-service` y órdenes en `backend`, con persistencia H2 independiente para cada servicio. El backend consulta identidad para autorizar.

6. **¿Cuántas bases de datos existen?**<br>
   Dos bases H2 de servidor, una por microservicio, y una Room/SQLite local en el teléfono. Room no es un microservicio ni comparte la base H2.

7. **¿Room y H2 hacen lo mismo?**<br>
   Ambos persisten, pero en lugares/propósitos distintos: Room guarda una copia local Android; H2 es persistencia de servidor para órdenes o identidad.

8. **¿La app funciona totalmente sin internet?**<br>
   No se debe afirmar modo offline completo. Room conserva datos locales observables, pero crear, autenticar, editar o consultar una orden protegida depende del backend.

9. **¿Qué API externa se consume?**<br>
   DummyJSON, endpoint de smartphones limitado a cinco productos; `ExternalCatalogApi` define la ruta, Retrofit convierte JSON y la UI muestra productos/precios.

10. **¿Qué pasa si DummyJSON no responde?**<br>
    El ViewModel publica estado de error y la interfaz ofrece reintento; el flujo de solicitudes sigue separado y no debería bloquearse por el catálogo.

11. **¿Qué protege una sesión Bearer?**<br>
    El token se envía en el encabezado `Authorization`; el backend solicita validación a identidad y usa el rol y usuario de la sesión para decidir. No basta con esconder botones en Android.

12. **¿Cómo se impide que un cliente vea la orden de otra persona?**<br>
    El backend deriva el correo desde la sesión y `TicketService` compara la identidad autenticada con el propietario almacenado antes de devolver/editar.

13. **¿Qué pueden hacer los cuatro roles?**<br>
    Cliente gestiona sus propias órdenes; recepción lista; técnico lista y cambia estados; administrador lista, cambia, elimina y crea personal. Los endpoints validan estas reglas.

14. **¿Por qué hay validación en app y backend?**<br>
    La app mejora la experiencia dando retroalimentación inmediata; backend es autoridad porque cualquier cliente HTTP podría saltarse la interfaz.

15. **¿Qué diferencia hay entre entidad y DTO?**<br>
    La entidad representa cómo se persiste un objeto en base de datos; DTO define qué datos entran/salen por la API. Separarlos reduce el acoplamiento y evita exponer estructura interna.

16. **¿Para qué se usa `StateFlow`?**<br>
    Representa el estado actual y emite cambios; Compose lo colecciona y vuelve a dibujar cuando cambia, por ejemplo al terminar carga o aparecer error.

17. **¿Por qué usar corrutinas?**<br>
    Para esperar red/base de datos sin bloquear el hilo principal; `viewModelScope` también vincula el trabajo al ciclo de vida del ViewModel.

18. **¿Cómo se guarda la contraseña?**<br>
    El servicio valida con BCrypt y almacena un hash, no la contraseña en texto claro. Las credenciales de entorno de demostración no deben usarse en producción.

19. **¿Cómo funciona la recuperación?**<br>
    Se genera un código aleatorio de un solo uso, se almacena el hash, tiene vencimiento (15 minutos por defecto) y al confirmarlo se cambia la contraseña; producción debe enviarlo por correo y no exponerlo en la respuesta.

20. **¿La foto se sube a la base del servidor?**<br>
    No. La captura se escribe en almacenamiento privado del teléfono; la URI queda vinculada localmente en Room. No se envía como archivo al backend.

21. **¿Por qué `FileProvider`?**<br>
    Permite compartir una URI temporal y controlada con la app de cámara, en vez de exponer una ruta local del sistema de archivos.

22. **¿Qué test mostrarías y qué comprueba?**<br>
    Elegiría `UsuarioViewModelTest` para el flujo de solicitud: prepara fake DAO/repositorio, ejecuta el registro y comprueba petición, persistencia, estado y errores. Explicaría sus aserciones exactas en el código.

23. **¿Qué demuestra 80% de cobertura?**<br>
    Que las reglas configuradas verificaron el mínimo de líneas de clases seleccionadas; no significa 80% de todo el repositorio ni garantiza por sí sola ausencia de errores.

24. **¿Qué significan 400, 401, 403 y 404?**<br>
    Entrada/regla inválida, sesión no válida, no autorizado para rol/propiedad y recurso inexistente, respectivamente.

25. **¿Qué demuestra `apksigner`?**<br>
    Que el archivo APK tiene una firma válida; no demuestra que se haya compilado desde el último código ni que funcione bien. Hay que verificar el artefacto exacto y probarlo.

26. **¿Cuál es una limitación de seguridad de la configuración local?**<br>
    El entorno de evaluación puede permitir HTTP en desarrollo y exponer el código de recuperación para facilitar una demo. En producción se debe usar HTTPS, secretos privados, SMTP y desactivar la exposición del código.

27. **La pauta habla de parejas, ¿quién hizo el proyecto?**<br>
    Lo realicé individualmente. No atribuyo commits a una persona inexistente; debo seguir la instrucción del profesor para registrar/evaluar esa excepción.

28. **¿Qué cambiarías para producción?**<br>
    Desplegaría servicios tras HTTPS, gestionaría secretos externamente, restringiría endpoints internos, configuraría SMTP y políticas de intentos, observabilidad, copias de seguridad y almacenamiento remoto de imágenes si el requisito lo necesita.

## 11. Estado verificable y límites que debes decir con honestidad

- La documentación registra 42 pruebas exitosas el 16-12-2026 y pruebas de integración HTTP de roles/tickets; vuelve a ejecutarlas antes de otra entrega.
- La firma comprobada anteriormente corresponde a un APK anterior a las últimas funciones. El índice de evidencias indica que falta recompilar y verificar el `release` final después de cambios recientes.
- No se debe afirmar que la cámara real funciona en un teléfono si no se ha probado allí; la evidencia debe mostrar una captura hecha con cámara y adjunta.
- La rúbrica menciona trabajo en parejas; el trabajo reportado es individual. La aceptación de esta situación la define el profesor.
- No publiques la llave `.jks`, contraseñas, tokens ni bases de datos locales. La versión educativa del código no incluye `local.properties` y redacta el valor predeterminado de la contraseña administrativa.

## 12. Cómo estudiar con el documento de código íntegro

El documento `ESTUDIO_COMPLETO_CODIGO.md` contiene el índice y el código/configuración íntegros; esta guía complementaria explica la arquitectura, los conceptos y la defensa. Para estudiar una función:

1. Lee primero la responsabilidad en esta guía.
2. Busca el archivo por ruta en el índice del documento.
3. Sigue el dato hacia adelante y hacia atrás (pantalla → ViewModel → repo → endpoint → servicio → base).
4. Explica qué ocurre con una entrada válida y una inválida.
5. Localiza una prueba relacionada y di qué verifica.

El listado excluye archivos generados, llaves privadas y `local.properties`. El valor de demostración de la clave administrativa en el archivo de propiedades se redacta en la copia de estudio; el proyecto fuente no se modifica por esa redacción.