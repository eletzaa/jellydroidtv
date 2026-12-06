@echo off
rem Jellydroid Installer starten (Windows): kleiner Server im Hintergrund, Oberflaeche im App-Fenster
cd /d "%~dp0"
start "Jellydroid Installer" /min powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0installer-windows.ps1"
