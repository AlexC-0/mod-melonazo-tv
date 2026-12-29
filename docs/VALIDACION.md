# Validación en el dispositivo de referencia

## Antecedentes y mediciones de desarrollo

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

## Validación final de la candidata rc.4

Se conservó la misma APK firmada y el versionCode 16. La compilación offline se repitió dos veces tras fijar los tiempos de las entradas ZIP generadas por el JDK. Las dos APK sin firmar coincidieron byte a byte; sus ocho entradas coinciden con la APK firmada, descontando las tres entradas propias de firma. La normalización del empaquetado no modifica el contenido ejecutable instalado.

### Avisos del fabricante

Se verificó que WebContent y YouTube Music continuaban desactivados. En una observación activa de 102 segundos y siete muestras no se detectaron nuevas ventanas emergentes ni eventos de aviso atribuibles a los paquetes examinados. Se observaron únicamente los canales `max` de `com.mitv.tvhome.atv` (importancia 1) y `NotificationCenterControlChannel` de Google TV (importancia 2). El cartel ya había reaparecido en una sesión anterior y desapareció antes de que se pudiera identificar su ventana.

El receptor `PushTriggerReceiver` de Xiaomi aparece asociado a disparadores push y eventos generales del sistema. Con esos datos es imposible acreditar un uso exclusivamente publicitario. La consulta de ayuda de `cmd notification` de esta compilación ofreció funciones de burbujas y aplazamiento, sin una orden de cambio individual de importancia de canal. Se conservaron todos los componentes y los estados de limpieza. [Implementación de comandos de notificación de Android 11](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-30/%2B/refs/heads/androidx-room-release/com/android/server/notification/NotificationShellCmd.java).

La observación puntual utiliza metadatos de ventanas, UID y canales y eventos filtrados en el propio dispositivo. El comprobador local a demanda se mantiene fuera del repositorio con el resto de los diarios privados. Los trabajos de otros propietarios del modelo se utilizaron como contexto de compatibilidad; cada intervención se condicionó a la evidencia de esta unidad. [Referencia comunitaria del modelo y firmware](https://cleanyourtv.tools/tvs/xiaomi/mitv-moor2/).

### Métricas automatizadas

| Indicador | Resultado |
|---|---:|
| Solicitud local → dibujo y foco, panel propio INPUT | 109 ms |
| Solicitud local → dibujo y foco, panel propio SET | 95 ms |
| Lanzamiento de la actividad nativa de INPUT, evento ADB | 427 ms |
| Lanzamiento de la actividad nativa de SET, evento ADB | 332 ms |
| Duración del comando ADB para INPUT | 1 213 ms |
| Duración del comando ADB para SET | 1 201 ms |

Las mediciones de lanzamiento proceden del registro de Android; la duración del comando depende también del transporte y del procesamiento de ADB. Las dos actividades nativas fueron reconocidas. Una consulta complementaria del volcado general de ventanas confirmó el foco del selector INPUT; el foco del panel SET quedó sin acreditar. La respuesta desde la pulsación física hasta la imagen visible no se vuelve a medir mediante esos eventos. No se repitió la comparación de RAM porque no existía evidencia de otra intervención de rendimiento material. [Documentación de dumpsys](https://developer.android.com/tools/dumpsys).

Se acreditó la resolución de las siete aplicaciones, TV en directo, canales, guía y las cuatro entradas. Una selección automatizada de AV desde Fuentes de MOD abrió Live TV y produjo una sesión lógica del identificador AV. La presencia de imagen o audio de un dispositivo conectado queda fuera de esta comprobación.

### Arranque y funcionamiento

Se verificaron los paneles propios, cruceta, OK, Atrás y el retorno por el evento lógico HOME inyectado desde Ajustes. Se confirmó el foco de MOD antes de realizar otra apertura explícita. UI Automator no permitió identificar el nodo exacto de Google TV Home para seleccionar esa opción automáticamente. El retorno físico mediante esa ruta y la repetición mantenida del volumen ya habían sido confirmados por el propietario con la revisión 16.

Con la TV en el tablero y sin reproducción reconocida se realizó un reinicio normal. Al reconectar, el contador de actividad era de 57,05 segundos y MOD estaba visible antes de cualquier apertura explícita. Los 20 componentes protegidos y 27 exclusiones permanecieron habilitados; las tres escalas eran 0,5x y WebContent y YouTube Music seguían desactivados. Las preferencias coincidieron. Las conexiones ADB se cerraron y se verificó la ausencia del destino al terminar.

Los ensayos locales de foco, preferencias, caché y redirección se completaron. También se comprobó la firma de la APK de recuperación, la restauración independiente por simulación y las reglas de selección de limpieza. La recuperación anterior de la revisión 14 a rc.3 ya se había ejecutado físicamente, y se conserva la APK superior para la revisión 16.

La [captura real del tablero](recursos/tablero-rc4.png) fue obtenida desde la revisión 16 después del reinicio, con MOD en primer plano y sin ventanas superpuestas detectadas. El PNG de 1920 × 1080 se verificó mediante los CRC de todos sus bloques tras retirar un prefijo técnico del transporte. La revisión visual confirmó la ausencia de cuentas, avisos y datos personales.
