# Build a single-file exe: prebuilt launcher + zip payload + footer. Needs only PowerShell (no compiler).
# Layout: [launcher exe][zip][utf8 "cacheId|exeRelPath"][u32 cfgLen][u64 zipLen]["NMR5SFX1"]
param(
    [Parameter(Mandatory)] [string]$Launcher,
    [Parameter(Mandatory)] [string]$Zip,
    [Parameter(Mandatory)] [string]$CacheId,
    [Parameter(Mandatory)] [string]$ExeRel,
    [Parameter(Mandatory)] [string]$Out
)
$ErrorActionPreference = 'Stop'

foreach ($required in $Launcher, $Zip) {
    if (-not (Test-Path -LiteralPath $required -PathType Leaf)) { throw "File not found: $required" }
}
if ($CacheId -notmatch '^[A-Za-z0-9._-]+$') { throw "CacheId has unsupported characters: $CacheId" }
if ($ExeRel -match '\.\.' -or $ExeRel -match '^[\\/]' -or $ExeRel -match ':') { throw "ExeRel must be a relative path inside the zip: $ExeRel" }

# Content hash in the cache dir name: a rebuilt payload never reuses a stale extraction.
# .NET instead of Get-FileHash: that cmdlet fails to load when Windows PowerShell inherits a PowerShell 7 PSModulePath.
$zipStream = [IO.File]::OpenRead($Zip)
try {
    $hash = [BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($zipStream)).Replace('-', '').Substring(0, 12).ToLower()
} finally { $zipStream.Dispose() }
$cfg = [Text.Encoding]::UTF8.GetBytes("$CacheId-$hash|$ExeRel")
$zipLen = (Get-Item -LiteralPath $Zip).Length
$stream = [IO.File]::Create($Out)
try {
    foreach ($src in $Launcher, $Zip) {
        $reader = [IO.File]::OpenRead($src)
        try { $reader.CopyTo($stream) } finally { $reader.Dispose() }
    }
    $stream.Write($cfg, 0, $cfg.Length)
    $stream.Write([BitConverter]::GetBytes([uint32]$cfg.Length), 0, 4)
    $stream.Write([BitConverter]::GetBytes([uint64]$zipLen), 0, 8)
    $stream.Write([Text.Encoding]::ASCII.GetBytes('NMR5SFX1'), 0, 8)
} finally { $stream.Dispose() }
Write-Output ('{0}: {1:N1} MB' -f $Out, ((Get-Item -LiteralPath $Out).Length / 1MB))
