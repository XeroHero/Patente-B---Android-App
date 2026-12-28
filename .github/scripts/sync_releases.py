"""Brings releases.txt up to date with the published GitHub releases (JSON list on stdin).

Sections for versions without a release are kept, as are existing sections whose release
has only a placeholder description.
"""
import json
import re
import sys

PATH = "releases.txt"
SECTION = re.compile(r"^(v\d[\w.]*)\n----\n", re.MULTILINE)


def meaningful(body):
    lines = [l for l in body.splitlines() if not l.startswith("**Full Changelog**")]
    text = "\n".join(lines).strip()
    return "" if re.fullmatch(r"(?i)release\s*v?\s*[\d.]*", text) else text


def order(tag):
    return [int(n) for n in re.findall(r"\d+", tag)]


with open(PATH, encoding="utf-8") as f:
    parts = SECTION.split(f.read())
notes = {tag: text.strip() for tag, text in zip(parts[1::2], parts[2::2])}

for release in json.load(sys.stdin):
    if release["draft"]:
        continue
    tag = release["tag_name"]
    text = meaningful((release["body"] or "").replace("\r\n", "\n"))
    if text:
        notes[tag] = text
    else:
        notes.setdefault(tag, "No notes yet.")

with open(PATH, "w", encoding="utf-8", newline="\n") as f:
    f.write("\n\n".join(f"{tag}\n----\n{notes[tag]}\n" for tag in sorted(notes, key=order)))
