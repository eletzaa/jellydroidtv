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
    "airplay_enabled": true,              // AirPlay-Bildschirmsynchronisierung an/aus (ab V1.2)
    "airplay_name": "Jellydroid",         // Name, unter dem der Fernseher auf dem iPhone erscheint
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
    "receiver_use": true,                      // ab V1.22: Receiver mit dem Fernseher schalten (Standard aus)
    "receiver": "media_player.receiver",       // Receiver; Rückfall für den Musikplayer (direkt am Receiver, ohne Spulen/Qualität)
    "receiver_on": true,                       // mit dem Fernseher einschalten
    "receiver_source": "TV Audio",             // Eingang beim Einschalten (aus source_list)
    "receiver_off": true,                      // mit dem Fernseher ausschalten, nur wenn noch auf diesem Eingang
    "ma_use": true,                            // ab V1.23: Musikplayer in Jellydroid (Standard aus)
    "ma_player": "media_player.receiver_ma"    // Music-Assistant-Player (Attribut mass_player_type)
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

- `installer-stand.txt` (gleicher Ordner, eine Zeile `funktionen=airplay sidebar homeassistant`): schreibt der
  Installer, damit er beim nächsten Update weiß, welche Funktionen schon eingerichtet sind. Der Launcher muss
  sie nicht lesen und darf sie nicht löschen. Beim Update schickt der Installer eine setup.json, die nur die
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
