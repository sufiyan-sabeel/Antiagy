# Known limitations — Antiagy 1.0.0

Nothing here is a surprise to be discovered later. Each item says what is missing, why, and what would fix it.

## Not in this release

### 1. No APK has been built or installed yet

This fork was prepared in an environment with no JDK, no Android SDK, no Go and 1.6 GB of RAM — the Gradle build alone asks for a 4 GB heap. The source changes are complete and the CI workflow is written, but **the first real compile is the first GitHub Actions run**. Until that run is green, treat "it builds" as unverified.

What this means concretely: a Kotlin or Gradle mistake introduced by the rebrand would show up as a red CI run, not as a broken release. The ABI verifier and the unit-test job exist to catch exactly that.

### 2. Antiagy Studio is built, but two of its switches are not wired through yet

`Settings → Antiagy Studio` now exists and does real work:

| Control | Status |
|---|---|
| AMOLED black | **working** — pure black background and near-black container steps on the dark side |
| Accent colour | **working** — eight swatches plus "Theme default", replacing primary/secondary and their containers |
| Glass intensity | **working** — thins the surface/container tokens and the card colour |
| Reduced motion, animation speed | **saved and exposed, not applied to existing screens** |
| Editor customization | **not implemented** — the editor keeps its own appearance; there is no editor-theme setting yet |
| Terminal customization | **already upstream** — the Studio links to Settings → Terminal rather than duplicating it |
| Chat appearance | **already upstream** — chat text size, bubbles and wallpapers live in Appearance and Themes |

All of them are applied at one place, `ThemeManager.colors`, so a change repaints every screen, and they persist across
restarts (they load in `AntiGemApplication`).

**The honest gap:** reduced motion and animation speed are stored and exposed as
`AntiagyStudio.motionDurationScale`, but the animations already written across the app use their own durations, so
flipping the switch does not yet slow or stop them. Wiring that needs each animation call site to read the multiplier —
a mechanical change across many screens that has to be done with a compiler in the loop. Until then, Android's own
"Remove animations" accessibility setting still disables them, which the app already honours.

### 3. The UI redesign is not done

The interface is the upstream Compose interface with Antiagy's identity applied (icon, splash, wordmark, app name, accent colours). A redesign of the home, chat, editor, terminal and browser screens in the direction the brief describes is not included.

Why: the brief itself says to inspect first, preserve working features and make incremental changes; a screen-level redesign of a 297,000-line app cannot be verified without a build. The brand layer — which is what users see first — is done.

### 4. The Kotlin source package is still `ai.antigem`

`applicationId` is `ai.antiagy` (that is the app's real identity on the phone, its data folder and its Termux relocation target), but the Kotlin namespace and the `app/src/main/java/ai/antigem/` tree keep the upstream name. Upstream's own guide recommends exactly this: the namespace only names generated classes, and the app reads its identity at run time.

Renaming it is a mechanical change across 730+ files that must be compile-checked. It belongs in a dedicated PR once CI is green.

### 5. No screenshots

`README.md` says so plainly. Screenshots have to come from a running build on a phone.

## Functional gaps inherited from upstream, or created by the fork

### 6. armv7 is server mode only

The local Linux environment, the on-device bridge and the local agents need a 64-bit CPU. The armv7 build ships without the 64-bit glibc and without the arm64 bridge (deliberately: an incompatible executable in the APK is worse than a missing feature), and the app tells the user. Full reasoning: [docs/ARCHITECTURE-COMPATIBILITY.md](docs/ARCHITECTURE-COMPATIBILITY.md).

**Also on armv7:** the Network Interceptor engine is *downloaded* on first use and the only published builds are `arm64`/`amd64`, so the engine cannot run on a 32-bit CPU. The feature is present in the UI but non-functional there.

### 7. Some links still point at upstream projects

`github.com/antigem/termux-api`, `github.com/antigem/termux-x11`, the pets repository and the Network Interceptor release assets are **separate upstream projects** that Antiagy depends on. They are left pointing at upstream on purpose — repointing them at a repository that does not exist would break the feature. They are functional dependencies, not affiliation claims.

### 8. In-app updates follow Antiagy's own releases

`DEFAULT_VERSION_URL` and the APK URL now point at `sufiyan-sabeel/Antiagy`. That means the updater only works once this repository publishes releases, and it expects the file names `Antiagy-v<version>-arm64.apk` / `-armv7` / `-universal`. A release built without signing secrets produces `-unsigned.apk`, which the updater will not find.

### 9. Unsigned releases are refused

If the four `ANTIAGY_*` secrets are missing, the workflow builds debug APKs as artifacts and the release job fails with an explicit message rather than publishing APKs that cannot be installed over the previous version. Add the secrets to publish.

### 10. A 64-bit phone can still install the armv7 APK

Nothing stops it: Android will happily install a 32-bit APK on a 64-bit phone. The app then reports that the local environment is unavailable (it checks `TARGET_ABI == "armv7"`, not just the device ABI), so the user is told instead of being left with a setup that fails. The README tells people to install `arm64`.

## Deliberately unchanged from upstream

- The i18n format id `antigem-language`, the `~/.antigem_bridge/` checkpoint directory and the Go module paths. They are internal identifiers; renaming them would break data compatibility for no user-visible gain.
- `com.termux` strings, which the Termux relocation depends on.
- The upstream `CHANGELOG.md`, kept as history.

## Reporting

Open an issue at <https://github.com/sufiyan-sabeel/Antiagy/issues>. Please say which APK you installed (`arm64`, `universal`, `armv7`), your phone's ABI list (Settings → About → runtime info in the app) and your Android version.
