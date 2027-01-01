# Graph Report - launcher  (2027-01-01)

## Corpus Check
- 117 files · ~107,096 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .ttf 9, .xml 8, (none) 2)

## Summary
- 2210 nodes · 5094 edges · 328 communities (60 shown, 268 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 322 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `861c57db`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PairGate.kt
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
- TopBar.kt
- RowTopBringIntoView
- BtAudio
- VideoRenderer
- MainActivity.kt
- PhoneCommands.kt
- Overlay.kt
- audio_decoder.h
- MediaCodecDecoder
- DelayTracker
- LogSink
- HomeButtonService.kt
- MusicFullscreen
- SidebarMain.kt
- Sidebar.kt
- DropdownList
- NativeBridge
- PhoneCrypto
- AppEntry
- AirPlayService.kt
- remember
- VideoCast
- DecoderSelector
- Icons.kt
- ProfileImage.kt
- native_bridge.cpp
- PairGate
- PlayerMatch
- log
- WebSocketConn
- MainView
- SeerrState.kt
- MusicUi.kt
- HaEntity
- SystemCapsule
- RaopCallbackHandler
- Phase
- PillButton
- VideoCast.kt
- audio_engine.h
- ConfigScreen.kt
- SystemActions
- PhoneRemote.kt
- Releases
- JellyfinStatus
- AirPlayActivity
- PlayerScreen.kt
- DeviceProfile.kt
- RemoteImage.kt
- C
- AudioConfig
- Code map Jellydroid (launcher/)
- PhoneServer.kt
- PairedPhone
- PlayerScreen.kt
- readNet
- F
- UpdateDialog
- CreatedDecoder
- PairReceiver.kt
- LatencyReporter
- NsdServiceManager
- Updates.kt
- ms
- TvName
- HaFilter
- audio_engine.h
- Intent
- AirPlayVideoActivity
- CodecConfig
- AudioDebugData
- RegistrationListener
- Sleep
- LocalMarks
- DoorbellCard
- AirPlay receiver (module `airplay`)
- Callback
- AirPlayState.kt

## God Nodes (most connected - your core abstractions)
1. `Text` - 73 edges
2. `AudioEngine` - 53 edges
3. `TimelineBuffer` - 43 edges
4. `PhoneCommands` - 38 edges
5. `MainView()` - 35 edges
6. `LauncherApp()` - 34 edges
7. `HaPrefs` - 31 edges
8. `AudioOutput` - 30 edges
9. `VideoRenderer` - 30 edges
10. `DelayTracker` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Media (jellyfin/)` --references--> `MediaItem`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/jellyfin/JellyfinClient.kt
- `Startup and system services (app/src/main/java/de/jellydroid/launcher/)` --references--> `LauncherApp()`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/ui/LauncherApp.kt
- `User interface (ui/)` --references--> `DropdownList()`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt
- `User interface (ui/)` --references--> `DropdownRow()`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt
- `User interface (ui/)` --references--> `revealAbove()`  [INFERRED]
  CODE-MAP.md → app/src/main/java/de/jellydroid/launcher/ui/Dropdown.kt

## Import Cycles
- None detected.

## Communities (328 total, 268 thin omitted)

### Community 0 - "PairGate.kt"
Cohesion: 0.27
Nodes (13): begin(), change(), check(), closePage(), dismissHint(), drop(), expire(), Hint (+5 more)

### Community 2 - "android_dnssd_shim.c"
Cohesion: 0.09
Nodes (19): android_dnssd_get_airplay_txt_count(), android_dnssd_get_airplay_txt_key(), android_dnssd_get_airplay_txt_val(), android_dnssd_get_raop_servname(), android_dnssd_get_raop_txt_count(), android_dnssd_get_raop_txt_key(), android_dnssd_get_raop_txt_val(), android_dnssd_set_codecs() (+11 more)

### Community 6 - "android_raop_callbacks.c"
Cohesion: 0.08
Nodes (24): android_callbacks_update_playback_info(), _audio_get_format(), _audio_remote_control_id(), _audio_set_client_volume(), _audio_set_coverart(), _audio_set_metadata(), _audio_set_progress(), _audio_set_volume() (+16 more)

### Community 7 - ".run"
Cohesion: 0.24
Nodes (3): SetupImport, JellydroidApp, Phone app (phone/, V1.28)

### Community 8 - "TimelineBuffer"
Cohesion: 0.04
Nodes (38): SpscRing, mBuf, mCapacity, mRead, mWrite, TimelineBuffer, Debug, backlogMs (+30 more)

### Community 13 - "client.mjs"
Cohesion: 0.15
Nodes (17): ev, [h, port], [host, secret], b64(), connect(), hkdf(), hmac(), nonce() (+9 more)

### Community 14 - "HaPrefs"
Cohesion: 0.06
Nodes (19): SidebarTiles, HaPrefs, AuthExpired, HaStatus, AuthFailed, Connecting, Error, Off (+11 more)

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
Cohesion: 0.16
Nodes (20): MediaItem, Badge(), CarouselDots(), ConnectPanel(), ContinueWatchingRow(), DetailDialog(), DiscoverScreen(), FeaturedHero() (+12 more)

### Community 25 - "RowTopBringIntoView"
Cohesion: 0.09
Nodes (18): LauncherConfig, AppMenu(), MenuOption, sp(), HeroBackdrop(), LauncherApp(), MinimalBringIntoView, MinimalScroll() (+10 more)

### Community 29 - "BtAudio"
Cohesion: 0.15
Nodes (4): BtAudio, Device, ServiceListener, SeenReceiver

### Community 33 - "MainActivity.kt"
Cohesion: 0.08
Nodes (8): dispatchKeyEvent(), onCreate(), OnBackPressedCallback, onNewIntent(), onResume(), opened(), PlayerActivity, ServiceKeeper

### Community 36 - "PhoneCommands.kt"
Cohesion: 0.06
Nodes (21): ThemeMode, AUTO, DARK, LIGHT, JellyfinApp, JellyfinApps, Places, Services (+13 more)

### Community 41 - "Overlay.kt"
Cohesion: 0.10
Nodes (3): OverlayOwner, OverlayWindow, rememberAvatar()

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

### Community 51 - "MusicFullscreen"
Cohesion: 0.19
Nodes (11): BarButton(), Cover(), CoverButton(), MusicCapsuleContent(), MusicFullscreen(), MusicTimeline(), QualityChip(), RoundButton() (+3 more)

### Community 55 - "Sidebar.kt"
Cohesion: 0.14
Nodes (24): BackHeader(), DeviceTile(), disp(), fmtTemp(), FollowLauncherTheme(), HaView(), HeatTile(), HeatTrack() (+16 more)

### Community 56 - "DropdownList"
Cohesion: 0.38
Nodes (6): DropdownList(), DropdownOption(), DropdownRow(), DropdownValue(), revealAbove(), toPx()

### Community 60 - "AppEntry"
Cohesion: 0.11
Nodes (11): AppEntry, AppRepository, AppsScreen(), fadeEdges(), fadeRightEdge(), fadeTopEdge(), RowTitle(), sp() (+3 more)

### Community 61 - "AirPlayService.kt"
Cohesion: 0.11
Nodes (6): AirPlayService, if, promoteToForeground, shutdown, START_STICKY, startServer

### Community 62 - "remember"
Cohesion: 0.29
Nodes (3): isOk(), okKey(), PressState

### Community 66 - "DecoderSelector"
Cohesion: 0.06
Nodes (3): DecoderSelector, EglCore, VideoPipeline

### Community 68 - "Icons.kt"
Cohesion: 0.19
Nodes (37): LeadingGlyph(), AirPlayIcon(), BackIcon(), BellIcon(), BluetoothIcon(), BulbIcon(), CheckIcon(), ChevronDownIcon() (+29 more)

### Community 69 - "ProfileImage.kt"
Cohesion: 0.33
Nodes (4): clear(), decode(), set, sync()

### Community 70 - "native_bridge.cpp"
Cohesion: 0.17
Nodes (23): dnssd_set_airplay_features(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeDestroy(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetAirplayTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopServiceName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetRaopTxtRecords(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeGetServerName(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeInit(), Java_de_jellydroid_launcher_airplay_NativeBridge_nativeServerAudioConfigure() (+15 more)

### Community 73 - "PairGate"
Cohesion: 0.21
Nodes (3): PairGate, PhoneServerTest, PhoneHost

### Community 92 - "MainView"
Cohesion: 0.14
Nodes (12): SidebarActions, AudioView(), ChoiceRow(), EditState, MainView(), ResizeHandle(), SideList(), SidePill() (+4 more)

### Community 93 - "SeerrState.kt"
Cohesion: 0.22
Nodes (3): QuickConnectStart, SeerrClient, HttpException

### Community 97 - "HaEntity"
Cohesion: 0.07
Nodes (9): BootReceiver, HaEntity, mutedByTvOff(), ReceiverPower, BroadcastReceiver, receiverLevel(), Music, ReceiverPowerTest (+1 more)

### Community 100 - "SystemCapsule"
Cohesion: 0.29
Nodes (11): SearchState, appleSpring(), CircleButton(), Clock(), density(), Magnifier(), MusicCapsule(), SystemCapsule() (+3 more)

### Community 104 - "Phase"
Cohesion: 0.33
Nodes (6): Phase, CHECKING, CONFIRM, IDLE, INSTALLING, LOADING

### Community 105 - "PillButton"
Cohesion: 0.33
Nodes (8): CloseButton(), IconButton(), inputFrame(), PillButton(), SelectChip(), splitGlyph(), StepperValue(), User interface (ui/)

### Community 109 - "audio_engine.h"
Cohesion: 0.33
Nodes (4): android_callback_ctx_t, android_callbacks_destroy(), android_callbacks_fill(), android_callbacks_init()

### Community 127 - "SystemActions"
Cohesion: 0.12
Nodes (3): SystemActions, MediaActions, DefaultSidebarActions

### Community 128 - "PhoneRemote.kt"
Cohesion: 0.19
Nodes (8): closeForInstaller(), closePage(), dismissHint(), link(), openForInstaller(), openPage(), set, start()

### Community 198 - "JellyfinStatus"
Cohesion: 0.33
Nodes (6): JellyfinStatus, Error, Loading, LoggedOut, Ready, WaitingForCode

### Community 205 - "AirPlayActivity"
Cohesion: 0.15
Nodes (5): AirPlayActivity, Mirror(), Callback, Pin(), Screen()

### Community 206 - "PlayerScreen.kt"
Cohesion: 0.20
Nodes (24): CastScreen(), Controls(), BottomBar(), EpisodesPanel(), fmt(), graphicsAlpha(), hhmm(), InfoRow() (+16 more)

### Community 209 - "C"
Cohesion: 0.33
Nodes (6): C, BACK, FAILED, HIDDEN, PLAY, TIMELINE

### Community 232 - "Code map Jellydroid (launcher/)"
Cohesion: 0.24
Nodes (3): paintGlow(), paintGlowLight(), Background and bar (glass/)

### Community 291 - "PhoneServer.kt"
Cohesion: 0.13
Nodes (3): PhoneError, PhoneHost, Session

### Community 292 - "PairedPhone"
Cohesion: 0.31
Nodes (3): PairedPhone, PhonePrefs, remove()

### Community 296 - "readNet"
Cohesion: 0.22
Nodes (6): NetInfo, Kind, Ethernet, None, Wifi, readNet()

### Community 298 - "F"
Cohesion: 0.20
Nodes (10): F, BACK, EPISODES_BTN, HIDDEN, NEXT_GO, PANEL, PLAY, SETTINGS_BTN (+2 more)

### Community 299 - "UpdateDialog"
Cohesion: 0.35
Nodes (8): FeatureRows(), InfoRow(), installLabel(), News(), SetupPage(), UpdateDialog(), UpdateError(), UpdatePage()

### Community 301 - "CreatedDecoder"
Cohesion: 0.18
Nodes (7): Decoder, CreatedDecoder, ct, decoder, format, CodecFormat, spf

### Community 303 - "LatencyReporter"
Cohesion: 0.10
Nodes (19): LatencyReporter, Debug, held, maxUs, meanUs, mHeld, mLogging, mMaxNs (+11 more)

### Community 305 - "Updates.kt"
Cohesion: 0.29
Nodes (3): News, Release, Updates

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

### Community 318 - "DoorbellCard"
Cohesion: 0.40
Nodes (3): BellButton(), DoorbellCard(), PhoneCodeCard()

## Knowledge Gaps
- **189 isolated node(s):** `Wifi`, `Ethernet`, `None`, `Error`, `WaitingForCode` (+184 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 792 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **268 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AirPlayService` connect `AirPlayService.kt` to `VideoRenderer`, `VideoCast`, `RaopCallbackHandler`, `AudioConfig`, `PlayerScreen.kt`, `NsdServiceManager`, `.onCreate`?**
  _High betweenness centrality (0.056) - this node is a cross-community bridge._
- **Are the 71 inferred relationships involving `Text` (e.g. with `Pin()` and `.Icon()`) actually correct?**
  _`Text` has 71 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Wifi`, `Ethernet`, `None` to the rest of the system?**
  _189 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `android_dnssd_shim.c` be split into smaller, more focused modules?**
  _Cohesion score 0.0896551724137931 - nodes in this community are weakly interconnected._
- **Why does `LatencyReporter` connect `LatencyReporter` to `AudioEngine`, `audio_decoder.h`, `MediaCodecDecoder`, `LogSink`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Should `android_raop_callbacks.c` be split into smaller, more focused modules?**
  _Cohesion score 0.07682926829268293 - nodes in this community are weakly interconnected._
- **Why does `VideoRenderer` connect `VideoRenderer` to `AirPlayService.kt`, `DecoderSelector`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._