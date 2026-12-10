[CmdletBinding(DefaultParameterSetName = 'Runtime')]
param(
    [Parameter(Mandatory, ParameterSetName = 'Runtime')][string]$Serial,
    [Parameter(Mandatory, ParameterSetName = 'Replay')][string]$LogPath,
    [Parameter(Mandatory)][string]$Profile,
    [Parameter(Mandatory)][ValidatePattern('^[0-9a-f]{64}$')][string]$ModuleBuildId,
    [Parameter(Mandatory)][long]$SinceUnixMs,
    [ValidateSet('horizontal','vertical')][string[]]$Orientations = @('horizontal','vertical'),
    [switch]$Controller,
    [switch]$ControllerRoundTrip,
    [string]$Adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
)
$ErrorActionPreference = 'Stop'
if ($PSCmdlet.ParameterSetName -eq 'Replay') {
    $lines = Get-Content -LiteralPath $LogPath
} else {
    $lines = & $Adb -s $Serial logcat -d
    if ($LASTEXITCODE -ne 0) { throw 'Cannot read runtime test evidence' }
}
$reports = @($lines | ForEach-Object {
    $marker = 'rail-layout-test: '
    $offset = $_.IndexOf($marker, [StringComparison]::Ordinal)
    if ($offset -ge 0) {
        $report = $_.Substring($offset + $marker.Length) | ConvertFrom-Json
        if ($report.profile -ceq $Profile -and $report.moduleBuildId -ceq $ModuleBuildId -and $report.at -ge $SinceUnixMs) { $report }
    }
})
foreach ($orientation in $Orientations) {
    $latest = $reports | Where-Object orientation -eq $orientation | Select-Object -Last 1
    if (!$latest -or !$latest.checks -or @($latest.checks).Count -eq 0) { throw "Missing fresh $orientation geometry evidence" }
    foreach ($check in $latest.checks) {
        if (@($check.violations).Count -ne 0) { throw "$orientation rail failed: $($check.violations -join ', ')" }
    }
    Write-Output "PASS $Profile $orientation measured rail geometry ($($latest.at))"
}
if ($Controller -or $ControllerRoundTrip) {
    $focus = @($lines | ForEach-Object {
        $marker = 'rail-focus-test: '
        $offset = $_.IndexOf($marker, [StringComparison]::Ordinal)
        if ($offset -ge 0) {
            $event = $_.Substring($offset + $marker.Length) | ConvertFrom-Json
            if ($event.profile -ceq $Profile -and $event.moduleBuildId -ceq $ModuleBuildId -and
                $event.at -ge $SinceUnixMs) { $event }
        }
    })
    foreach ($orientation in $Orientations) {
        $latestFocus = $focus | Where-Object orientation -eq $orientation | Select-Object -Last 1
        if (!$latestFocus) {
            throw "Missing fresh $orientation controller focus evidence for Recents"
        }
        if ($latestFocus.role -ne 'recents') {
            throw "Latest fresh $orientation controller focus is '$($latestFocus.role)', expected Recents"
        }
        Write-Output "PASS $Profile $orientation latest controller focus is Recents"
        if ($ControllerRoundTrip) {
            $roles = @($focus | Where-Object orientation -eq $orientation | Select-Object -Last 4 | ForEach-Object role)
            if (($roles -join ',') -cne 'microphone,recents,launcher,recents') {
                throw "Missing fresh $orientation controller round trip: expected microphone,recents,launcher,recents; received $($roles -join ',')"
            }
            Write-Output "PASS $Profile $orientation controller round trip through microphone, Recents, launcher and back"
        }
    }
}
Write-Output 'Geometry passed. Screenshot review, separate hit targets, rotary activation and process/crash checks remain required.'
