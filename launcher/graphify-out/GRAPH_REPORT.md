# Graph Report - launcher  (2026-12-07)

## Corpus Check
- 88 files · ~82,458 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)
- WARNING: 23 of 115 files seen (20%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1754 nodes · 3716 edges · 300 communities (43 shown, 257 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4253ea5f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- OboeCallbacks
- android_raop_callbacks.c
- SpscRing
- TimelineBuffer
- SidebarMain.kt
- Sidebar.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- LauncherApp
- .debugInfo
- Doorbell.kt
- BtAudio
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
- CodecConfig
- RemoteImage.kt
- NativeBridge
- HomeButtonService
- Backdrop.kt
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AppEntry
- AirPlayService.kt
- native_bridge.cpp
- F
- Sun.kt
- CreatedDecoder
- PlayerController.kt
- VideoPipeline
- JellyfinClient.kt
- Bausteine.kt
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- PlayerActivity.kt
- Search.kt
- Code-Karte Jellydroid (launcher/)
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- SideView
- JellyfinStatus
- Debug
- AudioConfig
- ThemeMode
- Sleep
- DoorbellCard

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `MainView()` - 32 edges
4. `AudioOutput` - 30 edges
5. `VideoRenderer` - 30 edges
6. `DelayTracker` - 29 edges
7. `line24()` - 26 edges
8. `ConfigDialog()` - 25 edges
9. `LauncherApp()` - 25 edges
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Oberfläche (ui/)` --references--> `ConfigDialog()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `NavRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt
- `Oberfläche (ui/)` --references--> `StepperRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/ConfigScreen.kt

## Import Cycles
- None detected.

## Communities (300 total, 257 thin omitted)

### Community 0 - "OboeCallbacks"
Cohesion: 0.12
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

### Community 13 - "SidebarMain.kt"
Cohesion: 0.06
Nodes (4): TileGrid(), isOk(), okKey(), PressState

### Community 15 - "Sidebar.kt"
Cohesion: 0.06
Nodes (71): HaEntity, qrBitmap(), BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaFilter (+63 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (27): audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS (+19 more)

### Community 18 - "AudioOutput"
Cohesion: 0.11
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
Cohesion: 0.09
Nodes (4): glass(), Pal, LauncherColors, LauncherType

### Community 29 - "BtAudio"
Cohesion: 0.12
Nodes (5): BootReceiver, BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "getvalue"
Cohesion: 0.15
Nodes (3): AirPlayState, Genres, set

### Community 36 - "TimelineMetrics"
Cohesion: 0.20
Nodes (5): TimelineMetrics, mDrops, mSilences, mTrims, mUnderruns

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.10
Nodes (15): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+7 more)

### Community 45 - "DelayTracker"
Cohesion: 0.08
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LatencyReporter"
Cohesion: 0.13
Nodes (14): LatencyReporter, mHeld, mLogging, mMaxNs, mMaxUs, mMeanUs, mMinNs, mN (+6 more)

### Community 50 - "SystemActions"
Cohesion: 0.12
Nodes (11): SystemActions, DefaultSidebarActions, SearchState, appleSpring(), CircleButton(), Clock(), Lupe(), SystemCapsule() (+3 more)

### Community 51 - "HaStatus"
Cohesion: 0.33
Nodes (6): HaStatus, AuthFailed, Connecting, Error, Off, Ready

### Community 55 - "CodecConfig"
Cohesion: 0.17
Nodes (11): buildAlacAtomCookie(), buildAlacMagicCookie(), CodecConfig, aacProfile, channels, csd, csdLen, codecConfig() (+3 more)

### Community 56 - "RemoteImage.kt"
Cohesion: 0.12
Nodes (4): ImageCache, RemoteImage(), AvatarFile, rememberAvatar()

### Community 60 - "Backdrop.kt"
Cohesion: 0.24
Nodes (3): paintGlow(), paintGlowLight(), Hintergrund und Leiste (glass/)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.10
Nodes (9): MdnsService, NsdServiceManager, RegistrationListener, NetInfo, Kind, Ethernet, None, Wifi (+1 more)

### Community 63 - "LogSink"
Cohesion: 0.18
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.12
Nodes (27): LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, SidebarTiles, AirPlayPage() (+19 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "AppEntry"
Cohesion: 0.08
Nodes (12): AirPlay, AppEntry, AppRepository, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle() (+4 more)

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 73 - "F"
Cohesion: 0.14
Nodes (12): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+4 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.15
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 94 - "Bausteine.kt"
Cohesion: 0.42
Nodes (9): CloseButton(), IconButton(), inputFrame(), LeadingGlyph(), PillButton(), SelectChip(), splitGlyph(), StepperValue() (+1 more)

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 109 - "PlayerActivity.kt"
Cohesion: 0.05
Nodes (7): SetupImport, JellydroidApp, MainActivity, OnBackPressedCallback, NavKeys, PlayerActivity, ServiceKeeper

### Community 126 - "Search.kt"
Cohesion: 0.07
Nodes (6): Mirror(), Pin(), Screen(), AppMenu(), MenuOption, sp()

### Community 198 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.20
Nodes (9): refresh(), AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18), Home Assistant (home/), Medien (jellyfin/) (+1 more)

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.15
Nodes (17): BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), ms(), NextCard(), OptionRow() (+9 more)

### Community 208 - "SideView"
Cohesion: 0.25
Nodes (8): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi, Sidebar (sidebar/)

### Community 293 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 295 - "Debug"
Cohesion: 0.29
Nodes (5): Debug, held, maxUs, meanUs, audio_engine_get_debug()

### Community 297 - "ThemeMode"
Cohesion: 0.50
Nodes (4): ThemeMode, AUTO, DARK, LIGHT

### Community 298 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

## Knowledge Gaps
- **174 isolated node(s):** `Main`, `Settings`, `Wifi`, `Ha`, `Audio` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 728 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **257 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `OboeCallbacks`, `TimelineMetrics`, `SpscRing`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `LatencyReporter`, `AudioEngine`, `AudioOutput`, `.debugInfo`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `MainView()` (e.g. with `Sidebar()` and `disp()`) actually correct?**
  _`MainView()` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Main`, `Settings`, `Wifi` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `OboeCallbacks` be split into smaller, more focused modules?**
  _Cohesion score 0.12105263157894737 - nodes in this community are weakly interconnected._
- **Why does `LatencyReporter` connect `LatencyReporter` to `AudioEngine`, `audio_decoder.h`, `MediaCodecDecoder`, `Debug`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `AudioConfig`, `android_raop_callbacks.c`, `Debug`, `TimelineBuffer`, `audio_decoder.h`, `AudioDebugData`, `CreatedDecoder`, `LatencyReporter`, `AudioOutput`?**
  _High betweenness centrality (0.030) - this node is a cross-community bridge._