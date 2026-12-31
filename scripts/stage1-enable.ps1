# Undo stage 1: re-enable all apps disabled by stage1-disable.ps1.
param([string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip

$packages = @(
    'org.droidtv.usagelogger',          # Philips usage telemetry
    'org.droidtv.nettvregistration',    # Philips TV registration / marketing
    'org.droidtv.nettvrecommender',     # Philips recommendations / ads
    'org.droidtv.demome',               # store demo mode
    'com.google.android.feedback',      # Google Feedback / diagnostics upload
    'com.zeasn.whalelive',              # Zeasn/Whale preinstalled ad-funded live channels
    'com.google.android.videos',        # Google Play Movies (discontinued)
    'com.google.android.play.games',    # Google Play Games
    'org.droidtv.android.fitness'       # Philips fitness app
)

foreach ($p in $packages) {
    $out = (& $adb -s $device shell pm enable $p 2>&1) -join ' '
    Write-Output ("{0,-34} {1}" -f $p, $out)
}
