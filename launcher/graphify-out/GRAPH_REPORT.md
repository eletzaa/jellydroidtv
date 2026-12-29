# Graph Report - launcher  (2026-12-29)

## Corpus Check
- 93 files · ~89,457 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)

## Summary
- 1855 nodes · 4094 edges · 307 communities (43 shown, 264 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 224 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8afde262`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Sidebar.kt
- android_raop_callbacks.c
- SidebarMain.kt
- TimelineBuffer
- .run
- Sun.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- Composable
- ConfigScreen.kt
- BtAudio
- VideoRenderer
- ReceiverPower.kt
- AppEntry
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- HomeButtonService
- PlayerScreen.kt
- CodecConfig
- HaPrefs
- NativeBridge
- MediaItem
- LauncherApp
- HaEntity
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- appleSpring
- AirPlayService.kt
- native_bridge.cpp
- SystemActions
- PlayerMatch
- HaSetupServer.kt
- CreatedDecoder
- PlayerController.kt
- VideoPipeline
- JellyfinClient.kt
- SidebarTiles
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- MainActivity.kt
- PlayerActivity.kt
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- MusicFullscreen
- Backdrop.kt
- Code-Karte Jellydroid (launcher/)
- getvalue
- background
- HomeAssistant.kt
- Intent
- JellyfinStatus
- HaStatus
- JellydroidApp
- Qr.kt
- DoorbellCard
- Sleep
- HaFilter
- AirPlayState

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `MainView()` - 32 edges
4. `AudioOutput` - 30 edges
5. `VideoRenderer` - 30 edges
6. `DelayTracker` - 29 edges
7. `LauncherApp()` - 27 edges
8. `line24()` - 26 edges
9. `HaPrefs` - 25 edges
10. `ConfigDialog()` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Oberfläche (ui/)` --references--> `PillButton()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Bausteine.kt
- `Oberfläche (ui/)` --references--> `okKey()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LongPress.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt

## Import Cycles
- None detected.

## Communities (307 total, 264 thin omitted)

### Community 0 - "Sidebar.kt"
Cohesion: 0.07
Nodes (74): DefaultSidebarActions, BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView(), HeatTile() (+66 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (27): audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS (+19 more)

### Community 18 - "AudioOutput"
Cohesion: 0.06
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "Composable"
Cohesion: 0.17
Nodes (15): PillButton(), splitGlyph(), Badge(), CarouselDots(), ConnectPanel(), DiscoverScreen(), Hero(), HeroBackdrop() (+7 more)

### Community 24 - "ConfigScreen.kt"
Cohesion: 0.14
Nodes (4): Places, isOk(), okKey(), PressState

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "ReceiverPower.kt"
Cohesion: 0.18
Nodes (3): BootReceiver, ReceiverPower, BroadcastReceiver

### Community 36 - "AppEntry"
Cohesion: 0.08
Nodes (12): AppEntry, AppRepository, MediaActions, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle() (+4 more)

### Community 41 - "Overlay.kt"
Cohesion: 0.07
Nodes (11): OverlayOwner, OverlayWindow, SidebarController, SideView, Audio, Ha, Main, Settings (+3 more)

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

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 58 - "MediaItem"
Cohesion: 0.22
Nodes (10): MediaItem, JellyfinState, LocalMarks, ContinueWatchingRow(), DetailDialog(), FeaturedHero(), MediaRow(), MediaTile() (+2 more)

### Community 60 - "LauncherApp"
Cohesion: 0.19
Nodes (8): AppMenu(), MenuOption, sp(), LauncherApp(), MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 61 - "HaEntity"
Cohesion: 0.20
Nodes (4): HaEntity, Music, MusicCapsuleContent(), MusicTimeline()

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.10
Nodes (9): MdnsService, NsdServiceManager, RegistrationListener, NetInfo, Kind, Ethernet, None, Wifi (+1 more)

### Community 63 - "LogSink"
Cohesion: 0.14
Nodes (5): startCodec(), LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.09
Nodes (37): LauncherConfig, JellyfinApp, JellyfinApps, Services, StreamService, bleed(), CloseButton(), IconButton() (+29 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "appleSpring"
Cohesion: 0.29
Nodes (11): SearchState, appleSpring(), CircleButton(), Clock(), density(), Lupe(), MusicCapsule(), SystemCapsule() (+3 more)

### Community 69 - "AirPlayService.kt"
Cohesion: 0.10
Nodes (4): onBind(), onCreate(), AudioConfig, AudioRenderer

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.25
Nodes (6): CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.24
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 109 - "MainActivity.kt"
Cohesion: 0.16
Nodes (3): MainActivity, OnBackPressedCallback, NavKeys

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.08
Nodes (33): ImageCache, RemoteImage(), BottomBar(), EpisodesPanel(), F, BACK, EPISODES_BTN, HIDDEN (+25 more)

### Community 208 - "MusicFullscreen"
Cohesion: 0.24
Nodes (8): BarButton(), blurred(), Cover(), CoverButton(), MusicFullscreen(), QualityChip(), RoundButton(), Musikplayer (music/, V1.22)

### Community 232 - "Backdrop.kt"
Cohesion: 0.27
Nodes (3): paintGlow(), paintGlowLight(), Hintergrund und Leiste (glass/)

### Community 293 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.20
Nodes (9): refresh(), AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18), Home Assistant (home/), Medien (jellyfin/) (+1 more)

### Community 295 - "getvalue"
Cohesion: 0.19
Nodes (6): Genres, ThemeMode, AUTO, DARK, LIGHT, Pal

### Community 297 - "HomeAssistant.kt"
Cohesion: 0.28
Nodes (3): prefs(), set, start()

### Community 299 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 300 - "HaStatus"
Cohesion: 0.33
Nodes (6): HaStatus, AuthFailed, Connecting, Error, Off, Ready

### Community 308 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 309 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

## Knowledge Gaps
- **174 isolated node(s):** `Off`, `Connecting`, `Ready`, `AuthFailed`, `Error` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 747 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **264 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `DelayTracker`, `LatencyReporter`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **What connects `Off`, `Connecting`, `Ready` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Sidebar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0680166147455867 - nodes in this community are weakly interconnected._
- **Why does `SidebarTiles` connect `SidebarTiles` to `SidebarMain.kt`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `android_raop_callbacks.c`, `TimelineBuffer`, `AudioOutput`, `audio_decoder.h`, `LatencyReporter`, `AudioConfig`, `CreatedDecoder`, `AudioDebugData`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Should `SidebarMain.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09885057471264368 - nodes in this community are weakly interconnected._