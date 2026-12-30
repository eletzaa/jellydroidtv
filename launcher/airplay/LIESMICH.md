# AirPlay-Empfänger (Modul `airplay`)

Macht Jellydroid zum AirPlay-Ziel für iPhone, iPad und Mac: Bildschirmsynchronisierung
(H.264/H.265 über den Hardware-Decoder des Fernsehers, mit Ton) und Videos (ab V1.30). Als reiner Musik-Lautsprecher
meldet sich der Fernseher bewusst nicht an.

- Läuft im eigenen Prozess `:airplay`, damit ein Fehler im nativen Teil nie den Startbildschirm beendet.
- Ein/Aus, Name und Code: Zahnrad › Konfiguration › AirPlay.
- Ton kommt als AAC (ALAC ist abgeschaltet, dafür bräuchte es FFmpeg). DRM-Inhalte
  (Netflix, Disney+, Apple TV+) gehen nicht.
- Videos: Die App auf dem iPhone schickt nur den Link, der Fernseher lädt und spielt selbst (`VideoCast.kt`, Media3).
  Vorgesehen für Fotos, Safari und die YouTube-App. Links stehen nie im Log.

## Herkunft und Lizenzen

| Teil | Quelle | Lizenz |
|---|---|---|
| `src/main/cpp/*.c, *.cpp, *.h`, Teile von `src/main/java` | [android-airplay-server](https://github.com/jqssun/android-airplay-server) von jqssun | GPL-3.0 |
| `src/main/cpp/third_party/UxPlay` (inkl. Patches aus android-airplay-server und 0010, 0011, 0012, 0014, 0015 aus dem [Fork von elfensky](https://github.com/elfensky/android-airplay-server)) | [UxPlay](https://github.com/FDH2/UxPlay) | GPL-3.0 |
| `src/main/cpp/third_party/libplist` | [libplist](https://github.com/libimobiledevice/libplist) | LGPL-2.1 |
| OpenSSL 1.1.1 (aus Maven, `com.android.ndk.thirdparty:openssl`) | openssl.org | OpenSSL-Lizenz |
| Oboe (aus Maven, `com.google.oboe:oboe`) | Google | Apache-2.0 |

Wegen der GPL-3.0-Teile steht Jellydroid insgesamt unter GPL-3.0 (`LICENSE` im Hauptordner).
Bei einer Weitergabe der APK muss der Quellcode mitgegeben oder verlinkt werden.
