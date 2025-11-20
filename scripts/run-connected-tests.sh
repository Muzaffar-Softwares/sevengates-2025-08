#!/usr/bin/env bash
set -euo pipefail

if ! command -v adb >/dev/null 2>&1; then
  echo "[ci] adb not found on PATH" >&2
  exit 1
fi

wait_for_boot() {
  adb wait-for-device
  local boot_completed=""
  until [[ "${boot_completed}" == "1" ]]; do
    boot_completed="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
    [[ "${boot_completed}" == "1" ]] || sleep 3
  done
  adb shell input keyevent 82 || true
  adb shell wm dismiss-keyguard || true
  until adb shell cmd package resolve-activity android.intent.action.MAIN >/dev/null 2>&1; do
    sleep 3
  done
  sleep 2
}

mkdir -p artifacts/android
echo "[ci] Waiting for emulator device to be ready..."
wait_for_boot

echo "[ci] Running connected instrumentation tests..."
success=0
for attempt in 1 2; do
  if ./gradlew connectedDebugAndroidTest --stacktrace --no-daemon --max-workers=2 --console=plain --info; then
    success=1
    break
  fi
  echo "[ci] Attempt ${attempt} failed; collecting logs and retrying..."
  adb logcat -d > "artifacts/android/logcat-attempt${attempt}.txt" || true
  timeout 180s adb bugreport "artifacts/android/bugreport-attempt${attempt}.zip" || true
  if [[ "${attempt}" -lt 2 ]]; then
    adb reboot || true
    wait_for_boot
  fi
done

if [[ ${success} -ne 1 ]]; then
  echo "[ci] connectedDebugAndroidTest failed after retry." >&2
  exit 1
fi
