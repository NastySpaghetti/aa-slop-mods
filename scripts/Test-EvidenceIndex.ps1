param(
    [Parameter(Mandatory)][string]$LabRoot,
    [string]$CheckoutRoot = (Split-Path -Parent $PSScriptRoot),
    [string]$IndexPath = (Join-Path (Split-Path -Parent $PSScriptRoot) 'docs/research/evidence-index.json')
)
$ErrorActionPreference = 'Stop'
$index = Get-Content -Raw -LiteralPath $IndexPath | ConvertFrom-Json
if ($index.schemaVersion -ne 1) { throw 'Unsupported evidence index schema' }
$roots = @{ lab = (Resolve-Path -LiteralPath $LabRoot).Path; checkout = (Resolve-Path -LiteralPath $CheckoutRoot).Path }
foreach ($entry in $index.entries) {
    if (!$roots.ContainsKey($entry.root) -or [IO.Path]::IsPathRooted($entry.path)) { throw 'Invalid evidence root/path' }
    $base = $roots[$entry.root].TrimEnd([IO.Path]::DirectorySeparatorChar, [IO.Path]::AltDirectorySeparatorChar)
    $target = [IO.Path]::GetFullPath((Join-Path $base $entry.path))
    if (!$target.StartsWith($base + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
        throw 'Evidence path escapes its declared root'
    }
    $file = Get-Item -LiteralPath $target
    if ($file.PSIsContainer -or $file.Length -ne $entry.bytes) { throw "Evidence size mismatch: $($entry.path)" }
    $digest = (Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($digest -cne $entry.sha256) { throw "Evidence digest mismatch: $($entry.path)" }
}
Write-Output "Verified $($index.entries.Count) retained evidence files; this checks byte identity, not compatibility."
