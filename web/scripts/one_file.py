#!/usr/bin/env python3
"""Puts the page together: index.html with its style, its scripts, the courses and the engine in it.

    python3 web/scripts/one_file.py > web/dist/index.html

A page of one file comes whole or not at all. The parts of a page of many files can come from two versions: for ten minutes after a
release the caches on the way still have old files, each for a time of its own (web/README.md).
"""
import base64
import gzip
from pathlib import Path
import re
import sys

from catalogue import catalogue

WEB = Path(__file__).resolve().parents[1]
STYLE = re.compile(r'<link rel="stylesheet" href="\./([\w.]+)">')
SCRIPT = re.compile(r'(<script [^>]*?) src="\./([\w.]+)"></script>')
IMPORT = re.compile(r"^import .* from '\./([\w.]+)';\n", re.M)


def read(name):
    return (WEB / name).read_text(encoding='utf-8')


def script(name, there):
    """A script after those it imports, as one script; `there` are the ones that need not come again. No two of them may give the
    same name on their top level: a browser would refuse the whole."""
    there.add(name)
    text = read(name)
    before = ''.join(script(other, there) for other in IMPORT.findall(text) if other not in there)
    return before + re.sub(r'^export ', '', IMPORT.sub('', text), flags=re.M)


def content(name):
    """What stands in the page instead of a reference to this file."""
    if name == 'race.wasm':  # engine.js unpacks it
        return base64.b64encode(gzip.compress((WEB / name).read_bytes(), mtime=0)).decode()
    text = catalogue() if name == 'tracks.json' else script(name, set()) if name.endswith('.js') else read(name)
    if re.search('</(script|style)|<!--', text, re.I):
        raise ValueError(f'{name} would end the element that it stands in')
    return text


def page():
    html = STYLE.sub(lambda found: f'<style>\n{content(found[1])}  </style>', read('index.html'))
    return SCRIPT.sub(lambda found: f'{found[1]}>\n{content(found[2])}  </script>', html)


if __name__ == '__main__':
    sys.stdout.buffer.write(page().encode('utf-8'))
