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
$tools = Join-Path $Repo '.tools'

# Downloads a pinned zip, checks its SHA-256 and unpacks its top folder <name>-<version> to .tools\<name>-<version>.
function Install-PinnedZip([string]$Name, [string]$Version, [string]$Url, [string]$Sha) {
    $final = Join-Path $tools "$Name-$Version"
    if (Test-Path -LiteralPath $final) { return $final }
    # Leftovers of an interrupted download; the final directory only appears after a verified unpack.
    Get-ChildItem -LiteralPath $tools -Filter "$Name-download.*" -Directory -ErrorAction SilentlyContinue |
        ForEach-Object { Remove-Item -Recurse -Force -LiteralPath $_.FullName }
    $tmp = Join-Path $tools "$Name-download.$PID"
    New-Item -ItemType Directory -Force -Path $tmp | Out-Null
    $zip = Join-Path $tmp "$Name.zip"
    Write-Host "[bootstrap] downloading $Name ${Version}: $Url"
    # SourceForge answers a browser user agent with an HTML page instead of the file.
    Invoke-WebRequest -UseBasicParsing -UserAgent 'curl/8' -Uri $Url -OutFile $zip
    # .NET instead of Get-FileHash: that cmdlet fails to load in Windows PowerShell started from PowerShell 7.
    $stream = [System.IO.File]::OpenRead($zip)
    try {
        $actual = [System.BitConverter]::ToString([System.Security.Cryptography.SHA256]::Create().ComputeHash($stream)).Replace('-', '').ToLowerInvariant()
    } finally {
        $stream.Dispose()
    }
    if ($actual -ne $Sha) { throw "SHA-256 mismatch for the $Name download: got $actual, expected $Sha (tools\versions.env)" }
    Write-Host "[bootstrap] $Name.zip: SHA-256 OK ($actual)"
    # System32 bsdtar reads zip; a GNU tar earlier in PATH (Git) cannot.
    & (Join-Path $env:SystemRoot 'System32\tar.exe') -xf $zip -C $tmp | Out-Host
    if ($LASTEXITCODE -ne 0) { throw "tar ($Name unpack) failed with exit code $LASTEXITCODE" }
    Move-Item -LiteralPath (Join-Path $tmp "$Name-$Version") -Destination $final
    Remove-Item -Recurse -Force -LiteralPath $tmp
    return $final
}

$platform = "JDK_WINDOWS_$($Arch.ToUpperInvariant())"
# A platform whose JDK comes from another vendor pins its own build number (JDK_<OS>_<ARCH>_VERSION).
$jdkVersion = if ($manifest["${platform}_VERSION"]) { $manifest["${platform}_VERSION"] } else { $manifest['JDK_VERSION'] }
if ($manifest["${platform}_URL"]) {
    $env:JAVA_HOME = Install-PinnedZip 'jdk' $jdkVersion $manifest["${platform}_URL"] $manifest["${platform}_SHA256"]
}

# No pinned archive for this arch, or the cached copy: the JDK must report exactly the pinned build.
$reported = ''
if ($env:JAVA_HOME -and (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $reported = @(& (Join-Path $env:JAVA_HOME 'bin\java.exe') --version)[1]
    if ($LASTEXITCODE -ne 0) { throw "java --version failed with exit code $LASTEXITCODE" }
}
if ($reported -notmatch ('\(build ' + [regex]::Escape($jdkVersion) + '[-)]')) {
    Write-Host "JDK $jdkVersion not found (JAVA_HOME='$($env:JAVA_HOME)' reports '$reported')."
    Write-Host "Delete that folder if it is a broken copy under .tools (the next run downloads it again), or unpack a JDK $jdkVersion for Windows $Arch and run:"
    Write-Host "  `$env:JAVA_HOME = '<folder of the JDK $jdkVersion>'; .\build_w11_$Arch.ps1"
    exit 3
}
Write-Host "[bootstrap] jdk: $($env:JAVA_HOME) $reported"

# makensis for the installer; scripts\package-win-dist.ps1 looks for it at this path.
$nsis = Install-PinnedZip 'nsis' $manifest['NSIS_VERSION'] $manifest['NSIS_URL'] $manifest['NSIS_SHA256']
Write-Host "[bootstrap] nsis: $nsis $(& (Join-Path $nsis 'makensis.exe') /VERSION)"

Write-Host "[bootstrap] gradle wrapper: $($manifest['GRADLE_VERSION']) sha256 $($manifest['GRADLE_SHA256']) (verified by the wrapper on download)"
& (Join-Path $Repo 'gradlew.bat') --version
if ($LASTEXITCODE -ne 0) { throw "gradlew --version failed with exit code $LASTEXITCODE" }
exit 0
