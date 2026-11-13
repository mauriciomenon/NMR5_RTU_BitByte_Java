# Build a small Windows .exe wrapper using Launch4j (opt-in: Launch4j is not a required tool).
# Creates a temp config using the package metadata supplied by Gradle or env vars.
# Uses a portable JRE folder named 'jre' next to the .exe if present.
#
# Usage (PowerShell): set LAUNCH4J_EXE, APP_NAME, VERSION, JAR_DIR, MAIN_JAR, ICON, DEST, then run ./scripts/launch4j-win.ps1

$ErrorActionPreference = 'Stop'

if (-not $env:APP_NAME -or -not $env:VERSION -or -not $env:JAR_DIR -or -not $env:MAIN_JAR -or -not $env:ICON -or -not $env:DEST) {
  throw 'Missing package metadata. Run through Gradle or set APP_NAME, VERSION, JAR_DIR, MAIN_JAR, ICON, and DEST.'
}
$APP_NAME = $env:APP_NAME
$VERSION = $env:VERSION
$JAR = Join-Path $env:JAR_DIR $env:MAIN_JAR
$OUTDIR = $env:DEST
$OUTEXE = "$OUTDIR\$APP_NAME-$VERSION.exe"
$ICON = $env:ICON

function Resolve-AbsolutePath($Path) {
  $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Path)
}

function ConvertTo-XmlText($Value) {
  [System.Security.SecurityElement]::Escape($Value)
}

if (-not (Test-Path $JAR)) {
  throw "Jar not found: $JAR. Run 'gradlew build' or set VERSION correctly."
}
if (-not (Test-Path -LiteralPath $ICON -PathType Leaf)) {
  throw "Icon not found: $ICON"
}

$LAUNCH4J = ${env:LAUNCH4J_EXE}
if (-not $LAUNCH4J) {
  throw 'LAUNCH4J_EXE not set (path to launch4jc.exe)'
}
if (-not (Test-Path $LAUNCH4J)) {
  throw "Launch4j not found: $LAUNCH4J"
}

New-Item -ItemType Directory -Force -Path $OUTDIR | Out-Null
$JAR_XML = ConvertTo-XmlText (Resolve-AbsolutePath $JAR)
$OUTEXE_XML = ConvertTo-XmlText (Resolve-AbsolutePath $OUTEXE)
$ICON_XML = ConvertTo-XmlText (Resolve-AbsolutePath $ICON)

# The jar is Java 25 bytecode (class file 69): an older JRE cannot run it.
$xml = @(
  '<launch4jConfig>',
  '  <dontWrapJar>false</dontWrapJar>',
  '  <headerType>gui</headerType>',
  "  <jar>$JAR_XML</jar>",
  "  <outfile>$OUTEXE_XML</outfile>",
  '  <priority>normal</priority>',
  '  <downloadUrl>https://adoptium.net/temurin/releases/?version=25</downloadUrl>',
  '  <customProcName>false</customProcName>',
  '  <stayAlive>false</stayAlive>',
  "  <icon>$ICON_XML</icon>",
  '  <jre>',
  '    <path>jre</path>',
  '    <minVersion>25</minVersion>',
  '    <jdkPreference>preferJre</jdkPreference>',
  '  </jre>',
  '</launch4jConfig>'
)

$temp = New-TemporaryFile
try {
  $xml | Set-Content -Path $temp.FullName -Encoding UTF8
  & "$LAUNCH4J" "$($temp.FullName)"
  if ($LASTEXITCODE -ne 0) { throw "Launch4j failed with exit code $LASTEXITCODE" }
} finally {
  Remove-Item -Force -ErrorAction SilentlyContinue $temp.FullName
}
if (-not (Test-Path -LiteralPath $OUTEXE -PathType Leaf)) { throw "Launch4j did not produce: $OUTEXE" }

Write-Host "Launch4j .exe generated: $OUTEXE"
