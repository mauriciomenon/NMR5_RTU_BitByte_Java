# Windows EXE packaging using jpackage.
# Usage (PowerShell): $env:VERSION="1.9.3"; $env:MAIN_JAR="BiByte-1.9.3.jar"; ./scripts/jpackage-win-exe.ps1

$ErrorActionPreference = 'Stop'

$VERSION = if ($env:VERSION) { $env:VERSION } else { '1.9.3' }
$APP_NAME = if ($env:APP_NAME) { $env:APP_NAME } else { 'BiByte' }
$MAIN_CLASS = if ($env:MAIN_CLASS) { $env:MAIN_CLASS } else { 'bitbyte.MyJFrame' }
$JAR_DIR = if ($env:JAR_DIR) { $env:JAR_DIR } else { 'build\libs' }
$MAIN_JAR = if ($env:MAIN_JAR) { $env:MAIN_JAR } else { "$APP_NAME-$VERSION.jar" }
$ARCH = if ($env:ARCH) { $env:ARCH } else { 'amd64' }
$ICON = if ($env:ICON) { $env:ICON } else { 'process-icon1.ico' }
$DEST = if ($env:DEST) { $env:DEST } else { 'out\win' }

New-Item -ItemType Directory -Force -Path $DEST | Out-Null

$jarPath = Join-Path $JAR_DIR $MAIN_JAR
if (-not (Test-Path $jarPath)) { throw "Main JAR not found: $jarPath" }

$workDir = Join-Path ([System.IO.Path]::GetTempPath()) ([System.Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Force -Path $workDir | Out-Null

$jpackage = Get-Command jpackage -ErrorAction Stop
$args = @(
  '--type', 'exe',
  '--name', $APP_NAME,
  '--app-version', $VERSION,
  '--input', $JAR_DIR,
  '--main-jar', $MAIN_JAR,
  '--main-class', $MAIN_CLASS,
  '--dest', $workDir
)

if (Test-Path $ICON) {
  $args += @('--icon', $ICON)
}

$final = Join-Path $DEST "$APP_NAME-$VERSION-windows-$ARCH.exe"
Remove-Item -Force -ErrorAction SilentlyContinue $final

try {
  & $jpackage.Source @args

  $generated = Get-ChildItem -Path $workDir -Filter '*.exe' -File | Select-Object -First 1
  if (-not $generated) { throw "No EXE generated in temporary package directory: $workDir" }
  Move-Item -Force $generated $final
} finally {
  Remove-Item -Recurse -Force -ErrorAction SilentlyContinue $workDir
}

if (-not (Test-Path $final)) { throw "Expected EXE not found: $final" }

Write-Host "EXE created: $final"
