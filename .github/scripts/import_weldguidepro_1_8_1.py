#!/usr/bin/env python3
"""Materialize the uploaded WeldGuidePro 1.8.1 Android sources into the repository.

This migration runs once inside the PR validation job. The job builds the
materialized source before committing it to the PR branch.
"""
from __future__ import annotations

import re
import shutil
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
NEW_ARCHIVE = ROOT / "WeldGuidePro_1.8.1_KUKA_PRO.zip"
OLD_ARCHIVE = ROOT / "WeldGuidePro_v1.7.1_fixed.zip"
IMPORT_SCRIPT = Path(__file__).resolve()
APP_ROOT = ROOT / "app"


def extract_new_app() -> int:
    prefix = "WeldGuidePro-1.8.1/app/"
    with zipfile.ZipFile(NEW_ARCHIVE) as archive:
        bad = archive.testzip()
        if bad:
            raise RuntimeError(f"New source archive has a CRC failure: {bad}")
        members = [
            info for info in archive.infolist()
            if not info.is_dir() and info.filename.startswith(prefix)
        ]
        if len(members) != 123:
            raise RuntimeError(f"Expected 123 Android module files, found {len(members)}")
        for info in members:
            relative = info.filename[len("WeldGuidePro-1.8.1/"):]
            destination = ROOT / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_bytes(archive.read(info))
    return len(members)


def preserve_launcher_icons() -> int:
    prefix = "WeldGuideNative/app/src/main/res/"
    pattern = re.compile(
        r"^WeldGuideNative/app/src/main/res/mipmap-(?:mdpi|hdpi|xhdpi|xxhdpi|xxxhdpi)/"
        r"ic_launcher(?:_round)?\.png$"
    )
    with zipfile.ZipFile(OLD_ARCHIVE) as archive:
        members = [info for info in archive.infolist() if pattern.match(info.filename)]
        if len(members) != 10:
            raise RuntimeError(f"Expected 10 existing launcher icon resources, found {len(members)}")
        for info in members:
            relative = info.filename[len(prefix):]
            destination = APP_ROOT / "src/main/res" / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_bytes(archive.read(info))
    return len(members)


def remove_step_block(text: str, start_marker: str, next_marker: str) -> str:
    start = text.find(start_marker)
    if start < 0:
        return text
    end = text.find(next_marker, start)
    if end < 0:
        raise RuntimeError(f"Cannot find workflow step boundary after {start_marker!r}")
    return text[:start] + text[end:]


def update_workflows() -> None:
    pr_path = ROOT / ".github/workflows/reference-pr-check.yml"
    pr = pr_path.read_text(encoding="utf-8")
    old_paths = """      - "app/**"
      - "WeldGuidePro_1.8.1_KUKA_PRO.zip"
      - "WeldGuidePro_v1.7.1_fixed.zip"
      - "build.gradle.kts"
      - "settings.gradle.kts"
      - ".github/workflows/reference-pr-check.yml"
      - ".github/scripts/**"
      - "source-archives/**"
"""
    new_paths = """      - "app/**"
      - "WeldGuidePro_1.8.1_KUKA_PRO.zip"
      - "build.gradle.kts"
      - "settings.gradle.kts"
      - ".github/workflows/reference-pr-check.yml"
"""
    if old_paths not in pr:
        raise RuntimeError("PR workflow paths block did not match")
    pr = pr.replace(old_paths, new_paths, 1)
    pr = remove_step_block(
        pr,
        "      - name: Import complete WeldGuidePro 1.8.1 source archive\n",
        "      - name: Set up JDK 17\n",
    )
    pr = remove_step_block(
        pr,
        "      - name: Restore missing Android source and images from project archive\n",
        "      - name: Set up JDK 17\n",
    )
    pr = remove_step_block(
        pr,
        "      - name: Integrate v6 reference procedures and illustrations\n",
        "      - name: Set up JDK 17\n",
    )
    # The committed workflow no longer needs write access or the one-time migration step.
    pr = pr.replace("permissions:\n  contents: write", "permissions:\n  contents: read", 1)
    pr = pr.replace(
        "      - name: Checkout\n        uses: actions/checkout@v4\n        with:\n          ref: ${{ github.event.pull_request.head.ref }}\n          fetch-depth: 0\n",
        "      - name: Checkout\n        uses: actions/checkout@v4\n",
        1,
    )
    pr = remove_step_block(
        pr,
        "      - name: Commit imported 1.8.1 app source to PR branch\n",
        "      - name: Remove temporary signing material\n",
    )
    pr = pr.replace(
        '          sha256sum "$APK"\n          echo "APK validation passed with an ephemeral PR-only key; this artifact is not a distributable release."',
        '          BADGING="$("$ANDROID_HOME/build-tools/34.0.0/aapt" dump badging "$APK")"\n'
        '          grep -F "package: name=\'com.weldguide.pro\' versionCode=\'12\' versionName=\'1.8.1\'" <<< "$BADGING"\n'
        '          sha256sum "$APK"\n'
        '          echo "APK validation passed with an ephemeral PR-only key; this artifact is not a distributable release."',
        1,
    )
    if any(x in pr for x in ("WeldGuidePro_v1.7.1_fixed.zip", "source-archives/", "prepare_v6_reference_content.py", "Import complete WeldGuidePro")):
        raise RuntimeError("PR workflow still contains a legacy archive dependency")
    pr_path.write_text(pr, encoding="utf-8")

    release_path = ROOT / ".github/workflows/release.yml"
    release = release_path.read_text(encoding="utf-8")
    release = remove_step_block(
        release,
        "      - name: Restore missing Android source and resources from fixed project archive\n",
        "      - name: Set up JDK 17\n",
    )
    release = remove_step_block(
        release,
        "      - name: Integrate v6 reference procedures and illustrations\n",
        "      - name: Set up JDK 17\n",
    )
    release = release.replace(
        '          TAG="v1.7.4"\n'
        '          TITLE="WeldGuidePro 1.7.4 — complete v6 reference update"\n'
        '          NOTES="WeldGuidePro 1.7.4 final reference-only update. Integrates all 50 procedures and photos/diagrams from the v6 source archive, retains the reference-first app shell, removes simulator/training modes, and includes the KUKA diagnostic and welding-calculator corrections. This release contains the permanently signed Release APK only; the APK signature is verified and its SHA-256 checksum is attached."',
        '          VERSION_NAME="$(sed -nE \'s/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"([^"]+)".*/\\1/p\' app/build.gradle.kts | head -n 1)"\n'
        '          VERSION_CODE="$(sed -nE \'s/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*([0-9]+).*/\\1/p\' app/build.gradle.kts | head -n 1)"\n'
        '          : "${VERSION_NAME:?Could not read versionName from app/build.gradle.kts}"\n'
        '          : "${VERSION_CODE:?Could not read versionCode from app/build.gradle.kts}"\n'
        '          TAG="v${VERSION_NAME}"\n'
        '          TITLE="WeldGuidePro ${VERSION_NAME} — KUKA reference update"\n'
        '          NOTES="WeldGuidePro ${VERSION_NAME} (versionCode ${VERSION_CODE}). Full-source KUKA KR C2 / SKS Q8p offline reference update. This release contains the permanently signed Release APK only; its APK signature is verified and its SHA-256 checksum is attached."',
        1,
    )
    if any(x in release for x in ("WeldGuidePro_v1.7.1_fixed.zip", "source-archives/", "prepare_v6_reference_content.py", "bundleRelease", ".aab", "AAB", "App Bundle", 'TAG="v1.7.4"')):
        raise RuntimeError("Release workflow still contains a legacy archive, AAB, or fixed version reference")
    release_path.write_text(release, encoding="utf-8")


def main() -> None:
    if not NEW_ARCHIVE.is_file() or not OLD_ARCHIVE.is_file():
        raise FileNotFoundError("Expected current and legacy source archives are not both present")
    app_files = extract_new_app()
    icon_files = preserve_launcher_icons()

    manifest = (APP_ROOT / "src/main/AndroidManifest.xml").read_text(encoding="utf-8")
    if "@mipmap/ic_launcher" not in manifest or "@mipmap/ic_launcher_round" not in manifest:
        raise RuntimeError("Expected launcher icon references are missing from the manifest")
    if not (APP_ROOT / "src/main/res/mipmap-hdpi/ic_launcher.png").is_file():
        raise RuntimeError("Launcher icon was not restored")
    if not (APP_ROOT / "src/main/res/drawable-nodpi/diag_frames_tcp_base.png").is_file():
        raise RuntimeError("Expected v1.8.1 reference illustrations were not imported")

    # The source contains 46 Procedure entries; keep the public README count accurate.
    readme = ROOT / "README.md"
    text = readme.read_text(encoding="utf-8")
    text = text.replace("В приложении включено 50 справочных процедур", "В приложении включено 46 справочных процедур")
    readme.write_text(text, encoding="utf-8")

    update_workflows()

    for path in (
        ROOT / "WeldGuidePro_v1.7.1_fixed.zip",
        ROOT / "source-archives/WeldGuidePro_KUKA_KRC2_Q8p_v6.zip",
        ROOT / ".github/scripts/prepare_v6_reference_content.py",
        ROOT / ".github/workflows/inspect-uploaded-archive.yml",
    ):
        if path.exists():
            path.unlink()
    source_dir = ROOT / "source-archives"
    if source_dir.exists():
        try:
            source_dir.rmdir()
        except OSError:
            pass
    if IMPORT_SCRIPT.exists():
        IMPORT_SCRIPT.unlink()

    print(f"Imported {app_files} complete Android module files from the 1.8.1 archive.")
    print(f"Preserved {icon_files} launcher icon resources from the prior project archive.")
    print("Removed obsolete archives and the obsolete v6 integration helper.")
    print("Updated both workflows to build/publish signed APK only.")
    print("Release workflow now reads versionName/versionCode from app/build.gradle.kts.")


if __name__ == "__main__":
    main()
