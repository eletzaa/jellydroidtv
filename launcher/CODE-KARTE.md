# Code-Karte Jellydroid (launcher/)

Paket `de.jellydroid.launcher`, Kotlin + Compose for TV. Stand V1.32.

## Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)
- `JellydroidApp.kt`: Application, führt SetupImport aus (nur im Hauptprozess), startet HA und AirPlay
- `MainActivity.kt`: Home-Activity, ruft `LauncherApp()` auf, Extra `open=config` oder `open=setup`
- `HomeButtonService.kt`: Bedienungshilfe für Home-Taste, Sidebar-Taste und Sidebar-Overlay
- `ServiceKeeper.kt`, `BootReceiver.kt`: Selbstheilung der Bedienungshilfe nach Neustart. Den Google-Launcher (Android TV `tvlauncher`, Google TV `launcherx`) ersetzt `HomeButtonService` auch direkt nach dem Hochfahren

## Oberfläche (ui/)
- `LauncherApp.kt`: Wurzel. Tabs Startseite/Entdecken/Apps, Hintergrund, Hell/Dunkel (`Pal.light`), erzeugt JellyfinState/SeerrState/LauncherConfig
- `Screens.kt`: Startseite (Favoriten) und Apps. `Tiles.kt`: App-Kacheln. `AppMenu.kt`: Langdruck-Menü
- `Discover.kt`: Entdecken, Hero-Banner, Medienreihen, **DetailDialog** (Technik-Etiketten, Markierungen), StartHero, ContinueWatchingRow
- `ConfigScreen.kt`: `ConfigDialog`, Launcher Konfiguration mit Unterseiten (Jellyfin, Seerr, AirPlay, HA inkl. Receiver, `PhonePage` = Handy verbinden). Zeilen `NavRow`/`StepperRow`/`ToggleRow` nutzt auch der Player
- `UpdateUi.kt` (V1.31): Hinweis beim Start (`UpdateDialog`), Unterseiten Updates und Funktionen einrichten
- `Dropdown.kt` (V1.22): Aufklapplisten wie die Raumwahl (`DropdownRow`, `DropdownList`, `Dropdowns.open`), `revealAbove` (Abschnittstitel beim Hochscrollen sichtbar)
- `TopBar.kt`: obere Leiste (Tab-Kapsel, Systemkapsel), Lupe und Ausfahr-Animation der Suche
- `Search.kt`: Suche (`SearchState`, Seerr-Suche mit Verzögerung, Dropdown mit 3 Treffern, Popup mit allen Treffern und Filter).
- `Bausteine.kt`: einheitliche Bausteine (Textknopf `PillButton` mit Symbol im Kreis, Symbolknopf `IconButton`/`CloseButton`, Auswahl-Chip `SelectChip`, `StepperValue`, Eingabefeld `inputFrame`)
- `Palette.kt`: Farben hell/dunkel. `Theme.kt`: Textstile (`DisplayFont`/`TextFont`), `appleSpring()`. `AppFonts.kt`: Inter oder eigene Schrift aus `filesDir/schrift/` (vom Installer, `config.font`)
- `Icons.kt`: gezeichnete Symbole. `Avatar.kt` (zeigt das Profilbild aus `jellyfin/ProfileImage.kt`, prüft jede Minute auf ein neues), `LongPress.kt` (`okKey`)

## Hintergrund und Leiste (glass/)
- `GlassModifier.kt`: `Modifier.glass()`, matte Kapsel der oberen Leiste (kein Liquid Glass, bewusst)
- `Backdrop.kt`: `paintGlow`/`paintGlowLight`, Standard-Hintergrund dunkel/hell

## Sidebar (sidebar/)
- `Sidebar.kt`: Rahmen und Ansichten Einstellungen, WLAN, Home Assistant inkl. Raumauswahl, Szenen, Lampen, Heizung, QR-Anmeldung. Farben in `object S` (folgen `Pal.light`), gemeinsame Bausteine (`Pressable`, `BackHeader` …)
- `SidebarMain.kt` (V1.20): Hauptansicht mit Kachel-Raster (4 Spalten, dichtes Auffüllen, `TileGrid`), Bearbeiten-Modus (`EditState`: X, Größen-Griff, Verschieben, + Kachel), Textknopf `SidePill`, Ansicht Audioausgang
- `Overlay.kt`: Overlay-Fenster + `SidebarController`. `Doorbell.kt`: Klingel-Popup (Fokus startet auf „Schließen“), `DefaultSidebarActions`

## Home Assistant (home/)
- `HomeAssistant.kt`: WebSocket-Singleton, Zustände, Räume (`rooms`, `selectRoom`), `iconOf`, Dienstaufrufe
- `HaPrefs.kt`: Prefs "ha" (Adresse, Token, media_player, room, default_room = Standardraum, Klingel, Receiver ab V1.22).
- `PlayerMatch.kt` (V1.27): ordnet Media Player desselben Geräts über Player-ID, Geräte-Kennung und Seriennummer zu (Music Assistant, Ein/Aus), merkt sich feste Kennungen
- `ReceiverPower.kt` (V1.27): Receiver mit dem Fernseher ein (Bildschirm an/Neustart, Eingang wählen, laufende Musik bleibt) und aus (nur auf dem TV-Eingang). Schaltet der Fernseher den Receiver beim Ausschalten stumm, nimmt er das zurück (V1.32)
- `HaSetupServer.kt` + `Qr.kt`: Handy-Anmeldung (HA-Adresse je `state` gemerkt)
- `MdiIcons.kt`: HA-Symbole über die Schrift `res/font/mdi_icons.ttf` + `assets/mdi.txt`

## Medien (jellyfin/)
- `JellyfinClient.kt`: REST (Quick Connect, Weiterschauen, Genres, `techInfo`, `markPlayed`). `MediaItem`
- `JellyfinState.kt`: Reihen, `play` (eigener Player, Plezy oder andere App), `complete`, `seriesWatched`, `hideSeries`
- `SeerrClient.kt` / `SeerrState.kt`: Trends, Genres, Anfragen (parallel), Streamingdienste, Suche (`search`). Abmelden nur bei 401/403 auf GET; `refresh` lädt höchstens alle 5 Minuten, zählt aber nur erfolgreiche Ladevorgänge
- `LocalMarks.kt`: lokale Markierungen (Prefs "marks"). `MediaActions.kt`: Plezy- und Trailer-Links. `RemoteImage.kt`: Bildcache

## Musikplayer (music/, V1.22)
- `Music.kt`: Zustand aus dem Receiver (HA media_player, playing/paused), Befehle, Position, Qualitäts-Chips (nur wenn HA Format meldet)
- `MusicUi.kt`: Musik-Kapsel der Leiste (`MusicCapsuleContent`, eingebunden in `TopBar.kt`), Vollbild-Player `MusicFullscreen` (Cover-Schimmer, Ruhezustand nach 10 s)

## Eigener Player (player/, V1.18)
- `PlayerActivity.kt`: Vollbild-Activity, startet über `JellyfinState.play`, wenn „Abspielen mit“ = Jellydroid (`APP_KEY`). Beendet sich bei Home/Stopp
- `PlayerController.kt`: ExoPlayer (Media3), Laden, Umschalten (Qualität, Tonspur, Kanäle → neue PlaybackInfo), Ton-Verzögerung (ForwardingAudioSink), Sleeptimer, Nächste Folge, Fortschritt an Jellyfin (Playing/Progress/Stopped)
- `PlayerApi.kt`: Jellyfin-Aufrufe (Item, PlaybackInfo, Untertitel als SRT, Media Segments für Intro/Abspann, Folgen, Trickplay)
- `DeviceProfile.kt`: was der TV direkt kann (Decoder, Tondurchleitung); Kanäle 5.1/Stereo über CodecProfile
- `PlayerScreen.kt`: Oberfläche (Leiste, Zeitleiste mit Vorschau, Intro-Pille, Nächste-Folge-Karte, Seitenfeld Folgen/Einstellungen, Leistungsanzeige)
- `Subtitles.kt`: SRT lesen; Text-Untertitel zeichnet der Player selbst (Größe, Sync ±100 ms), Bild-Untertitel über Exo

## Handy-App (phone/, V1.28)
Schnittstelle: `docs/HANDY-SCHNITTSTELLE.md`, bei Änderungen dort zuerst. Prüfen: `./gradlew testReleaseUnitTest` (Server gegen `handy-test/client.mjs`, braucht Node 22)
- `PhoneRemote.kt`: hält alles zusammen (Server an/aus, mDNS `_jellydroid._tcp`, gekoppelte Handys, QR-Inhalt, Zustand an die Handys schicken). Start in `JellydroidApp`
- `PhoneCommands.kt`: Befehle (Tasten, Text, Lautstärke, Ein/Aus, Wiedergabe, Apps, Quellen, Einstellungen, Konten)
- `PhoneServer.kt`, `WebSocketConn.kt`, `PhoneCrypto.kt`, `PairGate.kt`: Verbindung, Verschlüsselung, Codes; ohne Android-Klassen
- `WakeActivity.kt`: durchsichtiges Fenster, schaltet den Bildschirm ein, wenn der Wakelock allein nicht reicht
- `PairReceiver.kt`: QR-Inhalt und Code für den Installer, per adb (V1.29)
- `PhonePrefs.kt`: Prefs "phone". Code über allen Apps: `sidebar/PhoneCodeCard.kt`, gezeigt von `HomeButtonService`
- Der Player ist über `PlayerController.active` erreichbar, Startwerte über `PlayerController.Start`

## Updates (update/, V1.31)
- `Updates.kt`: sucht beim Start des Launchers auf GitHub (`launcher/ausgabe`), lädt, prüft, installiert über PackageInstaller. `InstallReceiver` = Rückmeldung von Android. Prefs "update"
- `Features.kt`: Funktionen mit ihren Einstellungen, einmal für den Fernseher (`SetupPage`) und die Jellydroid App (Methode `setup`). Führt `installer-stand.txt` nach

## Daten (data/)
- `TvName.kt` (der eine Name des Fernsehers für AirPlay und App, Prefs "config" › `tv_name`), `LauncherConfig.kt` (Prefs "config", ThemeMode), `SidebarTiles.kt` (Reihenfolge und Größe der Sidebar-Kacheln, Prefs "config" › `sidebar_tiles`), `BtAudio.kt` (Bluetooth-Audio: verbinden per A2DP, zuletzt verbunden in Prefs "bt_seen"), `SetupImport.kt` (setup.json vom Installer, ein Block je Abschnitt), `Services.kt` (Streamingdienste), `Sun.kt` (Dynamisch), `AppRepository.kt`, `SystemActions.kt`, `WifiInfo.kt`

## AirPlay (airplay/, eigenes Modul, Prozess :airplay)
- `VideoCast.kt` (V1.30): AirPlay-Video, das iPhone schickt nur den Link und ExoPlayer spielt ihn ab (Fotos, Safari, YouTube). Zustand in `AirPlayState.cast`, Ansicht im App-Modul: `player/AirPlayVideoActivity.kt` (läuft auch im Prozess `:airplay`, nutzt `Timeline`, `PlayerTopBar` und `TimeRow` aus `PlayerScreen.kt`)
- `AirPlayService.kt`: Start, Featurebits, Callbacks. `AirPlayActivity.kt`: Vollbild beim Spiegeln. `VideoPipeline.kt`/`VideoRenderer.kt`/`DecoderSelector.kt`: Bild. `AudioRenderer.kt`: Ton
- `src/main/cpp/`: JNI-Brücke (`native_bridge.cpp`, `android_dnssd_shim.c`), `third_party/` = UxPlay, libplist, llhttp (fremder Code, für Graphify ausgeschlossen)

## Bauen
Version in `app/build.gradle.kts` (versionName/versionCode). Signatur: Schlüssel nicht im Repo, siehe BAUEN.md › Signatur (`JELLYDROID_KEYSTORE_B64` oder lokal `signing/debug.keystore`). Release ohne Lint:
`assembleRelease -x lintVitalAnalyzeRelease -x lintVitalRelease -x lintVitalReportRelease`
