# Compatibilidad y validación

Dispositivo de referencia Xiaomi MiTV-MOOR2 (`venom`), Android TV 11 / API 30, firmware RTM5.220609.003.2674. Última candidata instalada y comprobada 2.0.0-rc.9, versionCode 26, con firma original y recuperación de rc.8 disponible.

## Validación de rc.9

Las dos compilaciones offline independientes produjeron artefactos sin firmar idénticos. Se verificaron la firma, el paquete, los permisos, la correspondencia de la APK instalada y la recuperación independiente de rc.8 (código 27). Las 139 pruebas del analizador local, las 35 pruebas Node.js del launcher y las suites Java de navegación, foco, preferencias, diagnóstico y caché se superaron. La actualización conservó 20 componentes protegidos, 27 exclusiones, las preferencias y las tres escalas de 0,5x.

| Recorrido | Muestras (ms) | Mediana (ms) |
| --- | --- | ---: |
| Fuentes propio | 195, 88, 102 | 102 |
| Ajustes propio | 92, 97, 100 | 97 |
| OK mantenido, Fuentes | 102, 97, 98 | 98 |
| Atrás mantenido, Ajustes | 81, 88, 92 | 88 |
| Retorno desde Downloader | 3446, 2417, 3097 | 3097 |

Los paneles registran solicitud interna hasta dibujo y foco. Las pulsaciones mantenidas de esta tabla fueron inyectadas y su duración previa queda fuera del indicador interno. El retorno incluye transporte y comprobación de foco; su mediana anterior fue 3633 ms (tres muestras), insuficientes para atribuir una mejora sostenida. Se verificaron los retornos, el control reversible de los atajos y las siete rutas de entradas y televisión sin cambiar señales.

Antes de la actualización, las pulsaciones físicas de INPUT y SET se identificaron como KEY_RECORD y KEY_TASKMANAGER en la entrada Linux. Android abrió las actividades nativas de fuentes y panel de Ajustes. Desde la pulsación hasta el evento de lanzamiento del sistema se midieron 787 y 527 ms para INPUT, 2316 y 477 ms para SET. El código Android posterior a la traducción del fabricante no pudo consultarse. Se conservó la repetición de volumen. Los atajos de RC.9 usan exclusivamente eventos locales recibidos por el tablero.

Dos series de CPU activa global en reposo antes de instalar RC.9 dieron 3,50 % y 3,47 %, con espera de E/S 0 % y 0,016 %, media.extractor sin actividad observada y logd próximo a 0,98 % por proceso. RAM disponible 906,90 MiB; almacenamiento interno disponible 668,04 MiB (84 % ocupado). El episodio anterior de carga elevada dejó de reproducirse después de reiniciar; su causa exacta sigue indeterminada.

La autorización ADB temporal se distinguió en los registros técnicos de Android mediante el indicador alwaysAllow=false. Tras confirmar la opción permanente en el diálogo del sistema se observó alwaysAllow=true para la misma clave. El plazo del firmware comunicado por Android fue de siete días. La clave y la política se conservaron. Se verificó la autorización tras reconectar y tras reiniciar RC.8 y RC.9. En el reinicio de RC.9 el puerto tardó más de dos minutos en volver a responder; posteriormente conectó sin solicitar otra autorización. El propietario confirmó MOD al encender. Una consulta posterior acreditó boot_completed=1, vinculación del servicio a 27,363 s, evento HOME a 29,100 s y solicitud de MOD a 29,360 s desde el arranque. La marca de foco posterior corresponde a la última recuperación de foco y no acredita el primer dibujo.

El propietario comprobó después del reinicio ambos atajos mantenidos de RC.9, INPUT y SET originales, volumen mantenido y el retorno desde Google TV Home. También confirmó MOD tras suspender y reanudar con Encendido. La consulta posterior verificó los eventos de apagado y encendido de pantalla, el tablero visible, el contador de actividad de 977,54 s (sin reinicio), las protecciones, los ajustes y la conexión sin un nuevo aviso ADB. La captura técnica de esa sesión no registró pulsaciones, por lo que la confirmación física procede de la observación del propietario y no proporciona latencias medidas de los nuevos gestos.

Una serie posterior a la actualización registró CPU activa global de 4,08 %, espera de E/S 0,032 % y seis muestras de media.extractor a 0 %. El contador de actividad cambió durante el intervalo, por lo que la serie quedó excluida de la comparación. Tras la reanudación, dos nuevas series válidas de seis muestras cada una, con al menos 60 segundos de reposo acreditado y sin cambio del contador, dieron 3,26 % y 3,23 % de CPU activa global, con espera de E/S 0,024 % y 0,008 %. Media.extractor registró 0 % en las doce muestras; logd promedió 0,97 % por proceso y MOD 0,03 %. La media global pasó de 3,48 % a 3,25 % (−0,24 puntos porcentuales, aproximadamente −6,8 % relativo). El resultado corresponde a reposo en estas condiciones; la diferencia y el reinicio impiden atribuir una mejora sostenida a la aplicación.

La RAM disponible después del reinicio fue 919,19 MiB y el almacenamiento interno 682,44 MiB (83 % ocupado). Se archivaron dos eventos anteriores del diagnóstico promocional y se activó un periodo acotado de 24 horas, con 64 eventos como máximo y caducidad automática, sin conexión ADB permanente.

Las tres escalas de 0,5x, el salvapantallas de quince minutos, la suspensión por falta de atención de cuatro horas y AppOps ignore permanecieron en la validación instalada. Se mantiene la observación histórica del salvapantallas sin repetir los quince minutos. WebContent y YouTube Music siguen desactivados reversiblemente. No hay evidencia suficiente de eliminación permanente de publicidad o estabilidad durante varios días.

## Validación local de rc.8

La revisión de estabilidad se fundamenta en la secuencia previamente registrada de una segunda apertura de Google TV situada 166 ms después de la solicitud de MOD. Se implementó una transición acotada que agrupa eventos HOME exactos y permite cancelar solicitudes ante eventos posteriores de las rutas conocidas. Se restablece el filtro al vincular Accesibilidad, se cancelan operaciones al suspender la pantalla y se descartan instancias de servicio obsoletas. La reanudación sin evento HOME exacto no provoca una apertura automática.

Los menús de Fuentes y Ajustes seleccionan inicialmente sus nuevas opciones de vista rápida. Las teclas INPUT y SETTINGS se tratan solo cuando la actividad propia recibe los eventos, sin pedir filtrado global. Android puede interceptar físicamente esas teclas mediante la política del fabricante. La comprobación física posterior confirmó que INPUT y SET continúan abriendo los paneles nativos. Se observó latencia residual de los controles de volumen y de ambos menús.

Las pruebas Java de redirección, transiciones acotadas y teclas locales superaron 96 casos. Se comprobaron 1368 transiciones de foco, 49 movimientos de preferencias y 91 casos de registro diagnóstico. Las pruebas Node.js superaron 170 casos. La candidata y la recuperación se firmaron con el certificado original. Dos compilaciones independientes produjeron artefactos idénticos byte a byte; las ocho entradas coincidieron con la APK firmada, excluidas las tres entradas de firma.

En el primer intento, la dirección registrada respondió en red con rechazo TCP del puerto ADB. La instalación quedó aplazada hasta recuperar la conectividad y validar de nuevo la identidad y el estado. Los resultados históricos de rc.7 se conservan en los apartados siguientes.

### Disponibilidad de ADB y procedimientos de cierre

Las comprobaciones de recuperación confirmaron una única instancia local de Platform-Tools 36.0.0, con servidor en la interfaz de bucle local y sin variables de entorno que alterasen el transporte. La dirección inicialmente indicada por el propietario respondía a ICMP; la ruta efectiva y la conexión TCP desde Windows se comprobaron de forma dirigida. El puerto 5555 rechazó la conexión. Tampoco se detectó un anuncio ADB del destino mediante mDNS. Dos puertos alternativos documentados para otros firmware (5877 y 7637) mostraron el mismo rechazo.

La [referencia del mismo modelo y firmware](https://github.com/Gathin23/cleanyourtv/issues/53) documenta ADB por TCP en el puerto 5555 con Depuración USB activada. La [documentación de incidencias](https://github.com/Gathin23/cleanyourtv/blob/main/docs/TROUBLESHOOTING.md) distingue la indisponibilidad del puerto del fallo de autorización. La [documentación de Android TV](https://developers.google.com/cast/docs/android_tv_receiver/debugging) contempla una conexión USB en modo dispositivo para habilitar ADB TCP cuando existe un puerto compatible. No se ha acreditado esa interfaz en el televisor de referencia.

La revisión de los procedimientos de mantenimiento y los registros disponibles confirmó que el cierre ejecuta `adb disconnect` sobre el destino y que los verificadores consultan su ausencia en el servidor local. No se encontraron operaciones que desactiven el servicio ADB de Android. Se actualizó el cierre explícito de mantenimiento para exigir la confirmación independiente y conservar la configuración de depuración del dispositivo. Las 172 pruebas Node.js del entorno local superaron la ejecución.

La APK de rc.8 y la recuperación de rc.7 se verificaron nuevamente con el certificado original y sin recompilar. Los dos artefactos independientes de rc.8 conservados son idénticos y sus ocho entradas coinciden con la APK firmada. El rechazo TCP inicial impedía consultar el estado interno de adbd y comprobar la identidad de Android. Una captura nativa de Windows, filtrada a la dirección anterior y a cabeceras TCP, registró cinco SYN y cinco RST-ACK concordantes con la identidad de enlace de ese destino. La IPv4 vigente después de reconectar Wi-Fi correspondía a una identidad de enlace diferente y permitió validar la identidad Android del registro original. La evidencia de la dirección anterior no acredita un fallo interno de adbd en la televisión. La reconexión Wi-Fi y la actualización de la dirección permitieron recuperar ADB.

En la televisión identificada se verificaron `adb_enabled=1`, las opciones de desarrollador activadas, `init.svc.adbd=running`, `service.adb.tcp.port=5555` y escucha TCP en `*:5555`. La depuración Wi-Fi moderna constaba desactivada. El puerto volvió a responder después de un reinicio normal, una vez restablecida la red. En las reconexiones fue necesario aceptar la autorización de Android. La persistencia automática de esa autorización queda sin confirmar. Se conservaron las claves locales y la configuración del televisor.

## Validación instalada de rc.8

La actualización de rc.7 a rc.8 conservó el paquete, la firma, las preferencias y el orden de las siete aplicaciones. Antes de instalar se detectaron dos escalas de animación en 1,0x y se recuperó la referencia previa de 0,5x en las tres escalas. Se verificaron las 20 protecciones, 27 exclusiones, el bloqueo de WebContent y YouTube Music, AppOps `ignore` de Xiaomi y los temporizadores existentes. La recuperación no fue necesaria.

| Indicador | Muestras | Mediana |
|---|---|---:|
| Panel rápido Fuentes, primer dibujo y foco (ms) | 214, 107, 107 | 107 |
| Panel rápido Ajustes, primer dibujo y foco (ms) | 137, 106, 101 | 106 |
| Retorno lógico desde Downloader (ms) | 3633, 2612, 4200 | 3633 |
| INPUT nativo tras reinicio (ms) | 1965, 1420, 1397 | 1420 |
| SET nativo tras reinicio (ms) | 1437, 1473, 1446 | 1446 |

Los seis recorridos de los paneles propios y los tres retornos de aplicación conservaron el foco previsto. El selector original de fuentes retornó a MOD en 1556 ms y Ajustes generales en 3594 ms en la validación inicial. Las seis aperturas lógicas de los paneles nativos posteriores al reinicio confirmaron el retorno. Los tiempos propios se miden dentro de MOD; las aperturas y retornos nativos incluyen los comandos ADB y la comprobación de foco. La prueba física confirmó la redirección desde Google TV Home, con aparición breve de Google TV y latencia residual de INPUT, SET y volumen. No se habilitó el filtrado global de teclas. La desaparición de la interfaz original durante el retorno carece de confirmación.

Tras el reinicio se confirmó `sys.boot_completed=1`, el contador de actividad reducido, RC.8 instalada y MOD visible en la primera observación autorizada. El momento exacto del primer dibujo del tablero no quedó medido.

En una prueba física de encendido se observó Google TV. El contador de actividad comprobó otro reinicio del sistema, con dos solicitudes iniciales de HOME de Google TV separadas por aproximadamente un segundo y una apertura de MOD unos 65 s después. MOD estaba visible y el servicio de Inicio vinculado en la consulta posterior. La secuencia no permite acreditar el origen de la demora.

La suspensión lógica mediante `KEYCODE_SLEEP` interrumpió el transporte ADB. Tras reanudar con el mando, el contador de actividad pasó de 338,27 a 429,20 s y se conservó el sistema en ejecución. Se confirmó físicamente MOD visible, el puerto 5555 disponible, la depuración habilitada, RC.8 y las protecciones. La reconexión requirió una nueva autorización en pantalla.

La primera observación prolongada se interrumpió al cambiar el contador de actividad de Android después de 420,155 s de reposo acreditado. En el segundo ensayo se registraron 54 observaciones. La transición de `Awake` a `Dreaming` tuvo lugar entre 898,400 y 914,694 s de inactividad. El intervalo contiene los 900 s configurados. Se identificó Backdrop, se verificó la vuelta a `Awake` con MOD visible mediante una reanudación lógica y se cerró ADB. Una prueba TCP independiente confirmó que el puerto seguía disponible después de la reanudación y que el transporte dirigido había desaparecido del servidor local.

| Reposo, dos lecturas válidas de top y contadores de /proc/stat | Antes del reinicio | Después del reinicio |
|---|---:|---:|
| CPU activa global, excluida espera E/S (%) | 44,85 | 4,86 |
| logd, equivalente a un núcleo (%) | 54,9 | 0,9 |
| Espera E/S global media de top (%) | 27,63 | 0 |
| RAM disponible (MiB) | 794,79 | 1008,63 |

MOD y Google TV presentaron 0,0 % de CPU en las lecturas válidas durante ambos intervalos. La reducción de carga tras reiniciar es una observación temporal. Las muestras disponibles no identifican la causa del consumo de logd o la espera E/S ni demuestran una mejora sostenida de la respuesta física del mando.

## Persistencia del permiso e inactividad efectiva

La comunicación ADB con el destino registrado se recuperó sin modificar la configuración de red. El contador de actividad pasó de 18078,88 s antes del reinicio a 1873,38 s en la primera comprobación posterior, con arranque del sistema completo. El modo `ignore` de `SYSTEM_ALERT_WINDOW` de `com.mitv.tvhome.atv` persiste. Se verificaron nuevamente su UID exclusivo, los 39 estados de concesión de permisos recogidos, los cuatro modos AppOps ajenos a la operación y las listas de otros paquetes para los modos comparados, que eran iguales a los registros anteriores.

MOD ya estaba visible antes de cualquier intervención de navegación. La primera conexión disponible tuvo lugar varios minutos después del arranque; el estado observado confirma que MOD funciona tras el reinicio, mientras que el instante exacto de su apertura inicial no está acreditado.

Se comprobó el tiempo efectivo del salvapantallas durante un periodo de inactividad auténtico sin reproducción ni pulsaciones inyectadas. Las 16 observaciones mantuvieron el mismo contador de actividad hasta la transición.

| Estado | Inactividad medida |
|---|---:|
| Última observación con MOD visible y sistema despierto | 886,438 s |
| Primera observación en estado `Dreaming` | 902,939 s |

La transición efectiva se produjo dentro del intervalo de 14 min 46,438 s a 15 min 2,939 s, que contiene los 900 s configurados. La pantalla conservó el estado ON durante el salvapantallas. El componente identificado fue `com.google.android.apps.tv.dreamx/com.google.android.apps.tv.dreamx.service.Backdrop`.

La reanudación lógica se ejecutó después de concluir la medición. El sistema volvió a `Awake`, MOD recuperó el primer plano y se reconoció foco en la tarjeta 10, con siete aplicaciones disponibles. La comparación de la posición exacta del foco anterior al salvapantallas queda fuera de esta medición, que registró exclusivamente estados de energía y disponibilidad. Se mantienen los temporizadores de 15 minutos de pantalla, suspensión ordinaria -1 y suspensión por falta de atención de cuatro horas.

Tras el reinicio se confirmaron la conservación del orden de las siete aplicaciones, las preferencias y las redirecciones. El selector INPUT volvió a MOD en 1528 ms, con foco en la tarjeta de origen. Ajustes generales regresó al panel propio en 2321 ms con el foco conservado. Los paneles rápidos registraron 118 ms (INPUT) y 116 ms (SET). Se resolvieron las siete rutas de aplicaciones, televisión en directo, canales, guía, tres entradas HDMI y una AV. La alternativa de SET conserva su resolución técnica; la señal física de cada entrada queda fuera de esta comprobación.

Se archivaron cinco eventos técnicos de la observación anterior, incluidos el selector, Google TV y el indicador de volumen. Android había detenido la sesión por reinicio. Se reactivó la observación con una duración limitada al tiempo restante del plazo original, ligeramente inferior a su vencimiento previo. Las protecciones y la restricción del paquete permanecieron intactas.

### Comparación del retorno desde aplicaciones

Se realizaron doce retornos lógicos desde Downloader, seis por cada modo de AppOps, mediante bloques equilibrados y una comprobación adicional con la aplicación ya utilizada. Se mantuvieron las preferencias y se confirmó el foco. Los tiempos se miden desde el envío lógico de HOME hasta la comprobación de actividad y foco por ADB. Una espera agotada de 21960 ms se contabiliza como fallo y se excluye de las estadísticas de tiempos válidos.

| Indicador (ms) | default | ignore |
|---|---:|---:|
| Retornos válidos / intentos | 6/6 | 5/6 |
| Mínimo | 2242 | 2370 |
| Máximo | 3317 | 4700 |
| Media | 2632,83 | 3344,20 |
| Mediana | 2560,50 | 2678,00 |
| Desviación estándar muestral | 377,79 | 1162,29 |

En la primera serie, el modo restringido presentó mayor variabilidad de retorno. La segunda serie produjo retornos válidos de 2370 y 2454 ms con `ignore`, frente a 2424 y 3317 ms con `default`. El aumento no se reprodujo sistemáticamente. La mediana agregada difirió en 117,5 ms.

En el retorno fallido, la apertura de Google TV desde HOME dio lugar a una solicitud de apertura de MOD. Un segundo inicio de HOME, solicitado por Google TV 166 ms después de la solicitud de MOD, precedió a la reanudación de Google TV. No se observó una reanudación de MOD en ese intervalo. La traza distingue el solicitante de la actividad del paquete que contiene el mecanismo promocional. No se acreditó una denegación de superposición asociada a la colisión.

Se recuperó la restricción `ignore` tras las comparaciones. La hora relativa de la última denegación registrada por AppOps correspondía a un evento anterior a la intervención. El registro autónomo reactivado contenía únicamente un evento técnico de Google TV y la consulta filtrada de registros no acreditó un intento promocional nuevo. La evidencia disponible no justifica una modificación de la aplicación ni una conclusión definitiva sobre la desaparición de los anuncios.

## Restricción de superposiciones de Xiaomi

El paquete `com.mitv.tvhome.atv` tiene un UID exclusivo para el usuario principal. El permiso declarado `SYSTEM_ALERT_WINDOW` estaba concedido y la operación AppOps en modo `default`. Se aplicó `ignore` únicamente a esa operación del paquete. Se comprobó físicamente el retorno a `default` y la posterior aplicación de `ignore`, conservando el paquete habilitado, sus 39 estados de concesión de permisos recogidos, cuatro modos de AppOps distintos del objetivo y las listas de otros paquetes para los cinco modos consultados.

La [implementación de Android 11](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-11.0.0_r48/core/java/android/provider/Settings.java) vincula la comprobación de superposición utilizada por el gestor push con AppOps. En modo `ignore` esa comprobación resulta negativa según las reglas de Android. La [política de ventanas de Android 11](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-11.0.0_r48/services/core/java/com/android/server/policy/PhoneWindowManager.java) también contempla ocultar las ventanas de alerta cuando la operación se ignora. Las actividades ordinarias, los toasts y las notificaciones que usan otros mecanismos requieren atribución independiente. El paquete conserva el permiso declarado y no presenta concesión de `INTERNAL_SYSTEM_WINDOW` en la consulta realizada.

Durante la validación se confirmó el retorno desde el selector nativo INPUT, la navegación de ambos paneles propios (121 ms para INPUT y 102 ms para SET), Ajustes generales con foco restaurado y la resolución de las siete aplicaciones, televisión en directo, canales, guía, tres entradas HDMI y una entrada AV. Estas resoluciones acreditan la disponibilidad técnica de las rutas. La ruta explícita del Dashboard de SET no llegó a primer plano con ninguno de los dos modos.

Se produjo un retorno lógico desde Downloader que excedió la espera de la comprobación inicial. El procedimiento restauró el modo original. Una comparación posterior con espera acotada de veinte segundos confirmó el retorno y foco correctos en ambos modos: 2,572 s en `default` y 4,342 s en `ignore`. Las muestras individuales no permiten atribuir una diferencia sostenida de latencia. Se conservó la restricción tras completar la comparación y verificar las protecciones y preferencias.

La opción de SET original del panel propio abrió su alternativa de Ajustes generales y conservó el foco al regresar. Se verificó una variación del nivel efectivo del altavoz de 21 a 22 por una pulsación lógica y su restauración a 21. La consulta de ventanas del indicador no devolvió una observación positiva, de modo que la verificación de volumen corresponde al nivel efectivo.

La configuración de inactividad se confirmó antes de reiniciar: tiempo de pantalla 900000 ms, salvapantallas habilitado, suspensión ordinaria -1 y suspensión por falta de atención 14400000 ms. Se archivó el registro de avisos y se solicitó un reinicio normal con MOD visible y sin reproducción. Dos conexiones dirigidas posteriores agotaron el tiempo de respuesta de ADB. En aquella comprobación quedaron pendientes la persistencia de AppOps, la primera aparición de MOD y la transición completa del salvapantallas. Los resultados posteriores figuran en el apartado de persistencia e inactividad efectiva. El último estado acreditado antes del reinicio es `ignore`, con las 20 protecciones, 27 exclusiones y la configuración de inactividad conservadas.

El registro autónomo recuperado después de los recorridos contiene eventos del selector nativo y de Google TV. No contiene un evento promocional identificado. La consulta de registros filtrados tampoco acreditó un intento contemporáneo del gestor push. La restricción del mecanismo de superposición está verificada; la desaparición definitiva de todos los avisos requiere observación de uso posterior.

## Avisos de Xiaomi e inactividad

En el firmware de referencia, el análisis de los manifiestos y las referencias de código de las aplicaciones instaladas confirma que el receptor `com.mitv.androidtv.notifications.PushTriggerReceiver` de `com.mitv.tvhome.atv` delega en `PushFetchManager`. El receptor admite los orígenes técnicos `device_enter`, `device_screenon` y `third_app_back_os`. El gestor consulta la capacidad de superposición y programa un receptor interno de respaldo. Se reconoció una alarma de ese receptor en el sistema.

La ruta de procesamiento de mensajes incluye una rama de notificación con gravedad 53 (superior derecha), identificada en el código como `Corner`, y admite contenido con imagen y acciones. Esta implementación es compatible con los avisos flotantes descritos. La atribución del cartel concreto requiere un evento contemporáneo. La consulta del registro temporal recuperó cero eventos y el filtro ampliado estaba suspendido mientras otra aplicación ocupaba la pantalla. Las consultas filtradas de registros, ventanas y notificaciones tampoco acreditaron un cartel promocional durante la intervención.

La preferencia interna `push_switch` pertenece al almacenamiento privado de la aplicación fabricante y su escritura se encuentra en la configuración de lanzamiento procesada por `ScheduleMgr`. No se localizó un control local soportado que permita aislar únicamente los carteles. Los canales `default`, `high` y `max` son creados por la ruta de notificaciones push. La consulta efectiva de preferencias de notificación del paquete confirmó importancia 1 en los tres canales. La ventana de esquina usa otra ruta de presentación. La implementación también contiene flujos de consentimiento y recomendaciones. `CMPPushActivity` de Xiaomi TV+ utiliza una biblioteca de gestión de consentimiento. La revocación general del permiso de superposición afectaría a otras rutas del paquete, por lo que se conservan sus estados y protecciones.

El [informe de compatibilidad comunitario del mismo modelo y firmware](https://github.com/Gathin23/cleanyourtv/issues/53) coincide en el comportamiento de HOME y documenta desactivaciones más amplias que dependen de la recuperación y del mando. Se mantienen los estados de Google TV, SetupWraith, Xiaomi TV y Xiaomi TV+.

### Temporizadores de pantalla

Se verificó en el servicio de energía que el salvapantallas de Google TV está habilitado al finalizar el tiempo de pantalla (`com.google.android.apps.tv.dreamx/.service.Backdrop`). El estado de sueño y la protección de inactividad se consultaron independientemente.

| Configuración efectiva | Original | Final |
|---|---:|---:|
| Tiempo de pantalla (ms) | 600000 | 900000 |
| Suspensión ordinaria (ms) | -1 | -1 |
| Suspensión por falta de atención (ms) | 14400000 | 14400000 |
| Salvapantallas habilitado | Sí | Sí |
| Activación al finalizar el tiempo de pantalla | Sí | Sí |
| Mantener pantalla activa mediante alimentación | No | No |

El tiempo de pantalla se amplió de diez a quince minutos mediante la configuración System `screen_off_timeout` del usuario principal. El [mecanismo de suspensión por falta de atención de Android 11](https://source.android.com/docs/core/power/tv-standby) conserva su plazo de cuatro horas. El ajuste ordinario de suspensión continúa en -1. El diario privado conserva el valor original y permite restaurarlo mediante las herramientas locales, con comprobación del valor efectivo y del resto de configuraciones.

Android confirmó pantalla encendida y la misma cantidad de sesiones multimedia activas y reproductores de audio activos antes y después del ajuste. El tiempo de inactividad informado por el sistema avanzó entre ambas lecturas sin reiniciarse. Estos datos acreditan el cambio efectivo sin interrumpir la sesión durante la comprobación. En aquella comprobación permanecieron pendientes la transición automática y la persistencia tras reinicio. Ambas se comprobaron posteriormente mediante estados de Android y una reanudación lógica, descritas en el apartado de persistencia e inactividad efectiva.

La consulta posterior, durante una sesión multimedia activa, confirmó nuevamente los 900000 ms de pantalla y los restantes valores originales. No se realizó una transición forzada ni un reinicio durante el uso.

En tres intervalos consecutivos de cinco segundos durante reproducción, la ocupación global calculada a partir de `top` fue 35,25 %, 37,00 % y 35,50 %. `media.extractor`, `com.mitv.tvhome.atv`, MOD y Google TV mostraron 0,0 % por proceso en esas tres muestras. `logd` mostró 1,2 %, 1,6 % y 1,2 %. La memoria disponible en la consulta posterior fue de aproximadamente 683 MiB, con unos 662 MiB libres en la partición de datos (84 % de ocupación). No se obtuvo una serie comparable en reposo debido a la reproducción activa.

La aplicación permanece en rc.7, versionCode 22, con las 20 protecciones, 27 exclusiones y animaciones a 0,5x confirmadas. El ajuste del sistema es independiente del APK.

## Validación de rc.7

Android resolvió la acción `com.mitv.tvhome.action.TRIGGER_PUSH` al receptor `com.mitv.tvhome.atv/com.mitv.androidtv.notifications.PushTriggerReceiver`. El paquete declaraba el receptor y la acción, y se reconoció GuardService. La consulta concreta carecía de un despacho contemporáneo. Los despachos históricos acreditados en rc.6 no identifican el contenido ni el propietario de un cartel. Se conservan todos los componentes protegidos y no se aplicó una nueva desactivación promocional.

Se verificó en la aplicación instalada la ampliación temporal del filtro de eventos. Una apertura lógica del selector nativo de fuentes produjo un registro de tipo 32, paquete `com.mitv.livetv`, actividad `com.mitv.livetv.input.SelectInputActivity` y estado `MOD_VISIBLE`. El registro de prueba ocupó 296 bytes. Se comprobaron la desactivación voluntaria, el archivo privado del resultado y la expiración automática de un periodo de un minuto. Tras caducar, el filtro original se recuperó y el número de registros y escrituras permaneció inalterado durante una nueva navegación.

| Indicador | Diagnóstico apagado | Diagnóstico activo |
|---|---:|---:|
| Reposo, intervalo (s) | 12,336 | 12,318 |
| CPU del proceso propio, equivalente a un núcleo (%) | 0 | 0,08 |
| PSS al inicio (MiB) | 39,77 | 36,38 |
| PSS al final (MiB) | 32,95 | 35,75 |
| Escrituras del registro durante el reposo | 0 | 0 |
| INPUT propio, muestras (ms) | 196, 108 | 111, 106 |
| SET propio, muestras (ms) | 106, 96 | 92, 92 |

La comparación corresponde al mismo proceso en reposo y a dos aperturas por panel. El acceso a los contadores de entrada y salida del proceso quedó indisponible. No se observó una ralentización de los paneles con el diagnóstico activo ni escrituras durante los intervalos de reposo. La PSS posterior difirió en 2,8 MiB en estas dos observaciones, con variación de memoria durante ambas. El resultado no acredita una diferencia sostenida de memoria o consumo energético. Se mantiene la implementación de los paneles de rc.6.

Se verificaron el retorno desde Downloader, el foco y la apertura de Ajustes en la tarea de MOD, las rutas nativas, las preferencias, las 20 protecciones y las 27 exclusiones. HOME sigue resolviéndose a Google TV. Tras un reinicio normal confirmado por el contador de actividad, MOD ya estaba visible antes de cualquier apertura explícita. El comportamiento físico independiente de reposo y señal HDMI queda fuera de estas comprobaciones.

Dos compilaciones offline independientes produjeron APK sin firmar idénticas byte a byte; sus ocho entradas coincidieron con la APK firmada instalada, excluidas las tres entradas de firma. La recuperación de rc.6 con versionCode 23 se verificó localmente y no fue necesaria.

## Validación de rc.6

Android reconoce los Ajustes generales como actividad exportada de modo de lanzamiento estándar. En rc.5 se observó su apertura en una tarea distinta de MOD y un retorno que quedó interrumpido durante la observación. En rc.6 se verificaron dos aperturas con la actividad de Ajustes reanudada en la misma tarea de MOD y dos retornos con el foco conservado. La opción de SET original del panel propio abrió su alternativa de Ajustes generales, también dentro de la tarea de MOD. Su ruta explícita mediante ADB no había quedado acreditada en rc.5.

Durante rc.5 se registró una reaparición de Google TV aproximadamente 500 ms después de una solicitud de regreso a MOD. El filtro rechazó el siguiente evento. La candidata amplía el reintento único ante la pérdida de foco dentro del plazo acotado de Inicio. Se comprobaron dos retornos consecutivos desde Downloader en 3595 y 2221 ms y el retorno del selector de fuentes en 1600 ms. Los casos de rápido retorno y bloqueo de bucles se verificaron por simulación.

| Panel propio (ms) | RC.5, muestras | RC.6, muestras | Mediana RC.5 | Mediana RC.6 |
|---|---:|---:|---:|---:|
| Fuentes | 93, 105, 97, 95 | 336, 103, 97, 91 | 96 | 100 |
| Ajustes | 96, 99, 108, 91 | 104, 108, 89, 88 | 97,5 | 96,5 |

La diferencia observada en la comparación anterior de rc.5 no se reprodujo en las cuatro muestras nuevas frente a los valores históricos de rc.4. La primera apertura de Fuentes de rc.6 registró un valor aislado de 336 ms. Las tres restantes se situaron entre 91 y 103 ms. Las mediciones corresponden al primer dibujo y al foco de los paneles propios, mediante navegación inyectada. No acreditan una mejora sostenida de la latencia física ni del consumo global de memoria.

Se conservan las siete aplicaciones, las 20 protecciones, las 27 exclusiones, los ajustes de animación y las preferencias. El HOME efectivo sigue resolviéndose a Google TV. Las rutas de TDT, INPUT y SET se reconocen; no se reprodujeron señales físicas de entrada ni se repitió un reinicio de la televisión. No se habilitó el filtrado global del mando.

Los recorridos y capturas acotadas sumaron 14 muestras técnicas entre rc.5 y rc.6. Se observaron despachos de la acción `com.mitv.tvhome.action.TRIGGER_PUSH`, incluido uno durante un recorrido. El receptor efectivo y la relación con los avisos promocionales no quedaron acreditados. No se identificaron superposiciones promocionales ni nuevos eventos de notificación atribuibles a los carteles. WebContent y YouTube Music conservan su desactivación reversible. La identificación del origen sigue pendiente.

Se verificaron los APK firmados de actualización (20) y recuperación (21). La recuperación no fue necesaria. Dos compilaciones independientes produjeron APK sin firmar idénticas byte a byte; sus ocho entradas coincidieron con las de la APK instalada, excluidas las tres entradas de firma.

## Validación de rc.5

Antes y después de la actualización se realizaron dos recorridos equivalentes mediante navegación inyectada. Se mantuvieron las preferencias, las siete aplicaciones, las 20 protecciones, las 27 exclusiones y las escalas de animación de 0,5x. El rol de Inicio de MOD se mantuvo concedido, pero Android siguió resolviendo HOME a Google TV. La actividad propia identificó esa resolución efectiva.

| Recorrido o indicador (ms) | RC.4, muestras | RC.5, muestras | Media RC.4 | Media RC.5 |
|---|---:|---:|---:|---:|
| Atrás desde Ajustes | 2808, 2657 | 2420, 2287 | 2732,5 | 2353,5 |
| Atrás desde el selector nativo de fuentes | 1744, 1645 | 1769, 1704 | 1694,5 | 1736,5 |
| HOME lógico desde Downloader | 6158, 3151 | 3452, 3549 | 4654,5 | 3500,5 |
| Panel propio de Fuentes | 168, 118 | 244, 118 | 143 | 181 |
| Panel propio de Ajustes | 102, 102 | 120, 109 | 102 | 114,5 |

Los tres retornos se completaron con el foco previsto en las dos vueltas. Los paneles propios mostraron su primer dibujo, recibieron foco, respondieron a la cruceta y devolvieron el foco a su opción de origen. Se observaron cuatro reutilizaciones del contenido del panel, cinco actualizaciones y ningún reintento diferido de foco. La caché mantuvo siete cargas y 580 608 bytes de bitmaps en el recorrido.

Los tiempos de retorno incluyen la comunicación ADB y la comprobación del foco. Los tiempos de los paneles propios corresponden al intervalo entre la solicitud de apertura, el primer dibujo y la confirmación de foco, medido dentro de la aplicación. La media observada del retorno desde Ajustes disminuyó un 13,87 % y la de Downloader un 24,79 %. Las otras tres medias aumentaron. Dos muestras por condición y la variabilidad observada impiden acreditar una mejora sostenida de latencia física. No se midió memoria global ni se repitieron pruebas físicas del mando, señal HDMI o reinicio completo.

Se verificaron los APK firmados de actualización (18) y recuperación (19), sin aplicar esta última. Dos compilaciones offline independientes de rc.5 produjeron APK sin firmar idénticas byte a byte; las ocho entradas coincidieron con la APK firmada instalada, excluidas las tres entradas de firma. El capturador promocional sigue disponible; al terminar se registraron dos notificaciones técnicas sin una ventana promocional atribuible. La procedencia de los avisos continúa indeterminada.

## Comprobaciones funcionales previas (rc.4 y versiones anteriores)

| Función | Resultado |
|---|---|
| Cuadrícula, foco, cruceta, OK, Atrás y paneles propios | Verificados |
| Siete aplicaciones | Resolución de actividades verificada |
| TV en directo, canales, guía y selector de fuentes | Resolución de actividades verificada |
| HDMI 1, HDMI 2, HDMI 3 y AV | Entradas reconocidas por Android |
| Selección lógica de AV | Verificada mediante una sesión de entrada |
| HOME lógico desde Ajustes | Verificado mediante un evento ADB y foco de MOD |
| INPUT → Google TV Home y volumen mantenido | Comprobados con el mando físico |
| Arranque tras reinicio normal | MOD visible antes de cualquier apertura explícita |
| Preferencias y animaciones | Conservadas; escalas de 0,5x |
| Componentes protegidos y exclusiones de limpieza | 20/20 y 27/27 |
| WebContent y YouTube Music | Desactivación reversible persistente |

La consulta de arranque se realizó 57,05 segundos después del reinicio confirmado por Android. La prueba de AV acredita el identificador lógico de entrada, sin comprobar imagen o audio de un dispositivo conectado. Las siete rutas de aplicaciones se resolvieron sin abrir contenido. La selección automatizada del nodo Google TV Home mediante UI Automator quedó sin acreditar; se conserva la comprobación física de esa ruta.

El filtro de audio activo se verificó con reproducción de SmartTube en rc.2. En rc.3, el filtrado global opcional de INPUT y SET alteró la repetición del volumen mantenido. Se recuperó la asignación original del mando y rc.4 retiró el servicio correspondiente. La recuperación de rc.3 desde la primera compilación rc.4 se verificó físicamente tras una pérdida de foco; el error se corrigió en la revisión con versionCode 16.

## Rendimiento y método

Los tiempos indican el intervalo definido por cada instrumento. Android comunica la espera de arranque de actividades, mientras que los indicadores de MOD registran la solicitud local, el primer dibujo y el foco. La duración de un comando ADB incluye transporte y procesamiento del comando. Las estimaciones visuales de una pulsación física son aproximadas.

| Indicador | Resultado |
|---|---:|
| Panel propio INPUT, solicitud local → dibujo y foco | 109 ms |
| Panel propio SET, solicitud local → dibujo y foco | 95 ms |
| Actividad nativa INPUT, lanzamiento tras evento ADB | 427 ms |
| Actividad nativa SET, lanzamiento tras evento ADB | 332 ms |
| Duración del comando ADB para INPUT | 1 213 ms |
| Duración del comando ADB para SET | 1 201 ms |

Se reconocieron ambas actividades nativas y se confirmó el foco del selector INPUT mediante el volcado de ventanas. El foco del panel SET quedó sin acreditar. El acceso directo por intent explícito a SET no se verificó. La estimación visual de los menús nativos pasó de unos dos segundos en rc.3 a alrededor de un segundo o menos en una comprobación de rc.4, sin prueba de causalidad.

Las medianas de espera comunicadas por Android para tablero y Ajustes fueron 46 y 181 ms en rc.1, 40 y 155 ms en rc.2, y 35 y 158 ms en rc.3. Son muestras independientes y no representan el tiempo total de aparición visual. Los paneles experimentales con filtrado de rc.3 registraron 90 ms para INPUT y 34 ms para SET hasta dibujo y foco.

## Memoria

PSS en MiB, con dos recorridos equivalentes por tarjetas, Fuentes, Ajustes y vistas rápidas, y el mismo reposo.

| Momento | RC.3 MOD | RC.3 Google TV | RC.3 total | RC.4 MOD | RC.4 Google TV | RC.4 total |
|---|---:|---:|---:|---:|---:|---:|
| Inicial | 18,67 | 64,57 | 83,24 | 36,11 | 86,14 | 122,25 |
| Vuelta 1 | 24,90 | 64,44 | 89,34 | 32,51 | 84,98 | 117,49 |
| Vuelta 2 | 25,06 | 65,16 | 90,22 | 32,62 | 84,97 | 117,59 |
| Reposo | 24,17 | 64,10 | 88,27 | 31,92 | 85,38 | 117,30 |

La referencia rc.3 se obtuvo tras 18 minutos de actividad del sistema y la rc.4 tras unas 13 horas. La instalación reinició naturalmente el proceso propio. El PSS absoluto de rc.4 fue mayor, se mantuvo estable entre recorridos y descendió tras el reposo. Se observaron una actividad, 30 vistas y siete cargas de iconos con 580 608 bytes de caché. Los datos no acreditan una reducción sostenida del consumo global de memoria.

## Avisos del firmware

WebContent y YouTube Music permanecieron desactivados tras el reinicio. Se observaron siete muestras durante 102 segundos, sin detectar nuevas ventanas emergentes o eventos de aviso atribuibles a los paquetes examinados. Se registraron los canales `max` de `com.mitv.tvhome.atv` (importancia 1) y `NotificationCenterControlChannel` de Google TV (importancia 2).

Se identificó un receptor Xiaomi relacionado con disparadores push y eventos generales del sistema. Su función publicitaria exclusiva no pudo acreditarse. La implementación de `cmd notification` de la compilación no ofreció una orden de cambio individual de importancia de canal. Un aviso flotante había reaparecido con WebContent desactivado; su origen permanece indeterminado. Se conservan todos los componentes protegidos.

Referencias de compatibilidad e instrumentación: [MiTV-MOOR2 / MOOR4](https://cleanyourtv.tools/tvs/xiaomi/mitv-moor2/), [comandos de notificación de Android 11](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-30/%2B/refs/heads/androidx-room-release/com/android/server/notification/NotificationShellCmd.java) y [dumpsys](https://developer.android.com/tools/dumpsys).

## Compilación y recuperación

La revisión instalada se comprobó mediante dos compilaciones offline independientes con APK sin firmar idénticas byte a byte. Sus ocho entradas coincidieron con el contenido de la APK firmada, excluidas las entradas de firma. Se superaron los ensayos locales de foco, preferencias, caché y redirección, así como las simulaciones de recuperación y reglas de limpieza selectiva. Se verificaron la firma y la huella de la APK de recuperación.

La [imagen de interfaz](recursos/tablero-rc4.png) muestra la cuadrícula de 14 tarjetas en resolución 1920 × 1080.
