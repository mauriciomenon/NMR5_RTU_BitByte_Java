# Windows distributables (no WiX, no Launch4j, no compiler): for each runtime variant
#   runtime-minimo   = jlink runtime with only the modules the app needs
#   runtime-completo = jpackage default runtime (all JDK modules)
# builds a jpackage app-image, its zip, and a single-file exe (tools/sfx). Also copies the universal jar.
# Run through Gradle (packageWinDist), which sets JAVA_HOME, APP_NAME, VERSION, MAIN_CLASS, JAR_DIR,
# MAIN_JAR, ARCH, ICON, DEST and WORK.

$ErrorActionPreference = 'Stop'

foreach ($name in 'JAVA_HOME', 'APP_NAME', 'VERSION', 'MAIN_CLASS', 'JAR_DIR', 'MAIN_JAR', 'ARCH', 'ICON', 'DEST', 'WORK') {
  if (-not [Environment]::GetEnvironmentVariable($name)) { throw "Missing $name. Run through Gradle: gradlew packageWinDist" }
}
$app = $env:APP_NAME
$version = $env:VERSION
$dest = $env:DEST
$work = $env:WORK
$repo = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $env:JAR_DIR $env:MAIN_JAR
$icon = (Resolve-Path -LiteralPath $env:ICON).Path
$jpackage = Join-Path $env:JAVA_HOME 'bin\jpackage.exe'
# System32 bsdtar writes zip; a GNU tar earlier in PATH (Git) cannot.
$tar = Join-Path $env:SystemRoot 'System32\tar.exe'
$launcher = Join-Path $repo "tools\sfx\bin\nmr5_sfx_launcher-$($env:ARCH).exe"
foreach ($required in $jar, $jpackage, $tar, $launcher) {
  if (-not (Test-Path -LiteralPath $required -PathType Leaf)) { throw "Required file not found: $required" }
}

if (Test-Path -LiteralPath $work) { Remove-Item -Recurse -Force -LiteralPath $work }
New-Item -ItemType Directory -Force -Path $dest, (Join-Path $work 'in') | Out-Null
# Stage only the current jar: build\libs may hold jars of other versions.
Copy-Item -LiteralPath $jar -Destination (Join-Path $work 'in')

$jreMin = Join-Path $work 'jre-min'
$env:DEST = $jreMin
try { & (Join-Path $PSScriptRoot 'jlink-win.ps1') } finally { $env:DEST = $dest }

foreach ($variant in 'runtime-minimo', 'runtime-completo') {
  $imageParent = Join-Path $work $variant
  $jpackageArgs = @(
    '--type', 'app-image',
    '--name', $app,
    '--app-version', $version,
    '--input', (Join-Path $work 'in'),
    '--main-jar', $env:MAIN_JAR,
    '--main-class', $env:MAIN_CLASS,
    '--icon', $icon,
    '--dest', $imageParent
  )
  if ($variant -eq 'runtime-minimo') { $jpackageArgs += @('--runtime-image', $jreMin) }
  & $jpackage @jpackageArgs
  if ($LASTEXITCODE -ne 0) { throw "jpackage ($variant) failed with exit code $LASTEXITCODE" }

  $base = Join-Path $dest "$app-$version-w11-$($env:ARCH)-$variant"
  foreach ($stale in "$base.zip", "$base.exe") {
    if (Test-Path -LiteralPath $stale) { Remove-Item -Force -LiteralPath $stale }
  }
  & $tar -a -cf "$base.zip" -C $imageParent $app
  if ($LASTEXITCODE -ne 0) { throw "tar ($variant zip) failed with exit code $LASTEXITCODE" }
  & (Join-Path $repo 'tools\sfx\make_single_exe.ps1') -Launcher $launcher -Zip "$base.zip" `
    -CacheId "$app-$version-$variant" -ExeRel "$app\$app.exe" -Out "$base.exe"
}

Copy-Item -Force -LiteralPath $jar -Destination $dest
Write-Host "Windows distributables created in $dest"
