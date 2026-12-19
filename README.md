# Ahorro BHU — Android

Proyecto nativo Android (Kotlin) con recordatorio mensual, registro de depósito y widget.

## Compilar automáticamente en GitHub
1. Crear un repositorio **privado** vacío en GitHub.
2. Subir **el contenido de esta carpeta** a la raíz del repositorio (incluyendo `.github/workflows/android.yml`).
3. Abrir la pestaña **Actions** y ejecutar **Compilar APK Android** si no arrancó automáticamente.
4. Al finalizar, abrir la ejecución y descargar **Ahorro-BHU-debug** en **Artifacts**.
5. Descomprimir el ZIP descargado de GitHub e instalar `app-debug.apk` en Android, autorizando la instalación de APKs de esa procedencia.

## Funciones de esta primera versión
- Aviso mensual a las 9:00 del día 15, configurable (días 1 a 28).
- Marcar o desmarcar el depósito del mes, sin comprobante.
- Monto mensual configurable en pesos uruguayos.
- Widget con estado y próximo aviso.
- Guarda el valor de la UI y su fecha introducidos manualmente, con enlace al sitio oficial del INE.
- Cálculo del equivalente aproximado en UI.
- Reprogramación del aviso después de reiniciar el teléfono.

## Limitaciones conocidas
- **La consulta automática del valor oficial de la UI todavía no está implementada.** No se inventa una cotización ni se presenta un dato viejo como actual.
- La programación usa alarmas no exactas: Android puede demorar los avisos, especialmente con restricciones de batería.
- Si no marcás el depósito, no se envían recordatorios diarios repetidos; hay un aviso mensual.
- El historial detallado de depósitos no está implementado en esta versión.
- No se ha ejecutado una compilación real en este entorno; GitHub Actions es la prueba de compilación.
- APK debug: para distribución pública conviene configurar firma de release.
