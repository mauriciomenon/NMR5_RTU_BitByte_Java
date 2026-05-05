# Build a small Windows .exe wrapper using Launch4j.
# Creates a temp config using the package metadata supplied by Gradle or env vars.
# Uses a portable JRE folder named 'jre' next to the .exe if present.
#
# Usage (PowerShell): set APP_NAME, VERSION, JAR_DIR, MAIN_JAR, ICON, DEST, then run ./scripts/launch4j-win.ps1

$ErrorActionPreference = 'Stop'

if (-not $env:APP_NAME -or -not $env:VERSION -or -not $env:JAR_DIR -or -not $env:MAIN_JAR -or -not $env:ICON -or -not $env:DEST) {
  Write-Error "Missing package metadata. Run through Gradle or set APP_NAME, VERSION, JAR_DIR, MAIN_JAR, ICON, and DEST."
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

function Escape-XmlText($Value) {
  [System.Security.SecurityElement]::Escape($Value)
}

if (-not (Test-Path $JAR)) {
  Write-Error "Jar not found: $JAR. Run 'gradle build' or set VERSION correctly."
}
if (-not (Test-Path -LiteralPath $ICON -PathType Leaf)) {
  Write-Error "Icon not found: $ICON"
}

New-Item -ItemType Directory -Force -Path $OUTDIR | Out-Null
$JAR_XML = Escape-XmlText (Resolve-AbsolutePath $JAR)
$OUTEXE_XML = Escape-XmlText (Resolve-AbsolutePath $OUTEXE)
$ICON_XML = Escape-XmlText (Resolve-AbsolutePath $ICON)

$LAUNCH4J = ${env:LAUNCH4J_EXE}
if (-not $LAUNCH4J) {
  Write-Error "LAUNCH4J_EXE not set"
}

if (-not (Test-Path $LAUNCH4J)) {
  Write-Error "Launch4j not found. Set LAUNCH4J_EXE env var or install via Chocolatey."
}

$temp = New-TemporaryFile
$xml = @"
<launch4jConfig>
  <dontWrapJar>false</dontWrapJar>
  <headerType>gui</headerType>
  <jar>$JAR_XML</jar>
  <outfile>$OUTEXE_XML</outfile>
  <priority>normal</priority>
  <downloadUrl>https://java.com/download</downloadUrl>
  <customProcName>false</customProcName>
  <stayAlive>false</stayAlive>
  <icon>$ICON_XML</icon>
  <jre>
    <path>jre</path>
    <minVersion>1.8.0</minVersion>
    <jdkPreference>preferJre</jdkPreference>
  </jre>
</launch4jConfig>
"@

try {
  $xml | Set-Content -Path $temp.FullName -Encoding UTF8
  & "$LAUNCH4J" "$($temp.FullName)"
} finally {
  Remove-Item -Force -ErrorAction SilentlyContinue $temp.FullName
}

Write-Host "Launch4j .exe generated: $OUTEXE"
