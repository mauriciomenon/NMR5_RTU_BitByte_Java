# BitByte Launcher -- Windows PowerShell
$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$JarFile = Join-Path $ScriptDir "build\libs\BitByte-7.0.0.jar"

# Detect JAR if version changed
if (-not (Test-Path $JarFile)) {
    $JarFile = Get-ChildItem (Join-Path $ScriptDir "build\libs\BitByte-*.jar") |
        Sort-Object Name | Select-Object -Last 1 -ExpandProperty FullName
}

if (-not $JarFile -or -not (Test-Path $JarFile)) {
    Write-Host "JAR not found. Run 'gradle build' first." -ForegroundColor Red
    exit 1
}

# Use JAVA_HOME or system java
if ($env:JAVA_HOME) {
    $JavaCmd = Join-Path $env:JAVA_HOME "bin\java.exe"
    if (-not (Test-Path $JavaCmd)) {
        $JavaCmd = "java"
    }
} else {
    $JavaCmd = "java"
}

& $JavaCmd -jar $JarFile @args
