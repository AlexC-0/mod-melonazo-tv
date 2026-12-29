# Windows PowerShell 5.1. Cambios del entorno limitados a este proceso.
[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$env:JAVA_HOME = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$gradle = Get-ChildItem -Path "$env:USERPROFILE\.gradle\wrapper\dists\gradle-8.13-bin\*\gradle-8.13\bin\gradle.bat" -File | Select-Object -First 1
if (!$gradle) {throw 'No se encuentra la distribucion local de Gradle 8.13'}
& $gradle.FullName --offline --no-daemon --console plain :app:assembleRelease
if ($LASTEXITCODE) {throw 'Fallo la compilacion local de MOD - MELONAZO TV'}
$apk = 'app\build\outputs\apk\release\app-release-unsigned.apk'
if (!(Test-Path -LiteralPath $apk)) {throw 'Falta el APK sin firmar'}
Write-Output "Compilado $apk"
