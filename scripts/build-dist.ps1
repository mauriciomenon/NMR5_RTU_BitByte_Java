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
# Pinned tools (tools\versions.env): sets JAVA_HOME to the repo-local JDK, exit 3 when a manual step is needed.
& (Join-Path $PSScriptRoot 'bootstrap-tools.ps1') -Repo $repo -Arch $Arch
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

# Release products come only from committed sources, so the printed commit names exactly what was packaged.
if (Test-Path (Join-Path $repo '.git')) {
    $dirty = & git -C $repo status --porcelain --untracked-files=no
    if ($LASTEXITCODE -ne 0) { throw "git status failed ($LASTEXITCODE)" }
    if ($dirty) {
        [Console]::Error.WriteLine('Uncommitted changes; commit or stash them before building release products:')
        $dirty | ForEach-Object { [Console]::Error.WriteLine($_) }
        exit 2
    }
    Write-Host "Source: $(& git -C $repo describe --tags --always) ($(& git -C $repo rev-parse HEAD))"
}
# Build number and UTC date shown in About (jar manifest); without git the app shows "build dev".
$stamp = @()
if (Test-Path (Join-Path $repo '.git')) {
    $buildNumber = (& git -C $repo rev-list --count HEAD).Trim()
    if ($LASTEXITCODE -ne 0) { throw "git rev-list failed ($LASTEXITCODE)" }
    $buildDate = [DateTime]::UtcNow.ToString('yyyy-MM-dd')
    $stamp = @("-PbuildNumber=$buildNumber", "-PbuildDate=$buildDate")
    Write-Host "Build: $buildNumber ($buildDate)"
}

# Clean intermediates only. dist\w11\<arch> is replaced only after build, tests and packaging pass;
# build\release\ holds collected release products and is never touched.
$dist = Join-Path $repo "dist\w11\$Arch"
$stageRel = "dist/.stage/w11-$Arch"
$stage = Join-Path $repo $stageRel
$buildDir = Join-Path $repo 'build'
function Remove-Intermediates {
    $stale = @($stage, (Join-Path $repo '.gradle'))
    if (Test-Path -LiteralPath $buildDir) {
        $stale += Get-ChildItem -LiteralPath $buildDir -Force | Where-Object { $_.Name -ne 'release' } | ForEach-Object { $_.FullName }
    }
    foreach ($path in $stale) {
        if (Test-Path -LiteralPath $path) { Remove-Item -Recurse -Force -LiteralPath $path }
    }
}
Remove-Intermediates

Push-Location $repo
try {
    # auto-detect off: the toolchain can only be the bootstrap JDK that runs Gradle, never another JDK of this machine.
    & (Join-Path $repo 'gradlew.bat') --no-daemon '-Dorg.gradle.java.installations.auto-detect=false' build packageWinDist "-PdistDir=$stageRel" @stamp
    if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }
} finally {
    Pop-Location
}

if (-not (Test-Path -LiteralPath $stage) -or @(Get-ChildItem -LiteralPath $stage -File).Count -eq 0) {
    throw "No products found in $stage"
}
if (Test-Path -LiteralPath $dist) { Remove-Item -Recurse -Force -LiteralPath $dist }
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $dist) | Out-Null
Move-Item -LiteralPath $stage -Destination $dist
$stageParent = Join-Path $repo 'dist\.stage'
if ((Test-Path -LiteralPath $stageParent) -and -not (Get-ChildItem -LiteralPath $stageParent -Force)) {
    Remove-Item -LiteralPath $stageParent
}
# The products are in dist\ now: leave no intermediates in the tree (build\ stays only when it holds release\).
Remove-Intermediates
if ((Test-Path -LiteralPath $buildDir) -and -not (Get-ChildItem -LiteralPath $buildDir -Force)) {
    Remove-Item -LiteralPath $buildDir
}
$products = @(Get-ChildItem -LiteralPath $dist -File | Sort-Object Name)
Write-Host "Products in ${dist}:"
foreach ($product in $products) {
    Write-Host ('  {0,10:N2} MB  {1}' -f ($product.Length / 1MB), $product.Name)
}
