# Stage 2: remove unwanted preinstalled apps for user 0 (pm uninstall --user 0).
# NOTE: the Philips firmware restores these apps on every real restart.
#       After a restart (e.g. power cut, update) simply run this script again.
# Undo: stage2-reinstall.ps1
param([string[]]$Only, [string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip

$packages = @(
    # --- requested ---
    'com.google.android.youtube.tvmusic',   # YouTube Music
    'com.google.android.videos',            # Google Play Movies & TV (discontinued)
    'com.google.android.play.games',        # Google Play Games
    'org.droidtv.demome',                   # demo menu (store demo mode)
    'org.droidtv.amazonalexa',              # Alexa (Philips integration)
    'io.mimi.tvapp',                        # Mimi Sound Personalization (App)
    'io.mimi.sdk.service',                  # Mimi background service
    'com.phorus.playfi.tv',                 # DTS Play-Fi (App)
    'com.phorus.playfi.softap',             # DTS Play-Fi hotspot service
    'com.vewd.core.browserui',              # web browser (Vewd/Opera UI)
    'org.droidtv.nettvrecommender',         # "Top picks" (Philips recommendations/ads)
    'org.droidtv.astrahdplus',              # HD+ info app
    'org.droidtv.nettv.market',             # "Smart TV collection" / Philips app gallery
    # --- group A (telemetry/ads) ---
    'org.droidtv.usagelogger',              # Philips usage telemetry
    # 'org.droidtv.nettvregistration',      # do NOT remove: crash loop in org.droidtv.xtvsystem otherwise (2026-11-17)
    'com.google.android.feedback',          # Google Feedback / diagnostics upload
    'com.zeasn.whalelive',                  # Zeasn/Whale ad-funded live channels
    'org.droidtv.android.fitness'           # Philips fitness app
)
if ($Only) { $packages = $Only }

foreach ($p in $packages) {
    $out = (& $adb -s $device shell pm uninstall --user 0 $p 2>&1) -join ' '
    Write-Output ("{0,-36} {1}" -f $p, $out)
}
