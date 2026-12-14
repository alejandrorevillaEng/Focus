# Focus: documentación de la práctica final

**Asignatura:** Aplicaciones para dispositivos móviles (UCAM)
**Autor:** Alejandro Revilla Blanco
**Repositorio:** https://github.com/alejandrorevillaEng/Focus

> Borrador. Revisa y completa los apartados marcados como *pendiente* antes de pasarlo a PDF.

## 1. Introducción

Focus es un pomodoro que solo avanza con el móvil **boca abajo**. Mientras estudias, el móvil está sobre la mesa con la pantalla hacia abajo y el tiempo corre. Si lo levantas para mirar algo, el tiempo se para, sale un aviso y queda apuntado como interrupción.

**Problema:** el móvil es la mayor distracción al estudiar. Los temporizadores normales siguen contando aunque lo estés usando.

**Objetivo:** que dejar el móvil boca abajo sea la forma de estudiar, y ver luego cuánto has estudiado de cada asignatura y cuántas veces lo levantaste.

**Público:** estudiantes, sobre todo en época de exámenes.

## 2. Diseño

### Pantallas

| Pantalla | Qué muestra | Componente principal |
|---|---|---|
| Login | Usuario o correo y contraseña | Formulario con estado guardado (`rememberSaveable`) |
| Registro | Nombre, correo, contraseña y repetirla, con errores en vivo | Validación en el `ViewModel` |
| Inicio | Minutos de hoy, racha, objetivo semanal y las asignaturas | `LazyVerticalGrid` |
| Detalle (`asignaturaId`) | Horas de la semana, pomodoros, interrupciones y sesiones | `LazyColumn` |
| Sesión (`asignaturaId`) | Cuenta atrás, estado del móvil, barritas de los 4 pomodoros | Sensores |
| Perfil | Gráfico de 7 días, racha, totales, ajustes y cuenta | `Canvas` |

Crear y editar una asignatura se hace en un `AlertDialog` (nombre, nota, horas a la semana e icono).

### Navegación

- **Navigation 3:** la pila es una `NavBackStack` propia y los destinos son claves `@Serializable`.
- Seis destinos. `Detalle(asignaturaId)` y `Sesion(asignaturaId)` reciben el id de la asignatura.
- Las pantallas no conocen la navegación: reciben lambdas (`onVolver`, `onEstudiar`…).
- Al iniciar o cerrar sesión se sustituye toda la pila, para que "atrás" no vuelva al login.

```mermaid
flowchart LR
    Login --> Registro
    Login --> Inicio
    Registro --> Inicio
    Inicio --> Detalle
    Inicio --> Sesion
    Inicio <--> Perfil
    Detalle --> Sesion
    Perfil --> Sesion
    Perfil -- cerrar sesión --> Login
```

### Estilo

- **Fotos del cielo** a pantalla completa que cambian según la hora: amanecer, día, atardecer y noche.
- **Paneles de cristal esmerilado** encima de la foto. Material 3 con tema oscuro propio.
- **Colores:** todo en blanco (botones, barras y puntos de estado) y coral suave `#FF8A8A` solo para las alertas.
- **Iconos 3D** para las asignaturas y los logros.
- **Letras:** Bricolage Grotesque para títulos y números grandes, y Figtree para el texto. Son fuentes variables: un solo archivo con todos los grosores.
- **Pantalla de sesión:** una mesa con el móvil boca abajo, montada y renderizada en Blender con modelos libres. Al levantarlo, la escena cambia y se apaga.

### Diseño adaptativo

`calculateWindowSizeClass` en `MainActivity` decide el diseño:

| Tamaño | Navegación | Inicio | Perfil | Sesión |
|---|---|---|---|---|
| Compact (móvil vertical) | Barra flotante abajo | 2 columnas | 1 columna | Reloj arriba, avisos abajo |
| Medium (móvil horizontal) | Barra lateral | 3 columnas | 2 columnas | Reloj a la izquierda, avisos a la derecha |
| Expanded (tablet) | Barra lateral | 4 columnas | 2 columnas | Reloj arriba, avisos abajo |

## 3. Base de datos

Room con tres tablas:

```mermaid
erDiagram
    usuarios ||--o{ asignaturas : tiene
    asignaturas ||--o{ sesiones : tiene
    usuarios {
        long id PK
        string nombre UK
        string email UK
        string hashContrasena
        string sal
        long creadoEn
    }
    asignaturas {
        long id PK
        long usuarioId FK
        string nombre
        string descripcion
        string icono
        int objetivoSemanalMin
        long creadaEn
    }
    sesiones {
        long id PK
        long asignaturaId FK
        long inicio
        long fin
        int minutosEstudio
        int pomodoros
        int interrupciones
    }
```

- Las claves ajenas borran en **cascada**: al borrar la cuenta se borran sus asignaturas, y al borrar una asignatura, sus sesiones.
- Los DAOs devuelven `Flow`, así la interfaz se actualiza sola al guardar una sesión.
- Inicio pide las asignaturas con sus minutos totales en una sola consulta (`LEFT JOIN` con `SUM`).
- La sesión iniciada y los tiempos del pomodoro se guardan en **SharedPreferences**.

## 4. División del trabajo

_(pendiente: indicar si es individual o en grupo y quién hizo qué)_

## 5. Desarrollo

### Arquitectura

```
UI (Compose)  →  ViewModel (StateFlow)  →  Repositorio  →  Room / SharedPreferences
```

- **MVVM:** cada pantalla tiene un `ViewModel` con un estado inmutable que la interfaz observa con `collectAsStateWithLifecycle`.
- **Repositorios:** `UsuarioRepository`, `AsignaturaRepository` y `SesionRepository` separan la interfaz del origen de los datos.
- **Hilt:** `@HiltAndroidApp`, un `DatabaseModule` que da la base de datos, los DAOs y SharedPreferences, y `@HiltViewModel` en cada pantalla.
- **Dominio puro:** las reglas del temporizador, del sensor, de las estadísticas y las validaciones están en `domain/reglas`, sin Android, y tienen tests.

### El temporizador

- El tiempo se calcula con **marcas de hora**: lo ya contado más lo que lleva corriendo desde que se puso boca abajo. Así no se desajusta aunque la pantalla tarde en refrescarse.
- Vive en el `ViewModel`, así que no se pierde al girar la pantalla.
- **Estudio:** solo corre boca abajo. Si se levanta, se para y suma una interrupción.
- **Descansos:** corren solos (5 minutos, y 15 cada 4 pomodoros), porque en el descanso puedes usar el móvil.
- Al terminar (deslizando o con "atrás") se guarda la sesión, si se ha estudiado al menos un minuto.

### Funcionalidades avanzadas

1. **Sensores.**
   - Acelerómetro: boca arriba el eje Z marca unos +9,8 m/s² y boca abajo unos −9,8. Cuenta como boca abajo por debajo de −8, y como levantado al subir de −6. Con dos umbrales no parpadea al mover un poco el móvil.
   - Proximidad: si el móvil lo tiene, además tiene que estar tapado por la mesa.
   - Se registran en un `DisposableEffect` y se quitan al salir de la pantalla.
   - La pantalla se mantiene encendida durante la sesión (`keepScreenOn`).
   - Si no hay acelerómetro, aparece un botón de modo demo.
2. **Notificaciones.**
   - Canal propio, creado al arrancar la app.
   - Avisan al acabar cada fase y al levantar el móvil. La de pausa se quita sola al volver a ponerlo boca abajo.
   - Al tocarlas se vuelve a la app.
3. **Permiso en tiempo de ejecución:** `POST_NOTIFICATIONS` se pide al empezar la primera sesión. Si se deniega, la sesión funciona igual, solo con sonido y vibración, y la pantalla lo avisa.
4. **Sonido y vibración:** campana con `MediaPlayer` (no suena si el móvil está en silencio o en vibración) y patrón de vibración con `Vibrator`.
5. **Canvas:** el gráfico del perfil está dibujado a mano, con barras animadas, los minutos encima, las iniciales de los días y una línea discontinua con la media.

### Seguridad

- Contraseñas con PBKDF2 y una sal distinta por usuario. El cálculo se hace fuera del hilo principal.
- Mismo mensaje de error si el usuario no existe o la contraseña falla, para no revelar qué cuentas hay.
- `allowBackup=false`.

### Pruebas

- **19 tests unitarios** de las reglas: temporizador, sensor, estadísticas, validaciones, contraseñas y ajustes.
- Probado en el emulador Pixel 3a (API 35) en vertical, en horizontal y con tamaño de tablet.
- Los sensores se probaron con los sensores virtuales del emulador (acelerómetro y proximidad).
- _(pendiente: probarlo en un móvil real)_

## 6. Problemas y soluciones

| Problema | Solución |
|---|---|
| Gradle no descargaba dependencias por un error de certificados (PKIX) en la red | Almacén de certificados propio con las raíces de Windows |
| La versión más nueva de Compose pedía `compileSdk 37` | Fijar el BOM 2026.01.01, compatible con SDK 36 |
| Compose no tiene desenfoque del fondo (`Modifier.blur` desenfoca el propio contenido) | Cada panel vuelve a dibujar la foto de fondo desenfocada y desplazada justo a su posición. En Android 11 o menos queda un cristal más opaco |
| Las imágenes exportadas de Blender salían lavadas | Exportar con la transformación de color *Standard* en vez de *AgX* |
| Los iconos 3D venían con fondo blanco | Quitar el fondo y guardarlos con transparencia |
| El botón "Siguiente" del teclado no pasaba al campo siguiente, o se paraba en el icono del ojo | Acción del teclado solo en el último campo, y el icono del ojo no recibe el foco |
| El efecto al pulsar salía cuadrado en botones redondos | Aplicar el clic después de recortar la forma |
| En el emulador, poner el móvil boca abajo no hacía nada | El sensor de proximidad marcaba "lejos". Hay que ponerlo a 0 en los sensores virtuales: en una mesa real está tapado |
| En el perfil, el final de la lista quedaba tapado por la barra | Poner el margen dentro del scroll y no fuera |

## 7. Puntos fuertes y débiles

**Fuertes**
- Idea sencilla y fácil de enseñar: das la vuelta al móvil y el tiempo corre.
- Usa el hardware del móvil para algo útil, no solo de adorno.
- Diseño propio y cuidado: fotos según la hora, paneles de cristal y escena 3D.
- Arquitectura limpia, con las reglas separadas y probadas.
- Funciona sin conexión: todo es local.
- Se adapta a móvil vertical, horizontal y tablet.

**Débiles**
- La sesión vive mientras la pantalla está abierta. No hay un servicio en segundo plano, por eso se mantiene la pantalla encendida.
- Depende de que el móvil tenga acelerómetro (casi todos lo tienen) y el sensor de proximidad varía según el modelo.
- Los datos no se sincronizan entre dispositivos.
- No hay tests de interfaz.

## 8. Conclusiones y vías futuras

_(pendiente: tus conclusiones personales)_

Ideas para seguir:
- Servicio en primer plano para que la sesión siga con la pantalla apagada.
- Modo "no molestar" automático al poner el móvil boca abajo.
- Widget con la racha y los minutos de hoy.
- Retos con amigos y sincronización en la nube.
- Estadísticas por asignatura a lo largo del cuatrimestre.

## 9. Uso de la IA

_(pendiente: revisa y ajusta con tus palabras)_

Se ha usado Claude (Anthropic) como asistente durante el desarrollo:
- Proponer ideas de app y comparar diseños antes de elegir.
- Generar la estructura del proyecto y buena parte del código.
- Montar y renderizar la escena 3D en Blender.
- Resolver errores de compilación y de configuración.
- Probar la app en el emulador y redactar este borrador.

Todo el código se ha revisado, compilado y probado en el emulador.

## Créditos

Ver [CREDITOS.md](CREDITOS.md). Las fotos (Unsplash), los iconos 3D (3dicons), los modelos y texturas (Poly Haven) y las letras (Google Fonts, licencia OFL) son de uso libre. La campana de aviso es un sonido sintetizado para la app.
