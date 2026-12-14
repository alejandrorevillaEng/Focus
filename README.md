# Focus

Pomodoro que solo avanza con el móvil **boca abajo**. Si lo levantas para mirar algo, el tiempo se para y queda apuntado.

Práctica final de **Aplicaciones para dispositivos móviles** (UCAM, curso 2026-27).

| Inicio | Detalle | Sesión | Perfil |
|---|---|---|---|
| ![Inicio](docs/capturas/inicio.png) | ![Detalle](docs/capturas/detalle.png) | ![Sesión boca abajo](docs/capturas/sesion-boca-abajo.png) | ![Perfil](docs/capturas/perfil.png) |

## Qué hace

- **Login y registro** con validación en vivo. Las contraseñas se guardan con PBKDF2 y una sal por usuario.
- **Inicio:** minutos de hoy, racha de días seguidos, objetivo de la semana y tus asignaturas en una cuadrícula.
- **Detalle de asignatura:** horas de la semana frente a tu objetivo, pomodoros, veces que levantaste el móvil y la lista de sesiones. Se puede editar y borrar.
- **Sesión:** pomodoro de 25 minutos que solo corre boca abajo. Los descansos (5 minutos, y 15 cada 4 pomodoros) corren solos.
- **Perfil:** gráfico de los últimos 7 días, racha, récord, horas totales, ajustes del pomodoro, cerrar sesión y borrar cuenta.

| Esperando | Pausa | Descanso | Notificación |
|---|---|---|---|
| ![Esperando](docs/capturas/sesion-esperando.png) | ![Pausa](docs/capturas/sesion-pausa.png) | ![Descanso](docs/capturas/sesion-descanso.png) | ![Notificación](docs/capturas/notificacion-pomodoro.png) |

## Funcionalidades avanzadas

1. **Sensores.** El acelerómetro dice si la pantalla mira hacia abajo (eje Z por debajo de −8 m/s²). Si el móvil tiene sensor de proximidad, además tiene que estar tapado. Se escuchan con `SensorEventListener` dentro de un `DisposableEffect`.
2. **Notificaciones.** Avisan al acabar cada fase y al levantar el móvil. Pide el permiso `POST_NOTIFICATIONS` en tiempo de ejecución (Android 13+).
3. **Sonido y vibración.** Campana con `MediaPlayer` (no suena si el móvil está en silencio) y vibración con `Vibrator`.
4. **Gráfico propio** dibujado con `Canvas`: barras animadas y línea con la media.

## Arquitectura

```
UI (Compose)  →  ViewModel (StateFlow)  →  Repositorio  →  Room / SharedPreferences
```

- **MVVM:** cada pantalla tiene su `ViewModel` con un estado inmutable.
- **Repositorios:** `UsuarioRepository`, `AsignaturaRepository` y `SesionRepository`.
- **Inyección de dependencias** con Hilt.
- **Reglas puras** en `domain/reglas` (temporizador, sensor, estadísticas, validaciones), sin Android y con tests.

```
com.ucam.focus
├── avisos/          notificaciones, sonido y vibración
├── data/            Room (entidades y DAOs), SharedPreferences y repositorios
├── di/              módulo de Hilt
├── domain/          modelos y reglas
└── ui/              tema, componentes, navegación y una carpeta por pantalla
```

### Base de datos (Room)

| Tabla | Para qué |
|---|---|
| `usuarios` | Cuenta: nombre y correo únicos, hash y sal |
| `asignaturas` | Las asignaturas de cada usuario (1:N, borrado en cascada) |
| `sesiones` | Cada sesión de estudio de una asignatura (1:N, borrado en cascada) |

La sesión iniciada y los tiempos del pomodoro van en **SharedPreferences**.

## Diseño adaptativo

`calculateWindowSizeClass` elige el diseño:

- **Compact** (móvil en vertical): barra flotante abajo y 2 columnas.
- **Medium y Expanded** (horizontal, tablet): barra lateral, 3 o 4 columnas en Inicio y Perfil a dos columnas.

| Móvil en horizontal | Tablet |
|---|---|
| ![Perfil en horizontal](docs/capturas/perfil-horizontal.png) | ![Tablet](docs/capturas/tablet-perfil.png) |

## Tecnologías

| | Versión |
|---|---|
| Kotlin | 2.3.21 |
| Android Gradle Plugin | 9.2.1 |
| Compose BOM (Material 3) | 2026.01.01 |
| Navigation 3 | 1.2.2 |
| Room | 2.8.5 |
| Hilt | 2.61 |
| SDK mínimo / objetivo | 26 / 36 |

## Cómo ejecutarlo

1. Abre la carpeta en Android Studio y deja que sincronice Gradle.
2. Ejecuta la configuración `app` en un emulador o en un móvil.
3. En el emulador, para simular que el móvil está boca abajo: **Extended controls → Virtual sensors**, gira el móvil hasta que el eje Z sea negativo y pon *Proximity* a 0. Si el dispositivo no tiene acelerómetro, la pantalla de sesión muestra un botón de modo demo.

Tests unitarios:

```
./gradlew testDebugUnitTest
```

## Documentación

- [Documentación de la práctica](docs/DOCUMENTACION.md)
- [Créditos de imágenes y modelos](docs/CREDITOS.md)
- [Cómo continuar el proyecto (equipo)](CONTRIBUTING.md)

## Licencia

Código bajo licencia MIT (ver [LICENSE](LICENSE)). Las fuentes y las imágenes tienen sus propias licencias libres, detalladas en [docs/CREDITOS.md](docs/CREDITOS.md).

## Autor

Alejandro Revilla Blanco
