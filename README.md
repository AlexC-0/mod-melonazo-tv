# MOD - MELONAZO TV

Aplicación nativa para Android TV, desarrollada como interfaz alternativa para la Xiaomi MiTV-MOOR2. Reúne siete aplicaciones y siete accesos a funciones del televisor en una cuadrícula controlable con la cruceta.

![Marca de MOD - MELONAZO TV](docs/recursos/melonazo.svg)

![Captura real del tablero de MOD - MELONAZO TV rc.4 en la televisión de referencia](docs/recursos/tablero-rc4.png)

## Estado del proyecto

**2.0.0-rc.4 · versionCode 16**. Esta versión conserva la identidad, firma y preferencias de la instalación existente. El firmware y el Inicio técnico de Google TV permanecen disponibles. El retorno a MOD utiliza las rutas del sistema y la redirección opcional consentida en Accesibilidad.

La versión es una candidata de entrega local. Los avisos promocionales del firmware pueden reaparecer y su origen exacto sigue sin atribuirse. La estabilidad de la navegación está comprobada, y el ahorro global de memoria permanece sin demostrar.

## Funciones

- Cuadrícula de 14 tarjetas, foco inmediato, orden configurable y navegación mediante cruceta, OK y Atrás.
- SmartTube, Stremio, YouTube, Prime Video, HBO Max, Spotify y Downloader.
- TV en directo, canales, guía, consola, fuentes, multimedia y ajustes.
- Selector de fuentes propio, acceso al selector original y rutas HDMI/AV validadas por Android.
- Paneles ligeros de Fuentes y Ajustes disponibles desde MOD; las teclas físicas INPUT y SET conservan su asignación nativa.
- Caché acotada de iconos locales y redirección de Inicio opcional con consentimiento.

## Compatibilidad y requisitos

Dispositivo de referencia Xiaomi MiTV-MOOR2 (`venom`), Android TV 11 / API 30, firmware RTM5.220609.003.2674. Java, JDK 21, SDK 36, Build Tools 35.0.0 y Gradle 8.13 para la compilación local sin dependencias externas de aplicación.

El mando de referencia vuelve al tablero mediante INPUT → Google TV Home cuando la redirección de Inicio está habilitada. La prioridad de HOME permanece bajo control de Android. La compatibilidad con otros modelos requiere comprobación individual.

## Desarrollo y uso

- [Compilación, firma e instalación](docs/COMPILACION.md)
- [Arquitectura, diseño, navegación y recuperación](docs/ARQUITECTURA.md)
- [Validación, tiempos, memoria y límites](docs/VALIDACION.md)
- [Preparación del repositorio para portfolio](docs/PUBLICACION.md)
- [Registro de cambios](CHANGELOG.md)

## Recursos y licencias

El código y la marca del proyecto forman parte de este repositorio. La interfaz obtiene los iconos de las aplicaciones instaladas en la televisión. Sus marcas y aplicaciones pertenecen a sus respectivos titulares y aparecen en la captura como parte de la interfaz instalada. Consulta las condiciones de uso de las herramientas de compilación y el estado de licencia del proyecto en la documentación.
