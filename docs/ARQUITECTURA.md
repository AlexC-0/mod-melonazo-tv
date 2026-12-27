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

## Recuperación

En Ajustes avanzados, Pausar ambas redirecciones detiene los servicios propios. Recuperar Google TV pide confirmación y recupera su pantalla. El selector oficial gestiona la preferencia del Inicio. Si la aplicación falla, desactiva sus dos servicios desde Accesibilidad del sistema. El rescate específico de una unidad utiliza su copia y su registro privado, mantenidos fuera del repositorio.

Para volver a una versión anterior, recompila su código con un versionCode superior al instalado y firma con el certificado original. Conserva los datos de la app. El comportamiento de arranque, reposo y las entradas físicas depende del dispositivo y requiere comprobación individual.
