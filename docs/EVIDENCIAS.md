# Evidencias de evaluación

Proyecto individual de Anthony Alexander Romero Bracamonte. Esta página organiza los reportes generados y señala qué evidencia debe incorporarse al documento de entrega.

## Pruebas automatizadas

El 17 de diciembre de 2026 se ejecutó `gradlew.bat --rerun-tasks check`; terminó con `BUILD SUCCESSFUL` y ejecutó 47 pruebas: Android 23, autenticación 8 y tickets 16, sin fallos. También pasaron Lint y las verificaciones JaCoCo configuradas. Las capturas PNG archivadas en `docs/evidencias/` corresponden a ejecuciones anteriores.

| Módulo | Pruebas | Fallos | Reporte HTML |
|---|---:|---:|---|
| Android | 23 | 0 | [Reporte actual](../app/build/reports/tests/testDebugUnitTest/index.html) · [copia archivada](reportes/android/pruebas/index.html) |
| Autenticación | 8 | 0 | [Reporte actual](../auth-service/build/reports/tests/test/index.html) · [copia archivada](reportes/autenticacion/pruebas/index.html) |
| Tickets | 16 | 0 | [Reporte actual](../backend/build/reports/tests/test/index.html) · [copia archivada](reportes/tickets/pruebas/index.html) |

Capturas listas para adjuntar al PDF:

- Android: ![Captura archivada de pruebas Android; los resultados actuales se consultan en el reporte enlazado](evidencias/pruebas-android.png)
- Autenticación: ![Captura archivada de autenticación; los resultados actuales se consultan en el reporte enlazado](evidencias/pruebas-autenticacion.png)
- Tickets: ![Captura archivada de tickets; los resultados actuales se consultan en el reporte enlazado](evidencias/pruebas-tickets.png)

Los informes de trabajo generados el 17 de diciembre están en `app/build/reports/`, `auth-service/build/reports/` y `backend/build/reports/`. Las imágenes PNG y copias HTML archivadas bajo `docs/` no reflejan el nuevo número de pruebas; toma capturas nuevas de los informes enlazados si necesitas evidencia visual de esta ejecución.

## Cobertura JaCoCo

Los tres informes HTML se generaron y las verificaciones de cobertura finalizaron con éxito. Los umbrales configurados son de al menos 80% en las clases de lógica seleccionadas por cada módulo; no representan una afirmación de 80% para todo el código fuente.

- Android: [Reporte actual](../app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html) · [copia archivada](reportes/android/cobertura/index.html)
- Autenticación: [Reporte actual](../auth-service/build/reports/jacoco/test/html/index.html) · [copia archivada](reportes/autenticacion/cobertura/index.html)
- Tickets: [Reporte actual](../backend/build/reports/jacoco/test/html/index.html) · [copia archivada](reportes/tickets/cobertura/index.html)

Las copias archivadas del 26 de noviembre muestran 97% de cobertura de líneas en Android, 97% en autenticación y 96% en tickets; esos porcentajes son históricos. La ejecución actual del 17 de diciembre pasó las reglas configuradas (80% en clases de lógica seleccionadas); consulta los porcentajes de esta versión en los reportes actuales enlazados arriba. Esto no equivale a 80% de todo el código fuente.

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

El 17 de diciembre se instaló el `app-debug.apk` actualizado en `Medium_Phone` (`emulator-5554`) y se abrió la app: el proceso permaneció activo y `logcat` no mostró errores `AndroidRuntime`. Esto confirma el arranque, no la navegación de todos los flujos; no se guardó una captura de esta ejecución ni se probó la cámara. La imagen siguiente es de una prueba anterior: ![Ejecución debug anterior con catálogo externo](evidencias/app-debug-api-en-ejecucion.png). Esta evidencia corresponde a `debug`, no al APK `release`.

## Integración en ejecución

El 16 de diciembre se arrancaron los dos servicios con H2 en memoria para no modificar las bases persistentes locales. El smoke test por HTTP confirmó registro y login de cliente, creación y consulta de un ticket bajo el correo de la sesión (ignorando el correo falsificado de la petición), rechazo del listado administrativo para cliente (`403`), login administrador, creación de una cuenta de recepción y acceso de lectura para recepción. Los datos temporales desaparecen al detener los servicios.

## APK de release y llave de firma

El APK `app/build/outputs/apk/release/app-release.apk` se generó el 17 de diciembre de 2026 a las 22:27:38 y tiene 47.017.143 bytes. Ese artefacto se firmó y verificó correctamente, pero es anterior a los cambios de validación descritos en esta entrega; **no lo presentes como APK final**. Vuelve a ejecutar `:app:assembleRelease` con la llave y las contraseñas locales después de cerrar el código.

La captura de PowerShell y la verificación local de ese artefacto mostraron `Verifies`, firma v2 válida y un firmante. SHA-256 histórico del APK: `A87EEA209A3E157A7CD896F4CF29AF2A0FCF02508D1405116FA10A8FAA8FA4E1`; al regenerarlo, reemplaza esta evidencia por el tamaño, fecha, hash y resultado de firma nuevos.

La verificación confirma la firma e integridad del archivo, no el funcionamiento de la aplicación en un teléfono ni que los servicios remotos estén disponibles; esos aspectos requieren una prueba de ejecución aparte. Conserva la captura para adjuntarla al documento de entrega. El almacén de firma y sus contraseñas deben mantenerse privados y fuera de GitHub.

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