<div align="center">

<img src="assets/branding/antiagy-logo-512.png" alt="Antiagy" width="168">

# Antiagy

**AI-Powered Android Development Environment**

An AI coding workspace for Android: Antigravity, Claude Code, OpenCode, Codex and DeepSeek Harness agents, a real Linux
terminal, a code editor and a browser the agent can control — in one app.

[![Build APKs](https://github.com/sufiyan-sabeel/Antiagy/actions/workflows/build-apks.yml/badge.svg)](https://github.com/sufiyan-sabeel/Antiagy/actions/workflows/build-apks.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg)](https://developer.android.com/jetpack/compose)
[![Go](https://img.shields.io/badge/Bridge-Go-00ADD8.svg)](https://go.dev)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84.svg)](docs/ARCHITECTURE-COMPATIBILITY.md)

[Download](https://github.com/sufiyan-sabeel/Antiagy/releases) ·
[Compatibility](docs/ARCHITECTURE-COMPATIBILITY.md) ·
[Known limitations](KNOWN-LIMITATIONS.md) ·
[What changed](docs/REBRANDING.md) ·
[Testing](docs/TESTING.md)

Created by **Umaiz Sufiyan**

</div>

---

## Antiagy is a fork — read this first

Antiagy is an **independent, rebranded build of the open-source [AntiGem](https://github.com/antigem/antigem) project**.
AntiGem is licensed under the GNU General Public License v3.0; Antiagy keeps that licence, the original notices and the
original attribution (see [License and attribution](#license-and-attribution)).

- Antiagy installs as its own app (`ai.antiagy`), **next to** AntiGem, with its own data folder, its own local ports and
  its own signing key.
- Antiagy is **not affiliated with, endorsed by, or supported by** the AntiGem project, and it is not affiliated with
  Google, Anthropic, OpenAI, DeepSeek or any other AI provider.
- Every feature of the upstream app is preserved. What Antiagy changes — and what it deliberately does not — is
  documented in [docs/REBRANDING.md](docs/REBRANDING.md).
- Bug reports for Antiagy belong in [this repository's issues](https://github.com/sufiyan-sabeel/Antiagy/issues).

## Download

Get the latest APK from [Releases](https://github.com/sufiyan-sabeel/Antiagy/releases).

| File | CPU | What you get |
|---|---|---|
| `Antiagy-vX.Y.Z-arm64.apk` | 64-bit ARM (`arm64-v8a`) | **The complete app.** The local Linux environment, the on-device bridge and all five agents, offline on the phone. |
| `Antiagy-vX.Y.Z-universal.apk` | 64-bit and 32-bit ARM | The same app with both ARM CPUs in one file. Android picks the right native libraries. Larger download. |
| `Antiagy-vX.Y.Z-armv7.apk` | 32-bit ARM (`armeabi-v7a`) | **Server mode only.** The local Linux environment needs a 64-bit CPU, so this build drives an agent running on a PC or a server. |

Each release publishes `SHA256SUMS.txt` and the `version.json` that build used. While the repository has no signing
secrets configured, CI produces **debug-signed** APKs as workflow artifacts: those install for testing, but they are not
release builds.

## Install

1. Download the APK for your phone from [Releases](https://github.com/sufiyan-sabeel/Antiagy/releases).
2. Open it and allow installing from this source when Android asks.
3. Open Antiagy and let the first-run setup install the Linux environment.
4. Turn on an agent in **Settings → Agents** and sign in to it.

Upgrading from an earlier Antiagy keeps your projects, chats and settings: the package name and signing key stay the
same. **Antiagy and AntiGem can be installed at the same time** — different package names, different local ports
(Antiagy release `1250/1251/8770`, debug `1252/1253/8771`; AntiGem uses `1236/1237/8767` and `1238/1239/8768`).

## Architecture support

| Target | Native libraries | Local Linux environment | Bridge / on-device agents | Status |
|---|---|---|---|---|
| `arm64` | `arm64-v8a` | yes (arm64 glibc, bundled) | yes | **full** |
| `universal` | `arm64-v8a` + `armeabi-v7a` | yes on 64-bit phones | yes | **full on 64-bit phones** |
| `armv7` | `armeabi-v7a` | **no** — 64-bit only | **no** (server mode instead) | **limited, labelled in the app** |
| `x86_64` | `x86_64` | yes | yes | emulators / Chromebooks |

**Minimum Android 7.0 (API 24)**, `targetSdk` 28. The full reasoning, the exact blocker for 32-bit local Linux, and how
each claim is verified are in [docs/ARCHITECTURE-COMPATIBILITY.md](docs/ARCHITECTURE-COMPATIBILITY.md).

## Screenshots

Real screenshots of a released build will replace these placeholders once the signed release exists — nothing here is a
mock-up of a screen that does not run.

| Home | Chat with an agent | Code editor | Terminal |
|---|---|---|---|
| _placeholder_ | _placeholder_ | _placeholder_ | _placeholder_ |

| Themes / Antiagy Studio | Browser preview | Files and notes | Settings |
|---|---|---|---|
| _placeholder_ | _placeholder_ | _placeholder_ | _placeholder_ |

## What you get

### Five coding agents

Each agent is the real CLI of its maker, running in the app's Linux environment. The app reads their structured output,
so replies, approvals, questions, subagents and diffs appear as a proper chat instead of terminal text. Turn any of them
on in **Settings → Agents**.

| Agent | In short |
|---|---|
| **Antigravity** | Google's `agy` CLI on your Google plan: live quota, security presets, cloud agents. |
| **Claude Code** | Anthropic's `claude` CLI: your Claude plan or Console account, or another provider with your own key. |
| **OpenCode** | The open-source agent: many providers, local models (Ollama, LM Studio), free models with no account. |
| **Codex** | OpenAI's `codex` CLI with your ChatGPT account: plan mode, `/review`, queued messages. |
| **DeepSeek Harness** | DeepSeek's `dsh`: built-in providers or your own OpenAI, Anthropic or Gemini endpoint. |

### Build on the phone

- **Linux terminal** — Termux packages with `pkg`, Python, Node, Git and Go. No root, no proot, full speed.
- **Code editor and Git** — syntax highlighting, tabs, search and replace, diffs, commit, pull and push.
- **Browser** — preview your site, let the agent click around, or drive it with Playwright and Puppeteer.
- **Build Android apps** on the phone, including Kotlin/Compose, Flutter and React Native.
- **Ubuntu chroot** on rooted phones, and a **Linux desktop** through Termux:X11.
- **Checkpoints** — a hidden copy of the project before every message, to undo what an agent did.

### Chat and tools

Streaming chat with tool cards and diffs, approvals, plan mode and subagents; **Jarvis** voice control; **Teams**; built-in
**MCP servers**, plugins, skills and mini apps; Android automation; the Network Interceptor.

### Run the agents elsewhere

**Connect to PC** or **server mode** put the agents on a PC or a VPS and keep the chats on the phone. A server on the
internet is a target: read [docs/remote-server.md](docs/remote-server.md) before exposing one.

## Customization

**Settings → Antiagy Studio** (added by Antiagy) collects the appearance controls and adds its own:

| Control | State |
|---|---|
| Light / Dark / System | working — drives the existing theme mode |
| **AMOLED black** | working — pure black background and near-black containers on the dark side |
| **Accent colour** | working — eight swatches plus "Theme default" |
| **Glass intensity** | working — thins surface and card tokens |
| Reduced motion, animation speed | stored and exposed, **not yet applied** to existing screens' animations |
| Themes, wallpapers, chat text size, terminal look | upstream, reachable from the Studio page |

Editor appearance (font, syntax theme, line numbers) is **not implemented** — the editor keeps its own look. The full,
honest list is in [KNOWN-LIMITATIONS.md](KNOWN-LIMITATIONS.md).

## Requirements

- **Android 7.0 (API 24) or newer.**
- **A 64-bit CPU** (`arm64-v8a`) for the local Linux environment, the terminal and the on-device agents.
- About **4 GB of free storage** for the Linux environment and the agents.
- An account or API key with at least one provider. Antiagy never ships keys.

## Privacy

No analytics, no telemetry. API keys are encrypted at rest and stripped from logs and crash reports. Nothing leaves the
phone unless an agent you enabled talks to its provider, or you point the app at a server.

## Build from source

**You need:** JDK 21, the Android SDK with **platform 37.1** and **NDK 27.1.12297006**, Go **1.26.12**, `xz`, and Python 3.

```sh
git clone --recursive https://github.com/sufiyan-sabeel/Antiagy.git
cd Antiagy

./scripts/build_all_apks.sh --arm64      --release
./scripts/build_all_apks.sh --armv7      --release
./scripts/build_all_apks.sh --universal  --release
./scripts/build_all_apks.sh --x86_64     --release

# check what an APK actually packages
python3 scripts/abi_report.py output/Antiagy-v1.0.0-arm64.apk arm64
```

**Signing.** No keystore or password is in this repository. Provide one with Gradle properties or `ANTIAGY_*` environment
variables; the workflow sets them from repository secrets (`ANTIAGY_KEYSTORE_BASE64`, `ANTIAGY_STORE_PASSWORD`,
`ANTIAGY_KEY_ALIAS`, `ANTIAGY_KEY_PASSWORD`). Without them, `assembleRelease` produces an **unsigned** APK rather than
signing with a password committed to the repository.

### Continuous integration

[`.github/workflows/build-apks.yml`](.github/workflows/build-apks.yml) builds all three APKs on every push, verifies the
packaged ABIs and runtime assets of each one, writes SHA-256 checksums and uploads them as artifacts. A `v*` tag
publishes a GitHub Release — and refuses to publish unsigned APKs.

## Repository layout

| Path | What it is |
|---|---|
| `app/` | The Android app (Kotlin, Jetpack Compose), its resources, i18n and the Termux shim components |
| `assets/branding/` | The official Antiagy logo, app icon, mark, monochrome mark and social preview |
| `agy_ide_bridge/` | The Go bridge the app runs inside the Linux environment |
| `netcap/` | The Go Network Interceptor engine |
| `termux-am/`, `termux-terminal-emulator/` | Termux's `am` command and terminal emulator (git submodules) |
| `scripts/` | Build, release and ABI-verification scripts |
| `docs/` | Guides, including compatibility and rebranding notes |
| `version.json` | The release the build produces (version code, name, changelog) |

## Keeping up with upstream

```sh
git remote add upstream https://github.com/antigem/antigem.git
git fetch upstream
git merge upstream/standalone        # resolve conflicts, rebuild, run the ABI check
```

The rebrand is kept to a small, listed set of files ([docs/REBRANDING.md](docs/REBRANDING.md)), so an upstream merge
rarely touches them.

## License and attribution

Antiagy is distributed under the **GNU General Public License v3.0**, the same licence as the project it is built on.
The full text is in [LICENSE](LICENSE) and must not be removed.

- Upstream project: **AntiGem** — <https://github.com/antigem/antigem> (GPL-3.0).
- Termux components: **Termux**, **TermuxAm**, **Termux:X11**, **Termux:API** — <https://github.com/termux>.
- Antiagy fork, identity and release tooling: **Umaiz Sufiyan**.

Antiagy is an independent fork. The names AntiGem, Termux, Antigravity, Claude, Codex, OpenCode and DeepSeek belong to
their respective owners, and Antiagy claims no affiliation with any of them.
