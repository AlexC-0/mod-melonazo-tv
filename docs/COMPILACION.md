# Compilación local

Requiere Windows, JDK 21 (Android Studio JBR), Android SDK 36, Build Tools 35.0.0 y Gradle 8.13. El script de compilación localiza la instalación habitual de Android Studio y el SDK, y la distribución de Gradle de la caché del usuario.

```powershell
Set-Location launcher
powershell.exe -NoProfile -File .\COMPILAR.ps1
```

La tarea Gradle usa AAPT2, javac, D8 y zipalign del SDK. Los recursos de marca se generan localmente mediante `tools/Marca.java`. Las entradas JAR/ZIP generadas por el JDK utilizan una fecha fija para evitar variaciones debidas al momento de compilación. El artefacto sin firma está en `app/build/outputs/apk/release/app-release-unsigned.apk`.

El comando trabaja con las herramientas previamente instaladas y las distribuciones locales de Gradle. La instalación de requisitos, si fuese necesaria en otro equipo, corresponde a las distribuciones oficiales de Android SDK, JDK y Gradle. El proyecto carece de dependencias de código de terceros descargadas por Gradle.

Para firmarlo se requiere un almacén de claves propio. Usa el mismo certificado y aumenta el versionCode al actualizar una instalación previa. Ejemplo con el ejecutable oficial apksigner del SDK, usando rutas de tu instalación.

```powershell
apksigner sign --ks RUTA_AL_ALMACEN --ks-key-alias ALIAS --out MOD-MELONAZO-TV.apk app/build/outputs/apk/release/app-release-unsigned.apk
apksigner verify --verbose --print-certs MOD-MELONAZO-TV.apk
Get-FileHash MOD-MELONAZO-TV.apk -Algorithm SHA256
```

El comando solicita la contraseña. Mantén las claves fuera del repositorio. Antes de actualizar comprueba el identificador de paquete, el certificado y el versionCode. Usa ADB únicamente con un dispositivo propio identificado y autorizado.

## Instalación en la televisión propia

Con la depuración habilitada, conecta ADB únicamente al dispositivo autorizado. Sustituye el marcador por la dirección IPv4 vigente mostrada en la configuración de red de la televisión y su puerto de conexión. Si la dirección ha cambiado por DHCP, verifica la identidad registrada antes de cualquier intervención.

```powershell
adb connect DESTINO_AUTORIZADO
adb -s DESTINO_AUTORIZADO get-state
adb -s DESTINO_AUTORIZADO install --no-incremental -r -f --user 0 MOD-MELONAZO-TV.apk
adb disconnect DESTINO_AUTORIZADO
```

El cierre dirigido se confirma consultando el estado del transporte en el servidor ADB local hasta acreditar su ausencia. La configuración de depuración y las autorizaciones permanecen bajo control del propietario. ADB debe confirmar el transporte y la instalación. Abre MOD en la lista de aplicaciones. La redirección de Inicio es opcional, se activa desde Ajustes avanzados y requiere consentimiento en Accesibilidad del propio televisor. El selector original de Fuentes y el mecanismo de recuperación conservan las funciones del fabricante.

En una actualización, conserva la firma anterior y emplea un versionCode superior al instalado. Para recuperar un comportamiento anterior, firma su código con un versionCode todavía superior. Así se mantienen el paquete y sus preferencias. Los respaldos y restauradores específicos de una instalación se guardan en privado.

Las pruebas Java de foco, preferencias, redirección, caché y registro temporal se encuentran en `launcher/tools`. Compila `PruebaFoco`, `PruebaPreferencias`, `PruebaDesvios`, `PruebaIconos` y `PruebaAvisos` con las clases `Navegacion`, `Preferencias`, `FiltroEventos`, `TransicionInicio`, `AtajoPanel`, `EstadoIcono` y `RegistroAvisos` y ejecútalos con el JDK. No requieren una televisión.

RC.9 utiliza versionCode 26. La recuperación independiente del comportamiento rc.8 utiliza versionCode 27. Ambos artefactos se han firmado con el certificado original y verificado localmente. La RC.9 instalada coincide con la APK firmada. Los archivos de recuperación permanecen privados. La recuperación requiere una nueva versión con código superior para cualquier actualización posterior.

## Recursos y dependencias

El diseño del tablero, sus pictogramas, la marca vectorial y el generador del icono y banner son recursos propios del proyecto. El generador utiliza la fuente disponible en Windows al rasterizar el texto y no incorpora archivos de fuentes. Los iconos de aplicaciones de terceros se obtienen mediante PackageManager en tiempo de ejecución. Los componentes OEM se abren mediante intents; sus APK no se distribuyen.

El proyecto carece actualmente de una licencia de redistribución declarada. Las herramientas de compilación se obtienen y utilizan conforme a sus licencias respectivas.
