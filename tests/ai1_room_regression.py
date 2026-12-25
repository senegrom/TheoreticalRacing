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
# Round 358 (who is ahead is read on the road) moves this race from turn 15 on (p7's 2nd move) and brings p7 to the
# same cell at the same turn, where the room test prints the same shares and the decision is the same; both were shown
# again on that round's code (2026-12-25). Its race has seven finishers and no crash: p7 is seventh on its 54th move
# now. The summary and the digest below are the new race's.
REFUSED_SPECIMEN = decision_specimen.Specimen(
    "lobe2", 1, (7, 0, [51, 52, 53, 53, 53, 54, 54]),
    "651cb8f95849140178b6e239e97fe894019e02dda2106366cb61c8a513aaa2ae",
    "135 p7 AI SE v(-6,3)→(-5,4) (61,15)→(56,19) ok",
)

# Zandvoort s2, the live track, eight AI2 cars, one lap: at turn 12 p4, on its 2nd of 142 moves, stands at rest on the
# grid at (15,99). The room test is asked of N, to (15,98) at v(0,-1), 135 map turns from home. In the old world no
# move of N stays open, 0.0, and p4 stays where it is; with the rivals on their own way all stay open, 1.0, N goes to
# the chooser as one more landing and is taken. A print build of round 358 (2026-12-25) races this race and prints
# these shares; its twin with the old world races it through turn 11 and stays at turn 12. The race has seven finishers
# and no crash: p2 wins on its 135th move and p4 is seventh on its 142nd (1,110 turns). Until round 358 the specimen
# was Rand14 s1 (p8 at turn 152); that round moves its race from turn 3 on, and the correction changes no real decision
# of the new one.
ALLOWED_SPECIMEN = decision_specimen.Specimen(
    "zandvoort", 2, (7, 0, [135, 136, 137, 138, 140, 141, 142]),
    "787e1805194aecfe42374ee81400cb7232a64232e882f028560b8cdf095be3a5",
    "12 p4 AI N v(0,0)→(0,-1) (15,99)→(15,98) ok",
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("room refused", REFUSED_SPECIMEN)
    decision_specimen.check("room allowed", ALLOWED_SPECIMEN)
    print("AI1RoomRegression: OK (decision specimens pinned in one-lap races of eight cars on Lobe2, s1, and Zandvoort, s2)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
