$ErrorActionPreference = 'Stop'

function Get-BiByteWinPackageConfig($Extension) {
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
  Remove-Item -Force -ErrorAction SilentlyContinue $final

  try {
    & $jpackage.Source @args

    $generated = Get-ChildItem -Path $workDir -Filter "*.$Type" -File | Select-Object -First 1
    if (-not $generated) { throw "No $($Type.ToUpper()) generated in temporary package directory: $workDir" }
    Move-Item -Force $generated $final
  } finally {
    Remove-Item -Recurse -Force -ErrorAction SilentlyContinue $workDir
  }

  if (-not (Test-Path $final)) { throw "Expected $($Type.ToUpper()) not found: $final" }

  Write-Host "$($Type.ToUpper()) created: $final"
}
