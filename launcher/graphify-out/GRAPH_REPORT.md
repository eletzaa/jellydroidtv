# Graph Report - launcher  (2026-12-19)

## Corpus Check
- 92 files · ~88,651 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)

## Summary
- 1843 nodes · 4077 edges · 311 communities (41 shown, 270 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 227 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `eabe5ad4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Sidebar.kt
- android_raop_callbacks.c
- SidebarMain.kt
- TimelineBuffer
- OboeCallbacks
- .run
- Sun.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- LauncherApp
- SpscRing
- MusicUi.kt
- BtAudio
- VideoRenderer
- HomeAssistant.kt
- AppEntry
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- Music
- Sidebar.kt
- CodecConfig
- .debugInfo
- NativeBridge
- HomeButtonService
- SystemActions
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AirPlayService.kt
- native_bridge.cpp
- HaPrefs
- DoorbellCard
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
- ServiceKeeper.kt
- TimelineMetrics
- getvalue
- background
- SideView
- JellyfinStatus
- ReceiverPower.kt
- JellydroidApp
- .onReceive
- AudioConfig
- Context
- HaStatus
- Qr.kt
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
8. `HaPrefs` - 26 edges
9. `line24()` - 26 edges
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt
- `Oberfläche (ui/)` --references--> `okKey()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LongPress.kt
- `Oberfläche (ui/)` --references--> `PillButton()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Bausteine.kt

## Import Cycles
- None detected.

## Communities (311 total, 270 thin omitted)

### Community 0 - "Sidebar.kt"
Cohesion: 0.07
Nodes (74): DefaultSidebarActions, BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView(), HeatTile() (+66 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 8 - "TimelineBuffer"
Cohesion: 0.10
Nodes (19): TimelineBuffer, mAboveCapSinceNs, MAX_GAP_NS, mChannels, mExpectedPtsNs, mLastTrimBlockNs, mMetrics, mPrimeSilenceFrames (+11 more)

### Community 13 - "OboeCallbacks"
Cohesion: 0.16
Nodes (6): OboeCallbacks, mChannels, mClientGain, mLog, mOwner, mTimeline

### Community 17 - "AudioEngine"
Cohesion: 0.07
Nodes (26): audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS, mApplied (+18 more)

### Community 18 - "AudioOutput"
Cohesion: 0.12
Nodes (14): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+6 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "LauncherApp"
Cohesion: 0.05
Nodes (42): paintGlow(), paintGlowLight(), MediaItem, JellyfinState, refresh(), LocalMarks, AppMenu(), MenuOption (+34 more)

### Community 24 - "SpscRing"
Cohesion: 0.16
Nodes (5): SpscRing, mBuf, mCapacity, mRead, mWrite

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "HomeAssistant.kt"
Cohesion: 0.28
Nodes (3): prefs(), set, start()

### Community 36 - "AppEntry"
Cohesion: 0.07
Nodes (13): AirPlay, AppEntry, AppRepository, MediaActions, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge() (+5 more)

### Community 42 - "audio_decoder.h"
Cohesion: 0.14
Nodes (4): buildAlacAtomCookie(), buildAlacMagicCookie(), codecConfig(), audio_engine_set_default_stream_values()

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.10
Nodes (15): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+7 more)

### Community 45 - "DelayTracker"
Cohesion: 0.09
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LatencyReporter"
Cohesion: 0.10
Nodes (19): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+11 more)

### Community 50 - "Music"
Cohesion: 0.20
Nodes (3): Music, density(), MusicCapsule()

### Community 52 - "Sidebar.kt"
Cohesion: 0.10
Nodes (4): S, isOk(), okKey(), PressState

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 56 - ".debugInfo"
Cohesion: 0.15
Nodes (9): Debug, backlogMs, metrics, tunedCushionMs, Debug, drops, silences, trims (+1 more)

### Community 60 - "SystemActions"
Cohesion: 0.10
Nodes (13): SystemActions, AvatarFile, rememberAvatar(), CarouselDots(), SearchState, appleSpring(), CircleButton(), Clock() (+5 more)

### Community 61 - "HaPrefs"
Cohesion: 0.20
Nodes (11): HaEntity, BarButton(), blurred(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen(), MusicTimeline() (+3 more)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.10
Nodes (9): MdnsService, NsdServiceManager, RegistrationListener, NetInfo, Kind, Ethernet, None, Wifi (+1 more)

### Community 63 - "LogSink"
Cohesion: 0.16
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.09
Nodes (38): LauncherConfig, JellyfinApp, JellyfinApps, Services, StreamService, bleed(), CloseButton(), IconButton() (+30 more)

### Community 66 - "AudioConfig"
Cohesion: 0.17
Nodes (10): audio_engine_configure(), AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct (+2 more)

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.21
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
Nodes (35): ImageCache, RemoteImage(), BottomBar(), EpisodesPanel(), F, BACK, EPISODES_BTN, HIDDEN (+27 more)

### Community 293 - "TimelineMetrics"
Cohesion: 0.20
Nodes (5): TimelineMetrics, mDrops, mSilences, mTrims, mUnderruns

### Community 295 - "getvalue"
Cohesion: 0.14
Nodes (7): Genres, ThemeMode, AUTO, DARK, LIGHT, Places, Pal

### Community 297 - "SideView"
Cohesion: 0.29
Nodes (7): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi

### Community 299 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 306 - "HaStatus"
Cohesion: 0.33
Nodes (6): HaStatus, AuthFailed, Connecting, Error, Off, Ready

### Community 308 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 309 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

## Knowledge Gaps
- **174 isolated node(s):** `Error`, `WaitingForCode`, `At`, `Loading`, `LoggedOut` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 743 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **270 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `OboeCallbacks`, `AudioEngine`, `AudioOutput`, `SpscRing`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `LatencyReporter`, `.debugInfo`, `.openLocked`, `TimelineMetrics`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **What connects `Error`, `WaitingForCode`, `At` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Sidebar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0680166147455867 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `android_raop_callbacks.c`, `TimelineBuffer`, `AudioOutput`, `audio_decoder.h`, `LatencyReporter`, `AudioConfig`, `CreatedDecoder`, `AudioDebugData`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `BtAudio` connect `BtAudio` to `SidebarMain.kt`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `SidebarMain.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12315270935960591 - nodes in this community are weakly interconnected._