# Crown Remap

Replaces Google Wallet with Yandex Pay on double-press of the crown on Pixel Watch 4.

## How it works (`main` branch — Shizuku)

An accessibility service watches `logcat -b system` (via Shizuku, which bypasses
the Wear OS 6.1 `READ_LOGS` sandbox) for `powerPress count=2`, then launches
`com.yandex.bank/com.yb.presentation.MainActivity`.

Google Wallet stays disabled so its UI never flashes.

Two reaction modes (toggle in MainActivity, requires accessibility re-toggle to
take effect):

- **default**: `logcat -e PATTERN` — kernel-side filter, JVM only wakes on
  matches. Block-buffer adds ~500 ms latency, still fits inside the NFC
  handshake window.
- **low-latency**: no `-e`, regex on Kotlin side — ~5 ms reaction, but JVM
  wakes on every system-buffer line (more battery use).

## Setup

```sh
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk

# install Shizuku from Play Store / GitHub
# the manager APK is moe.shizuku.privileged.api

# disable Wallet (one-time, survives reboots)
adb shell pm disable-user --user 0 com.google.android.apps.walletnfcrel

# start Shizuku service (must be repeated after every watch reboot)
./scripts/start-shizuku.sh

# on watch: open Crown Remap → "Grant Shizuku" → grant in Shizuku UI
# on watch: open Accessibility settings → enable Crown Remap
```

After every watch reboot: re-run `./scripts/start-shizuku.sh`. Shizuku itself
does not auto-start.

## `accessibility-fallback` branch

Same idea without Shizuku — listens for the Wallet activity via
`onAccessibilityEvent` and overlays Yandex Pay. Wallet **must not** be disabled
on this branch (the trigger is its window-state-changed event).

Trade-off: Wallet UI flashes for ~500 ms before Yandex Pay takes focus. No
post-reboot setup, no Shizuku.

## Hardcoded targets

- Trigger: crown double-press (`powerPress … count=2` on `main`,
  `WalletThemedWearCardListActivity` event on `accessibility-fallback`)
- Target: `com.yandex.bank/com.yb.presentation.MainActivity` with
  `FLAG_ACTIVITY_NEW_TASK`

Side-button double-press (`stemPrimaryDoublePressAction`) is not intercepted.
