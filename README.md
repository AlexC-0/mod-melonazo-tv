# MOD - MELONAZO TV

Aplicación nativa para Android TV, desarrollada como interfaz alternativa para la Xiaomi MiTV-MOOR2. Reúne siete aplicaciones y siete accesos a funciones del televisor en una cuadrícula controlable con la cruceta.

![Marca de MOD - MELONAZO TV](docs/recursos/melonazo.svg)

![Interfaz de MOD - MELONAZO TV 2.0.0-rc.4](docs/recursos/tablero-rc4.png)

## Estado del proyecto

**2.0.0-rc.9 · versionCode 26**. Candidata instalada y verificada con la firma original. Añade atajos locales mediante pulsación mantenida de OK y Atrás, y trata la transición de HOME durante el encendido dentro del plazo de caducidad existente. Google TV sigue siendo el HOME efectivo del firmware. El propietario confirmó la aparición de MOD tras el reinicio normal y ADB volvió a conectar sin solicitar autorización.

Los paneles propios, las rutas nativas y la conservación del foco se verificaron mediante recorridos automatizados. INPUT y SET físicos conservan las rutas del fabricante. El propietario confirmó el funcionamiento de los dos nuevos atajos locales, la repetición de volumen y el retorno a MOD desde el selector de fuentes. Se mantienen los temporizadores, las animaciones, el bloqueo selectivo de superposiciones y las preferencias. La estabilidad durante varios días y la desaparición definitiva de avisos siguen pendientes de evidencia de uso.

## Funciones

- Cuadrícula de 14 tarjetas, foco inmediato, orden configurable y navegación mediante cruceta, OK y Atrás.
- SmartTube, Stremio, YouTube, Prime Video, HBO Max, Spotify y Downloader.
- TV en directo, canales, guía, consola, fuentes, multimedia y ajustes.
- Selector de fuentes propio, acceso al selector original y rutas HDMI/AV validadas por Android.
- Paneles ligeros de Fuentes y Ajustes. Mantén OK durante un segundo y suelta para Fuentes; mantén Atrás y suelta para Ajustes, desde el tablero. Los atajos se pueden desactivar en Ajustes avanzados → Accesos rápidos del mando. INPUT y SET físicos conservan sus rutas nativas.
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
