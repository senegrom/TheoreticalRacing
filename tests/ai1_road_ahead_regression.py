#!/usr/bin/env python3
"""Pin who is ahead on the road (round 358) by decision specimens.

Four rules ask which car is ahead of which. They used to read it off the
distance map, which floods both ways from the finish line: over the first half
of a lap the way back to the line is the shorter one, so a car ahead read as
behind and a car behind as ahead. Since round 358 the road map (RoadMap.java)
says how many cells further on the road a car is. The unit test
(SimulationFollowupTests.testRoadAhead) holds the map itself; this pin holds one
real decision for each of the four rules, as tests/decision_specimen.py
describes. Each was found by racing the round against a twin that reads the old
map in one of the rules, in top-level decisions only.
"""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
import decision_specimen  # noqa: E402

# The field acceleration: a landing that is a map turn faster and a good deal quicker than the pick may be taken where
# the rivals in the direction of travel are ahead on the road, all in all. Lobe2 s1, the live track, eight AI2 cars,
# one lap: at turn 144 p8, on its 18th of 53 moves, stands at (57,19) with v(-5,4), and five rivals are in front of it:
# p1, p7, p3, p5 and p2, 5, 6, 7, 12 and 13 cells further on the road, 43 in all. The old map put them as many cells
# behind, -43, and the rule never looked further. Now it switches the pick E, 35 map turns from home, to S, 34, to
# (52,24) at v(-5,5). A print build of the round (2026-12-25) races this race and prints the switch; the twin races it
# through turn 143 and plays E at turn 144.
GAIN_SPECIMEN = decision_specimen.Specimen(
    "lobe2", 1, (7, 0, [51, 52, 53, 53, 53, 54, 54]),
    "651cb8f95849140178b6e239e97fe894019e02dda2106366cb61c8a513aaa2ae",
    "144 p8 AI S v(-5,4)→(-5,5) (57,19)→(52,24) ok",
)

# The standing launch: from rest there is no direction of travel, so the road says who is ahead. Rand14 s5, the live
# track, eight AI2 cars, one lap: at turn 2 p2, on its first of 64 moves, stands at rest on the grid at (136,106) with
# six rivals 1 to 3 cells ahead of it and p6 a cell behind. The old map had the six 1 or 2 cells behind and p6 level,
# so nobody was ahead and the staged override, which asks for three cars ahead or more, stayed out. Now it switches the
# pick, staying put, to NE, to (137,105) at v(1,-1), one map turn faster (61 to 60). The twin plays NONE there.
LAUNCH_SPECIMEN = decision_specimen.Specimen(
    "rand14", 5, (7, 0, [60, 61, 62, 62, 62, 63, 64]),
    "ed03957b46945285bd9e8ebbe3c426258baeedacea0e199a4d7bbdbdcf2e02ef",
    "2 p2 AI NE v(0,0)→(1,-1) (136,106)→(137,105) ok",
)

# The stalled queue: two slow cars ahead of a fast landing, near it or within its stopping distance, are a queue it
# would run into, and its score pays for that. Cog s17, the live track, eight AI2 cars, one lap: at turn 17 p1, on its
# 3rd of 46 moves, stands at (122,48) with v(-2,-2). p3 at (118,50) and p4 at (117,49), both at v(-1,-2), are 2 cells
# and 1 cell behind it on the road; the old map had them as far ahead, a queue for the landing NW, to (119,45) at
# v(-3,-3). Now nobody is counted and p1 takes NW, the best scored, 42.67, of its four landings 43 map turns from home.
# The twin pays for the queue and plays N.
QUEUE_SPECIMEN = decision_specimen.Specimen(
    "cog", 17, (7, 0, [46, 46, 46, 47, 47, 47, 48]),
    "aebace3919a0be6fd9ff0808d68c3fcf16eb402efdf081ffc976fb346ece6b50",
    "17 p1 AI NW v(-2,-2)→(-3,-3) (122,48)→(119,45) ok",
)

# The decisive rival: with three rivals left or fewer a car may give up its own move to leave the rival nearest the
# finish without one. Rand1 s1, the live track, four AI2 cars, one lap: at turn 63 p3, on its 16th of 59 moves, stands
# at (105,30) with v(-7,-4). p1 and p2 are 15 and 14 cells ahead, p4 is a cell behind at (106,28). The old map read the
# road backwards here and called p4 the one to beat; it had a single escape left, which p3's NONE, to (98,26), would
# have closed. Now p1 is the decisive rival, it has moved already this round, and p3 races on: SW, to (97,27) at
# v(-8,-3). The twin plays NONE there. The race: p1 and p2 come home first and second, p4 third on its 59th move, and
# p3 is the car still running at the end, after as many (233 turns). The specimen shows that the rule changed, not that
# it paid p3.
DECISIVE_SPECIMEN = decision_specimen.Specimen(
    "rand1", 1, (3, 0, [57, 58, 59]),
    "3275204f39745fd77bb720e0497eb3d1c15643e207cda79539d52334570bebfd",
    "63 p3 AI SW v(-7,-4)→(-8,-3) (105,30)→(97,27) ok",
    cars=4,
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("field acceleration on the road", GAIN_SPECIMEN)
    decision_specimen.check("standing launch on the road", LAUNCH_SPECIMEN)
    decision_specimen.check("stalled queue on the road", QUEUE_SPECIMEN)
    decision_specimen.check("decisive rival on the road", DECISIVE_SPECIMEN)
    print("AI1RoadAheadRegression: OK (decision specimens pinned in one-lap races of eight cars on Lobe2, s1, "
          "Rand14, s5, and Cog, s17, and of four cars on Rand1, s1)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
