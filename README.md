# MOD - MELONAZO TV

Interfaz nativa de Android TV para la Xiaomi MiTV-MOOR2. La versión 2.0.0-rc.1 combina siete aplicaciones elegidas y siete accesos rápidos en una pantalla controlable con cruceta.

![Marca del proyecto](docs/recursos/melonazo.svg)

## Funciones

- Cuadrícula de dos filas y siete columnas con alto contraste y foco inmediato.
- Orden configurable de las aplicaciones y HDMI favorito para la consola.
- Selector de fuentes propio, acceso a Live TV y menús nativos.
- Carga asíncrona de iconos de las aplicaciones instaladas y caché acotada.
- Redirección de Inicio opcional mediante Accesibilidad con consentimiento local.

## Compatibilidad

Java, Android TV 11 / API 30. El firmware de referencia es RTM5.220609.003.2674 para `venom`. Google TV sigue disponible y Android puede conservarlo como destino técnico de HOME incluso cuando MOD - MELONAZO TV posee el rol de Inicio. La redirección se limita a la actividad principal de Google TV. Los accesos HDMI dependen de los identificadores de entrada presentes en el dispositivo.

## Documentación

- [Compilación y firma](docs/COMPILACION.md)
- [Arquitectura, uso y recuperación](docs/ARQUITECTURA.md)
- [Registro de cambios](CHANGELOG.md)

## Validación de la release candidate

La actualización de la versión 1.1.0 a 2.0.0-rc.1 se verificó en el dispositivo de referencia con el mismo identificador y certificado. Se comprobaron la navegación de la cuadrícula, reconocimiento de las siete aplicaciones, guardar y cancelar la ordenación, el panel de fuentes, el selector de HDMI sin cambiar de señal, Ajustes y acceso a recuperación. El regreso mediante el evento lógico HOME desde Ajustes y YouTube funcionó en la repetición de la prueba. El primer intento desde YouTube no regresó al tablero.

El arranque, la salida del reposo y las entradas físicas quedan pendientes de validación.

Proyecto independiente. Las marcas y aplicaciones de terceros pertenecen a sus titulares. La interfaz utiliza los recursos de aplicaciones ya instaladas. El repositorio distribuye el código propio y recursos de marca del proyecto.
