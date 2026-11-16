# NMR5 RTU BitByte (Java) launcher -- Windows PowerShell
$ErrorActionPreference = "Stop"

# Repo root: this script lives in scripts/variants/.
$ScriptDir = Split-Path -Parent (Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path))
# Newest built jar (version-aware sort), so a version bump needs no edit here.
$JarFile = Get-ChildItem (Join-Path $ScriptDir "build\libs\nmr5-rtu-bitbyte-java-*.jar") -ErrorAction SilentlyContinue |
    Where-Object { $_.BaseName -match '^nmr5-rtu-bitbyte-java-(\d+(\.\d+)+)$' } |
    Sort-Object { [version]($_.BaseName -replace '^nmr5-rtu-bitbyte-java-', '') } |
    Select-Object -Last 1 -ExpandProperty FullName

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
