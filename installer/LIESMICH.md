# Jellydroid Installer

Geführte Einrichtung für Android-TV-Geräte (getestet für Philips Android TV 11): Verbindung per ADB,
Sicherung, vorinstallierte Apps entfernen, eigenen Launcher installieren und vorkonfigurieren,
Wiederherstellung. Am Fernseher wird erst etwas geändert, wenn du in der Zusammenfassung auf „Jetzt ausführen“ drückst.

## Starten
- **Windows:** Doppelklick auf `Installer starten (Windows).cmd`. Es öffnet sich ein Fenster (Edge, sonst Chrome, sonst der Standardbrowser).
  Ein kleines PowerShell-Fenster läuft minimiert mit und schließt sich mit dem Installer.
- **Linux:** `bash installer-linux.sh`. Braucht nur `python3`. Das Fenster öffnet Chromium, Chrome, Edge oder Brave, sonst der Standardbrowser.

ADB lädt der Installer beim ersten Verbinden von Google, falls es nicht neben dem Installer (`platform-tools/`) oder im Pfad liegt.

## Aufbau
Die Oberfläche ist eine Webseite (`oberflaeche/`), die ein kleiner Server auf dem eigenen Rechner ausliefert:
`installer-windows.ps1` (PowerShell 5.1, ab Windows 10 vorhanden) bzw. `installer-linux.py` (Python 3).
Der Server hört nur auf `127.0.0.1` mit zufälligem Port, jede Anfrage braucht ein zufälliges Token aus der Fensteradresse.
Er kann nur einfache Dinge: adb ausführen, Dateien in seinen Ordnern lesen und schreiben, im Heimnetz nach offenen
Ports suchen und HTTP-Anfragen an Jellyfin, Seerr und Home Assistant weiterreichen. Die ganze Logik (Sicherung,
Apps entfernen, Launcher, `setup.json`, Update, Wiederherstellen) steht einmal in `oberflaeche/app.js` und gilt
für Windows und Linux gleich. Schließt man das Fenster, beendet sich der Server nach wenigen Sekunden.

Aussehen: wie der Installer-Entwurf der UI-Werkstatt, mit denselben Bausteinen wie im Launcher
(`oberflaeche/stil.css`). Dunkel oder hell folgt der Einstellung des Systems. Schrift: Inter (SIL Open Font License, `oberflaeche/schrift/OFL.txt`).

## Geräte mit Kopplungscode
Neuere Geräte (z. B. Chromecast mit Google TV, Android 11 und neuer) verbinden sich über „Kabelloses Debugging“ und
verlangen einmalig einen Kopplungscode. Am Gerät: Entwickleroptionen > Kabelloses Debugging > „Gerät mit Kopplungscode
koppeln“. Im Installer auf der Seite „Verbinden“ den Schalter „Gerät verlangt einen Kopplungscode“ einschalten,
IP-Adresse und Port aus dem Kopplungsfenster sowie den Code eingeben. Danach sucht der Installer den Verbindungs-Port
selbst; findet er ihn nicht, steht er am Gerät unter „IP-Adresse und Port“.

## Ablauf und Hauptmenü
Zuerst „Fernseher vorbereiten“ (lässt sich überspringen) und „Verbinden“. Danach prüft der Installer, ob Jellydroid am
Fernseher installiert ist, und zeigt das Hauptmenü. Ist Jellydroid installiert, steht „Launcher aktualisieren“ oben,
sonst „Geführte Einrichtung“. Wiederherstellen gibt es nur, wenn Jellydroid installiert ist.

| Punkt | Was passiert |
|---|---|
| Geführte Einrichtung | Fernseher und Launcher (Name, Design, AirPlay, Jellyfin, Seerr), Home Assistant, Sidebar, Apps entfernen, Sicherung, ausführen, Jellydroid App verbinden. Beim Ausführen wird zuerst gesichert (immer mit APKs der Play-Store-Apps) |
| Launcher aktualisieren | Installiert die mitgelieferte Version über die alte. Alle Einstellungen bleiben. Neue Funktionen werden erkannt und können gleich eingerichtet werden. Zum Schluss kommt der Schritt „Jellydroid App“ |
| Sicherung erstellen | Speichert App-Listen, Einstellungen und die APKs der Play-Store-Apps unter `sicherungen/` |
| Wiederherstellen | Apps zurückholen, Einstellungen und Startbildschirm zurücksetzen, Launcher entfernen |

Schrift und Streamingdienste stellt man in der Launcher-Konfiguration am Fernseher ein. Bei der ersten Einrichtung
übernimmt der Installer alle installierten Streamingdienste in die Favoritenleiste. Abgespielt wird immer mit dem
eigenen Player von Jellydroid.

Erledigte Schritte in der Liste links lassen sich anklicken, um zurückzuspringen.

## Dateien
- `daten/apps.tsv` – entfernbare Apps mit Name, Gruppe, Empfehlung und Beschreibung. Angezeigt werden nur Apps, die am
  Fernseher installiert sind. Gruppe `geschuetzt` wird gesperrt angezeigt und nie entfernt. Unbekannte Pakete stehen
  unter „Weitere Pakete (Experten)“.
- `daten/dienste.tsv`, `daten/jellyfin-apps.tsv` – Streamingdienste und Jellyfin-Apps (Schlüssel wie im Launcher).
- `daten/funktionen.tsv` – Launcher-Funktionen mit der Version, ab der es sie gibt, und der Installer-Seite zum Einrichten. Grundlage für „Launcher aktualisieren“.
- `launcher-schnittstelle/` – wie der Installer die Einstellungen an den Launcher übergibt (`setup.json`).
- Entsteht beim Benutzen: `sicherungen/`, `platform-tools/`,
  `installer-einstellungen.json` (ohne Passwörter, Tokens und Server-Adressen), `installer-protokoll.txt`.

## Launcher-APK
Die Launcher-APK heißt `Jellydroid-V<Version>.apk` (z. B. `Jellydroid-V1.18.apk`). Der Installer sucht sie neben sich
und in `../launcher/ausgabe/` und nimmt die höchste Version. Eine Auswahl gibt es nicht; die Seiten „Fernseher und Launcher“ und
„Update“ zeigen die mitgelieferte Version. Gibt es keine, nimmt er `launcher.apk` neben sich.

## Jellydroid App
Der Schritt kommt nach dem Ausführen, weil der Launcher dafür laufen muss. Er zeigt QR-Code und Code vom Fernseher und
die verbundenen Handys. Beides gilt nur, solange der Schritt offen ist (siehe `launcher-schnittstelle/SCHNITTSTELLE.md`).

## Jellyfin
Anmeldung wahlweise mit Quick Connect (Code am PC, in Jellyfin unter Profil > Quick Connect eingeben; der Code
erneuert sich nach 9 Minuten) oder mit Benutzer und Passwort. Übertragen werden nur Token, Benutzer- und Geräte-ID,
nie das Passwort.

## Schrift
Der Launcher bringt Inter mit (frei, SIL Open Font License). Seit Installer-Stand V1.21 gibt es im Installer keine
Seite „Schrift“ mehr, die Schrift wählt man in der Launcher-Konfiguration. Die Schnittstelle `config.font` bleibt
bestehen (siehe `launcher-schnittstelle/SCHNITTSTELLE.md`).

## Update und neue Funktionen
„Launcher aktualisieren“ vergleicht drei Dinge:
1. die Version der mitgelieferten APK (aus dem Dateinamen `Jellydroid-V<Version>.apk`),
2. die Funktionen in `daten/funktionen.tsv` bis zu dieser Version,
3. was am Fernseher schon eingerichtet ist: `installer-stand.txt` im Launcher-Ordner am TV
   (`/sdcard/Android/data/de.jellydroid.launcher/files/`). Die Datei schreibt der Installer nach jeder Einrichtung.
   Sie bleibt bei Updates erhalten und gilt für jeden PC. Fehlt sie (ältere Einrichtung), gilt als eingerichtet,
   was die installierte Version schon konnte.

In der Liste steht nur, was am TV noch nicht eingerichtet ist. Funktionen der neuen Version sind vorgewählt.
Funktionen, die schon die installierte Version konnte, werden ausgeschaltet vorgeschlagen. Bereits Eingerichtetes
erscheint nicht, ändern lässt es sich über die Geführte Einrichtung oder in der Launcher-Konfiguration am Fernseher.
Übersprungenes oder Ausgeschaltetes (z. B. Home Assistant „Nein“, AirPlay aus) gilt nicht als eingerichtet.
Übertragen werden nur die Felder der gewählten Funktionen, alles andere bleibt im Launcher, wie es ist.

**Neue Funktion im Launcher:** eine Zeile in `daten/funktionen.tsv` ergänzen. Braucht sie Einstellungen, dazu in
`oberflaeche/app.js` eine Seite (`page()`, Name in `STEPS` und `SEITEN`) und ihre setup.json-Felder in
`addFunktionSetup`. Ohne Seite (`-`) wird sie nur als neu angezeigt.

Damit sie sich auch nach einem Update ohne Installer einrichten lässt, kommt sie in `update/Features.kt` des Launchers
dazu, mit demselben Schlüssel. Der Fernseher und die Jellydroid App zeigen die Felder von dort.

**Updates ohne Installer (ab V1.31):** Der Launcher sucht beim Start in `launcher/ausgabe` nach einer neueren APK, die
Jellydroid App solange sie offen ist. Installiert wird am Fernseher, vor Android 12 mit einer Nachfrage von Android.
Der Installer erlaubt das bei der Einrichtung und beim Aktualisieren (`appops … REQUEST_INSTALL_PACKAGES`).

Alte APKs liegen in `launcher/ausgabe/archiv/`. Der Installer schaut dort nicht hinein.

## Umstieg auf V1.10 (neue App-Kennung)
Bis V1.9 hieß die App `de.elias.launcher`, ab V1.10 `de.jellydroid.launcher`. Für Android ist das eine neue App,
„Launcher aktualisieren“ geht deshalb einmalig nicht. Stattdessen die Geführte Einrichtung nehmen: Der Installer
installiert die neue Version, entfernt die alte samt Bedienungshilfe und Startbildschirm-Eintrag und richtet
Home-Taste und Einstellungen neu ein. Die Home-Assistant-Anmeldung muss danach einmal neu erfolgen.
