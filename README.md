# MOD - MELONAZO TV

Interfaz nativa de Android TV para la Xiaomi MiTV-MOOR2. La versión 2.0.0-rc.4 combina siete aplicaciones elegidas y siete accesos rápidos en una pantalla controlable con cruceta.

![Marca del proyecto](docs/recursos/melonazo.svg)

## Funciones

- Cuadrícula de dos filas y siete columnas con alto contraste y foco inmediato.
- Orden configurable de las aplicaciones y HDMI favorito para la consola.
- Selector de fuentes propio, acceso a Live TV y menús nativos.
- Paneles ligeros de Fuentes y Ajustes disponibles desde MOD, con INPUT y SET originales en el mando.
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

La rc.3 permitió probar paneles de MOD mediante las teclas físicas INPUT y SET tras consentimiento en Accesibilidad. El panel delega las entradas y configuraciones reales en los componentes nativos. Los tiempos de dibujo y foco se registraron en memoria a partir del instante del evento de tecla. La navegación por los submenús del fabricante conserva su propia latencia.

En la prueba física, el propietario percibió una mejora en ambos paneles iniciales. Android registró 90 ms para INPUT y 34 ms para SET hasta dibujo y foco. La comprobación posterior detectó que el volumen dejaba de repetirse al mantener pulsadas sus teclas. Se recuperó la asignación original de INPUT y SET. Los paneles siguen disponibles desde MOD. En el recorrido de prueba, las medianas de espera comunicadas por Android fueron 35 ms para el tablero y 158 ms para Ajustes. El PSS conjunto fue 124,18 MiB frente a 94,14 MiB en la referencia rc.2 de esa sesión, y descendió a 116,02 MiB tras reposo. La reducción sostenida de memoria sigue pendiente de demostración.

Tras un reinicio normal confirmado por el contador de actividad (62,56 s), MOD estaba en primer plano y WebContent continuaba desactivado. Los 20 componentes protegidos y las 27 exclusiones de limpieza permanecieron habilitados. El PSS conjunto fue 68,81 MiB en la lectura inmediatamente posterior al arranque. Esta lectura corresponde a una carga diferente de la prueba de navegación. La captura puntual no detectó carteles, y su origen sigue pendiente de confirmación.

La rc.4 retira el servicio de filtrado global de teclas debido a la incompatibilidad confirmada con la repetición del volumen en el firmware de referencia. Los paneles rápidos se abren desde la interfaz de MOD, que conserva la ruta de Fuentes original. Las cargas de iconos se realizan al llegar o cambiar el paquete, con caché acotada y cancelación de solicitudes obsoletas. Se reduce también la recreación de fondos de foco y el redibujo de la fecha.

La prueba física de rc.4 conservó el retorno mediante INPUT → Google TV Home. La estimación visual del propietario pasó de unos dos segundos por menú nativo en rc.3 a alrededor de un segundo o menos. La solicitud directa de INPUT por Android registró 322 ms antes y 337 ms después. La actividad original de SET no se abrió directamente mediante el intent probado. La traza acotada ofreció marcadores genéricos de la política de teclas, sin códigos que permitan asociarlos a pulsaciones individuales. La mejora percibida puede depender de las condiciones del sistema y su causa exacta permanece indeterminada.

El propietario observó de nuevo un cartel flotante en rc.3 antes de la actualización, aun con WebContent desactivado. La ventana había desaparecido al realizar la consulta puntual. Se conservaron las protecciones y el estado de limpieza existente. Queda pendiente identificar el origen exacto del aviso.

La primera compilación rc.4 (versionCode 14) perdió la confirmación de foco durante el segundo recorrido. El retroceso firmado a rc.3 (versionCode 15) se instaló y verificó automáticamente. La revisión rc.4 (versionCode 16) añade la recuperación del foco al volver al primer plano y conserva la redistribución del panel. La actualización corregida completó los dos recorridos, mantuvo las preferencias y el propietario confirmó el retorno y la repetición del volumen. En esta revisión, la apertura directa de INPUT por Android registró 362 ms y el lanzamiento durante el retorno físico registró 304 ms. Ambos indicadores excluyen parte de la latencia perceptible del mando.

### Comparación de memoria de la revisión 16

PSS en MiB, con dos recorridos equivalentes por tarjetas, Fuentes, Ajustes y vistas rápidas, y el mismo reposo.

| Momento | RC.3 MOD | RC.3 Google TV | RC.3 total | RC.4 MOD | RC.4 Google TV | RC.4 total |
|---|---:|---:|---:|---:|---:|---:|
| Inicial | 18,67 | 64,57 | 83,24 | 36,11 | 86,14 | 122,25 |
| Vuelta 1 | 24,90 | 64,44 | 89,34 | 32,51 | 84,98 | 117,49 |
| Vuelta 2 | 25,06 | 65,16 | 90,22 | 32,62 | 84,97 | 117,59 |
| Reposo | 24,17 | 64,10 | 88,27 | 31,92 | 85,38 | 117,30 |

La referencia se realizó tras unos 18 minutos de actividad del sistema y la revisión 16 tras unas 13 horas. La instalación reinició naturalmente el proceso propio. El PSS absoluto de rc.4 es mayor; durante su prueba se mantuvo estable entre vueltas y descendió tras el reposo. Se observaron una actividad y 30 vistas en reposo, y exactamente siete cargas de iconos con 580 608 bytes de caché. Los valores avalan la reducción del trabajo repetido, pero siguen siendo insuficientes para demostrar ahorro global sostenido.

Proyecto independiente. Las marcas y aplicaciones de terceros pertenecen a sus titulares. La interfaz utiliza los recursos de aplicaciones ya instaladas. El repositorio distribuye el código propio y recursos de marca del proyecto.
