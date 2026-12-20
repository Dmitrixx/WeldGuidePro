#!/usr/bin/env python3
"""Merge the v6 reference library into the maintained reference-only Android app.

The archive is the source for the 50 procedure articles and their illustrations.
The tracked app sources remain authoritative for navigation, diagnostics,
calculator, settings, manifest, versioning, and release signing.
"""
from __future__ import annotations

import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ARCHIVE = ROOT / "source-archives" / "WeldGuidePro_KUKA_KRC2_Q8p_v6.zip"
APP_MAIN = ROOT / "app" / "src" / "main"
PROCEDURES_REL = Path("java/com/weldguide/pro/data/Procedures.kt")
ARCHIVE_ROOT = "WeldGuidePro-main/app/src/main/"


def replace_once(source: str, pattern: str, replacement: str, label: str) -> str:
    updated, count = re.subn(pattern, lambda _match: replacement, source, count=1, flags=re.MULTILINE)
    if count != 1:
        raise RuntimeError(f"Expected one {label} replacement, found {count}")
    return updated


def normalize_v6_procedure_schema(source: str) -> str:
    """Adapt newly added v6 article entries to the maintained Procedure model."""
    matches = list(re.finditer(r"^    Procedure\\(", source, flags=re.MULTILINE))
    edits = []
    for match in matches:
        start = match.start()
        open_paren = source.find("(", match.start())
        depth = 0
        in_string = False
        escaped = False
        end = None
        for index in range(open_paren, len(source)):
            char = source[index]
            if in_string:
                if escaped:
                    escaped = False
                elif char == "\\\\":
                    escaped = True
                elif char == '"':
                    in_string = False
                continue
            if char == '"':
                in_string = True
            elif char == "(":
                depth += 1
            elif char == ")":
                depth -= 1
                if depth == 0:
                    end = index + 1
                    break
        if end is None:
            raise RuntimeError(f"Unclosed Procedure entry at offset {start}")
        block = source[start:end]
        if re.search(r"^\\s*summary\\s*=", block, flags=re.MULTILINE) and not re.search(
            r"^\\s*subtitle\\s*=", block, flags=re.MULTILINE
        ):
            block = re.sub(r"^(\\s*)summary\\s*=", r"\\1subtitle =", block, count=1, flags=re.MULTILINE)
        if not re.search(r"^\\s*icon\\s*=", block, flags=re.MULTILINE):
            title = re.search(r'^(\\s*)title\\s*=\\s*"[^"\\n]*",\\s*    if not ARCHIVE.is_file():
        raise FileNotFoundError(f"v6 source archive is missing: {ARCHIVE}")

    with zipfile.ZipFile(ARCHIVE) as archive:
        procedure_entry = ARCHIVE_ROOT + PROCEDURES_REL.as_posix()
        try:
            procedure_source = archive.read(procedure_entry).decode("utf-8")
        except KeyError as exc:
            raise RuntimeError(f"Missing source in v6 archive: {procedure_entry}") from exc

        # Bring in the complete v6 article set, while preserving maintained app logic.
        procedure_ids = re.findall(
            r'Procedure\(\s*id\s*=\s*"([^"]+)"',
            procedure_source,
            flags=re.MULTILINE,
        )
        if len(procedure_ids) != 50 or len(set(procedure_ids)) != 50:
            raise RuntimeError(
                f"Expected 50 unique v6 procedures; found {len(procedure_ids)} "
                f"({len(set(procedure_ids))} unique)"
            )

        procedure_source = normalize_v6_procedure_schema(procedure_source)

        # Correct generic TPA20 instructions carried by the older v6 archive.
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("TPA20",\s*"RED_T1_OV_CP",\s*"[^"]*"\)',
            'LegendItem("TPA20", "Диагностика по документации", '
            '"Не изменяйте \\$RED_T1_OV_CP или \\$CUSTOM.DAT как универсальное исправление. '
            'Запишите полный текст TPA20 и сверьте его с руководством KSS 5.5, '
            'версией опций и документацией именно этого поста.")',
            "TPA20 diagnostic legend",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"При TPA20 проверить[^"]*"',
            '"При TPA20 записать полный текст сообщения и сверить процедуру KSS для этого поста"',
            "TPA20 check item",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"Знаю путь к [^"]* для TPA20"',
            '"Для TPA20 записать полный текст сообщения и сверить процедуру KSS для этого поста"',
            "generic TPA20 path checklist",
        )
        procedure_source = replace_once(
            procedure_source,
            r'4\)\s*TPA20[^"]*CUSTOM\.DAT\.',
            '4) TPA20 — зафиксируйте полный текст сообщения и проверьте версию KSS, опции '
            'и конфигурацию поста по утверждённой документации; не меняйте параметры '
            'CUSTOM.DAT по универсальной инструкции.',
            "TPA20 quick diagnostic",
        )
        procedure_source = replace_once(
            procedure_source,
            r'text = "На вашем пульте KCP2 ранее появлялось сообщение TPA20[^"]*"',
            'text = "TPA20 само по себе не подтверждает наличие или неисправность ArcTech. '
            'Проверьте установленные опции, доступные технологические команды и полный '
            'текст сообщения по документации KSS 5.5 для данного контроллера."',
            "TPA20 ArcTech explanation",
        )
        procedure_source = replace_once(
            procedure_source,
            r'summary = "Как проверить установленный пакет ArcTech[^"]*"',
            'summary = "Как проверить пакет ArcTech на KUKA KR C2 (KSS 5.5), '
            'разобрать сообщение TPA20 без универсальной правки параметров и проверить '
            'сигналы SKS Q8p для конкретного поста."',
            "ArcTech article summary",
        )
        procedure_source = replace_once(
            procedure_source,
            r'title = "Устранение ошибки TPA20 в файле[^"]*"',
            'title = "Проверка диагностики TPA20"',
            "TPA20 step title",
        )
        procedure_source = replace_once(
            procedure_source,
            r'text = "Переключитесь в группу «Эксперт»[^"]*"',
            'text = "Не изменяйте \\$CUSTOM.DAT и \\$RED_T1_OV_CP как универсальное исправление. '
            'Сначала запишите полный текст сообщения TPA20, проверьте версию KSS, '
            'установленные технологические опции и журнал сообщений. Сверьте дальнейшие '
            'действия с руководством KSS 5.5 и документацией поставщика именно для этого '
            'поста. Любые изменения параметров допускаются только по утверждённой процедуре, '
            'после резервного архива и проверки последствий."',
            "TPA20 parameter instructions",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"Схема: 5 шагов проверки ArcTech и устранения TPA20"',
            '"Схема: 5 шагов проверки ArcTech и диагностики TPA20"',
            "TPA20 ArcTech diagram caption",
        )

        # Keep program-status examples explicitly separate from safety functions.
        procedure_source = replace_once(
            procedure_source,
            r'проверяйте OUT 25 на гарантированное отключение при стопе программы '
            r'\(через ArcOff или SPS\.SUB:[^"]*?ENDIF\)\.',
            'проверьте реальную реакцию на STOP/HOLD/E-STOP по процедуре данного поста. '
            'Штатный ArcOff относится к технологическому пакету, а пользовательская '
            'логика SPS.SUB на основе \\$PRO_ACT может снять только программный запрос '
            'OUT 25. \\$PRO_ACT не является safety-rated сигналом, не гарантирует '
            'отключение дуги и не заменяет ArcOff, E-STOP или защитные цепи.',
            "OUT 25 and process-status warning",
        )
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("ArcOff",\s*"ArcTech",\s*"[^"]*"\)',
            'LegendItem("ArcOff", "ArcTech", "Технологическая функция; проверяйте '
            'её назначение и реакцию на STOP/HOLD/E-STOP по версии и настройкам '
            'пакета на конкретном посту. Не является заменой защитным цепям.")',
            "ArcOff wording",
        )
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("SPS\.SUB",\s*"Без ArcTech",\s*"[^"]*"\)',
            'LegendItem("SPS.SUB", "Без ArcTech", "Пример пользовательской логики '
            'может снять программный запрос OUT 25 при выполнении условия; поведение '
            'проверяется на конкретном посту. Это не safety-функция и не замена '
            'ArcOff, E-STOP или защитным цепям.")',
            "SPS.SUB wording",
        )
        # Preserve the original per-cell WAGO observations without presenting them
        # as universal LED color rules.
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("RD",\s*"Красный",\s*"Норма для последнего узла кольца"\)',
            'LegendItem("RD", "По схеме поста", "Индикация зависит от топологии '
            'и модели; сверяйте с руководством и схемой именно этой ячейки.")',
            "WAGO RD legend",
        )
        procedure_source = replace_once(
            procedure_source,
            r'checks = listOf\("BA и RC горят зелёным при вставленном оптическом кабеле"\)',
            'checks = listOf("Состояния BA/RC/RD сверены с руководством модуля '
            'и схемой именно этой топологии")',
            "WAGO BA/RC check",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"На WAGO 750-334 горят зелёные READY, BA, RC, I/O RUN"',
            '"Индикация READY/BA/RC/I/O RUN сверена с руководством установленной '
            'модели и схемой конкретного поста"',
            "WAGO commissioning checklist",
        )
        procedure_source = replace_once(
            procedure_source,
            r'text = "Проверьте, что в настройках ArcTech \(конфигурация I/O\)[^"]*"',
            'text = "Номера сигналов IN/OUT ниже приведены как пример карты конкретного '
            'поста с WAGO 750-334. Сверяйте назначение каждого канала с электрической '
            'схемой и конфигурацией контроллера; не переносите эти номера на другую ячейку."',
            "cell-specific Q8p signal map",
        )

        # Guard against accidental regressions in the imported procedure catalogue.
        for forbidden in (
            "знаю путь к \\$custom.dat для tpa20",
            "норма для последнего узла кольца",
            "при tpa20 проверить \\$red_t1_ov_cp",
        ):
            if forbidden in procedure_source.lower():
                raise RuntimeError(f"Legacy unsafe wording remains in v6 content: {forbidden}")

        destination = APP_MAIN / PROCEDURES_REL
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(procedure_source, encoding="utf-8")

        copied = 0
        for name in archive.namelist():
            if not name.startswith(ARCHIVE_ROOT):
                continue
            relative = name[len(ARCHIVE_ROOT):]
            if not relative.startswith("res/drawable-nodpi/") or name.endswith("/"):
                continue
            source_bytes = archive.read(name)
            target = APP_MAIN / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            if target.exists():
                if target.read_bytes() != source_bytes:
                    raise RuntimeError(
                        f"Refusing to overwrite existing resource with different data: {target}"
                    )
            else:
                target.write_bytes(source_bytes)
                copied += 1

    # Check all drawable references in the final app tree, including the fixed archive's
    # pre-existing image set and the additional v6 diagrams/photos.
    available = {
        p.stem
        for p in (APP_MAIN / "res").glob("drawable*/*")
        if p.is_file()
    }
    referenced = set()
    for source_file in (APP_MAIN / "java").rglob("*.kt"):
        source = source_file.read_text(encoding="utf-8")
        referenced.update(re.findall(r"R\.drawable\.([A-Za-z_][A-Za-z0-9_]*)", source))
    missing = sorted(referenced - available)
    if missing:
        raise RuntimeError("Unresolved drawable references: " + ", ".join(missing))

    # The v6 ZIP contains a simulator activity and JavaScript simulator assets.
    # The maintained reference-only application must not restore them.
    simulator_activity = APP_MAIN / "java/com/weldguide/pro/SimulatorActivity.kt"
    simulator_assets = APP_MAIN / "assets/simulator"
    if simulator_activity.exists() or simulator_assets.exists():
        raise RuntimeError("Simulator source/assets unexpectedly present in app/src/main")
    manifest = (APP_MAIN / "AndroidManifest.xml").read_text(encoding="utf-8")
    if "SimulatorActivity" in manifest:
        raise RuntimeError("AndroidManifest still declares SimulatorActivity")

    print(f"Integrated {len(procedure_ids)} reference procedures from v6.")
    print(f"Added {copied} v6 illustration/photo resources.")
    print(f"Verified {len(referenced)} drawable references.")
    print("Simulator activity/assets remain excluded; tracked app shell was preserved.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exc:
        print(f"v6 content integration failed: {exc}", file=sys.stderr)
        raise
, block, flags=re.MULTILINE)
            if title:
                insert_at = title.end()
                block = block[:insert_at] + '\\n' + title.group(1) + 'icon = "📘",' + block[insert_at:]
        if block != source[start:end]:
            edits.append((start, end, block))
    for start, end, block in reversed(edits):
        source = source[:start] + block + source[end:]
    return source


def main() -> int:
    if not ARCHIVE.is_file():
        raise FileNotFoundError(f"v6 source archive is missing: {ARCHIVE}")

    with zipfile.ZipFile(ARCHIVE) as archive:
        procedure_entry = ARCHIVE_ROOT + PROCEDURES_REL.as_posix()
        try:
            procedure_source = archive.read(procedure_entry).decode("utf-8")
        except KeyError as exc:
            raise RuntimeError(f"Missing source in v6 archive: {procedure_entry}") from exc

        # Bring in the complete v6 article set, while preserving maintained app logic.
        procedure_ids = re.findall(
            r'Procedure\(\s*id\s*=\s*"([^"]+)"',
            procedure_source,
            flags=re.MULTILINE,
        )
        if len(procedure_ids) != 50 or len(set(procedure_ids)) != 50:
            raise RuntimeError(
                f"Expected 50 unique v6 procedures; found {len(procedure_ids)} "
                f"({len(set(procedure_ids))} unique)"
            )

        # Correct generic TPA20 instructions carried by the older v6 archive.
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("TPA20",\s*"RED_T1_OV_CP",\s*"[^"]*"\)',
            'LegendItem("TPA20", "Диагностика по документации", '
            '"Не изменяйте \\$RED_T1_OV_CP или \\$CUSTOM.DAT как универсальное исправление. '
            'Запишите полный текст TPA20 и сверьте его с руководством KSS 5.5, '
            'версией опций и документацией именно этого поста.")',
            "TPA20 diagnostic legend",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"При TPA20 проверить[^"]*"',
            '"При TPA20 записать полный текст сообщения и сверить процедуру KSS для этого поста"',
            "TPA20 check item",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"Знаю путь к [^"]* для TPA20"',
            '"Для TPA20 записать полный текст сообщения и сверить процедуру KSS для этого поста"',
            "generic TPA20 path checklist",
        )
        procedure_source = replace_once(
            procedure_source,
            r'4\)\s*TPA20[^"]*CUSTOM\.DAT\.',
            '4) TPA20 — зафиксируйте полный текст сообщения и проверьте версию KSS, опции '
            'и конфигурацию поста по утверждённой документации; не меняйте параметры '
            'CUSTOM.DAT по универсальной инструкции.',
            "TPA20 quick diagnostic",
        )
        procedure_source = replace_once(
            procedure_source,
            r'text = "На вашем пульте KCP2 ранее появлялось сообщение TPA20[^"]*"',
            'text = "TPA20 само по себе не подтверждает наличие или неисправность ArcTech. '
            'Проверьте установленные опции, доступные технологические команды и полный '
            'текст сообщения по документации KSS 5.5 для данного контроллера."',
            "TPA20 ArcTech explanation",
        )
        procedure_source = replace_once(
            procedure_source,
            r'summary = "Как проверить установленный пакет ArcTech[^"]*"',
            'summary = "Как проверить пакет ArcTech на KUKA KR C2 (KSS 5.5), '
            'разобрать сообщение TPA20 без универсальной правки параметров и проверить '
            'сигналы SKS Q8p для конкретного поста."',
            "ArcTech article summary",
        )
        procedure_source = replace_once(
            procedure_source,
            r'title = "Устранение ошибки TPA20 в файле[^"]*"',
            'title = "Проверка диагностики TPA20"',
            "TPA20 step title",
        )
        procedure_source = replace_once(
            procedure_source,
            r'text = "Переключитесь в группу «Эксперт»[^"]*"',
            'text = "Не изменяйте \\$CUSTOM.DAT и \\$RED_T1_OV_CP как универсальное исправление. '
            'Сначала запишите полный текст сообщения TPA20, проверьте версию KSS, '
            'установленные технологические опции и журнал сообщений. Сверьте дальнейшие '
            'действия с руководством KSS 5.5 и документацией поставщика именно для этого '
            'поста. Любые изменения параметров допускаются только по утверждённой процедуре, '
            'после резервного архива и проверки последствий."',
            "TPA20 parameter instructions",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"Схема: 5 шагов проверки ArcTech и устранения TPA20"',
            '"Схема: 5 шагов проверки ArcTech и диагностики TPA20"',
            "TPA20 ArcTech diagram caption",
        )

        # Keep program-status examples explicitly separate from safety functions.
        procedure_source = replace_once(
            procedure_source,
            r'проверяйте OUT 25 на гарантированное отключение при стопе программы '
            r'\(через ArcOff или SPS\.SUB:[^"]*?ENDIF\)\.',
            'проверьте реальную реакцию на STOP/HOLD/E-STOP по процедуре данного поста. '
            'Штатный ArcOff относится к технологическому пакету, а пользовательская '
            'логика SPS.SUB на основе \\$PRO_ACT может снять только программный запрос '
            'OUT 25. \\$PRO_ACT не является safety-rated сигналом, не гарантирует '
            'отключение дуги и не заменяет ArcOff, E-STOP или защитные цепи.',
            "OUT 25 and process-status warning",
        )
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("ArcOff",\s*"ArcTech",\s*"[^"]*"\)',
            'LegendItem("ArcOff", "ArcTech", "Технологическая функция; проверяйте '
            'её назначение и реакцию на STOP/HOLD/E-STOP по версии и настройкам '
            'пакета на конкретном посту. Не является заменой защитным цепям.")',
            "ArcOff wording",
        )
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("SPS\.SUB",\s*"Без ArcTech",\s*"[^"]*"\)',
            'LegendItem("SPS.SUB", "Без ArcTech", "Пример пользовательской логики '
            'может снять программный запрос OUT 25 при выполнении условия; поведение '
            'проверяется на конкретном посту. Это не safety-функция и не замена '
            'ArcOff, E-STOP или защитным цепям.")',
            "SPS.SUB wording",
        )
        # Preserve the original per-cell WAGO observations without presenting them
        # as universal LED color rules.
        procedure_source = replace_once(
            procedure_source,
            r'LegendItem\("RD",\s*"Красный",\s*"Норма для последнего узла кольца"\)',
            'LegendItem("RD", "По схеме поста", "Индикация зависит от топологии '
            'и модели; сверяйте с руководством и схемой именно этой ячейки.")',
            "WAGO RD legend",
        )
        procedure_source = replace_once(
            procedure_source,
            r'checks = listOf\("BA и RC горят зелёным при вставленном оптическом кабеле"\)',
            'checks = listOf("Состояния BA/RC/RD сверены с руководством модуля '
            'и схемой именно этой топологии")',
            "WAGO BA/RC check",
        )
        procedure_source = replace_once(
            procedure_source,
            r'"На WAGO 750-334 горят зелёные READY, BA, RC, I/O RUN"',
            '"Индикация READY/BA/RC/I/O RUN сверена с руководством установленной '
            'модели и схемой конкретного поста"',
            "WAGO commissioning checklist",
        )
        procedure_source = replace_once(
            procedure_source,
            r'text = "Проверьте, что в настройках ArcTech \(конфигурация I/O\)[^"]*"',
            'text = "Номера сигналов IN/OUT ниже приведены как пример карты конкретного '
            'поста с WAGO 750-334. Сверяйте назначение каждого канала с электрической '
            'схемой и конфигурацией контроллера; не переносите эти номера на другую ячейку."',
            "cell-specific Q8p signal map",
        )

        # Guard against accidental regressions in the imported procedure catalogue.
        for forbidden in (
            "знаю путь к \\$custom.dat для tpa20",
            "норма для последнего узла кольца",
            "при tpa20 проверить \\$red_t1_ov_cp",
        ):
            if forbidden in procedure_source.lower():
                raise RuntimeError(f"Legacy unsafe wording remains in v6 content: {forbidden}")

        destination = APP_MAIN / PROCEDURES_REL
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(procedure_source, encoding="utf-8")

        copied = 0
        for name in archive.namelist():
            if not name.startswith(ARCHIVE_ROOT):
                continue
            relative = name[len(ARCHIVE_ROOT):]
            if not relative.startswith("res/drawable-nodpi/") or name.endswith("/"):
                continue
            source_bytes = archive.read(name)
            target = APP_MAIN / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            if target.exists():
                if target.read_bytes() != source_bytes:
                    raise RuntimeError(
                        f"Refusing to overwrite existing resource with different data: {target}"
                    )
            else:
                target.write_bytes(source_bytes)
                copied += 1

    # Check all drawable references in the final app tree, including the fixed archive's
    # pre-existing image set and the additional v6 diagrams/photos.
    available = {
        p.stem
        for p in (APP_MAIN / "res").glob("drawable*/*")
        if p.is_file()
    }
    referenced = set()
    for source_file in (APP_MAIN / "java").rglob("*.kt"):
        source = source_file.read_text(encoding="utf-8")
        referenced.update(re.findall(r"R\.drawable\.([A-Za-z_][A-Za-z0-9_]*)", source))
    missing = sorted(referenced - available)
    if missing:
        raise RuntimeError("Unresolved drawable references: " + ", ".join(missing))

    # The v6 ZIP contains a simulator activity and JavaScript simulator assets.
    # The maintained reference-only application must not restore them.
    simulator_activity = APP_MAIN / "java/com/weldguide/pro/SimulatorActivity.kt"
    simulator_assets = APP_MAIN / "assets/simulator"
    if simulator_activity.exists() or simulator_assets.exists():
        raise RuntimeError("Simulator source/assets unexpectedly present in app/src/main")
    manifest = (APP_MAIN / "AndroidManifest.xml").read_text(encoding="utf-8")
    if "SimulatorActivity" in manifest:
        raise RuntimeError("AndroidManifest still declares SimulatorActivity")

    print(f"Integrated {len(procedure_ids)} reference procedures from v6.")
    print(f"Added {copied} v6 illustration/photo resources.")
    print(f"Verified {len(referenced)} drawable references.")
    print("Simulator activity/assets remain excluded; tracked app shell was preserved.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exc:
        print(f"v6 content integration failed: {exc}", file=sys.stderr)
        raise
