# Arquitectura y uso

- `InicioActivity` gestiona preferencias, menús y apertura de destinos.
- `Tablero` dibuja tarjetas nativas reutilizables, fecha y hora.
- `Navegacion` y `Preferencias` contienen la lógica de posición, orden y migración.
- `Rutas` concentra las actividades del fabricante, las siete aplicaciones y el selector de entradas. La entrada directa se valida en TvInputManager antes de solicitarla.
- `Redireccion` usa eventos de cambio de actividad y requiere consentimiento desde Accesibilidad. `FiltroEventos` limita destinos y repeticiones.
- `EstadoIcono` controla la revisión y validez de la carga de cada icono. Cada resultado se acepta únicamente si coincide con la solicitud vigente.

El paquete estable es `es.inicio7.tv`. La actualización conserva el componente `.InicioActivity` y el almacén de preferencias `vista`.

## Diseño

El tablero se dibuja en una cuadrícula de siete columnas por dos filas. Las tarjetas conservan la posición de foco mediante cambios inmediatos de contorno y una paleta verde y crema sobre fondo oscuro. Las dimensiones se escalan al área de pantalla disponible. Las preferencias conservan el orden de las aplicaciones y el puerto HDMI elegido. La marca, los pictogramas y las vistas de los paneles se dibujan con recursos propios.

## Uso

La cruceta mantiene la columna al cambiar de fila. OK abre la tarjeta. Atrás cierra el panel. En Ajustes, Ordenar aplicaciones permite elegir una aplicación, moverla y confirmar con OK. Atrás cancela la edición. HDMI de Consola guarda el identificador de entrada elegido sin cambiar la señal. Fuentes permite volver al tablero y elegir las entradas.

La función de Inicio mediante redirección depende del firmware y del permiso de Accesibilidad que el usuario concede manualmente. El servicio escucha únicamente la actividad exacta de Inicio de Google TV. La alternativa de Fuentes escucha únicamente el selector nativo y se activa de forma independiente.

En la Xiaomi de referencia, el selector original de Fuentes ofrece Google TV Home. Seleccionarlo con OK permite volver a MOD - MELONAZO TV cuando la redirección de Inicio está habilitada. La comprobación física coincidió con la actividad en primer plano. El mando de esa unidad carece de tecla HOME. El resolver técnico mantiene Google TV.

El servicio registra en memoria únicamente un código de decisión y un contador de solicitudes. Un segundo evento exacto y reciente puede reintentar una apertura pendiente una sola vez. La llegada del tablero al foco cancela ese reintento. Los filtros de reposo, bloqueo y audio activo siguen vigentes.

Después de un reinicio normal del dispositivo de referencia, el tablero estaba en primer plano antes de cualquier apertura explícita desde ADB. La salida del reposo fue observada por el propietario. Google TV conserva su prioridad en el sistema.

La prueba con audio activo en SmartTube produjo el código AUDIO y conservó Google TV cuando el propietario eligió Google TV Home. El servicio mantuvo su contador de aperturas. Las pruebas sin reproducción desde Ajustes, YouTube y Spotify sí abrieron el tablero.

La limpieza selectiva se realiza fuera de la aplicación con un diario privado. YouTube Music se acreditó como aplicación separada con UID propio y se desactivó para el usuario principal tras verificar las rutas esenciales. En rc.3 se intervino individualmente sobre `com.xm.webcontent`, con UID propio, actividades WebView y sin dependencias declaradas detectadas en los componentes críticos examinados. Se conserva el estado original de habilitación de ambos paquetes para restaurarlo. Xiaomi TV+ y `com.mitv.tvhome.atv` forman parte de las protecciones, y se conservaron. La procedencia exacta de los avisos flotantes todavía debe confirmarse al observar uno.

La rc.3 incorpora `PanelRapidoActivity`, una ventana de diálogo ligera que emplea las rutas existentes de Fuentes y Ajustes. Se puede abrir desde Ajustes avanzados → Accesos rápidos del mando sin activar ningún servicio adicional.

La prueba del servicio de filtrado global opcional en rc.3 alteró la repetición nativa del volumen mantenido. En rc.4 se elimina ese servicio del manifiesto y del código. INPUT y SET se entregan a la política original del fabricante; los paneles ligeros son accesibles desde MOD. La opción de panel SET intenta la actividad de Xiaomi y avisa cuando es necesario recurrir a Ajustes generales. El panel rápido mide la duración desde la solicitud local hasta dibujo y foco, y esta métrica es distinta de la latencia del mando.

El trabajador de iconos es único por actividad, con cierre automático del hilo inactivo. Los eventos de modificación de paquetes invalidan únicamente el recurso afectado, incluso si el tablero está oculto. Las tareas obsoletas y sus entregas se cancelan al detener la actividad y la caché conserva siete bitmaps de 144 × 144 como máximo. Los indicadores internos permiten comprobar las solicitudes realizadas y los bytes de la caché. Los fondos sensibles al foco se crean una vez por fila.

La revisión 16 vuelve a comprobar el foco de la tarjeta o fila correspondiente cuando la ventana recupera el primer plano. Se mantiene la solicitud de redistribución del panel y la actualización de zona horaria del formateador de fecha. Con el recorrido físico y automatizado descrito en [Validación](VALIDACION.md) se acreditaron siete cargas de iconos y una actividad al terminar el reposo. La causa precisa de la demora nativa y la identidad del propietario de la barra de volumen siguen indeterminadas con las consultas de lectura admitidas.

## Recuperación

En Ajustes avanzados, Pausar redirecciones detiene los servicios de Inicio y Fuentes. Recuperar Google TV pide confirmación y recupera su pantalla. El selector oficial gestiona la preferencia del Inicio. Si la aplicación falla, desactiva los servicios propios desde Accesibilidad del sistema. El rescate específico de una unidad utiliza su copia y su registro privado, mantenidos fuera del repositorio.

Para volver a una versión anterior, recompila su código con un versionCode superior al instalado y firma con el certificado original. Conserva los datos de la app. El comportamiento de arranque, reposo y las entradas físicas depende del dispositivo y requiere comprobación individual.
