# Evidencias de evaluación

Proyecto individual de Anthony Alexander Romero Bracamonte. Esta página organiza los reportes generados y señala qué evidencia debe incorporarse al documento de entrega.

## Pruebas automatizadas

El 16 de diciembre de 2026 se ejecutó `gradlew.bat check --rerun-tasks`; terminó con `BUILD SUCCESSFUL` y ejecutó 42 pruebas: Android 18, autenticación 8 y tickets 16, sin fallos ni omisiones. Los reportes actuales están bajo `build/reports/`; las capturas PNG archivadas en `docs/evidencias/` corresponden a una ejecución anterior.

| Módulo | Pruebas | Fallos | Reporte HTML |
|---|---:|---:|---|
| Android | 18 | 0 | [Reporte actual](../app/build/reports/tests/testDebugUnitTest/index.html) · [copia archivada](reportes/android/pruebas/index.html) |
| Autenticación | 8 | 0 | [Reporte actual](../auth-service/build/reports/tests/test/index.html) · [copia archivada](reportes/autenticacion/pruebas/index.html) |
| Tickets | 16 | 0 | [Reporte actual](../backend/build/reports/tests/test/index.html) · [copia archivada](reportes/tickets/pruebas/index.html) |

Capturas listas para adjuntar al PDF:

- Android: ![Captura archivada de pruebas Android; los resultados actuales se consultan en el reporte enlazado](evidencias/pruebas-android.png)
- Autenticación: ![Captura archivada de autenticación; los resultados actuales se consultan en el reporte enlazado](evidencias/pruebas-autenticacion.png)
- Tickets: ![Captura archivada de tickets; los resultados actuales se consultan en el reporte enlazado](evidencias/pruebas-tickets.png)

Los informes de trabajo generados el 16 de diciembre están en `app/build/reports/`, `auth-service/build/reports/` y `backend/build/reports/`. Las imágenes PNG y copias HTML archivadas bajo `docs/` no reflejan el nuevo número de pruebas; toma capturas nuevas de los informes enlazados si necesitas evidencia visual de esta ejecución.

## Cobertura JaCoCo

Los tres informes HTML se generaron y las verificaciones de cobertura finalizaron con éxito. Los umbrales configurados son de al menos 80% en las clases de lógica seleccionadas por cada módulo; no representan una afirmación de 80% para todo el código fuente.

- Android: [Reporte actual](../app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html) · [copia archivada](reportes/android/cobertura/index.html)
- Autenticación: [Reporte actual](../auth-service/build/reports/jacoco/test/html/index.html) · [copia archivada](reportes/autenticacion/cobertura/index.html)
- Tickets: [Reporte actual](../backend/build/reports/jacoco/test/html/index.html) · [copia archivada](reportes/tickets/cobertura/index.html)

Las copias archivadas del 26 de noviembre muestran 97% de cobertura de líneas en Android, 97% en autenticación y 96% en tickets; esos porcentajes son históricos. La ejecución actual del 16 de diciembre pasó las reglas configuradas (80% en clases de lógica seleccionadas); consulta los porcentajes exactos de esta versión en los reportes actuales enlazados arriba.

Capturas listas para adjuntar al PDF:

- Android: ![Cobertura JaCoCo Android](evidencias/cobertura-android.png)
- Autenticación: ![Cobertura JaCoCo de autenticación](evidencias/cobertura-autenticacion.png)
- Tickets: ![Cobertura JaCoCo de tickets](evidencias/cobertura-tickets.png)

Para volver a generar los reportes y comprobar sus umbrales desde PowerShell:

```powershell
.\gradlew.bat '--rerun-tasks' ':app:testDebugUnitTest' ':app:jacocoDebugUnitTestReport' ':auth-service:test' ':auth-service:jacocoTestReport' ':backend:test' ':backend:jacocoTestReport'
.\gradlew.bat ':app:jacocoDebugUnitTestCoverageVerification' ':auth-service:jacocoTestCoverageVerification' ':backend:jacocoTestCoverageVerification'
```

## Consumo de API externa

La captura se obtuvo desde la aplicación en el emulador y muestra productos de DummyJSON cargados en el catálogo:

![Catálogo externo de teléfonos obtenido desde DummyJSON](evidencias/catalogo-api-emulador.png)

Archivo para adjuntar al documento: [`docs/evidencias/catalogo-api-emulador.png`](evidencias/catalogo-api-emulador.png).

La interfaz presenta los modelos en tarjetas con miniatura y precio de referencia, y ofrece reintento si el servicio externo no está disponible. Las nuevas pantallas de cuenta/roles requieren generar un APK release firmado actualizado antes de entregarlo.

El `app-debug.apk` actualizado se instaló el 16 de diciembre en `Medium_Phone` (`emulator-5554`); `MainActivity` abrió, el proceso quedó activo y el registro no mostró excepciones `AndroidRuntime`. No se guardó una captura de pantalla de esta ejecución. La imagen siguiente es de una prueba anterior y no muestra el diseño nuevo: ![Ejecución debug anterior con catálogo externo](evidencias/app-debug-api-en-ejecucion.png). Esta evidencia corresponde a `debug`, no al APK `release`.

## Integración en ejecución

El 16 de diciembre se arrancaron los dos servicios con H2 en memoria para no modificar las bases persistentes locales. El smoke test por HTTP confirmó registro y login de cliente, creación y consulta de un ticket bajo el correo de la sesión (ignorando el correo falsificado de la petición), rechazo del listado administrativo para cliente (`403`), login administrador, creación de una cuenta de recepción y acceso de lectura para recepción. Los datos temporales desaparecen al detener los servicios.

## APK de release y llave de firma

La captura de PowerShell aportada el 27 de noviembre de 2026 muestra el APK `app/build/outputs/apk/release/app-release.apk` con fecha de modificación `27-11-2026 0:15:09`, tamaño de 46.902.443 bytes y resultado `Verifies`; `Verified using v2 scheme: true` confirma que la firma v2 de ese archivo es válida. También se verificó el APK local con `apksigner` durante esta revisión y la firma v2 sigue siendo válida. Sin embargo, ese APK es anterior a las cuentas/roles implementados y no es el build final.

El 16 de diciembre de 2026 `:app:assembleRelease` no pudo generar la versión actual: `validateSigningRelease` terminó con `Keystore file not set for signing config release`, porque las variables de firma no están configuradas en este proceso. El APK antiguo no fue reemplazado. Para completar la evidencia, configura las cuatro variables privadas según `README.md`, vuelve a compilar, verifica el APK recién creado y guarda una captura donde se vean la ruta/fecha y `Verifies`.

La captura de verificación recibida en la conversación aún no está guardada en `docs/evidencias/` ni incorporada al PDF de entrega. Añádela al documento bajo el título **Verificación de firma del APK Release** después de regenerar el artefacto final. El almacén de firma y sus contraseñas deben conservarse en privado; no los publiques en GitHub ni los muestres en la captura.

## Roles y autorización

Las pruebas actuales cubren registro seguro (rol cliente fijo), inicio de sesión, perfil, recuperación de un solo uso, rechazo de códigos vencidos y duplicados, autorización de creación de personal, y permisos distintos al consultar/cambiar/eliminar solicitudes. El servicio impide alterar la propiedad enviando otro correo en la petición. El backend asigna nombre y correo desde la sesión autenticada.

## Foto tomada con cámara

Esta evidencia aún debe añadirse: no se generó una foto real desde este entorno. Se instaló la app en un emulador para probar el arranque, pero no se completó una captura real de cámara ni se probó en teléfono físico. En el teléfono, abre el formulario de una solicitud, pulsa **Tomar foto de evidencia**, toma y confirma la foto, y verifica que la miniatura quede adjunta antes de capturar la pantalla. La imagen debe mostrar la foto adjunta; no la reemplaces por una imagen de galería si la pauta exige demostrar el uso de cámara.

La evidencia se conserva localmente en el teléfono y en Room; no se transmite al microservicio de tickets.

## Presentación y documentación

- Para las capturas de la app, usa una imagen tomada desde el emulador o recorta el escritorio para mostrar solo la aplicación; oculta correos personales y no alteres los resultados.
- Incluye en el documento de entrega los enlaces al [README](../README.md) y a la [documentación técnica](TECNICA.md).
- La declaración individual está en [TRABAJO_INDIVIDUAL.md](TRABAJO_INDIVIDUAL.md); la excepción al requisito de pareja todavía debe confirmarla el docente.
- La captura del catálogo guardada aquí no muestra datos personales ni la marca de activación de Windows.
- Adjunta en AVA el PDF/captura de Trello que ya tienes en Descargas; no lo copies a GitHub porque contiene un enlace de invitación. La carga en AVA y la activación individual requieren tu cuenta y deben completarse personalmente.