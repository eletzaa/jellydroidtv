#Requires -Version 5.1
<#
  Jellydroid Installer (Windows)
  Kleiner Server für die Installer-Oberfläche (oberflaeche\). Öffnet sie in einem App-Fenster
  (Edge oder Chrome mit --app, sonst im Standardbrowser).

  Start: Doppelklick auf "Installer starten (Windows).cmd"
  oder:  powershell -ExecutionPolicy Bypass -File .\installer-windows.ps1

  Der Server kann nur einfache Dinge: adb ausführen, Dateien in seinen Ordnern lesen und schreiben,
  im Heimnetz nach offenen Ports suchen und HTTP-Anfragen weiterreichen. Die Logik steht in
  oberflaeche\app.js und ist für Windows und Linux dieselbe. Er hört nur auf 127.0.0.1, und jede
  Anfrage braucht das zufällige Token aus der Adresse des Fensters.
#>

$ErrorActionPreference = 'Continue'
# Windows PowerShell 5.1: ohne das schreibt ConvertTo-Json Listen als {"value":[…],"Count":n}
try { Remove-TypeData System.Array -ErrorAction Stop } catch {}
try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 } catch {}
try { [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false) } catch {}

$Root      = $PSScriptRoot
$DatenDir  = Join-Path $Root 'daten'
$UiDir     = (Resolve-Path (Join-Path $Root 'oberflaeche')).Path
$SicherDir = Join-Path $Root 'sicherungen'
$EigeneDir = Join-Path $Root 'eigene-dateien'
$TempDir   = Join-Path ([IO.Path]::GetTempPath()) ('jellydroid-' + [guid]::NewGuid().ToString('N').Substring(0, 8))
$EinstDatei = Join-Path $Root 'installer-einstellungen.json'
$LogDatei  = Join-Path $Root 'installer-protokoll.txt'
$Utf8      = New-Object System.Text.UTF8Encoding($false)
New-Item -ItemType Directory -Force -Path $SicherDir, $TempDir | Out-Null

$rnd = New-Object byte[] 24
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($rnd)
$Token = ([Convert]::ToBase64String($rnd)) -replace '[+/=]', ''
$HaCodes = @{}
$script:Adb = $null
$script:Letzte = Get-Date
$script:Bye = $null

# ------------------------------------------------------------------ Daten

function Read-Tsv([string]$name, [string[]]$cols) {
    $f = Join-Path $DatenDir $name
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

# Jellydroid-V<Version>.apk neben dem Installer oder in ..\launcher\ausgabe; die höchste Version gewinnt.
function Find-Apk {
    $best = $null
    foreach ($o in @($Root, (Join-Path $Root '..\launcher\ausgabe'))) {
        if (-not (Test-Path $o)) { continue }
        foreach ($f in (Get-ChildItem $o -Filter 'Jellydroid-V*.apk' -ErrorAction SilentlyContinue)) {
            if ($f.Name -match '^Jellydroid-V(\d+(\.\d+){0,3})\.apk$') {
                if (-not $best -or (Get-Ver $Matches[1]) -gt (Get-Ver $best.version)) { $best = @{ pfad = $f.FullName; datei = $f.Name; version = $Matches[1] } }
            }
        }
    }
    if ($best) { return $best }
    $l = Join-Path $Root 'launcher.apk'
    if (Test-Path $l) { return @{ pfad = (Resolve-Path $l).Path; datei = 'launcher.apk'; version = '?' } }
    return $null
}
$Apk = Find-Apk

# @sicher\…, @eigene\…, @temp\… und @apk auf echte Pfade abbilden
function Resolve-Pfad([string]$p) {
    if ($p -eq '@apk') { if (-not $Apk) { throw 'Keine Jellydroid-APK gefunden' }; return $Apk.pfad }
    if ($p -notmatch '^@(sicher|eigene|temp)(?:/(.*))?$') { return $p }
    $basis = @{ sicher = $SicherDir; eigene = $EigeneDir; temp = $TempDir }[$Matches[1]]
    $rest = @(([string]$Matches[2]) -split '/' | Where-Object { $_ })
    if ($rest -contains '..') { throw 'Ungültiger Pfad' }
    if ($rest.Count -eq 0) { return $basis }
    return (Join-Path $basis ($rest -join '\'))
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
function Run-Adb($liste) {
    if (-not $script:Adb -and -not (Ensure-Adb).ok) { throw 'adb fehlt' }
    $a = @(@($liste) | ForEach-Object { $s = [string]$_; if ($s.StartsWith('@')) { Resolve-Pfad $s } else { $s } })
    # PowerShell 5.1 macht aus stderr-Zeilen ErrorRecords; leere Zeilen heißen dann nur "RemoteException" und verdecken den Text
    $out = & $script:Adb @a 2>&1 | ForEach-Object { if ($_ -is [System.Management.Automation.ErrorRecord]) { $_.Exception.Message } else { "$_" } } |
        Where-Object { $_ -and $_ -ne 'System.Management.Automation.RemoteException' }
    return ((($out -join "`n") -replace "`r", '').Trim())
}

# ------------------------------------------------------------------ Netz

# Alle Geräte im eigenen Netz (/24 jeder aktiven Netzwerkkarte) mit offenem TCP-Port
function Find-OffenerPort([int]$port) {
    $praefixe = @()
    foreach ($ni in [System.Net.NetworkInformation.NetworkInterface]::GetAllNetworkInterfaces()) {
        if ($ni.OperationalStatus -ne 'Up') { continue }
        foreach ($ua in $ni.GetIPProperties().UnicastAddresses) {
            $a = $ua.Address.ToString()
            if ($ua.Address.AddressFamily -eq 'InterNetwork' -and $a -notlike '127.*' -and $a -notlike '169.254.*') { $praefixe += ($a -replace '\.\d+$', '') }
        }
    }
    $treffer = @()
    foreach ($pre in ($praefixe | Select-Object -Unique)) {
        $tests = @()
        foreach ($i in 1..254) {
            $c = New-Object System.Net.Sockets.TcpClient
            $tests += ,@("$pre.$i", $c, $c.ConnectAsync("$pre.$i", $port))
        }
        Start-Sleep -Milliseconds 1500
        foreach ($t in $tests) {
            if ($t[2].Status -eq 'RanToCompletion' -and $t[1].Connected) { $treffer += $t[0] }
            try { $t[1].Close() } catch {}
        }
    }
    return ,@($treffer)
}

function Do-Http($q) {
    $url = [string]$q.url
    if ($url -notmatch '^https?://') { return @{ status = 0; fehler = 'Ungültige Adresse' } }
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
            if ($ex -and $ex.Response) { $resp = $ex.Response } else { return @{ status = 0; fehler = $(if ($ex) { $ex.Message } else { $_.Exception.Message }) } }
        }
        $sr = New-Object System.IO.StreamReader($resp.GetResponseStream(), $Utf8)
        $body = $sr.ReadToEnd(); $sr.Close()
        $cookies = @{}
        foreach ($ck in $req.CookieContainer.GetCookies($resp.ResponseUri)) { $cookies[$ck.Name] = $ck.Value }
        $roh = $resp.Headers['Set-Cookie']
        if ($roh) { foreach ($m in [regex]::Matches($roh, '(?:^|,)\s*([^=;,\s]+)=([^;,]*)')) { if (-not $cookies.ContainsKey($m.Groups[1].Value)) { $cookies[$m.Groups[1].Value] = $m.Groups[2].Value } } }
        $st = [int]$resp.StatusCode
        $resp.Close()
        return @{ status = $st; body = $body; cookies = $cookies }
    } catch {
        $m = if ($_.Exception.InnerException) { $_.Exception.InnerException.Message } else { $_.Exception.Message }
        return @{ status = 0; fehler = $m }
    }
}

# Home Assistant suchen: Port 8123 im Netz, geprüft über /manifest.json (ohne Anmeldung lesbar)
function Find-Ha {
    $ips = @(Find-OffenerPort 8123)
    if ($ips.Count -eq 0) {
        try { $ips = @([System.Net.Dns]::GetHostAddresses('homeassistant.local') | Where-Object { $_.AddressFamily -eq 'InterNetwork' } | ForEach-Object { $_.ToString() }) } catch {}
    }
    $gefunden = @()
    foreach ($ip in ($ips | Select-Object -Unique)) {
        foreach ($s in @('http', 'https')) {
            $r = Do-Http ([pscustomobject]@{ url = "${s}://${ip}:8123/manifest.json"; timeout = 4 })
            if ($r.status -eq 200 -and $r.body -match 'Home Assistant') { $gefunden += "${s}://${ip}:8123"; break }
        }
    }
    return ,@($gefunden)
}

# ------------------------------------------------------------------ API

function Get-Sicherungen {
    $liste = @()
    foreach ($d in (Get-ChildItem $SicherDir -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) {
        if (-not (Test-Path (Join-Path $d.FullName 'pakete-alle.txt'))) { continue }
        $g = ''; $gf = Join-Path $d.FullName 'geraet.txt'
        if (Test-Path $gf) { $g = Get-Content $gf -Raw -Encoding UTF8 }
        $apks = @()
        foreach ($ad in (Get-ChildItem (Join-Path $d.FullName 'apks') -Directory -ErrorAction SilentlyContinue | Sort-Object Name)) {
            $apks += @{ paket = $ad.Name; dateien = @(Get-ChildItem $ad.FullName -Filter *.apk | Sort-Object Name | ForEach-Object { $_.Name }) }
        }
        $liste += @{ name = $d.Name; geraet = [string]$g; apks = ($apks.Count -gt 0); apkListe = @($apks) }
    }
    return ,@($liste)
}
function Read-Merk {
    if (Test-Path $EinstDatei) { try { return (Get-Content $EinstDatei -Raw -Encoding UTF8 | ConvertFrom-Json) } catch {} }
    return @{}
}
function Open-Ziel([string]$z) {
    if (Test-Path $z) { Start-Process explorer.exe $z } else { Start-Process $z }
}

function Invoke-Api([string]$name, $q) {
    switch ($name) {
        'start' {
            return @{
                apk = $(if ($Apk) { @{ datei = $Apk.datei; version = $Apk.version } } else { $null })
                katalog = (Read-Tsv 'apps.tsv' @('paket', 'name', 'gruppe', 'empfohlen', 'info'))
                dienste = (Read-Tsv 'dienste.tsv' @('key', 'name', 'pakete', 'direkt'))
                jfApps = (Read-Tsv 'jellyfin-apps.tsv' @('paket', 'name', 'direkt'))
                funktionen = (Read-Tsv 'funktionen.tsv' @('key', 'ab', 'name', 'seite'))
                sicherDir = $SicherDir; merk = (Read-Merk); os = 'windows'
            }
        }
        'adb-bereit' { return (Ensure-Adb) }
        'adb'        { return @{ out = (Run-Adb $q.args) } }
        'scan'       { return @{ ips = (Find-OffenerPort ([int]$q.port)) } }
        'ha-suche'   { return @{ treffer = (Find-Ha) } }
        'http'       { return (Do-Http $q) }
        'datei-schreiben' {
            $p = Resolve-Pfad ([string]$q.pfad)
            New-Item -ItemType Directory -Force -Path (Split-Path $p) | Out-Null
            [IO.File]::WriteAllText($p, [string]$q.text, $Utf8)
            return @{}
        }
        'datei-lesen' {
            $p = Resolve-Pfad ([string]$q.pfad)
            if (Test-Path $p -PathType Leaf) { return @{ text = [IO.File]::ReadAllText($p, $Utf8) } }
            return @{ text = $null }
        }
        'mkdir'    { New-Item -ItemType Directory -Force -Path (Resolve-Pfad ([string]$q.pfad)) | Out-Null; return @{} }
        'loeschen' { $p = Resolve-Pfad ([string]$q.pfad); if (Test-Path $p -PathType Leaf) { Remove-Item $p -Force }; return @{} }
        'sicherungen' { return @{ liste = (Get-Sicherungen) } }
        'merk' {
            $m = $q.merk
            foreach ($k in @('jellyfinUrl', 'seerrUrl', 'haUrl')) { if ($m.PSObject.Properties[$k]) { $m.PSObject.Properties.Remove($k) } }   # Server-Adressen werden nie gemerkt
            [IO.File]::WriteAllText($EinstDatei, ($m | ConvertTo-Json -Depth 5), $Utf8)
            return @{}
        }
        'log' {
            [IO.File]::AppendAllText($LogDatei, ("{0:yyyy-MM-dd HH:mm:ss}  {1}`r`n" -f (Get-Date), [string]$q.zeile), $Utf8)
            return @{}
        }
        'oeffnen' { Open-Ziel (Resolve-Pfad $(if ($q.pfad) { [string]$q.pfad } else { '@sicher' })); return @{} }
        'browser' { if ([string]$q.url -match '^https?://') { Start-Process ([string]$q.url) }; return @{} }
        'ha-code' {
            $st = [string]$q.state; $c = $null
            if ($HaCodes.ContainsKey($st)) { $c = $HaCodes[$st]; $HaCodes.Remove($st) }
            return @{ code = $c }
        }
        'ping' { return @{} }
    }
    throw "Unbekannt: $name"
}

# ------------------------------------------------------------------ HTTP-Server (TcpListener: braucht keine Adminrechte)

$Mime = @{ '.html' = 'text/html; charset=utf-8'; '.js' = 'text/javascript; charset=utf-8'; '.css' = 'text/css; charset=utf-8'; '.woff2' = 'font/woff2' }

function Send-Antwort($ns, [int]$code, [byte[]]$body, [string]$typ = 'application/json; charset=utf-8') {
    $txt = @{ 200 = 'OK'; 403 = 'Forbidden'; 404 = 'Not Found'; 500 = 'Internal Server Error' }[$code]
    $kopf = "HTTP/1.1 $code $txt`r`nContent-Type: $typ`r`nContent-Length: $($body.Length)`r`nCache-Control: no-store`r`nX-Content-Type-Options: nosniff`r`nConnection: close`r`n`r`n"
    $k = [Text.Encoding]::ASCII.GetBytes($kopf)
    $ns.Write($k, 0, $k.Length)
    if ($body.Length) { $ns.Write($body, 0, $body.Length) }
    $ns.Flush()
}
function Send-Json($ns, [int]$code, $obj) { Send-Antwort $ns $code ($Utf8.GetBytes(($obj | ConvertTo-Json -Depth 8 -Compress))) }

function Read-Anfrage($ns) {
    $ns.ReadTimeout = 10000
    $buf = New-Object byte[] 65536
    $ms = New-Object System.IO.MemoryStream
    $ende = -1
    while ($ende -lt 0) {
        $n = $ns.Read($buf, 0, $buf.Length)
        if ($n -le 0) { return $null }
        $ms.Write($buf, 0, $n)
        $ende = [Text.Encoding]::ASCII.GetString($ms.ToArray()).IndexOf("`r`n`r`n")
        if ($ende -lt 0 -and $ms.Length -gt 65536) { return $null }
    }
    $alles = $ms.ToArray()
    $kopf = [Text.Encoding]::ASCII.GetString($alles, 0, $ende) -split "`r`n"
    $teile = $kopf[0] -split ' '
    $h = @{}
    foreach ($z in ($kopf | Select-Object -Skip 1)) { $i = $z.IndexOf(':'); if ($i -gt 0) { $h[$z.Substring(0, $i).Trim().ToLower()] = $z.Substring($i + 1).Trim() } }
    $len = 0; if ($h['content-length']) { $len = [int]$h['content-length'] }
    $body = New-Object byte[] $len
    $schon = [Math]::Min($len, $alles.Length - ($ende + 4))
    if ($schon -gt 0) { [Array]::Copy($alles, $ende + 4, $body, 0, $schon) }
    while ($schon -lt $len) {
        $n = $ns.Read($body, $schon, $len - $schon)
        if ($n -le 0) { return $null }
        $schon += $n
    }
    return @{ methode = $teile[0]; ziel = $teile[1]; kopf = $h; body = $body }
}

function Get-Query([string]$ziel) {
    $q = @{}
    $i = $ziel.IndexOf('?')
    if ($i -ge 0) {
        foreach ($p in $ziel.Substring($i + 1) -split '&') {
            $kv = $p -split '=', 2
            if ($kv[0]) { $q[[Uri]::UnescapeDataString($kv[0])] = $(if ($kv.Count -gt 1) { [Uri]::UnescapeDataString($kv[1].Replace('+', ' ')) } else { '' }) }
        }
    }
    return $q
}

function Handle-Client($client) {
    $ns = $client.GetStream()
    $r = Read-Anfrage $ns
    if (-not $r) { return }
    $script:Letzte = Get-Date
    $pfad = ($r.ziel -split '\?')[0]
    $qs = Get-Query $r.ziel
    if ($r.methode -eq 'GET') {
        if ($pfad -eq '/cb') {
            $ok = $qs['state'] -and $qs['code']
            if ($ok) { $HaCodes[$qs['state']] = $qs['code'] }
            $t = if ($ok) { 'Fertig. Du kannst dieses Fenster schließen und zum Installer zurückkehren.' } else { 'Jellydroid' }
            Send-Antwort $ns 200 ($Utf8.GetBytes("<!doctype html><meta charset=utf-8><body style='font-family:sans-serif;padding:30px'>$t</body>")) $Mime['.html']
            return
        }
        if ($pfad -eq '/') { $pfad = '/index.html' }
        $f = [IO.Path]::GetFullPath((Join-Path $UiDir ($pfad.TrimStart('/') -replace '/', '\')))
        if (-not $f.StartsWith($UiDir + '\') -or -not (Test-Path $f -PathType Leaf)) { Send-Json $ns 404 @{ fehler = 'nicht gefunden' }; return }
        $typ = $Mime[[IO.Path]::GetExtension($f)]; if (-not $typ) { $typ = 'application/octet-stream' }
        Send-Antwort $ns 200 ([IO.File]::ReadAllBytes($f)) $typ
        return
    }
    if ($r.methode -ne 'POST' -or -not $pfad.StartsWith('/api/')) { Send-Json $ns 404 @{ fehler = 'nicht gefunden' }; return }
    $name = $pfad.Substring(5)
    if ($name -eq 'bye') {
        if ($qs['t'] -eq $Token) { $script:Bye = Get-Date }
        Send-Json $ns 200 @{}
        return
    }
    if ($r.kopf['x-jd-token'] -ne $Token) { Send-Json $ns 403 @{ fehler = 'Kein Zugriff' }; return }
    $script:Bye = $null
    try {
        if ($name -eq 'upload') {
            # roher Body: Profilbild oder Schriftdatei
            $n = (@(([string]$qs['name']) -split '/' | Where-Object { $_ -and $_ -ne '.' -and $_ -ne '..' } | ForEach-Object { $_ -replace '[^A-Za-z0-9._-]', '_' })) -join '/'
            if (-not $n) { $n = 'datei' }
            $p = Resolve-Pfad "@eigene/$n"
            New-Item -ItemType Directory -Force -Path (Split-Path $p) | Out-Null
            [IO.File]::WriteAllBytes($p, $r.body)
            Send-Json $ns 200 @{ pfad = "@eigene/$n" }
            return
        }
        $q = $null
        $txt = $Utf8.GetString($r.body)
        if ($txt.Trim()) { $q = $txt | ConvertFrom-Json } else { $q = [pscustomobject]@{} }
        $erg = Invoke-Api $name $q
        Send-Json $ns 200 $erg
    } catch {
        try { Send-Json $ns 500 @{ fehler = $_.Exception.Message } } catch {}
    } finally { $script:Letzte = Get-Date }
}

function Open-Fenster([string]$url) {
    $profil = Join-Path $env:LOCALAPPDATA 'Jellydroid\Installer-Fenster'
    $kandidaten = @(
        (Join-Path ${env:ProgramFiles(x86)} 'Microsoft\Edge\Application\msedge.exe'),
        (Join-Path $env:ProgramFiles 'Microsoft\Edge\Application\msedge.exe'),
        (Join-Path $env:LOCALAPPDATA 'Microsoft\Edge\Application\msedge.exe'),
        (Join-Path $env:ProgramFiles 'Google\Chrome\Application\chrome.exe'),
        (Join-Path ${env:ProgramFiles(x86)} 'Google\Chrome\Application\chrome.exe'),
        (Join-Path $env:LOCALAPPDATA 'Google\Chrome\Application\chrome.exe')
    )
    foreach ($exe in $kandidaten) {
        if ($exe -and (Test-Path $exe)) {
            Start-Process $exe -ArgumentList @("--app=$url", '--window-size=1056,760', "--user-data-dir=`"$profil`"", '--no-first-run', '--no-default-browser-check')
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
if ($args -notcontains '--kein-fenster') { Open-Fenster $Url }

# Verbindungen erst bearbeiten, wenn Daten da sind (Browser öffnen gern Verbindungen auf Vorrat)
$Wartend = New-Object System.Collections.ArrayList
try {
    while ($true) {
        while ($Listener.Pending()) { [void]$Wartend.Add(@{ c = $Listener.AcceptTcpClient(); t = Get-Date }) }
        foreach ($w in @($Wartend)) {
            if ($w.c.Available -gt 0) {
                [void]$Wartend.Remove($w)
                try { Handle-Client $w.c } catch { Write-Host "Fehler: $($_.Exception.Message)" } finally { try { $w.c.Close() } catch {} }
            } elseif (((Get-Date) - $w.t).TotalSeconds -gt 30) {
                [void]$Wartend.Remove($w); try { $w.c.Close() } catch {}
            }
        }
        $jetzt = Get-Date
        # Fenster zu: Abschiedsgruß oder kein Lebenszeichen mehr (die Seite meldet sich alle 15 s)
        if (($script:Bye -and ($jetzt - $script:Bye).TotalSeconds -gt 5) -or ($jetzt - $script:Letzte).TotalSeconds -gt 300) { break }
        Start-Sleep -Milliseconds 15
    }
} finally {
    $Listener.Stop()
    Remove-Item $TempDir -Recurse -Force -ErrorAction SilentlyContinue
}
