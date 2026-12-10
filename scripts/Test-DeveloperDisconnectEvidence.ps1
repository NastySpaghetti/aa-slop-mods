#Requires -Version 7.2
param(
    [Parameter(Mandatory)][string]$LogPath,
    [Parameter(Mandatory)][string]$Profile,
    [Parameter(Mandatory)][ValidatePattern('^[0-9a-f]{64}$')][string]$ModuleBuildId,
    [Parameter(Mandatory)][long]$SinceUnixMs,
    [Parameter(Mandatory)][long]$BeforeUnixMs
)
$ErrorActionPreference = 'Stop'
if ($BeforeUnixMs -le $SinceUnixMs) { throw 'Require an ordered device-clock observation window' }
$events = @(foreach ($line in Get-Content -LiteralPath $LogPath) {
    if ($line -match 'server-lifecycle-test: (\{.*\})') {
        $event = $Matches[1] | ConvertFrom-Json
        if ($event.at -ge $SinceUnixMs -and $event.at -lt $BeforeUnixMs -and
            $event.event -in @('forwarding-started', 'forwarding-returned')) { $event }
    }
})
if ($events.Count -ne 2) { throw 'Require exactly one forwarding start and return in the isolated probe window' }
$start, $end = $events
foreach ($event in $events) {
    if ($event.profile -cne $Profile -or $event.moduleBuildId -cne $ModuleBuildId) {
        throw 'Probe identity does not match the requested exact profile/source'
    }
    if ($event.failure) { throw 'Forwarding reports a failure' }
}
if ($start.event -ne 'forwarding-started' -or $end.event -ne 'forwarding-returned' -or
    $start.activeForwarders -ne 1 -or $end.activeForwarders -ne 0 -or
    $null -eq $start.service -or $start.service -ne $end.service -or $end.at -lt $start.at) {
    throw 'Forwarding did not complete successfully on the same isolated service generation'
}
Write-Output "PASS $Profile isolated forwarding returned in $($end.at - $start.at) ms"
Write-Output 'This replays lifecycle evidence only. Retain the actual client action, unchanged PID, subsequent protocol/render/input and crash checks separately.'
