<div align="center">

<img src="docs/readme/icon.svg" alt="Antiagy app icon" width="112">

# Antiagy

**An AI coding environment for Android: Antigravity, Claude Code, OpenCode, Codex and DeepSeek Harness agents, a real Linux terminal, a code editor and a browser the agent can control — in one app.**

[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Go](https://img.shields.io/badge/Bridge-Go-00ADD8?style=flat-square&logo=go&logoColor=white)](https://go.dev)
[![License](https://img.shields.io/badge/License-GPLv3-blue?style=flat-square)](LICENSE)
[![Build APKs](https://github.com/sufiyan-sabeel/Antiagy/actions/workflows/build-apks.yml/badge.svg)](https://github.com/sufiyan-sabeel/Antiagy/actions/workflows/build-apks.yml)

[Download](https://github.com/sufiyan-sabeel/Antiagy/releases) · [Compatibility](docs/ARCHITECTURE-COMPATIBILITY.md) · [Known limitations](KNOWN-LIMITATIONS.md) · [What changed](docs/REBRANDING.md) · [Testing](docs/TESTING.md)

Created by **Umaiz Sufiyan**.

</div>

---

## Antiagy is a fork — read this first

Antiagy is an **independent, rebranded build of the open-source [AntiGem](https://github.com/antigem/antigem) project**. AntiGem is licensed under the GNU General Public License v3.0; Antiagy keeps that licence, the original notices and the original attribution (see [License](#license-and-attribution)).

- Antiagy installs as its own app (`ai.antiagy`), **next to** AntiGem, with its own data folder, its own local ports and its own signing key.
- Antiagy is **not affiliated with, endorsed by, or supported by** the AntiGem project, and it is not affiliated with Google, Anthropic, OpenAI, DeepSeek or any other AI provider.
- Every feature of the upstream app is preserved. What Antiagy changes — and what it deliberately does not — is documented in [docs/REBRANDING.md](docs/REBRANDING.md).
- Bug reports for Antiagy belong in [this repository's issues](https://github.com/sufiyan-sabeel/Antiagy/issues), not upstream's.

## Download

Get the latest APK from [Releases](https://github.com/sufiyan-sabeel/Antiagy/releases).

| File | CPU | What you get |
|---|---|---|
| `Antiagy-vX.Y.Z-arm64.apk` | 64-bit ARM (`arm64-v8a`) | **The complete app.** The local Linux environment, the on-device bridge and all five agents, offline on the phone. |
| `Antiagy-vX.Y.Z-universal.apk` | 64-bit and 32-bit ARM | The same app with both ARM CPUs in one file. Android picks the right native libraries. Larger download. |
| `Antiagy-vX.Y.Z-armv7.apk` | 32-bit ARM (`armeabi-v7a`) | **Server mode only.** The local Linux environment needs a 64-bit CPU, so this build drives an agent running on a PC or a server. |

Each release also publishes `SHA256SUMS.txt` and the `version.json` that build used.

**Which one do I need?** Almost everyone wants `arm64`. Install `armv7` only if your phone is 32-bit only — the app tells you when it is. Full details, including what the armv7 build cannot do and why, are in [docs/ARCHITECTURE-COMPATIBILITY.md](docs/ARCHITECTURE-COMPATIBILITY.md).

## Screenshots

The interface is the upstream app's interface with the Antiagy identity on top (icon, splash, wordmark, app name, colours). In-app screenshots of a released build will be added here after the first CI build of this fork; the brand assets are in [brand/](brand/) and the social preview is [brand/github-social-preview.png](brand/github-social-preview.png).

## What you get

### Five coding agents

Each agent is the real CLI of its maker, running in the app's Linux environment. The app reads their structured output, so replies, approvals, questions, subagents and diffs appear as a proper chat instead of terminal text. Turn any of them on in **Settings → Agents**.

| Agent | In short |
|---|---|
| **Antigravity** | Google's `agy` CLI on your Google plan: live quota, security presets, cloud agents. |
| **Claude Code** | Anthropic's `claude` CLI: your Claude plan or Console account, or another provider with your own key. |
| **OpenCode** | The open-source agent: many providers, local models (Ollama, LM Studio), free models with no account. |
| **Codex** | OpenAI's `codex` CLI with your ChatGPT account: plan mode, `/review`, queued messages. |
| **DeepSeek Harness** | DeepSeek's `dsh`: built-in providers or your own OpenAI, Anthropic or Gemini endpoint. |

### Build on the phone

- **Linux terminal** — Termux packages with `pkg`, Python, Node, Git and Go. No root, no proot, full speed.
- **Code editor and Git** — a touch-friendly editor with syntax highlighting, tabs, search and replace, diffs, commit, pull and push.
- **Browser** — preview your site, let the agent click around, or drive it with Playwright and Puppeteer.
- **Build Android apps** on the phone, including Kotlin/Compose, Flutter and React Native.
- **Ubuntu chroot** on rooted phones, and a **Linux desktop** (XFCE, LXQt) through Termux:X11.
- **Checkpoints** — a hidden copy of the project before every message, to undo what an agent did.

### Chat and tools

- **Chat** with streaming replies, tool cards with diffs, approvals, plan mode, subagents, images and costs.
- **Jarvis** — use the app by voice; **Teams** — AI members with a role, a memory and their own agent.
- **Built-in MCP servers**, **plugins**, **skills** and **mini apps** extend what the agents can do.
- **Android automation** — agents tap, type and read the phone when you allow it.
- **Network Interceptor** — see, edit and replay what apps on your phone send.

### Your phone, your way

Themes (light, dark and custom, with wallpapers), home-screen widgets, floating chat, a private space for passwords and keys, notes, a file manager and backups.

### Run the agents elsewhere

**Connect to PC** or **server mode** put the agents on a PC or a VPS and keep the chats on the phone. A server on the internet is a target: read the security notes in [docs/remote-server.md](docs/remote-server.md) before you expose one.

## Requirements

- **Android 7.0 (API 24) or newer.** `minSdk` is 24, `targetSdk` is 28.
- **A 64-bit CPU** (`arm64-v8a`) for the local Linux environment, the terminal and the on-device agents. 32-bit phones can install Antiagy and use server mode.
- About **4 GB of free storage** for the Linux environment and the agents, plus room for your projects.
- An account or API key with at least one provider. Antiagy never ships keys.

## Install

1. Download the APK for your phone from [Releases](https://github.com/sufiyan-sabeel/Antiagy/releases).
2. Open it and allow installing from this source when Android asks.
3. Open Antiagy and let the first-run setup install the Linux environment.
4. Turn on an agent in **Settings → Agents** and sign in to it.

Upgrading from an earlier Antiagy keeps your projects, chats and settings: the package name and signing key stay the same. **Antiagy and AntiGem can be installed at the same time** — they use different package names and different local ports (Antiagy release `1250/1251/8770`, debug `1252/1253/8771`; AntiGem uses `1236/1237/8767` and `1238/1239/8768`).

## AI provider setup

Antiagy does not include, proxy or resell any AI service, and it does not hardcode a key.

- **Subscription agents** (Antigravity, Claude Code, Codex) sign in with the provider's own flow. The app stores the resulting credentials in its encrypted private storage.
- **API keys** (OpenCode, DeepSeek Harness, custom providers) are entered in the app and kept encrypted; they are never written to logs, and the crash reporter strips them from what it shows you.
- **Local models** run on the phone through the on-device engine, or on a machine you point the agent at. Local, remote and subscription-based agents are labelled separately in the app, so you can always tell what is running where.
- If a provider is not configured, the app says so — it never shows an agent as available without a working integration.

## Linux terminal setup

The terminal is real Termux — its bootstrap, its packages and its `pkg`/`apt`. Antiagy does not fork Termux and does not use proot: it installs the official bootstrap and rewrites each package for its own app path, which works because `ai.antiagy` has the same length as `com.termux` (10 characters). See [docs/change-package-name-and-icon.md](docs/change-package-name-and-icon.md) for why that length is load-bearing.

```sh
echo $PREFIX          # /data/data/ai.antiagy/files/usr
pkg install -y tree   # apt works
tree --version
```

If you install the *full* environment from a hosted rootfs, run `pkg reinstall termux-tools` once so `termux-open`, `termux-wake-lock` and `termux-setup-storage` talk to Antiagy instead of the app that built the rootfs.

## Customization

Settings holds the appearance and behaviour controls: light/dark/AMOLED themes and accent colours, wallpapers and glass intensity, animation and reduced-motion settings, chat bubble and editor themes, terminal theme, font and font size, scrollback, navigation layout, haptics and widget appearance. Choices persist across restarts.

**Settings → Antiagy Studio** (added by Antiagy) collects the appearance controls that upstream spread out, and adds
three of its own: **AMOLED black**, a **custom accent colour** and **glass intensity**. Reduced motion and animation
speed are there too, but they are only stored for now — see
[KNOWN-LIMITATIONS.md](KNOWN-LIMITATIONS.md#2-antiagy-studio-is-built-but-two-of-its-switches-are-not-wired-through-yet)
for exactly what is and is not wired through.

## Privacy

- No analytics and no telemetry are built in.
- API keys and tokens are encrypted at rest; they are not written to logs or crash reports.
- Nothing leaves the phone unless an agent you turned on talks to its provider, or you point the app at a server.
- The Linux environment and your projects live in the app's private storage. Uninstalling the app deletes them — use Backups first.

## Troubleshooting

| What you see | Cause | Fix |
|---|---|---|
| `pkg`/`apt` fail and mention `com.termux` | The app's package name is not 10 characters, so the Termux files were not rewritten | Install the official Antiagy APK (`ai.antiagy`); a rebuild with a longer `applicationId` needs the whole Termux bootstrap rebuilt for it |
| The Linux setup page says the environment cannot run here | You are on the `armv7` build or a 32-bit phone | Install the `arm64` or `universal` APK, or use server mode / Connect to PC |
| An agent's commands do nothing and logcat names another app | `am` sends intents as a different package | Build the `am` module with your own `TERMUX_PACKAGE_NAME` (see `termux-am-build/build.gradle.kts`) |
| The bridge will not start while AntiGem is also running | Both apps picked the same local port | Antiagy uses `1250/1251/8770`; change the ports in `app/build.gradle.kts` if you run several forks |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | A build with the same package name but a different signing key is installed | Uninstall the old one (this deletes its data) or sign with the same key |
| An APK from Releases is called `-unsigned` | The workflow had no signing secrets | Add the four `ANTIAGY_*` secrets described in [Build from source](#build-from-source) |

## Build from source

**You need:** JDK 21, the Android SDK with **platform 37** and **NDK 27.1.12297006**, Go **1.26.12**, `xz`, and Python 3 for the release scripts. Initialise the Termux submodules first.

```sh
git clone --recursive https://github.com/sufiyan-sabeel/Antiagy.git
cd Antiagy

# the three shipped builds (debug by default; add --release to sign and shrink)
./scripts/build_all_apks.sh --arm64      --release
./scripts/build_all_apks.sh --armv7      --release
./scripts/build_all_apks.sh --universal  --release

# emulators and Intel/AMD Chromebooks
./scripts/build_all_apks.sh --x86_64     --release
```

APKs land in `output/`. Each build is checked against what its architecture must contain:

```sh
python3 scripts/abi_report.py output/Antiagy-v1.0.0-arm64.apk arm64
```

**Signing.** No keystore or password is in this repository. Provide one with Gradle properties or environment variables; the release workflow sets these from secrets:

```sh
keytool -genkeypair -v -keystore app/release.jks -alias antiagy -keyalg RSA -keysize 4096 -validity 10000
export ANTIAGY_KEYSTORE_FILE="$PWD/app/release.jks"
export ANTIAGY_STORE_PASSWORD='…' ANTIAGY_KEY_ALIAS='antiagy' ANTIAGY_KEY_PASSWORD='…'
./scripts/build_all_apks.sh --arm64 --release
```

Without a keystore, `assembleRelease` produces an **unsigned** APK (`-unsigned.apk`) instead of signing with a password committed to the repository.

### Continuous integration

[`.github/workflows/build-apks.yml`](.github/workflows/build-apks.yml) builds all three APKs on every push and pull request, verifies the packaged ABIs and runtime assets of each one, writes SHA-256 checksums and uploads them as artifacts. Push a `v*` tag to publish a GitHub Release with the APKs, `SHA256SUMS.txt` and `version.json`.

Add these repository secrets for signed releases:

| Secret | Value |
|---|---|
| `ANTIAGY_KEYSTORE_BASE64` | `base64 -w0 app/release.jks` |
| `ANTIAGY_STORE_PASSWORD` | the keystore password |
| `ANTIAGY_KEY_ALIAS` | the key alias |
| `ANTIAGY_KEY_PASSWORD` | the key password |

Never commit a keystore, a password or a token. The workflow writes the keystore from the secret on the runner and the runner is discarded.

## Architecture support

| Target | Native libraries | Local Linux environment | Bridge / on-device agents | Status |
|---|---|---|---|---|
| `arm64` | `arm64-v8a` | yes (arm64 glibc, bundled) | yes | **full** |
| `universal` | `arm64-v8a` + `armeabi-v7a` | yes on 64-bit phones | yes | **full on 64-bit phones** |
| `armv7` | `armeabi-v7a` | **no** — 64-bit only | **no** (server mode instead) | **limited, labelled in the app** |
| `x86_64` | `x86_64` | yes | yes | emulators / Chromebooks |

The full reasoning, the exact blocker for 32-bit local Linux, and how each claim is verified are in [docs/ARCHITECTURE-COMPATIBILITY.md](docs/ARCHITECTURE-COMPATIBILITY.md).

## Project layout

| Path | What it is |
|---|---|
| `app/` | The Android app (Kotlin, Jetpack Compose), its resources, i18n and the Termux shim components |
| `agy_ide_bridge/` | The Go bridge the app runs inside the Linux environment |
| `netcap/` | The Go Network Interceptor engine |
| `termux-am/` | Termux's `am` command (git submodule), built with Antiagy's package name |
| `termux-terminal-emulator/` | Termux's terminal emulator source (git submodule) |
| `termux-terminal-emulator-build/`, `termux-am-build/` | Gradle modules that build those two submodules |
| `scripts/` | Build, release and ABI-verification scripts |
| `brand/` | The Antiagy logo, mark, monochrome mark and social preview (SVG + PNG) |
| `docs/` | Guides, including the compatibility and rebranding notes |
| `version.json` | The release the build produces (version code, name, changelog) |

## Keeping up with upstream

Antiagy tracks the upstream project by merging, not by copying files around:

```sh
git remote add upstream https://github.com/antigem/antigem.git
git fetch upstream
git merge upstream/standalone        # resolve conflicts, rebuild, run the ABI check
```

The rebrand is deliberately kept to a small, listed set of files (see [docs/REBRANDING.md](docs/REBRANDING.md)), so an upstream merge rarely touches them. `version.json` is the one file that will always conflict: Antiagy keeps its own version line and takes upstream's code changes by hand.

## License and attribution

Antiagy is distributed under the **GNU General Public License v3.0**, the same licence as the project it is built on. The full text is in [LICENSE](LICENSE) and must not be removed.

- Upstream project: **AntiGem** — <https://github.com/antigem/antigem> (GPL-3.0).
- Termux components: **Termux**, **TermuxAm**, **Termux:X11**, **Termux:API** — <https://github.com/termux> (GPL-3.0 and others; see each project).
- Antiagy fork, identity and release tooling: **Umaiz Sufiyan**.

Antiagy is an independent fork. The names AntiGem, Termux, Antigravity, Claude, Codex, OpenCode and DeepSeek belong to their respective owners, and Antiagy claims no affiliation with any of them.
