# Graph Report - launcher  (2026-12-30)

## Corpus Check
- 105 files · ~97,418 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2048 nodes · 4569 edges · 307 communities (48 shown, 259 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 248 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `be2d097a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Icons.kt
- android_raop_callbacks.c
- Dropdown.kt
- TimelineBuffer
- client.mjs
- HomeAssistant.kt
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
- SidebarTiles
- PhoneCommands.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- HomeButtonService.kt
- Sidebar.kt
- TopBar.kt
- CodecConfig
- HaPrefs
- NativeBridge
- PhoneCrypto
- MainView
- HaEntity
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- SystemActions
- AirPlayService.kt
- native_bridge.cpp
- PlayerMatch
- log
- WebSocketConn
- PlayerController.kt
- VideoPipeline
- JellyfinClient.kt
- Tiles.kt
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- MainActivity.kt
- Screens.kt
- PlayerActivity.kt
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- PairGate.kt
- Code-Karte Jellydroid (launcher/)
- PhoneServer.kt
- PairedPhone
- readNet
- getvalue
- Search.kt
- PhoneServerTest.kt
- F
- .ensure
- CreatedDecoder
- Qr.kt
- rememberAvatar
- Srt
- Sleep
- HaFilter

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `PhoneCommands` - 32 edges
4. `MainView()` - 32 edges
5. `AudioOutput` - 30 edges
6. `VideoRenderer` - 30 edges
7. `DelayTracker` - 29 edges
8. `LauncherApp()` - 28 edges
9. `line24()` - 26 edges
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Handy-App (phone/, V1.28)` --references--> `JellydroidApp`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/JellydroidApp.kt
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt

## Import Cycles
- None detected.

## Communities (307 total, 259 thin omitted)

### Community 0 - "Icons.kt"
Cohesion: 0.20
Nodes (38): LeadingGlyph(), AirPlayIcon(), BackIcon(), BellIcon(), BluetoothIcon(), BulbIcon(), CheckIcon(), ChevronDownIcon() (+30 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 7 - "Dropdown.kt"
Cohesion: 0.18
Nodes (8): S, DropdownList(), DropdownOption(), DropdownRow(), Dropdowns, DropdownValue(), revealAbove(), toPx()

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): b64(), connect(), hkdf(), hmac(), nonce(), open(), pair(), pairKeys() (+9 more)

### Community 14 - "HomeAssistant.kt"
Cohesion: 0.16
Nodes (9): HaStatus, AuthFailed, Connecting, Error, Off, Ready, prefs(), set (+1 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (27): audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS (+19 more)

### Community 18 - "AudioOutput"
Cohesion: 0.06
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "Discover.kt"
Cohesion: 0.16
Nodes (25): MediaItem, JellyfinState, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen() (+17 more)

### Community 24 - "MusicUi.kt"
Cohesion: 0.06
Nodes (8): glass(), PhoneCodeCard(), AppMenu(), MenuOption, sp(), isOk(), okKey(), PressState

### Community 25 - "LauncherApp.kt"
Cohesion: 0.09
Nodes (3): RemoteImage(), MinimalBringIntoView, RowTopBringIntoView

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "SidebarTiles"
Cohesion: 0.07
Nodes (6): BootReceiver, SetupImport, SidebarTiles, ReceiverPower, BroadcastReceiver, AppFonts

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.06
Nodes (15): AppEntry, AppRepository, ThemeMode, AUTO, DARK, LIGHT, PhoneCommands, Pad (+7 more)

### Community 42 - "audio_decoder.h"
Cohesion: 0.14
Nodes (4): buildAlacAtomCookie(), buildAlacMagicCookie(), codecConfig(), audio_engine_set_default_stream_values()

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.15
Nodes (9): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+1 more)

### Community 45 - "DelayTracker"
Cohesion: 0.08
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LatencyReporter"
Cohesion: 0.07
Nodes (25): Decoder, LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging (+17 more)

### Community 50 - "HomeButtonService.kt"
Cohesion: 0.13
Nodes (12): AirPlay, closeOverlays(), closeSidebar(), home(), onAccessibilityEvent(), onKeyEvent(), onServiceConnected(), openLauncher() (+4 more)

### Community 51 - "Sidebar.kt"
Cohesion: 0.13
Nodes (24): BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView(), HeatTile(), HeatTrack() (+16 more)

### Community 52 - "TopBar.kt"
Cohesion: 0.15
Nodes (11): SearchState, appleSpring(), CircleButton(), Clock(), density(), Lupe(), MusicCapsule(), SystemCapsule() (+3 more)

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 58 - "PhoneCrypto"
Cohesion: 0.17
Nodes (4): PairGate, PhoneCrypto, Direction, PhoneServerTest

### Community 60 - "MainView"
Cohesion: 0.13
Nodes (11): AudioView(), ChoiceRow(), EditState, MainView(), ResizeHandle(), SideList(), SidePill(), SideTile() (+3 more)

### Community 61 - "HaEntity"
Cohesion: 0.13
Nodes (12): HaEntity, Music, BarButton(), blurred(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen() (+4 more)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.14
Nodes (5): startCodec(), LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.11
Nodes (40): Genres, LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, JellyfinStatus (+32 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "SystemActions"
Cohesion: 0.11
Nodes (3): SystemActions, MediaActions, DefaultSidebarActions

### Community 69 - "AirPlayService.kt"
Cohesion: 0.10
Nodes (4): onBind(), onCreate(), AudioConfig, AudioRenderer

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.14
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 109 - "MainActivity.kt"
Cohesion: 0.18
Nodes (4): dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent()

### Community 126 - "Screens.kt"
Cohesion: 0.13
Nodes (7): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen()

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.13
Nodes (21): ImageCache, BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow(), ms() (+13 more)

### Community 208 - "PairGate.kt"
Cohesion: 0.27
Nodes (13): begin(), change(), check(), closePage(), dismissHint(), drop(), expire(), Hint (+5 more)

### Community 232 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.09
Nodes (14): paintGlow(), paintGlowLight(), JellydroidApp, refresh(), AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/) (+6 more)

### Community 293 - "readNet"
Cohesion: 0.24
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 296 - "Search.kt"
Cohesion: 0.06
Nodes (5): BellButton(), DoorbellCard(), splitGlyph(), LauncherColors, LauncherType

### Community 298 - "F"
Cohesion: 0.20
Nodes (10): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+2 more)

### Community 301 - "CreatedDecoder"
Cohesion: 0.25
Nodes (6): CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 305 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 309 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

## Knowledge Gaps
- **175 isolated node(s):** `Off`, `EndOfMedium`, `At`, `Error`, `WaitingForCode` (+170 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 789 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **259 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PairGate` connect `PhoneCrypto` to `MusicUi.kt`, `log`, `PairGate.kt`?**
  _High betweenness centrality (0.040) - this node is a cross-community bridge._
- **What connects `Off`, `EndOfMedium`, `At` to the rest of the system?**
  _175 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `AudioOutput` connect `AudioOutput` to `TimelineBuffer`, `AudioEngine`, `audio_decoder.h`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.04463276836158192 - nodes in this community are weakly interconnected._
- **Why does `PlayerApi` connect `PlayerApi` to `PlayerController.kt`?**
  _High betweenness centrality (0.030) - this node is a cross-community bridge._
- **Should `client.mjs` be split into smaller, more focused modules?**
  _Cohesion score 0.1476923076923077 - nodes in this community are weakly interconnected._