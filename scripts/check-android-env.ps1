$ErrorActionPreference = "Continue"

function Test-Command {
    param([string] $Name)

    $command = Get-Command $Name -ErrorAction SilentlyContinue
    if ($null -eq $command) {
        Write-Host "[missing] $Name"
    } else {
        Write-Host "[ok]      $Name -> $($command.Source)"
    }
}

Write-Host "Checking Android build environment..."
Test-Command "java"
Test-Command "git"
Test-Command "gradle"
Test-Command "adb"

$projectRoot = Split-Path -Parent $PSScriptRoot
$localProperties = Join-Path $projectRoot "local.properties"

$sdk = $env:ANDROID_HOME
if ([string]::IsNullOrWhiteSpace($sdk)) {
    $sdk = $env:ANDROID_SDK_ROOT
}
if ([string]::IsNullOrWhiteSpace($sdk) -and (Test-Path $localProperties)) {
    $line = Get-Content $localProperties | Where-Object { $_ -like "sdk.dir=*" } | Select-Object -First 1
    if ($line) {
        $sdk = $line.Substring("sdk.dir=".Length).Replace("\\", "\").Replace("\:", ":")
    }
}

if ([string]::IsNullOrWhiteSpace($sdk)) {
    Write-Host "[missing] ANDROID_HOME or ANDROID_SDK_ROOT"
} else {
    Write-Host "[ok]      Android SDK -> $sdk"
    $adb = Join-Path $sdk "platform-tools\adb.exe"
    if (Test-Path $adb) {
        Write-Host "[ok]      adb.exe -> $adb"
    } else {
        Write-Host "[missing] adb.exe under platform-tools"
    }

    $platforms = Join-Path $sdk "platforms"
    if (Test-Path $platforms) {
        Write-Host "[info]    platforms:"
        Get-ChildItem $platforms -Directory | ForEach-Object { Write-Host "          $($_.Name)" }
    }

    $buildTools = Join-Path $sdk "build-tools"
    if (Test-Path $buildTools) {
        Write-Host "[info]    build-tools:"
        Get-ChildItem $buildTools -Directory | ForEach-Object { Write-Host "          $($_.Name)" }
    }
}

Write-Host ""
Write-Host "Expected debug build command when Gradle is available:"
Write-Host "gradle assembleDebug"
