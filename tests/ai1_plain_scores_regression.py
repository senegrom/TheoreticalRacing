#!/usr/bin/env python3
"""Pin the plain scores of two pace overrides (round 356) by a decision specimen.

The private lane may take a landing with a trap penalty that is faster on the
map than the pick, where its score is no worse; the staged override may take one
without a penalty on a nearly equal score. Both first took the trap penalty out
of the scores they compared, as long as the scores held it. Since round 229 they
do not, and the subtraction made a trapped landing's score too good by its whole
penalty: in the private lane the lane's own, always, in the staged override the
pick's. Since round 356 both compare the scores as they are.

The correction acts rarely (racing-memory.md counts it in round 356's entry).
This pin holds one of the two real decisions found that it changes, as
tests/decision_specimen.py describes. Both are the private lane's; the staged
override's half is held by reading only.
"""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
import decision_specimen  # noqa: E402

# Le Mans s1, the live track, eight AI2 cars, one lap: at turn 299 p3, on its 38th of 153 moves, stands at (101,130)
# with v(1,5) and seven live rivals within 25 cells. Its pick is W, to (101,135) at v(0,5), scored 113.86 (lower is
# better) with a trap penalty of 30. The private lane offers NW, to (101,134) at v(0,4), one map turn faster (114 to
# 113), scored 112.87 with a penalty of 0.5. Until round 356 both penalties came off those scores once more, and the
# pick's 83.86 beat the lane's 112.37. Now the lane has the better score and NW is taken. A print build of round 358
# (2026-12-25) races this race; its twin, which takes the penalties off once more in top-level decisions only, races it
# through turn 298 and plays W at turn 299. The race has seven finishers and no crash: p1 wins on its 146th move, and
# p3 is the car still running at the end, after 153 moves (1,201 turns). Until round 358 the specimen was Hungaroring
# s3 (p1 at turn 297, where the lane's score came out too good); that round moves its race from turn 19 on, and no real
# decision of the new one is changed by the correction.
PLAIN_SPECIMEN = decision_specimen.Specimen(
    "lemans", 1, (7, 0, [146, 148, 149, 149, 151, 152, 153]),
    "66c0ac95fa225fd039a20bbe5960672675482d684d49b7b5c7a01c29fdcf54ac",
    "299 p3 AI NW v(1,5)→(0,4) (101,130)→(101,134) ok",
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("plain scores", PLAIN_SPECIMEN)
    print("AI1PlainScoresRegression: OK (decision specimen pinned in a one-lap race of eight cars on Le Mans, s1)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
