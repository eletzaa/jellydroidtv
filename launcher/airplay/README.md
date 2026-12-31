# AirPlay receiver (module `airplay`)

Makes Jellydroid an AirPlay target for iPhone, iPad and Mac: screen mirroring
(H.264/H.265 via the TV's hardware decoder, with sound) and videos (since V1.30). The TV deliberately does not
announce itself as a plain music speaker.

- Runs in its own process `:airplay`, so that an error in the native part never takes down the home screen.
- On/off, name and code: gear › Konfiguration › AirPlay.
- Sound arrives as AAC (ALAC is turned off, it would need FFmpeg). DRM content
  (Netflix, Disney+, Apple TV+) does not work.
- Videos: the app on the iPhone only sends the link, the TV loads and plays it itself (`VideoCast.kt`, Media3).
  Meant for Photos, Safari and the YouTube app. Links never appear in the log.

## Origin and licenses

| Part | Source | License |
|---|---|---|
| `src/main/cpp/*.c, *.cpp, *.h`, parts of `src/main/java` | [android-airplay-server](https://github.com/jqssun/android-airplay-server) by jqssun | GPL-3.0 |
| `src/main/cpp/third_party/UxPlay` (including patches from android-airplay-server and 0010, 0011, 0012, 0014, 0015 from the [fork by elfensky](https://github.com/elfensky/android-airplay-server)) | [UxPlay](https://github.com/FDH2/UxPlay) | GPL-3.0 |
| `src/main/cpp/third_party/libplist` | [libplist](https://github.com/libimobiledevice/libplist) | LGPL-2.1 |
| OpenSSL 1.1.1 (from Maven, `com.android.ndk.thirdparty:openssl`) | openssl.org | OpenSSL License |
| Oboe (from Maven, `com.google.oboe:oboe`) | Google | Apache-2.0 |

Because of the GPL-3.0 parts, Jellydroid as a whole is licensed under GPL-3.0 (`LICENSE` in the root folder).
When the APK is redistributed, the source code must be included or linked.
