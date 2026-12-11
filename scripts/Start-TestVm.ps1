param(
    [Parameter(Mandatory)][string]$LabRoot,
    [string]$SdkRoot = "$env:LOCALAPPDATA\Android\Sdk",
    [ValidatePattern('^AACompat[A-Za-z0-9_]*$')][string]$Name = 'AACompatRoot_API34',
    [ValidateRange(5554, 5680)][int]$Port = 5582,
    [ValidatePattern('^ramdisk[-A-Za-z0-9_]*\.img$')][string]$RamdiskName = 'ramdisk-rootavd.img',
    [ValidateSet('auto', 'host', 'software', 'lavapipe', 'swiftshader', 'swangle')][string]$Gpu = 'swiftshader'
)
$ErrorActionPreference = 'Stop'
if ($Port % 2 -ne 0) { throw 'The Android emulator console port must be even' }
$lab = (Resolve-Path -LiteralPath $LabRoot).Path
$avdHome = Join-Path $lab 'environments\avd'
$ramdisk = Join-Path (Join-Path $lab 'environments') $RamdiskName
foreach ($required in @((Join-Path $avdHome "$Name.ini"), $ramdisk)) {
    if (-not (Test-Path -LiteralPath $required)) { throw "Provision the isolated VM first: $required" }
}
$oldAvdHome = $env:ANDROID_AVD_HOME
try {
    $env:ANDROID_AVD_HOME = $avdHome
    # Run in the foreground for explicit lifecycle ownership. No visible host app window.
    & (Join-Path $SdkRoot 'emulator\emulator.exe') -avd $Name -port $Port -no-window -no-audio -no-snapshot -gpu $Gpu -memory 4096 -cores 4 -ramdisk $ramdisk
    if ($LASTEXITCODE -ne 0) { throw "Emulator failed with exit code $LASTEXITCODE" }
} finally { $env:ANDROID_AVD_HOME = $oldAvdHome }
