#!/usr/bin/env bash
set -euo pipefail

# Ensure adb is available before we start issuing commands.
if ! command -v adb >/dev/null 2>&1; then
  echo "[ci] adb not found on PATH" >&2
  exit 1
fi

echo "[ci] Waiting for emulator device to be ready..."
adb wait-for-device

# Give the system a chance to finish boot animations and unlock.
boot_completed=""
until [[ "${boot_completed}" == "1" ]]; do
  boot_completed="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
  if [[ "${boot_completed}" != "1" ]]; then
    sleep 3
  fi
done

# Wake and unlock the device just in case it is still on the keyguard.
adb shell input keyevent 82 || true
adb shell wm dismiss-keyguard || true

# Some emulator images intermittently report that the package manager service
# is unavailable immediately after boot. Wait until querying the package
# manager succeeds before attempting to install the APKs.
echo "[ci] Waiting for package manager service to be available..."
until adb shell cmd package resolve-activity android.intent.action.MAIN >/dev/null 2>&1; do
  sleep 3
done

# Stabilise the device state a little more to avoid install races.
sleep 2

echo "[ci] Running connected instrumentation tests..."
./gradlew connectedDebugAndroidTest --stacktrace --no-daemon --max-workers=2 --console=plain --info
