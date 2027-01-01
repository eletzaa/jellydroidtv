# Graph Report - launcher  (2026-12-31)

## Corpus Check
- 115 files · ~106,693 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2194 nodes · 5048 edges · 326 communities (54 shown, 272 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 322 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `998da142`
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
- MusicUi.kt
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
- DropdownList
- NativeBridge
- PhoneCrypto
- StartScreen
- AirPlayService.kt
- Doorbell.kt
- VideoCast
- VideoPipeline
- MainView
- ProfileImage.kt
- native_bridge.cpp
- PhoneServerTest.kt
- PlayerMatch
- log
- WebSocketConn
- PlayerController.kt
- DecoderSelector
- SeerrState.kt
- PhoneHost
- ReceiverPower.kt
- EglCore
- SystemCapsule
- RaopCallbackHandler
- WebSocketConn.kt
- PillButton
- audio_engine.h
- ConfigScreen.kt
- SystemActions
- SidebarTiles
- Updates.kt
- JellyfinStatus
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- MainActivity.kt
- C
- AudioConfig
- Code map Jellydroid (launcher/)
- PhoneServer.kt
- PairedPhone
- PlayerScreen.kt
- Features
- F
- UpdateDialog
- CreatedDecoder
- PairReceiver.kt
- LatencyReporter
- mutedByTvOff
- ms
- Avatar.kt
- HaFilter
- audio_engine.h
- Intent
- AirPlayVideoActivity
- CodecConfig
- AudioDebugData
- BroadcastReceiver
- Sleep
- LocalMarks
- DoorbellCard
- AirPlay receiver (module `airplay`)

## God Nodes (most connected - your core abstractions)
1. `Text` - 73 edges
2. `AudioEngine` - 53 edges
3. `TimelineBuffer` - 43 edges
4. `PhoneCommands` - 38 edges
5. `MainView()` - 35 edges
6. `LauncherApp()` - 34 edges
7. `VideoRenderer` - 30 edges
8. `HaPrefs` - 30 edges
9. `AudioOutput` - 30 edges
10. `DelayTracker` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Media (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Startup and system services (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `Phone app (phone/, V1.28)` --references--> `JellydroidApp`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/JellydroidApp.kt
- `Sidebar (sidebar/)` --references--> `SidebarController`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/sidebar/Overlay.kt
- `User interface (ui/)` --references--> `DropdownList()`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt

## Import Cycles
- None detected.

## Communities (326 total, 272 thin omitted)

### Community 0 - "PhoneRemote.kt"
Cohesion: 0.05
Nodes (33): MdnsService, NsdServiceManager, RegistrationListener, TvName, NetInfo, Kind, Ethernet, None (+25 more)

### Community 2 - "android_dnssd_shim.c"
Cohesion: 0.09
Nodes (19): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+11 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.08
Nodes (24): android_callbacks_update_playback_info(), _audio_get_format(), _audio_remote_control_id(), _audio_set_client_volume(), _audio_set_coverart(), _audio_set_metadata(), _audio_set_progress(), _audio_set_volume() (+16 more)

### Community 7 - ".run"
Cohesion: 0.20
Nodes (3): SetupImport, JellydroidApp, Phone app (phone/, V1.28)

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): ev, [h, port], [host, secret], b64(), connect(), hkdf(), hmac(), nonce() (+9 more)

### Community 14 - "HaPrefs"
Cohesion: 0.11
Nodes (10): HaPrefs, AuthExpired, FeatureRows(), SetupPage(), Feature, Field, Choice, Login (+2 more)

### Community 17 - "AudioEngine"
Cohesion: 0.05
Nodes (38): _audio_process(), audio_engine_configure(), audio_engine_create(), audio_engine_decode(), audio_engine_destroy(), audio_engine_on_format(), audio_engine_pause(), audio_engine_set_client_gain() (+30 more)

### Community 18 - "AudioOutput"
Cohesion: 0.07
Nodes (20): AudioOutput, Debug, xrun, mCallbacks, mChannels, mClosing, mLastXrun, mLock (+12 more)

### Community 22 - "PlayerApi"
Cohesion: 0.19
Nodes (7): Episode, PlayerApi, PlayItem, Segment, Source, Track, Trickplay

### Community 23 - "Discover.kt"
Cohesion: 0.15
Nodes (21): MediaItem, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen(), FeaturedHero() (+13 more)

### Community 25 - "RowTopBringIntoView"
Cohesion: 0.14
Nodes (10): RemoteImage(), AppMenu(), MenuOption, sp(), HeroBackdrop(), LauncherApp(), MinimalBringIntoView, MinimalScroll() (+2 more)

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.05
Nodes (19): AppEntry, AppRepository, ThemeMode, AUTO, DARK, LIGHT, JellyfinApp, JellyfinApps (+11 more)

### Community 42 - "audio_decoder.h"
Cohesion: 0.11
Nodes (4): buildAlacAtomCookie(), buildAlacMagicCookie(), codecConfig(), audio_engine_set_default_stream_values()

### Community 43 - "MediaCodecDecoder"
Cohesion: 0.10
Nodes (15): LatencyProbe, CAP, Entry, ptsUs, queueNs, mBuf, mRead, mWrite (+7 more)

### Community 45 - "DelayTracker"
Cohesion: 0.09
Nodes (20): DelayTracker, BASE_CREEP_SHIFT, BUCKET_MS, BUCKET_NS, FORGET_SHIFT, mAdaptive, MAX_CUSHION_MS, mBaseNs (+12 more)

### Community 48 - "LogSink"
Cohesion: 0.11
Nodes (4): LogSink, mMethod, mObj, mVm

### Community 50 - "HomeButtonService.kt"
Cohesion: 0.22
Nodes (11): closeOverlays(), closeSidebar(), home(), onAccessibilityEvent(), onKeyEvent(), onServiceConnected(), openLauncher(), showDoorbell() (+3 more)

### Community 51 - "HomeAssistant.kt"
Cohesion: 0.07
Nodes (21): HaEntity, HaStatus, AuthFailed, Connecting, Error, Off, Ready, prefs() (+13 more)

### Community 56 - "DropdownList"
Cohesion: 0.38
Nodes (6): DropdownList(), DropdownOption(), DropdownRow(), DropdownValue(), revealAbove(), toPx()

### Community 60 - "StartScreen"
Cohesion: 0.20
Nodes (9): AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp(), StartScreen(), AddTile() (+1 more)

### Community 61 - "AirPlayService.kt"
Cohesion: 0.11
Nodes (6): AirPlayService, if, promoteToForeground, shutdown, START_STICKY, startServer

### Community 62 - "Doorbell.kt"
Cohesion: 0.16
Nodes (4): bleed(), isOk(), okKey(), PressState

### Community 68 - "MainView"
Cohesion: 0.07
Nodes (75): DefaultSidebarActions, BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView(), HeatTile() (+67 more)

### Community 69 - "ProfileImage.kt"
Cohesion: 0.29
Nodes (4): clear(), decode(), set, sync()

### Community 70 - "native_bridge.cpp"
Cohesion: 0.17
Nodes (23): dnssd_set_airplay_features(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeDestroy(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetAirplayTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopServiceName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetServerName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeInit(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioConfigure() (+15 more)

### Community 77 - "log"
Cohesion: 0.21
Nodes (3): onResume(), WakeActivity, ServiceKeeper

### Community 93 - "SeerrState.kt"
Cohesion: 0.18
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 100 - "SystemCapsule"
Cohesion: 0.29
Nodes (10): SearchState, CircleButton(), Clock(), density(), Magnifier(), MusicCapsule(), SystemCapsule(), TabCapsule() (+2 more)

### Community 104 - "WebSocketConn.kt"
Cohesion: 0.15
Nodes (6): Phase, CHECKING, CONFIRM, IDLE, INSTALLING, LOADING

### Community 105 - "PillButton"
Cohesion: 0.33
Nodes (8): CloseButton(), IconButton(), inputFrame(), PillButton(), SelectChip(), splitGlyph(), StepperValue(), User interface (ui/)

### Community 109 - "audio_engine.h"
Cohesion: 0.33
Nodes (4): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init()

### Community 126 - "ConfigScreen.kt"
Cohesion: 0.12
Nodes (3): Genres, Places, glass()

### Community 176 - "Updates.kt"
Cohesion: 0.15
Nodes (5): News, Release, Releases, Updates, UpdatesTest

### Community 198 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.22
Nodes (23): Controls(), BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow(), NextCard() (+15 more)

### Community 208 - "MainActivity.kt"
Cohesion: 0.26
Nodes (5): dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent(), opened()

### Community 209 - "C"
Cohesion: 0.33
Nodes (6): C, BACK, FAILED, HIDDEN, PLAY, TIMELINE

### Community 232 - "Code map Jellydroid (launcher/)"
Cohesion: 0.12
Nodes (11): paintGlow(), paintGlowLight(), Background and bar (glass/), Building, Built-in player (player/, V1.18), Code map Jellydroid (launcher/), Data (data/), Home Assistant (home/) (+3 more)

### Community 292 - "PairedPhone"
Cohesion: 0.31
Nodes (3): PairedPhone, PhonePrefs, remove()

### Community 295 - "PlayerScreen.kt"
Cohesion: 0.10
Nodes (4): CastState, Pal, LauncherColors, LauncherType

### Community 298 - "F"
Cohesion: 0.20
Nodes (10): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+2 more)

### Community 299 - "UpdateDialog"
Cohesion: 0.46
Nodes (6): InfoRow(), installLabel(), News(), UpdateDialog(), UpdateError(), UpdatePage()

### Community 301 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 303 - "LatencyReporter"
Cohesion: 0.10
Nodes (19): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+11 more)

### Community 306 - "ms"
Cohesion: 0.47
Nodes (3): ms(), Srt, SubLine

### Community 308 - "HaFilter"
Cohesion: 0.50
Nodes (4): HaFilter, All, Light, Switch

### Community 311 - "AirPlayVideoActivity"
Cohesion: 0.19
Nodes (3): AirPlayVideoActivity, CastScreen(), Callback

### Community 312 - "CodecConfig"
Cohesion: 0.25
Nodes (8): CodecConfig, aacProfile, channels, csd, csdLen, mime, preferName, sampleRate

### Community 313 - "AudioDebugData"
Cohesion: 0.33
Nodes (5): AudioDebugData, decode, decodeErrors, output, timeline

### Community 315 - "Sleep"
Cohesion: 0.50
Nodes (4): Sleep, At, EndOfMedium, Off

### Community 318 - "DoorbellCard"
Cohesion: 0.40
Nodes (3): BellButton(), DoorbellCard(), PhoneCodeCard()

## Knowledge Gaps
- **189 isolated node(s):** `meanUs`, `maxUs`, `held`, `UPDATE_FREQ`, `mName` (+184 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 792 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **272 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AirPlayService` connect `AirPlayService.kt` to `PhoneRemote.kt`, `VideoRenderer`, `VideoCast`, `RaopCallbackHandler`, `AudioConfig`, `PlayerScreen.kt`, `.onCreate`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Are the 71 inferred relationships involving `Text` (e.g. with `Pin()` and `.Icon()`) actually correct?**
  _`Text` has 71 INFERRED edges - model-reasoned connections that need verification._
- **What connects `meanUs`, `maxUs`, `held` to the rest of the system?**
  _189 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PhoneRemote.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05129561078794289 - nodes in this community are weakly interconnected._
- **Why does `DelayTracker` connect `DelayTracker` to `TimelineBuffer`, `AudioEngine`, `audio_decoder.h`, `LogSink`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `android_dnssd_shim.c` be split into smaller, more focused modules?**
  _Cohesion score 0.0896551724137931 - nodes in this community are weakly interconnected._
- **Why does `AudioOutput` connect `AudioOutput` to `TimelineBuffer`, `AudioEngine`, `audio_decoder.h`, `LogSink`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._