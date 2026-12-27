#!/usr/bin/env python3
"""The sessions in blood/sessions, recorded from the desktop's Java engine: random players on the page's calls, with every answer.

    python3 blood/java/record.py check   plays them again in Java and fails where an answer is not the recorded one
    python3 blood/java/record.py write   records them anew, after a change of the rules or the AI in src/; blood/engines.py renew does it

Both also hold the page's catalogue of courses (web/scripts/catalogue.py) against the desktop's own reader. A name such as
mixed_27 is a kind of session and a seed (tr/logic/SessionProbe.java). Needs JDK 25 or newer on the path.
"""
import gzip
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
HERE, SESSIONS = ROOT / 'blood/java', ROOT / 'blood/sessions'
sys.path.insert(0, str(ROOT / 'web/scripts'))
from catalogue import catalogue  # noqa: E402

# The desktop's windows and timers give way to stand-ins, and the maps wait for the probe. A line that has changed is an error.
RULES = {
    'RaceGame.java': [(f'import javax.swing.{name};', f'import tr.browser.{name};') for name in ('JOptionPane', 'SwingUtilities', 'Timer')],
    'Reachability.java': [('\t\tfinal Thread t = new Thread(() -> {\n\t\t\ttry {', '\t\tfinal Thread t = new Thread(() -> {\n\t\t\ttr.browser.Preparation.pass();\n\t\t\ttry {')],
}


def compile_probe(work):
    """Compiles the engine with the probe; the courses lie beside its classes."""
    source, classes = work / 'src', work / 'classes'
    shutil.copytree(HERE / 'tr', source / 'tr')
    for path in (ROOT / 'src/tr/logic').glob('*.java'):
        text = path.read_text(encoding='utf-8')
        for old, new in RULES.get(path.name, []):
            if text.count(old) != 1:
                raise SystemExit(f'{path.name}: expected {old!r} once; adapt blood/java/record.py to the change')
            text = text.replace(old, new)
        (source / 'tr/logic' / path.name).write_bytes(text.encode('utf-8'))
    subprocess.run(['javac', '-encoding', 'UTF-8', '-d', str(classes), *map(str, sorted(source.rglob('*.java')))], check=True)
    shutil.copytree(ROOT / 'tracks', classes / 'tracks', ignore=lambda _, names: [name for name in names if not name.endswith('.track')])


def java(work, *args):
    # The last message of a race names its log file: a home relative to the work folder, so that it is the same each time.
    command = ['java', '-Xmx2g', '-Djava.awt.headless=true', '-Dstdout.encoding=UTF-8', '-Duser.home=home', '-cp', 'classes', 'tr.logic.SessionProbe', *args]
    return subprocess.run(command, check=True, cwd=work, capture_output=True, text=True, encoding='utf-8').stdout


def main():
    action = sys.argv[1] if len(sys.argv) == 2 else ''
    if action not in ('check', 'write'):
        raise SystemExit(__doc__)
    names = [path.name.removesuffix('.txt.gz') for path in sorted(SESSIONS.glob('*.txt.gz'))]
    different = []
    with tempfile.TemporaryDirectory() as folder:
        work = Path(folder)
        compile_probe(work)
        (work / 'played').mkdir()
        if java(work, 'catalogue') != catalogue().replace('\n', os.linesep):
            raise SystemExit('web/scripts/catalogue.py reads the courses otherwise than TrackIO.java')
        java(work, 'played', *names)
        for name in names:
            path, told = SESSIONS / f'{name}.txt.gz', (work / 'played' / f'{name}.txt').read_bytes().replace(b'\r\n', b'\n')
            if action == 'write':
                path.write_bytes(gzip.compress(told, mtime=0))
            elif gzip.decompress(path.read_bytes()) != told:
                different.append(name)
    if different:
        raise SystemExit(f'{len(different)} of {len(names)} sessions go otherwise in Java now: {", ".join(different)}. If that is meant, change blood/ too and run blood/engines.py renew.')
    print(f'{action}: {len(names)} sessions and the catalogue of courses as Java has them')


if __name__ == '__main__':
    main()
