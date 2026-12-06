# Graph Report - launcher  (2026-12-06)

## Corpus Check
- 85 files · ~78,584 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)
- WARNING: 23 of 112 files seen (21%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1682 nodes · 3442 edges · 301 communities (39 shown, 262 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 187 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `71a4ca08`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- OboeCallbacks
- android_raop_callbacks.c
- SpscRing
- TimelineBuffer
- PlayerScreen.kt
- Sidebar.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- LauncherApp
- .debugInfo
- Doorbell.kt
- Icons.kt
- VideoRenderer
- getvalue
- TimelineMetrics
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- SystemActions
- HaStatus
- DecoderSelector
- audio_decoder.h
- RemoteImage.kt
- NativeBridge
- MainActivity.kt
- Code-Karte Jellydroid (launcher/)
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AppEntry
- AirPlayService.kt
- native_bridge.cpp
- Sun.kt
- CreatedDecoder
- PlayerController.kt
- VideoPipeline
- JellyfinClient.kt
- readNet
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- .run
- Search.kt
- Avatar.kt
- AirPlayActivity.kt
- Bausteine.kt
- DeviceProfile.kt
- Callback
- PlayerActivity.kt
- JellyfinState.kt
- MainView
- MainActivity
- Qr.kt
- PlayerActivity
- HaFilter

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `AudioOutput` - 30 edges
4. `VideoRenderer` - 30 edges
5. `DelayTracker` - 29 edges
6. `LauncherApp()` - 25 edges
7. `NativeBridge` - 24 edges
8. `ConfigDialog()` - 23 edges
9. `LatencyReporter` - 23 edges
10. `line24()` - 23 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Oberfläche (ui/)` --references--> `ConfigDialog()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `NavRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `StepperRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `ToggleRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt

## Import Cycles
- None detected.

## Communities (301 total, 262 thin omitted)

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

### Community 15 - "Sidebar.kt"
Cohesion: 0.13
Nodes (23): HaEntity, BackHeader(), DeviceTile(), disp(), fmtTemp(), HaView(), HeatTile(), HeatTrack() (+15 more)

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
Cohesion: 0.08
Nodes (29): MediaItem, JellyfinState, LocalMarks, MediaActions, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow() (+21 more)

### Community 24 - ".debugInfo"
Cohesion: 0.15
Nodes (9): Debug, backlogMs, metrics, tunedCushionMs, Debug, drops, silences, trims (+1 more)

### Community 25 - "Doorbell.kt"
Cohesion: 0.12
Nodes (3): glass(), BellButton(), DoorbellCard()

### Community 29 - "Icons.kt"
Cohesion: 0.23
Nodes (29): AirPlayIcon(), BackIcon(), BellIcon(), BulbIcon(), CheckIcon(), ChevronDownIcon(), ChevronLeftIcon(), ChevronRightIcon() (+21 more)

### Community 33 - "getvalue"
Cohesion: 0.11
Nodes (7): AirPlayState, Genres, ThemeMode, AUTO, DARK, LIGHT, set

### Community 36 - "TimelineMetrics"
Cohesion: 0.20
Nodes (5): TimelineMetrics, mDrops, mSilences, mTrims, mUnderruns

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
Cohesion: 0.11
Nodes (12): SystemActions, DefaultSidebarActions, close(), SearchState, appleSpring(), CircleButton(), Clock(), Lupe() (+4 more)

### Community 51 - "HaStatus"
Cohesion: 0.33
Nodes (6): HaStatus, AuthFailed, Connecting, Error, Off, Ready

### Community 55 - "audio_decoder.h"
Cohesion: 0.11
Nodes (14): buildAlacAtomCookie(), buildAlacMagicCookie(), CodecConfig, aacProfile, channels, csd, csdLen, codecConfig() (+6 more)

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
Cohesion: 0.09
Nodes (12): AirPlay, AppEntry, AppRepository, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle() (+4 more)

### Community 69 - "AirPlayService.kt"
Cohesion: 0.05
Nodes (7): onBind(), onCreate(), AudioConfig, AudioRenderer, BootReceiver, HomeButtonService, ServiceKeeper

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 83 - "PlayerController.kt"
Cohesion: 0.09
Nodes (5): Quality, Sleep, At, EndOfMedium, Off

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.20
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 94 - "readNet"
Cohesion: 0.22
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 126 - "Search.kt"
Cohesion: 0.06
Nodes (6): AppMenu(), MenuOption, sp(), isOk(), okKey(), PressState

### Community 205 - "AirPlayActivity.kt"
Cohesion: 0.17
Nodes (4): AirPlayActivity, Mirror(), Pin(), Screen()

### Community 206 - "Bausteine.kt"
Cohesion: 0.09
Nodes (38): BottomBar(), EpisodesPanel(), F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL (+30 more)

### Community 293 - "JellyfinState.kt"
Cohesion: 0.14
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 295 - "MainView"
Cohesion: 0.36
Nodes (3): MainView(), SettingsView(), SidebarActions

### Community 300 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

## Knowledge Gaps
- **173 isolated node(s):** `Off`, `EndOfMedium`, `At`, `HIDDEN`, `PLAY` (+168 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 719 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **262 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AudioEngine` connect `AudioEngine` to `AudioConfig`, `android_raop_callbacks.c`, `TimelineBuffer`, `audio_decoder.h`, `AudioDebugData`, `CreatedDecoder`, `LatencyReporter`, `AudioOutput`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `VideoRenderer` (e.g. with `onCreate()` and `DecoderSelector`) actually correct?**
  _`VideoRenderer` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Off`, `EndOfMedium`, `At` to the rest of the system?**
  _173 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `TimelineBuffer` connect `TimelineBuffer` to `OboeCallbacks`, `TimelineMetrics`, `SpscRing`, `.openLocked`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `.debugInfo`?**
  _High betweenness centrality (0.043) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `VideoRenderer` connect `VideoRenderer` to `DecoderSelector`, `AirPlayService.kt`, `VideoPipeline`?**
  _High betweenness centrality (0.043) - this node is a cross-community bridge._