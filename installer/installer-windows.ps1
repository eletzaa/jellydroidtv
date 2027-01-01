#Requires -Version 5.1
<#
  Jellydroid Installer (Windows)
  Small server for the installer UI (ui\). Opens it in an app window
  (Edge or Chrome with --app, otherwise in the default browser).

  Start: double-click "Installer starten (Windows).cmd"
  or:    powershell -ExecutionPolicy Bypass -File .\installer-windows.ps1

  The server can only do simple things: run adb, read and write files in its folders,
  scan the home network for open ports and forward HTTP requests. The logic lives in
  ui\app.js and is the same for Windows and Linux. It only listens on 127.0.0.1, and every
  request needs the random token from the window's address.
#>

$ErrorActionPreference = 'Continue'
# Windows PowerShell 5.1: without this ConvertTo-Json writes lists as {"value":[…],"Count":n}
try { Remove-TypeData System.Array -ErrorAction Stop } catch {}
try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 } catch {}
try { [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false) } catch {}

$Root      = $PSScriptRoot
$DataDir   = Join-Path $Root 'data'
$UiDir     = (Resolve-Path (Join-Path $Root 'ui')).Path
# Files and folders next to the installer keep their German names, existing backups and settings use them
$BackupDir = Join-Path $Root 'sicherungen'
$CustomDir = Join-Path $Root 'eigene-dateien'
$TempDir   = Join-Path ([IO.Path]::GetTempPath()) ('jellydroid-' + [guid]::NewGuid().ToString('N').Substring(0, 8))
$SettingsFile = Join-Path $Root 'installer-einstellungen.json'
$LogFile   = Join-Path $Root 'installer-protokoll.txt'
$Utf8      = New-Object System.Text.UTF8Encoding($false)
New-Item -ItemType Directory -Force -Path $BackupDir, $TempDir | Out-Null

$rnd = New-Object byte[] 24
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($rnd)
$Token = ([Convert]::ToBase64String($rnd)) -replace '[+/=]', ''
$HaCodes = @{}
$script:Adb = $null
$script:LastSeen = Get-Date
$script:Bye = $null

# ------------------------------------------------------------------ Data

function Read-Tsv([string]$name, [string[]]$cols) {
    $f = Join-Path $DataDir $name
    $rows = New-Object System.Collections.ArrayList
    if (-not (Test-Path $f)) { return ,$rows }
    foreach ($line in (Get-Content -Path $f -Encoding UTF8)) {
        if (-not $line.Trim() -or $line.TrimStart().StartsWith('#')) { continue }
        $p = $line -split "`t"
        $o = [ordered]@{}
        for ($i = 0; $i -lt $cols.Count; $i++) { $o[$cols[$i]] = if ($i -lt $p.Count) { $p[$i].Trim() } else { '' } }
        [void]$rows.Add($o)
    }
    return ,$rows
}

function Get-Ver([string]$v) { if ($v -notmatch '\.') { $v += '.0' }; return [version]$v }

# Jellydroid-V<version>.apk next to the installer or in ..\launcher\ausgabe; the highest version wins.
function Find-Apk {
    $best = $null
    foreach ($o in @($Root, (Join-Path $Root '..\launcher\ausgabe'))) {
        if (-not (Test-Path $o)) { continue }
        foreach ($f in (Get-ChildItem $o -Filter 'Jellydroid-V*.apk' -ErrorAction SilentlyContinue)) {
            if ($f.Name -match '^Jellydroid-V(\d+(\.\d+){0,3})\.apk$') {
                if (-not $best -or (Get-Ver $Matches[1]) -gt (Get-Ver $best.version)) { $best = @{ path = $f.FullName; file = $f.Name; version = $Matches[1] } }
            }
        }
    }
    if ($best) { return $best }
    $l = Join-Path $Root 'launcher.apk'
    if (Test-Path $l) { return @{ path = (Resolve-Path $l).Path; file = 'launcher.apk'; version = '?' } }
    return $null
}
$Apk = Find-Apk

# Map @backup\…, @custom\…, @temp\… and @apk to real paths
function Resolve-LocalPath([string]$p) {
    if ($p -eq '@apk') { if (-not $Apk) { throw 'Keine Jellydroid-APK gefunden' }; return $Apk.path }
    if ($p -notmatch '^@(backup|custom|temp)(?:/(.*))?$') { return $p }
    $base = @{ backup = $BackupDir; custom = $CustomDir; temp = $TempDir }[$Matches[1]]
    $rest = @(([string]$Matches[2]) -split '/' | Where-Object { $_ })
    if ($rest -contains '..') { throw 'Ungültiger Pfad' }
    if ($rest.Count -eq 0) { return $base }
    return (Join-Path $base ($rest -join '\'))
}

# ------------------------------------------------------------------ adb

function Find-Adb {
    foreach ($k in @((Join-Path $Root 'platform-tools\adb.exe'), (Join-Path $Root '..\platform-tools\adb.exe'))) {
        if (Test-Path $k) { return (Resolve-Path $k).Path }
    }
    $c = Get-Command adb.exe -ErrorAction SilentlyContinue
    if ($c) { return $c.Source }
    return $null
}
function Ensure-Adb {
    if ($script:Adb) { return @{ ok = $true } }
    $script:Adb = Find-Adb
    if ($script:Adb) { return @{ ok = $true } }
    try {
        $zip = Join-Path $TempDir 'platform-tools.zip'
        $old = $ProgressPreference; $ProgressPreference = 'SilentlyContinue'
        Invoke-WebRequest 'https://dl.google.com/android/repository/platform-tools-latest-windows.zip' -OutFile $zip -UseBasicParsing
        $ProgressPreference = $old
        Expand-Archive $zip -DestinationPath $Root -Force
        Remove-Item $zip -ErrorAction SilentlyContinue
        $script:Adb = Join-Path $Root 'platform-tools\adb.exe'
        if (Test-Path $script:Adb) { return @{ ok = $true } }
        $script:Adb = $null
        return @{ ok = $false; msg = 'adb.exe nicht gefunden' }
    } catch {
        $script:Adb = $null
        return @{ ok = $false; msg = "Download der Android Platform-Tools fehlgeschlagen: $($_.Exception.Message)" }
    }
}
function Run-Adb($list) {
    if (-not $script:Adb -and -not (Ensure-Adb).ok) { throw 'adb fehlt' }
    $a = @(@($list) | ForEach-Object { $s = [string]$_; if ($s.StartsWith('@')) { Resolve-LocalPath $s } else { $s } })
    # PowerShell 5.1 turns stderr lines into ErrorRecords; empty lines then only read "RemoteException" and hide the text
    $out = & $script:Adb @a 2>&1 | ForEach-Object { if ($_ -is [System.Management.Automation.ErrorRecord]) { $_.Exception.Message } else { "$_" } } |
        Where-Object { $_ -and $_ -ne 'System.Management.Automation.RemoteException' }
    return ((($out -join "`n") -replace "`r", '').Trim())
}

# ------------------------------------------------------------------ Network

# All devices in the own network (/24 of every active network card) with an open TCP port
function Find-OpenPort([int]$port) {
    $prefixes = @()
    foreach ($ni in [System.Net.NetworkInformation.NetworkInterface]::GetAllNetworkInterfaces()) {
        if ($ni.OperationalStatus -ne 'Up') { continue }
        foreach ($ua in $ni.GetIPProperties().UnicastAddresses) {
            $a = $ua.Address.ToString()
            if ($ua.Address.AddressFamily -eq 'InterNetwork' -and $a -notlike '127.*' -and $a -notlike '169.254.*') { $prefixes += ($a -replace '\.\d+$', '') }
        }
    }
    $hits = @()
    foreach ($pre in ($prefixes | Select-Object -Unique)) {
        $tests = @()
        foreach ($i in 1..254) {
            $c = New-Object System.Net.Sockets.TcpClient
            $tests += ,@("$pre.$i", $c, $c.ConnectAsync("$pre.$i", $port))
        }
        Start-Sleep -Milliseconds 1500
        foreach ($t in $tests) {
            if ($t[2].Status -eq 'RanToCompletion' -and $t[1].Connected) { $hits += $t[0] }
            try { $t[1].Close() } catch {}
        }
    }
    return ,@($hits)
}

function Do-Http($q) {
    $url = [string]$q.url
    if ($url -notmatch '^https?://') { return @{ status = 0; error = 'Ungültige Adresse' } }
    try {
        $req = [System.Net.HttpWebRequest]::Create($url)
        $req.Method = if ($q.method) { [string]$q.method } else { 'GET' }
        $t = if ($q.timeout) { [int]$q.timeout } else { 15 }
        $req.Timeout = $t * 1000; $req.ReadWriteTimeout = $t * 1000
        $req.CookieContainer = New-Object System.Net.CookieContainer
        if ($q.headers) {
            foreach ($h in $q.headers.PSObject.Properties) {
                switch ($h.Name) {
                    'Accept'       { $req.Accept = [string]$h.Value }
                    'Content-Type' { $req.ContentType = [string]$h.Value }
                    default        { $req.Headers[$h.Name] = [string]$h.Value }
                }
            }
        }
        if ($null -ne $q.body -and $req.Method -ne 'GET') {
            $b = $Utf8.GetBytes([string]$q.body)
            $req.ContentLength = $b.Length
            $s = $req.GetRequestStream(); $s.Write($b, 0, $b.Length); $s.Close()
        }
        $resp = $null
        try { $resp = $req.GetResponse() }
        catch {
            $ex = $_.Exception
            while ($ex -and -not ($ex -is [System.Net.WebException])) { $ex = $ex.InnerException }
            if ($ex -and $ex.Response) { $resp = $ex.Response } else { return @{ status = 0; error = $(if ($ex) { $ex.Message } else { $_.Exception.Message }) } }
        }
        $sr = New-Object System.IO.StreamReader($resp.GetResponseStream(), $Utf8)
        $body = $sr.ReadToEnd(); $sr.Close()
        $cookies = @{}
        foreach ($ck in $req.CookieContainer.GetCookies($resp.ResponseUri)) { $cookies[$ck.Name] = $ck.Value }
        $raw = $resp.Headers['Set-Cookie']
        if ($raw) { foreach ($m in [regex]::Matches($raw, '(?:^|,)\s*([^=;,\s]+)=([^;,]*)')) { if (-not $cookies.ContainsKey($m.Groups[1].Value)) { $cookies[$m.Groups[1].Value] = $m.Groups[2].Value } } }
        $st = [int]$resp.StatusCode
        $resp.Close()
        return @{ status = $st; body = $body; cookies = $cookies }
    } catch {
        $m = if ($_.Exception.InnerException) { $_.Exception.InnerException.Message } else { $_.Exception.Message }
        return @{ status = 0; error = $m }
    }
}

# Find Home Assistant: port 8123 on the network, verified via /manifest.json (readable without signing in)
function Find-Ha {
    $ips = @(Find-OpenPort 8123)
    if ($ips.Count -eq 0) {
        try { $ips = @([System.Net.Dns]::GetHostAddresses('homeassistant.local') | Where-Object { $_.AddressFamily -eq 'InterNetwork' } | ForEach-Object { $_.ToString() }) } catch {}
    }
    $found = @()
    foreach ($ip in ($ips | Select-Object -Unique)) {
        foreach ($s in @('http', 'https')) {
            $r = Do-Http ([pscustomobject]@{ url = "${s}://${ip}:8123/manifest.json"; timeout = 4 })
            if ($r.status -eq 200 -and $r.body -match 'Home Assistant') { $found += "${s}://${ip}:8123"; break }
        }
    }
    return ,@($found)
}

# ------------------------------------------------------------------ API

function Get-Backups {
    $list = @()
    foreach ($d in (Get-ChildItem $BackupDir -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) {
        if (-not (Test-Path (Join-Path $d.FullName 'pakete-alle.txt'))) { continue }
        $g = ''; $gf = Join-Path $d.FullName 'geraet.txt'
        if (Test-Path $gf) { $g = Get-Content $gf -Raw -Encoding UTF8 }
        $apks = @()
        foreach ($ad in (Get-ChildItem (Join-Path $d.FullName 'apks') -Directory -ErrorAction SilentlyContinue | Sort-Object Name)) {
            $apks += @{ packageName = $ad.Name; files = @(Get-ChildItem $ad.FullName -Filter *.apk | Sort-Object Name | ForEach-Object { $_.Name }) }
        }
        $list += @{ name = $d.Name; device = [string]$g; apks = ($apks.Count -gt 0); apkList = @($apks) }
    }
    return ,@($list)
}
function Read-Saved {
    if (Test-Path $SettingsFile) { try { return (Get-Content $SettingsFile -Raw -Encoding UTF8 | ConvertFrom-Json) } catch {} }
    return @{}
}
function Open-Target([string]$z) {
    if (Test-Path $z) { Start-Process explorer.exe $z } else { Start-Process $z }
}

function Invoke-Api([string]$name, $q) {
    switch ($name) {
        'start' {
            return @{
                apk = $(if ($Apk) { @{ file = $Apk.file; version = $Apk.version } } else { $null })
                catalog = (Read-Tsv 'apps.tsv' @('packageName', 'name', 'group', 'recommended', 'info'))
                services = (Read-Tsv 'services.tsv' @('key', 'name', 'packages', 'direct'))
                jfApps = (Read-Tsv 'jellyfin-apps.tsv' @('packageName', 'name', 'direct'))
                features = (Read-Tsv 'features.tsv' @('key', 'since', 'name', 'page'))
                backupDir = $BackupDir; saved = (Read-Saved); os = 'windows'
            }
        }
        'ensure-adb' { return (Ensure-Adb) }
        'adb'        { return @{ out = (Run-Adb $q.args) } }
        'scan'       { return @{ ips = (Find-OpenPort ([int]$q.port)) } }
        'ha-search'  { return @{ hits = (Find-Ha) } }
        'http'       { return (Do-Http $q) }
        'write-file' {
            $p = Resolve-LocalPath ([string]$q.path)
            New-Item -ItemType Directory -Force -Path (Split-Path $p) | Out-Null
            [IO.File]::WriteAllText($p, [string]$q.text, $Utf8)
            return @{}
        }
        'read-file' {
            $p = Resolve-LocalPath ([string]$q.path)
            if (Test-Path $p -PathType Leaf) { return @{ text = [IO.File]::ReadAllText($p, $Utf8) } }
            return @{ text = $null }
        }
        'mkdir'    { New-Item -ItemType Directory -Force -Path (Resolve-LocalPath ([string]$q.path)) | Out-Null; return @{} }
        'delete-file' { $p = Resolve-LocalPath ([string]$q.path); if (Test-Path $p -PathType Leaf) { Remove-Item $p -Force }; return @{} }
        'backups' { return @{ list = (Get-Backups) } }
        'save-inputs' {
            $m = $q.saved
            foreach ($k in @('jellyfinUrl', 'seerrUrl', 'haUrl')) { if ($m.PSObject.Properties[$k]) { $m.PSObject.Properties.Remove($k) } }   # server addresses are never remembered
            [IO.File]::WriteAllText($SettingsFile, ($m | ConvertTo-Json -Depth 5), $Utf8)
            return @{}
        }
        'log' {
            [IO.File]::AppendAllText($LogFile, ("{0:yyyy-MM-dd HH:mm:ss}  {1}`r`n" -f (Get-Date), [string]$q.line), $Utf8)
            return @{}
        }
        'open' { Open-Target (Resolve-LocalPath $(if ($q.path) { [string]$q.path } else { '@backup' })); return @{} }
        'browser' { if ([string]$q.url -match '^https?://') { Start-Process ([string]$q.url) }; return @{} }
        'ha-code' {
            $st = [string]$q.state; $c = $null
            if ($HaCodes.ContainsKey($st)) { $c = $HaCodes[$st]; $HaCodes.Remove($st) }
            return @{ code = $c }
        }
        'ping' { return @{} }
    }
    throw "Unknown: $name"
}

# ------------------------------------------------------------------ HTTP server (TcpListener: needs no admin rights)

$Mime = @{ '.html' = 'text/html; charset=utf-8'; '.js' = 'text/javascript; charset=utf-8'; '.css' = 'text/css; charset=utf-8'; '.woff2' = 'font/woff2' }

function Send-Response($ns, [int]$code, [byte[]]$body, [string]$contentType = 'application/json; charset=utf-8') {
    $txt = @{ 200 = 'OK'; 403 = 'Forbidden'; 404 = 'Not Found'; 500 = 'Internal Server Error' }[$code]
    $head = "HTTP/1.1 $code $txt`r`nContent-Type: $contentType`r`nContent-Length: $($body.Length)`r`nCache-Control: no-store`r`nX-Content-Type-Options: nosniff`r`nConnection: close`r`n`r`n"
    $k = [Text.Encoding]::ASCII.GetBytes($head)
    $ns.Write($k, 0, $k.Length)
    if ($body.Length) { $ns.Write($body, 0, $body.Length) }
    $ns.Flush()
}
function Send-Json($ns, [int]$code, $obj) { Send-Response $ns $code ($Utf8.GetBytes(($obj | ConvertTo-Json -Depth 8 -Compress))) }

function Read-Request($ns) {
    $ns.ReadTimeout = 10000
    $buf = New-Object byte[] 65536
    $ms = New-Object System.IO.MemoryStream
    $end = -1
    while ($end -lt 0) {
        $n = $ns.Read($buf, 0, $buf.Length)
        if ($n -le 0) { return $null }
        $ms.Write($buf, 0, $n)
        $end = [Text.Encoding]::ASCII.GetString($ms.ToArray()).IndexOf("`r`n`r`n")
        if ($end -lt 0 -and $ms.Length -gt 65536) { return $null }
    }
    $all = $ms.ToArray()
    $head = [Text.Encoding]::ASCII.GetString($all, 0, $end) -split "`r`n"
    $parts = $head[0] -split ' '
    $h = @{}
    foreach ($z in ($head | Select-Object -Skip 1)) { $i = $z.IndexOf(':'); if ($i -gt 0) { $h[$z.Substring(0, $i).Trim().ToLower()] = $z.Substring($i + 1).Trim() } }
    $len = 0; if ($h['content-length']) { $len = [int]$h['content-length'] }
    $body = New-Object byte[] $len
    $have = [Math]::Min($len, $all.Length - ($end + 4))
    if ($have -gt 0) { [Array]::Copy($all, $end + 4, $body, 0, $have) }
    while ($have -lt $len) {
        $n = $ns.Read($body, $have, $len - $have)
        if ($n -le 0) { return $null }
        $have += $n
    }
    return @{ method = $parts[0]; target = $parts[1]; headers = $h; body = $body }
}

function Get-Query([string]$target) {
    $q = @{}
    $i = $target.IndexOf('?')
    if ($i -ge 0) {
        foreach ($p in $target.Substring($i + 1) -split '&') {
            $kv = $p -split '=', 2
            if ($kv[0]) { $q[[Uri]::UnescapeDataString($kv[0])] = $(if ($kv.Count -gt 1) { [Uri]::UnescapeDataString($kv[1].Replace('+', ' ')) } else { '' }) }
        }
    }
    return $q
}

function Handle-Client($client) {
    $ns = $client.GetStream()
    $r = Read-Request $ns
    if (-not $r) { return }
    $script:LastSeen = Get-Date
    $path = ($r.target -split '\?')[0]
    $qs = Get-Query $r.target
    if ($r.method -eq 'GET') {
        if ($path -eq '/cb') {
            $ok = $qs['state'] -and $qs['code']
            if ($ok) { $HaCodes[$qs['state']] = $qs['code'] }
            $t = if ($ok) { 'Fertig. Du kannst dieses Fenster schließen und zum Installer zurückkehren.' } else { 'Jellydroid' }
            Send-Response $ns 200 ($Utf8.GetBytes("<!doctype html><meta charset=utf-8><body style='font-family:sans-serif;padding:30px'>$t</body>")) $Mime['.html']
            return
        }
        if ($path -eq '/') { $path = '/index.html' }
        $f = [IO.Path]::GetFullPath((Join-Path $UiDir ($path.TrimStart('/') -replace '/', '\')))
        if (-not $f.StartsWith($UiDir + '\') -or -not (Test-Path $f -PathType Leaf)) { Send-Json $ns 404 @{ error = 'not found' }; return }
        $contentType = $Mime[[IO.Path]::GetExtension($f)]; if (-not $contentType) { $contentType = 'application/octet-stream' }
        Send-Response $ns 200 ([IO.File]::ReadAllBytes($f)) $contentType
        return
    }
    if ($r.method -ne 'POST' -or -not $path.StartsWith('/api/')) { Send-Json $ns 404 @{ error = 'not found' }; return }
    $name = $path.Substring(5)
    if ($name -eq 'bye') {
        if ($qs['t'] -eq $Token) { $script:Bye = Get-Date }
        Send-Json $ns 200 @{}
        return
    }
    if ($r.headers['x-jd-token'] -ne $Token) { Send-Json $ns 403 @{ error = 'no access' }; return }
    $script:Bye = $null
    try {
        if ($name -eq 'upload') {
            # raw body: profile picture or font file
            $n = (@(([string]$qs['name']) -split '/' | Where-Object { $_ -and $_ -ne '.' -and $_ -ne '..' } | ForEach-Object { $_ -replace '[^A-Za-z0-9._-]', '_' })) -join '/'
            if (-not $n) { $n = 'file' }
            $p = Resolve-LocalPath "@custom/$n"
            New-Item -ItemType Directory -Force -Path (Split-Path $p) | Out-Null
            [IO.File]::WriteAllBytes($p, $r.body)
            Send-Json $ns 200 @{ path = "@custom/$n" }
            return
        }
        $q = $null
        $txt = $Utf8.GetString($r.body)
        if ($txt.Trim()) { $q = $txt | ConvertFrom-Json } else { $q = [pscustomobject]@{} }
        $result = Invoke-Api $name $q
        Send-Json $ns 200 $result
    } catch {
        try { Send-Json $ns 500 @{ error = $_.Exception.Message } } catch {}
    } finally { $script:LastSeen = Get-Date }
}

function Open-Window([string]$url) {
    $profileDir = Join-Path $env:LOCALAPPDATA 'Jellydroid\Installer-Window'
    $candidates = @(
        (Join-Path ${env:ProgramFiles(x86)} 'Microsoft\Edge\Application\msedge.exe'),
        (Join-Path $env:ProgramFiles 'Microsoft\Edge\Application\msedge.exe'),
        (Join-Path $env:LOCALAPPDATA 'Microsoft\Edge\Application\msedge.exe'),
        (Join-Path $env:ProgramFiles 'Google\Chrome\Application\chrome.exe'),
        (Join-Path ${env:ProgramFiles(x86)} 'Google\Chrome\Application\chrome.exe'),
        (Join-Path $env:LOCALAPPDATA 'Google\Chrome\Application\chrome.exe')
    )
    foreach ($exe in $candidates) {
        if ($exe -and (Test-Path $exe)) {
            Start-Process $exe -ArgumentList @("--app=$url", '--window-size=1056,760', "--user-data-dir=`"$profileDir`"", '--no-first-run', '--no-default-browser-check')
            return
        }
    }
    Start-Process $url
}

# ------------------------------------------------------------------ Start

$Listener = New-Object System.Net.Sockets.TcpListener([System.Net.IPAddress]::Loopback, 0)
$Listener.Start()
$Port = $Listener.LocalEndpoint.Port
$Url = "http://127.0.0.1:$Port/?t=$Token"
$Host.UI.RawUI.WindowTitle = 'Jellydroid Installer'
Write-Host 'Jellydroid Installer läuft. Dieses Fenster bitte offen lassen, es schließt sich mit dem Installer.'
Write-Host "Falls sich kein Fenster öffnet, diese Adresse im Browser öffnen: $Url"
if ($args -notcontains '--no-window') { Open-Window $Url }

# Handle connections only once data has arrived (browsers like to open spare connections)
$Waiting = New-Object System.Collections.ArrayList
try {
    while ($true) {
        while ($Listener.Pending()) { [void]$Waiting.Add(@{ c = $Listener.AcceptTcpClient(); t = Get-Date }) }
        foreach ($w in @($Waiting)) {
            if ($w.c.Available -gt 0) {
                [void]$Waiting.Remove($w)
                try { Handle-Client $w.c } catch { Write-Host "Error: $($_.Exception.Message)" } finally { try { $w.c.Close() } catch {} }
            } elseif (((Get-Date) - $w.t).TotalSeconds -gt 30) {
                [void]$Waiting.Remove($w); try { $w.c.Close() } catch {}
            }
        }
        $now = Get-Date
        # Window closed: goodbye message or no sign of life any more (the page checks in every 15 s)
        if (($script:Bye -and ($now - $script:Bye).TotalSeconds -gt 5) -or ($now - $script:LastSeen).TotalSeconds -gt 300) { break }
        Start-Sleep -Milliseconds 15
    }
} finally {
    $Listener.Stop()
    Remove-Item $TempDir -Recurse -Force -ErrorAction SilentlyContinue
}
