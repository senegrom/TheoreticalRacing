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

# Hybrid14 s8, the live track, eight AI2 cars, one lap: at turn 473 p1, the leader, on its 60th of 88 moves, stands at
# (6,93) with v(0,8); three live rivals are within twenty cells of it, all behind: p3 at (7,89), p4 at (6,85) and p7 at
# (6,76). Three of its landings carry the same verdict, no rival projected to finish before it and its own finish
# projected 28 rounds on. Among them the score puts N first, to (6,100) at v(0,7), with a margin of 29; NONE, to
# (6,101) at v(0,8), has 31, a round more in sum over the rivals, and the chooser takes it. A print build of round 356
# (2026-12-23) races the promoted jar's race and prints the decision, N to NONE, margin 29 to 31, the only one of its
# kind in the race; its twin, the margin off in top-level decisions only (forecasts keep it), races that race through
# turn 472 and plays N at turn 473. The race has seven finishers and no crash: p1 wins on its 88th move, p3 and p4
# follow on their 89th, p5 and p7 on their 90th, p6 on its 91st and p2 on its 92nd, and p8 is the car still running at
# the end, after 91 moves (720 turns). The specimen shows that the margin acts, not that it pays. Until round 356 it
# was Zandvoort s1 (p6 at turn 390); that round moves its race from turn 7 on.
MARGIN_SPECIMEN = decision_specimen.Specimen(
    "hybrid14", 8, (7, 0, [88, 89, 89, 90, 90, 91, 92]),
    "142e6846289210ef50e86d573c2b6f37e8db77382806a2ca847d24a07cb684bd",
    "473 p1 AI NONE v(0,8)→(0,8) (6,93)→(6,101) ok",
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
    print("AI1MarginRegression: OK (decision specimens pinned on Hybrid14 s8 and, in a race of two cars, on "
          "Spiral s1)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
