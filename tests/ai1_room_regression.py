#!/usr/bin/env python3
"""Pin the room test's true rivals and walls (round 356) by decision specimens.

A landing that is faster on the map than the pick may only be taken where the
car keeps room: the share of its nine moves, four moves deep, that stay open
while every rival runs its greedy line. What passes this room test goes to the
chooser as one more landing to forecast (round 292b), and where it is strictly
faster than the chooser's pick the pace swap (round 34) may still take it. Until
round 356 the test's world sent each rival to the nearest crossing of the finish
line, past checkpoints and through walls, and it counted an alive landing as an
escape even where a wall stood in the way. Now a rival drives its own remaining
race over legal moves, and only legal moves are escapes. The unit test
(SimulationFollowupTests.testRoomWorld) holds the world itself; this pin holds
two real decisions it changed, as tests/decision_specimen.py describes.
"""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
import decision_specimen  # noqa: E402

# Lobe2 s1, the live track, eight AI2 cars, one lap: at turn 135 p7, on its 17th of 53 moves, stands at (61,15) with
# v(-6,3) and seven rivals within eleven cells of it. The room test is asked of E, S and SE, each 35 map turns from
# home; SE is the score's pick. In the old world E, to (56,18) at v(-5,3), had full room, 1.0, went to the chooser as
# the extra landing and was taken. With the rivals on their own way E keeps 7 of 9 moves, 0.78, below the 0.88 that a
# landing at speed 5 needs, S and SE keep 6 of 9, so none is offered and SE stands. A print build of the round
# (2026-12-24) races this race and prints these shares; its twin with the old world races it through turn 134 and plays
# E at turn 135.
REFUSED_SPECIMEN = decision_specimen.Specimen(
    "lobe2", 1, (7, 0, [51, 52, 52, 53, 53, 53, 54]),
    "00dc36041fc1b7da05c08a947a6f3d6c108732ab530b8dae9c57c2b022ecd863",
    "135 p7 AI SE v(-6,3)→(-5,4) (61,15)→(56,19) ok",
)

# Rand14 s1, the live track, eight AI2 cars, one lap: at turn 152 p8, on its 19th of 63 moves, stands at (72,23) with
# v(-6,-5), all seven rivals ahead of it. The room test is asked of SW, to (65,19) at v(-7,-4), 43 map turns from home.
# In the old world the rivals' cells left it 6 of 9 moves, 0.67, too few, and p8 played S, to (66,19) at v(-6,-4). On
# their own way they leave 8 of 9, 0.89, above the 0.88 that a landing at any speed needs, and p8 takes SW. A print
# build of the round (2026-12-24) races this race and prints these shares; its twin with the old world races it through
# turn 151 and plays S at turn 152.
ALLOWED_SPECIMEN = decision_specimen.Specimen(
    "rand14", 1, (7, 0, [61, 61, 62, 62, 63, 63, 64]),
    "3b211539816950a2db2829afe57b05648599bb65b88725d02303833be522421a",
    "152 p8 AI SW v(-6,-5)→(-7,-4) (72,23)→(65,19) ok",
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("room refused", REFUSED_SPECIMEN)
    decision_specimen.check("room allowed", ALLOWED_SPECIMEN)
    print("AI1RoomRegression: OK (decision specimens pinned in one-lap races of eight cars on Lobe2, s1, and Rand14, s1)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
