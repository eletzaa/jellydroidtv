# Interface between the phone app and Jellydroid on the TV

Version 1, since JellydroidTV V1.28. TV = server, phone = client. Everything runs on the home network, without a cloud.

Scope: find the TV, pair, remote control, hand over movies and shows and take them back, open apps and sources,
some settings. Music, Home Assistant and the doorbell are not part of it.

Example client: `launcher/phone-test/client.mjs` (Node 22, no packages). It covers pairing, the session and all commands.

## 1. Discovery

- mDNS/Bonjour: service `_jellydroid._tcp`, name = display name of the TV.
- TXT: `id` (identifier of the TV, never changes), `api` (`1`), `ver` (e.g. `1.28`).
- Port: the port from the announcement, normally 8975 (otherwise 8976 or 8977).
- Connection: `ws://<address>:<port>/v1` (WebSocket without TLS, the content itself is encrypted, see below).
- The TV has no fixed address. Store `id`, and on every connect try the last address first, then mDNS.
- iOS needs `NSBonjourServices` = `_jellydroid._tcp`, `NSLocalNetworkUsageDescription` and
  `NSAppTransportSecurity › NSAllowsLocalNetworking`. Android needs cleartext permission for `ws://` on the home network.
- Messages to the TV may be at most 256 KB. The TV sends up to 1 MB.

### QR code

On the TV under Launcher Konfiguration › Handy verbinden:

    jellydroid://pair?v=1&h=<IPv4>&p=<port>&i=<TV id>&n=<name>&s=<secret>

Values are URL-encoded. `s` has 22 characters (base64url), is valid once and only while the page is open.

## 2. Pairing

Once per phone. The phone has its own permanently stored identifier `id` (8 to 64 characters `A-Z a-z 0-9 - _`, random).
While pairing, all messages are JSON in text frames. Binary values are standard Base64 with `=`.

1. Phone → TV: `{"t":"pair","v":1,"id":"<phone>","name":"iPhone von Lena","pk":"<65 bytes>","qr":true}`
   - `pk`: fresh P-256 key, uncompressed (`04 || X || Y`)
   - `qr`: `true` with a QR code. With `false` the TV shows a six-character code (`0-9 A-F`).
2. TV → phone: `{"t":"pair","id":"<TV>","name":"Wohnzimmer","pk":"<65 bytes>"}`
3. Phone → TV: `{"t":"proof","mac":"<32 bytes>"}`
4. TV → phone: `{"t":"paired","mac":"<32 bytes>"}` or `{"t":"error","e":"wrong_code","left":4}`.
   After `wrong_code` with `left` > 0 a new `proof` may follow on the same connection.
5. The phone verifies the TV's `mac`, stores the TV id, name and `K` in the keychain and closes the connection.

Calculation (`||` = concatenation, text is always UTF-8):

    Z        = ECDH P-256, X coordinate, 32 bytes
    okm      = HKDF-SHA256(ikm = Z, salt = SHA256(pkPhone || pkTV), info = "jellydroid-pair-v1", 64 bytes)
    Kmac     = okm[0..32]      K = okm[32..64]   (K is the permanent device key)
    code     = secret `s` from the QR code, otherwise the typed code in upper case
    macPhone = HMAC-SHA256(Kmac, "phone|" || code || "|" || phone id || "|" || TV id)
    macTV    = HMAC-SHA256(Kmac, "tv|"    || code || "|" || phone id || "|" || TV id)

Errors: `wrong_code` (`left` = attempts left, after 5 failed attempts the code becomes invalid), `closed` (pairing cancelled
on the TV or expired, 3 minutes), `busy` (another phone is pairing right now or too many attempts),
`off` (phones are turned off on the TV), `bad_request`.

## 3. Session

1. Phone → TV (text): `{"t":"hello","v":1,"id":"<phone>","n":"<16 random bytes>"}`
2. TV → phone (text): `{"t":"hello","n":"<16 random bytes>"}` or `{"t":"error","e":"unknown_phone"}` or `off`

       okm = HKDF-SHA256(ikm = K, salt = nPhone || nTV, info = "jellydroid-session-v1", 64 bytes)
       key phone → TV = okm[0..32]      key TV → phone = okm[32..64]

3. From here on only binary frames: `AES-256-GCM(key of the direction, JSON)`, ciphertext with the 16-byte tag at the end,
   no additional data. The nonce is not sent: 4 zero bytes + 64-bit counter (big endian). Each direction counts
   on its own from 0, one per message. If a message does not match, the receiver disconnects.
4. The phone sends the first request within 10 seconds, preferably `state`. After that events arrive too.

`unknown_phone` is not encrypted. The app should then offer to reconnect and only replace the key after a new
pairing. The TV sends a WebSocket ping every 20 seconds and disconnects after 60 seconds of silence.

## 4. Messages

    Request   {"id":7,"m":"vol","p":{"d":1}}
    Response  {"id":7,"ok":true,"r":{...}}        or   {"id":7,"ok":false,"e":"keys_blocked"}
    Event     {"ev":"state","d":{...}}

Error codes: `unknown_method`, `bad_request`, `not_possible`, `keys_blocked`, `not_playing`, `not_found`,
`not_logged_in`, `failed`. The app ignores unknown fields and events.

### `state` (no parameters, also as an event)

Sent as an event on every change and every 5 seconds during playback. In between the app keeps counting itself.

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

- `front`: `jellydroid` (launcher), `player` (Jellydroid player) or the package name of the app in the foreground.
- `tv.keys`: `all` = the D-pad works everywhere (Android 13 and later). `own` = only guaranteed in Jellydroid; in other apps
  the TV tries and answers with `keys_blocked` if the app does not allow it.
- `vol`: 0 to 100. `null` if the TV does not report a volume; `vol` with `d` still works. From V1.33 this is the volume of the receiver while it is on the TV input.
- `player`: `null` if the Jellydroid player is not running. Times in milliseconds. `sub` = -1 means off.
  `audio`/`sub` are Jellyfin stream indices, `quality` is the position in `qualities`. `intro` = the intro can be skipped.
- `update` (since V1.31): `ver` = newer version the TV found at startup or on request, otherwise `null`.
  `phase`: `idle checking loading confirm installing`. With `confirm` Android waits for the confirmation on the TV
  (always before Android 12). `error` is ready-made text.
- `todo` (since V1.31): number of features that are not set up on the TV yet.
- The app fetches images from Jellyfin itself via `itemId`.

### Control

| `m` | `p` | Effect |
|---|---|---|
| `key` | `{"k":"up"}`, optionally `"long":true` | `up down left right ok back home menu`, `playpause play pause stop next prev`. `menu` opens the sidebar |
| `text` | `{"t":"search text","done":false}` | Writes into the focused input field, always the whole text. Without a field the search opens in Jellydroid. `done` confirms |
| `vol` | `{"d":1}` or `{"set":40}` | Volume in steps or fixed (0 to 100) |
| `mute` | `{"on":true}` | Mute, toggles without `on` |
| `power` | `{"on":false}` | Turn off or on |

Turning on only works while the TV is still on the network in standby. Otherwise it cannot be reached.

### Playback

| `m` | `p` | Effect |
|---|---|---|
| `play` | `{"itemId":"…","pos":1311000,"audio":1,"sub":-1,"playing":true}` | Starts in the Jellydroid player, whatever player is configured. Only `itemId` is required. Series id = next episode, without `pos` at the remembered position |
| `player` | `{"do":"toggle"}` | `toggle play pause stop next prev intro` |
| `player` | `{"do":"seek","v":90000}` / `{"do":"jump","v":-10000}` | Seek, absolute or relative |
| `player` | `{"do":"audio","v":1}` | likewise `sub` and `quality` |
| `take` | none | Take back: ends playback on the TV and answers with `{"itemId","pos","audio","sub","playing"}` |

`play` answers as soon as the player starts. Whether the title is really playing is shown in `state.player` afterwards
(`loading`, `error`). The item ids are only valid if phone and TV use the same Jellyfin server: compare `accounts`.

### Apps, sources, settings

| `m` | `p` | Response / effect |
|---|---|---|
| `apps` | none | `{"apps":[{"pkg","label","fav":true}]}`, favorites first in their order |
| `appimage` | `{"pkg":"…"}` | `{"png":"<Base64>","banner":true}`, banner 320 × 180, otherwise icon 128 × 128 |
| `launch` | `{"pkg":"…"}` | Open the app |
| `sources` | none | `{"sources":[{"id","label"}]}`, may be empty |
| `source` | `{"id":"…"}` | Select a source, `"id":"menu"` opens the TV's source menu |
| `config` | none or the fields to change | `{"theme":"AUTO","player":"jellydroid","players":[{"id","label"}],"airplay":true}`. `theme`: `AUTO DARK LIGHT` |

### Updates and setup (since V1.31)

| `m` | `p` | Response / effect |
|---|---|---|
| `update` | `{"do":"install"}` | `info` (or without `p`), `check` = search, `install` = download and install. Response like `state.update`, progress arrives as events |
| `setup` | none | `{"features":[{"key","name","done":false,"fields":[…]}]}` |
| `setup` | `{"key":"airplay","field":"on","value":true}` | Set a value, response as without `p` |
| `setup` | `{"open":"tv"}` | Opens the feature setup on the TV |
| `setup` | `{"open":"homeassistant"}` | Starts the Home Assistant sign-in and answers with `{"url":"…"}`, the app opens it in the browser |

The TV does not accept an address for the update, it only downloads from `launcher/ausgabe` in this repo and checks
size, checksum and package name. After the installation Jellydroid restarts and the connection is gone for a moment.
The app looks for new versions on GitHub itself and compares them with `tv.ver`. TVs before V1.31 do not know `update`.

Fields in `fields` have `id`, `label`, `type` and, depending on `type`, `value`:
`toggle` (on/off), `choice` (plus `options`: `[{"id","label"}]`), `text`, `login` (Home Assistant, see above),
`tv` (only possible on the TV). Redraw the list after setting a value, fields may be added. Skip unknown types.

### Taking over accounts

| `m` | `p` | Response / effect |
|---|---|---|
| `accounts` | none | `{"jellyfin":{"url","userId"},"seerr":{"url","cookie","userId"}}`, each `null` if not signed in |
| `approve` | `{"code":"482913"}` | Approves a Jellyfin Quick Connect code |

The phone gets its own Jellyfin sign-in: start Quick Connect with its own `DeviceId`, have the code approved via
`approve`, then sign in with the secret as usual. The TV's token is not handed out, because Jellyfin keeps only one
device per token. For Seerr `cookie` is the complete cookie `connect.sid=…`.
Both devices share this session: the app must not sign out of Seerr (`/auth/logout`), otherwise the TV is signed out too.

### Disconnecting

`unpair` (no parameters) deletes the phone on the TV, then the TV disconnects. If a phone is removed on the TV,
the event `{"ev":"unpaired"}` is sent first.

## 5. Test vectors

```
privPhone            0101010101010101010101010101010101010101010101010101010101010101
privTV               0202020202020202020202020202020202020202020202020202020202020202
pkPhone              046ff03b949241ce1dadd43519e6960e0a85b41a69a05c328103aa2bce1594ca163c4f753a55bf01dc53f6c0b0c7eee78b40c6ff7d25a96e2282b989cef71c144a
pkTV                 04550f471003f3df97c3df506ac797f6721fb1a1fb7b8f6f83d224498a65c88e24136093d7012e509a73715cbd0b00a3cc0ff4b5c01b3ffa196ab1fb327036b8e6
Z                    eb459a6b30d70eb4c0ddcd34ea96ed59e8f8d1843c22dd895ab603aa13d9a81d
Kmac                 d62a7556b09a7538b87f1685475e0f375bc574ae4f07536b6d34c32a15bd8590
K                    fa8660ad8637bfa834777c4011b2ccab6195ca3fbb97a86ad75ca97d03433786
code                 A1B2C3
idPhone              handy-0001
idTV                 tv-0001
macPhone             73e01fb4990778b15254ff4f419d2d4c876375ffdb22f4fb257fcc129633974a
macTV                2977cd56169d2e10ce777d35c2a118bd979965f822bc67fa279059154ba5b523
nPhone               03030303030303030303030303030303
nTV                  04040404040404040404040404040404
keyPhoneTV           228138478980aa89dbcf9de4366768e935d523ca3ce78a215c5a0f9060c51de9
keyTVPhone           d2c46386f174047142aa41f21552ddd75711eab41301b835893425e2ed541392
plaintext            {"id":1,"m":"state"}
framePhoneTV0        c2a2f3cd3472fda61c18e0946ad56db5fec9d669dd616f3248f6ce448c6dbe2fa9e0899e
framePhoneTV1        c95956ce422902ce7708d47e877680939ae34b17ea5ef396a4cd724509a728fa24186306
```
