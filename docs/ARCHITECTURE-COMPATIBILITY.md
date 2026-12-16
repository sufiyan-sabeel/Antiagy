# Architecture support and compatibility

This page answers one question honestly: **on which Android CPUs does Antiagy actually work, and what exactly is missing on the others.**

Antiagy ships three ARM builds from one source tree. They differ in more than a Gradle ABI filter — they differ in which native libraries, which glibc runtime and which Go binaries are inside the APK, and therefore in what the app can do.

## The table

| | `arm64` | `universal` | `armv7` |
|---|---|---|---|
| File | `Antiagy-vX.Y.Z-arm64.apk` | `Antiagy-vX.Y.Z-universal.apk` | `Antiagy-vX.Y.Z-armv7.apk` |
| Native libraries (`lib/`) | `arm64-v8a` | `arm64-v8a` + `armeabi-v7a` | `armeabi-v7a` |
| Bundled glibc runtime | arm64 (`assets/glibc-min-arm64.tar.xz`) | arm64 | **none** |
| IDE bridge (`assets/bin/agy_ide_bridge.xz`) | arm64 Go binary | arm64 Go binary | **none** |
| `am` command (`assets/bin/am.apk`) | yes | yes | yes |
| Chat, editor, browser, notes, settings, widgets | yes | yes | yes |
| Terminal app + Termux packages | yes | yes on 64-bit phones | **no local environment** |
| On-device agents (Antigravity, Claude Code, OpenCode, Codex, DeepSeek Harness) | yes | yes on 64-bit phones | **no** |
| Server mode / Connect to PC | yes | yes | **yes — this is what the build is for** |
| Ubuntu chroot (rooted phones) | optional (`--chroot`) | no | **no** |

## Why armv7 cannot have the local Linux environment

This is not a missing build flag. It is a stack of hard blockers, each verified in the source:

1. **The glibc runtime is 64-bit only.** `app/src/abi/` contains `arm64` and `x86_64` only. There is no 32-bit glibc bundle to ship, so `extractGlibcMinAsset()` finds no asset and the local environment cannot start. Building one is a separate project (a 32-bit glibc, cross-compiled and tested against Android's seccomp and linker behaviour).
2. **The IDE bridge is a Go binary built for `GOARCH=arm64`.** `app/build.gradle.kts` builds it with `GOOS=android GOARCH=arm64` (`amd64` for x86_64, linked through the NDK's clang). A `GOARCH=arm` build needs cgo, `GOARM=7` and an `armv7a-linux-androideabi24` clang, and the bridge's own dependencies would have to build for 32-bit. An arm64 binary inside an armv7 APK is exactly the "incompatible executable" the release rules forbid, so the armv7 build **deletes** it instead of packing it (`deleteBridgeAssetForArmv7`).
3. **The Termux packages the app installs are built for 64-bit ARM.** `getBootstrapArch()` maps the device ABI to a bootstrap (`aarch64`, `arm`, `x86_64`, `i686`), and only the 64-bit bootstraps are exercised by the app's own setup path.
4. **The upstream project made the same call.** Its own `abiFilters` comment says armeabi-v7a is kept so 32-bit phones *"can install the app and use server mode (bridge on a PC)"* — not to run a local environment.

So the armv7 APK is deliberately the *app without the Linux environment*: chat, editor, browser, settings, files and server mode, driving an agent that runs on a PC or a server.

## How the app tells the user

The app does not pretend. `LocalEnvironmentManager.isUnsupported32BitDevice()` returns true when the device has no 64-bit ABI **or** when the installed build is the armv7 one (`BuildConfig.TARGET_ABI == "armv7"`, so it is also caught on a 64-bit phone running the wrong APK). Onboarding, the Linux setup page and the chat screen already read that value to explain what cannot run instead of offering a setup that would fail.

## How each claim is checked

`scripts/abi_report.py` reads the **built APK** — not the build configuration — and fails the CI job when an APK does not match its target:

- the `lib/<abi>/` entries must be exactly the expected set (`arm64-v8a`, `armeabi-v7a`, or both);
- no entry from another architecture may be present (`x86`, `x86_64`, or the other ARM ABI);
- the arm64 and universal APKs must carry `assets/glibc-min-arm64.tar.xz` and the bridge;
- the **armv7 APK must carry neither**, and must still carry `assets/bin/am.apk`.

The workflow appends the report to the run summary, so every build publishes its own evidence.

## What is *not* verified

The ABI check proves what is packaged. It does not prove the app runs. Nobody has installed these APKs on a 32-bit phone or a 64-bit phone yet in this fork: the build runs in CI and the first run is the real test. See [TESTING.md](TESTING.md) for exactly what has and has not run.
