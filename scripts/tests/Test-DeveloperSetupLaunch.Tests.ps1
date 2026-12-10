$ErrorActionPreference = 'Stop'
$checker = Join-Path (Split-Path -Parent $PSScriptRoot) 'Test-DeveloperSetupLaunch.ps1'
$log = [IO.Path]::GetTempFileName()
$build = '1' * 64
$baseTime = 1700000000000L
$arguments = @{ LogPath=$log; Profile='fixture-exact'; ModuleBuildId=$build; SinceUnixMs=$baseTime }
function Probe($at = 200, $display = 0, $source = $build) {
    'setup-display-test: ' + (@{moduleBuildId=$source;profile='fixture-exact';at=$baseTime+$at;
        launchDisplay=$display;connectionType=3} | ConvertTo-Json -Compress)
}
function Placement($display = 0, $at = 210, $activity = 'FirstActivityImpl') {
    $seconds = (([decimal]$baseTime + $at) / 1000).ToString('F3', [Globalization.CultureInfo]::InvariantCulture)
    "$seconds 123 456 V WindowManagerShell: Transition requested: TransitionRequestInfo { type = OPEN, triggerTask = TaskInfo{displayId=$display baseIntent=Intent { act=com.google.android.gms.carsetup.START_DUPLEX cmp=com.google.android.projection.gearhead/com.google.android.apps.auto.carservice.gmscorecompat.$activity }}}"
}
function Check($name, $lines, $expectedError) {
    [IO.File]::WriteAllLines($log, [string[]]$lines)
    $failure = $null
    try { $null = & $checker @arguments } catch { $failure = $_.Exception.Message }
    if ($expectedError) {
        if (!$failure -or $failure -notlike $expectedError) { throw "$name expected '$expectedError', received '$failure'" }
    } elseif ($failure) { throw "$name unexpectedly failed: $failure" }
    Write-Output "PASS $name"
}
try {
    Check 'requested and observed default display' @((Probe), (Placement)) $null
    Check 'request alone is insufficient' @((Probe)) 'Missing matching Window Manager*'
    Check 'discarded display 24 is rejected' @((Probe), (Placement 24)) '*actually launched on a non-default display*'
    Check 'different source cannot pass' @((Probe 200 0 ('2' * 64)), (Placement)) 'Missing fresh developer setup*'
    Check 'stale probe cannot pass' @((Probe -1), (Placement)) 'Missing fresh developer setup*'
    Check 'old placement cannot pass' @((Probe), (Placement 0 100)) 'Missing matching Window Manager*'
    Check 'bad requested display cannot pass' @((Probe 200 24), (Placement)) 'Latest developer setup request*'
    Check 'late unrelated placement cannot pass' @((Probe), (Placement 0 10201)) 'Missing matching Window Manager*'
    Check 'later bad placement supersedes good observation' @((Probe), (Placement), (Placement 24 220)) '*actually launched on a non-default display*'
    Check 'another native activity is not setup evidence' @((Probe), (Placement 0 210 'PreSetupActivityImpl')) 'Missing matching Window Manager*'
} finally { Remove-Item -LiteralPath $log }
