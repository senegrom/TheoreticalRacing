#!/usr/bin/env python3
"""Pin the margin of equal forecasts by decision specimens (rounds 348 and 350).

Round 348: where the deciding car races a small group -- at most three live
rivals within twenty cells of it; until round 350 also more than two cars live
-- chooser landings whose forecast verdicts are equal go to the larger margin
(RaceAi.ppMargin: how far the forecast leaves the rivals behind the mover, or
the mover behind them), and only equal margins to the score's order. The
goldens and the outcome pins hold races that rule changes; this pin holds one
real decision in which the margin takes the tie (MARGIN_SPECIMEN below), as
tests/decision_specimen.py describes: the race's summary, its trajectory digest
and the decision's line.

Round 350 (2026-12-07): the margin is asked with two live cars too. Until round
351 a top-level decision with two live cars kept round 314's re-roll of its
tied landings, and among those that shared the re-roll's best live verdict the
one whose first forecast left the larger margin took the pick. At its promotion
the rule moved no golden and no pin (the corpus job of 2026-12-07), so its
decision specimen, a race of two cars (DUEL_MARGIN_SPECIMEN below), was then
the only race of the corpus that told round 350 from round 349.

Round 351 (2026-12-15): round 314's re-roll left the code. A top-level decision
with two live cars now orders its equal forecasts by the margin in the
chooser's loop, as a nested call does, where the call ranks by projected place
(every course but the Nordschleife). The removal moved no golden and no pin
either (the corpus job of 2026-12-15): the specimen's race is the same race,
and the margin was shown in its decision again on round 351's code.

Round 352 (2026-12-21): the mirror of the duel tactic asks no margin, but it
changes the two-car specimen's race after the specimen's decision: at turn 54
the second car refuses a landing that round 351's car took and crashed on six
turns later. The race is round 351's through turn 53, so the decision at turn
17 stands, and the margin was shown in it again on round 352's code; the
specimen's summary and digest are the new race's (a specimen whose race moves
is shown again and never re-frozen from measurement alone:
tests/decision_specimen.py).
"""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
import decision_specimen  # noqa: E402

# Zandvoort s1, the live track, eight AI2 cars, one lap: at turn 390 p6, on its 49th move, stands at (82,75) with
# v(9,1) and three live rivals within twenty cells of it: p8 beside it on (83,75), p7 on (89,76) and p4 on (100,76).
# Two of its landings carry the same verdict, six rivals projected to finish before it and its own finish projected
# in round 89: NONE, to (91,76) at v(9,1), which the score puts first (88.67 against 88.69), and W, to (90,76) at
# v(8,1). In NONE's forecast p8, the one car projected behind p6, finishes in round 89 too; in W's it finishes in
# round 90. The margins are -23 and -21, and the chooser takes W: p6 lifts where it would have held its speed, and
# the car behind it loses a round in the forecast. A print build of the promoted round (2026-11-22) races the
# promoted jar's race and prints the decision, NONE to W, margin -23 to -21, the only one of its kind in the race;
# its twin, the margin off in top-level decisions only (forecasts keep it), races that race through turn 389 and
# plays NONE at turn 390. The race has seven finishers and no crash: p2 wins on its 135th move, p3 and p4 follow on
# their 136th and 137th, p5 and p6 on their 138th and p7 and p8 on their 139th, and p1 is the car still running at
# the end, after 139 moves (1,101 turns). The twin's race ends in the same classification on the same moves: the
# specimen shows that the margin acts, not that it pays.
MARGIN_SPECIMEN = decision_specimen.Specimen(
    "zandvoort", 1, (7, 0, [135, 136, 137, 138, 138, 139, 139]),
    "1e3ccce1d1fd013a77653692d47db163885e30307607c10f7b95273d69f7d648",
    "390 p6 AI W v(9,1)→(8,1) (82,75)→(90,76) ok",
)

# Spiral s1, the live course (point-to-point), two AI2 cars: at turn 17 p1, on its ninth move, stands at (107,32)
# with v(-4,-7); p2, its one rival, stands two cells from it on (105,32). Three of p1's landings carry the same
# verdict in the chooser's forecasts, no rival projected to finish before it and its own finish projected 76 rounds
# on (its 85th move). Among them the score puts SW first, to (102,26) at v(-5,-6), 75.69 against 75.76 for S, to
# (103,26) at v(-4,-6). In SW's forecast p2's projected finish lies less than a round behind p1's, in S's one to two
# rounds behind: the margins are 1 and 3, no tied landing has a larger one, and the chooser takes S. Since round 352
# p1 wins the race, finishing at turn 169 on its 85th move, and p2 is the car still running, after 84 moves. Until
# then the race had no finisher: p2 crashed at turn 60, on its 30th move, six turns after a landing that handed p1 a
# certified win within four moves; round 352's car refuses that landing (tests/ai1_mirror_regression.py).
# The margin was shown in this decision three times. On round 350's code (2026-12-07) round 314's re-roll forecast the
# three landings again and left them tied, and the margin took that tie: a print build raced the promoted jar's race
# and printed the decision, SW to S, margin 1 to 3, the only one of its kind in the race; its twin, the margin not
# asked in the re-roll (forecasts kept it), raced that race through turn 16 and played SW at turn 17. On round 351's
# code (2026-12-15) the re-roll is gone and the margin takes the tie in the chooser's loop: the promoted jar's race
# is the same race, a print build prints the same decision, again the only one of its kind in the race, and its
# twin, the margin not asked at top-level decisions with two live cars (forecasts keep it), parts from the race at
# turn 17 with SW. On round 352's code (2026-12-21) the race is round 351's through turn 53 and another from turn
# 54, so its summary and digest below are new and the decision is the same: a print build of the margin on round
# 352's code races the promoted jar's race and prints the decision, SW to S, margin 1 to 3, the only one of its kind
# in the race, and its twin parts from the race at turn 17 with SW. In each twin's race nobody crashes and p2 wins,
# finishing at turn 170 on its 85th move. One race shows that the margin acts, not what it pays: the screens measure
# that (racing-memory.md, rounds 350 and 351).
DUEL_MARGIN_SPECIMEN = decision_specimen.Specimen(
    "spiral", 1, (1, 0, [85]),
    "c2a47096f538ffb2c35ea235da093871bbc5686242209448ae5e420095491b0d",
    "17 p1 AI S v(-4,-7)→(-4,-6) (107,32)→(103,26) ok",
    cars=2,
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("margin", MARGIN_SPECIMEN)
    decision_specimen.check("margin with two live cars", DUEL_MARGIN_SPECIMEN)
    print("AI1MarginRegression: OK (decision specimens pinned on Zandvoort s1 and, in a race of two cars, on "
          "Spiral s1)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
