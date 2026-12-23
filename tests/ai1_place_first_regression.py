#!/usr/bin/env python3
"""Pin "place first, time second" where round 354 brought it, by decision specimens.

The owner's rank-first rule (2026-09-23): wherever the AI compares simulated
outcomes it ranks the mover's place first and its time second, and (2026-10-31)
a doomed forecast ranks below any live one. Round 354 brought the rule to the
finish sprint, the survival tests, the staged override, the private lane and
the time of a lost forecast. Unit tests hold the measures themselves
(SimulationFollowupTests.testForecastPlaces and testLostForecastTime). This pin
holds four real decisions that became others, as tests/decision_specimen.py
describes: the race's summary, its trajectory digest and the decision's line.
They are the kinds found in the 400 shortest of 830 one-lap races of eight cars
(2026-12-22). There the places of the finish sprint and of the private lane, and
a doomed landing of the private lane, refused nothing in a real decision, and no
lost pick yielded in the field acceleration or the private lane; the finish
sprint's places changed one decision through a forecast (Cog s1, turn 172). The
pace tie-break's survival check runs in real decisions on the Nordschleife only,
which the scan left out.
"""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
import decision_specimen  # noqa: E402

# Gear s7, the live track, eight AI2 cars, one lap: at turn 37 p5, on its fifth move, stands at (82,28) with v(-4,-4)
# and seven rivals around it. Its pick is SW, 36 turns from home on the map; W and NONE are 35. The staged override
# asks a forecast of eight rounds: SW ends 31 turns from home, W 30 and NONE 29, with no rival home before it in any.
# Both beat the pick. Until round 354 the better score took it: W, to (77,24) at v(-5,-4). Now the better verdict
# does: NONE, to (78,24) at v(-4,-4). A print build (2026-12-22) races the round's race and prints these verdicts;
# round 353's jar races that race through turn 36 and plays W at turn 37. The decision shows the rule, not a gain:
# p5 was sixth home there and is seventh here.
STAGED_SPECIMEN = decision_specimen.Specimen(
    "gear", 7, (7, 0, [40, 41, 42, 42, 42, 42, 43]),
    "b2c05afce9080fd5b498e06de28a90e2a99cc869e99e69ff4de868e85af6d0af",
    "37 p5 AI NONE v(-4,-4)→(-4,-4) (82,28)→(78,24) ok",
)

# Rand1 s4, the live track, eight AI2 cars, one lap: at turn 143 p7, on its 18th move, stands at (87,22) with
# v(-7,-3). Its pick is SE, 41 turns from home on the map; E is 40. In the staged override's forecast of eight rounds
# p7 crashes after SE and ends 33 turns from home after E. Until round 354 a pick that dies there kept its seat: SE,
# to (81,20) at v(-6,-2). Now it yields to a landing that lives: E, to (81,19) at v(-6,-3). A print build
# (2026-12-22) races the round's race and prints the verdicts; round 353's jar races it through turn 142 and plays SE
# at turn 143, where p7 does not crash either. It is seventh home in both races.
LOST_PICK_SPECIMEN = decision_specimen.Specimen(
    "rand1", 4, (7, 0, [57, 58, 58, 58, 59, 59, 60]),
    "8b81e9dcfb40bcaab4c818b98aa13a9dcd910a2e6e7c1ed3c3ec336327879eac",
    "143 p7 AI E v(-7,-3)→(-6,-3) (87,22)→(81,19) ok",
)

# Lobe2 s10, the live track, eight AI2 cars, one lap: at turn 242 p2, on its 31st move, stands at (6,71) with v(-1,8).
# Its pick is SE, to (6,80) at v(0,9). The kinematic confirm (round 232) forecasts nine rounds: after SE p2 ends them
# with no way home, doomed, after NE 16 turns from home. Only a death counted as one until round 354, and SE stood.
# Now a doomed forecast is lost like a death, and p2 plays NE, to (6,78) at v(0,7). A print build (2026-12-22) races
# the round's race and prints it; round 353's jar races it through turn 241 and plays SE at turn 242. p2 is the car
# still running at the end of both races, after 54 moves.
DOOMED_SPECIMEN = decision_specimen.Specimen(
    "lobe2", 10, (7, 0, [51, 52, 52, 53, 53, 53, 54]),
    "4ff2c638f743ca06d565be4ddcc9f687e9681c9c1b44a71248a864a0f770511c",
    "242 p2 AI NE v(-1,8)→(0,7) (6,71)→(6,78) ok",
)

# Triangle s6, the live track, eight AI2 cars, one lap: at turn 47 p7, on its sixth move, stands at (12,22) with
# v(0,-4). In the chooser's forecast of each of its three best landings the seven rivals finish and
# p7 is classified eighth. After SE the last rival crosses in round 12, after S and E in round 13, and until round 354
# that round was taken for p7's own time: it played SE, to (13,19) at v(1,-3). p7 itself is home 12 rounds after any
# of the three. Now they tie and the tie goes on as any other: E, to (13,18) at v(1,-4). The keys were read with
# -Dai.debug.pp=true on both jars (2026-12-22); round 353's jar races this race through turn 46 and plays SE at turn
# 47. p7 is the car still running at the end of both races, after 16 moves.
LOST_TIME_SPECIMEN = decision_specimen.Specimen(
    "triangle", 6, (7, 0, [15, 16, 16, 16, 17, 17, 17]),
    "032a63ac503ac902a647728bb483b5e0fd4b9480fa30c3a48d3edab17fa8a5c9",
    "47 p7 AI E v(0,-4)→(1,-4) (12,22)→(13,18) ok",
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("place first in the staged override", STAGED_SPECIMEN)
    decision_specimen.check("a lost pick yields in the staged override", LOST_PICK_SPECIMEN)
    decision_specimen.check("a doomed forecast is lost in the kinematic confirm", DOOMED_SPECIMEN)
    decision_specimen.check("a lost forecast's own time", LOST_TIME_SPECIMEN)
    print("AI1PlaceFirstRegression: OK (decision specimens pinned in one-lap races of eight cars on Gear, s7, Rand1, s4, "
          "Lobe2, s10, and Triangle, s6)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
