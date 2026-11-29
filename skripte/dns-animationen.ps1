# Uhrzeit und Privates DNS auf "Automatisch" + kuerzere Animationen (0.5x).
# Kein fester Werbefilter per Privatem DNS mehr: Der Fernseher hat keine Uhr-Batterie und startet nach
# einer Stromtrennung mit dem Firmware-Datum. Ein festes Privates DNS scheitert dann an TLS, ohne DNS
# kommt keine Uhrzeit, und der Fernseher hat kein Internet.
# Rueckgaengig: dns-animationen-rueckgaengig.ps1
param([string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\skripte\fernseher.ps1')
$device = Get-Fernseher $Ip

& $adb -s $device shell settings delete global private_dns_specifier | Out-Null
$werte = [ordered]@{
    'private_dns_mode'           = 'opportunistic'         # Privates DNS: Automatisch (Standard)
    'auto_time'                  = '1'                     # Uhrzeit aus dem Netz
    'auto_time_zone'             = '1'                     # Zeitzone aus dem Netz
    'window_animation_scale'     = '0.5'                   # Fenster-Animationen halb so lang
    'transition_animation_scale' = '0.5'                   # Uebergangs-Animationen halb so lang
    'animator_duration_scale'    = '0.5'                   # Animationsdauer halb so lang
}
foreach ($k in $werte.Keys) {
    & $adb -s $device shell settings put global $k $werte[$k]
    $neu = (& $adb -s $device shell settings get global $k) -join ''
    Write-Output ("{0,-28} {1}" -f $k, $neu)
}
