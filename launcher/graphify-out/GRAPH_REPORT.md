# Graph Report - launcher  (2026-12-19)

## Corpus Check
- 92 files · ~88,605 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .ttf 9, .xml 8, .properties 2)

## Summary
- 1841 nodes · 4076 edges · 305 communities (42 shown, 263 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 227 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `736fc9bd`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Sidebar.kt
- android_raop_callbacks.c
- Dropdown.kt
- TimelineBuffer
- Discover.kt
- .run
- Sun.kt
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
- AppEntry
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LatencyReporter
- F
- TopBar.kt
- remember
- CodecConfig
- LauncherApp
- NativeBridge
- HomeButtonService
- SystemActions
- HaPrefs
- NsdServiceManager.kt
- LogSink
- ConfigDialog
- AudioConfig
- appleSpring
- AirPlayService.kt
- native_bridge.cpp
- Code-Karte Jellydroid (launcher/)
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
- PlayerScreen.kt
- DeviceProfile.kt
- ServiceKeeper.kt
- Kind
- getvalue
- SideView
- Intent
- JellyfinStatus
- ReceiverPower.kt
- JellydroidApp
- .onReceive
- AudioConfig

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
10. `NativeBridge` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Sidebar (sidebar/)` --references--> `DefaultSidebarActions`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Doorbell.kt
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `HomeButtonService`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/HomeButtonService.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt

## Import Cycles
- None detected.

## Communities (305 total, 263 thin omitted)

### Community 0 - "Sidebar.kt"
Cohesion: 0.06
Nodes (75): NetInfo, readNet(), BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView() (+67 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.06
Nodes (31): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), android_callbacks_update_playback_info(), _audio_get_format(), _audio_process(), _audio_remote_control_id() (+23 more)

### Community 7 - "Dropdown.kt"
Cohesion: 0.09
Nodes (5): S, Dropdowns, isOk(), okKey(), PressState

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "Discover.kt"
Cohesion: 0.10
Nodes (3): LoginField(), primaryAction(), SeerrLoginDialog()

### Community 15 - "Sun.kt"
Cohesion: 0.09
Nodes (6): Sun, qrBitmap(), HaFilter, All, Light, Switch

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
Cohesion: 0.18
Nodes (17): MediaItem, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen(), FeaturedHero() (+9 more)

### Community 24 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.24
Nodes (3): paintGlow(), paintGlowLight(), Hintergrund und Leiste (glass/)

### Community 25 - "MusicUi.kt"
Cohesion: 0.08
Nodes (3): blurred(), LauncherColors, LauncherType

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "HomeAssistant.kt"
Cohesion: 0.14
Nodes (9): HaStatus, AuthFailed, Connecting, Error, Off, Ready, prefs(), set (+1 more)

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

### Community 50 - "F"
Cohesion: 0.14
Nodes (12): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+4 more)

### Community 55 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 56 - "LauncherApp"
Cohesion: 0.18
Nodes (8): AppMenu(), MenuOption, sp(), LauncherApp(), MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 60 - "SystemActions"
Cohesion: 0.11
Nodes (12): SystemActions, DefaultSidebarActions, SearchState, CircleButton(), Clock(), density(), Lupe(), MusicCapsule() (+4 more)

### Community 61 - "HaPrefs"
Cohesion: 0.07
Nodes (16): HaPrefs, AuthExpired, HaEntity, ImageCache, Music, BarButton(), Cover(), CoverButton() (+8 more)

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 63 - "LogSink"
Cohesion: 0.14
Nodes (5): startCodec(), LogSink, mMethod, mObj, mVm

### Community 64 - "ConfigDialog"
Cohesion: 0.10
Nodes (41): LauncherConfig, JellyfinApp, JellyfinApps, Places, Services, StreamService, JellyfinState, bleed() (+33 more)

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "appleSpring"
Cohesion: 0.19
Nodes (10): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen(), appleSpring() (+2 more)

### Community 70 - "native_bridge.cpp"
Cohesion: 0.08
Nodes (42): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+34 more)

### Community 73 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.20
Nodes (9): refresh(), AirPlay (airplay/, eigenes Modul, Prozess :airplay), Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18), Home Assistant (home/), Medien (jellyfin/) (+1 more)

### Community 78 - "CreatedDecoder"
Cohesion: 0.25
Nodes (6): CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 83 - "PlayerController.kt"
Cohesion: 0.09
Nodes (5): Quality, Sleep, At, EndOfMedium, Off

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

### Community 293 - "Kind"
Cohesion: 0.50
Nodes (4): Kind, Ethernet, None, Wifi

### Community 295 - "getvalue"
Cohesion: 0.14
Nodes (7): AirPlayState, Genres, ThemeMode, AUTO, DARK, LIGHT, LocalMarks

### Community 297 - "SideView"
Cohesion: 0.29
Nodes (7): SidebarController, SideView, Audio, Ha, Main, Settings, Wifi

### Community 299 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

## Knowledge Gaps
- **174 isolated node(s):** `HIDDEN`, `PLAY`, `TIMELINE`, `SKIP`, `NEXT_GO` (+169 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 741 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **263 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `DelayTracker`, `LatencyReporter`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **What connects `HIDDEN`, `PLAY`, `TIMELINE` to the rest of the system?**
  _174 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Sidebar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05826065891472868 - nodes in this community are weakly interconnected._
- **Why does `MediaCodecDecoder` connect `LatencyReporter` to `TimelineBuffer`, `audio_decoder.h`, `MediaCodecDecoder`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.05649350649350649 - nodes in this community are weakly interconnected._
- **Why does `DecoderSelector` connect `VideoPipeline` to `VideoRenderer`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **Should `Dropdown.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09274193548387097 - nodes in this community are weakly interconnected._