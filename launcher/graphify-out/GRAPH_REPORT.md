# Graph Report - launcher  (2026-12-30)

## Corpus Check
- 114 files · ~104,858 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2171 nodes · 4950 edges · 310 communities (57 shown, 253 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 277 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c1343d53`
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
- ReceiverPower.kt
- PhoneCommands.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LogSink
- HomeButtonService.kt
- Sidebar.kt
- SidebarMain.kt
- TopBar.kt
- Bausteine.kt
- NativeBridge
- PhoneCrypto
- appleSpring
- AirPlayService.kt
- NsdServiceManager.kt
- VideoCast
- DropdownList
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
- MainActivity.kt
- RaopCallbackHandler
- MusicUi.kt
- audio_engine.h
- ConfigScreen.kt
- MediaActions
- readNet
- Updates.kt
- JellyfinStatus
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- PairGate.kt
- C
- AudioConfig
- Backdrop.kt
- PhoneServer.kt
- PairedPhone
- PlayerScreen.kt
- F
- UpdateDialog
- Code-Karte Jellydroid (launcher/)
- CreatedDecoder
- PairReceiver.kt
- Debug
- JellydroidApp
- LocalMarks
- ms
- _audio_process
- HaFilter
- AppMenu

## God Nodes (most connected - your core abstractions)
1. `AudioEngine` - 53 edges
2. `TimelineBuffer` - 43 edges
3. `PhoneCommands` - 38 edges
4. `Text` - 33 edges
5. `MainView()` - 32 edges
6. `AudioOutput` - 30 edges
7. `VideoRenderer` - 30 edges
8. `DelayTracker` - 29 edges
9. `HaPrefs` - 28 edges
10. `line24()` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Medien (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Start und Systemdienste (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Oberfläche (ui/)` --references--> `UpdateDialog()`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/ui/UpdateUi.kt
- `Handy-App (phone/, V1.28)` --references--> `JellydroidApp`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/JellydroidApp.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-KARTE.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt

## Import Cycles
- None detected.

## Communities (310 total, 253 thin omitted)

### Community 0 - "PhoneRemote.kt"
Cohesion: 0.15
Nodes (9): TvName, closeForInstaller(), closePage(), dismissHint(), nameChanged(), openForInstaller(), openPage(), set (+1 more)

### Community 2 - "android_dnssd_shim.c"
Cohesion: 0.10
Nodes (17): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+9 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.08
Nodes (24): android_callbacks_update_playback_info(), _audio_get_format(), _audio_remote_control_id(), _audio_set_client_volume(), _audio_set_coverart(), _audio_set_metadata(), _audio_set_progress(), _audio_set_volume() (+16 more)

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): b64(), connect(), hkdf(), hmac(), nonce(), open(), pair(), pairKeys() (+9 more)

### Community 14 - "HaPrefs"
Cohesion: 0.06
Nodes (19): SidebarTiles, HaPrefs, AuthExpired, HaStatus, AuthFailed, Connecting, Error, Off (+11 more)

### Community 17 - "AudioEngine"
Cohesion: 0.06
Nodes (27): audio_engine_configure(), audio_engine_create(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain(), audio_engine_start(), DECODER_RETRY_NS (+19 more)

### Community 18 - "AudioOutput"
Cohesion: 0.07
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "Discover.kt"
Cohesion: 0.14
Nodes (23): MediaItem, RemoteImage(), Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen() (+15 more)

### Community 24 - "Sidebar.kt"
Cohesion: 0.09
Nodes (3): bleed(), LauncherColors, LauncherType

### Community 25 - "RowTopBringIntoView"
Cohesion: 0.28
Nodes (4): MinimalBringIntoView, MinimalScroll(), RowSnapScroll(), RowTopBringIntoView

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "ReceiverPower.kt"
Cohesion: 0.19
Nodes (3): BootReceiver, ReceiverPower, BroadcastReceiver

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.05
Nodes (19): AppEntry, AppRepository, ThemeMode, AUTO, DARK, LIGHT, JellyfinApp, JellyfinApps (+11 more)

### Community 41 - "Overlay.kt"
Cohesion: 0.05
Nodes (5): AirPlayVideoActivity, PlayerActivity, OverlayOwner, OverlayWindow, rememberAvatar()

### Community 42 - "audio_decoder.h"
Cohesion: 0.07
Nodes (19): buildAlacAtomCookie(), buildAlacMagicCookie(), CodecConfig, aacProfile, channels, csd, csdLen, codecConfig() (+11 more)

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.06
Nodes (30): Decoder, LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead (+22 more)

### Community 45 - "DelayTracker"
Cohesion: 0.08
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LogSink"
Cohesion: 0.14
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 50 - "HomeButtonService.kt"
Cohesion: 0.10
Nodes (15): AirPlay, closeOverlays(), closeSidebar(), home(), onAccessibilityEvent(), onKeyEvent(), onServiceConnected(), openLauncher() (+7 more)

### Community 51 - "Sidebar.kt"
Cohesion: 0.09
Nodes (49): HaEntity, Music, BarButton(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen(), MusicTimeline() (+41 more)

### Community 52 - "SidebarMain.kt"
Cohesion: 0.10
Nodes (5): S, Dropdowns, isOk(), okKey(), PressState

### Community 56 - "Bausteine.kt"
Cohesion: 0.26
Nodes (10): CastScreen(), Controls(), CloseButton(), IconButton(), inputFrame(), PillButton(), SelectChip(), splitGlyph() (+2 more)

### Community 60 - "appleSpring"
Cohesion: 0.12
Nodes (20): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen(), SearchState (+12 more)

### Community 61 - "AirPlayService.kt"
Cohesion: 0.11
Nodes (6): AirPlayService, if, promoteToForeground, shutdown, START_STICKY, startServer

### Community 62 - "NsdServiceManager.kt"
Cohesion: 0.19
Nodes (3): MdnsService, NsdServiceManager, RegistrationListener

### Community 64 - "DropdownList"
Cohesion: 0.38
Nodes (6): DropdownList(), DropdownOption(), DropdownRow(), DropdownValue(), revealAbove(), toPx()

### Community 66 - "AudioConfig"
Cohesion: 0.22
Nodes (9): AudioConfig, benchmarkLog, forceSwAac, forceSwAlac, lowLatency, oboeBufferFrames, percentilePct, realtimePriority (+1 more)

### Community 68 - "MainView"
Cohesion: 0.07
Nodes (37): SystemActions, DefaultSidebarActions, BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView() (+29 more)

### Community 69 - "ProfileImage.kt"
Cohesion: 0.29
Nodes (4): clear(), decode(), set, sync()

### Community 70 - "native_bridge.cpp"
Cohesion: 0.16
Nodes (22): dnssd_set_airplay_features(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetAirplayTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopServiceName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetServerName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeInit(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioConfigure(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioDebug() (+14 more)

### Community 77 - "log"
Cohesion: 0.13
Nodes (3): onResume(), WakeActivity, ServiceKeeper

### Community 83 - "PlayerController.kt"
Cohesion: 0.08
Nodes (5): Quality, Sleep, At, EndOfMedium, Off

### Community 92 - "VideoPipeline"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 93 - "SeerrState.kt"
Cohesion: 0.14
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 94 - "PhoneHost"
Cohesion: 0.15
Nodes (5): PairGate, link(), PhoneError, PhoneServerTest, PhoneHost

### Community 99 - "MainActivity.kt"
Cohesion: 0.26
Nodes (5): dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent(), opened()

### Community 109 - "audio_engine.h"
Cohesion: 0.17
Nodes (7): dnssd_destroy(), dnssd_init(), android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeDestroy()

### Community 128 - "readNet"
Cohesion: 0.22
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 176 - "Updates.kt"
Cohesion: 0.16
Nodes (10): News, Phase, CHECKING, CONFIRM, IDLE, INSTALLING, LOADING, Release (+2 more)

### Community 198 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 205 - "AirPlayActivity"
Cohesion: 0.12
Nodes (6): AirPlayActivity, Mirror(), Callback, Pin(), Screen(), Callback

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.24
Nodes (22): BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow(), NextCard(), OptionRow() (+14 more)

### Community 208 - "PairGate.kt"
Cohesion: 0.27
Nodes (13): begin(), change(), check(), closePage(), dismissHint(), drop(), expire(), Hint (+5 more)

### Community 209 - "C"
Cohesion: 0.33
Nodes (6): C, BACK, FAILED, HIDDEN, PLAY, TIMELINE

### Community 232 - "Backdrop.kt"
Cohesion: 0.27
Nodes (3): paintGlow(), paintGlowLight(), Hintergrund und Leiste (glass/)

### Community 292 - "PairedPhone"
Cohesion: 0.26
Nodes (3): PairedPhone, PhonePrefs, remove()

### Community 295 - "PlayerScreen.kt"
Cohesion: 0.11
Nodes (4): CastState, Genres, LauncherConfig, Pal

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
Cohesion: 0.25
Nodes (6): CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 303 - "Debug"
Cohesion: 0.29
Nodes (5): Debug, held, maxUs, meanUs, audio_engine_get_debug()

### Community 306 - "ms"
Cohesion: 0.47
Nodes (3): ms(), Srt, SubLine

### Community 308 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

### Community 309 - "AppMenu"
Cohesion: 0.50
Nodes (3): AppMenu(), MenuOption, sp()

## Knowledge Gaps
- **189 isolated node(s):** `IDLE`, `CHECKING`, `LOADING`, `CONFIRM`, `INSTALLING` (+184 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 782 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **253 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TimelineBuffer` connect `TimelineBuffer` to `AudioEngine`, `AudioOutput`, `audio_decoder.h`, `MediaCodecDecoder`, `DelayTracker`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **What connects `IDLE`, `CHECKING`, `LOADING` to the rest of the system?**
  _189 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_dnssd_shim.c` be split into smaller, more focused modules?**
  _Cohesion score 0.09971509971509972 - nodes in this community are weakly interconnected._
- **Why does `AirPlayService` connect `AirPlayService.kt` to `VideoRenderer`, `NsdServiceManager.kt`, `VideoCast`, `RaopCallbackHandler`, `AudioConfig`, `.onCreate`, `PlayerScreen.kt`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.07682926829268293 - nodes in this community are weakly interconnected._
- **Why does `PhoneCommands` connect `PhoneCommands.kt` to `PhoneRemote.kt`, `ConfigScreen.kt`, `Updates.kt`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **Should `TimelineBuffer` be split into smaller, more focused modules?**
  _Cohesion score 0.04463276836158192 - nodes in this community are weakly interconnected._