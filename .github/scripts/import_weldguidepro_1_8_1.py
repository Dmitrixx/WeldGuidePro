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


def preserve_zoomable_component() -> None:
    """Keep the image zoom/hotspot component required by 1.8.1 ProcedureScreen."""
    source = "WeldGuideNative/app/src/main/java/com/weldguide/pro/ui/components/ZoomableImage.kt"
    with zipfile.ZipFile(OLD_ARCHIVE) as archive:
        if source not in archive.namelist():
            raise RuntimeError("Previous project archive does not contain ZoomableImage.kt")
        destination = APP_ROOT / "src/main/java/com/weldguide/pro/ui/components/ZoomableImageWithHotspots.kt"
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_bytes(archive.read(source))


def correct_procedure_safety_content() -> None:
    """Carry forward the reviewed KUKA diagnostic/safety corrections."""
    path = APP_ROOT / "src/main/java/com/weldguide/pro/data/Procedures.kt"
    source = path.read_text(encoding="utf-8")
    replacements = [
        (
            r'(LegendItem\("TPA20",\s*"RED_T1_OV_CP",\s*")[^"]*("\),)',
            r'\1Параметр выбирает ограничение CP-скорости в T1; его изменение не является универсальным исправлением TPA20. Сверьте полный текст сообщения, версию KSS и документацию конкретной ячейки.\2',
        ),
        (
            r'(checks = listOf\(")Знаю путь к .*? для TPA20("\))',
            r'\1Зафиксированы полный текст TPA20, версия KSS, источник (Src.) и конфигурация ячейки\2',
        ),
        (
            r'(subtitle = ")(Как проверить установленный пакет ArcTech.*?)(,)',
            r'\1Проверка меню и конфигурации ArcTech на KR C2; диагностика TPA20 без универсального редактирования CUSTOM.DAT.\3',
        ),
        (
            r'(text = ")(На вашем пульте KCP2 ранее появлялось сообщение TPA20.*?)(,)',
            r'\1TPA20 и значение RED_T1_OV_CP сами по себе не доказывают наличие пакета ArcTech. Проверьте список установленных опций и пунктов меню по документации конкретной версии KSS и комплектации контроллера.\3',
        ),
        (
            r'(caption = ")(Схема: 5 шагов проверки ArcTech и устранения TPA20)(")',
            r'\1Схема: проверка установленного пакета ArcTech и конфигурации\3',
        ),
        (
            r'(title = ")Устранение ошибки TPA20 в файле .*?(")',
            r'\1TPA20: сбор диагностических данных и проверка конфигурации\2',
        ),
        (
            r'(text = ")Переключитесь в группу «Эксперт».*?сделайте холодный старт\.",',
            r'\1Не редактируйте \\$CUSTOM.DAT и не меняйте \\$RED_T1_OV_CP по универсальной инструкции из этой статьи. Сохраните полный текст TPA20, номер сообщения, источник (Src.), версию KSS, имя программы и параметры конфигурации. Сверьте их с руководством именно этой версии KSS и документацией установленной ячейки; изменение машинных параметров или холодный запуск допускаются только по утверждённой сервисной процедуре квалифицированным специалистом.\.",',
        ),
        (
            r'("После сохранения сообщение TPA20 исчезло")',
            r'"Проверена причина TPA20 по полному тексту сообщения, версии KSS и документации конкретной ячейки"',
        ),
        (
            r'("При TPA20 проверить .*?CUSTOM\.DAT")',
            r'"При TPA20 зафиксировать полный текст сообщения, версию KSS, источник (Src.) и имя программы; не менять CUSTOM.DAT по общей подсказке"',
        ),
        (
            r'(text = ")(Держите Stick-out в пределах 10–14 мм.*?\.),',
            r'\1Держите Stick-out в пределах 10–14 мм от торца газового сопла до детали. Меняйте токосъёмный наконечник при овальном износе отверстия. Не считайте OUT 25 или логику SPS.SUB гарантией прекращения дуги: проверяйте штатную реакцию ArcOff/источника на STOP, HOLD и E-STOP по документации и с интегратором.\.,',
        ),
        (
            r'("На WAGO 750-334 горят зелёные READY, BA, RC, I/O RUN")',
            r'"Зафиксированы READY, BA, RC, RD, I/O RUN и I/O ERR; состояния сверены с топологией установленной шины и руководством WAGO"',
        ),
        (
            r'(text = ")(Откройте KRCListMonitor: проверьте IN 25.*?При сбое шины: конфиг → 1 → 1, затем 2\.),',
            r'\1Откройте KRCListMonitor и запишите фактические состояния входов/выходов, подтверждённые электрической схемой конкретной ячейки. Номера IN/OUT, их назначение и диагностические последовательности зависят от проекта и конфигурации; не применяйте универсальный сброс драйвера или реконфигурацию без процедуры для установленной версии KSS/INTERBUS.\.,',
        ),
        (
            r'(text = ")(1\) Проверьте 1355.*?)(?=")',
            r'\11355 — проверьте, что enabling-переключатель находится в штатном среднем положении, не фиксируйте его и не обходите safety-цепи. 220 — промежуточная цепь может оставаться заряженной около 2 минут; ожидание не заменяет изоляцию и проверку отсутствия напряжения. 106 — применяйте процедуру mastering для точной модели и измерительного инструмента. TPA20 — сохраните полный текст, Src. и версию KSS; не меняйте \\$CUSTOM.DAT или \\$RED_T1_OV_CP по общей подсказке.',
        ),
    ]
    for pattern, replacement in replacements:
        source, count = re.subn(pattern, replacement, source, count=1, flags=re.MULTILINE)
        if count != 1:
            raise RuntimeError(f"Safety correction did not match exactly once: {pattern}")
    # These old archive strings used unescaped path separators inside Kotlin literals.
    source = source.replace(r"KRC:\STEU\MADA\\$CUSTOM.DAT", r"KRC:/STEU/MADA/\\$CUSTOM.DAT")
    path.write_text(source, encoding="utf-8")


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
    preserve_zoomable_component()
    correct_procedure_safety_content()

    manifest = (APP_ROOT / "src/main/AndroidManifest.xml").read_text(encoding="utf-8")
    if "@mipmap/ic_launcher" not in manifest or "@mipmap/ic_launcher_round" not in manifest:
        raise RuntimeError("Expected launcher icon references are missing from the manifest")
    if not (APP_ROOT / "src/main/res/mipmap-hdpi/ic_launcher.png").is_file():
        raise RuntimeError("Launcher icon was not restored")
    if not (APP_ROOT / "src/main/res/drawable-nodpi/diag_frames_tcp_base.png").is_file():
        raise RuntimeError("Expected v1.8.1 reference illustrations were not imported")
    if not (APP_ROOT / "src/main/java/com/weldguide/pro/ui/components/ZoomableImageWithHotspots.kt").is_file():
        raise RuntimeError("Missing ZoomableImageWithHotspots component required by ProcedureScreen")
    procedures = (APP_ROOT / "src/main/java/com/weldguide/pro/data/Procedures.kt").read_text(encoding="utf-8")
    if "KRC:\\STEU\\MADA\\" in procedures:
        raise RuntimeError("Unescaped Windows path remnants remain in Procedures.kt")
    if "задайте значение FALSE" in procedures or "Прямой признак установленного пакета KUKA ArcTech" in procedures:
        raise RuntimeError("Unsafe generic TPA20 instructions remain in Procedures.kt")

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
