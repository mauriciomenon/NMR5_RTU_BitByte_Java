$ErrorActionPreference = 'Stop'

function Assert-BiByteSafeNamePart($Name, $Value) {
  if ([string]::IsNullOrWhiteSpace($Value)) {
    throw "$Name is empty"
  }
  if ($Value.Contains('/') -or $Value.Contains('\') -or $Value.Contains('..')) {
    throw "$Name must not contain path separators or '..': $Value"
  }
  if ($Value -notmatch '^[A-Za-z0-9._+-]+$') {
    throw "$Name contains unsupported characters: $Value"
  }
}

function Assert-BiByteMainClass($Value) {
  if ($Value -notmatch '^[A-Za-z_][A-Za-z0-9_]*(\.[A-Za-z_][A-Za-z0-9_]*)*$') {
    throw "MAIN_CLASS contains unsupported characters: $Value"
  }
}

function Assert-BiByteMainJar($Value) {
  Assert-BiByteSafeNamePart 'MAIN_JAR' $Value
  if (-not $Value.EndsWith('.jar', [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "MAIN_JAR must end with .jar: $Value"
  }
}

function Assert-BiByteOutputRoot($Name, $Value) {
  if ([string]::IsNullOrWhiteSpace($Value)) {
    throw "$Name must be a non-root output directory"
  }

  $full = [System.IO.Path]::GetFullPath($Value)
  $root = [System.IO.Path]::GetPathRoot($full)
  $trimmedFull = $full.TrimEnd([System.IO.Path]::DirectorySeparatorChar, [System.IO.Path]::AltDirectorySeparatorChar)
  $trimmedRoot = $root.TrimEnd([System.IO.Path]::DirectorySeparatorChar, [System.IO.Path]::AltDirectorySeparatorChar)
  if ($trimmedFull -eq $trimmedRoot) {
    throw "$Name must be a non-root output directory"
  }

  $parts = $Value -split '[\\/]+'
  if ($parts -contains '..') {
    throw "$Name must not contain '..' path components: $Value"
  }
}

function Get-BiByteWinPackageConfig($Extension) {
  if ($Extension -notin @('exe', 'msi')) {
    throw "Unsupported package extension: $Extension"
  }

  $version = if ($env:VERSION) { $env:VERSION } else { $null }
  $appName = if ($env:APP_NAME) { $env:APP_NAME } else { 'BiByte' }
  $mainClass = if ($env:MAIN_CLASS) { $env:MAIN_CLASS } else { $null }
  $jarDir = if ($env:JAR_DIR) { $env:JAR_DIR } else { 'build\libs' }
  $mainJar = if ($env:MAIN_JAR) { $env:MAIN_JAR } else { "$appName-$version.jar" }
  $arch = if ($env:ARCH) { $env:ARCH } else { 'amd64' }
  $icon = if ($env:ICON) { $env:ICON } else { 'process-icon1.ico' }
  $dest = if ($env:DEST) { $env:DEST } else { "build\native\win\$Extension" }

  if (-not $version -or -not $mainClass) {
    throw 'Missing VERSION/main class. Run through Gradle or set VERSION and MAIN_CLASS.'
  }

  Assert-BiByteSafeNamePart 'VERSION' $version
  Assert-BiByteSafeNamePart 'APP_NAME' $appName
  Assert-BiByteMainClass $mainClass
  Assert-BiByteMainJar $mainJar
  Assert-BiByteSafeNamePart 'ARCH' $arch
  Assert-BiByteOutputRoot 'DEST' $dest

  [pscustomobject]@{
    Version = $version
    AppName = $appName
    MainClass = $mainClass
    JarDir = $jarDir
    MainJar = $mainJar
    Arch = $arch
    Icon = $icon
    Dest = $dest
    FinalName = "$appName-$version-windows-$arch.$Extension"
  }
}

function Invoke-BiByteWinJPackage($Type) {
  $config = Get-BiByteWinPackageConfig $Type
  New-Item -ItemType Directory -Force -Path $config.Dest | Out-Null

  $jarPath = Join-Path $config.JarDir $config.MainJar
  if (-not (Test-Path $jarPath)) { throw "Main JAR not found: $jarPath" }

  $workDir = Join-Path ([System.IO.Path]::GetTempPath()) ([System.Guid]::NewGuid().ToString())
  New-Item -ItemType Directory -Force -Path $workDir | Out-Null

  $jpackage = Get-Command jpackage -ErrorAction Stop
  $args = @(
    '--type', $Type,
    '--name', $config.AppName,
    '--app-version', $config.Version,
    '--input', $config.JarDir,
    '--main-jar', $config.MainJar,
    '--main-class', $config.MainClass,
    '--dest', $workDir
  )

  if (Test-Path $config.Icon) {
    $args += @('--icon', $config.Icon)
  }

  $final = Join-Path $config.Dest $config.FinalName
  if (Test-Path $final) {
    Remove-Item -Force $final
  }

  try {
    & $jpackage.Source @args

    $generated = Get-ChildItem -Path $workDir -Filter "*.$Type" -File | Sort-Object Name | Select-Object -Last 1
    if (-not $generated) { throw "No $($Type.ToUpper()) generated in temporary package directory: $workDir" }
    Move-Item -Force $generated $final
  } finally {
    if (Test-Path $workDir) {
      Remove-Item -Recurse -Force $workDir
    }
  }

  if (-not (Test-Path $final)) { throw "Expected $($Type.ToUpper()) not found: $final" }

  Write-Host "$($Type.ToUpper()) created: $final"
}
