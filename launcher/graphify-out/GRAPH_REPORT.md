# Graph Report - launcher  (2026-12-31)

## Corpus Check
- 115 files · ~105,133 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2181 nodes · 4977 edges · 317 communities (54 shown, 263 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 277 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f37d2098`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PhoneRemote.kt
- android_dnssd_shim.c
- android_raop_callbacks.c
- .run
- TimelineBuffer
- client.mjs
- HaPrefs
- Sun.kt
- MdiIcons.kt
- AudioEngine
- AudioOutput
- PlayerApi
- Discover.kt
- Sidebar.kt
- RowTopBringIntoView
- BtAudio
- VideoRenderer
- PlayerActivity.kt
- PhoneCommands.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LogSink
- HomeButtonService.kt
- HomeAssistant.kt
- SidebarMain.kt
- Oberfläche (ui/)
- NativeBridge
- PhoneCrypto
- AppEntry
- AirPlayService.kt
- NsdServiceManager.kt
- VideoCast
- AudioConfig
- MainView
- ProfileImage.kt
- native_bridge.cpp
- PhoneServerTest.kt
- PlayerMatch
- log
- WebSocketConn
- PlayerController.kt
- VideoPipeline
- SeerrState.kt
- PhoneHost
- AirPlay-Empfänger (Modul `airplay`)
- .debugInfo
- RaopCallbackHandler
- audio_engine.h
- ConfigScreen.kt
- SystemActions
- readNet
- Updates.kt
- JellyfinStatus
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- MainActivity.kt
- C
- AudioConfig
- Backdrop.kt
- PhoneServer.kt
- PairedPhone
- F
- UpdateDialog
- Code-Karte Jellydroid (launcher/)
- CreatedDecoder
- PairReceiver.kt
- LatencyReporter
- JellydroidApp
- RemoteImage.kt
- ms
- AirPlayVideoActivity.kt
- HaFilter
- audio_engine.h
- CastInfo
- AirPlayVideoActivity
- CodecConfig
- AudioDebugData
- RegistrationListener
- Sleep

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `PhoneCommands` - 38 edges
4. `Text` - 33 edges
5. `MainView()` - 32 edges
6. `AudioOutput` - 30 edges
7. `VideoRenderer` - 30 edges
8. `DelayTracker` - 29 edges
9. `HaPrefs` - 29 edges
10. `line24()` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Oberfläche (ui/)` --references--> `PillButton()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Bausteine.kt
- `Oberfläche (ui/)` --references--> `okKey()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LongPress.kt
- `Oberfläche (ui/)` --references--> `SearchState`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/Search.kt

## Import Cycles
- None detected.

## Communities (317 total, 263 thin omitted)

### Community 0 - "PhoneRemote.kt"
Cohesion: 0.16
Nodes (11): TvName, PairGate, closeForInstaller(), closePage(), dismissHint(), link(), nameChanged(), openForInstaller() (+3 more)

### Community 2 - "android_dnssd_shim.c"
Cohesion: 0.10
Nodes (17): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+9 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.08
Nodes (24): android_callbacks_update_playback_info(), _audio_get_format(), _audio_remote_control_id(), _audio_set_client_volume(), _audio_set_coverart(), _audio_set_metadata(), _audio_set_progress(), _audio_set_volume() (+16 more)

### Community 8 - "TimelineBuffer"
Cohesion: 0.06
Nodes (29): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, mAboveCapSinceNs, MAX_GAP_NS (+21 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): b64(), connect(), hkdf(), hmac(), nonce(), open(), pair(), pairKeys() (+9 more)

### Community 14 - "HaPrefs"
Cohesion: 0.08
Nodes (10): SidebarTiles, HaPrefs, AuthExpired, Feature, Features, Field, Choice, Login (+2 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (29): _audio_process(), audio_engine_configure(), audio_engine_create(), audio_engine_decode(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain() (+21 more)

### Community 18 - "AudioOutput"
Cohesion: 0.07
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "Discover.kt"
Cohesion: 0.12
Nodes (24): MediaItem, LocalMarks, PillButton(), splitGlyph(), Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow() (+16 more)

### Community 24 - "Sidebar.kt"
Cohesion: 0.08
Nodes (3): bleed(), LauncherColors, LauncherType

### Community 25 - "RowTopBringIntoView"
Cohesion: 0.17
Nodes (9): AppMenu(), MenuOption, sp(), HeroBackdrop(), LauncherApp(), MinimalBringIntoView, MinimalScroll(), RowSnapScroll() (+1 more)

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.07
Nodes (17): ThemeMode, AUTO, DARK, LIGHT, JellyfinApp, JellyfinApps, Services, StreamService (+9 more)

### Community 42 - "audio_decoder.h"
Cohesion: 0.14
Nodes (4): buildAlacAtomCookie(), buildAlacMagicCookie(), codecConfig(), audio_engine_set_default_stream_values()

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.10
Nodes (15): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+7 more)

### Community 45 - "DelayTracker"
Cohesion: 0.08
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LogSink"
Cohesion: 0.12
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 50 - "HomeButtonService.kt"
Cohesion: 0.11
Nodes (15): AirPlay, closeOverlays(), closeSidebar(), home(), onAccessibilityEvent(), onKeyEvent(), onServiceConnected(), openLauncher() (+7 more)

### Community 51 - "HomeAssistant.kt"
Cohesion: 0.06
Nodes (25): HaEntity, HaStatus, AuthFailed, Connecting, Error, Off, Ready, prefs() (+17 more)

### Community 52 - "SidebarMain.kt"
Cohesion: 0.09
Nodes (5): S, Dropdowns, isOk(), okKey(), PressState

### Community 56 - "Oberfläche (ui/)"
Cohesion: 0.20
Nodes (12): CloseButton(), IconButton(), inputFrame(), SelectChip(), StepperValue(), DropdownList(), DropdownOption(), DropdownRow() (+4 more)

### Community 58 - "PhoneCrypto"
Cohesion: 0.17
Nodes (3): PhoneCrypto, Direction, PhoneServerTest

### Community 60 - "AppEntry"
Cohesion: 0.11
Nodes (11): AppEntry, AppRepository, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp() (+3 more)

### Community 61 - "AirPlayService.kt"
Cohesion: 0.10
Nodes (6): AirPlayService, if, promoteToForeground, shutdown, START_STICKY, startServer

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "MainView"
Cohesion: 0.07
Nodes (74): DefaultSidebarActions, BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView(), HeatTile() (+66 more)

### Community 69 - "ProfileImage.kt"
Cohesion: 0.17
Nodes (5): clear(), decode(), set, sync(), rememberAvatar()

### Community 70 - "native_bridge.cpp"
Cohesion: 0.17
Nodes (21): dnssd_set_airplay_features(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetAirplayTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopServiceName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetServerName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioConfigure(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioDebug(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioFormat() (+13 more)

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "SeerrState.kt"
Cohesion: 0.13
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 99 - ".debugInfo"
Cohesion: 0.13
Nodes (10): audio_engine_get_debug(), Debug, backlogMs, metrics, tunedCushionMs, Debug, drops, silences (+2 more)

### Community 109 - "audio_engine.h"
Cohesion: 0.23
Nodes (8): dnssd_destroy(), dnssd_init(), android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeDestroy(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeInit()

### Community 126 - "ConfigScreen.kt"
Cohesion: 0.13
Nodes (4): Genres, LauncherConfig, Places, glass()

### Community 127 - "SystemActions"
Cohesion: 0.11
Nodes (10): SystemActions, MediaActions, SearchState, CircleButton(), Clock(), Lupe(), SystemCapsule(), TabCapsule() (+2 more)

### Community 128 - "readNet"
Cohesion: 0.22
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 176 - "Updates.kt"
Cohesion: 0.12
Nodes (11): News, Phase, CHECKING, CONFIRM, IDLE, INSTALLING, LOADING, Release (+3 more)

### Community 198 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 205 - "AirPlayActivity"
Cohesion: 0.12
Nodes (6): AirPlayActivity, Mirror(), Callback, Pin(), Screen(), Callback

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.21
Nodes (24): CastScreen(), Controls(), BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow() (+16 more)

### Community 208 - "MainActivity.kt"
Cohesion: 0.09
Nodes (21): BootReceiver, dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent(), onResume(), opened(), begin() (+13 more)

### Community 209 - "C"
Cohesion: 0.33
Nodes (6): C, BACK, FAILED, HIDDEN, PLAY, TIMELINE

### Community 232 - "Backdrop.kt"
Cohesion: 0.27
Nodes (3): paintGlow(), paintGlowLight(), Hintergrund und Leiste (glass/)

### Community 292 - "PairedPhone"
Cohesion: 0.31
Nodes (3): PairedPhone, PhonePrefs, remove()

### Community 298 - "F"
Cohesion: 0.20
Nodes (10): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+2 more)

### Community 299 - "UpdateDialog"
Cohesion: 0.35
Nodes (8): FeatureRows(), InfoRow(), installLabel(), News(), SetupPage(), UpdateDialog(), UpdateError(), UpdatePage()

### Community 300 - "Code-Karte Jellydroid (launcher/)"
Cohesion: 0.22
Nodes (8): Bauen, Code-Karte Jellydroid (launcher/), Daten (data/), Eigener Player (player/, V1.18), Home Assistant (home/), Medien (jellyfin/), Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/), Updates (update/, V1.31)

### Community 301 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 303 - "LatencyReporter"
Cohesion: 0.11
Nodes (18): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+10 more)

### Community 306 - "ms"
Cohesion: 0.47
Nodes (3): ms(), Srt, SubLine

### Community 308 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

### Community 312 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 313 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 315 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

## Knowledge Gaps
- **189 isolated node(s):** `Off`, `Connecting`, `Ready`, `AuthFailed`, `Error` (+184 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 783 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **263 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`, `LogSink`, `.debugInfo`, `LatencyReporter`?**
  _High betweenness centrality (0.052) - this node is a cross-community bridge._
- **What connects `Off`, `Connecting`, `Ready` to the rest of the system?**
  _189 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_dnssd_shim.c` be split into smaller, more focused modules?**
  _Cohesion score 0.09971509971509972 - nodes in this community are weakly interconnected._
- **Why does `AirPlayService` connect `AirPlayService.kt` to `VideoRenderer`, `NsdServiceManager.kt`, `VideoCast`, `RaopCallbackHandler`, `AudioConfig`, `AirPlayVideoActivity.kt`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.07682926829268293 - nodes in this community are weakly interconnected._
- **Why does `DelayTracker` connect `DelayTracker` to `TimelineBuffer`, `AudioEngine`, `audio_decoder.h`, `.debugInfo`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.056429232192414434 - nodes in this community are weakly interconnected._