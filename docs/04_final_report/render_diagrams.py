#!/usr/bin/env python3
"""Render PlantUML (.puml) files in docs/04_final_report/diagrams/ch* to figures/ch*.

Usage:
    python render_diagrams.py              # render all chapters
    python render_diagrams.py ch02 ch05    # render specific chapter folders
"""

from __future__ import annotations

import pathlib
import sys
import urllib.error
import urllib.request
import zlib


PLANTUML_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_"
PNG_MAGIC = b"\x89PNG\r\n\x1a\n"


def encode_plantuml(text: str) -> str:
    compressed = zlib.compress(text.encode("utf-8"))[2:-4]
    res = []
    for i in range(0, len(compressed), 3):
        b1 = compressed[i]
        b2 = compressed[i + 1] if i + 1 < len(compressed) else 0
        b3 = compressed[i + 2] if i + 2 < len(compressed) else 0
        c1 = b1 >> 2
        c2 = ((b1 & 0x3) << 4) | (b2 >> 4)
        c3 = ((b2 & 0xF) << 2) | (b3 >> 6)
        c4 = b3 & 0x3F
        res.append(
            PLANTUML_ALPHABET[c1 & 0x3F]
            + PLANTUML_ALPHABET[c2 & 0x3F]
            + PLANTUML_ALPHABET[c3 & 0x3F]
            + PLANTUML_ALPHABET[c4 & 0x3F]
        )
    return "".join(res)


def render_via_kroki(source: str) -> bytes:
    req = urllib.request.Request(
        "https://kroki.io/plantuml/png",
        data=source.encode("utf-8"),
        headers={
            "Content-Type": "text/plain; charset=utf-8",
            "User-Agent": "IT3180-BlueMoon-Report-Renderer/1.0",
        },
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=60) as resp:
        return resp.read()


def render_via_plantuml_server(source: str) -> bytes:
    encoded = encode_plantuml(source)
    url = f"https://www.plantuml.com/plantuml/png/{encoded}"
    req = urllib.request.Request(
        url,
        headers={"User-Agent": "IT3180-BlueMoon-Report-Renderer/1.0"},
        method="GET",
    )
    with urllib.request.urlopen(req, timeout=60) as resp:
        return resp.read()


def render_file(puml_path: pathlib.Path, out_path: pathlib.Path) -> None:
    source = puml_path.read_text(encoding="utf-8")
    source = source.replace("skinparam handwritten false", "!option handwritten false")
    last_err: Exception | None = None
    for name, fn in (("kroki.io", render_via_kroki), ("plantuml.com", render_via_plantuml_server)):
        try:
            data = fn(source)
            if not data.startswith(PNG_MAGIC):
                raise ValueError(f"{name} returned non-PNG payload ({len(data)} bytes)")
            out_path.parent.mkdir(parents=True, exist_ok=True)
            out_path.write_bytes(data)
            print(f"[OK] ({name}) {puml_path.name} -> {out_path.relative_to(puml_path.parents[2])} ({len(data)} bytes)")
            return
        except Exception as exc:  # noqa: BLE001
            last_err = exc
            print(f"[WARN] ({name}) failed for {puml_path.name}: {exc}", file=sys.stderr)
    raise RuntimeError(f"Failed to render {puml_path}: {last_err}")


def main() -> int:
    report_root = pathlib.Path(__file__).resolve().parent
    diagrams_dir = report_root / "diagrams"
    figures_dir = report_root / "figures"

    if not diagrams_dir.exists():
        print(f"Diagrams directory not found: {diagrams_dir}", file=sys.stderr)
        return 1

    if len(sys.argv) > 1:
        sub_dirs = [diagrams_dir / arg for arg in sys.argv[1:]]
    else:
        sub_dirs = sorted(p for p in diagrams_dir.iterdir() if p.is_dir())

    puml_files: list[tuple[pathlib.Path, pathlib.Path]] = []
    for sub_dir in sub_dirs:
        if not sub_dir.exists():
            print(f"[SKIP] Missing folder: {sub_dir}", file=sys.stderr)
            continue
        for puml_path in sorted(sub_dir.glob("*.puml")):
            out_path = figures_dir / sub_dir.name / f"{puml_path.stem}.png"
            puml_files.append((puml_path, out_path))

    if not puml_files:
        print("No .puml files found.", file=sys.stderr)
        return 1

    for puml_path, out_path in puml_files:
        render_file(puml_path, out_path)

    print(f"Done: rendered {len(puml_files)} diagram(s).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
