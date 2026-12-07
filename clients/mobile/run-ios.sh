#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

open "/Applications/Xcode.app/Contents/Applications/DeviceHub.app" || true
open "devices://device/open?id=FC34CF93-1C97-4E12-85C6-02FB2E5EA87A" || true

# SDK 52 CLI cannot use --ios on Xcode 27 (no Simulator.app).
# Start Metro, then open Expo Go on the already-booted Device Hub simulator.
(
  for _ in $(seq 1 40); do
    if curl -sf "http://127.0.0.1:8081/status" >/dev/null 2>&1; then
      xcrun simctl openurl booted "exp://127.0.0.1:8081"
      exit 0
    fi
    sleep 1
  done
) &

exec npx expo start --localhost --clear
