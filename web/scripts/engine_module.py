#!/usr/bin/env python3
"""The page's race engine: one WebAssembly file, web/race.wasm, built from blood/ and checked in. web/race.json beside it names
the compiler, the build line and the checksums of the sources and of the module.

    python3 web/scripts/engine_module.py build    after a change in blood/: builds the module, writes race.json; commit both
    python3 web/scripts/engine_module.py verify   builds it again elsewhere and fails unless every byte is the same
    python3 web/scripts/engine_module.py check    fails unless sources and module belong together; needs no compiler

The same Blood with the same clang and lld gives the same bytes on every computer. They are looked for as clang-18 and
wasm-ld-18, or where BLOOD_CC and BLOOD_WASM_LD say; blood itself on the path.
"""
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
SOURCES, MODULE, RECORD = ROOT / 'blood', ROOT / 'web/race.wasm', ROOT / 'web/race.json'
BLOOD, CLANG = '0.0.21', '18.1.3'
WHAT = ['race', '--target', 'wasm32-unknown-unknown', '--emit', 'cdylib', '--opt', '2']


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def files():
    return sorted((path for path in SOURCES.glob('*.blood') if path.is_file()), key=lambda path: path.name)


def sources():
    """What `sha256sum *.blood | sha256sum` says in blood/."""
    lines = ''.join(f'{digest(path)}  {path.name}\n' for path in files())
    return hashlib.sha256(lines.encode()).hexdigest()


def record():
    return {'blood': BLOOD, 'clang': CLANG, 'build': ' '.join(['blood', 'build', *WHAT]), 'sources': sources(), 'module': digest(MODULE)}


def check():
    held = json.loads(RECORD.read_text(encoding='utf-8'))
    now = record()
    wrong = [name for name in now if held.get(name) != now[name]]
    if wrong or held.keys() != now.keys():
        raise SystemExit(f'web/race.wasm was not built from blood/ as it is ({", ".join(wrong)}). Run web/scripts/engine_module.py build and commit web/race.wasm and web/race.json.')


def compiled(what, target):
    """Builds a program or the module in a folder of its own, so that nothing in blood/ but the sources can count."""
    env = {**os.environ, 'BLOOD_CC': shutil.which(os.environ.get('BLOOD_CC', 'clang-18')) or '', 'BLOOD_WASM_LD': shutil.which(os.environ.get('BLOOD_WASM_LD', 'wasm-ld-18')) or '',
           'BLOOD_QUERY_V2_COLD': '1'}  # without this a second build can link old code (anomalyco/blood issue 2519)
    env.pop('BLOOD_CPU', None)
    for program in ('blood', 'BLOOD_CC', 'BLOOD_WASM_LD'):
        if not (shutil.which(program) if program == 'blood' else env[program]):
            raise SystemExit(f'{program} is not found. The engine is built with Blood, clang and lld: blood/README.md.')
    for command, version in ([['blood', '--version'], BLOOD], [[env['BLOOD_CC'], '--version'], CLANG]):
        said = subprocess.run(command, check=True, capture_output=True, text=True).stdout.splitlines()[0]
        if version not in said:
            raise SystemExit(f'The engine is built with {command[0]} {version}, not with {said}')
    with tempfile.TemporaryDirectory() as folder:
        for path in files():
            shutil.copyfile(path, Path(folder) / path.name)
        subprocess.run(['blood', 'build', *what, '-o', str(target.resolve())], check=True, cwd=folder, env=env)


def main():
    action = sys.argv[1] if len(sys.argv) == 2 else ''
    if action == 'build':
        compiled(WHAT, MODULE)
        MODULE.chmod(0o644)
        RECORD.write_bytes((json.dumps(record(), indent=2) + '\n').encode())
    elif action == 'verify':
        check()
        with tempfile.TemporaryDirectory() as folder:
            again = Path(folder) / 'race.wasm'
            compiled(WHAT, again)
            if again.read_bytes() != MODULE.read_bytes():
                raise SystemExit(f'web/race.wasm is not what the compiler makes of blood/: {digest(again)}, not {digest(MODULE)}')
    elif action == 'check':
        check()
    else:
        raise SystemExit(__doc__)
    print(f'{action}: web/race.wasm, {MODULE.stat().st_size:,} bytes, SHA-256 {digest(MODULE)}')


if __name__ == '__main__':
    main()
