# Graph Report - launcher  (2026-12-08)

## Corpus Check
- 88 files · ~82,666 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)
- WARNING: 23 of 115 files seen (20%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1755 nodes · 3720 edges · 304 communities (40 shown, 264 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 211 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `de095d09`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- OboeCallbacks
- android_raop_callbacks.c
- SpscRing
- TimelineBuffer
- SidebarMain.kt
- .run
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
- HomeAssistant.kt
- TimelineMetrics
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- SystemActions
- TopBar.kt
- DecoderSelector
- audio_decoder.h
- RemoteImage.kt
- NativeBridge
- HomeButtonService
- SidebarActions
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
- Icons.kt
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- MainActivity.kt
- Search.kt
- PlayerActivity.kt
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- MainView
- ServiceKeeper.kt
- JellyfinStatus
- AudioConfig
- SideView
- Sleep
- Qr.kt
- JellydroidApp
- HaFilter

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `MainView()` - 32 edges
4. `AudioOutput` - 30 edges
5. `VideoRenderer` - 30 edges
6. `DelayTracker` - 29 edges
7. `line24()` - 26 edges
8. `LauncherApp()` - 25 edges
9. `ConfigDialog()` - 25 edges
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Oberfläche (ui/)` --references--> `okKey()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LongPress.kt

## Import Cycles
- None detected.

## Communities (304 total, 264 thin omitted)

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

### Community 13 - "SidebarMain.kt"
Cohesion: 0.07
Nodes (3): isOk(), okKey(), PressState

### Community 15 - "Sidebar.kt"
Cohesion: 0.12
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
Cohesion: 0.06
Nodes (44): paintGlow(), paintGlowLight(), MediaItem, JellyfinState, refresh(), LocalMarks, AppMenu(), MenuOption (+36 more)

### Community 24 - ".debugInfo"
Cohesion: 0.15
Nodes (9): Debug, backlogMs, metrics, tunedCushionMs, Debug, drops, silences, trims (+1 more)

### Community 25 - "Doorbell.kt"
Cohesion: 0.12
Nodes (4): BellButton(), DoorbellCard(), LauncherColors, LauncherType

### Community 29 - "BtAudio"
Cohesion: 0.12
Nodes (5): BootReceiver, BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "HomeAssistant.kt"
Cohesion: 0.15
Nodes (7): HaStatus, AuthFailed, Connecting, Error, Off, Ready, set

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
Nodes (11): SystemActions, MediaActions, SearchState, appleSpring(), CircleButton(), Clock(), Lupe(), SystemCapsule() (+3 more)

### Community 55 - "audio_decoder.h"
Cohesion: 0.11
Nodes (14): buildAlacAtomCookie(), buildAlacMagicCookie(), CodecConfig, aacProfile, channels, csd, csdLen, codecConfig() (+6 more)

### Community 56 - "RemoteImage.kt"
Cohesion: 0.08
Nodes (5): AirPlayState, Genres, RemoteImage(), AvatarFile, rememberAvatar()

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.10
Nodes (9): MdnsService, NsdServiceManager, RegistrationListener, NetInfo, Kind, Ethernet, None, Wifi (+1 more)

### Community 63 - "LogSink"
Cohesion: 0.16
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.09
Nodes (37): LauncherConfig, ThemeMode, AUTO, DARK, LIGHT, JellyfinApp, JellyfinApps, Places (+29 more)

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
Cohesion: 0.22
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 94 - "Icons.kt"
Cohesion: 0.23
Nodes (33): LeadingGlyph(), AirPlayIcon(), BackIcon(), BellIcon(), BluetoothIcon(), BulbIcon(), CheckIcon(), ChevronDownIcon() (+25 more)

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 109 - "MainActivity.kt"
Cohesion: 0.14
Nodes (3): MainActivity, OnBackPressedCallback, NavKeys

### Community 205 - "AirPlayActivity"
Cohesion: 0.13
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.13
Nodes (18): ImageCache, BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), ms(), NextCard() (+10 more)

### Community 208 - "MainView"
Cohesion: 0.27
Nodes (11): AudioView(), ChoiceRow(), EditState, MainView(), ResizeHandle(), SideList(), SidePill(), SideTile() (+3 more)

### Community 293 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 297 - "SideView"
Cohesion: 0.29
Nodes (7): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi

### Community 298 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 303 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

## Knowledge Gaps
- **174 isolated node(s):** `Error`, `Loading`, `LoggedOut`, `Ready`, `WaitingForCode` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 728 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **264 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `OboeCallbacks`, `TimelineMetrics`, `SpscRing`, `.openLocked`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `.debugInfo`?**
  _High betweenness centrality (0.052) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `MainView()` (e.g. with `Sidebar()` and `disp()`) actually correct?**
  _`MainView()` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Error`, `Loading`, `LoggedOut` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `VideoRenderer` connect `VideoRenderer` to `DecoderSelector`, `AirPlayService.kt`, `VideoPipeline`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `AudioOutput` connect `AudioOutput` to `OboeCallbacks`, `.openLocked`, `TimelineBuffer`, `audio_decoder.h`, `AudioEngine`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._