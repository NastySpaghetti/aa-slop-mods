#Requires -Version 7.2
param(
    [Parameter(Mandatory)][string]$Serial,
    [Parameter(Mandatory)][ValidateRange(1,2147483647)][int]$ExpectedProjectionPid,
    [Parameter(Mandatory)][ValidateRange(1,2147483647)][int]$DhuProcessId,
    [Parameter(Mandatory)][string]$LogPath,
    [ValidateRange(1,3600)][int]$DurationSeconds = 900,
    [ValidateRange(1,60)][int]$IntervalSeconds = 30,
    [string]$Adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
)
$ErrorActionPreference = 'Stop'
if (Test-Path -LiteralPath $LogPath) { throw 'Refusing to overwrite retained evidence' }
function Read-Adb([string[]]$Arguments) {
    $result = @(& $Adb -s $Serial @Arguments)
    if ($LASTEXITCODE -ne 0) { throw "ADB observation failed: $($Arguments -join ' ')" }
    return $result
}
function Snapshot {
    $projection = (Read-Adb @('shell','pidof','com.google.android.projection.gearhead:projection')) -join ' '
    if ($projection.Trim() -ne [string]$ExpectedProjectionPid) { throw "Projection PID changed: $projection" }
    $dhu = Get-Process -Id $DhuProcessId
    if ($dhu.ProcessName -ne 'desktop-head-unit') { throw 'Expected DHU process is absent' }
    $crash = (Read-Adb @('logcat','-b','crash','-d')) -join "`n"
    $hash = [Security.Cryptography.SHA256]::Create()
    try { $digest = [Convert]::ToHexString($hash.ComputeHash([Text.Encoding]::UTF8.GetBytes($crash))).ToLowerInvariant() }
    finally { $hash.Dispose() }
    $anrs = @(Read-Adb @('shell','ls','/data/anr') | Where-Object { $_ -match '^anr_' } | Sort-Object)
    return [ordered]@{at=[DateTime]::UtcNow.ToString('o');projectionPid=$projection.Trim();
        dhuStarted=$dhu.StartTime.ToUniversalTime().ToString('o');crashSha256=$digest;anrFiles=$anrs}
}
function Record($value) {
    $line = $value | ConvertTo-Json -Depth 4 -Compress
    Add-Content -LiteralPath $LogPath -Encoding utf8 -Value $line
    Write-Output $line
}
try {
    $initial = Snapshot
    $deadline = [DateTime]::UtcNow.AddSeconds($DurationSeconds)
    Record ([ordered]@{event='started';serial=$Serial;durationSeconds=$DurationSeconds;intervalSeconds=$IntervalSeconds;
        deadline=$deadline.ToString('o');baseline=$initial})
    while ($true) {
        $sample = Snapshot
        if ($sample.dhuStarted -ne $initial.dhuStarted -or $sample.crashSha256 -ne $initial.crashSha256 -or
            ($sample.anrFiles -join "`n") -cne ($initial.anrFiles -join "`n")) { throw 'DHU generation, crash buffer or ANR inventory changed' }
        Record ([ordered]@{event='sample';observation=$sample})
        $remaining = ($deadline - [DateTime]::UtcNow).TotalSeconds
        if ($remaining -le 0) { break }
        Start-Sleep -Milliseconds ([int]([Math]::Min($IntervalSeconds, $remaining) * 1000))
    }
    Record ([ordered]@{event='completed';result='PASS';at=[DateTime]::UtcNow.ToString('o')})
} catch {
    Record ([ordered]@{event='failed';reason=$_.Exception.Message;at=[DateTime]::UtcNow.ToString('o')})
    throw
}
# Polling proves only these observations; verify rendered response and reconnect afterward.
