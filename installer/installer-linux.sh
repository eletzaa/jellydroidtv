#!/usr/bin/env bash
# Jellydroid Installer (Linux): startet den kleinen Server und öffnet die Oberfläche im App-Fenster.
# Braucht nur python3 (bei fast allen Linux-Systemen vorinstalliert). adb wird bei Bedarf von Google geladen.
cd "$(dirname "$0")" || exit 1
if ! command -v python3 >/dev/null 2>&1; then
    echo "python3 fehlt. Bitte installieren, z. B.: sudo apt install python3" >&2
    exit 1
fi
exec python3 installer-linux.py "$@"
