# Code map Jellydroid (launcher/)

Package `de.jellydroid.launcher`, Kotlin + Compose for TV. As of V1.33.

Language: code, comments, file names and log texts are English, only texts the user sees are German.
These German names stay because installed launchers, the phone app or stored settings use them: `ausgabe/archiv` (APKs on GitHub),
`installer/daten/funktionen.tsv` (identical copy of `installer/data/features.tsv`, a real file because raw.githubusercontent.com does not follow links; a unit test compares both), `installer-stand.txt`, `setup-ergebnis.txt`, `schrift-neu/`, `schrift/`, feature and preference keys.

## Startup and system services (app/src/main/java/de/jellydroid/launcher/)
- `JellydroidApp.kt`: Application, runs SetupImport (main process only), starts HA and AirPlay
- `MainActivity.kt`: home activity, calls `LauncherApp()`, extra `open=config` or `open=setup`
- `HomeButtonService.kt`: accessibility service for the home key, sidebar key and sidebar overlay
- `ServiceKeeper.kt`, `BootReceiver.kt`: self-healing of the accessibility service after a restart. `HomeButtonService` also replaces the Google launcher (Android TV `tvlauncher`, Google TV `launcherx`) right after booting

## User interface (ui/)
- `LauncherApp.kt`: root. Tabs home/discover/apps, background, light/dark (`Pal.light`), creates JellyfinState/SeerrState/LauncherConfig
- `Screens.kt`: home (favorites) and apps. `Tiles.kt`: app tiles. `AppMenu.kt`: long-press menu
- `Discover.kt`: discover, hero banner, media rows, **DetailDialog** (tech labels, marks), StartHero, ContinueWatchingRow
- `ConfigScreen.kt`: `ConfigDialog`, launcher configuration with sub-pages (Jellyfin, Seerr, AirPlay, HA including receiver, `PhonePage` = connect a phone). The player uses the rows `NavRow`/`StepperRow`/`ToggleRow` too
- `UpdateUi.kt` (V1.31): notice at startup (`UpdateDialog`), sub-pages for updates and feature setup
- `Dropdown.kt` (V1.22): dropdowns like the room selection (`DropdownRow`, `DropdownList`, `Dropdowns.open`), `revealAbove` (section title visible when scrolling up)
- `TopBar.kt`: top bar (tab capsule, system capsule), magnifier and expand animation of the search
- `Search.kt`: search (`SearchState`, Seerr search with a delay, dropdown with 3 matches, popup with all matches and filters)
- `Components.kt`: shared components (text button `PillButton` with an icon in a circle, icon button `IconButton`/`CloseButton`, choice chip `SelectChip`, `StepperValue`, input field `inputFrame`)
- `Palette.kt`: light/dark colors. `Theme.kt`: text styles (`DisplayFont`/`TextFont`), `appleSpring()`. `AppFonts.kt`: Inter or a custom font from `filesDir/schrift/` (from the installer, `config.font`)
- `Icons.kt`: drawn icons. `Avatar.kt` (shows the profile picture from `jellyfin/ProfileImage.kt`, checks for a new one every minute), `LongPress.kt` (`okKey`)

## Background and bar (glass/)
- `GlassModifier.kt`: `Modifier.glass()`, matte capsule of the top bar (deliberately not Liquid Glass)
- `Backdrop.kt`: `paintGlow`/`paintGlowLight`, default background dark/light

## Sidebar (sidebar/)
- `Sidebar.kt`: frame and the views settings, Wi-Fi, Home Assistant including room selection, scenes, lights, heating, QR sign-in. Colors in `object S` (follow `Pal.light`), shared components (`Pressable`, `BackHeader` …)
- `SidebarMain.kt` (V1.20): main view with the tile grid (4 columns, dense packing, `TileGrid`), edit mode (`EditState`: X, size handle, move, add tile), text button `SidePill`, audio output view
- `Overlay.kt`: overlay window + `SidebarController`. `Doorbell.kt`: doorbell popup (focus starts on close), `DefaultSidebarActions`

## Home Assistant (home/)
- `HomeAssistant.kt`: WebSocket singleton, states, rooms (`rooms`, `selectRoom`), `iconOf`, service calls
- `HaPrefs.kt`: prefs "ha" (address, token, media_player, room, default_room, doorbell, receiver since V1.22)
- `PlayerMatch.kt` (V1.27): matches media players of the same device via player id, device identifier and serial number (Music Assistant, on/off), remembers fixed identifiers
- `ReceiverPower.kt` (V1.27): receiver on with the TV (screen on/restart, select the input, music that is playing stays) and off (only on the TV input). If the TV mutes the receiver when turning off, it undoes that (V1.32)
- `ReceiverVolume.kt` (V1.33): volume of the receiver for the phone while it is on the TV input (Android reports 100 % then)
- `HaSetupServer.kt` + `Qr.kt`: sign-in via phone (HA address remembered per `state`)
- `MdiIcons.kt`: HA icons via the font `res/font/mdi_icons.ttf` + `assets/mdi.txt`

## Media (jellyfin/)
- `JellyfinClient.kt`: REST (Quick Connect, continue watching, genres, `techInfo`, `markPlayed`). `MediaItem`
- `JellyfinState.kt`: rows, `play` (built-in player, Plezy or another app), `complete`, `seriesWatched`, `hideSeries`
- `SeerrClient.kt` / `SeerrState.kt`: trends, genres, requests (parallel), streaming services, search (`search`). Signs out only on 401/403 for GET; `refresh` loads at most every 5 minutes, but only counts successful loads
- `LocalMarks.kt`: local marks (prefs "marks"). `MediaActions.kt`: Plezy and trailer links. `RemoteImage.kt`: image cache

## Music player (music/, V1.22)
- `Music.kt`: state from the receiver (HA media_player, playing/paused), commands, position, quality chips (only if HA reports a format)
- `MusicUi.kt`: music capsule of the bar (`MusicCapsuleContent`, used in `TopBar.kt`), full-screen player `MusicFullscreen` (cover glow, idle state after 10 s)

## Built-in player (player/, V1.18)
- `PlayerActivity.kt`: full-screen activity, started via `JellyfinState.play` when the configured player is Jellydroid (`APP_KEY`). Ends on home/stop
- `PlayerController.kt`: ExoPlayer (Media3), loading, switching (quality, audio track, channels → new PlaybackInfo), audio delay (ForwardingAudioSink), sleep timer, next episode, progress to Jellyfin (Playing/Progress/Stopped)
- `PlayerApi.kt`: Jellyfin calls (item, PlaybackInfo, subtitles as SRT, media segments for intro/credits, episodes, trickplay)
- `DeviceProfile.kt`: what the TV can play directly (decoders, audio passthrough); channels 5.1/stereo via CodecProfile
- `PlayerScreen.kt`: UI (bar, timeline with preview, intro pill, next episode card, side panel for episodes/settings, performance display)
- `Subtitles.kt`: reads SRT; the player draws text subtitles itself (size, sync ±100 ms), image subtitles via Exo

## Phone app (phone/, V1.28)
Interface: `docs/PHONE-INTERFACE.md`, change it there first. Test: `./gradlew testReleaseUnitTest` (server against `phone-test/client.mjs`, needs Node 22)
- `PhoneRemote.kt`: ties everything together (server on/off, mDNS `_jellydroid._tcp`, paired phones, QR content, sending the state to the phones). Started in `JellydroidApp`
- `PhoneCommands.kt`: commands (keys, text, volume, power, playback, apps, sources, settings, accounts)
- `PhoneServer.kt`, `WebSocketConn.kt`, `PhoneCrypto.kt`, `PairGate.kt`: connection, encryption, codes; without Android classes
- `WakeActivity.kt`: transparent window, turns the screen on when the wake lock alone is not enough
- `PairReceiver.kt`: QR content and code for the installer, via adb (V1.29)
- `PhonePrefs.kt`: prefs "phone". Code above all apps: `sidebar/PhoneCodeCard.kt`, shown by `HomeButtonService`
- The player is reachable via `PlayerController.active`, start values via `PlayerController.Start`

## Updates (update/, V1.31)
- `Updates.kt`: checks GitHub (`launcher/ausgabe`) when the launcher starts, downloads, verifies, installs via PackageInstaller. `InstallReceiver` = callback from Android. Prefs "update"
- `Features.kt`: features with their settings, once for the TV (`SetupPage`) and the Jellydroid app (method `setup`). Maintains `installer-stand.txt`

## Data (data/)
- `TvName.kt` (the one name of the TV for AirPlay and the app, prefs "config" › `tv_name`), `LauncherConfig.kt` (prefs "config", ThemeMode), `SidebarTiles.kt` (order and size of the sidebar tiles, prefs "config" › `sidebar_tiles`), `BtAudio.kt` (Bluetooth audio: connect via A2DP, last connected in prefs "bt_seen"), `SetupImport.kt` (setup.json from the installer, one block per section), `Services.kt` (streaming services), `Sun.kt` (dynamic theme), `AppRepository.kt`, `SystemActions.kt`, `WifiInfo.kt`

## AirPlay (airplay/, own module, process :airplay)
- `VideoCast.kt` (V1.30): AirPlay video, the iPhone only sends the link and ExoPlayer plays it (Photos, Safari, YouTube). State in `AirPlayState.cast`, view in the app module: `player/AirPlayVideoActivity.kt` (also runs in the process `:airplay`, uses `Timeline`, `PlayerTopBar` and `TimeRow` from `PlayerScreen.kt`)
- `AirPlayService.kt`: startup, feature bits, callbacks. `AirPlayActivity.kt`: full screen while mirroring. `VideoPipeline.kt`/`VideoRenderer.kt`/`DecoderSelector.kt`: video. `AudioRenderer.kt`: audio
- `src/main/cpp/`: JNI bridge (`native_bridge.cpp`, `android_dnssd_shim.c`), `third_party/` = UxPlay, libplist, llhttp (third-party code, excluded from Graphify)

## Building
Version in `app/build.gradle.kts` (versionName/versionCode). Signature: the key is not in the repo, see BUILDING.md › Signatur (`JELLYDROID_KEYSTORE_B64` or locally `signing/debug.keystore`). Release without lint:
`assembleRelease -x lintVitalAnalyzeRelease -x lintVitalRelease -x lintVitalReportRelease`
