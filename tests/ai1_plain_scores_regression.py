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

# Hungaroring s3, the live track, eight AI2 cars, one lap: at turn 297 p1, on its 38th of 117 moves, stands at (33,101)
# with v(5,3) and six live rivals within twenty cells. Its pick is E, to (39,104) at v(6,3), scored 77.62 (lower is
# better). The private lane offers SE, to (39,105) at v(6,4), scored 77.76 with a trap penalty of 0.5. Until round 356
# the penalty came off that score once more, 77.26, and the lane took it. Now SE scores worse than the pick and E
# stands. A print build of the round (2026-12-24) races this race; its twin, which takes the penalty off once more,
# races it through turn 296 and plays SE at turn 297.
PLAIN_SPECIMEN = decision_specimen.Specimen(
    "hungaroring", 3, (7, 0, [111, 113, 114, 115, 116, 117, 118]),
    "0421db79bbb3c1d7c7d6ca6a2fc6e0d1036cc14ce6a1921d69f03bff021ed162",
    "297 p1 AI E v(5,3)→(6,3) (33,101)→(39,104) ok",
)


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    decision_specimen.check("plain scores", PLAIN_SPECIMEN)
    print("AI1PlainScoresRegression: OK (decision specimen pinned in a one-lap race of eight cars on Hungaroring, s3)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
