#!/usr/bin/env python3
"""Verify that an Antiagy APK packages the native libraries and runtime assets its
architecture is supposed to have, and nothing from another one.

This is the check the release rules ask for ("Audit every native dependency … Do not
simply change Gradle ABI filters and claim ARMv7 support"): it reads the built APK
itself, not the build configuration.

  python3 scripts/abi_report.py <apk> <arm64|armv7|universal|x86_64> [--md out.md]

Exit code 0 when the APK matches its target, 1 otherwise.
"""
import sys
import zipfile
import os
import json

EXPECT = {
    # abi: (required lib ABIs, forbidden lib ABIs, needs glibc, needs the bridge, needs netcap)
    "arm64": ({"arm64-v8a"}, {"armeabi-v7a", "x86", "x86_64"}, True, True, None),
    "armv7": ({"armeabi-v7a"}, {"arm64-v8a", "x86", "x86_64"}, False, False, None),
    "universal": ({"arm64-v8a", "armeabi-v7a"}, {"x86", "x86_64"}, True, True, None),
    "x86_64": ({"x86_64"}, {"arm64-v8a", "armeabi-v7a", "x86"}, True, True, None),
}


def inspect(apk):
    with zipfile.ZipFile(apk) as z:
        names = z.namelist()
    libs = sorted({n.split("/")[1] for n in names if n.startswith("lib/") and n.count("/") >= 2})
    lib_entries = sorted(n for n in names if n.startswith("lib/"))
    assets = {n[len("assets/"):] for n in names if n.startswith("assets/")}
    glibc = sorted(a for a in assets if a.startswith("glibc-min-"))
    bridge = "bin/agy_ide_bridge.xz" in assets
    netcap = "bin/netcap.xz" in assets
    am = "bin/am.apk" in assets
    return {
        "lib_abis": libs,
        "lib_entries": lib_entries,
        "glibc": glibc,
        "bridge": bridge,
        "netcap": netcap,
        "am": am,
        "asset_count": len(assets),
    }


def check(apk, abi):
    want, forbid, need_glibc, need_bridge, _ = EXPECT[abi]
    info = inspect(apk)
    problems = []

    got = set(info["lib_abis"])
    if not want <= got:
        problems.append(f"missing native libraries for {sorted(want - got)}")
    extra = got & forbid
    if extra:
        problems.append(f"packages another architecture's native libraries: {sorted(extra)}")

    if need_glibc:
        expected_glibc = "glibc-min-x86_64.tar.xz" if abi == "x86_64" else "glibc-min-arm64.tar.xz"
        if expected_glibc not in info["glibc"]:
            problems.append(f"missing the bundled glibc runtime ({expected_glibc})")
    elif info["glibc"]:
        problems.append(f"armv7 build must not carry a 64-bit glibc runtime, found {info['glibc']}")

    if need_bridge and not info["bridge"]:
        problems.append("missing the IDE bridge (assets/bin/agy_ide_bridge.xz)")
    if not need_bridge and info["bridge"]:
        problems.append("armv7 build must not package the arm64 IDE bridge")

    if not info["am"]:
        problems.append("missing assets/bin/am.apk (the `am` command of the terminal)")

    # netcap is a Go binary built for arm64/amd64: the armv7 APK must download it, never package it
    if abi == "armv7" and info["netcap"]:
        problems.append("armv7 build must not package the arm64 Network Interceptor engine "
                        "(assets/bin/netcap.xz); it has to download it instead")

    return info, problems


def main():
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    apk, abi = sys.argv[1], sys.argv[2]
    md = None
    if "--md" in sys.argv:
        md = sys.argv[sys.argv.index("--md") + 1]
    if abi not in EXPECT:
        sys.exit(f"unknown abi {abi!r}; expected one of {sorted(EXPECT)}")
    if not os.path.isfile(apk):
        sys.exit(f"no such APK: {apk}")

    info, problems = check(apk, abi)
    size = os.path.getsize(apk)
    ok = not problems

    lines = [
        f"### `{os.path.basename(apk)}` — target **{abi}**",
        "",
        f"- size: {size / (1024 * 1024):.1f} MiB",
        f"- packaged native libraries (`lib/<abi>/`): {', '.join(info['lib_abis']) or 'none'}",
        f"- bundled glibc runtime: {', '.join(info['glibc']) or 'none'}",
        f"- IDE bridge (`assets/bin/agy_ide_bridge.xz`): {'yes' if info['bridge'] else 'no'}",
        f"- Network Interceptor engine bundled: {'yes' if info['netcap'] else 'no (downloaded on first use)'}",
        f"- `am` command (`assets/bin/am.apk`): {'yes' if info['am'] else 'NO'}",
        f"- assets: {info['asset_count']} files",
        "",
        "**Result: " + ("PASS — matches its architecture" if ok else "FAIL") + "**",
    ]
    if problems:
        lines += ["", "Problems:"] + [f"- {p}" for p in problems]

    text = "\n".join(lines)
    print(text)
    if md:
        with open(md, "a", encoding="utf-8") as f:
            f.write(text + "\n\n")
        print(f"\nappended to {md}", file=sys.stderr)

    # machine-readable line for the workflow summary / jq
    print("ABI_REPORT_JSON " + json.dumps({
        "apk": os.path.basename(apk), "target": abi, "ok": ok,
        "lib_abis": info["lib_abis"], "problems": problems,
    }))
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
