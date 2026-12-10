$ErrorActionPreference = 'Stop'
$checker = Join-Path (Split-Path -Parent $PSScriptRoot) 'Test-RailLayout.ps1'
$log = [IO.Path]::GetTempFileName()
$build = '1' * 64
$arguments = @{ LogPath = $log; Profile = 'fixture-exact'; ModuleBuildId = $build; SinceUnixMs = 100 }
function Layout($orientation, $at = 200, $violations = @(), $source = $build) {
    'rail-layout-test: ' + (@{moduleBuildId=$source;profile='fixture-exact';at=$at;orientation=$orientation;
        checks=@(@{violations=@($violations)})} | ConvertTo-Json -Depth 5 -Compress)
}
function Focus($orientation, $role = 'recents', $at = 210) {
    'rail-focus-test: ' + (@{moduleBuildId=$build;profile='fixture-exact';at=$at;orientation=$orientation;role=$role} | ConvertTo-Json -Compress)
}
function Check($name, $lines, $expectedError, $orientations = @('horizontal'), $controller = $false, $roundTrip = $false) {
    [IO.File]::WriteAllLines($log, [string[]]$lines)
    $failure = $null
    try { $null = & $checker @arguments -Orientations $orientations -Controller:$controller -ControllerRoundTrip:$roundTrip }
    catch { $failure = $_.Exception.Message }
    if ($expectedError) {
        if (!$failure -or $failure -notlike $expectedError) { throw "$name expected '$expectedError', received '$failure'" }
    } elseif ($failure) { throw "$name unexpectedly failed: $failure" }
    Write-Output "PASS $name"
}
try {
    Check 'fresh geometry' @((Layout 'horizontal')) $null
    Check 'reported icon defect cannot pass' @((Layout 'horizontal' 200 @('icon-alignment'))) '*rail failed: icon-alignment*'
    Check 'stale geometry cannot pass' @((Layout 'horizontal' 99)) 'Missing fresh*'
    Check 'different source cannot pass' @((Layout 'horizontal' 200 @() ('2' * 64))) 'Missing fresh*'
    Check 'geometry alone cannot pass controller' @((Layout 'horizontal')) 'Missing fresh horizontal controller*' @('horizontal') $true
    Check 'fresh focus and geometry' @((Layout 'horizontal'), (Focus 'horizontal')) $null @('horizontal') $true
    Check 'one orientation cannot certify the other' @((Layout 'horizontal'), (Layout 'vertical'), (Focus 'horizontal')) `
        'Missing fresh vertical controller*' @('horizontal','vertical') $true
    Check 'both orientations independently evidenced' @((Layout 'horizontal'), (Layout 'vertical'), (Focus 'horizontal'), (Focus 'vertical')) `
        $null @('horizontal','vertical') $true
    Check 'earlier Recents focus cannot hide later focus loss' @((Layout 'horizontal'), (Focus 'horizontal'), (Focus 'horizontal' 'other' 220)) `
        "Latest fresh horizontal controller focus is 'other', expected Recents" @('horizontal') $true
    Check 'returning to Recents restores current focus evidence' @((Layout 'horizontal'), (Focus 'horizontal' 'other'), (Focus 'horizontal' 'recents' 220)) `
        $null @('horizontal') $true
    $trip = @((Focus 'horizontal' 'microphone' 210), (Focus 'horizontal' 'recents' 220),
        (Focus 'horizontal' 'launcher' 230), (Focus 'horizontal' 'recents' 240))
    Check 'complete round trip' (@((Layout 'horizontal')) + $trip) $null @('horizontal') $false $true
    Check 'single selection cannot certify round trip' @((Layout 'horizontal'), (Focus 'horizontal')) `
        'Missing fresh horizontal controller round trip*' @('horizontal') $false $true
    Check 'round trip must return from launcher' @((Layout 'horizontal'), (Focus 'horizontal' 'microphone'),
        (Focus 'horizontal'), (Focus 'horizontal' 'microphone'), (Focus 'horizontal')) `
        'Missing fresh horizontal controller round trip*' @('horizontal') $false $true
    Check 'later focus loss invalidates round trip' (@((Layout 'horizontal')) + $trip + (Focus 'horizontal' 'other' 250)) `
        "Latest fresh horizontal controller focus is 'other', expected Recents" @('horizontal') $false $true
    Check 'round trip cannot certify another orientation' (@((Layout 'horizontal'), (Layout 'vertical')) + $trip + (Focus 'vertical')) `
        'Missing fresh vertical controller round trip*' @('horizontal','vertical') $false $true
} finally { Remove-Item -LiteralPath $log }
