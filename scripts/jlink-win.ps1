# Build a portable JRE (Windows) for Launch4j/jpackage.
# Output: build\native\win\slim\jre
# Usage (PowerShell):
#   $env:JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-25"; ./scripts/jlink-win.ps1

$ErrorActionPreference = 'Stop'

if (-not $env:JAVA_HOME) { Write-Error "JAVA_HOME not set" }

function Assert-BitByteJLinkDest($Value) {
  if ([string]::IsNullOrWhiteSpace($Value)) {
    throw 'DEST must be a non-root output directory'
  }

  $full = [System.IO.Path]::GetFullPath($Value)
  $root = [System.IO.Path]::GetPathRoot($full)
  $trimmedFull = $full.TrimEnd([System.IO.Path]::DirectorySeparatorChar, [System.IO.Path]::AltDirectorySeparatorChar)
  $trimmedRoot = $root.TrimEnd([System.IO.Path]::DirectorySeparatorChar, [System.IO.Path]::AltDirectorySeparatorChar)
  if ($trimmedFull -eq $trimmedRoot) {
    throw 'DEST must be a non-root output directory'
  }

  $parts = $Value -split '[\\/]+'
  if ($parts -contains '..') {
    throw "DEST must not contain '..' path components: $Value"
  }
}

$JMODS = Join-Path $env:JAVA_HOME 'jmods'
if (-not (Test-Path $JMODS)) { Write-Error "jmods not found at $JMODS" }

$DEST = if ($env:DEST) { $env:DEST } else { 'build\\native\\win\\slim\\jre' }
Assert-BitByteJLinkDest $DEST
if (Test-Path $DEST) {
  throw "DEST already exists; remove it or choose another DEST: $DEST"
}
$parent = Split-Path -Parent $DEST
if ($parent) {
  New-Item -ItemType Directory -Force -Path $parent | Out-Null
}

$MODULES = @(
  'java.base', 'java.datatransfer', 'java.desktop', 'java.logging', 'java.xml', 'java.prefs', 'java.naming', 'jdk.unsupported'
)

& jlink `
  --module-path $JMODS `
  --add-modules ($MODULES -join ',') `
  --no-header-files `
  --no-man-pages `
  --strip-debug `
  --compress=zip-6 `
  --output $DEST

Write-Host "Portable JRE created at $DEST"
