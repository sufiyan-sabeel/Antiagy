# Testing

What has actually been run, what it produced, and what is still unverified. **A check is only listed as passed if it
ran and its result was inspected.**

## Continuous integration — run 50076632600 (commit `96c640f3`), all four jobs green

| Job | Result |
|---|---|
| `APK arm64` | success — build, ABI verification, checksums, upload |
| `APK armv7` | success — including the Network Interceptor pin and the "no arm64 binary" check |
| `APK universal` | success |
| `Unit tests` | success — 286 executed, 284 passed, 2 skipped, 0 failed |
| `Publish the GitHub Release` | skipped (no `v*` tag, and no signing secrets — by design) |

### The APKs, verified by downloading them and re-hashing

| File | Size | `lib/` ABIs | SHA-256 |
|---|---|---|---|
| `Antiagy-v1.0.0-arm64-debug.apk` | 76.0 MiB | `arm64-v8a` | `236613cbcc95d06ef34beb013d4c1d54d9034f3a462f854f1cba1c201aa8eb14` |
| `Antiagy-v1.0.0-armv7-debug.apk` | 66.1 MiB | `armeabi-v7a` | `9036f6555fe6e1de8d12fb24e5f9fab59a072cdd303c3c3e3bbd3dd6d4b2f4c3` |
| `Antiagy-v1.0.0-universal-debug.apk` | 76.0 MiB | `arm64-v8a` + `armeabi-v7a` | `ea24dd2fa6c6be51fe392570faae16da369ae2379147186309531ccbd2425e3b` |

Each hash was recomputed locally and matches the `SHA256SUMS.txt` the build published.

### What the APKs contain, read from the files

| Check | arm64 | armv7 | universal |
|---|---|---|---|
| package | `io.antiagy` | `io.antiagy` | `io.antiagy` |
| versionName / versionCode | 1.0.0 / 169 | 1.0.0 / 169 | 1.0.0 / 169 |
| minSdk / targetSdk | 24 / 28 | 24 / 28 | 24 / 28 |
| app label | Antiagy Dev | Antiagy Dev | Antiagy Dev |
| bundled glibc | yes (arm64) | **none** | yes (arm64) |
| IDE bridge | yes | **none** | yes |
| Network Interceptor engine | bundled | **not bundled** (downloads; arm64-only, so unusable on 32-bit) | bundled |
| signed | yes (APK Signature Scheme v2/v3 block) | yes | yes |

`io.antiagy` is the **debug** package name, which is what CI builds while the repository has no signing secrets. The
release identity is `ai.antiagy` and appears only in a signed release build.

## Unit tests — the exact numbers

| | |
|---|---|
| test classes | 54 |
| tests executed | **286** |
| passed | **284** |
| skipped | 2 |
| failed | **0** |
| excluded from the run | **9** |

**The 9 excluded tests are `CodexTranscriptTest`.** They replay recorded Codex app-server traffic from
`src/test/resources/codex/`, and that folder **has never existed in any commit of this repository** (`git ls-tree` and
`git log` on the path are both empty), so every one of them fails with a `NullPointerException` in the fixture loader.
They are excluded in `app/build.gradle.kts` with that reason written next to the exclusion; the class itself is untouched
and passes again as soon as the recordings are added. **So it is 284 passed of 286 executed, not "295 passed".**

One test was fixed rather than excluded: `TermuxRelocationTest.generatedScriptsAreValidShell` validated a **bash** script
with `sh -n`. The generated dispatcher starts with `#!<prefix>/bin/bash` and uses bash arrays (`EXTRA_ARGS=()`), which
dash rejects with `Syntax error: "(" unexpected`. It now checks a bash script with bash.

## Earlier failures and what they were

Each of these was diagnosed from the log or the artifact, not guessed:

| Failure | Cause | Fixed by |
|---|---|---|
| all jobs failed at "Set up the Android SDK" | `android-actions/setup-android` runs `sdkmanager tools`, which cmdline-tools 16 no longer publishes | installing the SDK packages directly |
| `platforms;android-37` not found | Google publishes `android-37.0` / `android-37.1` | install both 37 revisions |
| "Could not find kotlin-stdlib / jsr305 / bcprov / javawriter / httpmime" | Maven Central unreachable from the runner; Gradle reports that as "not found" | resolve through `repo1.maven.org` and Google's Central mirror |
| armv7 failed at the netcap pin | `gh` unauthenticated in that step, so `published()` was false | pass `GH_TOKEN` |
| unit tests failed in 10s on a plugin | a restored Gradle cache held a negative entry from before the mirror fix | purge the module cache in that job too |
| `toggleRowSemantics` would not compile | trailing lambda bound to `enabled: Boolean`, not `onCheckedChange` | named argument |
| `Platform declaration clash: setAmoled(Z)V` ×5 | a `var` with a Compose delegate already generates `setX` | mutators renamed to `updateX` |
| armv7 APK contained `assets/bin/netcap.xz` | a debug build bundles netcap by default; the flag was only passed to the other targets | armv7 passes `--netcap=download`; the ABI check now fails if it is present |

## NOT tested

| Check | Status |
|---|---|
| Installation on a device or emulator | **not done** — no Android device or emulator is available here |
| App launch, first-run setup | **not done** |
| Linux terminal, `pkg`/`apt`, the agents talking to a provider | **not done** |
| Upgrade over an earlier Antiagy build (data migration) | **not done** |
| Theme changes and settings persistence across a restart | **not done** — the code paths exist, nothing has exercised them |
| Reduced motion / animation speed affecting existing screens | **not implemented** — the values are stored and exposed only |
| Instrumentation tests | **not run** |

Compiling and packaging an APK is not device testing. Everything in the table above stays unverified until someone
installs a build and uses it.

## Acceptance checks for a device

```sh
adb install -r Antiagy-v1.0.0-arm64-debug.apk
```

- The launcher icon is the official logo; the splash shows it; Settings → About shows it.
- Settings → About reports `io.antiagy` (debug) or `ai.antiagy` (release), variant `arm64`.
- Settings → Antiagy Studio opens, and AMOLED / accent / glass change the app immediately and survive a restart.
- The Linux setup completes; `echo $PREFIX` → `/data/data/<package>/files/usr`; `pkg install -y tree` works.
- `termux-wake-lock` and `termux-open https://example.com` work (they exercise `am` and the shim components).
- An agent replies, streams and runs a tool.
- Installing the armv7 APK on a 64-bit phone shows the "local environment unavailable / server mode" explanation.
- Installing over an earlier build keeps projects, chats and settings.

Report results as an issue; this page is updated with what actually passed.
