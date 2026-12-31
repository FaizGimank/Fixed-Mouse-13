# Fixed Mouse 13

Non-root Android mouse-axis remapper. Rotates physical mouse movement
(X/Y deltas) before a selected target app receives it, using Shizuku
for the privileged capture step and an Accessibility Service to track
the foreground app.

## Status
Experimental. The native engine (`fmouse.c`) captures the mouse via
`/dev/input` and re-emits rotated movement via `/dev/uinput`, tested
manually over ADB. End-to-end delivery into a real game has not been
independently verified beyond the developer's own device.

## Structure
- `src/fm/` — Kotlin-less Java app: UI, Accessibility watcher, Shizuku launch glue
- `fmouse.c` — native capture/rotate/emit engine, run via Shizuku as shell
- `AndroidManifest.xml`, `res/` — manifest and resources
- `build.sh` — command-line build script (aapt/javac/dalvik-exchange/apksigner)

## Build
Requires: JDK 17, Android platform jar, aapt, aidl, an AOSP dalvik-exchange
(or equivalent d8/dx), aarch64-linux-gnu-gcc, apksigner, zipalign, and a
`key.jks` keystore (not included). See `build.sh`.

## Not included in this repo
- `key.jks` (signing key — keep private)
- `out/` (build output / generated APK)

## License
No license chosen yet — all rights reserved by default until the author adds one.
