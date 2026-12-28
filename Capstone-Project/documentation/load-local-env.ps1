param([string]$Path = (Join-Path $PSScriptRoot '../.env'))
if (!(Test-Path -LiteralPath $Path)) { throw "Copy the sample environment to $Path and populate its values." }
foreach ($wtnLine in Get-Content -LiteralPath $Path) {
    if ($wtnLine -match '^([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
    }
}
