# Windows 11 arm64: clean, build, test and create all distributables in dist\w11\arm64\ (see README, Build rapido).
$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'scripts\build-dist.ps1') -Arch arm64
exit $LASTEXITCODE
