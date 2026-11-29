#!/usr/bin/env python3
"""Point upstream's screens at the fork's drop-ins — run again after every upstream sync.

    tools/shiroikuma/apply_imports.py            apply
    tools/shiroikuma/apply_imports.py --check    list what would change, change nothing (exit 1 if any)

Three rewrites, each of them a change upstream's own lines survive:

1. Material widgets -> the fork's drop-ins of the same name and parameters
   (com.maxrave.simpmusic.shiroikuma.m3): only the import line changes.
2. The toast library's showToast -> the fork's, which passes the toast roles.
3. Compose's named colours in upstream's screens -> role-backed names (SkWhite, SkBlack, ...),
   which are exactly the literal they replace while the fork's theme is off.

Nothing under a `shiroikuma` directory is touched, and a line marked `sk-stock-fallback` keeps its
literal.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SOURCES = [ROOT / "composeApp/src", ROOT / "androidApp/src"]
M3 = "androidx.compose.material3"
OURS = "com.maxrave.simpmusic.shiroikuma.m3"
WIDGETS = [
    "Button", "TextButton", "OutlinedButton", "FilledTonalButton", "ElevatedButton", "FloatingActionButton",
    "Switch", "Checkbox", "RadioButton", "Slider", "AlertDialog", "DropdownMenuItem",
]
# Files whose call sites use a Material overload the drop-in does not carry.
SKIP_WIDGET = {
    # The state-driven Slider overload with its own thumb and track; it already draws from the scheme.
    "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/component/ValueSlider.kt": {"Slider"},
}
COLOURS = {
    "White": "SkWhite", "Black": "SkBlack", "Gray": "SkGray", "LightGray": "SkLightGray",
    "DarkGray": "SkDarkGray", "Red": "SkRed", "Green": "SkGreen",
}
# Pictures that leave the app, codes a camera reads, and the theme tables themselves keep their literals.
COLOUR_SCOPE = "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/"
COLOUR_SKIP = re.compile(r"/ui/theme/|/ui/icon/|/shiroikuma/|Share(?!d)|Wrapped|wrapped|Receipt|Taste|taste/|Sync|Qr|QR|Capture")


def add_import(text: str, line: str) -> str:
    if line + "\n" in text:
        return text
    m = re.search(r"^import .*$", text, re.M)
    if not m:
        return text
    return text[: m.start()] + line + "\n" + text[m.start():]


def rewrite(path: Path) -> str:
    rel = path.relative_to(ROOT).as_posix()
    text = path.read_text(encoding="utf-8")
    if "/shiroikuma/" in rel:
        return text
    star = re.search(rf"^import {re.escape(M3)}\.\*$", text, re.M) is not None
    for name in WIDGETS:
        if name in SKIP_WIDGET.get(rel, ()):
            continue
        if not re.search(rf"(?<![\w.]){name}\(", text):
            continue
        if re.search(rf"^\s*(?:internal |private |public )?fun {name}\(", text, re.M):
            continue
        explicit = f"import {M3}.{name}"
        other = re.search(rf"^import (?!{re.escape(M3)}\.|{re.escape(OURS)}\.)[\w.]+\.{name}$", text, re.M)
        if other:
            continue
        has = re.search(rf"^{re.escape(explicit)}$", text, re.M) is not None
        if not has and not star:
            continue
        text = re.sub(rf"^{re.escape(explicit)}\n", "", text, flags=re.M)
        text = add_import(text, f"import {OURS}.{name}")
    text = text.replace("import multiplatform.network.cmptoast.showToast\n", f"import {OURS}.showToast\n")
    if rel.startswith(COLOUR_SCOPE) and not COLOUR_SKIP.search(rel):
        used = set()
        lines = text.split("\n")
        for i, line in enumerate(lines):
            if "sk-stock-fallback" in line or line.lstrip().startswith(("import ", "//", "*", "/*")):
                continue
            for lit, role in COLOURS.items():
                new = re.sub(rf"(?<![\w.])Color\.{lit}(?!\w)", role, line)
                if new != line:
                    used.add(role)
                    line = new
            lines[i] = line
        text = "\n".join(lines)
        for role in sorted(used):
            text = add_import(text, f"import com.maxrave.simpmusic.shiroikuma.{role}")
    return text


def main() -> int:
    check = "--check" in sys.argv
    changed = []
    for src in SOURCES:
        for path in sorted(src.rglob("*.kt")):
            old = path.read_text(encoding="utf-8")
            new = rewrite(path)
            if new != old:
                changed.append(path.relative_to(ROOT).as_posix())
                if not check:
                    path.write_text(new, encoding="utf-8")
    for c in changed:
        print(("would change " if check else "changed ") + c)
    print(f"{len(changed)} file(s)")
    return 1 if (check and changed) else 0


if __name__ == "__main__":
    sys.exit(main())
