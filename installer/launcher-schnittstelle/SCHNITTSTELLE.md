# Schnittstelle Installer → Launcher (setup.json, Version 1)

Der Installer schreibt per adb eine JSON-Datei nach
`/sdcard/Android/data/de.jellydroid.launcher/files/setup.json`, beendet den Launcher
(`am force-stop de.jellydroid.launcher`) und startet ihn neu (`am start -n de.jellydroid.launcher/.MainActivity`).
Der Launcher liest die Datei einmal beim Start (`SetupImport.run(this)` in `MainActivity.onCreate`
vor `setContent`), schreibt die Werte in seine SharedPreferences und löscht die Datei.

Alle Felder sind optional. Fehlt ein Feld, bleibt der bisherige Wert.

```json
{
  "version": 1,
  "config": {
    "jellyfin_url": "https://jellyfin.example.org",
    "seerr_url": "https://jellyfin.example.org/requests",
    "theme": "DARK",                      // DARK | LIGHT | AUTO
    "jellyfin_app": "jellydroid",         // "jellydroid" = eigener Player (Standard) oder Paket einer App (Plezy, Jellyfin)
    "place": 0,                           // Index in Places.all (für AUTO)
    "services_used": ["netflix", "disney"],
    "services_rows": ["netflix"],
    "airplay_enabled": true,              // AirPlay an/aus (ab V1.2, Videos ab V1.30)
    "tv_name": "Wohnzimmer",              // ab V1.29: Name des Fernsehers für AirPlay und Jellydroid App (höchstens 40 Zeichen, vorher airplay_name)
    "sidebar_key": 176,                   // Tastencode, der die Sidebar öffnet (ab V1.3, sonst Menu/Settings)
    "font": "eigene",                     // ab V1.9: "standard" = Inter, "eigene" = Dateien aus files/schrift-neu/
    "sidebar_tiles": "ha:2x2,src:2x2,net:1x2,audio:1x2,air:2x2"  // ab V1.20: Kacheln der Sidebar
  },
  "favorites": ["com.edde746.plezy", "com.netflix.ninja"],
  "jellyfin": { "device_id": "jellydroid-…", "token": "…", "user_id": "…", "server_id": "…" },
  "seerr":    { "cookie": "connect.sid=…", "user_id": 3 },
  "homeassistant": {                      // ab V1.3
    "url": "http://…:8123",
    "client_id": "http://127.0.0.1:18234/", "refresh_token": "…",   // nach Anmeldung im Browser
    "token": "…",                                                    // ODER langlebiger Token
    "media_player": "media_player.fernseher",  // sein Bereich bestimmt den Raum der Sidebar
    "doorbell_popup": true,
    "doorbell_event": "event.haustuer_ding",   // Klingel-Ereignis (z. B. Ring Intercom)
    "door_button": "button.haustuer_oeffnen",   // Türöffner: button.* (press) oder lock.* (unlock)
    "default_room": "wohnzimmer",              // ab V1.8: Standardraum (area_id), leer = zuletzt gewählter
    "ma_use": true,                            // ab V1.23: Musikplayer in Jellydroid (Standard aus)
    "receiver": "media_player.receiver",       // Media Player des Receivers, für Musikplayer und Ein/Aus
    "receiver_auto": true,                     // ab V1.27: Receiver mit dem Fernseher ein- und ausschalten
    "receiver_power": "",                      // ab V1.27: von Hand gewählter Media Player mit Ein/Aus, leer = automatisch
    "receiver_source": "TV Audio"              // ab V1.27: Eingang des Fernsehers am Receiver
  }
}
```

- `jellyfin`: Ergebnis von Quick Connect, das der Installer am PC durchführt. Weil der Token an die
  DeviceId gebunden ist, erzeugt der Installer die DeviceId selbst und übergibt sie mit.
- `seerr`: Der Installer meldet sich am PC an (`POST {seerr_url}/api/v1/auth/jellyfin` oder `/auth/local`)
  und übergibt nur das Sitzungs-Cookie. Das Passwort kommt nie auf den Fernseher.
- Schlüssel für `services_*` entsprechen `Services.all[].key`.
- AirPlay: Damit der Empfänger das Vollbild auch aus dem Hintergrund öffnen darf, setzt der Installer nach
  der Installation `appops set de.jellydroid.launcher SYSTEM_ALERT_WINDOW allow`.

- `homeassistant`: Der Installer meldet sich wie eine App an (Browser öffnet die HA-Anmeldung, Antwort an
  `http://127.0.0.1:<Port>/cb` des Installers), übergeben werden `client_id` und `refresh_token`; der Launcher holt sich damit
  selbst neue Zugriffstokens. Alternativ übergibt er einen langlebigen Token. Ohne Anmeldung werden nur die Auswahlen
  übernommen, angemeldet wird dann am Fernseher per QR-Code. Die Adresse steht nur in dieser Datei, die der
  Launcher nach dem Lesen löscht. Die Sidebar braucht für den WLAN-Namen `pm grant de.jellydroid.launcher android.permission.ACCESS_FINE_LOCATION`.

- Zuordnung der Media Player (ab V1.27, `home/PlayerMatch.kt` und `oberflaeche/app.js`, gleiche Regeln): Music Assistant
  über die Player-ID (`unique_id`), Ein/Aus über dieselbe Geräte-Kennung oder Seriennummer im Register von Home Assistant.
  Kann der Receiver selbst ein- und ausschalten und den Eingang wählen, gilt er selbst.

- `installer-stand.txt` (gleicher Ordner, eine Zeile `funktionen=airplay sidebar homeassistant`): schreibt der
  Installer, damit er beim nächsten Update weiß, welche Funktionen schon eingerichtet sind. Ab V1.31
  liest der Launcher sie und trägt Funktionen ein oder aus, die am Fernseher oder in der Jellydroid App eingerichtet
  wurden (`update/Features.kt`). Fehlt sie, legt er sie nicht an. Beim Update schickt der Installer eine setup.json, die nur die
  Felder der neu eingerichteten Funktionen enthält.

- `setup-ergebnis.txt` (ab V1.4, gleicher Ordner): schreibt der Launcher nach dem Lesen von setup.json, Inhalt
  `ok` oder `fehler: <Meldung>`. Der Installer liest und löscht sie und meldet Fehler im Protokoll.
- `config.sidebar_key`: Android-Tastencode der Sidebar-Taste (-1 = Standard: Menü/Einstellungen). Der Installer lernt
  ihn an, indem er `logcat -s JellydroidHome` mitliest („Taste code=<n> (KEYCODE_…) action=1“ aus HomeButtonService).
- `config.sidebar_tiles` (ab V1.20): Kacheln der Sidebar in ihrer Reihenfolge, je `id:größe`, durch Komma getrennt.
  Kacheln: `ha` (Home Assistant), `src` (Quelle), `net` (WLAN), `audio` (Audioausgang), `air` (AirPlay).
  Größe als Reihen x Spalten im 4-Spalten-Raster: `1x2`, `2x2`, `2x4` oder `off` (ausgeblendet). Unbekannte Kacheln
  ignoriert der Launcher, fehlende hängt er mit Standardgröße hinten an.
- `config.font` (ab V1.9): Bei `"eigene"` schiebt der Installer vorher die TTF/OTF-Dateien einer Schriftfamilie
  nach `files/schrift-neu/` (Dateinamen nur `A-Za-z0-9._-`). Der Launcher kopiert sie nach `filesDir/schrift/`,
  liest die Stärke jeder Datei aus ihrer OS/2-Tabelle (kursive Schnitte werden übersprungen) und nutzt sie überall.
  Ist keine Datei lesbar, bleibt Inter und `setup-ergebnis.txt` meldet einen Fehler. `"standard"` löscht eine eigene
  Schrift wieder. Der Launcher bringt nur Inter (SIL Open Font License) mit; Schriften wie Aptos oder SF Pro dürfen
  nicht weitergegeben werden, die lädt jeder selbst herunter.

Einbau im Launcher: `SetupImport.kt` nach `app/src/main/java/de/jellydroid/launcher/data/` kopieren und in
`MainActivity.onCreate` direkt nach `super.onCreate(...)` `SetupImport.run(this)` aufrufen.

## Jellydroid App koppeln (ab V1.29)

    adb shell am broadcast -n de.jellydroid.launcher/.phone.PairReceiver --es do <info|open|close>

Aufrufen kann das nur adb (Berechtigung `android.permission.DUMP`). Die Antwort steht in der Ausgabe als `data="…"`:
Base64 von JSON.

```json
{ "name": "Wohnzimmer", "phones": [{"id":"…","name":"iPhone von Lena"}],
  "link": "jellydroid://pair?…", "code": "A1B2C3", "qr": ["1111111010…", "…"] }
```

- `info`: Name und verbundene Handys.
- `open`: dazu Inhalt des QR-Codes (`link`), derselbe als Zeilen aus 0 und 1 (`qr`) und der Code zum Eintippen. Beides
  gilt, solange der Installer mindestens alle 30 Sekunden fragt, und ändert sich nach jedem gekoppelten Handy. Ohne Netz
  kommt `"error": "network"`. Ist die Verbindung mit Handys am Fernseher ausgeschaltet, geht sie nur für diese Zeit an
  und bleibt erst an, wenn ein Handy gekoppelt wurde.
- `close`: Codes verfallen sofort (außer die Seite „Handy verbinden“ ist am Fernseher offen).
