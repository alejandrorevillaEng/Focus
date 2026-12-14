# Cómo continuar Focus

Guía para quien siga el proyecto. La app ya funciona: fases 1 a 9 hechas y 19 tests en verde.

## Requisitos

- **Android Studio** reciente (trae el JDK y el SDK de Android).
- **SDK 36** instalado (el proyecto compila contra 36, mínimo 26).
- Un emulador o un móvil Android.

No hace falta instalar Gradle: el wrapper (`gradlew`) está en el repo.

## Abrir el proyecto

1. Abre la carpeta del proyecto en Android Studio.
2. Espera a que sincronice Gradle (la primera vez descarga librerías).
3. Elige un dispositivo y pulsa ▶ (configuración `app`).

Si la red intercepta los certificados y falla la descarga con `PKIX`, prueba `--offline` mientras no haya librerías nuevas.

## Compilar y pasar los tests por terminal (PowerShell)

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --console=plain
```

El APK sale en `app\build\outputs\apk\debug\app-debug.apk`.

## Probarlo

**Emulador** (los sensores se simulan desde la consola):

- Proximidad "lejos" (la sesión no arranca si no está tapado): `adb emu sensor set proximity 0`
- Móvil boca abajo: `adb emu sensor set acceleration 0:0:-9.8`
- Móvil boca arriba: `adb emu sensor set acceleration 0:0:9.8`

También vale **Extended controls → Virtual sensors** en el emulador.

**Móvil real:** si `adb install` da `INSTALL_FAILED_USER_RESTRICTED` (típico en Xiaomi), copia el APK al móvil y lo instalas a mano desde Archivos → Download:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" push app\build\outputs\apk\debug\app-debug.apk /sdcard/Download/Focus.apk
```

En `Focus.apk` (raíz del proyecto) hay una copia del APK de la última compilación, pero se regenera al compilar.

## Mapa del código

`app/src/main/java/com/ucam/focus/`:

| Si quieres cambiar… | Ve a… |
|---|---|
| Sonido, vibración y notificaciones | `avisos/Avisos.kt` |
| Cuándo cuenta como boca abajo | `domain/reglas/ReglasSensor.kt` |
| Lectura de sensores y pantalla encendida | `ui/components/Sensores.kt` |
| Cálculo del tiempo y las fases | `domain/reglas/ReglasPomodoro.kt` |
| Lo que hace la sesión | `ui/screens/sesion/SesionViewModel.kt` |
| Cómo se ve la sesión | `ui/screens/sesion/SesionScreen.kt` |
| Racha y estadísticas | `domain/reglas/ReglasEstadisticas.kt` |
| Tiempos por defecto y sus límites | `domain/modelo/Modelos.kt` |
| Validación de formularios | `domain/reglas/Validaciones.kt` |
| Cifrado de la contraseña | `domain/reglas/HashContrasena.kt` |
| Tablas y consultas | `data/local/entity/Entidades.kt`, `data/local/dao/Daos.kt` |
| Usuario dentro y ajustes guardados | `data/preferencias/Preferencias.kt` |
| Destinos y navegación | `ui/navigation/Screens.kt`, `NavigationWrapper.kt` |
| Colores y letras | `ui/theme/Theme.kt` |
| Foto de fondo según la hora | `ui/theme/Fondos.kt` |
| Paneles de cristal, botones, barra | `ui/components/` |
| Gráfico semanal | `ui/components/GraficoSemana.kt` |
| Pantallas | `ui/screens/<pantalla>/` |
| Hilt | `di/DatabaseModule.kt` |

Tests en `app/src/test/java/com/ucam/focus/`. La memoria de la práctica está en `docs/DOCUMENTACION.md` y los créditos de imágenes y fuentes en `docs/CREDITOS.md`.

## Cosas que no hay que romper

- **El tiempo se calcula con marcas de hora**, no sumando segundos. El bucle de 250 ms solo refresca.
- **Dos umbrales para el sensor:** boca abajo por debajo de −8 y levantado por encima de −6. Con uno solo, parpadea.
- **Proximidad:** si el móvil la tiene, debe estar tapado.
- **Sin servicio en segundo plano**, a propósito: la pantalla se queda encendida durante la sesión.
- **Los descansos corren solos**, aunque se use el móvil. El sensor solo importa en el estudio.
- **La sesión se guarda** si hay al menos 1 minuto, al terminar o al ir atrás.
- **Base de datos en versión 1:** si cambia una tabla, sube la versión y añade una migración, o la app fallará en móviles que ya la tengan.
- **Compose BOM 2026.01.01:** no lo subas sin querer, pediría `compileSdk 37`. Las versiones están en `gradle/libs.versions.toml`.
- **Recursos nuevos:** con licencia libre y apuntados en `docs/CREDITOS.md`.

## Flujo de trabajo

- Rama `main` (o `master`) estable; cada cambio, en una rama corta y con su Pull Request.
- Commits en español, descriptivos.
- Antes de subir: `.\gradlew.bat testDebugUnitTest` en verde.
- No se suben nunca: `local.properties`, APKs, keystores ni la carpeta `build/` (ya están en `.gitignore`).
- Si el cambio se ve, actualiza `docs/DOCUMENTACION.md` y las capturas de `docs/capturas/`.

## Estado y pendientes

Lee el apartado "Lista para terminar" y el estado actual en la nota del proyecto (bóveda de Obsidian de Alejandro, nota `Práctica final Android - Focus`). Resumen:

- Decidir el aviso al levantar el móvil (sonido, vibración más larga o ambas).
- Probar en móvil real: arranque boca abajo, pausa al levantar, campana, vibración y notificación.
- Probar editar y borrar una asignatura.
- Repetir capturas con la tipografía nueva.
- Completar la memoria y el guion de la presentación.
