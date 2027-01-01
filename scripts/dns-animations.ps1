# Time and private DNS set to "Automatic" + shorter animations (0.5x).
# No fixed ad filter via private DNS any more: the TV has no clock battery and starts with the
# firmware date after a power cut. A fixed private DNS then fails on TLS, without DNS there is no
# time, and the TV has no internet.
# Undo: dns-animations-undo.ps1
param([string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip

& $adb -s $device shell settings delete global private_dns_specifier | Out-Null
$values = [ordered]@{
    'private_dns_mode'           = 'opportunistic'         # private DNS: automatic (default)
    'auto_time'                  = '1'                     # time from the network
    'auto_time_zone'             = '1'                     # time zone from the network
    'window_animation_scale'     = '0.5'                   # window animations half as long
    'transition_animation_scale' = '0.5'                   # transition animations half as long
    'animator_duration_scale'    = '0.5'                   # animation duration halved
}
foreach ($k in $values.Keys) {
    & $adb -s $device shell settings put global $k $values[$k]
    $current = (& $adb -s $device shell settings get global $k) -join ''
    Write-Output ("{0,-28} {1}" -f $k, $current)
}
