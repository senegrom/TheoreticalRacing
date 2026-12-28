#!/usr/bin/env python3
"""The page's engine against the desktop's Java engine, its reference: whole races, recorded sessions and the courses.

    python3 web/tests/parity.py [--quick]

Java races the golden corpus and a few more. The program built from blood/ and the page's module race the same, and all three
logs have to be equal byte for byte. Java also plays the sessions of blood/sessions again, and so does the engine's own program
(the module does in sessions.test.mjs). That program also races the races of blood/races.txt, whose logs Java wrote when it was
last changed (blood/engines.py).

Needs JDK 25, Node, Blood with clang 18 and the built site (sh web/build.sh). Existing fixtures are not rewritten.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT / 'tests'), str(ROOT / 'blood')]
import engines  # noqa: E402
from golden_races import normalized_log  # noqa: E402

BUILD = ROOT / 'web/build/parity'


def run(args, log, timeout=600):
    with (BUILD / log).open('w', encoding='utf-8') as output:
        try:
            subprocess.run([str(arg) for arg in args], check=True, cwd=ROOT, stdout=output, stderr=subprocess.STDOUT, timeout=timeout)
        except subprocess.CalledProcessError:
            print((BUILD / log).read_text(encoding='utf-8')[-6000:], file=sys.stderr)
            raise


def cases(quick):
    golden = json.loads((ROOT / 'tests/golden_races.json').read_text())['cases']
    found = [
        *(case for case in golden if not quick or case['name'] == 'hairpin-s1-2p'),
        dict(name='hairpin-legacy-AI1', track='hairpin', seed='', players=3, kind='AI1'),
        dict(name='hairpin-negative-mixed', track='hairpin', seed=-7, players=4, kind='AI1,AI2'),
        dict(name='monza-two-laps', track='monza', seed=2, players=2, laps=2),
        *json.loads((ROOT / 'web/tests/informed_races.json').read_text())['cases'],
        dict(name='monza-informed-two-laps', track='monza', seed=2, players=2, laps=2, policy='informed'),
        dict(name='nordschleife-three-laps', track='nordschleife', seed=1, players=2, laps=3, policy='informed'),
    ]
    for case in found:
        kinds = case.get('kind', 'AI2').split(',')
        case['seed'] = str(case['seed'])
        case['settings'] = engines.settings(case['players'], case.get('policy', 'legacy'), case.get('laps', 1), kinds)
    return found


def compare(name, reference, others):
    """All logs are the desktop's, byte for byte."""
    for who, log in others.items():
        if log.read_bytes() != reference.read_bytes():
            import difflib
            diff = ''.join(difflib.unified_diff(reference.read_text().splitlines(True), log.read_text().splitlines(True), 'desktop', who))
            raise AssertionError(f'{name}: {who} races otherwise than the desktop\n{diff[:6000]}')


def same(case, java, port):
    """Races a case on the desktop and with the program from blood/; the page has raced it. Returns the checksum of its moves."""
    name = case['name']
    settings, reference, native = (BUILD / f'{name}{end}' for end in ('.properties', '.desktop.log', '.native.log'))
    settings.write_text(case['settings'])
    run(java(case['track'], settings, reference, case['seed']), f'{name}.desktop.stdout')
    run(port(case['track'], settings, native, case['seed']), f'{name}.native.stdout')
    compare(name, reference, {'the program from blood/': native, 'the page': BUILD / f'{name}.page.log'})
    digest = hashlib.sha256(normalized_log(reference.read_text()).encode()).hexdigest()
    if 'sha256' in case and digest != case['sha256']:
        raise AssertionError(f'{name}: existing golden mismatch {digest} != {case["sha256"]}')
    print(f'{name}: byte-identical, golden {digest[:12]}', flush=True)
    return digest


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--quick', action='store_true', help='one race of the golden corpus instead of all twelve, and none of blood/races.txt')
    parser.add_argument('--jobs', type=int, default=os.cpu_count(), help='races at a time (one for each processor)')
    args = parser.parse_args()
    engines.check()
    BUILD.mkdir(parents=True, exist_ok=True)
    java, port = engines.desktop(BUILD / 'reference'), engines.port(BUILD)

    run([sys.executable, 'blood/java/record.py', 'check'], 'record.log')
    print((BUILD / 'record.log').read_text().strip(), flush=True)
    with tempfile.TemporaryDirectory() as folder:
        engines.sessions(Path(folder))
        if not args.quick:
            engines.recorded_races(port, args.jobs, Path(folder))

    races = cases(args.quick)
    (BUILD / 'cases.json').write_text(json.dumps(races))
    run(['node', 'web/tests/races.mjs', 'web/dist', BUILD / 'cases.json', BUILD], 'page.log')
    with ThreadPoolExecutor(args.jobs) as pool:
        digests = list(pool.map(lambda case: same(case, java, port), races))
    results = [dict(name=case['name'], byte_identical=True, sha256=digest) for case, digest in zip(races, digests)]
    (BUILD / 'results.json').write_text(json.dumps({'cases': results}, indent=2) + '\n')
    print(f'{len(results)} races the same on the desktop, in the program from blood/ and on the page', flush=True)


if __name__ == '__main__':
    main()
