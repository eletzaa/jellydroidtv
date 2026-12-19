# Graph Report - launcher  (2026-12-19)

## Corpus Check
- 92 files · ~88,402 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)

## Summary
- 1837 nodes · 4068 edges · 308 communities (44 shown, 264 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 227 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ad486333`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Icons.kt
- android_raop_callbacks.c
- PlayerScreen.kt
- TimelineBuffer
- .run
- Sidebar.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- Composable
- Code-Karte Jellydroid (launcher/)
- MusicUi.kt
- BtAudio
- VideoRenderer
- HomeAssistant.kt
- Composable
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- DefaultSidebarActions
- MainView
- CodecConfig
- LauncherApp
- NativeBridge
- HomeButtonService
- appleSpring
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- AppEntry
- AirPlayService.kt
- native_bridge.cpp
- SystemActions
- MediaActions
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
- RemoteImage.kt
- DeviceProfile.kt
- Services
- ServiceKeeper.kt
- readNet
- getvalue
- SideView
- Qr.kt
- JellyfinStatus
- ReceiverPower.kt
- JellydroidApp
- LocalMarks
- LongPress.kt
- ThemeMode
- DoorbellCard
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
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt

## Import Cycles
- None detected.

## Communities (308 total, 264 thin omitted)

### Community 0 - "Icons.kt"
Cohesion: 0.08
Nodes (49): HaEntity, Music, BarButton(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen(), MusicTimeline() (+41 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 7 - "PlayerScreen.kt"
Cohesion: 0.09
Nodes (3): Dropdowns, LauncherColors, LauncherType

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 15 - "Sidebar.kt"
Cohesion: 0.08
Nodes (7): Sun, FollowLauncherTheme(), HaFilter, All, Light, Switch, S

### Community 16 - "MdiIcons.kt"
Cohesion: 0.11
Nodes (4): MdiIcons, AppFonts, AvatarFile, rememberAvatar()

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
Cohesion: 0.16
Nodes (23): MediaItem, JellyfinState, PillButton(), splitGlyph(), Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow() (+15 more)

### Community 24 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.11
Nodes (12): paintGlow(), paintGlowLight(), refresh(), AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18) (+4 more)

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "HomeAssistant.kt"
Cohesion: 0.14
Nodes (9): HaStatus, AuthFailed, Connecting, Error, Off, Ready, prefs(), set (+1 more)

### Community 36 - "Composable"
Cohesion: 0.29
Nodes (16): DeviceTile(), disp(), fmtTemp(), HaView(), HeatTile(), HeatTrack(), LightDetail(), ListRow() (+8 more)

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

### Community 50 - "DefaultSidebarActions"
Cohesion: 0.16
Nodes (6): DefaultSidebarActions, SettingsView(), Sidebar(), SidebarActions, ViewColumn(), WifiView()

### Community 52 - "MainView"
Cohesion: 0.26
Nodes (13): BackHeader(), txt(), AudioView(), ChoiceRow(), EditState, MainView(), ResizeHandle(), SideList() (+5 more)

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 56 - "LauncherApp"
Cohesion: 0.17
Nodes (9): AppMenu(), MenuOption, sp(), HeroBackdrop(), LauncherApp(), MinimalBringIntoView, MinimalScroll(), RowSnapScroll() (+1 more)

### Community 60 - "appleSpring"
Cohesion: 0.29
Nodes (11): SearchState, appleSpring(), CircleButton(), Clock(), density(), Lupe(), MusicCapsule(), SystemCapsule() (+3 more)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.14
Nodes (5): startCodec(), LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.12
Nodes (33): LauncherConfig, bleed(), CloseButton(), IconButton(), inputFrame(), SelectChip(), StepperValue(), AirPlayPage() (+25 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "AppEntry"
Cohesion: 0.08
Nodes (12): AirPlay, AppEntry, AppRepository, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle() (+4 more)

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

### Community 206 - "RemoteImage.kt"
Cohesion: 0.07
Nodes (37): ImageCache, RemoteImage(), Sleep, At, EndOfMedium, Off, BottomBar(), EpisodesPanel() (+29 more)

### Community 208 - "Services"
Cohesion: 0.32
Nodes (5): JellyfinApp, JellyfinApps, Places, Services, StreamService

### Community 293 - "readNet"
Cohesion: 0.22
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 297 - "SideView"
Cohesion: 0.29
Nodes (7): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi

### Community 299 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 300 - "ReceiverPower.kt"
Cohesion: 0.23
Nodes (3): BootReceiver, ReceiverPower, BroadcastReceiver

### Community 304 - "LongPress.kt"
Cohesion: 0.60
Nodes (3): isOk(), okKey(), PressState

### Community 305 - "ThemeMode"
Cohesion: 0.50
Nodes (4): ThemeMode, AUTO, DARK, LIGHT

## Knowledge Gaps
- **174 isolated node(s):** `HIDDEN`, `PLAY`, `TIMELINE`, `SKIP`, `NEXT_GO` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 740 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **264 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `DelayTracker`, `LatencyReporter`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **What connects `HIDDEN`, `PLAY`, `TIMELINE` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Icons.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0761904761904762 - nodes in this community are weakly interconnected._
- **Why does `VideoRenderer` connect `VideoRenderer` to `AirPlayService.kt`, `VideoPipeline`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `DelayTracker` connect `DelayTracker` to `TimelineBuffer`, `AudioEngine`, `audio_decoder.h`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Should `PlayerScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09061224489795919 - nodes in this community are weakly interconnected._