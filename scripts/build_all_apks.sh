#!/usr/bin/env bash
# -----------------------------------------------------------------------------
# Antiagy APK build & output packager
#
#   ./scripts/build_all_apks.sh --arm64   [--release]   the complete app (default)
#   ./scripts/build_all_apks.sh --armv7   [--release]   server-mode-only 32-bit build
#   ./scripts/build_all_apks.sh --universal [--release] both ARM ABIs in one APK
#   ./scripts/build_all_apks.sh --x86_64  [--release]   emulators / Intel Chromebooks
#
#   --chroot        arm64 build with the Ubuntu chroot's Linux bridge (-Pchroot=true)
#   --netcap=MODE   bundle | download (default: whatever the build type does)
#
# Output goes to output/:  Antiagy-v<version>-<abi>.apk  (release)
#                          Antiagy-v<version>-<abi>-debug.apk  (debug)
# The version comes from version.json (the newer of its stable release and its beta).
# -----------------------------------------------------------------------------
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUTPUT_DIR="${ROOT_DIR}/output"

MODE="debug"
ABI="arm64"
CHROOT=""
NETCAP=""

for arg in "$@"; do
    case "$arg" in
        --release|-r)   MODE="release" ;;
        --debug|-d)     MODE="debug" ;;
        --arm64)        ABI="arm64" ;;
        --armv7)        ABI="armv7" ;;
        --universal)    ABI="universal" ;;
        --x86_64)       ABI="x86_64" ;;
        --chroot)       CHROOT="true" ;;
        --netcap=*)     NETCAP="${arg#--netcap=}" ;;
        -h|--help)      sed -n '2,20p' "${BASH_SOURCE[0]}"; exit 0 ;;
        *) echo "unknown argument: $arg (see --help)" >&2; exit 2 ;;
    esac
done

case "${ABI}" in
    arm64)     ARCHIVE="antiagy-arm64" ;;
    armv7)     ARCHIVE="antiagy-armv7" ;;
    universal) ARCHIVE="antiagy-universal" ;;
    x86_64)    ARCHIVE="antiagy-x86_64" ;;
esac

GRADLE_ARGS=(-Pabi="${ABI}")
if [[ "${ABI}" == "x86_64" && "${CHROOT}" == "true" ]]; then
    echo "the x86_64 build always carries the chroot bridge: drop --chroot" >&2
    exit 2
fi
if [[ "${ABI}" == "armv7" && "${CHROOT}" == "true" ]]; then
    echo "the armv7 build has no Ubuntu chroot: the Linux environment is 64-bit only, drop --chroot" >&2
    exit 2
fi
if [[ "${CHROOT}" == "true" ]]; then
    GRADLE_ARGS+=(-Pchroot=true)
    ARCHIVE="${ARCHIVE}-chroot"
fi
if [[ -n "${NETCAP}" ]]; then
    GRADLE_ARGS+=(-Pnetcap="${NETCAP}")
fi

VERSION_NAME=$(python3 "${SCRIPT_DIR}/release_version.py" name "${ROOT_DIR}/version.json")
VERSION_CODE=$(python3 "${SCRIPT_DIR}/release_version.py" code "${ROOT_DIR}/version.json")
CHANNEL=$(python3 "${SCRIPT_DIR}/release_version.py" channel "${ROOT_DIR}/version.json")

echo "================================================================="
echo "Antiagy ${MODE} build for ${ABI}${CHROOT:+ (chroot)}"
echo "version ${VERSION_NAME} (code ${VERSION_CODE}, ${CHANNEL})"
echo "================================================================="

mkdir -p "${OUTPUT_DIR}"
APKS_SRC="${ROOT_DIR}/app/build/outputs/apk"

if [[ "${MODE}" == "release" ]]; then
    "${ROOT_DIR}/gradlew" -p "${ROOT_DIR}" :app:assembleRelease "${GRADLE_ARGS[@]}"
    SRC="${APKS_SRC}/release/${ARCHIVE}-release.apk"
    # a build without a keystore leaves the APK unsigned, and AGP names it accordingly
    [[ -f "${SRC}" ]] || SRC="${APKS_SRC}/release/${ARCHIVE}-release-unsigned.apk"
    if [[ ! -f "${SRC}" ]]; then
        echo "no release APK found (looked for ${ARCHIVE}-release[-unsigned].apk)" >&2
        ls -la "${APKS_SRC}/release" >&2 || true
        exit 1
    fi
    case "${SRC}" in
        *-unsigned.apk) DEST="Antiagy-v${VERSION_NAME}-${ABI}-unsigned.apk" ;;
        *)              DEST="Antiagy-v${VERSION_NAME}-${ABI}.apk" ;;
    esac
else
    "${ROOT_DIR}/gradlew" -p "${ROOT_DIR}" :app:assembleDebug "${GRADLE_ARGS[@]}"
    SRC="${APKS_SRC}/debug/${ARCHIVE}-debug.apk"
    DEST="Antiagy-v${VERSION_NAME}-${ABI}-debug.apk"
fi

cp "${SRC}" "${OUTPUT_DIR}/${DEST}"

echo
echo "built: output/${DEST}"
ls -lh "${OUTPUT_DIR}/${DEST}"
