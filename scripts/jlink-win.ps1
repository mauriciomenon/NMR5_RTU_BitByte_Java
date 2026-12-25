# Build a minimal portable JRE (Windows) for jpackage/Launch4j.
# Output: $env:DEST (default build\native\win\slim\jre). DEST must not exist yet.
# Usage (PowerShell):
#   $env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"; ./scripts/jlink-win.ps1

$ErrorActionPreference = 'Stop'

if (-not $env:JAVA_HOME) { throw 'JAVA_HOME not set' }
$jlink = Join-Path $env:JAVA_HOME 'bin\jlink.exe'
if (-not (Test-Path -LiteralPath $jlink -PathType Leaf)) {
  throw "jlink not found at $jlink (JAVA_HOME must point to a JDK)"
}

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

$DEST = if ($env:DEST) { $env:DEST } else { 'build\native\win\slim\jre' }
Assert-BitByteJLinkDest $DEST
if (Test-Path $DEST) {
  throw "DEST already exists; remove it or choose another DEST: $DEST"
}
$parent = Split-Path -Parent $DEST
if ($parent) {
  New-Item -ItemType Directory -Force -Path $parent | Out-Null
}

# Module set reported by jdeps for the app jar. No --module-path: jlink uses JAVA_HOME\jmods when
# present, otherwise links from the run-time image (Temurin 24+ ships without jmods).
$MODULES = @('java.base', 'java.desktop', 'java.logging', 'java.prefs')

& $jlink `
  --add-modules ($MODULES -join ',') `
  --no-header-files `
  --no-man-pages `
  --strip-debug `
  --compress=zip-6 `
  --output $DEST
if ($LASTEXITCODE -ne 0) { throw "jlink failed with exit code $LASTEXITCODE" }

Write-Host "Portable JRE created at $DEST"
