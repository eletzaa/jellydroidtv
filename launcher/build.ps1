# Builds the release APK locally and installs it on the TV.
# Tools live outside OneDrive in %LOCALAPPDATA%\JellydroidBuild (JDK 17, Android SDK, Gradle 8.9).
# If they are missing, the script sets them up on the first run (about 500 MB download, once;
# AirPlay adds NDK and CMake, about another 1 GB).
# Run in the launcher folder:  .\build.ps1            (build + install)
#                              .\build.ps1 -BuildOnly (build only)
#                              .\build.ps1 -Ip 192.168.1.50  (other TV address; otherwise the one from the installer)
# The finished APK is then at %LOCALAPPDATA%\JellydroidBuild\out\app\outputs\apk\release\app-release.apk
param([switch]$BuildOnly, [string]$Ip)
$b = "$env:LOCALAPPDATA\JellydroidBuild"
$legacy = "$env:LOCALAPPDATA\EliasBuild"
if (-not (Test-Path $b) -and (Test-Path $legacy)) { Rename-Item $legacy $b }
$env:JAVA_HOME = "$b\jdk17"
$env:ANDROID_HOME = "$b\sdk"
$env:JELLYDROID_BUILD_DIR = "$b\out"   # build output outside OneDrive
$apk = "$b\out\app\outputs\apk\release\app-release.apk"
# Windows certificate store (corporate proxy) and the selector setting Java needs here to open a loopback connection
$o = "-Djavax.net.ssl.trustStoreType=Windows-ROOT -Djava.nio.channels.spi.SelectorProvider=sun.nio.ch.WindowsSelectorProvider -Djdk.net.unixdomain.tmpdir=C:\Windows\Temp"
$env:JAVA_TOOL_OPTIONS = $o

function Get-Archive([string]$url, [string]$name) {
    $zip = Join-Path $b "$name.zip"
    Write-Host "Downloading $name ..."
    $ProgressPreference = 'SilentlyContinue'
    Invoke-WebRequest $url -OutFile $zip -UseBasicParsing
    return $zip
}

# ---- Set up tools if needed ----
New-Item -ItemType Directory -Force $b | Out-Null
if (-not (Test-Path "$b\jdk17\bin\java.exe")) {
    $zip = Get-Archive "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse" "jdk17"
    $tmp = Join-Path $b "jdk-tmp"
    Expand-Archive $zip $tmp -Force
    Move-Item (Get-ChildItem $tmp -Directory | Select-Object -First 1).FullName "$b\jdk17" -Force
    Remove-Item $tmp, $zip -Recurse -Force
}
if (-not (Test-Path "$b\gradle-8.9\bin\gradle.bat")) {
    $zip = Get-Archive "https://services.gradle.org/distributions/gradle-8.9-bin.zip" "gradle"
    Expand-Archive $zip $b -Force
    Remove-Item $zip -Force
}
$sdkm = "$b\sdk\cmdline-tools\latest\bin\sdkmanager.bat"
if (-not (Test-Path $sdkm)) {
    $zip = Get-Archive "https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip" "cmdline-tools"
    $tmp = Join-Path $b "sdk\cmdline-tools-tmp"
    Expand-Archive $zip $tmp -Force
    New-Item -ItemType Directory -Force "$b\sdk\cmdline-tools" | Out-Null
    Move-Item "$tmp\cmdline-tools" "$b\sdk\cmdline-tools\latest" -Force
    Remove-Item $tmp, $zip -Recurse -Force
}
if (-not (Test-Path "$b\sdk\platforms\android-34") -or -not (Test-Path "$b\sdk\build-tools\34.0.0") -or
    -not (Test-Path "$b\sdk\ndk\27.0.12077973") -or -not (Test-Path "$b\sdk\cmake\3.22.1")) {
    Write-Host "Setting up the Android SDK (licenses are accepted) ..."
    $yes = Join-Path $b "yes.txt"
    Set-Content $yes (("y`r`n") * 30) -Encoding ascii
    cmd /c "`"$sdkm`" --sdk_root=`"$b\sdk`" --licenses < `"$yes`" > nul 2>&1"
    cmd /c "`"$sdkm`" --sdk_root=`"$b\sdk`" platforms;android-34 build-tools;34.0.0 ndk;27.0.12077973 cmake;3.22.1 < `"$yes`" > nul 2>&1"
    Remove-Item $yes -Force
}
# SDK path for Gradle (local.properties is machine-specific and not published)
Set-Content (Join-Path $PSScriptRoot "local.properties") ("sdk.dir=" + ("$b\sdk" -replace '\\', '\\' -replace ':', '\:')) -Encoding ascii
if (-not $env:JELLYDROID_KEYSTORE_B64 -and -not $env:JELLYDROID_KEYSTORE -and -not (Test-Path (Join-Path $PSScriptRoot "signing\debug.keystore"))) {
    Write-Warning "No signing key (launcher\signing\debug.keystore or JELLYDROID_KEYSTORE): the APK gets a new signature and cannot be installed over the current version."
}

# ---- Build ----
& "$b\gradle-8.9\bin\gradle.bat" -p $PSScriptRoot assembleRelease --no-daemon "-Dorg.gradle.jvmargs=-Xmx3g $o"
if ($LASTEXITCODE -ne 0) { throw "Build failed" }
# Copy in the project folder with the version number from app/build.gradle.kts (versionName), e.g. Jellydroid-V1.4.apk.
# "ausgabe" only ever holds the CURRENT APK; older versions move to the archive "ausgabe\archiv"
# (nothing is deleted). The installer and create-package.ps1 only look in "ausgabe" itself, never in the archive.
# Both folder names stay: installed launchers and the phone app read them from GitHub.
# New features always go into this one APK; raise versionName/versionCode before building.
$ver = (Select-String -Path (Join-Path $PSScriptRoot "app\build.gradle.kts") -Pattern 'versionName\s*=\s*"([^"]+)"').Matches[0].Groups[1].Value
$out = Join-Path $PSScriptRoot "ausgabe"
$archive = Join-Path $out "archiv"
New-Item -ItemType Directory -Force $out, $archive | Out-Null
$copy = Join-Path $out "Jellydroid-V$ver.apk"
Get-ChildItem $out -Filter "Jellydroid*.apk" -File | Where-Object { $_.FullName -ne $copy } | ForEach-Object {
    $dest = Join-Path $archive $_.Name
    if (Test-Path $dest) { $dest = Join-Path $archive ("{0}-{1:yyyyMMdd-HHmm}{2}" -f $_.BaseName, $_.LastWriteTime, $_.Extension) }
    Move-Item $_.FullName $dest
    Write-Host "Archived: $dest"
}
Copy-Item $apk $copy -Force
Write-Host "APK: $copy"
# Copy straight into the installer (distribution folder "Jellydroid" next to the source)
$package = Join-Path $PSScriptRoot "..\..\Jellydroid"
if (Test-Path $package) {
    # Store under the version name, because the installer prefers the highest Jellydroid-V*.apk over launcher.apk
    Get-ChildItem $package -Filter "Jellydroid-V*.apk" -File | Where-Object { $_.Name -ne "Jellydroid-V$ver.apk" } | Remove-Item -Force
    Copy-Item $copy (Join-Path $package "Jellydroid-V$ver.apk") -Force
    Copy-Item $copy (Join-Path $package "launcher.apk") -Force
    Write-Host "Installer updated: $package\Jellydroid-V$ver.apk"
}
if ($BuildOnly) { return }
$adb = "$PSScriptRoot\..\platform-tools\adb.exe"
. (Join-Path $PSScriptRoot '..\scripts\tv.ps1')
$device = Get-TvAddress $Ip
& $adb connect $device | Out-Null
& $adb -s $device install -r $apk
& $adb -s $device shell am start -n de.jellydroid.launcher/.MainActivity | Out-Null
