# Shared helper for all scripts: determines the ADB address of the TV.
# Order: parameter -Ip, then the address last connected in the installer
# (installer\installer-einstellungen.json), otherwise a prompt in the console.
# Include with:  . (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
function Get-TvAddress([string]$Ip, [string]$Port) {
    $saved = $null
    $file = Join-Path $PSScriptRoot '..\installer\installer-einstellungen.json'
    if (Test-Path $file) { try { $saved = Get-Content $file -Raw | ConvertFrom-Json } catch {} }
    if ($Ip -match '^(.+):(\d+)$') { $Ip = $Matches[1]; $Port = $Matches[2] }
    if (-not $Ip -and $saved -and $saved.ip) { $Ip = [string]$saved.ip }
    if (-not $Port) { $Port = if ($saved -and $saved.port) { [string]$saved.port } else { '5555' } }
    if (-not $Ip) { $Ip = (Read-Host 'IP address of the TV (see Settings > Network)').Trim() }
    if ($Ip -notmatch '^\d{1,3}(\.\d{1,3}){3}$') { throw "Invalid IP address: '$Ip'" }
    return "${Ip}:$Port"
}
