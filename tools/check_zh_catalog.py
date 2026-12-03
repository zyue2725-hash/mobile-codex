#!/usr/bin/env python3
"""Validate a Simplified Chinese UI catalog against Mobile Codex's English catalog.

The Chinese catalog must be complete before the language is exposed in either UI.
This check intentionally rejects missing keys and mismatched named placeholders.
"""
import argparse
import json
import re
import sys
from pathlib import Path

PLACEHOLDER = re.compile(r"\{([A-Za-z][A-Za-z0-9_]*)\}")

def load(path):
    with Path(path).open(encoding="utf-8") as stream:
        value = json.load(stream)
    if not isinstance(value, dict) or not all(
        isinstance(k, str) and isinstance(v, str) for k, v in value.items()
    ):
        raise ValueError(f"{path}: expected a JSON object containing string values")
    return value

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--english", default="app/src/main/assets/translations-en.json")
    parser.add_argument("--chinese", default="app/src/main/assets/translations-zh-Hans.json")
    parser.add_argument("--web", default="app/src/main/assets/web/translations-zh-Hans.js")
    args = parser.parse_args()
    english = load(args.english)
    chinese = load(args.chinese)
    missing = sorted(english.keys() - chinese.keys())
    extra = sorted(chinese.keys() - english.keys())
    bad = []
    for key in english.keys() & chinese.keys():
        if sorted(PLACEHOLDER.findall(english[key])) != sorted(PLACEHOLDER.findall(chinese[key])):
            bad.append(key)
    if missing or extra or bad:
        print(f"English entries: {len(english)}; Chinese entries: {len(chinese)}")
        if missing:
            print(f"Missing Chinese translations ({len(missing)}):")
            for key in missing[:30]: print(f"  - {key}")
        if extra: print("Unexpected keys: " + ", ".join(extra[:30]))
        if bad: print("Placeholder mismatches: " + ", ".join(bad[:30]))
        return 1
    web = Path(args.web).read_text(encoding="utf-8")
    expected = "window.MobileCodexChinese = " + json.dumps(chinese, ensure_ascii=False, indent=2) + ";"
    if web.strip() != expected:
        print(f"{args.web}: web catalog does not exactly match the Android JSON catalog")
        return 1
    print(f"OK: {len(english)} complete Chinese entries; placeholders and Android/Web parity verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
