# Windows EXE packaging using jpackage.
# Usage (PowerShell): $env:VERSION="<version>"; $env:MAIN_CLASS="bitbyte.MyJFrame"; $env:MAIN_JAR="BiByte-<version>.jar"; ./scripts/jpackage-win-exe.ps1

$ErrorActionPreference = 'Stop'

. (Join-Path $PSScriptRoot 'jpackage-win-common.ps1')
Invoke-BiByteWinJPackage 'exe'
