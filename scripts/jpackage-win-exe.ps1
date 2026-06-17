# Windows EXE packaging using jpackage.
# Usage (PowerShell): set APP_NAME, VERSION, MAIN_CLASS, JAR_DIR, MAIN_JAR, ICON, DEST, then run ./scripts/jpackage-win-exe.ps1

$ErrorActionPreference = 'Stop'

. (Join-Path $PSScriptRoot 'jpackage-win-common.ps1')
Invoke-BitByteWinJPackage 'exe'
