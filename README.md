# CHATLOTTE Android — starter nativo

Primera base Android nativa de CHATLOTTE.

## Requisitos
- Android 7.0 o posterior (minSdk 24).
- GitHub Actions compila el APK con Java 17 y Gradle 8.7.
- No requiere Android Studio en la computadora del usuario.

## Compilar en GitHub
1. Crea un repositorio vacío llamado `CHATLOTTE-Android`.
2. Sube el contenido de esta carpeta a la raíz del repositorio (incluida la carpeta `.github`).
3. Abre la pestaña **Actions** y espera a que termine `Build CHATLOTTE APK`.
4. En la ejecución completada, descarga el artefacto `CHATLOTTE-debug-apk`.
5. Extrae el ZIP descargado; dentro estará `app-debug.apk`.

## Estado de esta base
- Aplicación Android nativa en Kotlin.
- Solicitud de permiso de micrófono en tiempo de ejecución.
- Reconocimiento de voz del sistema y respuesta con Text-to-Speech.
- Aún NO incluye un modelo de IA. La conexión se añadirá a través de un backend seguro; no pongas claves privadas dentro de la app.

Este proyecto es un punto de partida y necesita una compilación y prueba real en el teléfono antes de considerarlo estable.
