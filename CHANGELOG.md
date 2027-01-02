# Cambios

## 2.0.0-rc.9

- Atajos locales reversibles mediante OK y Atrás mantenidos, con cancelación por pérdida de foco y conservación de las pulsaciones breves.
- Detección acotada de HOME durante la transición de pantalla encendida a estado interactivo, protección de audio y cancelación ante eventos incompatibles.
- Indicadores temporales en memoria para diagnosticar la vinculación, HOME, solicitud y foco, sin contenido de pantalla ni teclas.
- Actualización firmada e instalada con versionCode 26. Recuperación independiente del comportamiento rc.8 con versionCode 27. Verificación de paneles, retornos, preferencias, reinicio y autorización ADB persistente.

## 2.0.0-rc.8

- Agrupación acotada de solicitudes HOME exactas, rechazo de eventos obsoletos y cancelación ante una transición relevante, foco propio, suspensión o desvinculación del servicio.
- Restauración de la configuración de eventos de Accesibilidad al conectar el servicio.
- Conservación del menú, posición de foco y edición de orden al recrear Inicio.
- Acceso directo a los paneles rápidos desde Fuentes y Ajustes y respuesta local a INPUT y SET cuando la actividad recibe esas teclas.
- Nueva medición de dibujo y foco al reutilizar un panel existente.
- Candidata instalada con versionCode 24 y recuperación independiente de rc.7 con versionCode 25, firmadas con el certificado original. Se verificaron los paneles propios, tres retornos consecutivos, las rutas nativas, el reinicio, la suspensión y el salvapantallas de quince minutos. La latencia residual de los controles físicos permanece en evaluación.

## 2.0.0-rc.7

- Registro diagnóstico opcional de ventanas y notificaciones durante el uso de MOD, mediante el servicio de Inicio existente y una lista cerrada de paquetes.
- Caducidad automática por tiempo, capacidad y cambios de arranque o reloj, con restauración del filtro original.
- Control de activación y parada desde Ajustes avanzados y consulta local protegida por DUMP.
- Captura de metadatos técnicos sin acceso al contenido de ventanas, teclas, textos o transmisión externa.
- Verificación real de un evento del selector de fuentes, la expiración y la ausencia de nuevas escrituras tras detener el registro.
- Actualización firmada con versionCode 22 y recuperación del comportamiento rc.6 preparada con versionCode 23.

## 2.0.0-rc.6

- Apertura de las actividades compatibles de Ajustes en la tarea de MOD, con restauración del foco mediante Atrás.
- Reintento único ante una nueva aparición exacta de Google TV tras perder el foco durante el retorno de Inicio.
- Reutilización del estado de color de las filas y consulta de métricas de pantalla una vez por configuración de panel rápido.
- Actualización de la fecha en los eventos pertinentes, manteniendo el reloj independiente.
- Validación de tareas compartidas, retornos consecutivos, selección de fuentes y paneles propios.
- Actualización firmada con versionCode 20 y recuperación del comportamiento rc.5 preparada con versionCode 21.

## 2.0.0-rc.5

- Distinción entre el rol de Inicio concedido y la actividad de HOME resuelta por Android.
- Retorno permitido tras una salida iniciada desde MOD con foco confirmado, dentro del plazo antirrebote de la redirección.
- Reutilización de paneles sin cambios y solicitudes de foco únicamente cuando se necesitan.
- Conservación del foco al regresar de Ajustes, del selector de fuentes y de Downloader mediante recorridos automatizados.
- Pruebas adicionales del retorno rápido y del bloqueo de eventos repetidos.
- Actualización firmada con versionCode 18 y recuperación del comportamiento rc.4 preparada con versionCode 19.

## 2.0.0-rc.4

- Retirada del servicio de filtrado global de INPUT y SET y de sus opciones de activación. Se mantienen los paneles propios y las rutas nativas.
- Reutilización de la caché de siete iconos. Las cargas se invalidan por cambios de paquete, se cancelan al ocultar el tablero y se limitan a una por icono.
- Un solo trabajador bajo demanda, cancelación de entregas pendientes, actualización individual de tarjetas y reutilización de fondos sensibles al foco.
- Cancelación del observador de dibujo del panel rápido y eliminación de escrituras redundantes de preferencias.
- Pruebas de estados de caché, cancelación, foco y compatibilidad de las preferencias.
- Recuperación del foco al volver al primer plano y redistribución del panel.
- Verificación de la estabilidad de la caché, retorno físico y repetición del volumen mantenido.
- Validación de la selección lógica AV, HOME lógico, arranque normal y persistencia de los estados protegidos.
- Empaquetado reproducible con fechas ZIP fijas.

## 2.0.0-rc.3

- Paneles ligeros de Fuentes y Ajustes rápidos como actividades independientes.
- Opciones de INPUT y SET por separado, con consentimiento mediante Accesibilidad y recuperación del mando original.
- Medición del primer dibujo y foco del panel sin consultar contenido de otras ventanas.
- Cancelación de las cargas pendientes de iconos cuando el tablero deja de ser visible.
- Revisión selectiva de WebContent de Xiaomi y conservación de componentes de televisión protegidos.
- Prueba física de ambos accesos rápidos y recuperación de INPUT y SET originales al detectar un fallo de repetición del volumen mantenido.
- Reinicio normal verificado con arranque de MOD y persistencia de la desactivación reversible de WebContent.

## 2.0.0-rc.2

- Separación de la reserva del selector nativo respecto al retorno de Inicio.
- Control de aperturas duplicadas con confirmación de foco y un único reintento ante otro evento exacto.
- Códigos efímeros de diagnóstico del servicio, sin información de pantalla o teclas.
- Cuatro retornos lógicos verificados en la versión corregida desde Ajustes, YouTube y Spotify.
- Ruta física mediante Fuentes y Google TV Home comprobada en el dispositivo.
- Arranque tras reinicio normal verificado y protección de audio activo comprobada desde SmartTube.
- Desactivación reversible de YouTube Music verificada sin perder accesos esenciales.

## 2.0.0-rc.1

- Identidad visual MOD - MELONAZO TV y paleta verde crema.
- Tablero nativo de 14 tarjetas con foco por columna.
- Ordenación persistente con edición cancelable y selección de HDMI favorito.
- Iconos locales acotados, actualización al cambiar paquetes y foco inmediato.
- Accesos de recuperación y redirección existentes conservados.
- Actualización instalada y verificada con la identidad y firma anteriores.
- Pruebas de preferencias, foco y retorno realizadas en la TV. El retorno lógico funcionó en la repetición tras un primer fallo desde YouTube.

## 1.1.0

- Panel de fuentes propio.
- Servicios opcionales de redirección de Inicio y Fuentes independientes.
- Recuperación desde la interfaz y el ordenador.
