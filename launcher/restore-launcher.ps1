# Makes the previous home screen (Philips/Google) the default again and turns off the
# accessibility service "Jellydroid: Home-Taste". The launcher stays installed;
# uninstall it with the switch -Uninstall.
param([switch]$Uninstall, [string]$Ip)
$adb    = Join-Path $PSScriptRoot '..\platform-tools\adb.exe'
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip
$backupHome = Join-Path $PSScriptRoot '..\sicherung\startbildschirm-vorher.txt'
$backupA11y = Join-Path $PSScriptRoot '..\sicherung\bedienungshilfen-vorher.txt'
$service = 'de.jellydroid.launcher/de.jellydroid.launcher.HomeButtonService'

& $adb connect $device | Out-Null

# Remove the accessibility service
# Turn off self-healing first, otherwise the service re-registers itself
& $adb -s $device shell pm revoke de.jellydroid.launcher android.permission.WRITE_SECURE_SETTINGS 2>&1 | Out-Null
& $adb -s $device shell am force-stop de.jellydroid.launcher 2>&1 | Out-Null

$current = ((& $adb -s $device shell settings get secure enabled_accessibility_services 2>&1) -join '').Trim()
$rest = ($current -split ':' | Where-Object { $_ -and $_ -ne $service -and $_ -ne 'null' }) -join ':'
if ($rest) { & $adb -s $device shell settings put secure enabled_accessibility_services "$rest" }
else { & $adb -s $device shell settings delete secure enabled_accessibility_services | Out-Null }
Write-Output "Accessibility service turned off."

# Reset the home screen role and default
& $adb -s $device shell cmd role remove-role-holder android.app.role.HOME de.jellydroid.launcher 2>&1 | Out-Null
$previous = 'com.google.android.tvlauncher/.MainActivity'
if (Test-Path $backupHome) { $previous = (Get-Content $backupHome -Raw).Trim() }
Write-Output "Resetting home screen to: $previous"
Write-Output (& $adb -s $device shell cmd package set-home-activity $previous 2>&1)
if ($Uninstall) { Write-Output (& $adb -s $device uninstall de.jellydroid.launcher 2>&1) }
& $adb -s $device shell input keyevent KEYCODE_HOME
