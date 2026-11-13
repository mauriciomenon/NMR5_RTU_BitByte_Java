# Windows 11 amd64: clean, build, test and create all distributables in dist\w11\amd64\ (see README, Build rapido).
$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'scripts\build-dist.ps1') -Arch amd64
exit $LASTEXITCODE
