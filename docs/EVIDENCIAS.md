# Evidencias de evaluación

Proyecto individual de Anthony Alexander Romero Bracamonte. Esta página organiza los reportes generados y señala qué evidencia debe incorporarse al documento de entrega.

## Pruebas automatizadas

El 13 de diciembre de 2026 se ejecutó `gradlew.bat --rerun-tasks check`; terminó con `BUILD SUCCESSFUL` y volvió a ejecutar 31 pruebas: Android 16, autenticación 3 y tickets 12, sin fallos ni omisiones. Los reportes actuales están bajo `build/reports/`; las copias HTML y capturas PNG de `docs/` corresponden a una ejecución anterior del 26 de noviembre.

| Módulo | Pruebas | Fallos | Reporte HTML |
|---|---:|---:|---|
| Android | 16 | 0 | [Reporte actual](../app/build/reports/tests/testDebugUnitTest/index.html) · [copia archivada](reportes/android/pruebas/index.html) |
| Autenticación | 3 | 0 | [Reporte actual](../auth-service/build/reports/tests/test/index.html) · [copia archivada](reportes/autenticacion/pruebas/index.html) |
| Tickets | 12 | 0 | [Reporte actual](../backend/build/reports/tests/test/index.html) · [copia archivada](reportes/tickets/pruebas/index.html) |

Capturas listas para adjuntar al PDF:

- Android: ![Pruebas Android: 16 pruebas, 0 fallos](evidencias/pruebas-android.png)
- Autenticación: ![Pruebas de autenticación: 3 pruebas, 0 fallos](evidencias/pruebas-autenticacion.png)
- Tickets: ![Pruebas de tickets: 12 pruebas, 0 fallos](evidencias/pruebas-tickets.png)

Los informes de trabajo generados el 13 de diciembre están en `app/build/reports/`, `auth-service/build/reports/` y `backend/build/reports/`. Las imágenes PNG y copias HTML bajo `docs/` son un registro anterior; toma capturas nuevas de los informes actuales si necesitas evidencia visual de esta ejecución.

## Cobertura JaCoCo

Los tres informes HTML se generaron y las verificaciones de cobertura finalizaron con éxito. Los umbrales configurados son de al menos 80% en las clases de lógica seleccionadas por cada módulo; no representan una afirmación de 80% para todo el código fuente.

- Android: [Reporte actual](../app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html) · [copia archivada](reportes/android/cobertura/index.html)
- Autenticación: [Reporte actual](../auth-service/build/reports/jacoco/test/html/index.html) · [copia archivada](reportes/autenticacion/cobertura/index.html)
- Tickets: [Reporte actual](../backend/build/reports/jacoco/test/html/index.html) · [copia archivada](reportes/tickets/cobertura/index.html)

Las copias archivadas del 26 de noviembre muestran 97% de cobertura de líneas en Android, 97% en autenticación y 96% en tickets. La ejecución actual del 13 de diciembre volvió a pasar las reglas de cobertura configuradas (80% en las clases de lógica seleccionadas); consulta sus porcentajes exactos en los reportes actuales enlazados arriba.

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

La interfaz presenta los modelos en tarjetas con miniatura y precio de referencia, y ofrece reintento si el servicio externo no está disponible. Esta mejora se incorporó el 13 de diciembre y requiere volver a generar el APK release firmado antes de entregarlo.

El `app-debug.apk` actualizado se instaló el 13 de diciembre en `emulator-5554`; `MainActivity` quedó en primer plano y no se observaron excepciones `AndroidRuntime`. No se guardó una captura de pantalla de esta ejecución. La imagen siguiente es de la prueba del 26 de noviembre y no muestra el diseño nuevo: ![Ejecución debug anterior con catálogo externo](evidencias/app-debug-api-en-ejecucion.png). Esta evidencia corresponde a `debug`, no al APK `release`.

## APK de release y llave de firma

La captura de PowerShell aportada el 27 de noviembre de 2026 muestra el APK `app/build/outputs/apk/release/app-release.apk` con fecha de modificación `27-11-2026 0:15:09`, tamaño de 46.902.443 bytes y resultado `Verifies`; `Verified using v2 scheme: true` confirma que la firma v2 de ese archivo es válida. Sin embargo, ese APK es anterior a los cambios de interfaz del 13 de diciembre y no es el build final de esta revisión. La compilación `release` actual debe generarse con las variables de firma configuradas y verificarse en el mismo archivo.

La captura se recibió en la conversación, pero aún no está guardada en `docs/evidencias/` ni incorporada al PDF de entrega. Añádela al documento bajo el título **Verificación de firma del APK Release** y entrega junto con ella el APK final. El almacén de firma y sus contraseñas deben conservarse en privado; no los publiques en GitHub ni los muestres en la captura.

## Foto tomada con cámara

Esta evidencia aún debe añadirse: no se generó una foto real desde este entorno y solo había un emulador conectado, no un teléfono físico. En el teléfono, abre el formulario de una solicitud, pulsa **Tomar foto de evidencia**, toma y confirma la foto, y verifica que la miniatura quede adjunta antes de capturar la pantalla. La imagen de evidencia debe mostrar la foto adjunta a la solicitud; no reemplazarla por una imagen de galería si la pauta exige demostrar el uso de cámara.

## Presentación y documentación

- Para las capturas de la app, usa una imagen tomada desde el emulador o recorta el escritorio para mostrar solo la aplicación; oculta correos personales y no alteres los resultados.
- Incluye en el documento de entrega los enlaces al [README](../README.md) y a la [documentación técnica](TECNICA.md).
- La captura del catálogo guardada aquí no muestra datos personales ni la marca de activación de Windows.
- Adjunta en AVA el PDF/captura de Trello que ya tienes en Descargas; no lo copies a GitHub porque contiene un enlace de invitación. La carga en AVA y la activación individual requieren tu cuenta y deben completarse personalmente.