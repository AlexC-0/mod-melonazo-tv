# MOD - MELONAZO TV

Aplicación nativa para Android TV, desarrollada como interfaz alternativa para la Xiaomi MiTV-MOOR2. Reúne siete aplicaciones y siete accesos a funciones del televisor en una cuadrícula controlable con la cruceta.

![Marca de MOD - MELONAZO TV](docs/recursos/melonazo.svg)

![Interfaz de MOD - MELONAZO TV 2.0.0-rc.4](docs/recursos/tablero-rc4.png)

## Estado del proyecto

**2.0.0-rc.8 · versionCode 24**. Candidata compilada y firmada, pendiente de instalación y validación física. Incorpora la gestión acotada de transiciones HOME, la restauración de la vista al recrear la actividad y accesos rápidos desde Fuentes y Ajustes. Google TV sigue siendo el Inicio efectivo del firmware de referencia, aunque Android reconoce el rol de Inicio de MOD.

La última instalación verificada corresponde a 2.0.0-rc.7 (versionCode 22). Se comprobó la persistencia del bloqueo de superposiciones de Xiaomi y el salvapantallas de quince minutos. La estabilidad de rc.8 tras arranque y suspensión y el efecto sobre los tiempos físicos del mando quedan pendientes. La desaparición definitiva de los avisos requiere evidencia de uso.

## Funciones

- Cuadrícula de 14 tarjetas, foco inmediato, orden configurable y navegación mediante cruceta, OK y Atrás.
- SmartTube, Stremio, YouTube, Prime Video, HBO Max, Spotify y Downloader.
- TV en directo, canales, guía, consola, fuentes, multimedia y ajustes.
- Selector de fuentes propio, acceso al selector original y rutas HDMI/AV validadas por Android.
- Paneles ligeros de Fuentes y Ajustes con acceso seleccionado desde sus menús. RC.8 admite INPUT y SET dentro de MOD cuando Android entrega el evento a su actividad. La asignación física del firmware está pendiente de validación.
- Caché acotada de iconos locales y redirección de Inicio opcional con consentimiento.
- Diagnóstico temporal de avisos mediante eventos técnicos, con control en Ajustes avanzados y registro privado de capacidad limitada.

## Compatibilidad y requisitos

Dispositivo de referencia Xiaomi MiTV-MOOR2 (`venom`), Android TV 11 / API 30, firmware RTM5.220609.003.2674. Java, JDK 21, SDK 36, Build Tools 35.0.0 y Gradle 8.13 para la compilación local sin dependencias externas de aplicación.

El mando de referencia vuelve al tablero mediante INPUT → Google TV Home cuando la redirección de Inicio está habilitada. La prioridad de HOME permanece bajo control de Android. La compatibilidad con otros modelos requiere comprobación individual.

## Desarrollo y uso

- [Compilación, firma e instalación](docs/COMPILACION.md)
- [Arquitectura, diseño, navegación y recuperación](docs/ARQUITECTURA.md)
- [Validación, tiempos, memoria y límites](docs/VALIDACION.md)
- [Registro de cambios](CHANGELOG.md)

## Recursos y licencias

El código y la marca del proyecto forman parte de este repositorio. La interfaz obtiene los iconos de las aplicaciones instaladas en la televisión. Sus marcas y aplicaciones pertenecen a sus respectivos titulares y aparecen en la captura como parte de la interfaz instalada. Consulta las condiciones de uso de las herramientas de compilación y el estado de licencia del proyecto en la documentación.
