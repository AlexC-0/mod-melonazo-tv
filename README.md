# MOD - MELONAZO TV

Interfaz nativa de Android TV para la Xiaomi MiTV-MOOR2. La versión 2.0.0-rc.2 combina siete aplicaciones elegidas y siete accesos rápidos en una pantalla controlable con cruceta.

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

En la rc.2 se confirmó el reinicio normal por el contador de actividad de Android y se observó el tablero ya visible al conectar. La salida del reposo fue observada por el propietario. El acceso desde el selector nativo Google TV Home se comprobó con el mando. La selección efectiva de cada señal HDMI y AV requiere observación adicional.

Durante una reproducción iniciada por el propietario desde SmartTube, el filtro detectó audio activo y permitió conservar el Inicio de Google TV. YouTube Music se desactivó de forma reversible tras comprobar su identidad independiente. YouTube, Ajustes, el selector original de Fuentes y las siete aplicaciones elegidas conservaron sus accesos.

La comparación breve de la rc.2 mostró medianas de espera de Android de 40 ms para volver al tablero y 155 ms para Ajustes, frente a 46 y 181 ms en la rc.1. El PSS conjunto de los dos launchers aumentó durante la sesión. La muestra no permite atribuir una mejora global de rendimiento ni medir la latencia visual.

Proyecto independiente. Las marcas y aplicaciones de terceros pertenecen a sus titulares. La interfaz utiliza los recursos de aplicaciones ya instaladas. El repositorio distribuye el código propio y recursos de marca del proyecto.
