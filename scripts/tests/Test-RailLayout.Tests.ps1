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
function Check($name, $lines, $expectedError, $orientations = @('horizontal'), $controller = $false) {
    [IO.File]::WriteAllLines($log, [string[]]$lines)
    $failure = $null
    try { $null = & $checker @arguments -Orientations $orientations -Controller:$controller }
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
} finally { Remove-Item -LiteralPath $log }
