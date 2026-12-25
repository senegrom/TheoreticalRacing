#!/usr/bin/env python3
"""Pin the Round-128 fast finish-funnel confirm leg.

Mixed 4v4 Le Mans (alternating kinds, AI1 in the odd slots) killed an AI1
car at the same terminal-funnel cell in four of one hundred harvest-23
seeds: a fast commitment the smom-3 world reads alive while the true-rival
world at the certification cap kills it four rounds out. Seed 36 carries
the tier=1 sibling (commitment at (14,105), chosen NW) and seed 45 the
tier=3 sibling (commitment at (11,97), chosen N); both must now run
crash-free. The rescue is place-neutral: the saved car survives to the end
and is auto-placed eighth when the seventh rival finishes, so the pin
asserted zero crashes rather than eight finishers.

Round 229 (the soft caution stack left the score, -0.82 places
head-to-head): the funnel commitment is taken again and seed 36's AI1 car
dies there; seed 45 stays crash-free. Recorded, not vetoed (AGENTS.md):
the pin now holds the measured (place sum, cars, crashes) per seed
and label.

Round 310 (the danger-joint-search family deleted, -0.021 places
head-to-head on random starts): the round-128 confirm leg this pin was
written for is gone with the rest of the family, so nothing here exercises
it any more. The pin keeps the measured (place sum, cars, crashes) per
seed and label, re-frozen from measurement, so a further change in those
totals still fails: seed 36's crash moves from p1 (AI1) to p8 (AI2), at
the same wall cell at the top of the course; seed 45 stays crash-free with
the same totals, although its race plays differently from move 206 on.

Round 345 (random starts: each car's own draw from the seed's SplitMix64
stream): the races above -- round 128's funnel commitments at (14,105) and
(11,97), round 310's crash at (34,0) -- were the races on the grid before
round 345. Both seeds now start from new grids and are new races, both
crash-free with seven finishers: in seed 36 six cars pass the commitment
cell (14,105), all to (11,98), and in seed 45 six pass it the same way and
p8 passes (11,97). The pin keeps the measured (place sum, cars, crashes) per
seed and label.

Round 348 (in a small group the chooser's equal forecasts go to the larger
margin): seed 36 loses a car again, p8 (AI2), on its 37th move -- recorded, not
vetoed (AGENTS.md) -- and seed 45 keeps its totals on a new trajectory.

Round 354 (place first, time second in the pace overrides and in a lost
forecast's time): seed 36 is crash-free again, and seed 45 keeps its totals on
a new trajectory.

Round 356 (the room test sees rivals and walls as they are, plain scores):
seed 36 loses one car, p2 (AI2) -- recorded, not vetoed (AGENTS.md) -- and
seed 45 keeps its totals on a new trajectory.

Round 358 (who is ahead is read on the road): seed 36 is crash-free again; seed
45 races as before.
"""

from pathlib import Path
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402

EXPECTED = {
    # Round 233: seed 36 is crash-free again -- the round-232 loss here is back.
    # Round 234 (the seal guard left the decision): re-frozen from measurement.
    # Round 247 (the soft rollout at one level, not two): re-frozen from
    # measurement; seed 36 is crash-free again.
    # Round 260 (the chooser): re-frozen from measurement.
    # Round 279: re-frozen from measurement (four rule-conformance and correctness fixes).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); p1 (AI1), seventh home on its 72nd move before, now crashes on its 15th, into the wall at (34,0) on move 113 at the top of the course -- not at the funnel -- so six cars finish: p8, still the car running at the end, moves up to seventh, p6 and p7 each gain a place and p5 drops from fourth to sixth, home on its 71st -- recorded, not vetoed (AGENTS.md).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); the round-128 funnel leg went with it; p1 (AI1), which crashed on its 15th move in rounds 305/309, keeps its race and is the car still running at the end, after 71 moves, so it is placed seventh; p8 (AI2), the car still running at the end before, now crashes on its 14th, into the wall at (34,0) on move 112 with the very move that killed p1 before (W at v(3,-4) from (32,4)), at the top of the course -- not at the funnel -- and is placed eighth; p5 comes home fourth on its 69th (sixth on its 71st before), and p6 and p7 each drop a place, fifth on its 70th and sixth on its 71st -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); p8 (AI2), which crashed on its 14th move in round 310, into the wall at (34,0) on move 112, keeps its race and comes home seventh on its 72nd, so p1 (AI1), still the car running at the end, now after 72 moves, drops back to eighth; p2 to p7 come home first to sixth on their 66th to 71st as before -- crash-free again, as before round 305/309. The race parts from round 310's on move 79 (p7's 10th).
    # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
    # Round 341: re-frozen from measurement (the score's rival twin plays the rival's own gate rules).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); seed 36 is a new race from a new grid, crash-free: p4 (AI2) wins on its 66th move, p5 and p7 (AI1) are second and third on their 67th and 68th, p8 (AI2) fourth on its 69th, p1 (AI1) fifth on its 71st, and p2 (AI2) and p3 (AI1) sixth and seventh on their 72nd; p6 (AI2) is the car still running at the end, after 71 moves, and is placed eighth (AI1 5 + 7 + 2 + 3 = 17, AI2 6 + 1 + 8 + 4 = 19).
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); p8 (AI2), fourth home on its 69th move before, now crashes on its 37th (move 296: NW from (85,166) at v(0,5) to (84,170) at v(-1,4)) -- six finishers, recorded, not vetoed (AGENTS.md): p5 (AI1) wins on its 67th, p3 (AI1) and p4 (AI2) are second and third on their 69th and 70th, p6 (AI2), p7 (AI1) and p1 (AI1) fourth to sixth on their 71st, 72nd and 74th, and p2 (AI2) is the car still running at the end, after 73 moves. The race parts from round 347's on move 191 (p7's 24th: NW from (56,41) at v(3,8) to (58,48) at v(2,7) rather than S to (59,50) at v(3,9)).
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash (six and one before) -- recorded, not vetoed (AGENTS.md): p4 (AI2) is first on its 66th (third on its 70th before); p5 (AI1) is second on its 67th (first on its 67th before); p7 (AI1) is third on its 68th (fifth on its 72nd before); p3 (AI1) is fourth on its 70th (second on its 69th before); p6 (AI2) is fifth on its 71st (fourth on its 71st before); p8 (AI2) is sixth on its 72nd (lost on its 37th, move 296, before); p1 (AI1) is seventh on its 74th (sixth on its 74th before); p2 (AI2) as before. The race parts from round 353's on move 42 (p2's 6th: S from (5,35) at v(0,-3) to (5,33) at v(0,-2) rather than NE to (6,31) at v(1,-4)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); six finishers and one crash (seven and none before) -- recorded, not vetoed (AGENTS.md): p6 (AI2) is third on its 68th (fifth on its 71st before); p8 (AI2) is fourth on its 69th (sixth on its 72nd before); p3 (AI1) is fifth on its 71st (fourth on its 70th before); p7 (AI1) is sixth on its 72nd (third on its 68th before); p1 (AI1) is the car still running at the end, after 72 moves (seventh on its 74th before); p2 (AI2) now crashes on its 40th (move 314: NW from (86,161) at v(1,5) to (86,165) at v(0,4)) (the car still running at the end before, after 73 moves); p4 (AI2) and p5 (AI1) as before. The race parts from round 354's on move 18 (p2's 3rd: NE from (4,41) at v(0,0) to (5,40) at v(1,-1) rather than N to (4,40) at v(0,-1)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); seven finishers and no crash (six and one before) -- recorded, not vetoed (AGENTS.md): p7 (AI1) is third on its 68th (sixth on its 72nd before); p1 (AI1) is fifth on its 71st (the car still running at the end before, after 72 moves); p2 (AI2) is sixth on its 72nd (lost on its 40th, move 314, before); p3 (AI1) is seventh on its 73rd (fifth on its 71st before); p6 (AI2) is the car still running at the end, after 72 moves (third on its 68th before); p4 (AI2), p5 (AI1) and p8 (AI2) as before. The race parts from round 356's on move 2 (p2's 1st: it holds v(0,0) from (4,40) to (4,40) rather than S to (4,41) at v(0,1)).
    36: {"AI1": (17, 4, 0), "AI2": (19, 4, 0)},
    # Round 234: re-frozen from measurement. Eight cars share places 1-8,
    # so the two cohort sums always add to 36 whether or not one crashes.
    # Round 260: seed 45 is crash-free again.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); seed 45 is a new race from a new grid, crash-free: p1 (AI1) wins on its 66th move, p2 and p4 (AI2) are second and third on their 67th and 68th, p5 (AI1) fourth on its 69th, p6 (AI2) and p7 (AI1) fifth and sixth on their 70th, and p8 (AI2) seventh on its 71st; p3 (AI1) is the car still running at the end, after 71 moves, and is placed eighth (AI1 1 + 8 + 4 + 6 = 19, AI2 2 + 3 + 5 + 7 = 17).
    # Round 348: measured, nothing re-frozen (in a small group the chooser's equal forecasts go to the larger margin); the same seven finish in the same order on the same moves, on a trajectory that parts from round 347's on move 246 (p6's 31st: N from (72,98) at v(3,12) to (75,109) at v(3,11) rather than NW to (74,109) at v(2,11)).
    # Round 354: measured, nothing re-frozen (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash as before: p7 (AI1) is still sixth, on its 71st (70th before); p8 (AI2) is still seventh, on its 72nd (71st before); p3 (AI1) is still the car running at the end, after 72 moves (71 before); p1 (AI1), p2 (AI2), p4 (AI2), p5 (AI1) and p6 (AI2) as before. The race parts from round 353's on move 365 (p5's 46th: W from (64,157) at v(-5,-3) to (58,154) at v(-6,-3) rather than holding v(-5,-3) to (59,154)).
    # Round 356: measured, nothing re-frozen (the room test sees rivals and walls as they are, two overrides compare plain scores); the same classification on the same own moves, a different trajectory from move 11 (p3's 2nd: NW from (4,41) at v(1,0) to (4,40) at v(0,-1) rather than holding v(1,0) to (5,41)).
    45: {"AI1": (19, 4, 0), "AI2": (17, 4, 0)},
}


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")

    with tempfile.TemporaryDirectory(prefix="theoretical-racing-ai1-funnel-") as directory:
        bench_ai.configure_runtime(directory)
        import fixture_install
        bench_ai.JAR = str(fixture_install.install(directory, ["lemans"]))  # frozen pre-2026-08-29 geometry
        bench_ai.set_nplayers(8)
        bench_ai.set_kinds(["AI1", "AI2"] * 4)
        for seed in (36, 45):
            result = bench_ai.run_track_h2h("lemans", timeout=600, seed=seed)
            if result is None:
                raise SystemExit(f"mixed Le Mans seed-{seed} race failed or produced no log")
            for kind in ("AI1", "AI2"):
                place_sum, cars, crashes = result[kind]
                if (place_sum, cars, crashes) != EXPECTED[seed][kind]:
                    raise SystemExit(
                        "Round-128 fast-funnel regression: "
                        f"seed {seed} {kind} place_sum={place_sum}, "
                        f"cars={cars}, crashes={crashes}, "
                        f"expected {EXPECTED[seed][kind]}"
                    )
    print("AI1 fast finish-funnel pins hold (mixed Le Mans seeds 36 and 45, measured)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
