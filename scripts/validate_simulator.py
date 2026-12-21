#!/usr/bin/env python3
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
HTML = (ROOT / "simulator/index.html").read_text(encoding="utf-8")
JS = (ROOT / "simulator/app.js").read_text(encoding="utf-8")
CSS = (ROOT / "simulator/style.css").read_text(encoding="utf-8")
MANIFEST = (ROOT / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
BUILD = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
MAIN_SOURCE = "\n".join(
    path.read_text(encoding="utf-8")
    for path in (ROOT / "app/src/main/java").rglob("*.kt")
)

def fail(message: str) -> None:
    print(f"Simulator validation failed: {message}", file=sys.stderr)
    raise SystemExit(1)

ids = re.findall(r'\bid=["\']([^"\']+)["\']', HTML)
duplicates = sorted({value for value in ids if ids.count(value) > 1})
if duplicates:
    fail("duplicate HTML IDs: " + ", ".join(duplicates))

id_references = set(re.findall(r'\$\("([^"]+)"\)', JS))
missing = sorted(id_references - set(ids))
if missing:
    fail("JavaScript refers to missing HTML IDs: " + ", ".join(missing))

required_ids = {
    "robotCanvas",
    "programEditor",
    "importProgramBtn",
    "exportProgramBtn",
    "importProgramFile",
}
absent = sorted(required_ids - set(ids))
if absent:
    fail("required controls are missing: " + ", ".join(absent))

remote_asset_patterns = (
    r'<script[^>]+src=["\']https?://',
    r'<link[^>]+href=["\']https?://',
    r'@import\s+(?:url\()?["\']?https?://',
    r'url\(\s*["\']?https?://',
    r'\b(?:fetch|XMLHttpRequest)\s*\([^)]*https?://',
)
assets = HTML + "\n" + JS + "\n" + CSS
for pattern in remote_asset_patterns:
    if re.search(pattern, assets, re.IGNORECASE):
        fail("external network resource detected; all simulator assets must be bundled locally")

for marker in (
    "data-task",
    "progressBadge",
    "progressBar",
    "clearProgressBtn",
    "updateProgress",
    "ProgressRepository",
    "ProgressViewModel",
):
    if marker in HTML or marker in JS or marker in MAIN_SOURCE:
        fail(f"learning-progress tracking marker remains: {marker}")

if re.search(r'(?:setItem|getItem)\(["\']wg_progress["\']', JS):
    fail("learning progress must not be persisted or restored")
if "android.permission.INTERNET" in MANIFEST:
    fail("INTERNET permission must not be added for the offline simulator")
if 'android:name=".SimulatorActivity"' not in MANIFEST:
    fail("SimulatorActivity must be declared in AndroidManifest.xml")
if 'applicationIdSuffix = ".kcp2"' not in BUILD:
    fail("debug APK must use the side-by-side package suffix")
if 'versionNameSuffix = "-simulator"' not in BUILD:
    fail("debug APK must have a simulator version suffix")
if "syncSimulatorAssets" not in BUILD or "assets.srcDir(generatedSimulatorAssets)" not in BUILD:
    fail("Gradle must bundle the root simulator folder into APK assets")
if 'from(rootProject.file("simulator"))' not in BUILD:
    fail("Gradle asset source must be the canonical root simulator folder")

for template in ("default", "pulse", "sequence", "ptp", "positioning", "cell-cycle"):
    if not re.search(rf'["\']?{re.escape(template)}["\']?\s*:', JS):
        fail(f"expected KRL teaching template is missing: {template}")

print(
    f"Simulator assets OK: {len(ids)} HTML IDs, {len(id_references)} JavaScript ID references, "
    "six KRL templates, all resources local, no learning-progress tracking."
)
