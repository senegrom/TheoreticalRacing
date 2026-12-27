#!/usr/bin/env python3
"""The page's catalogue of courses, tracks.json, from the .track files.

    python3 web/scripts/catalogue.py > web/dist/tracks.json

The desktop program reads the files itself (TrackIO.java). web/tests/parity.py holds this catalogue against the one that its
reader gives, byte for byte.
"""
import json
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[2]


def properties(path):
    """The files use the plain form of Java's properties only: key=value and # comments. Anything else is an error, not a guess."""
    values = {}
    for line in path.read_text(encoding='ascii').splitlines():
        if not line or line.startswith('#'):
            continue
        match = re.fullmatch(r'(\w+)=([^\\]*)', line)
        if not match or match[1] in values:
            raise ValueError(f'{path.name}: cannot read {line[:60]!r}')
        values[match[1]] = match[2].lstrip()
    return values


def border(text, cols, rows):
    points = [[int(n) for n in pair.split(',')] for pair in text.split(';')]
    if len(points) < 2 or any(len(p) != 2 or not (0 <= p[0] <= cols and 0 <= p[1] <= rows) for p in points):
        raise ValueError(f'no border: {text[:60]}')
    return points


def course(path):
    values = properties(path)
    cols, rows = int(values['gameX']), int(values['gameY'])
    if not (2 <= cols <= 500 and 2 <= rows <= 500):
        raise ValueError(f'{path.name}: a board of {cols} by {rows}')
    return {'id': path.stem, 'name': values.get('name', path.stem), 'cols': cols, 'rows': rows,
            'left': border(values['trackLeft'], cols, rows), 'right': border(values['trackRight'], cols, rows),
            'lapClosable': values.get('lapClosable', 'false').lower() == 'true'}


def catalogue(folder=ROOT / 'tracks'):
    courses = [course(path) for path in sorted(folder.glob('*.track'), key=lambda path: path.stem)]
    return json.dumps(courses, ensure_ascii=False, separators=(',', ':')) + '\n'


if __name__ == '__main__':
    sys.stdout.buffer.write(catalogue().encode('utf-8'))
