# Arquitectura y uso

MOD - MELONAZO TV es una aplicación nativa Java para Android TV. Utiliza el paquete `es.inicio7.tv`, la actividad `.InicioActivity` y el almacén de preferencias `vista`.

## Componentes

- `InicioActivity` gestiona preferencias, menús y apertura de destinos.
- `Tablero` dibuja tarjetas, paneles, fecha y hora.
- `Navegacion` y `Preferencias` gestionan posición, orden y migración.
- `Rutas` resuelve aplicaciones, ajustes y entradas del fabricante. Las actividades de Ajustes con modo de lanzamiento estándar o singleTop se abren en la tarea de MOD para conservar el destino de Atrás. Las otras rutas mantienen sus tareas independientes. La entrada directa se valida mediante TvInputManager antes de solicitarla.
- `PanelRapidoActivity` presenta los paneles de Fuentes y Ajustes mediante una ventana ligera.
- `Redireccion` utiliza eventos de cambio de actividad y requiere consentimiento en Accesibilidad. `FiltroEventos` limita destinos, eventos obsoletos y repeticiones; `TransicionInicio` agrupa solicitudes exactas con una única transición cancelable. `AtajoPanel` interpreta las dos teclas de acceso rápido entregadas a la actividad propia.
- `EstadoIcono` controla la validez de las solicitudes de carga y permite descartar resultados obsoletos.

## Interfaz

La cuadrícula de siete columnas y dos filas adapta sus dimensiones al área de pantalla. El foco utiliza cambios inmediatos de contorno y una paleta verde y crema sobre fondo oscuro. Los pictogramas, la marca y las vistas de los paneles emplean recursos propios.

La cruceta mantiene la columna al cambiar de fila. OK abre la tarjeta y Atrás cierra el panel. En Ajustes, **Ordenar aplicaciones** permite mover una aplicación y confirmar con OK. Atrás cancela la edición. **HDMI de Consola** guarda el puerto preferido sin cambiar la señal. Fuentes permite volver al tablero, acceder a TV en directo y elegir HDMI o AV.

En rc.8, las opciones **Vista rápida de Fuentes** y **Vista rápida de Ajustes** reciben el foco inicial al abrir sus menús. También se mantienen disponibles en **Ajustes avanzados → Accesos rápidos del mando**. La actividad propia admite las teclas Android TV INPUT y SETTINGS si las recibe con foco, y consume únicamente esos eventos locales. La política del firmware determina si las teclas físicas llegan a la aplicación. El panel SET intenta abrir la actividad original y recurre a Ajustes generales cuando aquella no está disponible.

Desde rc.9, el tablero ofrece pulsaciones mantenidas de OK y Atrás para abrir los paneles propios de Fuentes y Ajustes al soltar. El umbral es 600 ms o la indicación de pulsación larga de Android. Se cancelan ante otra tecla o pérdida de foco. La opción reversible se encuentra en Ajustes avanzados; las pulsaciones breves conservan su comportamiento. El tratamiento se limita a la actividad visible y no solicita filtrado global.

## Integración con Android TV

La redirección de Inicio acepta únicamente eventos exactos de la actividad principal de Google TV. El servicio independiente de Fuentes se limita al selector nativo. Ambos requieren consentimiento explícito mediante Accesibilidad. Las comprobaciones de reposo, bloqueo y audio activo condicionan la apertura.

En rc.8, una solicitud exacta de HOME inicia una ventana de asentamiento de 220 ms, con límite total de 400 ms y caducidad del evento de 800 ms. El filtro amplía temporalmente su lista a las aplicaciones elegidas y rutas nativas conocidas para cancelar la transición cuando aparece otra actividad. Solo se conserva la marca temporal del evento HOME; los demás eventos se utilizan para cancelar sin almacenar sus datos. Se cancela también al recuperar foco propio, abrir una ruta voluntaria, suspender la pantalla o desvincular el servicio. No hay sondeos ni reintentos ilimitados. La vinculación restaura el filtro efectivo y la suspensión invalida eventos anteriores. La reanudación requiere una aparición exacta de HOME: una pantalla encendida o un servicio conectado por sí solos no autorizan abrir MOD. El comportamiento ante eventos que el firmware no entrega continúa condicionado a la validación física.

RC.9 permite diferir una solicitud HOME actual exclusivamente si la pantalla está encendida y el estado interactivo aún no se ha establecido, con comprobaciones a 50 ms dentro de la caducidad original de 800 ms. Las condiciones de seguridad se vuelven a verificar antes de solicitar MOD. El servicio publica contadores técnicos acotados y marcas monotónicas en memoria para distinguir vinculación, evento, solicitud y foco.

En el dispositivo de referencia, el selector original de Fuentes ofrece Google TV Home. Al seleccionarlo con OK, la redirección de Inicio permite regresar a MOD - MELONAZO TV. La resolución técnica de HOME permanece a cargo de Google TV. Los servicios mantienen únicamente códigos de decisión y contadores de solicitudes en memoria. Un segundo evento exacto y reciente puede reintentar una apertura pendiente una vez. Si el tablero adquiere el foco y lo pierde durante los dos segundos posteriores a una solicitud de Inicio, una nueva aparición exacta de Google TV puede utilizar ese mismo reintento. Fuentes conserva su plazo de reintento anterior. Tras confirmar el foco y solicitar correctamente la apertura de una actividad externa desde MOD, un evento posterior y exacto de Inicio puede aceptar un regreso dentro del plazo antirrebote. La excepción se consume al solicitar el retorno y se cancela al recuperar el foco. La interfaz distingue el rol de Inicio registrado de la actividad HOME que resuelve Android. En Android 11, el comando de sistema `set-home-activity` concede ese mismo rol mediante el servicio de roles ([implementación de Android 11](https://android.googlesource.com/platform/frameworks/base/+/android11-release/services/core/java/com/android/server/pm/PackageManagerShellCommand.java)).

El filtrado global de teclas se retiró al comprobar su incompatibilidad con la repetición nativa del volumen en el firmware de referencia. Los paneles propios continúan disponibles mediante la interfaz.

## Diagnóstico temporal de avisos

El diagnóstico de avisos puede activarse y detenerse en Ajustes avanzados. La observación utiliza el servicio de Inicio existente, con los campos dinámicos de configuración de [AccessibilityService](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService#setServiceInfo(android.accessibilityservice.AccessibilityServiceInfo)). Durante un periodo activo y mientras MOD está visible, el filtro se amplía a una lista cerrada de diez paquetes pertinentes y a eventos de cambio de ventana y notificación. Al ocultarse MOD o iniciar voluntariamente una actividad externa se recupera el filtro habitual. El servicio de Fuentes conserva su configuración.

Cada registro contiene instante, tipo, paquete, clase técnica admitida y estado de visibilidad de MOD. Los retornos normales de Google TV y los eventos repetidos se filtran. La capacidad está limitada a 64 eventos y 32 KiB por periodo, con una duración máxima de 24 horas. La caducidad se comprueba por reloj, tiempo transcurrido y arranque, y la desactivación del servicio detiene el diagnóstico. Un único aviso temporizado restaura el filtro sin sondeos.

El registro se conserva en las preferencias privadas de la aplicación. La consulta y el control local utilizan un receptor explícito protegido por el permiso de sistema DUMP. El registro anterior permanece hasta que se acredite su archivo antes de comenzar otro periodo. La aplicación conserva sus capacidades de accesibilidad originales y carece de acceso al contenido de ventanas, filtrado de teclas, capturas de pantalla y permisos de red.

## Gestión de recursos

Un trabajador por actividad carga los iconos y termina su hilo cuando queda inactivo. Los cambios de paquetes invalidan únicamente el recurso afectado, incluso con el tablero oculto. Las tareas obsoletas se cancelan al detener la actividad. La caché conserva un máximo de siete bitmaps de 144 × 144 píxeles. Los fondos sensibles al foco se crean una vez por fila.

Cuando la ventana recupera el primer plano se verifica el foco correspondiente. Las solicitudes se omiten cuando la vista de destino ya tiene el foco y las pendientes se cancelan al pausar la actividad. Los paneles conservan sus filas y contenido cuando la información coincide. Las aperturas duplicadas del mismo modo rápido reutilizan la vista existente y reinician la comprobación de dibujo y foco para la nueva solicitud. El estado de menú y foco se conserva mediante el estado de instancia de Inicio; la personalización confirmada permanece en las preferencias privadas. Los paneles comparten un estado de color para sus filas y consultan las métricas de pantalla una vez por configuración. El reloj actualiza los minutos y la fecha se recalcula al mostrar el tablero, cambiar de fecha, hora o zona horaria. Las [comprobaciones funcionales y de rendimiento](VALIDACION.md) documentan los resultados y sus límites.

## Limpieza selectiva

La limpieza reversible se gestiona mediante herramientas locales independientes y registros de estado. En el dispositivo de referencia se verificó la desactivación de YouTube Music y WebContent (`com.xm.webcontent`) tras comprobar la identidad de los paquetes y las rutas esenciales. Se conserva su estado original de habilitación para restaurarlo. Xiaomi TV+ y `com.mitv.tvhome.atv` permanecen protegidos. La procedencia de los avisos flotantes del firmware sigue indeterminada.

## Recuperación

En Ajustes avanzados, **Pausar redirecciones** detiene los servicios de Inicio y Fuentes. **Recuperar Google TV** solicita confirmación y abre su pantalla. El selector oficial gestiona la preferencia del Inicio. Si MOD no responde, pueden desactivarse sus servicios desde Accesibilidad del sistema.

La recuperación de cada instalación utiliza su respaldo y registro de modificaciones. Para actualizar o recuperar una versión anterior, se conserva el identificador de paquete y el certificado de firma y se emplea un versionCode superior al instalado. Las preferencias de la aplicación permanecen disponibles.
