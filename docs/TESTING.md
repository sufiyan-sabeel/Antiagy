# Testing

Honest status of what has and has not been run for this fork. **A test is only listed as passed if it actually ran.**

## What ran, in the environment that prepared this fork

| Check | Result | Evidence |
|---|---|---|
| Source clone and submodule init | **passed** | `termux-am` @ `fdc83ef`, `termux-terminal-emulator` @ `43317b7` checked out |
| Brand assets render | **passed** | all launcher PNGs (48–192 px), adaptive layers, monochrome, notification glyph, splash wordmark and the 1280×640 social preview were rendered and inspected |
| `version.json` parses and reports | **passed** | `release_version.py name/code/channel` → `1.0.0` / `169` / `stable`; the file matches the shape `app/build.gradle.kts` validates at configuration time |
| `en.json` still valid JSON | **passed** | 371 display strings rebranded, keys untouched, `format: "antigem-language"` intact |
| ABI verifier logic | **passed** | run against six synthetic APKs: correct arm64 / armv7 / universal APKs pass; an armv7 APK carrying the arm64 bridge or glibc fails; a universal APK missing an ABI fails |
| Build script argument handling | **passed** | `--help`, an unknown flag, and the `--armv7 --chroot` conflict are all rejected/explained |
| Workflow YAML validity | **passed** | parsed; 3 jobs, matrix `[arm64, armv7, universal]` |

## What has NOT run

| Check | Status | Why |
|---|---|---|
| Gradle / Kotlin compile | **not run** | no JDK, no Android SDK, no Go in the preparation environment; 1.6 GB RAM against a 4 GB Gradle heap |
| Unit tests (`:app:testDebugUnitTest`) | **not run** | same |
| Instrumentation tests | **not run** | needs a device or emulator |
| Go bridge tests | **not run** | no Go toolchain |
| APK build (any ABI) | **not run** | same |
| APK installation and launch | **not run** | no device |
| Terminal, agent, theme-persistence, upgrade/migration tests | **not run** | need a running build |

## How CI closes the gap

`.github/workflows/build-apks.yml` runs on every push and pull request:

1. **`build`** (matrix `arm64`, `armv7`, `universal`) — checks out with submodules, installs JDK 21, Go 1.26.12, the Android SDK (platform 37, NDK 27.1.12297006), builds the APK, then runs `scripts/abi_report.py` on the **built file** and fails the job if the packaged native libraries or runtime assets do not match the target. Checksums and artifacts follow.
2. **`unit-tests`** — `./gradlew :app:testDebugUnitTest` and `go test ./...` in `agy_ide_bridge`, with reports uploaded even when they fail. This job is separate from `build`, so a failing test is visible without hiding the APKs.
3. **`release`** (on a `v*` tag) — refuses to publish unsigned APKs, and otherwise creates the GitHub Release with the three APKs, `SHA256SUMS.txt` and `version.json`.

## What to check on a device, once an APK exists

These are the acceptance checks the brief asks for. None has been done yet.

```sh
adb install -r Antiagy-v1.0.0-arm64.apk
```

- The app opens and the splash shows the Antiagy mark and wordmark.
- The launcher icon and the notification glyph are the Antiagy ones.
- Settings → About reports `ai.antiagy` and variant `arm64`.
- The Linux setup completes, and the terminal prints `echo $PREFIX` → `/data/data/ai.antiagy/files/usr`.
- `pkg install -y tree && tree --version` works.
- `termux-wake-lock` shows a wake lock, `termux-open https://example.com` opens the browser (these exercise `am` and the shim components).
- An agent (for example OpenCode with a free model) replies, streams and runs a tool.
- A theme change survives a restart.
- Installing `Antiagy-v1.0.0-armv7.apk` on a 64-bit phone shows the "local environment unavailable / server mode" explanation instead of starting a setup that fails.
- On a 32-bit phone, the same explanation appears and server mode still connects.
- Installing over an earlier Antiagy build keeps projects, chats and settings.

Report results as an issue; this page will be updated with what actually passed.
