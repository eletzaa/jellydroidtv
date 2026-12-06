# Graph Report - launcher  (2026-12-06)

## Corpus Check
- 85 files · ~78,371 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)
- WARNING: 23 of 112 files seen (21%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1680 nodes · 3440 edges · 298 communities (38 shown, 260 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 185 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `18e4a5a9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- OboeCallbacks
- android_raop_callbacks.c
- SpscRing
- TimelineBuffer
- PlayerScreen.kt
- TopBar.kt
- Sidebar.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- LauncherApp
- .debugInfo
- Doorbell.kt
- Tiles.kt
- VideoRenderer
- Context
- TimelineMetrics
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- SystemActions
- HomeAssistant.kt
- DecoderSelector
- audio_decoder.h
- AirPlayService.kt
- NativeBridge
- MainActivity.kt
- Code-Karte Jellydroid (launcher/)
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AppEntry
- HomeButtonService
- native_bridge.cpp
- Sun.kt
- CreatedDecoder
- PlayerController.kt
- VideoPipeline
- JellyfinClient.kt
- Screens.kt
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- .run
- Search.kt
- LauncherApp.kt
- AirPlayActivity
- Bausteine.kt
- DeviceProfile.kt
- Callback
- log
- JellyfinStatus
- .ensure
- Sleep
- AudioConfig

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `AudioOutput` - 30 edges
4. `VideoRenderer` - 30 edges
5. `DelayTracker` - 29 edges
6. `LauncherApp()` - 25 edges
7. `NativeBridge` - 24 edges
8. `ConfigDialog()` - 23 edges
9. `line24()` - 23 edges
10. `LatencyReporter` - 23 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Oberfläche (ui/)` --references--> `ConfigDialog()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `NavRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `StepperRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt

## Import Cycles
- None detected.

## Communities (298 total, 260 thin omitted)

### Community 0 - "OboeCallbacks"
Cohesion: 0.16
Nodes (6): OboeCallbacks, mChannels, mClientGain, mLog, mOwner, mTimeline

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 7 - "SpscRing"
Cohesion: 0.16
Nodes (5): SpscRing, mBuf, mCapacity, mRead, mWrite

### Community 8 - "TimelineBuffer"
Cohesion: 0.10
Nodes (19): TimelineBuffer, mAboveCapSinceNs, MAX_GAP_NS, mChannels, mExpectedPtsNs, mLastTrimBlockNs, mMetrics, mPrimeSilenceFrames (+11 more)

### Community 13 - "PlayerScreen.kt"
Cohesion: 0.08
Nodes (5): Mirror(), Pin(), Screen(), LauncherColors, LauncherType

### Community 14 - "TopBar.kt"
Cohesion: 0.16
Nodes (9): SearchState, appleSpring(), CircleButton(), Clock(), Lupe(), SystemCapsule(), TabCapsule(), TabItem() (+1 more)

### Community 15 - "Sidebar.kt"
Cohesion: 0.06
Nodes (67): NetInfo, Kind, Ethernet, None, Wifi, readNet(), HaEntity, qrBitmap() (+59 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (27): audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS (+19 more)

### Community 18 - "AudioOutput"
Cohesion: 0.12
Nodes (14): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+6 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "LauncherApp"
Cohesion: 0.09
Nodes (30): MediaItem, JellyfinState, LocalMarks, ImageCache, RemoteImage(), Badge(), CarouselDots(), ConnectPanel() (+22 more)

### Community 24 - ".debugInfo"
Cohesion: 0.15
Nodes (9): Debug, backlogMs, metrics, tunedCushionMs, Debug, drops, silences, trims (+1 more)

### Community 25 - "Doorbell.kt"
Cohesion: 0.12
Nodes (5): BellButton(), DoorbellCard(), isOk(), okKey(), PressState

### Community 33 - "Context"
Cohesion: 0.25
Nodes (5): Genres, ThemeMode, AUTO, DARK, LIGHT

### Community 36 - "TimelineMetrics"
Cohesion: 0.20
Nodes (5): TimelineMetrics, mDrops, mSilences, mTrims, mUnderruns

### Community 41 - "Overlay.kt"
Cohesion: 0.07
Nodes (4): PlayerActivity, OverlayOwner, OverlayWindow, Pal

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.10
Nodes (15): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+7 more)

### Community 45 - "DelayTracker"
Cohesion: 0.09
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LatencyReporter"
Cohesion: 0.11
Nodes (16): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+8 more)

### Community 50 - "SystemActions"
Cohesion: 0.16
Nodes (3): SystemActions, DefaultSidebarActions, close()

### Community 51 - "HomeAssistant.kt"
Cohesion: 0.15
Nodes (7): HaStatus, AuthFailed, Connecting, Error, Off, Ready, set

### Community 55 - "audio_decoder.h"
Cohesion: 0.11
Nodes (14): buildAlacAtomCookie(), buildAlacMagicCookie(), CodecConfig, aacProfile, channels, csd, csdLen, codecConfig() (+6 more)

### Community 58 - "MainActivity.kt"
Cohesion: 0.14
Nodes (3): MainActivity, OnBackPressedCallback, NavKeys

### Community 60 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.08
Nodes (19): paintGlow(), paintGlowLight(), refresh(), SidebarController, SideView, Ha, Main, Settings (+11 more)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.16
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.18
Nodes (25): LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, AirPlayPage(), Choice() (+17 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "AppEntry"
Cohesion: 0.10
Nodes (4): AirPlay, AppEntry, AppRepository, MediaActions

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.20
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 94 - "Screens.kt"
Cohesion: 0.11
Nodes (7): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen()

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 126 - "Search.kt"
Cohesion: 0.08
Nodes (4): glass(), AppMenu(), MenuOption, sp()

### Community 206 - "Bausteine.kt"
Cohesion: 0.09
Nodes (37): BottomBar(), EpisodesPanel(), F, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY (+29 more)

### Community 293 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 296 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

## Knowledge Gaps
- **172 isolated node(s):** `DARK`, `LIGHT`, `AUTO`, `Loading`, `LoggedOut` (+167 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 717 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **260 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `OboeCallbacks`, `TimelineMetrics`, `SpscRing`, `.openLocked`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `.debugInfo`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `VideoRenderer` (e.g. with `onCreate()` and `DecoderSelector`) actually correct?**
  _`VideoRenderer` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DARK`, `LIGHT`, `AUTO` to the rest of the system?**
  _172 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `AudioConfig`, `android_raop_callbacks.c`, `TimelineBuffer`, `audio_decoder.h`, `AudioDebugData`, `CreatedDecoder`, `LatencyReporter`, `AudioOutput`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `AudioOutput` connect `AudioOutput` to `OboeCallbacks`, `TimelineBuffer`, `.openLocked`, `audio_decoder.h`, `AudioEngine`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._