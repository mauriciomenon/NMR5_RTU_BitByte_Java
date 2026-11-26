# Windows distributables (no WiX, no Launch4j, no compiler): for each runtime variant
#   runtime-minimo   = jlink runtime with only the modules the app needs
#   runtime-completo = jpackage default runtime (all JDK modules)
# builds a jpackage app-image, its zip, and a single-file exe (tools/sfx). Also builds the NSIS installer of the
# runtime-minimo app folder (tools/nsis/installer.nsi) and copies the universal jar.
# Run through Gradle (packageWinDist), which sets JAVA_HOME, APP_NAME, VERSION, MAIN_CLASS, JAR_DIR,
# MAIN_JAR, ARCH, ICON, DEST and WORK. APP_NAME is the slug (exe, folder and file names); APP_DISPLAY_NAME is the
# name people see (exe description, installer, Start menu).

$ErrorActionPreference = 'Stop'

foreach ($name in 'JAVA_HOME', 'APP_NAME', 'APP_DISPLAY_NAME', 'VERSION', 'MAIN_CLASS', 'JAR_DIR', 'MAIN_JAR', 'ARCH', 'ICON', 'DEST', 'WORK') {
  if (-not [Environment]::GetEnvironmentVariable($name)) { throw "Missing $name. Run through Gradle: gradlew packageWinDist" }
}
$app = $env:APP_NAME
$display = $env:APP_DISPLAY_NAME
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
    '--description', $display,
    '--vendor', 'Mauricio Menon',
    # The "Copyright" field of the exe properties shows the license, not jpackage's default (year only).
    '--copyright', 'GPL-2.0-or-later',
    '--input', (Join-Path $work 'in'),
    '--main-jar', $env:MAIN_JAR,
    '--main-class', $env:MAIN_CLASS,
    '--icon', $icon,
    '--dest', $imageParent
  )
  if ($variant -eq 'runtime-minimo') { $jpackageArgs += @('--runtime-image', $jreMin) }
  & $jpackage @jpackageArgs
  if ($LASTEXITCODE -ne 0) { throw "jpackage ($variant) failed with exit code $LASTEXITCODE" }
  # The app folder carries the licenses: zip, single-file exe and installer all take them from here.
  foreach ($license in 'LICENSE', 'LICENSE-GPL-3.0') {
    Copy-Item -LiteralPath (Join-Path $repo $license) -Destination (Join-Path $imageParent "$app\$license")
  }

  $base = Join-Path $dest "$app-$version-w11-$($env:ARCH)-$variant"
  foreach ($stale in "$base.zip", "$base.exe") {
    if (Test-Path -LiteralPath $stale) { Remove-Item -Force -LiteralPath $stale }
  }
  & $tar -a -cf "$base.zip" -C $imageParent $app
  if ($LASTEXITCODE -ne 0) { throw "tar ($variant zip) failed with exit code $LASTEXITCODE" }
  & (Join-Path $repo 'tools\sfx\make_single_exe.ps1') -Launcher $launcher -Zip "$base.zip" `
    -CacheId "$app-$variant-$version" -ExeRel "$app\$app.exe" -Out "$base.exe" `
    -VersionFrom (Join-Path $imageParent "$app\$app.exe")
}

# Installer of the minimal-runtime app folder. makensis is the pinned copy the root shortcut bootstrap unpacks.
$nsisVersion = (Select-String -LiteralPath (Join-Path $repo 'tools\versions.env') -Pattern '^NSIS_VERSION=(.*)$').Matches[0].Groups[1].Value
$makensis = Join-Path $repo ".tools\nsis-$nsisVersion\makensis.exe"
if (-not (Test-Path -LiteralPath $makensis -PathType Leaf)) {
  throw "makensis not found: $makensis (run .\build_w11_$($env:ARCH).ps1 once; its bootstrap downloads NSIS $nsisVersion)"
}
$installer = Join-Path $dest "$app-$version-w11-$($env:ARCH)-installer.exe"
if (Test-Path -LiteralPath $installer) { Remove-Item -Force -LiteralPath $installer }
& $makensis /V2 "/DAPP_NAME=$app" "/DDISPLAY_NAME=$display" "/DVERSION=$version" "/DSRC_DIR=$(Join-Path $work "runtime-minimo\$app")" `
  "/DICON=$icon" "/DOUT_FILE=$installer" (Join-Path $repo 'tools\nsis\installer.nsi')
if ($LASTEXITCODE -ne 0) { throw "makensis failed with exit code $LASTEXITCODE" }

Copy-Item -Force -LiteralPath $jar -Destination $dest
Write-Host "Windows distributables created in $dest"
