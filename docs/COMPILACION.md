# Compilación local

Requiere Windows, JDK 21 (Android Studio JBR), Android SDK 36, Build Tools 35.0.0 y Gradle 8.13. El script de compilación localiza la instalación habitual de Android Studio y el SDK, y la distribución de Gradle de la caché del usuario.

```powershell
Set-Location inicio7
powershell.exe -NoProfile -File .\COMPILAR.ps1
```

La tarea Gradle usa AAPT2, javac, D8 y zipalign del SDK. El artefacto sin firma está en `app/build/outputs/apk/release/app-release-unsigned.apk`.

Para firmarlo se requiere un almacén de claves propio. Usa el mismo certificado y aumenta el versionCode al actualizar una instalación previa. Ejemplo con el ejecutable oficial apksigner del SDK, usando rutas de tu instalación.

```powershell
apksigner sign --ks RUTA_AL_ALMACEN --ks-key-alias ALIAS --out MOD-MELONAZO-TV.apk app/build/outputs/apk/release/app-release-unsigned.apk
apksigner verify --verbose --print-certs MOD-MELONAZO-TV.apk
Get-FileHash MOD-MELONAZO-TV.apk -Algorithm SHA256
```

El comando solicita la contraseña. Mantén las claves fuera del repositorio. Antes de actualizar comprueba el identificador de paquete, el certificado y el versionCode. Usa ADB únicamente con un dispositivo propio identificado y autorizado.

Las pruebas Java de foco, preferencias, redirección y caché se encuentran en `inicio7/tools`. Compila `PruebaFoco`, `PruebaPreferencias`, `PruebaDesvios` y `PruebaIconos` con las clases `Navegacion`, `Preferencias`, `FiltroEventos` y `EstadoIcono` y ejecútalos con el JDK. No requieren una televisión.
