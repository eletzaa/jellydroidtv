# Creates the folder "Jellydroid" and "Jellydroid.zip" for distribution:
# installer and current launcher app in one folder, without your settings,
# backups and logs. The recipient starts "Installer starten (Windows).cmd"
# or "bash installer-linux.sh" in it. The installer downloads ADB itself if needed.
#
# Run in the project folder:  .\create-package.ps1             (rebuild the launcher, then package)
#                             .\create-package.ps1 -NoBuild    (use the last built APK)
#                             .\create-package.ps1 -Apk <path>  (use a specific APK)
param([switch]$NoBuild, [string]$Apk)
$ErrorActionPreference = 'Stop'
$root   = $PSScriptRoot
$source = Join-Path $root 'installer'
$target   = Join-Path $root 'Jellydroid'
$zip    = Join-Path $root 'Jellydroid.zip'

if (-not $NoBuild -and -not $Apk) { & (Join-Path $root 'launcher\build.ps1') -BuildOnly }

# Find the APK: the given file, else the current launcher\ausgabe\Jellydroid-V*.apk, else the newest from the build folders
$latest = Get-ChildItem (Join-Path $root 'launcher\ausgabe') -Filter 'Jellydroid*.apk' -File -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1 -ExpandProperty FullName   # build.ps1 copies the finished APK here
if ($Apk) { $apk = $Apk } elseif ($latest) { $apk = $latest } else {
    $locations = @((Join-Path $env:LOCALAPPDATA 'JellydroidBuild\out'), (Join-Path $root 'launcher\app\build\outputs'),
              (Join-Path $root 'launcher\build'))
    $apk = $locations | Where-Object { Test-Path $_ } |
        ForEach-Object { Get-ChildItem $_ -Recurse -Filter '*.apk' -File -ErrorAction SilentlyContinue } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $apk -or -not (Test-Path $apk)) { throw 'No launcher APK found. Build the launcher first or pass -Apk <path>.' }
Write-Output "Launcher-APK: $apk ($((Get-Item $apk).LastWriteTime))"

# Not part of the package: personal runtime files, developer documents and the link for older launchers
$exclude = @('sicherungen', 'platform-tools', 'installer-einstellungen.*', 'installer-protokoll.txt',
          'launcher.apk', 'Jellydroid-V*.apk', 'setup.json', 'avatar.*', 'launcher-interface', 'daten', 'eigene-dateien')

if (Test-Path $target) { Remove-Item $target -Recurse -Force }
New-Item -ItemType Directory -Path $target | Out-Null
Get-ChildItem $source -Force |
    Where-Object { $n = $_.Name; -not ($exclude | Where-Object { $n -like $_ }) } |
    Copy-Item -Destination $target -Recurse
# Only one APK in the package, with the version number in its name (the installer takes the highest Jellydroid-V*.apk)
$apkName = if ((Split-Path $apk -Leaf) -match '^Jellydroid-V\d+(\.\d+){0,3}\.apk$') { Split-Path $apk -Leaf } else { 'launcher.apk' }
Copy-Item $apk (Join-Path $target $apkName)

if (Test-Path $zip) { Remove-Item $zip -Force }
Compress-Archive -Path $target -DestinationPath $zip
Write-Output "Done: $target"
Write-Output "        $zip  (share this file)"
Get-ChildItem $target -Recurse -File | ForEach-Object { '  ' + $_.FullName.Substring($target.Length + 1) }
