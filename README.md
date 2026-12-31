# Jellydroid

Jellydroid macht aus einem Android-TV-Gerät einen Fernseher ohne Werbung, dessen Startbildschirm sich um die eigene Mediathek und das eigene Zuhause dreht. Es besteht aus einem eigenen Launcher und einem Installer, der das Gerät per ADB im Heimnetz einrichtet. Root ist nicht nötig.

![Startseite](docs/images/home.jpg)

## Was anders ist als bei Android TV

Android TV zeigt ab Werk gesponserte Reihen, Empfehlungen von Streaminganbietern und vorinstallierte Apps des Herstellers. Jellydroid entfernt diese Apps und ersetzt den Startbildschirm. Übrig bleiben die eigene Mediathek, das eigene Zuhause und die Apps, die man wirklich nutzt.

### Startseite und Entdecken

Die Startseite ist zugleich die Home-Taste. Oben läuft Weiterschauen aus Jellyfin, darunter die Favoriten. Entdecken zeigt Beliebtes, Genres und Trends aus Jellyfin und Seerr nebeneinander. Das Detail-Fenster nennt Auflösung und Tonformat. Serien lassen sich als gesehen markieren oder ausblenden. Angemeldet wird per Quick Connect, der Code erneuert sich von selbst. Das Profilbild kommt aus Jellyfin und ändert sich dort mit. Das Design ist dunkel, hell oder wechselt mit dem Sonnenstand.

![Entdecken](docs/images/discover.jpg)

### Suchen und Anfragen

Die Lupe in der Leiste sucht über Seerr nach Filmen und Serien. Was schon in der Mediathek ist, startet direkt. Was fehlt, wird mit einem Klick auf „Anfragen“ bestellt.

<p>
  <img src="docs/images/search.jpg" width="49%" alt="Suche">
  <img src="docs/images/requests.jpg" width="49%" alt="Anfrage über Seerr">
</p>

### Eigener Player

Filme und Serien laufen im eingebauten Player auf Basis von Media3. Er spielt direkt ab, wenn das Gerät das Format kann, und lässt sonst den Server umwandeln. Tonspur, Untertitel, Qualität, Ton-Verzögerung, Intro überspringen, nächste Folge und Sleeptimer sind dabei. Der Fortschritt geht zurück an Jellyfin. Unter „Abspielen mit“ lässt sich stattdessen [Plezy](https://github.com/edde746/plezy) oder die Jellyfin-App wählen.

<p>
  <img src="docs/images/detail.jpg" width="49%" alt="Detail-Fenster">
  <img src="docs/images/player.jpg" width="49%" alt="Player">
</p>

### Sidebar

Die Menü-Taste öffnet die Sidebar über jeder App. Sie ist aufgebaut wie ein Kontrollzentrum: Home Assistant, Eingangsquelle, WLAN, Audioausgang und AirPlay liegen als Kacheln in einem Raster. Im Bearbeiten-Modus lassen sich Kacheln verschieben, in der Größe ändern, ausblenden und wieder hinzufügen. Der Audioausgang wechselt zwischen TV-Lautsprecher und Bluetooth-Geräten.

<p>
  <img src="docs/images/sidebar.jpg" width="49%" alt="Sidebar">
  <img src="docs/images/sidebar-edit.jpg" width="49%" alt="Sidebar bearbeiten">
</p>

### Home Assistant

Licht, Schalter und Szenen erscheinen pro Raum, die Heizung lässt sich mit den Pfeiltasten regeln. Die Anmeldung läuft per QR-Code vom Handy. Klingelt eine smarte Türklingel, erscheint am Fernseher ein Hinweis, egal welche App gerade läuft. Mit einem smarten Türsummer öffnet man die Tür von dort aus.

Ein Receiver schaltet sich auf Wunsch mit dem Fernseher ein und wählt dessen Eingang. Beim Ausschalten des Fernsehers geht er mit aus, außer er spielt gerade etwas anderes.

<p>
  <img src="docs/images/homeassistant.jpg" width="49%" alt="Home Assistant in der Sidebar">
  <img src="docs/images/doorbell.jpg" width="49%" alt="Hinweis der Türklingel">
</p>

### Musikplayer

Läuft auf dem Receiver Musik, erscheint sie in der Leiste oben. Ein Druck auf das Cover öffnet den Player im Vollbild, mit Titel, Pause und Weiter. Kommt die Musik über Music Assistant, lässt sich auch spulen, und die Tonqualität wird angezeigt. Den Receiver wählt man einmal im Installer oder unter Launcher Konfiguration › Home Assistant.

![Musikplayer](docs/images/music.jpg)

### AirPlay

iPhone, iPad und Mac spiegeln ihren Bildschirm samt Ton auf den Fernseher, ohne Zusatzgerät. Videos aus Fotos, Safari und der YouTube-App spielt der Fernseher über AirPlay selbst ab. Kopiergeschützte Inhalte wie Netflix, Disney+ und Apple TV+ gehen nicht. Als Musik-Lautsprecher meldet sich Jellydroid nicht an.

### Jellydroid App

Für iPhone und Android gibt es die [Jellydroid App](https://github.com/eletzaa/jellydroid-app). Sie spielt Filme und Serien aus Jellyfin ab, auch als Download, und stellt Anfragen an Seerr. Ein QR-Code im Installer oder unter Launcher Konfiguration › Handy verbinden koppelt sie mit dem Fernseher. Dann steuert sie ihn, übergibt Filme und Serien an derselben Stelle und holt sie wieder zurück. Alles läuft verschlüsselt im Heimnetz. Die [Schnittstelle](docs/PHONE-INTERFACE.md) ist offen beschrieben.

### Updates

Der Launcher sucht beim Start nach einer neuen Version und zeigt, was dazukommt. Mit „Jetzt aktualisieren“ lädt und installiert er sie selbst, die Jellydroid App kann das ebenfalls anstoßen. Je nach Gerät fragt Android am Fernseher noch einmal nach. Neue Funktionen richtet man danach am Fernseher oder in der App ein. Das geht ab V1.31, ältere Versionen aktualisiert der Installer.

<p>
  <img src="docs/images/phone.jpg" width="49%" alt="Handy verbinden">
  <img src="docs/images/update.jpg" width="49%" alt="Hinweis auf eine neue Version">
</p>

### Installer

Der Installer öffnet sich als Fenster im Browser und führt durch alles: Verbindung, Name und Design, AirPlay, Jellyfin und Seerr, Home Assistant, die Kacheln der Sidebar, Apps entfernen, Sicherung und die Jellydroid App. Geräte wie Chromecast mit Google TV koppelt er per Code über kabelloses Debugging. Geändert wird erst nach Zustimmung, und alles lässt sich zurücknehmen.

![Installer](docs/images/installer.jpg)

Entwickelt und getestet wurde Jellydroid auf einem Philips-Fernseher mit Android TV 11. Launcher und Installer sind nicht an einen Hersteller gebunden. Welche vorinstallierten Apps sich entfernen lassen, unterscheidet sich je nach Gerät.

Die Bilder sind ein Nachbau der Oberfläche mit Platzhaltern statt echter Filme. Quelle und Skripte liegen in [`docs/preview/`](docs/preview/).

## Inhalt

| Ordner | Inhalt |
|---|---|
| `installer/` | Geführter Installer für Windows und Linux. Der einfachste Einstieg. |
| `launcher/` | Quellcode des Launchers, Kotlin mit Jetpack Compose for TV. |
| `docs/` | Screenshots und der Nachbau der Oberfläche, aus dem sie entstehen. |
| `scripts/` | Einzelne PowerShell-Skripte für ADB: Apps entfernen und zurückholen, Uhrzeit/DNS, Animationen. |

## Vorbereitung am Fernseher

1. Einstellungen > Geräteeinstellungen > Info: 7-mal auf „Build“ drücken, um die Entwickleroptionen freizuschalten.
2. In den Entwickleroptionen USB-Debugging und, falls vorhanden, Netzwerk-Debugging einschalten.
3. IP-Adresse notieren: Einstellungen > Netzwerk und Internet > eigenes Netzwerk.
4. Beim ersten Verbinden „Immer von diesem Computer zulassen“ bestätigen.

## Installer

- **Windows:** `installer/Installer starten (Windows).cmd` doppelklicken
- **Linux:** `bash installer/installer-linux.sh`, braucht nur python3

Der Installer lädt ADB bei Bedarf von Google. Über „Launcher aktualisieren“ kommt eine neue Version auf den Fernseher, die Einstellungen bleiben, neue Funktionen werden zur Einrichtung angeboten. Ab V1.31 geht das auch ohne Installer, siehe [Updates](#updates). Server-Adressen werden dort eingetragen, im Code und im Repo stehen keine.

Mehr dazu in [`installer/README.md`](installer/README.md).

## Einzelne Skripte

| Skript | Wirkung | Rückgängig |
|---|---|---|
| `stage1-disable.ps1` | Werbe- und Telemetrie-Apps deaktivieren | `stage1-enable.ps1` |
| `stage1-uninstall.ps1` | Dieselben Apps für Benutzer 0 entfernen | `stage1-reinstall.ps1` |
| `stage2-uninstall.ps1` | Weitere vorinstallierte Apps entfernen | `stage2-reinstall.ps1` |
| `dns-animations.ps1` | Uhrzeit und Privates DNS auf Automatisch, kürzere Animationen | `dns-animations-undo.ps1` |

ADB wird unter `platform-tools/adb.exe` im Hauptordner erwartet. Der Installer legt es dort an, alternativ die [Platform-Tools von Google](https://developer.android.com/tools/releases/platform-tools) entpacken. Die Adresse des Fernsehers kommt aus `-Ip`, sonst aus der letzten Installer-Verbindung, sonst fragt das Skript.

```powershell
.\scripts\stage2-uninstall.ps1 -Ip 192.168.1.50
.\scripts\stage2-uninstall.ps1 -Only paket1,paket2
```

## Launcher

Paketname ist `de.jellydroid.launcher`. Versionen vor V1.10 hießen anders und werden nicht überschrieben, sondern über die geführte Einrichtung neu installiert.

Viele Hersteller lassen den Startbildschirm nicht ohne Weiteres austauschen. Deshalb fängt eine Bedienungshilfe die Home-Taste ab und trägt sich nach jedem Neustart selbst wieder ein. Dafür braucht die App `WRITE_SECURE_SETTINGS`, das Installationsskript erteilt die Berechtigung per ADB.

AirPlay läuft als eigenes Modul `launcher/airplay/` in einem separaten Prozess.

### Bauen

Voraussetzungen: JDK 17, Android SDK 34, Gradle 8.9 über den Wrapper.

```bash
cd launcher
./gradlew assembleRelease
```

Alternativ in Android Studio den Ordner `launcher` öffnen, oder unter Windows `launcher/build.ps1` nutzen, das die Werkzeuge beim ersten Lauf selbst einrichtet. Der Signaturschlüssel liegt nicht im Repo. Varianten, Signatur und Umgebungsvariablen stehen in [`BUILDING.md`](BUILDING.md).

### Installieren und zurück

```powershell
.\launcher\install-launcher.ps1 -Apk <pfad-zur-apk>
.\launcher\restore-launcher.ps1                  # alter Startbildschirm, Launcher bleibt
.\launcher\restore-launcher.ps1 -Uninstall  # Launcher zusätzlich entfernen
```

### Weitergeben

`.\create-package.ps1` baut den Launcher und packt Installer und APK nach `Jellydroid.zip`, ohne persönliche Einstellungen, Sicherungen oder Protokolle. `-NoBuild` nimmt die zuletzt gebaute APK.

## Gut zu wissen

- Manche Geräte stellen bei einem echten Neustart, also Strom weg oder Update, die vorinstallierten Apps wieder her. Ohne Root lässt sich das nicht verhindern. Danach im Installer „Auswahl nach Neustart erneut anwenden“ oder Stufe 2 ausführen.
- Den Standard-Launcher von Google nicht deinstallieren. Er bleibt als Rückweg.
- Systemdienste des Herstellers nur entfernen, wenn klar ist, wofür sie da sind. Der Installer bietet bekannte kritische Pakete gar nicht erst an, auf Philips-Geräten etwa `org.droidtv.nettvregistration`.
- Alle Änderungen gelten nur für Benutzer 0 und lassen sich mit den Rückgängig-Skripten oder einem Werksreset aufheben. Nutzung auf eigene Gefahr.

## Mitarbeiten

- Aktuelle APK: `launcher/ausgabe/Jellydroid-V<x.y>.apk`, ältere Versionen in `launcher/ausgabe/archiv/`. Jede Version erhöht `versionName` und `versionCode` in `launcher/app/build.gradle.kts`.
- Vor Änderungen am Code `launcher/CODE-MAP.md` lesen. Abhängigkeiten stehen in `launcher/graphify-out/graph.json`.
- Code, Kommentare, Dateinamen und Log-Texte sind Englisch, nur sichtbare Texte sind Deutsch. Ausnahmen stehen in `launcher/CODE-MAP.md`.
- Der Installer nimmt die höchste `Jellydroid-V*.apk` neben sich oder aus `launcher/ausgabe/`.
- Keine Server-Adressen, Tokens, Schlüssel oder persönlichen Daten committen. Das Repo ist öffentlich.

## Schriften

Der Launcher bringt Inter mit. Versionen vor V1.9 enthielten eine nicht weitergebbare Schrift und sind deshalb nicht veröffentlicht.

## Installieren

### Windows

PowerShell öffnen und den Block einfügen. Er lädt den Installer und die aktuelle APK nach `Downloads\Jellydroid` und prüft die Dateien. Danach öffnet Enter den Installer. Dort geht es mit „Geführte Einrichtung“ weiter.

```powershell
[Net.ServicePointManager]::SecurityProtocol = 'Tls12'; $ProgressPreference = 'SilentlyContinue'
$repo = 'eletzaa/jellydroidtv'; $commit = (Invoke-RestMethod "https://api.github.com/repos/$repo/commits/main").sha
$raw = "https://raw.githubusercontent.com/$repo/$commit"
$target = Join-Path $env:USERPROFILE 'Downloads\Jellydroid'
$tree = (Invoke-RestMethod "https://api.github.com/repos/$repo/git/trees/${commit}?recursive=1").tree
$parts = $tree | Where-Object { $_.type -eq 'blob' -and $_.path -like 'installer/*' -and $_.path -notmatch '^installer/(launcher-interface|daten)/' }
$apk = $tree | Where-Object { $_.path -match '^launcher/ausgabe/Jellydroid-V[\d.]+\.apk$' } | Select-Object -First 1
foreach ($f in @($parts) + $apk) {
  $file = if ($f -eq $apk) { Join-Path $target (Split-Path $f.path -Leaf) } else { Join-Path $target ($f.path.Substring(10) -replace '/', '\') }
  New-Item -ItemType Directory -Force (Split-Path $file) | Out-Null
  $url = "$raw/" + (($f.path -split '/' | ForEach-Object { [uri]::EscapeDataString($_) }) -join '/')
  Write-Host "Lade $($f.path)"; Invoke-WebRequest $url -OutFile $file -UseBasicParsing
  if ((Get-Item $file).Length -ne $f.size) { throw "Unvollständig: $($f.path). Bitte noch einmal starten." }
}
Write-Host ''; Write-Host 'Fertig geladen. Enter drücken, um den Installer zu öffnen.' -ForegroundColor Green
Start-Process (Join-Path $target 'Installer starten (Windows).cmd')
```

### Linux

Terminal öffnen, den Block einfügen und mit Enter starten. Er braucht nur python3, lädt den Installer und die aktuelle APK nach `~/Downloads/Jellydroid`, prüft die Dateien und startet den Installer.

```bash
python3 - <<'PY' && bash ~/Downloads/Jellydroid/installer-linux.sh
import json, os, re, urllib.parse, urllib.request
repo = 'eletzaa/jellydroidtv'; api = f'https://api.github.com/repos/{repo}'
load = lambda u: json.load(urllib.request.urlopen(u))
commit = load(f'{api}/commits/main')['sha']; raw = f'https://raw.githubusercontent.com/{repo}/{commit}'
target = os.path.expanduser('~/Downloads/Jellydroid')
tree = load(f'{api}/git/trees/{commit}?recursive=1')['tree']
parts = [f for f in tree if f['type'] == 'blob' and f['path'].startswith('installer/') and not re.match('installer/(launcher-interface|daten)/', f['path'])]
parts += [f for f in tree if re.fullmatch(r'launcher/ausgabe/Jellydroid-V[\d.]+\.apk', f['path'])][:1]
for f in parts:
    file = os.path.join(target, os.path.basename(f['path']) if f['path'].endswith('.apk') else f['path'][10:])
    os.makedirs(os.path.dirname(file), exist_ok=True)
    print('Lade', f['path'])
    urllib.request.urlretrieve(f"{raw}/{urllib.parse.quote(f['path'])}", file)
    if os.path.getsize(file) != f['size']: raise SystemExit(f"Unvollständig: {f['path']}. Bitte noch einmal starten.")
PY
```

## Lizenz

Jellydroid steht unter der **GNU General Public License v3.0**, siehe [`LICENSE`](LICENSE).

Der AirPlay-Empfänger in `launcher/airplay/` basiert auf [android-airplay-server](https://github.com/jqssun/android-airplay-server) von jqssun und [UxPlay](https://github.com/FDH2/UxPlay), beide GPL-3.0.

| Fremder Teil | Lizenz | Lizenztext |
|---|---|---|
| android-airplay-server, UxPlay | GPL-3.0 | `launcher/airplay/src/main/cpp/third_party/UxPlay/LICENSE` |
| libplist | LGPL-2.1 | `launcher/airplay/src/main/cpp/third_party/libplist/COPYING.LESSER` |
| llhttp | MIT | `launcher/airplay/src/main/cpp/third_party/UxPlay/lib/llhttp/LICENSE-MIT` |
| Inter | SIL OFL 1.1 | `launcher/app/src/main/assets/licenses/inter-OFL.txt` |
| Material Design Icons | Pictogrammers Free License / Apache-2.0 | `launcher/app/src/main/assets/mdi-LICENSE.txt` |
| OpenSSL, Oboe über Maven | OpenSSL-Lizenz, Apache-2.0 | `launcher/airplay/README.md` |

Herkunft des AirPlay-Codes: [`launcher/airplay/README.md`](launcher/airplay/README.md).

Jellydroid ist ein privates Projekt ohne Verbindung zu Jellyfin, Seerr, Apple, Google oder einem TV-Hersteller.
