param(
    [Parameter(Mandatory, ParameterSetName = 'Replay')][string]$LogPath,
    [Parameter(ParameterSetName = 'Runtime')][string]$Serial = 'emulator-5584',
    [Parameter(ParameterSetName = 'Runtime')][string]$AdbPath = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe",
    [Parameter(Mandatory)][string]$Profile,
    [Parameter(Mandatory)][ValidatePattern('^[0-9a-f]{64}$')][string]$ModuleBuildId,
    [Parameter(Mandatory)][long]$SinceUnixMs
)
$ErrorActionPreference = 'Stop'
if ($PSCmdlet.ParameterSetName -eq 'Runtime') {
    $lines = @(& $AdbPath -s $Serial logcat -d -v epoch)
    if ($LASTEXITCODE -ne 0) { throw 'Unable to read runtime logcat' }
} else { $lines = Get-Content -LiteralPath $LogPath }
$probes = @()
$placements = @()
$setupComponent = 'com.google.android.projection.gearhead/com.google.android.apps.auto.carservice.gmscorecompat.FirstActivityImpl'
foreach ($line in $lines) {
    $probeMatch = [regex]::Match($line, 'setup-display-test: (\{.*\})')
    if ($probeMatch.Success) {
        try { $probe = $probeMatch.Groups[1].Value | ConvertFrom-Json }
        catch { throw 'Malformed developer setup probe' }
        if ($probe.moduleBuildId -ceq $ModuleBuildId -and $probe.profile -ceq $Profile -and
                $probe.at -ge $SinceUnixMs) { $probes += $probe }
    }
    if (!$line.Contains('com.google.android.gms.carsetup.START_DUPLEX') -or
            !$line.Contains($setupComponent) -or $line -notmatch 'type\s*=\s*OPEN\b') { continue }
    $taskMatch = [regex]::Match($line, 'TaskInfo\{.*?\bdisplayId=(-?\d+)')
    $timeMatch = [regex]::Match($line, '^\s*(\d{9,}(?:\.\d+)?)\s+')
    if ($taskMatch.Success -and $timeMatch.Success) {
        $seconds = [decimal]::Parse($timeMatch.Groups[1].Value, [Globalization.CultureInfo]::InvariantCulture)
        $placements += @{ at = [long][Math]::Floor($seconds * 1000); display = [int]$taskMatch.Groups[1].Value }
    }
}
if (!$probes.Count) { throw 'Missing fresh developer setup probe for exact source/profile' }
$latest = $probes | Sort-Object { [long]$_.at } | Select-Object -Last 1
if ($latest.connectionType -ne 3 -or $latest.launchDisplay -ne 0) {
    throw 'Latest developer setup request is not anchored to the default display'
}
# Window Manager placement is independent of the requested ActivityOptions.
# A correct request alone cannot certify that Android honored it.
$observed = @($placements | Where-Object { $_.at -ge $latest.at -and $_.at -le ($latest.at + 10000) })
if (!$observed.Count) { throw 'Missing matching Window Manager OPEN placement within ten seconds of latest probe' }
if (@($observed | Where-Object { $_.display -ne 0 }).Count) {
    throw 'Developer setup actually launched on a non-default display'
}
Write-Output "PASS $Profile developer setup requested and observed on default display ($($latest.at))"
Write-Output 'Protocol/TLS, rendered content and separate rail/input checks remain required.'
