# Graph Report - launcher  (2026-12-30)

## Corpus Check
- 110 files · ~100,941 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2138 nodes · 4827 edges · 301 communities (50 shown, 251 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 255 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `78df0e7a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PhoneRemote.kt
- android_dnssd_shim.c
- android_raop_callbacks.c
- .run
- TimelineBuffer
- client.mjs
- HaPrefs
- Sun.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- Discover.kt
- MusicUi.kt
- LauncherApp.kt
- BtAudio
- VideoRenderer
- ReceiverPower.kt
- PhoneCommands.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- HomeButtonService.kt
- Sidebar.kt
- SidebarMain.kt
- RemoteImage.kt
- Bausteine.kt
- NativeBridge
- PhoneCrypto
- SidebarTiles
- AirPlayService.kt
- NsdServiceManager.kt
- VideoCast
- ConfigDialog
- AudioConfig
- SystemActions
- ProfileImage.kt
- native_bridge.cpp
- PlayerMatch
- log
- WebSocketConn
- PlayerController.kt
- VideoPipeline
- SeerrState.kt
- PhoneHost
- AirPlay-Empfänger (Modul `airplay`)
- MainActivity.kt
- RaopCallbackHandler
- AudioDebugData
- audio_engine.h
- AppMenu.kt
- MediaActions
- readNet
- CodecConfig
- JellyfinStatus
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- PairGate.kt
- C
- AudioConfig
- Code-Karte Jellydroid (launcher/)
- PhoneServer.kt
- PairedPhone
- getvalue
- Search.kt
- F
- PairReceiver.kt
- Sleep

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `PhoneCommands` - 33 edges
4. `MainView()` - 32 edges
5. `AudioOutput` - 30 edges
6. `VideoRenderer` - 30 edges
7. `DelayTracker` - 29 edges
8. `line24()` - 26 edges
9. `ConfigDialog()` - 25 edges
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Oberfläche (ui/)` --references--> `ConfigDialog()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `PhonePage()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `NavRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt

## Import Cycles
- None detected.

## Communities (301 total, 251 thin omitted)

### Community 0 - "PhoneRemote.kt"
Cohesion: 0.15
Nodes (9): TvName, closeForInstaller(), closePage(), dismissHint(), nameChanged(), openForInstaller(), openPage(), set (+1 more)

### Community 2 - "android_dnssd_shim.c"
Cohesion: 0.09
Nodes (19): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+11 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.07
Nodes (26): android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id(), _audio_set_client_volume(), _audio_set_coverart(), _audio_set_metadata(), _audio_set_progress() (+18 more)

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): b64(), connect(), hkdf(), hmac(), nonce(), open(), pair(), pairKeys() (+9 more)

### Community 14 - "HaPrefs"
Cohesion: 0.07
Nodes (11): HaPrefs, AuthExpired, HaStatus, AuthFailed, Connecting, Error, Off, Ready (+3 more)

### Community 17 - "AudioEngine"
Cohesion: 0.05
Nodes (34): Decoder, audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start() (+26 more)

### Community 18 - "AudioOutput"
Cohesion: 0.06
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "Discover.kt"
Cohesion: 0.11
Nodes (21): MediaItem, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen(), FeaturedHero() (+13 more)

### Community 24 - "MusicUi.kt"
Cohesion: 0.06
Nodes (5): glass(), blurred(), Pal, LauncherColors, LauncherType

### Community 25 - "LauncherApp.kt"
Cohesion: 0.15
Nodes (4): MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "ReceiverPower.kt"
Cohesion: 0.19
Nodes (3): BootReceiver, ReceiverPower, BroadcastReceiver

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.06
Nodes (15): AppEntry, AppRepository, ThemeMode, AUTO, DARK, LIGHT, PhoneCommands, Pad (+7 more)

### Community 41 - "Overlay.kt"
Cohesion: 0.05
Nodes (5): AirPlay, AirPlayVideoActivity, PlayerActivity, OverlayOwner, OverlayWindow

### Community 42 - "audio_decoder.h"
Cohesion: 0.14
Nodes (4): buildAlacAtomCookie(), buildAlacMagicCookie(), codecConfig(), audio_engine_set_default_stream_values()

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.10
Nodes (15): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+7 more)

### Community 45 - "DelayTracker"
Cohesion: 0.08
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LatencyReporter"
Cohesion: 0.06
Nodes (23): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+15 more)

### Community 50 - "HomeButtonService.kt"
Cohesion: 0.13
Nodes (14): closeOverlays(), closeSidebar(), home(), onAccessibilityEvent(), onKeyEvent(), onServiceConnected(), openLauncher(), showDoorbell() (+6 more)

### Community 51 - "Sidebar.kt"
Cohesion: 0.05
Nodes (87): HaEntity, Music, BarButton(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen(), MusicTimeline() (+79 more)

### Community 55 - "RemoteImage.kt"
Cohesion: 0.13
Nodes (4): ImageCache, RemoteImage(), rememberAvatar(), HeroBackdrop()

### Community 56 - "Bausteine.kt"
Cohesion: 0.40
Nodes (9): bleed(), CloseButton(), IconButton(), inputFrame(), PillButton(), SelectChip(), splitGlyph(), StepperValue() (+1 more)

### Community 58 - "PhoneCrypto"
Cohesion: 0.17
Nodes (5): PairGate, PhoneCrypto, Direction, link(), PhoneServerTest

### Community 61 - "AirPlayService.kt"
Cohesion: 0.11
Nodes (6): AirPlayService, if, promoteToForeground, shutdown, START_STICKY, startServer

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "VideoCast"
Cohesion: 0.16
Nodes (3): CastState, CastInfo, VideoCast

### Community 64 - "ConfigDialog"
Cohesion: 0.13
Nodes (33): LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, AirPlayPage(), Choice() (+25 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "SystemActions"
Cohesion: 0.06
Nodes (23): SystemActions, DefaultSidebarActions, SidebarActions, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle() (+15 more)

### Community 69 - "ProfileImage.kt"
Cohesion: 0.25
Nodes (4): clear(), decode(), set, sync()

### Community 70 - "native_bridge.cpp"
Cohesion: 0.17
Nodes (23): dnssd_set_airplay_features(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeDestroy(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetAirplayTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopServiceName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetServerName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeInit(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioConfigure() (+15 more)

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "SeerrState.kt"
Cohesion: 0.12
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 99 - "MainActivity.kt"
Cohesion: 0.16
Nodes (6): dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent(), onResume(), ServiceKeeper

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 109 - "audio_engine.h"
Cohesion: 0.13
Nodes (6): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), AudioEngine, LogSink

### Community 126 - "AppMenu.kt"
Cohesion: 0.20
Nodes (6): AppMenu(), MenuOption, sp(), isOk(), okKey(), PressState

### Community 128 - "readNet"
Cohesion: 0.22
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 176 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 198 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 205 - "AirPlayActivity"
Cohesion: 0.12
Nodes (6): AirPlayActivity, Mirror(), Callback, Pin(), Screen(), Callback

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.16
Nodes (23): Controls(), BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow(), ms() (+15 more)

### Community 208 - "PairGate.kt"
Cohesion: 0.27
Nodes (13): begin(), change(), check(), closePage(), dismissHint(), drop(), expire(), Hint (+5 more)

### Community 209 - "C"
Cohesion: 0.33
Nodes (6): C, BACK, FAILED, HIDDEN, PLAY, TIMELINE

### Community 232 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.10
Nodes (12): paintGlow(), paintGlowLight(), JellydroidApp, Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18), Handy-App (phone/, V1.28) (+4 more)

### Community 292 - "PairedPhone"
Cohesion: 0.27
Nodes (3): PairedPhone, PhonePrefs, remove()

### Community 298 - "F"
Cohesion: 0.14
Nodes (12): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+4 more)

### Community 305 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

## Knowledge Gaps
- **184 isolated node(s):** `promoteToForeground`, `if`, `startServer`, `START_STICKY`, `HIDDEN` (+179 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 783 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **251 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AirPlayService` connect `AirPlayService.kt` to `VideoRenderer`, `NsdServiceManager.kt`, `VideoCast`, `RaopCallbackHandler`, `AudioConfig`, `.onCreate`, `Search.kt`?**
  _High betweenness centrality (0.051) - this node is a cross-community bridge._
- **What connects `promoteToForeground`, `if`, `startServer` to the rest of the system?**
  _184 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_dnssd_shim.c` be split into smaller, more focused modules?**
  _Cohesion score 0.0896551724137931 - nodes in this community are weakly interconnected._
- **Why does `PlayerApi` connect `PlayerApi` to `PlayerController.kt`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.06666666666666667 - nodes in this community are weakly interconnected._
- **Why does `startServer()` connect `NativeBridge` to `AirPlayService.kt`, `NsdServiceManager.kt`?**
  _High betweenness centrality (0.027) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.04463276836158192 - nodes in this community are weakly interconnected._