# "make clean": removes build intermediates (build\ except build\release\, .gradle\, dist\.stage\).
# -Dist also removes the products in dist\. .tools\ (pinned JDK and NSIS downloads) is kept.
param([switch]$Dist)
$ErrorActionPreference = 'Stop'

$Root = $PSScriptRoot
$Targets = @((Join-Path $Root '.gradle'), (Join-Path $Root 'dist\.stage'))
$BuildDir = Join-Path $Root 'build'
if (Test-Path -LiteralPath $BuildDir) {
    # build\release\ holds collected release products (prepareRelease); it is kept like the shortcuts do.
    $Targets += Get-ChildItem -LiteralPath $BuildDir -Force | Where-Object { $_.Name -ne 'release' } | ForEach-Object { $_.FullName }
}
if ($Dist) { $Targets += Join-Path $Root 'dist' }
foreach ($Target in $Targets) {
    if (Test-Path -LiteralPath $Target) {
        Remove-Item -Recurse -Force -LiteralPath $Target
        Write-Output "removed $Target"
    }
}
