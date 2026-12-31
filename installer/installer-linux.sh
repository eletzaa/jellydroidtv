#!/usr/bin/env bash
# Jellydroid Installer (Linux): starts the small server and opens the UI in an app window.
# Only needs python3 (preinstalled on almost every Linux system). adb is downloaded from Google if needed.
cd "$(dirname "$0")" || exit 1
if ! command -v python3 >/dev/null 2>&1; then
    echo "python3 fehlt. Bitte installieren, z. B.: sudo apt install python3" >&2
    exit 1
fi
exec python3 installer-linux.py "$@"
