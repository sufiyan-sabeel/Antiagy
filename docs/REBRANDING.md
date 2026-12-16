# What Antiagy changes, and what it deliberately does not

Antiagy is a fork of [AntiGem](https://github.com/antigem/antigem) (GPL-3.0). This page lists every change so an upstream merge stays cheap and so nobody has to guess what is ours.

## Identity

| Thing | Upstream | Antiagy |
|---|---|---|
| App name | AntiGem | **Antiagy** |
| Release package (`applicationId`) | `ai.antigem` | **`ai.antiagy`** |
| Debug package | `ai.antidev` | **`io.antiagy`** |
| `am` command package | `ai.antigem` | **`ai.antiagy`** |
| Release ports (bridge / hub / browser MCP) | 1236 / 1237 / 8767 | **1250 / 1251 / 8770** |
| Debug ports | 1238 / 1239 / 8768 | **1252 / 1253 / 8771** |
| APK names | `AntiGem-v<ver>.apk` | **`Antiagy-v<ver>-arm64.apk`**, `-armv7`, `-universal` |
| Termux shim package | `ai.antigem.app` | **`ai.antiagy.app`** |
| Updater / issue / docs URLs | `github.com/antigem/antigem` | **`github.com/sufiyan-sabeel/Antiagy`** |
| Version line | 2.0.x | **1.0.0** (code 169, its own line from here) |

**Both package names are exactly 10 characters.** That is not cosmetic: Antiagy installs the official Termux bootstrap and packages, which are compiled for `/data/data/com.termux/files/usr`, and the app rewrites that string byte-for-byte for its own package. A name of any other length silently disables the rewrite and breaks `bash`, `apt`, `pkg` and the agents. See [change-package-name-and-icon.md](change-package-name-and-icon.md).

## What stays the same, on purpose

- **The Kotlin namespace is still `ai.antigem`.** It only names the generated `R`/`BuildConfig` classes and the source package; the app reads its real identity at run time (`context.packageName`, `BuildConfig.APPLICATION_ID`). Upstream's own guide says changing it "gains nothing", and moving 730+ source files without a compiler to check the result is how a fork breaks its terminal. The *app identity* is `applicationId`, and that is ours.
- **Every feature.** The five agents, terminal, editor, browser, extensions, MCP servers, Teams, Jarvis, widgets, checkpoints, Private Space, backups, mini apps, reverse engineering, automation, network interceptor, chroot, X11.
- **Internal identifiers that are not branding**: the i18n format id (`antigem-language`), `~/.antigem_bridge/` checkpoint paths, Go module paths, `com.termux.*` strings the relocation depends on.
- **The licence and the notices.** GPL-3.0, unchanged.

## Brand assets (the official logo)

`assets/branding/` holds the official Antiagy identity, derived from the supplied original by cropping, resizing and
masking only — the artwork is never redrawn, recoloured or distorted. See
[assets/branding/README.md](../assets/branding/README.md) for the file list and what uses each one.

The Android launcher assets are generated from the same source: the adaptive foreground is the mark on transparency
inside the 66% safe zone, the monochrome layer is its silhouette, the adaptive background is the flat colour of the
logo's own tile corner (`#0D1019`), and the legacy PNGs are the logo tile at 48–192 px (the round variant masked to a
circle). The splash screen uses the same foreground, so the launcher icon, the splash and the in-app icon
(`AppIconImage`) are the same artwork.

Resource **file names are unchanged** (`ic_launcher_foreground`, `ic_launcher_background`, `ic_launcher_monochrome`,
`splash_wordmark`, …) so no manifest, theme or code reference had to change; the drawn "Prism" vectors they replaced were
deleted, and the Android 12+ splash icon now points at the bitmap.

Palette used for the surrounding UI (the logo keeps its own colours): background `#0B0D10`, surface `#1C222B`,
accent `#A5C8B8`, secondary accent `#82A7A0`, text `#F2F4F3`, muted `#929BA5`.

## Build and release

- `-Pabi` accepts `arm64`, `armv7`, `universal` and `x86_64` (upstream: `arm64`, `x86_64`). Each target sets its own `abiFilters`, glibc assets, bridge packaging and `APK_SUFFIX`, so the in-app updater asks for the file of its own kind.
- `hasChroot()` is forced off for armv7 (a Linux/arm64 bridge must never end up in a 32-bit APK).
- Release signing no longer hardcodes `storePassword = "123456"`. It reads Gradle properties or `ANTIAGY_*` environment variables, and leaves the APK unsigned when no keystore is given.
- `.github/workflows/build-apks.yml` builds and verifies all three APKs, writes SHA-256 checksums and publishes a GitHub Release on a `v*` tag.
- Upstream's `release.yml` and `website.yml` were removed. `release.yml` published upstream's APK names and chroot/x86_64
  variants from the `standalone` branch, so it would have raced this workflow for the same release; `website.yml`
  deployed AntiGem's separate website repository into GitHub Pages, which is not ours to publish.
- `scripts/build_all_apks.sh` is rewritten for the four targets; `scripts/abi_report.py` is new.

## Not done yet

Antiagy also adds **Settings → Antiagy Studio** (`data/preferences/AntiagyStudio.kt`, `ui/settings/AntiagyStudioScreen.kt`):
AMOLED black, a custom accent colour, glass intensity, reduced motion and animation speed. They are applied in
`ThemeManager.colors`, the one place the app's colours come from, and keyed into its cache so a change repaints.

See [KNOWN-LIMITATIONS.md](../KNOWN-LIMITATIONS.md): the rest of the UI redesign, the source-package rename, wiring
reduced motion into the existing screens, and screenshots of a running build. Those are the next pass, not silent
omissions.
