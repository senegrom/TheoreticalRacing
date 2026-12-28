#!/usr/bin/env python3
"""Keeps the two engines one: the desktop's in src/tr/logic and its port here. races.txt holds the checksums of their code and a
few hundred races that both have raced, each with the checksum of its log.

    python3 blood/engines.py check    fails if the code of an engine is not the code that raced; needs nothing but Python
    python3 blood/engines.py race     races them all with the port as it is and fails if it writes another log; needs Blood, clang 18, lld 18
    python3 blood/engines.py renew    after a change of the engine, made in both: races them in both and, if they go the same,
                                      writes races.txt, records the sessions anew and builds the page's module; needs JDK 25 too
    python3 blood/engines.py fleet LOGS    races all logs of a fleet, which the changed Java engine wrote, with the port

So a change of one engine alone is refused. If it cannot alter a decision, because it only makes the code faster or tidier, or if it
repairs the port where it was wrong, or changes in Java what the port does not have (README.md), say so:

    python3 blood/engines.py renew --alone "the memo's keys are shorter"

Then the changed engine has to give the recorded logs and sessions, and the reason goes into races.txt. To add a race, write a line
for it with a dash for the checksum; the number of races above them stays as it is until the renewal.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import gzip
import hashlib
from itertools import zip_longest
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import time

ROOT = Path(__file__).resolve().parents[1]
RECORD = ROOT / 'blood/races.txt'
sys.path.insert(0, str(ROOT / 'web/scripts'))
from engine_module import compiled  # noqa: E402

DESKTOP, PORT = ENGINES = 'src/tr/logic/', 'blood/'
HEAD = '''# The two engines race the same: the checksums of their code, without comments and blanks, how it came to be so, and the races.
# blood/engines.py checks this file and writes it; blood/README.md says what to do after a change of an engine.
'''
# A text, which stays as it is, or a run of comments and blanks. A text with code in it, "${...}", can hold other texts: from there on the
# line stays as it is.
PARTS = re.compile(r'''("""[\s\S]*?"""|"(?:\\.|[^"\\\n])*?\$\{.*|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*')|(?:\s|//.*|/\*[\s\S]*?\*/)+''')


def code(text):
    """A source of either language without comments and blanks, but for a blank between two words or two signs that need it."""
    def kept(part):
        return part[1] or (' ' if re.match(r'\w\w|\+\+|--', text[part.start() - 1:part.start()] + text[part.end():part.end() + 1]) else '')
    return PARTS.sub(kept, text)


def fingerprint(engine):
    """The checksum of an engine's code. The port's tests do not count."""
    home, sources = ROOT / engine, '*.java' if engine == DESKTOP else '*.blood'
    names = [path.relative_to(home).as_posix() for path in home.rglob(sources)]
    names = sorted(name for name in names if not name.endswith('_tests.blood') and not name.startswith('.'))  # .blood is the compiler's folder
    return hashlib.sha256(''.join(f'{name}\n{code((home / name).read_text(encoding="utf-8"))}\n' for name in names).encode()).hexdigest()


def read():
    """The recorded checksum of each engine's code, how it came to be so, and the races with the checksums of their logs."""
    lines = [line for line in RECORD.read_text(encoding='utf-8').splitlines() if line and not line.startswith('#')]
    if any(line.startswith('<<<<<<<') for line in lines):
        raise SystemExit('blood/races.txt holds both sides of a merge. Take either side whole, add the races that only the other one has with a dash for the checksum, then: python3 blood/engines.py renew')
    races = dict(line.rsplit(' ', 1) for line in lines[4:])
    if lines[3:4] != [told(races)]:
        raise SystemExit('blood/races.txt is not whole. Take it out of the last commit again.')
    return dict(line.split() for line in lines[:2]), lines[2], races


def told(races):
    """The number of races that have a checksum: it stands before them, so that none gets lost unnoticed."""
    return f'{sum(log != "-" for log in races.values())} races'


def write(codes, how, races):
    lines = [HEAD, *(f'{engine} {codes[engine]}' for engine in ENGINES), how, told(races), '', '# cars, starts, laps, course, seed, checksum of the log', *(f'{race} {log}' for race, log in races.items()), '']
    RECORD.write_bytes('\n'.join(lines).encode())


def changed(codes):
    return [engine for engine in ENGINES if codes[engine] != fingerprint(engine)]


def check():
    """Fails unless both engines are the ones that raced, and says what to do."""
    new = changed(read()[0])
    if len(new) == 2:
        raise SystemExit('Both engines have changed since they raced the same (blood/races.txt). Race them again: python3 blood/engines.py renew')
    if new:
        old = PORT if new == [DESKTOP] else DESKTOP
        raise SystemExit(f'{new[0]} has changed since the engines raced the same (blood/races.txt), {old} has not: the page may race otherwise than the desktop.\n'
                         f'Make the change in {old} too, then: python3 blood/engines.py renew\n'
                         'If it can alter no decision, repairs the port or changes what only Java has: python3 blood/engines.py renew --alone "why". See blood/README.md.')


def desktop(folder):
    """Builds the desktop program from src/, the courses beside it. Returns the command of a race."""
    if not shutil.which('javac'):
        raise SystemExit('javac is not on the path: this needs JDK 25.')
    subprocess.run(['javac', '-encoding', 'UTF-8', '-Xlint:all', '-Werror', '-d', folder / 'classes', *sorted((ROOT / 'src').rglob('*.java'))], check=True)
    shutil.copytree(ROOT / 'tracks', folder / 'classes/tracks', ignore=lambda _, names: [name for name in names if not name.endswith('.track')], dirs_exist_ok=True)
    # A race is over before Java's second compiler has paid off: with the first alone it takes half the time.
    java = ['java', '-Xmx2g', '-XX:TieredStopAtLevel=1', '-XX:+UseSerialGC', '-cp', folder / 'classes', 'tr.main.Main', '--auto']
    return lambda course, settings, log, seed: [*java, '--track', course, '--props', settings, '--log', log, *(['--seed', seed] if seed else [])]


def port(folder):
    """Builds the program that races with the engine from blood/. Returns the command of a race."""
    compiled(['race.run.main'], folder / 'run')
    return lambda course, settings, log, seed: [folder / 'run', f'tracks/{course}.track', settings, log, seed or 'none']


def settings(cars, starts, laps, kinds=('AI1', 'AI2')):
    """The fleet's settings: two names for the same AI, by turns."""
    return f'aiStartPlacement={starts}\nnPlayers={cars}\nlaps={laps}\n' + ''.join(f'player{i + 1}Name={chr(65 + i)}\nplayer{i + 1}Kind={kinds[i % len(kinds)]}\n' for i in range(int(cars)))


def log_of(command, race, folder):
    """The log that an engine writes for a race."""
    cars, starts, laps, course, seed = race.split()
    told, out = folder / f'{race.replace(" ", "-")}.properties', folder / f'{race.replace(" ", "-")}.log'
    told.write_text(settings(cars, starts, laps))
    try:
        done = subprocess.run([str(part) for part in command(course, told, out, seed)], cwd=ROOT, capture_output=True, text=True, timeout=1800)
    except subprocess.TimeoutExpired:
        raise SystemExit(f'{race}: no end after half an hour')
    if done.returncode:
        raise SystemExit(f'{race}: the race broke off\n{done.stdout[-1000:]}{done.stderr[-3000:]}')
    written = out.read_bytes()
    out.unlink()
    return written


def checksum(log):
    return hashlib.sha256(log).hexdigest()[:16]


def raced(command, races, jobs, folder):
    """The checksums of the logs that an engine writes, so many races at a time."""
    began = time.monotonic()
    with ThreadPoolExecutor(jobs) as pool:
        try:
            logs = dict(zip(races, pool.map(lambda race: checksum(log_of(command, race, folder)), races)))
        except BaseException:
            pool.shutdown(cancel_futures=True)
            raise
    print(f'{len(races)} races in {time.monotonic() - began:.0f} s', flush=True)
    return logs


def compare(ours, theirs, where, difference):
    """Fails unless two lists of races have the same logs. `difference` says for a race where they part."""
    other = [race for race in theirs if ours[race] != theirs[race]]
    if other:
        raise SystemExit(f'{len(other)} of {len(theirs)} races go otherwise {where}: {"; ".join(other[:9])}. {difference(other[0])}')


def first_difference(race, desktop, port):
    lines = zip_longest(desktop.decode().splitlines(), port.decode().splitlines())
    return f'The first move that differs in {race}:' + next((f'\n  desktop  {one}\n  port     {other}' for one, other in lines if one != other), ' none now. Has a course changed, too? Then renew for that first, by itself.')


def sessions(folder):
    """Fails unless the port answers the recorded sessions (blood/java/record.py) as Java did."""
    compiled(['race.played.main'], folder / 'played')
    texts = [folder / path.stem for path in sorted((ROOT / 'blood/sessions').glob('*.gz'))]
    for text in texts:
        text.write_bytes(gzip.decompress((ROOT / f'blood/sessions/{text.name}.gz').read_bytes()))
    done = subprocess.run([folder / 'played', *texts], capture_output=True, text=True, encoding='utf-8', timeout=1800)
    told = '\n'.join(line for line in done.stdout.splitlines() if not line.startswith('SAME '))
    if done.returncode:
        raise SystemExit(f'Sessions go otherwise in the port than in Java.\n{told[:6000]}')
    print(told, flush=True)


def recorded_races(command, jobs, folder):
    """Fails unless the port writes the recorded log of every race."""
    races = read()[2]
    compare(raced(command, races, jobs, folder), races, 'in the port than recorded', lambda _: 'python3 blood/engines.py renew shows where.')
    print(f'{len(races)} recorded races go the same in the port', flush=True)


def fleet(command, logs, jobs, folder):
    """Fails unless the port writes the logs of a fleet of the changed Java engine: <course>_s<seed>.log in any folder below."""
    def log(path):
        # The slots of an experiment's candidates stand in the head. Here all cars race alike.
        return re.sub(rb'# candidate-slots .*\n', b'', path.read_bytes(), count=1)
    paths = {}
    for path in sorted(logs.rglob('*_s*.log')):
        head = path.read_text(encoding='utf-8').split('# turns:')[0]
        starts, laps = re.search(r'^# start-placement (\w+)', head, re.M), re.search(r'^# laps (\d+)', head, re.M)
        race = ' '.join([str(head.count(' kind=')), starts[1] if starts else 'legacy', laps[1] if laps else '1', *path.stem.rsplit('_s', 1)])
        if race in paths and log(paths[race]) != log(path):
            raise SystemExit(f'Two logs of one race, and they differ: {paths[race]} and {path}. Name the folder of the changed engine alone.')
        paths[race] = path
    if not paths:
        raise SystemExit(f'{logs} holds no logs with names such as monza_s1.log')
    compare(raced(command, paths, jobs, folder), {race: checksum(log(paths[race])) for race in paths}, 'in the port than in the fleet',
            lambda race: first_difference(race, log(paths[race]), log_of(command, race, folder)))
    print(f'{len(paths)} races of the fleet go the same in the port')


def agreed(racing, races, jobs, folder):
    """The checksums of the logs that both engines write now. One that is not among the racing has not changed: it writes the recorded
    logs and races only what is new."""
    asked = {engine: [race for race, log in races.items() if engine in racing or log == '-'] for engine in ENGINES}
    command = {engine: build(folder) for engine, build in ((DESKTOP, desktop), (PORT, port)) if asked[engine]}
    logs = {engine: {**races, **raced(command[engine], asked[engine], jobs, folder)} if asked[engine] else races for engine in ENGINES}
    compare(logs[DESKTOP], logs[PORT], 'on the desktop than in the port',
            lambda race: first_difference(race, *(log_of(command[engine], race, folder) for engine in ENGINES)) if len(command) == 2 else f'So the change in {racing[0]} does alter decisions.')
    return logs[DESKTOP]


def call(*program):
    """Runs one of the project's programs. If it fails it has said why."""
    if subprocess.run([sys.executable, *program], cwd=ROOT).returncode:
        raise SystemExit(1)


def renew(why, jobs, folder):
    """Races both engines again, or the one that was changed without altering a decision, and writes what came out."""
    codes, how, before = read()
    now, new = {engine: fingerprint(engine) for engine in ENGINES}, changed(codes)
    if len(new) == 1 and not why:
        check()
    if why and len(new) != 1:
        raise SystemExit(f'--alone speaks of a change of one engine, but {"both have" if new else "none has"} changed.')
    racing = new if why else ENGINES
    races = agreed(racing, before, jobs, folder)
    other = sum(log not in ('-', races[race]) for race, log in before.items())
    held = {path: path.read_bytes() for path in (ROOT / 'blood/sessions').glob('*.gz')}
    try:
        if DESKTOP in racing:
            call('blood/java/record.py', 'check' if why else 'write')
        if PORT in racing:
            sessions(folder)
            call('web/scripts/engine_module.py', 'build')
        if new:
            how = 'renewed after a change of ' + (f'{new[0]} alone: {" ".join(why.split())}' if why else f'both; {other} of the races before go otherwise now')
        write(now, how, races)
    except BaseException:  # A renewal that comes to nothing leaves the sessions as they were.
        for path, session in held.items():
            path.write_bytes(session)
        raise
    print(f'{len(races)} races and all sessions go the same in both engines, {other} of them otherwise than before: written to blood/races.txt')


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('action', choices=('check', 'race', 'renew', 'fleet'))
    parser.add_argument('logs', type=Path, nargs='?', help='with fleet: the folder')
    parser.add_argument('--alone', metavar='WHY', help='with renew: why one engine alone was changed')
    parser.add_argument('--jobs', type=int, default=os.cpu_count(), help='races at a time (one for each processor)')
    args = parser.parse_args()
    if (args.action == 'fleet') != bool(args.logs) or args.alone and args.action != 'renew':
        parser.error('a folder belongs to fleet, and --alone to renew')
    with tempfile.TemporaryDirectory() as name:
        folder = Path(name)
        if args.action == 'renew':
            renew(args.alone, args.jobs, folder)
        elif args.action == 'fleet':
            fleet(port(folder), args.logs, args.jobs, folder)
        else:
            check()
            if args.action == 'race':
                recorded_races(port(folder), args.jobs, folder)


if __name__ == '__main__':
    main()
