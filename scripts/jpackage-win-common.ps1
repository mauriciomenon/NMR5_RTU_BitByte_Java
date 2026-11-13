$ErrorActionPreference = 'Stop'

function Invoke-BitBytePackageValidator($Mode, $Type, $IconExtension) {
  $validator = Join-Path $PSScriptRoot 'ValidatePackageEnv.java'
  if (-not (Test-Path -LiteralPath $validator -PathType Leaf)) {
    throw "Packaging validator not found: $validator"
  }
  & java $validator $Mode $Type $IconExtension
  if ($LASTEXITCODE -ne 0) {
    throw 'Packaging validation failed'
  }
}

function Get-BitByteWinPackageConfig($Extension) {
  if ($Extension -notin @('exe', 'msi')) {
    throw "Unsupported package extension: $Extension"
  }

  $version = if ($env:VERSION) { $env:VERSION } else { $null }
  $appName = if ($env:APP_NAME) { $env:APP_NAME } else { $null }
  $mainClass = if ($env:MAIN_CLASS) { $env:MAIN_CLASS } else { $null }
  $jarDir = if ($env:JAR_DIR) { $env:JAR_DIR } else { $null }
  $mainJar = if ($env:MAIN_JAR) { $env:MAIN_JAR } else { $null }
  $arch = if ($env:ARCH) { $env:ARCH } else { 'amd64' }
  $icon = if ($env:ICON) { $env:ICON } else { $null }
  $dest = if ($env:DEST) { $env:DEST } else { $null }

  if (-not $version -or -not $appName -or -not $mainClass -or -not $jarDir -or -not $mainJar -or -not $icon -or -not $dest) {
    throw 'Missing package metadata. Run through Gradle or set APP_NAME, VERSION, MAIN_CLASS, JAR_DIR, MAIN_JAR, ICON, and DEST.'
  }

  Invoke-BitBytePackageValidator 'jpackage' $Extension 'ico'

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

function Invoke-BitByteWinJPackage($Type) {
  $config = Get-BitByteWinPackageConfig $Type
  New-Item -ItemType Directory -Force -Path $config.Dest | Out-Null

  $jarPath = Join-Path $config.JarDir $config.MainJar
  if (-not (Test-Path $jarPath)) { throw "Main JAR not found: $jarPath" }

  $workDir = Join-Path ([System.IO.Path]::GetTempPath()) ([System.Guid]::NewGuid().ToString())
  New-Item -ItemType Directory -Force -Path $workDir | Out-Null

  $jpackage = Get-Command jpackage -ErrorAction Stop
  $jpackageArgs = @(
    '--type', $Type,
    '--name', $config.AppName,
    '--app-version', $config.Version,
    '--input', $config.JarDir,
    '--main-jar', $config.MainJar,
    '--main-class', $config.MainClass,
    '--dest', $workDir
  )

  if ($config.Icon) {
    if (-not (Test-Path -LiteralPath $config.Icon -PathType Leaf)) {
      throw "Icon not found: $($config.Icon)"
    }
    $jpackageArgs += @('--icon', $config.Icon)
  }

  $final = Join-Path $config.Dest $config.FinalName
  if (Test-Path $final) {
    Remove-Item -Force $final
  }

  try {
    & $jpackage.Source @jpackageArgs
    if ($LASTEXITCODE -ne 0) { throw "jpackage failed with exit code $LASTEXITCODE" }

    $generated = Get-ChildItem -Path $workDir -Filter "*.$Type" -File | Sort-Object Name | Select-Object -Last 1
    if (-not $generated) { throw "No $($Type.ToUpper()) generated in temporary package directory: $workDir" }
    # A FileInfo bound positionally becomes its bare Name in Windows PowerShell 5.1.
    Move-Item -Force -LiteralPath $generated.FullName -Destination $final
  } finally {
    if (Test-Path $workDir) {
      Remove-Item -Recurse -Force $workDir
    }
  }

  if (-not (Test-Path $final)) { throw "Expected $($Type.ToUpper()) not found: $final" }

  Write-Host "$($Type.ToUpper()) created: $final"
}
