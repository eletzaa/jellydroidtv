# Undo: restore the apps removed by stage2-uninstall.ps1 (alternatively: restart the TV).
param([string[]]$Only, [string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip

$packages = @(
    'com.google.android.youtube.tvmusic','com.google.android.videos','com.google.android.play.games',
    'org.droidtv.demome','org.droidtv.amazonalexa','io.mimi.tvapp','io.mimi.sdk.service',
    'com.phorus.playfi.tv','com.phorus.playfi.softap','com.vewd.core.browserui',
    'org.droidtv.nettvrecommender','org.droidtv.astrahdplus','org.droidtv.nettv.market',
    'org.droidtv.usagelogger','org.droidtv.nettvregistration','com.google.android.feedback',
    'com.zeasn.whalelive','org.droidtv.android.fitness'
)
if ($Only) { $packages = $Only }

foreach ($p in $packages) {
    $out = (& $adb -s $device shell cmd package install-existing --user 0 $p 2>&1) -join ' '
    Write-Output ("{0,-36} {1}" -f $p, $out)
}
