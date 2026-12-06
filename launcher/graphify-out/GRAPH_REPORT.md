# Graph Report - launcher  (2026-12-06)

## Corpus Check
- 78 files · ~68,321 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)
- WARNING: 23 of 105 files seen (22%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1532 nodes · 2972 edges · 299 communities (37 shown, 262 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 154 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ee47de50`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- OboeCallbacks
- android_raop_callbacks.c
- SpscRing
- TimelineBuffer
- Sidebar.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- RemoteImage.kt
- Composable
- .debugInfo
- Doorbell.kt
- appleSpring
- VideoRenderer
- remember
- TimelineMetrics
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- SystemActions
- HomeAssistant.kt
- DecoderSelector
- CodecConfig
- AirPlayService.kt
- NativeBridge
- MainActivity.kt
- LauncherApp
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AppEntry
- HomeButtonService
- native_bridge.cpp
- getvalue
- Sun.kt
- CreatedDecoder
- VideoPipeline
- JellyfinClient.kt
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- .run
- Avatar.kt
- AirPlayActivity
- RowTopBringIntoView
- background
- Code-Karte Jellydroid (launcher/)
- HaStatus
- JellyfinStatus
- LocalMarks
- _audio_process
- AudioConfig
- .onCreate

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `AudioOutput` - 30 edges
4. `VideoRenderer` - 30 edges
5. `DelayTracker` - 29 edges
6. `LauncherApp()` - 27 edges
7. `NativeBridge` - 24 edges
8. `LatencyReporter` - 23 edges
9. `_get_env()` - 23 edges
10. `RaopCallbackHandler` - 22 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Oberfläche (ui/)` --references--> `okKey()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LongPress.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt

## Import Cycles
- None detected.

## Communities (299 total, 262 thin omitted)

### Community 0 - "OboeCallbacks"
Cohesion: 0.12
Nodes (6): OboeCallbacks, mChannels, mClientGain, mLog, mOwner, mTimeline

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (29): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_remote_control_id(), _audio_set_client_volume() (+21 more)

### Community 7 - "SpscRing"
Cohesion: 0.16
Nodes (5): SpscRing, mBuf, mCapacity, mRead, mWrite

### Community 8 - "TimelineBuffer"
Cohesion: 0.10
Nodes (19): TimelineBuffer, mAboveCapSinceNs, MAX_GAP_NS, mChannels, mExpectedPtsNs, mLastTrimBlockNs, mMetrics, mPrimeSilenceFrames (+11 more)

### Community 15 - "Sidebar.kt"
Cohesion: 0.05
Nodes (59): NetInfo, Kind, Ethernet, None, Wifi, readNet(), HaEntity, qrBitmap() (+51 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (27): audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS (+19 more)

### Community 18 - "AudioOutput"
Cohesion: 0.11
Nodes (14): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+6 more)

### Community 23 - "Composable"
Cohesion: 0.18
Nodes (22): MediaItem, JellyfinState, Badge(), CloseButton(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen() (+14 more)

### Community 24 - ".debugInfo"
Cohesion: 0.15
Nodes (9): Debug, backlogMs, metrics, tunedCushionMs, Debug, drops, silences, trims (+1 more)

### Community 25 - "Doorbell.kt"
Cohesion: 0.15
Nodes (4): BellButton(), DoorbellCard(), LauncherColors, LauncherType

### Community 29 - "appleSpring"
Cohesion: 0.21
Nodes (12): NavKeys, CarouselDots(), SearchState, appleSpring(), CircleButton(), Clock(), Lupe(), SystemCapsule() (+4 more)

### Community 33 - "remember"
Cohesion: 0.25
Nodes (3): isOk(), okKey(), PressState

### Community 36 - "TimelineMetrics"
Cohesion: 0.20
Nodes (5): TimelineMetrics, mDrops, mSilences, mTrims, mUnderruns

### Community 41 - "Overlay.kt"
Cohesion: 0.09
Nodes (9): OverlayOwner, OverlayWindow, SidebarController, SideView, Ha, Main, Settings, Wifi (+1 more)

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
Cohesion: 0.10
Nodes (19): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+11 more)

### Community 50 - "SystemActions"
Cohesion: 0.11
Nodes (3): SystemActions, MediaActions, DefaultSidebarActions

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 58 - "MainActivity.kt"
Cohesion: 0.12
Nodes (4): BootReceiver, MainActivity, OnBackPressedCallback, ServiceKeeper

### Community 60 - "LauncherApp"
Cohesion: 0.16
Nodes (7): paintGlow(), paintGlowLight(), AppMenu(), MenuOption, sp(), HeroBackdrop(), LauncherApp()

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.16
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.15
Nodes (25): LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, AirPlayPage(), Choice() (+17 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "AppEntry"
Cohesion: 0.10
Nodes (11): AppEntry, AppRepository, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp() (+3 more)

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 73 - "getvalue"
Cohesion: 0.16
Nodes (7): AirPlayState, Genres, ThemeMode, AUTO, DARK, LIGHT, Pal

### Community 78 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.22
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "RowTopBringIntoView"
Cohesion: 0.28
Nodes (4): MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 208 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.25
Nodes (7): AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Home Assistant (home/), Medien (jellyfin/), Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)

### Community 232 - "HaStatus"
Cohesion: 0.33
Nodes (6): HaStatus, AuthFailed, Connecting, Error, Off, Ready

### Community 293 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

## Knowledge Gaps
- **161 isolated node(s):** `Error`, `Loading`, `LoggedOut`, `Ready`, `WaitingForCode` (+156 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 679 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **262 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `OboeCallbacks`, `TimelineMetrics`, `SpscRing`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `LatencyReporter`, `AudioEngine`, `AudioOutput`, `.debugInfo`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `VideoRenderer` (e.g. with `onCreate()` and `DecoderSelector`) actually correct?**
  _`VideoRenderer` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Error`, `Loading`, `LoggedOut` to the rest of the system?**
  _161 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `OboeCallbacks` be split into smaller, more focused modules?**
  _Cohesion score 0.12105263157894737 - nodes in this community are weakly interconnected._
- **Why does `DecoderSelector` connect `DecoderSelector` to `VideoRenderer`, `VideoPipeline`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.06184012066365008 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `AudioConfig`, `_audio_process`, `TimelineBuffer`, `audio_decoder.h`, `AudioDebugData`, `CreatedDecoder`, `LatencyReporter`, `AudioOutput`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._