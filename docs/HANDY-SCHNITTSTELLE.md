# Schnittstelle Handy-App und Jellydroid am Fernseher

Fassung 1, ab JellydroidTV V1.28. Fernseher (TV) = Server, Handy = Client. Alles läuft im Heimnetz, ohne Cloud.

Umfang: Fernseher finden, koppeln, fernbedienen, Filme und Serien übergeben und zurückholen, Apps und Quellen
öffnen, einige Einstellungen. Musik, Home Assistant und Klingel gehören nicht dazu.

Beispiel-Client: `launcher/handy-test/client.mjs` (Node 22, ohne Pakete). Er deckt Koppeln, Sitzung und alle Befehle ab.

## 1. Finden

- mDNS/Bonjour: Dienst `_jellydroid._tcp`, Name = Anzeigename des Fernsehers.
- TXT: `id` (Kennung des Fernsehers, bleibt gleich), `api` (`1`), `ver` (z. B. `1.28`).
- Port: der Port aus der Anzeige, normalerweise 8975 (sonst 8976 oder 8977).
- Verbindung: `ws://<adresse>:<port>/v1` (WebSocket ohne TLS, der Inhalt ist selbst verschlüsselt, siehe unten).
- Der Fernseher hat keine feste Adresse. Gespeichert wird `id`, gesucht wird bei jedem Verbinden erst unter der
  letzten Adresse, dann über mDNS.
- iOS braucht `NSBonjourServices` = `_jellydroid._tcp`, `NSLocalNetworkUsageDescription` und
  `NSAppTransportSecurity › NSAllowsLocalNetworking`. Android braucht Klartext-Erlaubnis für `ws://` im Heimnetz.
- Nachrichten dürfen höchstens 256 KB groß sein (Richtung Fernseher). Vom Fernseher kommen bis 1 MB.

### QR-Code

Am Fernseher unter Launcher Konfiguration › Handy verbinden:

    jellydroid://pair?v=1&h=<IPv4>&p=<Port>&i=<TV-Kennung>&n=<Name>&s=<Geheimnis>

Werte sind URL-kodiert. `s` hat 22 Zeichen (base64url), gilt einmal und nur, solange die Seite offen ist.

## 2. Koppeln

Einmal je Handy. Das Handy hat eine eigene, dauerhaft gespeicherte Kennung `id` (8 bis 64 Zeichen `A-Z a-z 0-9 - _`, zufällig).
Solange gekoppelt wird, sind alle Nachrichten JSON als Text-Frame. Binärwerte sind Standard-Base64 mit `=`.

1. Handy → TV: `{"t":"pair","v":1,"id":"<Handy>","name":"iPhone von Lena","pk":"<65 Byte>","qr":true}`
   - `pk`: frischer P-256-Schlüssel, unkomprimiert (`04 || X || Y`)
   - `qr`: `true` mit QR-Code. Bei `false` zeigt der Fernseher einen sechsstelligen Code (`0-9 A-F`).
2. TV → Handy: `{"t":"pair","id":"<TV>","name":"Wohnzimmer","pk":"<65 Byte>"}`
3. Handy → TV: `{"t":"proof","mac":"<32 Byte>"}`
4. TV → Handy: `{"t":"paired","mac":"<32 Byte>"}` oder `{"t":"error","e":"wrong_code","left":4}`.
   Bei `wrong_code` mit `left` > 0 darf auf derselben Verbindung ein neues `proof` folgen.
5. Handy prüft die `mac` des Fernsehers, speichert TV-Kennung, Name und `K` im Schlüsselbund und trennt die Verbindung.

Rechnung (`||` = aneinanderhängen, Text immer UTF-8):

    Z        = ECDH P-256, X-Koordinate, 32 Byte
    okm      = HKDF-SHA256(ikm = Z, salt = SHA256(pkHandy || pkTV), info = "jellydroid-pair-v1", 64 Byte)
    Kmac     = okm[0..32]      K = okm[32..64]   (K ist der dauerhafte Geräteschlüssel)
    code     = Geheimnis `s` aus dem QR-Code, sonst der getippte Code in Großbuchstaben
    macHandy = HMAC-SHA256(Kmac, "phone|" || code || "|" || Handy-Kennung || "|" || TV-Kennung)
    macTV    = HMAC-SHA256(Kmac, "tv|"    || code || "|" || Handy-Kennung || "|" || TV-Kennung)

Fehler: `wrong_code` (`left` = Versuche übrig, nach 5 Fehlversuchen wird der Code ungültig), `closed` (Kopplung am
Fernseher abgebrochen oder abgelaufen, 3 Minuten), `busy` (ein anderes Handy koppelt gerade oder zu viele Versuche),
`off` (Handys sind am Fernseher ausgeschaltet), `bad_request`.

## 3. Sitzung

1. Handy → TV (Text): `{"t":"hello","v":1,"id":"<Handy>","n":"<16 Byte Zufall>"}`
2. TV → Handy (Text): `{"t":"hello","n":"<16 Byte Zufall>"}` oder `{"t":"error","e":"unknown_phone"}` bzw. `off`

       okm = HKDF-SHA256(ikm = K, salt = nHandy || nTV, info = "jellydroid-session-v1", 64 Byte)
       Schlüssel Handy → TV = okm[0..32]      Schlüssel TV → Handy = okm[32..64]

3. Ab hier nur noch Binär-Frames: `AES-256-GCM(Schlüssel der Richtung, JSON)`, Geheimtext mit 16 Byte Tag am Ende,
   ohne Zusatzdaten. Der Nonce wird nicht mitgeschickt: 4 Nullbytes + 64-Bit-Zähler (big endian). Jede Richtung zählt
   für sich ab 0, eins pro Nachricht. Passt eine Nachricht nicht, trennt der Empfänger.
4. Das Handy schickt innerhalb von 10 Sekunden die erste Anfrage, am besten `state`. Danach kommen auch Ereignisse.

`unknown_phone` ist nicht verschlüsselt. Die App soll daraufhin „Neu verbinden“ anbieten und den Schlüssel erst nach
einer neuen Kopplung ersetzen. Der Fernseher schickt alle 20 Sekunden ein WebSocket-Ping und trennt nach 60 Sekunden Stille.

## 4. Nachrichten

    Anfrage   {"id":7,"m":"vol","p":{"d":1}}
    Antwort   {"id":7,"ok":true,"r":{...}}        oder   {"id":7,"ok":false,"e":"keys_blocked"}
    Ereignis  {"ev":"state","d":{...}}

Fehlercodes: `unknown_method`, `bad_request`, `not_possible`, `keys_blocked`, `not_playing`, `not_found`,
`not_logged_in`, `failed`. Unbekannte Felder und Ereignisse ignoriert die App.

### `state` (ohne Parameter, auch als Ereignis)

Kommt als Ereignis bei jeder Änderung und während der Wiedergabe alle 5 Sekunden. Dazwischen zählt die App selbst weiter.

```json
{
  "tv": {"id":"…","name":"Wohnzimmer","ver":"1.28","api":1,"on":true,"keys":"own"},
  "front": "jellydroid",
  "vol": {"level":34,"mute":false},
  "player": {
    "itemId":"…","type":"Episode","title":"Serie","line":"S2 · F5 · Folgenname",
    "seriesId":"…","season":2,"episode":5,
    "pos":1311000,"dur":3000000,"playing":true,"loading":false,"error":null,
    "audio":1,"audios":[{"i":1,"label":"Deutsch · Dolby Digital+ 5.1"}],
    "sub":-1,"subs":[{"i":4,"label":"Deutsch"}],
    "quality":0,"qualities":["Original · 4K","1080p · 10 Mbit/s"],
    "prev":true,"next":true,"intro":false
  },
  "update": {"ver":"1.32","phase":"loading","pct":42,"error":null},
  "todo": 2
}
```

- `front`: `jellydroid` (Launcher), `player` (Jellydroid-Player) oder der Paketname der App im Vordergrund.
- `tv.keys`: `all` = Steuerkreuz geht überall (ab Android 13). `own` = sicher nur in Jellydroid; in anderen Apps
  versucht es der Fernseher und antwortet mit `keys_blocked`, wenn die App es nicht zulässt.
- `vol`: 0 bis 100. `null`, wenn der Fernseher keine Lautstärke meldet; `vol` mit `d` geht trotzdem.
- `player`: `null`, wenn der Jellydroid-Player nicht läuft. Zeiten in Millisekunden. `sub` = -1 heißt aus.
  `audio`/`sub` sind Jellyfin-Stream-Indizes, `quality` ist der Platz in `qualities`. `intro` = „Intro überspringen“ ist möglich.
- `update` (ab V1.31): `ver` = neuere Version, die der Fernseher beim Start oder auf Wunsch gefunden hat, sonst `null`.
  `phase`: `idle checking loading confirm installing`. Bei `confirm` wartet Android am Fernseher auf die Bestätigung
  (vor Android 12 immer). `error` ist fertiger Text.
- `todo` (ab V1.31): Zahl der Funktionen, die am Fernseher noch nicht eingerichtet sind.
- Bilder holt die App über `itemId` selbst von Jellyfin.

### Steuern

| `m` | `p` | Wirkung |
|---|---|---|
| `key` | `{"k":"up"}`, dazu `"long":true` | `up down left right ok back home menu`, `playpause play pause stop next prev`. `menu` öffnet die Sidebar |
| `text` | `{"t":"Suchtext","done":false}` | Schreibt in das fokussierte Eingabefeld, immer den ganzen Text. Ohne Feld öffnet sich in Jellydroid die Suche. `done` bestätigt |
| `vol` | `{"d":1}` oder `{"set":40}` | Lautstärke in Schritten oder fest (0 bis 100) |
| `mute` | `{"on":true}` | Stumm, ohne `on` umschalten |
| `power` | `{"on":false}` | Aus- oder einschalten |

Einschalten geht nur, solange der Fernseher im Standby noch im Netz ist. Sonst ist er nicht erreichbar.

### Wiedergabe

| `m` | `p` | Wirkung |
|---|---|---|
| `play` | `{"itemId":"…","pos":1311000,"audio":1,"sub":-1,"playing":true}` | Startet im Jellydroid-Player, egal was „Abspielen mit“ sagt. Nur `itemId` ist Pflicht. Serien-ID = nächste Folge, ohne `pos` an der gemerkten Stelle |
| `player` | `{"do":"toggle"}` | `toggle play pause stop next prev intro` |
| `player` | `{"do":"seek","v":90000}` / `{"do":"jump","v":-10000}` | Springen, absolut oder relativ |
| `player` | `{"do":"audio","v":1}` | ebenso `sub` und `quality` |
| `take` | keine | Zurückholen: beendet die Wiedergabe am Fernseher und antwortet mit `{"itemId","pos","audio","sub","playing"}` |

`play` antwortet, sobald der Player startet. Ob der Titel wirklich läuft, steht danach in `state.player`
(`loading`, `error`). Die Item-IDs gelten nur, wenn Handy und Fernseher denselben Jellyfin-Server nutzen: `accounts` vergleichen.

### Apps, Quellen, Einstellungen

| `m` | `p` | Antwort / Wirkung |
|---|---|---|
| `apps` | keine | `{"apps":[{"pkg","label","fav":true}]}`, Favoriten zuerst in ihrer Reihenfolge |
| `appimage` | `{"pkg":"…"}` | `{"png":"<Base64>","banner":true}`, Banner 320 × 180, sonst Symbol 128 × 128 |
| `launch` | `{"pkg":"…"}` | App öffnen |
| `sources` | keine | `{"sources":[{"id","label"}]}`, kann leer sein |
| `source` | `{"id":"…"}` | Quelle wählen, `"id":"menu"` öffnet das Quellen-Menü des Fernsehers |
| `config` | keine oder die zu ändernden Felder | `{"theme":"AUTO","player":"jellydroid","players":[{"id","label"}],"airplay":true}`. `theme`: `AUTO DARK LIGHT` |

### Updates und Einrichtung (ab V1.31)

| `m` | `p` | Antwort / Wirkung |
|---|---|---|
| `update` | `{"do":"install"}` | `info` (oder ohne `p`), `check` = suchen, `install` = laden und installieren. Antwort wie `state.update`, der Verlauf kommt als Ereignis |
| `setup` | keine | `{"features":[{"key","name","done":false,"fields":[…]}]}` |
| `setup` | `{"key":"airplay","field":"on","value":true}` | Wert setzen, Antwort wie ohne `p` |
| `setup` | `{"open":"tv"}` | Öffnet „Funktionen einrichten“ am Fernseher |
| `setup` | `{"open":"homeassistant"}` | Startet die Anmeldung bei Home Assistant und antwortet mit `{"url":"…"}`, die App öffnet sie im Browser |

Eine Adresse für das Update nimmt der Fernseher nicht an, er lädt nur aus `launcher/ausgabe` in diesem Repo und prüft
Größe, Prüfsumme und Paketname. Nach der Installation startet Jellydroid neu, die Verbindung ist kurz weg.
Die App sucht neue Versionen selbst auf GitHub und vergleicht mit `tv.ver`. Fernseher vor V1.31 kennen `update` nicht.

Felder in `fields` haben `id`, `label`, `type` und je nach `type` `value`:
`toggle` (an/aus), `choice` (dazu `options`: `[{"id","label"}]`), `text`, `login` (Home Assistant, siehe oben),
`tv` (geht nur am Fernseher). Nach jedem Setzen die Liste neu zeichnen, es können Felder dazukommen. Unbekannte Typen auslassen.

### Konten übernehmen

| `m` | `p` | Antwort / Wirkung |
|---|---|---|
| `accounts` | keine | `{"jellyfin":{"url","userId"},"seerr":{"url","cookie","userId"}}`, je `null`, wenn nicht angemeldet |
| `approve` | `{"code":"482913"}` | Bestätigt einen Quick-Connect-Code von Jellyfin |

Das Handy bekommt für Jellyfin eine eigene Anmeldung: Mit eigener `DeviceId` Quick Connect starten, den Code per
`approve` bestätigen lassen, danach wie üblich mit dem Secret anmelden. Das Token des Fernsehers wird nicht weitergegeben,
weil Jellyfin je Token nur ein Gerät führt. Bei Seerr ist `cookie` das fertige Cookie `connect.sid=…`.
Beide Geräte teilen sich diese Sitzung: Die App darf sich bei Seerr nicht abmelden (`/auth/logout`), sonst ist auch der Fernseher abgemeldet.

### Trennen

`unpair` (ohne Parameter) löscht das Handy am Fernseher, danach trennt der Fernseher. Wird ein Handy am Fernseher
entfernt, kommt vorher das Ereignis `{"ev":"unpaired"}`.

## 5. Prüfwerte

```
privHandy            0101010101010101010101010101010101010101010101010101010101010101
privTV               0202020202020202020202020202020202020202020202020202020202020202
pkHandy              046ff03b949241ce1dadd43519e6960e0a85b41a69a05c328103aa2bce1594ca163c4f753a55bf01dc53f6c0b0c7eee78b40c6ff7d25a96e2282b989cef71c144a
pkTV                 04550f471003f3df97c3df506ac797f6721fb1a1fb7b8f6f83d224498a65c88e24136093d7012e509a73715cbd0b00a3cc0ff4b5c01b3ffa196ab1fb327036b8e6
Z                    eb459a6b30d70eb4c0ddcd34ea96ed59e8f8d1843c22dd895ab603aa13d9a81d
Kmac                 d62a7556b09a7538b87f1685475e0f375bc574ae4f07536b6d34c32a15bd8590
K                    fa8660ad8637bfa834777c4011b2ccab6195ca3fbb97a86ad75ca97d03433786
code                 A1B2C3
idHandy              handy-0001
idTV                 tv-0001
macHandy             73e01fb4990778b15254ff4f419d2d4c876375ffdb22f4fb257fcc129633974a
macTV                2977cd56169d2e10ce777d35c2a118bd979965f822bc67fa279059154ba5b523
nHandy               03030303030303030303030303030303
nTV                  04040404040404040404040404040404
schluesselHandyTV    228138478980aa89dbcf9de4366768e935d523ca3ce78a215c5a0f9060c51de9
schluesselTVHandy    d2c46386f174047142aa41f21552ddd75711eab41301b835893425e2ed541392
klartext             {"id":1,"m":"state"}
frameHandyTV0        c2a2f3cd3472fda61c18e0946ad56db5fec9d669dd616f3248f6ce448c6dbe2fa9e0899e
frameHandyTV1        c95956ce422902ce7708d47e877680939ae34b17ea5ef396a4cd724509a728fa24186306
```
