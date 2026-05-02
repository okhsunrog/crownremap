#!/usr/bin/env bash
# Start Shizuku service on a Wear OS device via adb.
# Run this every time the watch reboots — Shizuku does not auto-start.

set -euo pipefail

if ! adb get-state >/dev/null 2>&1; then
    echo "ERROR: no adb device connected" >&2
    exit 1
fi

APK_PATH=$(adb shell pm path moe.shizuku.privileged.api 2>/dev/null | head -1 | sed 's/^package://' | tr -d '\r')
if [[ -z "$APK_PATH" ]]; then
    echo "ERROR: moe.shizuku.privileged.api is not installed" >&2
    exit 1
fi
APK_DIR="${APK_PATH%/base.apk}"

ABI=$(adb shell getprop ro.product.cpu.abi | tr -d '\r')
case "$ABI" in
    armeabi-v7a) LIB="arm" ;;
    arm64-v8a)   LIB="arm64" ;;
    x86)         LIB="x86" ;;
    x86_64)      LIB="x86_64" ;;
    *)           echo "ERROR: unsupported ABI: $ABI" >&2; exit 1 ;;
esac

STARTER="${APK_DIR}/lib/${LIB}/libshizuku.so"
echo "Launching: $STARTER"
adb shell "$STARTER"

sleep 1
if adb shell ps -A -u shell 2>/dev/null | grep -q shizuku_server; then
    PID=$(adb shell ps -A -u shell | awk '/shizuku_server/{print $2; exit}' | tr -d '\r')
    echo "OK: shizuku_server running (pid $PID)"
else
    echo "ERROR: shizuku_server not detected after start" >&2
    exit 1
fi
