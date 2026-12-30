# Graph Report - launcher  (2026-12-30)

## Corpus Check
- 108 files · ~98,229 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2079 nodes · 4633 edges · 299 communities (43 shown, 256 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 246 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `23337f71`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PhoneRemote.kt
- android_raop_callbacks.c
- .run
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
- ReceiverPower.kt
- PhoneCommands.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- HaPrefs
- Sidebar.kt
- TopBar.kt
- RemoteImage.kt
- Bausteine.kt
- NativeBridge
- PhoneCrypto
- SidebarTiles
- HaEntity
- NsdServiceManager.kt
- LogSink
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
- JellyfinClient.kt
- PhoneHost
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- Screens.kt
- AirPlayActivity
- PlayerScreen.kt
- DecoderSelector
- PairGate.kt
- Code-Karte Jellydroid (launcher/)
- PhoneServer.kt
- PairedPhone
- LocalMarks
- Search.kt
- PhoneServerTest.kt
- F
- CreatedDecoder
- PairReceiver.kt
- launchedeffect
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
10. `LauncherApp()` - 25 edges

## Surprising Connections (you probably didn't know these)
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Handy-App (phone/, V1.28)` --references--> `JellydroidApp`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/JellydroidApp.kt
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt

## Import Cycles
- None detected.

## Communities (299 total, 256 thin omitted)

### Community 0 - "PhoneRemote.kt"
Cohesion: 0.16
Nodes (11): TvName, PairGate, closeForInstaller(), closePage(), dismissHint(), link(), nameChanged(), openForInstaller() (+3 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (29): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_remote_control_id(), _audio_set_client_volume() (+21 more)

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): b64(), connect(), hkdf(), hmac(), nonce(), open(), pair(), pairKeys() (+9 more)

### Community 14 - "HomeAssistant.kt"
Cohesion: 0.12
Nodes (10): AirPlayState, HaStatus, AuthFailed, Connecting, Error, Off, Ready, prefs() (+2 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (29): _audio_process(), audio_engine_configure(), audio_engine_create(), audio_engine_decode(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain() (+21 more)

### Community 18 - "AudioOutput"
Cohesion: 0.06
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.06
Nodes (15): dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent(), onResume(), PlayerActivity, Episode, PlayerApi (+7 more)

### Community 23 - "Discover.kt"
Cohesion: 0.20
Nodes (22): MediaItem, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen(), FeaturedHero() (+14 more)

### Community 24 - "MusicUi.kt"
Cohesion: 0.05
Nodes (7): S, Dropdowns, isOk(), okKey(), PressState, LauncherColors, LauncherType

### Community 25 - "LauncherApp.kt"
Cohesion: 0.15
Nodes (4): MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 32 - "VideoRenderer"
Cohesion: 0.06
Nodes (5): onBind(), onCreate(), AudioConfig, AudioRenderer, VideoRenderer

### Community 33 - "ReceiverPower.kt"
Cohesion: 0.19
Nodes (3): BootReceiver, ReceiverPower, BroadcastReceiver

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.06
Nodes (15): AppEntry, AppRepository, ThemeMode, AUTO, DARK, LIGHT, PhoneCommands, Pad (+7 more)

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
Cohesion: 0.07
Nodes (26): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate (+18 more)

### Community 50 - "HaPrefs"
Cohesion: 0.06
Nodes (17): AirPlay, HaPrefs, AuthExpired, closeOverlays(), closeSidebar(), home(), onAccessibilityEvent(), onKeyEvent() (+9 more)

### Community 51 - "Sidebar.kt"
Cohesion: 0.05
Nodes (83): NetInfo, Kind, Ethernet, None, Wifi, readNet(), BackHeader(), DeviceTile() (+75 more)

### Community 52 - "TopBar.kt"
Cohesion: 0.16
Nodes (11): SearchState, appleSpring(), CircleButton(), Clock(), density(), Lupe(), MusicCapsule(), SystemCapsule() (+3 more)

### Community 56 - "Bausteine.kt"
Cohesion: 0.38
Nodes (8): bleed(), CloseButton(), IconButton(), inputFrame(), PillButton(), SelectChip(), splitGlyph(), StepperValue()

### Community 61 - "HaEntity"
Cohesion: 0.14
Nodes (12): HaEntity, Music, BarButton(), blurred(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen() (+4 more)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.14
Nodes (5): startCodec(), LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.10
Nodes (41): Genres, LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, JellyfinStatus (+33 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "SystemActions"
Cohesion: 0.11
Nodes (3): SystemActions, MediaActions, DefaultSidebarActions

### Community 69 - "ProfileImage.kt"
Cohesion: 0.25
Nodes (4): clear(), decode(), set, sync()

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.22
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 126 - "Screens.kt"
Cohesion: 0.09
Nodes (9): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen(), AddTile() (+1 more)

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.16
Nodes (19): BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow(), ms(), NextCard() (+11 more)

### Community 208 - "PairGate.kt"
Cohesion: 0.27
Nodes (13): begin(), change(), check(), closePage(), dismissHint(), drop(), expire(), Hint (+5 more)

### Community 232 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.10
Nodes (13): paintGlow(), paintGlowLight(), JellydroidApp, AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18) (+5 more)

### Community 292 - "PairedPhone"
Cohesion: 0.31
Nodes (3): PairedPhone, PhonePrefs, remove()

### Community 296 - "Search.kt"
Cohesion: 0.08
Nodes (4): glass(), AppMenu(), MenuOption, sp()

### Community 298 - "F"
Cohesion: 0.14
Nodes (12): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+4 more)

### Community 301 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 305 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

## Knowledge Gaps
- **175 isolated node(s):** `HIDDEN`, `PLAY`, `TIMELINE`, `SKIP`, `NEXT_GO` (+170 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 792 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **256 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AudioEngine` connect `AudioEngine` to `TimelineBuffer`, `AudioOutput`, `audio_decoder.h`, `LatencyReporter`, `AudioConfig`, `AudioDebugData`, `CreatedDecoder`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **What connects `HIDDEN`, `PLAY`, `TIMELINE` to the rest of the system?**
  _175 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.06184012066365008 - nodes in this community are weakly interconnected._
- **Why does `PairGate` connect `PhoneRemote.kt` to `MusicUi.kt`, `HaPrefs`, `PhoneHost`, `PairGate.kt`, `PhoneServerTest.kt`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.04463276836158192 - nodes in this community are weakly interconnected._
- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `LatencyReporter`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **Should `client.mjs` be split into smaller, more focused modules?**
  _Cohesion score 0.1476923076923077 - nodes in this community are weakly interconnected._