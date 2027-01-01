# Interface installer → launcher (setup.json, version 1)

The installer writes a JSON file to `/sdcard/Android/data/de.jellydroid.launcher/files/setup.json` via adb, stops the
launcher (`am force-stop de.jellydroid.launcher`) and starts it again (`am start -n de.jellydroid.launcher/.MainActivity`).
The launcher reads the file once at startup (`SetupImport.run(this)`), writes the values into its SharedPreferences
and deletes the file.

All fields are optional. If a field is missing, the previous value stays.

File names, keys and values on the TV are fixed, including the German ones (`installer-stand.txt`, `setup-ergebnis.txt`,
`schrift-neu`, `eigene`): launchers that are already installed read and write them.

```json
{
  "version": 1,
  "config": {
    "jellyfin_url": "https://jellyfin.example.org",
    "seerr_url": "https://jellyfin.example.org/requests",
    "theme": "DARK",                      // DARK | LIGHT | AUTO
    "jellyfin_app": "jellydroid",         // "jellydroid" = built-in player (default) or the package of an app (Plezy, Jellyfin)
    "place": 0,                           // index in Places.all (for AUTO)
    "services_used": ["netflix", "disney"],
    "services_rows": ["netflix"],
    "airplay_enabled": true,              // AirPlay on/off (since V1.2, videos since V1.30)
    "tv_name": "Wohnzimmer",              // since V1.29: name of the TV for AirPlay and the Jellydroid app (at most 40 characters, previously airplay_name)
    "sidebar_key": 176,                   // key code that opens the sidebar (since V1.3, otherwise Menu/Settings)
    "font": "eigene",                     // since V1.9: "standard" = Inter, "eigene" = custom, files from files/schrift-neu/
    "sidebar_tiles": "ha:2x2,src:2x2,net:1x2,audio:1x2,air:2x2"  // since V1.20: tiles of the sidebar
  },
  "favorites": ["com.edde746.plezy", "com.netflix.ninja"],
  "jellyfin": { "device_id": "jellydroid-…", "token": "…", "user_id": "…", "server_id": "…" },
  "seerr":    { "cookie": "connect.sid=…", "user_id": 3 },
  "homeassistant": {                      // since V1.3
    "url": "http://…:8123",
    "client_id": "http://127.0.0.1:18234/", "refresh_token": "…",   // after signing in in the browser
    "token": "…",                                                    // OR a long-lived token
    "media_player": "media_player.fernseher",  // its area determines the sidebar's room
    "doorbell_popup": true,
    "doorbell_event": "event.haustuer_ding",   // doorbell event (e.g. Ring Intercom)
    "door_button": "button.haustuer_oeffnen",   // door opener: button.* (press) or lock.* (unlock)
    "default_room": "wohnzimmer",              // since V1.8: default room (area_id), empty = last selected
    "ma_use": true,                            // since V1.23: music player in Jellydroid (off by default)
    "receiver": "media_player.receiver",       // media player of the receiver, for the music player and on/off
    "receiver_auto": true,                     // since V1.27: turn the receiver on and off with the TV
    "receiver_power": "",                      // since V1.27: manually chosen media player with on/off, empty = automatic
    "receiver_source": "TV Audio"              // since V1.27: the TV's input on the receiver
  }
}
```

- `jellyfin`: result of Quick Connect, which the installer performs on the PC. Because the token is bound to the
  DeviceId, the installer creates the DeviceId itself and passes it along.
- `seerr`: the installer signs in on the PC (`POST {seerr_url}/api/v1/auth/jellyfin` or `/auth/local`)
  and only passes the session cookie. The password never reaches the TV.
- Keys for `services_*` match `Services.all[].key`.
- AirPlay: so that the receiver may open full screen from the background, the installer runs
  `appops set de.jellydroid.launcher SYSTEM_ALERT_WINDOW allow` after the installation.

- `homeassistant`: the installer signs in like an app (the browser opens the HA sign-in, response to
  `http://127.0.0.1:<port>/cb` of the installer) and passes `client_id` and `refresh_token`; the launcher uses them to get
  new access tokens itself. Alternatively it passes a long-lived token. Without a sign-in only the selections are
  applied, and signing in happens on the TV via QR code. The address is only in this file, which the
  launcher deletes after reading. For the Wi-Fi name the sidebar needs `pm grant de.jellydroid.launcher android.permission.ACCESS_FINE_LOCATION`.

- Media player matching (since V1.27, `home/PlayerMatch.kt` and `ui/app.js`, same rules): Music Assistant
  via the player id (`unique_id`), on/off via the same device identifier or serial number in the Home Assistant registry.
  If the receiver can turn itself on and off and select the input, it is used itself.

- `installer-stand.txt` (same folder, one line `funktionen=airplay sidebar homeassistant`): written by the
  installer so that it knows at the next update which features are already set up. Since V1.31
  the launcher reads it and adds or removes features that were set up on the TV or in the Jellydroid app
  (`update/Features.kt`). If it is missing, the launcher does not create it. During an update the installer sends a
  setup.json that only contains the fields of the newly set up features.

- `setup-ergebnis.txt` (since V1.4, same folder): written by the launcher after reading setup.json, content
  `ok` or `fehler: <message>`. The installer reads and deletes it and reports errors in the log.
- `config.sidebar_key`: Android key code of the sidebar key (-1 = default: Menu/Settings). The installer learns
  it by reading `logcat -s JellydroidHome` ("Key code=<n> (KEYCODE_…) action=1" from HomeButtonService, up to V1.32 "Taste code=…").
- `config.sidebar_tiles` (since V1.20): tiles of the sidebar in their order, each `id:size`, separated by commas.
  Tiles: `ha` (Home Assistant), `src` (source), `net` (Wi-Fi), `audio` (audio output), `air` (AirPlay).
  Size as rows x columns in a grid of 4 columns: `1x2`, `2x2`, `2x4` or `off` (hidden). The launcher ignores unknown
  tiles and appends missing ones with the default size.
- `config.font` (since V1.9): with `"eigene"` the installer first pushes the TTF/OTF files of a font family
  to `files/schrift-neu/` (file names only `A-Za-z0-9._-`). The launcher copies them to `filesDir/schrift/`,
  reads the weight of each file from its OS/2 table (italics are skipped) and uses them everywhere.
  If no file is readable, Inter stays and `setup-ergebnis.txt` reports an error. `"standard"` deletes a custom
  font again. The launcher only ships Inter (SIL Open Font License); fonts such as Aptos or SF Pro must not
  be redistributed, everyone downloads those themselves.

`SetupImport.kt` in this folder is a copy of `launcher/app/src/main/java/de/jellydroid/launcher/data/SetupImport.kt`.

## Pairing the Jellydroid app (since V1.29)

    adb shell am broadcast -n de.jellydroid.launcher/.phone.PairReceiver --es do <info|open|close>

Only adb can call this (permission `android.permission.DUMP`). The response is in the output as `data="…"`:
Base64 of JSON.

```json
{ "name": "Wohnzimmer", "phones": [{"id":"…","name":"iPhone von Lena"}],
  "link": "jellydroid://pair?…", "code": "A1B2C3", "qr": ["1111111010…", "…"] }
```

- `info`: name and connected phones.
- `open`: additionally the content of the QR code (`link`), the same as rows of 0 and 1 (`qr`) and the code to type. Both
  are valid while the installer asks at least every 30 seconds, and change after every paired phone. Without a network
  the response is `"error": "network"`. If connections to phones are turned off on the TV, they are only turned on for this
  time and only stay on if a phone was paired.
- `close`: codes expire immediately (unless the phone pairing page is open on the TV).
