param(
    [Parameter(Mandatory)][string]$JdkHome,
    [string]$SdkRoot = "$env:LOCALAPPDATA\Android\Sdk",
    [string[]]$Tasks = @('testDebugUnitTest', 'assembleDebug')
)
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$java = Join-Path $JdkHome 'bin\java.exe'
if (-not (Test-Path -LiteralPath $java)) { throw "JDK executable missing: $java" }
if (-not (Test-Path -LiteralPath (Join-Path $SdkRoot 'platforms\android-36\android.jar'))) {
    throw 'Android SDK platform 36 is required'
}
$version = (& $java -version 2>&1 | Out-String)
if ($version -notmatch 'version "17\.') { throw 'Use the documented full JDK 17 toolchain' }
$oldJava = $env:JAVA_HOME
$oldAndroid = $env:ANDROID_HOME
$oldPath = $env:Path
try {
    $env:JAVA_HOME = (Resolve-Path -LiteralPath $JdkHome).Path
    $env:ANDROID_HOME = (Resolve-Path -LiteralPath $SdkRoot).Path
    # Keep malformed/quoted host PATH entries out of Gradle's test-worker JVM arguments.
    # Changes are confined to this invocation and restored on exit.
    $env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:SystemRoot\System32;$env:SystemRoot"
    Push-Location $repoRoot
    try {
        & $java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain @Tasks --no-daemon --console=plain
        if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
    } finally { Pop-Location }
} finally {
    $env:JAVA_HOME = $oldJava
    $env:ANDROID_HOME = $oldAndroid
    $env:Path = $oldPath
}
