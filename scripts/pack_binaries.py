#!/usr/bin/env python3
"""Pack binary files as base64 text so they can travel through text-only pushes.

Usage:
  python3 scripts/pack_binaries.py pack    # binaries -> .binaries-b64/**/*.b64 + BINARY_MANIFEST.json
  python3 scripts/pack_binaries.py unpack  # .binaries-b64/**/*.b64 -> original paths, verify hashes
  python3 scripts/pack_binaries.py check   # verify binaries on disk match BINARY_MANIFEST.json
"""
from __future__ import annotations
import base64, hashlib, json, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACKED = ROOT / ".binaries-b64"
MANIFEST = ROOT / "BINARY_MANIFEST.json"
BINARY_SUFFIXES = {".png", ".jpg", ".jpeg", ".ttf", ".jar", ".webp", ".ogg"}
SKIP_DIRS = {"__pycache__", ".git", "build", ".gradle", ".kotlin", ".binaries-b64"}


def binaries() -> list[Path]:
    return sorted(
        p for p in ROOT.rglob("*")
        if p.is_file() and p.suffix.lower() in BINARY_SUFFIXES
        and not (SKIP_DIRS & set(p.relative_to(ROOT).parts))
    )


def entry(path: Path) -> dict:
    data = path.read_bytes()
    return {"path": str(path.relative_to(ROOT)), "bytes": len(data),
            "sha256": hashlib.sha256(data).hexdigest()}


def pack() -> int:
    files = binaries()
    for path in files:
        out = PACKED / (str(path.relative_to(ROOT)) + ".b64")
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(base64.encodebytes(path.read_bytes()).decode("ascii"), encoding="ascii")
    MANIFEST.write_text(json.dumps(
        {"schema": 1,
         "note": "binaries travel as base64 in .binaries-b64/; CI unpacks and verifies sha256",
         "files": [entry(p) for p in files]}, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8")
    print(f"packed {len(files)} binaries into {PACKED.name}/, manifest written")
    return 0


def unpack() -> int:
    if not PACKED.is_dir():
        print("no .binaries-b64/ directory; nothing to unpack")
        return 0
    count = 0
    for packed in sorted(PACKED.rglob("*.b64")):
        rel = str(packed.relative_to(PACKED))[: -len(".b64")]
        target = ROOT / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(base64.b64decode(packed.read_text(encoding="ascii")))
        count += 1
    print(f"unpacked {count} binaries")
    return check()


def check() -> int:
    if not MANIFEST.exists():
        print("BINARY_MANIFEST.json missing; run pack first", file=sys.stderr)
        return 1
    recorded = {e["path"]: e for e in json.loads(MANIFEST.read_text(encoding="utf-8"))["files"]}
    problems = []
    for rel, want in recorded.items():
        path = ROOT / rel
        if not path.is_file():
            problems.append(f"missing: {rel}")
        elif hashlib.sha256(path.read_bytes()).hexdigest() != want["sha256"]:
            problems.append(f"hash mismatch: {rel}")
    if problems:
        print("binary check failed:", file=sys.stderr)
        for problem in problems:
            print(" -", problem, file=sys.stderr)
        return 1
    print(f"binary check ok: {len(recorded)} files match manifest")
    return 0


if __name__ == "__main__":
    command = sys.argv[1] if len(sys.argv) > 1 else "pack"
    raise SystemExit({"pack": pack, "unpack": unpack, "check": check}.get(command, pack)())
