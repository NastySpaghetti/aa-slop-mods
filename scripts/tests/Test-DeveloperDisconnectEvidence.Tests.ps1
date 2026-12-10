#Requires -Version 7.2
$ErrorActionPreference = 'Stop'
$runner = Join-Path $PSScriptRoot '../Test-DeveloperDisconnectEvidence.ps1'
$temp = Join-Path ([IO.Path]::GetTempPath()) ('aa-disconnect-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $temp | Out-Null
$build = 'a' * 64
function Event($name, $at, $active, $service = 7, $source = $build, $profile = 'fixture') {
    return [ordered]@{event=$name;at=$at;activeForwarders=$active;service=$service;moduleBuildId=$source;profile=$profile}
}
$cases = @(
    @{name='complete';pass=$true;events=@((Event 'forwarding-started' 110 1),(Event 'forwarding-returned' 120 0))},
    @{name='stranded';pass=$false;events=@((Event 'forwarding-started' 110 1))},
    @{name='stale';pass=$false;events=@((Event 'forwarding-started' 10 1),(Event 'forwarding-returned' 20 0))},
    @{name='wrong-source';pass=$false;events=@((Event 'forwarding-started' 110 1 7 ('b'*64)),(Event 'forwarding-returned' 120 0 7 ('b'*64)))},
    @{name='wrong-profile';pass=$false;events=@((Event 'forwarding-started' 110 1 7 $build 'other'),(Event 'forwarding-returned' 120 0 7 $build 'other'))},
    @{name='other-generation';pass=$false;events=@((Event 'forwarding-started' 110 1),(Event 'forwarding-returned' 120 0 8))},
    @{name='still-active';pass=$false;events=@((Event 'forwarding-started' 110 1),(Event 'forwarding-returned' 120 1))},
    @{name='reversed';pass=$false;events=@((Event 'forwarding-returned' 120 0),(Event 'forwarding-started' 110 1))},
    @{name='late-return';pass=$false;events=@((Event 'forwarding-started' 110 1),(Event 'forwarding-returned' 220 0))},
    @{name='overlap';pass=$false;events=@((Event 'forwarding-started' 110 1),(Event 'forwarding-started' 115 2),(Event 'forwarding-returned' 120 0))}
)
try {
    foreach ($case in $cases) {
        $path = Join-Path $temp ($case.name + '.txt')
        $case.events | ForEach-Object {'server-lifecycle-test: ' + ($_ | ConvertTo-Json -Compress)} | Set-Content $path
        $passed = $true
        try { & $runner -LogPath $path -Profile fixture -ModuleBuildId $build -SinceUnixMs 100 -BeforeUnixMs 200 | Out-Null }
        catch { $passed = $false }
        if ($passed -ne $case.pass) { throw "Unexpected gate outcome: $($case.name)" }
    }
    Write-Output "PASS $($cases.Count) developer-disconnect evidence fixtures"
} finally {
    # Delete only the explicit files created in this task-owned temporary folder.
    Get-ChildItem -LiteralPath $temp -File | Remove-Item
    Remove-Item -LiteralPath $temp
}
