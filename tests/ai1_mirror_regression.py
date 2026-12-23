#!/usr/bin/env python3
"""Pin the mirror of the duel tactic by two decision specimens (rounds 352, 353).

The exact duel tactic (RaceAiTactics.winNow) lets a car with one live rival
play a proven win: it finishes, takes the rival's one landing, or plays the
first move of a proof that every reply of the rival loses within two or, at a
real decision, three or four of its own moves. Round 352 asks that question
from the other seat. At a real decision with one live rival a landing after
which that rival, which moves next, would hold such a certified win is closed
(RaceAiDuelSearch.closedAfter), and the car takes no closed landing while an
open one is priced (its own wins and its solo descent come first). Round 353
asks it of the pick alone: the decision is taken without the mirror first, and
where its pick is closed it is taken again with the closed landings out. The
goldens and the outcome pins hold races; this pin holds two real decisions in
which the car refuses the landing it took before, as tests/decision_specimen.py
describes: the race's summary, its trajectory digest and the decision's line.
In the first (MIRROR_SPECIMEN below) the second pass's candidate loop does not
price the closed landing; in the second (CONFIRM_SPECIMEN) its kinematic
confirm, which lists the nine moves itself, is kept from switching to one.
"""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
import decision_specimen  # noqa: E402

# Hungaroring s1, the live track, two AI2 cars, one lap: at turn 115 p1, on its 58th move, stands at (84,20) with
# v(-1,-6); p2, its one rival, stands behind it on (85,26) with v(0,-6). Five of p1's nine moves are closed: after
# NW, N, W or NONE p2 would hold a certified win within two of its own moves, after SW within three. Round 351's car
# plays SW, to (82,15) at v(-2,-5). p2 answers NW, NONE and S, the last onto (82,6) at v(-1,-6), and p1, by then on
# (81,8) at v(0,-3), crashes on its next move, at turn 121, its 61st; p2 is the car left running. Round 352's car
# prices none of the five and plays S, to (83,15) at v(-1,-5). It wins the race, finishing at turn 221 on its
# 111th move, and p2 is the car still running at the end, after 110 moves. A print build of the promoted round
# (2026-12-21) races the promoted jar's race and prints the decision: closed NW, N, W and NONE (two moves) and SW
# (three), played S, an open landing. Round 351's jar races that race through turn 114 and plays SW at turn 115, and
# the print build with the mask never asked races round 351's race. This is the corner the round began with: in
# round 351's fleet the leader of 31 of the 40 Hungaroring duels on random and computed starts crashed there on its
# 61st or 62nd move. One race shows that the rule acts, not what it pays: the screens measure that
# (racing-memory.md, round 352). Round 353 races the same race. Its print build (2026-12-22) shows the decision taken
# twice: first SW, closed in three, then S among the open landings. Of the race's 217 real decisions that reach the
# mirror four more are taken twice, p2's last four, where every landing it prices is closed and the first pick
# stands.
MIRROR_SPECIMEN = decision_specimen.Specimen(
    "hungaroring", 1, (1, 0, [111]),
    "542c09dae1605af112eb9c83bd1cc83c2245adae1495ab0c841d3d5465121e66",
    "115 p1 AI S v(-1,-6)→(-1,-5) (84,20)→(83,15) ok",
    cars=2,
)

# Lobe1 s20, the live track, two AI2 cars, one lap: at turn 20 p2, on its tenth move, stands at (97,64) with v(1,-8);
# p1, its one rival, is ten cells ahead on (97,54). Five of p2's nine moves are closed: after NE p1 would hold a
# certified win within two of its own moves, after NW, N or E within three, after NONE within four. The kinematic
# confirm (round 232, RaceAi.dangerJointSearch) takes no landing from the candidate loop: not told which are closed, it
# plays NONE, to (98,56) at v(1,-8), and p2 crashes at turn 28, on its 14th move. That is round 351's race, and it was
# arm 385's, whose confirm did not know them. Round 352's confirm does, and p2 plays SW, to (97,57) at v(0,-7), an open
# landing: p1 wins, finishing at turn 113 on its 57th move, and p2 is the car still running, after 56 moves. A print
# build (2026-12-22) races the promoted jar's race and prints the decision; the same build with only the confirm not
# told which landings are closed races it through turn 19 and plays NONE at turn 20. Round 353 races the same race:
# first NONE, closed in four, then SW; of 108 such decisions its other four taken twice are p2's last four.
CONFIRM_SPECIMEN = decision_specimen.Specimen(
    "lobe1", 20, (1, 0, [57]),
    "b47065d713cba25b4251266b93515a7659428ebefd8cfacbbd574804c2cbc7b2",
    "20 p2 AI SW v(1,-8)→(0,-7) (97,64)→(97,57) ok",
    cars=2,
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("mirror", MIRROR_SPECIMEN)
    decision_specimen.check("mirror in the kinematic confirm", CONFIRM_SPECIMEN)
    print("AI1MirrorRegression: OK (decision specimens pinned in races of two cars on the Hungaroring, s1, and on "
          "Lobe1, s20)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
