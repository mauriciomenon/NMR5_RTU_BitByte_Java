# Shared body of the root shortcuts build_w11_<arch>.ps1: host check, clean, build + tests, all distributables.
param(
    [Parameter(Mandatory)] [ValidateSet('amd64', 'arm64')] [string]$Arch
)
$ErrorActionPreference = 'Stop'

$hostArch = switch ([System.Runtime.InteropServices.RuntimeInformation]::OSArchitecture.ToString()) {
    'X64' { 'amd64' }
    'Arm64' { 'arm64' }
    default { $_ }
}
if ($env:OS -ne 'Windows_NT' -or $hostArch -ne $Arch) {
    Write-Host "This shortcut builds on Windows $Arch only (host: $($env:OS) $hostArch). No cross builds."
    exit 2
}

$repo = Split-Path -Parent $PSScriptRoot
# Pinned JDK (README "Ferramentas e versoes"); JAVA_HOME wins when it points to a real JDK.
$pinnedJdk = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot'
if (-not $env:JAVA_HOME -or -not (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    if (-not (Test-Path -LiteralPath (Join-Path $pinnedJdk 'bin\java.exe'))) {
        throw "JDK not found. Install Temurin JDK 25 ($pinnedJdk) or set JAVA_HOME to a JDK 25."
    }
    $env:JAVA_HOME = $pinnedJdk
}

# Clean intermediates only. build\release\ holds collected release products and is never touched.
$dist = Join-Path $repo "dist\w11\$Arch"
$stale = @($dist, (Join-Path $repo '.gradle'))
$buildDir = Join-Path $repo 'build'
if (Test-Path -LiteralPath $buildDir) {
    $stale += Get-ChildItem -LiteralPath $buildDir -Force | Where-Object { $_.Name -ne 'release' } | ForEach-Object { $_.FullName }
}
foreach ($path in $stale) {
    if (Test-Path -LiteralPath $path) { Remove-Item -Recurse -Force -LiteralPath $path }
}

Push-Location $repo
try {
    & (Join-Path $repo 'gradlew.bat') --no-daemon build packageWinDist
    if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }
} finally {
    Pop-Location
}

$products = @(Get-ChildItem -LiteralPath $dist -File | Sort-Object Name)
if ($products.Count -eq 0) { throw "No products found in $dist" }
Write-Host "Products in ${dist}:"
foreach ($product in $products) {
    Write-Host ('  {0,10:N2} MB  {1}' -f ($product.Length / 1MB), $product.Name)
}
