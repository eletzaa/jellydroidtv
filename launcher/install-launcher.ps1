# Installs the launcher on the TV and makes it the home screen.
# Because the Philips firmware ignores the default home screen, this also enables the
# accessibility service "Jellydroid: Home-Taste", which intercepts the home key.
# The previous state is saved to ..\sicherung\ first. Undo: restore-launcher.ps1
param([string]$Apk = (Join-Path $PSScriptRoot 'app\build\outputs\apk\debug\app-debug.apk'), [string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip
$backupHome = Join-Path $PSScriptRoot '..\sicherung\startbildschirm-vorher.txt'
$backupA11y = Join-Path $PSScriptRoot '..\sicherung\bedienungshilfen-vorher.txt'
$service = 'de.jellydroid.launcher/de.jellydroid.launcher.HomeButtonService'
New-Item -ItemType Directory -Force -Path (Split-Path $backupHome) | Out-Null

& $adb connect $device | Out-Null
if (-not (Test-Path $Apk)) { Write-Output "APK not found: $Apk  (in Android Studio: Build > Build APK)"; exit 1 }

if (-not (Test-Path $backupHome)) {
    $previous = (& $adb -s $device shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME 2>&1 | Select-Object -Last 1).Trim()
    Set-Content -Path $backupHome -Value $previous
    Write-Output "Previous home screen saved: $previous"
}

Write-Output (& $adb -s $device install -r $Apk 2>&1)
Write-Output (& $adb -s $device shell cmd package set-home-activity de.jellydroid.launcher/.MainActivity 2>&1)

# Enable the accessibility service, keep existing entries
$current = ((& $adb -s $device shell settings get secure enabled_accessibility_services 2>&1) -join '').Trim()
if (-not (Test-Path $backupA11y)) { Set-Content -Path $backupA11y -Value $current }
if ($current -eq 'null' -or $current -eq '') { $updated = $service }
elseif ($current -like "*$service*") { $updated = $current }
else { $updated = "$current`:$service" }
& $adb -s $device shell settings put secure enabled_accessibility_services "$updated"
& $adb -s $device shell settings put secure accessibility_enabled 1
Write-Output ("Accessibility services now: " + ((& $adb -s $device shell settings get secure enabled_accessibility_services 2>&1) -join ''))

& $adb -s $device shell input keyevent KEYCODE_HOME
Write-Output 'Done. Press the home key on the remote.'
