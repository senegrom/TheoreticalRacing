#!/usr/bin/env python3
"""Pin that a person in the field changes no AI car's move (round 354).

Every car races for its own place first and its own time second, whoever drives
the others (the owner's racecraft rule of 2026-09-07). Until round 354 four of
the overrides that look for a faster move held it back beside a person: the
field acceleration wherever one had started, the staged override, the private
lane's two-exit proof at speed and the finish sprint beyond 15 turns from home
while a live rival was one. In 83 recorded one-lap races of eight AI cars, one a
course, each replayed on round 352's code with one car declared a person, that
changed 262 of the 55,136 moves of the other cars (racing-memory.md, round 354).

The check needs no recorded answer. A race of eight AI cars is raced with the
build and then replayed in the game's --query-moves mode with one car declared
HUMAN in the profile. That person drives exactly as the AI drove, so every board
is the race's, and on each of them every other car is asked for its move: it has
to be the move the car made in the race. Round 353's code fails in each of the
three races below. With car 4 of Cog a person it holds back a finish sprint
once, with car 5 of Coil a field acceleration once, and with car 2 of Fractal14
a staged override 13 times and a private lane once.

What still tells a person from an AI car, by design, is the speed range: an AI
car never leaves it and a person may (RaceAi.humanAboveCap). A person who
drives like the AI does not leave it either, so these races do not reach that.
"""

from pathlib import Path
import sys
import tempfile
import threading

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
from benchmark_io import update_properties  # noqa: E402
from forensics_common import DIRNAMES, DIRS, Oracle, reconstruct_board  # noqa: E402
from oracle_roll import apply_move  # noqa: E402

CARS = 8
# (track, seed, the car that becomes the person)
CASES = (("cog", 1, 4), ("coil", 1, 5), ("fractal14", 1, 2))


def replay(track: str, seed: int, person: int) -> int:
    """Race the case, replay it with the person and return how many moves were compared."""
    name = f"person pin, {track} seed {seed}, car {person} a person"
    with tempfile.TemporaryDirectory(prefix="person-regression-") as directory:
        saved = (bench_ai.JAR, bench_ai.LOG, bench_ai.PROPS)
        try:
            bench_ai.JAR = str(ROOT / "theoreticRacing.jar")
            bench_ai.configure_runtime(directory)
            bench_ai.set_nplayers(CARS)
            bench_ai.set_kinds(["AI2"] * CARS)
            if bench_ai.run_track(track, timeout=600, seed=seed) is None:
                raise SystemExit(f"{name}: the race failed")
            log = Path(bench_ai.LOG)
            if not log.is_file():
                raise SystemExit(f"{name}: the race left no log")
            update_properties(bench_ai.PROPS, {f"player{person}Kind": "HUMAN"})
            board, _, moves = reconstruct_board(log, 1, CARS, complete=True)
            compared = 0
            with Oracle(track, bench_ai.JAR, bench_ai.PROPS, seed) as oracle:
                watchdog = threading.Timer(1200, oracle.proc.kill)
                watchdog.daemon = True
                watchdog.start()
                try:
                    for move in moves:
                        car = move.player - 1
                        dx, dy, mask = oracle.ask(car, board)
                        if move.player != person:
                            compared += 1
                            asked = DIRNAMES[DIRS.index((dx, dy))]
                            if asked != move.direction:
                                raise SystemExit(f"{name}: at turn {move.index} car {move.player} plays {asked}, "
                                                 f"and {move.direction} among AI cars only")
                        board, fate = apply_move(board, car, *DIRS[DIRNAMES.index(move.direction)], mask)
                        if fate != move.status:
                            raise SystemExit(f"{name}: the replay leaves the race at turn {move.index}: "
                                             f"{fate}, raced {move.status}")
                finally:
                    watchdog.cancel()
        finally:
            bench_ai.JAR, bench_ai.LOG, bench_ai.PROPS = saved
    if not compared:
        raise SystemExit(f"{name}: no move was compared")
    return compared


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    compared = [replay(*case) for case in CASES]
    print(f"AI1PersonRegression: OK ({sum(compared)} moves in {len(CASES)} races are the same with a person in the field)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
