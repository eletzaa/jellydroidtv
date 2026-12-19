# Graph Report - launcher  (2026-12-19)

## Corpus Check
- 91 files · ~87,975 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)

## Summary
- 1830 nodes · 4045 edges · 294 communities (35 shown, 259 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 225 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `37f21f00`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Sidebar.kt
- android_raop_callbacks.c
- PlayerScreen.kt
- TimelineBuffer
- .run
- Sun.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- LauncherApp
- keyeventtype
- BtAudio
- VideoRenderer
- AppEntry
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- Sidebar.kt
- CodecConfig
- NativeBridge
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AirPlayService.kt
- native_bridge.cpp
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
- getvalue
- background
- SideView
- JellyfinStatus
- JellydroidApp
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
9. `ConfigDialog()` - 24 edges
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt
- `Oberfläche (ui/)` --references--> `PillButton()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Bausteine.kt
- `Oberfläche (ui/)` --references--> `okKey()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LongPress.kt

## Import Cycles
- None detected.

## Communities (294 total, 259 thin omitted)

### Community 0 - "Sidebar.kt"
Cohesion: 0.06
Nodes (75): qrBitmap(), DefaultSidebarActions, BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView() (+67 more)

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

### Community 23 - "LauncherApp"
Cohesion: 0.05
Nodes (45): paintGlow(), paintGlowLight(), MediaItem, JellyfinState, refresh(), LocalMarks, AppMenu(), MenuOption (+37 more)

### Community 24 - "keyeventtype"
Cohesion: 0.33
Nodes (3): isOk(), okKey(), PressState

### Community 29 - "BtAudio"
Cohesion: 0.12
Nodes (5): BootReceiver, BtAudio, Device, ServiceListener, SeenReceiver

### Community 36 - "AppEntry"
Cohesion: 0.05
Nodes (24): AppEntry, AppRepository, SystemActions, MediaActions, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge() (+16 more)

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

### Community 52 - "Sidebar.kt"
Cohesion: 0.09
Nodes (3): Places, LauncherColors, LauncherType

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 61 - "HaPrefs"
Cohesion: 0.05
Nodes (25): HaPrefs, AuthExpired, HaEntity, HaStatus, AuthFailed, Connecting, Error, Off (+17 more)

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

### Community 69 - "AirPlayService.kt"
Cohesion: 0.05
Nodes (7): AirPlay, onBind(), onCreate(), AudioConfig, AudioRenderer, HomeButtonService, ServiceKeeper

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
Cohesion: 0.26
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

### Community 295 - "getvalue"
Cohesion: 0.13
Nodes (7): Genres, ThemeMode, AUTO, DARK, LIGHT, AvatarFile, rememberAvatar()

### Community 297 - "SideView"
Cohesion: 0.29
Nodes (7): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi

### Community 299 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 308 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 309 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

## Knowledge Gaps
- **174 isolated node(s):** `HIDDEN`, `PLAY`, `TIMELINE`, `SKIP`, `NEXT_GO` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 741 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **259 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `DelayTracker`, `LatencyReporter`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **What connects `HIDDEN`, `PLAY`, `TIMELINE` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Sidebar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06210215804999224 - nodes in this community are weakly interconnected._
- **Why does `MediaCodecDecoder` connect `LatencyReporter` to `TimelineBuffer`, `audio_decoder.h`, `MediaCodecDecoder`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `android_raop_callbacks.c`, `TimelineBuffer`, `AudioOutput`, `audio_decoder.h`, `LatencyReporter`, `AudioConfig`, `CreatedDecoder`, `AudioDebugData`?**
  _High betweenness centrality (0.027) - this node is a cross-community bridge._
- **Should `PlayerScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09176788124156546 - nodes in this community are weakly interconnected._