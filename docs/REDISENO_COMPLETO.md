# Focus — Rediseño Midnight & Lavender

## Dirección visual

El rediseño adopta una estética de productividad sobria: fondo midnight casi negro, superficies mate en grafito violáceo, lavanda apagada como acento y tipografía sans serif del sistema. Se eliminan los contornos permanentes y los efectos decorativos que competían con el contenido.

## Cambios de interfaz

- **Inicio:** jerarquía tipográfica más clara, resumen de estudio como elemento principal, racha y récord presentados sin tarjetas redundantes, progreso semanal compacto y asignaturas en filas de mayor tamaño.
- **Sesión:** anillo de progreso más amplio, trazo más fino, indicador animado en el extremo del progreso, tiempo con mayor presencia y etiquetas de fase más legibles. Se conserva el comportamiento del sensor y el gesto para terminar.
- **Detalle de asignatura:** cabecera horizontal con icono, nombre y descripción, seguida de progreso semanal, métricas e historial.
- **Perfil:** cabecera de usuario más ligera, gráfico semanal protagonista, logros en filas sin cajas innecesarias y ajustes del temporizador integrados. Se mantiene la edición de duraciones, el restablecimiento, cierre de sesión y borrado de cuenta.
- **Componentes comunes:** superficies mate sin bordes constantes, navegación inferior más compacta y acento lavanda consistente.

## Animación

Se mantienen las animaciones de progreso y contenido existentes. Se añade un marcador animado al extremo del anillo de sesión y se suaviza la selección de la navegación. No se altera la lógica temporal ni la detección de orientación del dispositivo.

## Ámbito funcional

Los cambios se concentran en UI, tema y componentes visuales. Se conservan ViewModels, repositorios, Room, preferencias, navegación y sensores.

## Verificación

No se pudo completar `:app:compileDebugKotlin` en este entorno porque Gradle Wrapper necesita descargar Gradle 9.5.1 desde `services.gradle.org` y no hay conexión DNS disponible. Es necesario sincronizar y compilar en Android Studio antes de dar por validado el APK.
