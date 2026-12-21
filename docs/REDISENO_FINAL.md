# Focus — revisión visual final

## Objetivo
Unificar la interfaz con una identidad visual consistente y legible, manteniendo la arquitectura y el comportamiento existentes.

## Sistema visual
- Fondo azul tinta profundo y superficies elevadas azul pizarra.
- Coral como acento principal; verde menta reservado para descansos.
- Contraste reforzado en superficies, bordes y elementos secundarios.
- Tipografía Sans Serif del sistema Android para evitar sustituciones de glifos y problemas con tildes en español.
- Componentes con radios consistentes, borde sutil y elevación moderada.

## Pantallas y componentes
- Inicio: jerarquía del resumen, etiquetas y progreso de asignaturas.
- Perfil: encabezado de progreso, gráfico semanal, estadísticas y ajustes del temporizador.
- Detalle: espacio inferior adicional para que la navegación flotante no tape el contenido.
- Sesión: se conserva el anillo animado, el cambio de color por fase, la cuenta atrás y los avisos del sensor.
- Componentes compartidos: superficies, navegación, tarjetas, barras de progreso y campos de formulario.

## Comportamiento preservado
No se han modificado ViewModels, repositorios, entidades Room, reglas de Pomodoro, sensores, permisos, notificaciones ni navegación.

## Verificación
Se ha comprobado el contenido fuente en UTF-8 y se han revisado los cambios. La compilación Android no pudo ejecutarse en este entorno porque Gradle Wrapper necesita descargar Gradle 9.5.1 y no hay conexión con services.gradle.org. Ejecutar `./gradlew assembleDebug` en Android Studio para la validación final.
