# Graph Report - launcher  (2026-12-19)

## Corpus Check
- 92 files · ~87,769 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)

## Summary
- 1829 nodes · 4054 edges · 302 communities (40 shown, 262 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 226 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8a06a05e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MusicFullscreen
- android_raop_callbacks.c
- Dropdown.kt
- TimelineBuffer
- Screens.kt
- .run
- Sidebar.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- LauncherApp
- RemoteImage.kt
- MusicUi.kt
- BtAudio
- VideoRenderer
- getvalue
- Tiles.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- SystemActions
- SidebarMain.kt
- CodecConfig
- LauncherApp.kt
- NativeBridge
- HomeButtonService
- Context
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
- SidebarTiles
- AirPlay-Empfänger (Modul `airplay`)
- RaopCallbackHandler
- AudioDebugData
- MainActivity.kt
- Search.kt
- PlayerActivity.kt
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- HaStatus
- ServiceKeeper.kt
- JellyfinStatus
- DoorbellCard
- AudioConfig
- SideView
- Sleep
- ReceiverPower.kt
- JellydroidApp

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `MainView()` - 32 edges
4. `AudioOutput` - 30 edges
5. `VideoRenderer` - 30 edges
6. `DelayTracker` - 29 edges
7. `LauncherApp()` - 27 edges
8. `line24()` - 26 edges
9. `HaPrefs` - 24 edges
10. `ConfigDialog()` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Oberfläche (ui/)` --references--> `DropdownList()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt
- `Oberfläche (ui/)` --references--> `DropdownRow()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt
- `Oberfläche (ui/)` --references--> `revealAbove()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt

## Import Cycles
- None detected.

## Communities (302 total, 262 thin omitted)

### Community 0 - "MusicFullscreen"
Cohesion: 0.08
Nodes (24): paintGlow(), paintGlowLight(), HaEntity, refresh(), Music, BarButton(), blurred(), Cover() (+16 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 7 - "Dropdown.kt"
Cohesion: 0.19
Nodes (8): S, DropdownList(), DropdownOption(), DropdownRow(), Dropdowns, DropdownValue(), revealAbove(), toPx()

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "Screens.kt"
Cohesion: 0.12
Nodes (7): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen()

### Community 15 - "Sidebar.kt"
Cohesion: 0.05
Nodes (84): NetInfo, Kind, Ethernet, None, Wifi, readNet(), qrBitmap(), BackHeader() (+76 more)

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
Cohesion: 0.10
Nodes (36): MediaItem, JellyfinState, LocalMarks, AppMenu(), MenuOption, sp(), Badge(), CarouselDots() (+28 more)

### Community 25 - "MusicUi.kt"
Cohesion: 0.07
Nodes (3): isOk(), okKey(), PressState

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "getvalue"
Cohesion: 0.14
Nodes (3): AirPlayState, Genres, set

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

### Community 51 - "SidebarMain.kt"
Cohesion: 0.07
Nodes (4): glass(), Pal, density(), MusicCapsule()

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 56 - "LauncherApp.kt"
Cohesion: 0.10
Nodes (6): AvatarFile, rememberAvatar(), MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 60 - "Context"
Cohesion: 0.16
Nodes (5): ThemeMode, AUTO, DARK, LIGHT, AppFonts

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.14
Nodes (5): startCodec(), LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.13
Nodes (34): LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, bleed(), CloseButton() (+26 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "AppEntry"
Cohesion: 0.09
Nodes (4): AirPlay, AppEntry, AppRepository, MediaActions

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 73 - "F"
Cohesion: 0.14
Nodes (12): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+4 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.25
Nodes (6): CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "JellyfinClient.kt"
Cohesion: 0.22
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 107 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 109 - "MainActivity.kt"
Cohesion: 0.15
Nodes (3): MainActivity, OnBackPressedCallback, NavKeys

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.16
Nodes (19): BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow(), ms(), NextCard() (+11 more)

### Community 208 - "HaStatus"
Cohesion: 0.33
Nodes (6): HaStatus, AuthFailed, Connecting, Error, Off, Ready

### Community 293 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 297 - "SideView"
Cohesion: 0.29
Nodes (7): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi

### Community 298 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 300 - "ReceiverPower.kt"
Cohesion: 0.23
Nodes (3): BootReceiver, ReceiverPower, BroadcastReceiver

## Knowledge Gaps
- **174 isolated node(s):** `Off`, `Connecting`, `Ready`, `AuthFailed`, `Error` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 740 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **262 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LatencyReporter` connect `LatencyReporter` to `AudioEngine`, `audio_decoder.h`, `MediaCodecDecoder`, `LogSink`?**
  _High betweenness centrality (0.043) - this node is a cross-community bridge._
- **What connects `Off`, `Connecting`, `Ready` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MusicFullscreen` be split into smaller, more focused modules?**
  _Cohesion score 0.07610993657505286 - nodes in this community are weakly interconnected._
- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `DelayTracker`, `LatencyReporter`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `AudioEngine` connect `AudioEngine` to `android_raop_callbacks.c`, `TimelineBuffer`, `AudioOutput`, `audio_decoder.h`, `LatencyReporter`, `AudioConfig`, `CreatedDecoder`, `AudioDebugData`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.04463276836158192 - nodes in this community are weakly interconnected._