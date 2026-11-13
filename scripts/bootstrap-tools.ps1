# Bootstrap step of the root shortcuts (called by build-dist.ps1 before clean/build).
# Resolves every build tool from the pinned manifest tools\versions.env, prints the path + version of each
# (build log = provenance) and sets JAVA_HOME for this process only. Downloads go to <repo>\.tools\
# (gitignored); nothing is installed or changed globally. Exit 3 = a manual step is needed (command is printed).
param(
    [Parameter(Mandatory)] [string]$Repo,
    [Parameter(Mandatory)] [ValidateSet('amd64', 'arm64')] [string]$Arch
)
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

$manifest = @{}
foreach ($line in Get-Content -LiteralPath (Join-Path $Repo 'tools\versions.env')) {
    if ($line -match '^([A-Z0-9_]+)=(.*)$') { $manifest[$Matches[1]] = $Matches[2] }
}
$jdkVersion = $manifest['JDK_VERSION']
$url = $manifest["JDK_WINDOWS_$($Arch.ToUpperInvariant())_URL"]
$sha = $manifest["JDK_WINDOWS_$($Arch.ToUpperInvariant())_SHA256"]

if ($url) {
    $tools = Join-Path $Repo '.tools'
    $jdk = Join-Path $tools "jdk-$jdkVersion"
    if (-not (Test-Path -LiteralPath (Join-Path $jdk 'bin\java.exe'))) {
        # Leftovers of an interrupted download; the final directory only appears after a verified unpack.
        Get-ChildItem -LiteralPath $tools -Filter 'jdk-download.*' -Directory -ErrorAction SilentlyContinue |
            ForEach-Object { Remove-Item -Recurse -Force -LiteralPath $_.FullName }
        $tmp = Join-Path $tools "jdk-download.$PID"
        New-Item -ItemType Directory -Force -Path $tmp | Out-Null
        $zip = Join-Path $tmp 'jdk.zip'
        Write-Host "[bootstrap] downloading Temurin JDK ${jdkVersion}: $url"
        Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $zip
        # .NET instead of Get-FileHash: that cmdlet fails to load in Windows PowerShell started from PowerShell 7.
        $stream = [System.IO.File]::OpenRead($zip)
        try {
            $actual = [System.BitConverter]::ToString([System.Security.Cryptography.SHA256]::Create().ComputeHash($stream)).Replace('-', '').ToLowerInvariant()
        } finally {
            $stream.Dispose()
        }
        if ($actual -ne $sha) { throw "SHA-256 mismatch for the JDK download: got $actual, expected $sha (tools\versions.env)" }
        Write-Host "[bootstrap] jdk.zip: SHA-256 OK ($actual)"
        # System32 bsdtar reads zip; a GNU tar earlier in PATH (Git) cannot.
        & (Join-Path $env:SystemRoot 'System32\tar.exe') -xf $zip -C $tmp
        if ($LASTEXITCODE -ne 0) { throw "tar (JDK unpack) failed with exit code $LASTEXITCODE" }
        Move-Item -LiteralPath (Join-Path $tmp "jdk-$jdkVersion") -Destination $jdk
        Remove-Item -Recurse -Force -LiteralPath $tmp
    }
    $env:JAVA_HOME = $jdk
}

# No pinned archive for this arch (Windows arm64), or the cached copy: the JDK must report exactly the pinned build.
$reported = ''
if ($env:JAVA_HOME -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $reported = @(& (Join-Path $env:JAVA_HOME 'bin\java.exe') --version)[1]
    if ($LASTEXITCODE -ne 0) { throw "java --version failed with exit code $LASTEXITCODE" }
}
if ($reported -notmatch ('\(build ' + [regex]::Escape($jdkVersion) + '[-)]')) {
    Write-Host "JDK $jdkVersion not found (JAVA_HOME='$($env:JAVA_HOME)' reports '$reported')."
    Write-Host "No pinned download exists for Windows $Arch. Unpack a JDK $jdkVersion for this architecture and run:"
    Write-Host "  `$env:JAVA_HOME = '<folder of the JDK $jdkVersion>'; .\build_w11_$Arch.ps1"
    exit 3
}
Write-Host "[bootstrap] jdk: $($env:JAVA_HOME) $reported"
Write-Host "[bootstrap] gradle wrapper: $($manifest['GRADLE_VERSION']) sha256 $($manifest['GRADLE_SHA256']) (verified by the wrapper on download)"
& (Join-Path $Repo 'gradlew.bat') --version
if ($LASTEXITCODE -ne 0) { throw "gradlew --version failed with exit code $LASTEXITCODE" }
exit 0
