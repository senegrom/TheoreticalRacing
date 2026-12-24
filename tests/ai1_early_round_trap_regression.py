#!/usr/bin/env python3
"""Pin Round 124's phase-consistent trap-L2 pace gain after promotion.

Round 345: that gain was measured against the legacy champion on the grid
before round 345. Random starts are now each car's own draw from the seed's
SplitMix64 stream, so Silverstone s93 races from a new grid, and the pin holds
the champion's new race there (PROMOTED).

Decision specimen (2026-11-13): that new race holds no round-124 decision (its
one real switch of the field acceleration is of round 175's class), so the pin
also raced one that did, Hungaroring seed 8 and since round 354 Hybrid14 seed
31. Round 356 moved that race too, and the pin awaits a new specimen (below).
"""
from pathlib import Path
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))
import bench_ai  # noqa: E402

# Both labels run one policy since round 222 and ai1_label_invariance_regression
# checks it, so each case races once, under the champion label (2026-09-27).
LABELS = ("AI2",)

CASES = [("silverstone", 93)]
# Round 229: re-frozen from measurement (the soft caution stack left the score); finishers and crashes unchanged.
# Round 234: re-frozen from measurement (the seal guard left the decision); finishers and crashes unchanged.
# Round 247: re-frozen from measurement (the soft rollout at one level, not two).
# Round 260: re-frozen from measurement (the faithful joint world as a chooser).
# Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
# Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
# Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
# Round 310: re-frozen from measurement (the danger-joint-search family deleted).
# Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
# Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
# Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
# Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
# Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
# Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
# Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision).
# Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
# Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
# Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Silverstone s93 is a new race from a new grid: seven finishers and no crash -- p1 wins on its 81st own move, p2 is second on its 82nd, p3 and p4 third and fourth on their 84th, p5 and p7 fifth and sixth on their 85th and p6 seventh on its 86th, and p8 is the car still running at the end, after 85 moves.
# Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p4 is third on its 84th (fourth on its 84th before); p3 is fourth on its 85th (third on its 84th before); p7 is fifth on its 85th (sixth on its 85th before); p5 is sixth on its 86th (fifth on its 85th before); p8 is seventh on its 86th (the car still running at the end before, after 85 moves); p6 is the car still running at the end, after 86 moves (seventh on its 86th before); p1 and p2 as before. The race parts from round 354's on move 429 (p5's 54th: W from (52,84) at v(7,-2) to (58,82) at v(6,-2) rather than N to (59,81) at v(7,-3)).
PROMOTED = (7, 0, [81, 82, 84, 85, 85, 86, 86])
# Round 345: retired with the check in main() that read it (the legacy
# champion's race on the grid before round 345, which no race reaches now):
# LEGACY_CHAMPION = (7, 0, [81, 82, 83, 84, 85, 86, 87])
EXPECTED = {kind: {"silverstone:93": PROMOTED} for kind in LABELS}
# Decision specimen: AWAITED since round 356. Round 124 lets the field acceleration switch a pick onto a trapped
# landing early in a round. The fleet scan of 2026-11-13 (3,320 one-lap races of eight cars) found three such real
# switches: Hungaroring s8 (the specimen until round 354) and s30, and Hybrid14 s31 (the specimen from round 354 on, p1
# at turn 505). Round 356 (the room test sees rivals and walls as they are, two overrides compare plain scores) moves
# Hybrid14 s31 from turn 6 on, and no real decision of the new race takes the admission; nor does one in 330 one-lap
# races of eight cars raced by a print build of that round (2026-12-23: Hybrid14 over seeds 1-40, Hungaroring over
# seeds 1-20 and nine short courses). By the rule of tests/decision_specimen.py the specimen is dropped, not re-frozen.
# The admission still acts inside forecasts; whether it should stay is a question for a round of its own.


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    actual = {kind: {} for kind in LABELS}
    with tempfile.TemporaryDirectory(prefix="round124-regression-") as directory:
        bench_ai.configure_runtime(directory)
        import fixture_install
        bench_ai.JAR = str(fixture_install.install(directory, ["silverstone"]))  # frozen pre-repair geometry
        bench_ai.set_nplayers(8)
        for kind in LABELS:
            bench_ai.set_all_to(kind)
            for track, seed in CASES:
                actual[kind][f"{track}:{seed}"] = bench_ai.run_track(
                    track, timeout=1200, seed=seed)
    if actual != EXPECTED:
        raise SystemExit(f"Round-124 promoted regression: {actual}, expected {EXPECTED}")
    # Round 229: the round-124 summed-moves contracts against the legacy champion
    # (no car slower, a smaller sum) are retired -- the policy is judged by
    # head-to-head places now (AGENTS.md) and the measured race has one car a
    # move slower. Finishers and crashes must still match the legacy champion.
    # Round 345: that last contract (the race's finishers and crashes equal to
    # LEGACY_CHAMPION's, 7 and 0) is retired too. LEGACY_CHAMPION was the legacy
    # champion's race on the grid before round 345; random starts now give each
    # car its own draw from the seed's SplitMix64 stream, so seed 93 starts from
    # a new grid that the legacy policy never raced, and the check would hold a
    # new race to an old one. PROMOTED above still pins the new race's seven
    # finishers and no crash, inside its whole summary.
    print("AI1EarlyRoundTrapRegression: OK (Silverstone s93 promoted; its decision specimen is awaited)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
