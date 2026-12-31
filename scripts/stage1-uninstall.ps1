# Stage 1 (uninstall variant): remove apps for user 0 (pm uninstall --user 0).
# The APK stays in the system; undo with stage1-reinstall.ps1
# Optional: pass package names with -Only to remove just those.
param([string[]]$Only, [string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip

$packages = @(
    'org.droidtv.usagelogger',          # Philips usage telemetry
    # 'org.droidtv.nettvregistration',  # do NOT remove: crash loop in org.droidtv.xtvsystem otherwise (2026-11-17)
    'org.droidtv.nettvrecommender',     # Philips recommendations / ads
    'org.droidtv.demome',               # store demo mode
    'com.google.android.feedback',      # Google Feedback / diagnostics upload
    'com.zeasn.whalelive',              # Zeasn/Whale preinstalled ad-funded live channels
    'com.google.android.videos',        # Google Play Movies (discontinued)
    'com.google.android.play.games',    # Google Play Games
    'org.droidtv.android.fitness'       # Philips fitness app
)
if ($Only) { $packages = $Only }

foreach ($p in $packages) {
    $out = (& $adb -s $device shell pm uninstall --user 0 $p 2>&1) -join ' '
    Write-Output ("{0,-34} {1}" -f $p, $out)
}
