# Arquitectura y uso

- `InicioActivity` gestiona preferencias, menús y apertura de destinos.
- `Tablero` dibuja tarjetas nativas reutilizables, fecha y hora.
- `Navegacion` y `Preferencias` contienen la lógica de posición, orden y migración.
- `Rutas` concentra las actividades del fabricante, las siete aplicaciones y el selector de entradas. La entrada directa se valida en TvInputManager antes de solicitarla.
- `Redireccion` usa eventos de cambio de actividad y requiere consentimiento desde Accesibilidad. `FiltroEventos` limita destinos y repeticiones.

El paquete estable es `es.inicio7.tv`. La actualización conserva el componente `.InicioActivity` y el almacén de preferencias `vista`.

## Uso

La cruceta mantiene la columna al cambiar de fila. OK abre la tarjeta. Atrás cierra el panel. En Ajustes, Ordenar aplicaciones permite elegir una aplicación, moverla y confirmar con OK. Atrás cancela la edición. HDMI de Consola guarda el identificador de entrada elegido sin cambiar la señal. Fuentes permite volver al tablero y elegir las entradas.

La función de Inicio mediante redirección depende del firmware y del permiso de Accesibilidad que el usuario concede manualmente. El servicio escucha únicamente la actividad exacta de Inicio de Google TV. La alternativa de Fuentes escucha únicamente el selector nativo y se activa de forma independiente.

En la Xiaomi de referencia, el selector original de Fuentes ofrece Google TV Home. Seleccionarlo con OK permite volver a MOD - MELONAZO TV cuando la redirección de Inicio está habilitada. La comprobación física coincidió con la actividad en primer plano. El mando de esa unidad carece de tecla HOME. El resolver técnico mantiene Google TV.

El servicio registra en memoria únicamente un código de decisión y un contador de solicitudes. Un segundo evento exacto y reciente puede reintentar una apertura pendiente una sola vez. La llegada del tablero al foco cancela ese reintento. Los filtros de reposo, bloqueo y audio activo siguen vigentes.

Después de un reinicio normal del dispositivo de referencia, el tablero estaba en primer plano antes de cualquier apertura explícita desde ADB. La salida del reposo fue observada por el propietario. Google TV conserva su prioridad en el sistema.

La prueba con audio activo en SmartTube produjo el código AUDIO y conservó Google TV cuando el propietario eligió Google TV Home. El servicio mantuvo su contador de aperturas. Las pruebas sin reproducción desde Ajustes, YouTube y Spotify sí abrieron el tablero.

La limpieza selectiva se realiza fuera de la aplicación con un diario privado. YouTube Music se acreditó como aplicación separada con UID propio y se desactivó para el usuario principal tras verificar las rutas esenciales. Se conserva el estado de habilitación previo para restaurarlo. Las promociones, otros servicios y las aplicaciones con posibles dependencias del sistema o del mando se conservaron.

## Recuperación

En Ajustes avanzados, Pausar ambas redirecciones detiene los servicios propios. Recuperar Google TV pide confirmación y recupera su pantalla. El selector oficial gestiona la preferencia del Inicio. Si la aplicación falla, desactiva sus dos servicios desde Accesibilidad del sistema. El rescate específico de una unidad utiliza su copia y su registro privado, mantenidos fuera del repositorio.

Para volver a una versión anterior, recompila su código con un versionCode superior al instalado y firma con el certificado original. Conserva los datos de la app. El comportamiento de arranque, reposo y las entradas físicas depende del dispositivo y requiere comprobación individual.
