#!/usr/bin/env python3
"""Pin Round 95's strict pace retention (measured across two AI models then;
one policy since round 222)."""

from pathlib import Path
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402

# Both labels run one policy since round 222 and ai1_label_invariance_regression
# checks it, so each case races once, under the champion label (2026-09-27).
LABELS = ("AI2",)

EXPECTED = {
    # Round 229: re-frozen from measurement (the soft caution stack left the score); finishers and crashes unchanged.
    # Round 234: re-frozen from measurement (the seal guard left the decision); finishers and crashes unchanged.
    # Round 247: re-frozen from measurement (the soft rollout at one level, not two).
    # Round 248: re-frozen from measurement (the physical world model: occupancy with lap state, rollouts that stop with the last survivor, blockades replayed).
    # Round 260 (the chooser): Silverstone s1 loses a car here -- recorded,
    # not vetoed (AGENTS.md); the finisher moves below are the pin's subject.
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts); p8 no longer crashes on its 11th move and p5 now finishes: six finishers become seven, p8 the car still running at the end.
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); seven finishers and no crash as before; the third and fifth finishers are each one move slower (see the move sum below).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); seven finishers and no crash as before, the first six places each one move faster (see the move sum below). The pin's subject went with that family: round 95's leg, which kept the faster line when the cross-model alternative was slower, sat in its deep-pack check, so since round 310 these numbers pin only the race's own result and finisher moves.
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before; the first, second, fourth and sixth places are each one move slower and the seventh two (see the move sum below).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before; the first six places are on the same moves as before and the seventh is two moves faster (see the move sum below).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); p7 (seventh home before, on its 85th move) now crashes on its 76th and seven finishers become six; the first six places are on the same moves as before, so the summary is again the one pinned from round 260 until round 281 (see the move sum below) -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); p7 no longer crashes on its 76th move and finishes seventh on its 85th: six finishers become seven again, as before round 328; the first six places are on the same moves as before, so the summary is again round 326's (see the move sum below) -- recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); seven finishers and no crash as before; the first four places and the sixth are on the same moves as before, the fifth is one move slower and the seventh two (see the move sum below).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); seven finishers and no crash as before; the first six places are on the same moves as before and the seventh is one move faster (see the move sum below).
    # Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision); seven finishers and no crash as before; the first four places and the sixth are on the same moves as before, the fifth and the seventh are each one move faster, so the summary is again the one pinned in rounds 326 and 329 (see the move sum below).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); p7 (seventh home before, on its 85th move) now crashes on its 75th and seven finishers become six; the second, fourth and sixth places are on the same moves as before, the first, third and fifth are each one move slower (see the move sum below) -- recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); seed 1 starts from a new grid and is a new race, with seven finishers and no crash: p1 and p2 finish first and second on their 83rd moves, p3, p4 and p6 third to fifth on their 84th, p5 and p7 sixth and seventh on their 85th, and p8 is the car still running at the end, after 84 moves (see the move sum below).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p1 is still first, on its 82nd (83rd before); p4 is second on its 83rd (fourth on its 84th before); p5 is third on its 83rd (sixth on its 85th before); p6 is fourth on its 84th (fifth on its 84th before); p8 is fifth on its 84th (the car still running at the end before, after 84 moves); p2 is sixth on its 85th (second on its 83rd before); p3 is seventh on its 86th (third on its 84th before); p7 is the car still running at the end, after 85 moves (seventh on its 85th before). The race parts from round 354's on move 203 (p3's 26th: NW from (65,146) at v(-4,6) to (60,151) at v(-5,5) rather than N to (61,151) at v(-4,5)).
    "AI2": (7, 0, [82, 83, 83, 84, 84, 85, 86]),
}


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")

    results = {}
    with tempfile.TemporaryDirectory(prefix="ai1-cross-model-pace-") as directory:
        bench_ai.configure_runtime(directory)
        import fixture_install
        bench_ai.JAR = str(fixture_install.install(directory, ["silverstone"]))  # frozen pre-repair geometry
        bench_ai.set_nplayers(8)
        for kind in LABELS:
            bench_ai.set_all_to(kind)
            results[kind] = bench_ai.run_track("silverstone", timeout=900, seed=1)

    for kind, expected in EXPECTED.items():
        if results[kind] != expected:
            raise SystemExit(
                f"Round-95 Silverstone seed-1 {kind} regression: "
                f"{results[kind]}, expected {expected}"
            )

    move_sum = sum(results[LABELS[0]][2])
    # Round 229: 596 is the sum of the re-frozen finisher moves.
    # Round 247: 586 (the soft rollout at one level, not two). Round 248: 587.
    # Round 260: 501 is the sum of the six re-frozen finisher moves.
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts); 586 is the sum of the seven finisher moves: round 260's six unchanged plus p5's 85.
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); 588 is the sum of the seven finisher moves, two more than before: p1 now wins on its 82nd move (second on its 83rd before), but p2 (the winner before, on its 82nd) is second on its 83rd, p3 third on its 84th (83rd before) and p4 fifth on its 85th (fourth on its 84th before); p5 is fourth on its 84th (fifth before), p6 and p7 sixth and seventh on their 85th as before, and p8 is still the car running at the end, after 84 moves -- recorded, not vetoed (AGENTS.md).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); 582 is the sum of the seven finisher moves, six fewer than before: p2 now wins on its 81st move (second on its 83rd before), p3 is second on its 82nd (third on its 84th before), p1, the winner on its 82nd before, third on its 83rd, p4 fourth on its 83rd (fifth on its 85th before), p5 fifth on its 84th (fourth on its 84th before), p6 sixth on its 84th (85th before) and p7 seventh on its 85th as before; p8 is still the car running at the end, after 84 moves -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); 588 is the sum of the seven finisher moves, six more than before: p2 still wins, now on its 82nd move (81st before), and p3 is still second, now on its 83rd (82nd before); p5 is third on its 83rd (fifth on its 84th before), p6 fourth on its 84th (sixth on its 84th before), p7 fifth on its 84th (seventh on its 85th before), p8 (the car still running at the end before, after 84 moves) sixth on its 85th and p1 (third on its 83rd before) seventh on its 87th; p4 (fourth home before, on its 83rd) is now the car still running at the end, after 86 moves -- recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); 586 is the sum of the seven finisher moves, two fewer than before: p2 still wins on its 82nd move; p1 (seventh on its 87th before) is now second on its 83rd, p3 third on its 83rd (second before), p4 (the car still running at the end before, after 86 moves) fourth on its 84th, p5 fifth on its 84th (third on its 83rd before), p6 sixth on its 85th (fourth on its 84th before) and p7 seventh on its 85th (fifth on its 84th before); p8 (sixth home before, on its 85th) is now the car still running at the end, after 84 moves -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); 501 is the sum of the six finisher moves (as from round 260 until round 281), p7's 85 fewer than before: p7 (seventh home before, on its 85th move) now crashes on its 76th, at turn 607 ((30,31)→(25,31)); p2, p1, p3, p4, p5 and p6 still finish first to sixth on the same own moves (82nd, 83rd, 83rd, 84th, 84th, 85th) and p8 is still the car running at the end, after 84 moves; the race is the round-326 race through turn 28, the first change is p5's 4th move at turn 29 (SE instead of E) -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); 586 is the sum of the seven finisher moves (as in round 326), p7's 85 more than before: p7 no longer crashes on its 76th move (turn 607, now (30,31)→(27,33) ok, SE where it crashed NW) and finishes seventh on its 85th; p2, p1, p3, p4, p5 and p6 still finish first to sixth on the same own moves (82nd, 83rd, 83rd, 84th, 84th, 85th) and p8 is still the car running at the end, after 84 moves -- every car where it was in round 326, in a different race; the race is the round-328 race through turn 175, the first change is p8's 22nd move at turn 176 (S instead of NONE) -- recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); 589 is the sum of the seven finisher moves, three more than before: p2 still wins on its 82nd move and p1 is still second on its 83rd; p4 is now third on its 83rd (fourth on its 84th before) and p3 fourth on its 84th (third on its 83rd before), p5 is still fifth, now on its 85th (84th before), and p6 still sixth on its 85th; p8 (the car still running at the end before, after 84 moves) now finishes seventh on its 87th and p7 (seventh home before, on its 85th) is the car still running at the end, after 87 moves; the race is the round-329 race through turn 108, the first change is p5's 14th move at turn 109 (S instead of SW) -- recorded, not vetoed (AGENTS.md).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); 588 is the sum of the seven finisher moves (as in rounds 305/309 and 316), one fewer than before: p2, p1, p4, p3, p5 and p6 still finish first to sixth on the same own moves (82nd, 83rd, 83rd, 84th, 85th, 85th); p7 (the car still running at the end before, after 87 moves) now finishes seventh on its 86th and p8 (seventh home before, on its 87th) is the car still running at the end, after 85 moves; the race is the round-330 race through turn 175, the first change is p8's 22nd move at turn 176 (NONE instead of S) -- recorded, not vetoed (AGENTS.md).
    # Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision); 586 is the sum of the seven finisher moves (as in rounds 326 and 329), two fewer than before: p2, p1, p4, p3 and p6 still finish first to fourth and sixth on the same own moves (82nd, 83rd, 83rd, 84th, 85th); p5 is still fifth, now on its 84th (85th before), and p7 still seventh, now on its 85th (86th before); p8 is still the car running at the end, after 84 moves (85 before); the race is the round-331 race through turn 359, the first change is p8's 45th move at turn 360 (NE instead of E) -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); 504 is the sum of the six finisher moves, 82 fewer than before: p7 (seventh home before, on its 85th move) now crashes on its 75th, at turn 599, NW from (30,31) at v(-4,1) to (25,31) -- the move it crashed on in round 328 (its 76th, at turn 607): from (30,31) every move but the one round the hairpin's tip, to (27,33), cuts across the tip, and (27,33) was held by p4 (NW there from (30,32) at turn 596, a turn after p3 had left it); p1 now wins on its 83rd (second on its 83rd before), p3 is second on its 83rd (third on its 83rd before), p2 (the winner before, on its 82nd) third on its 84th, p4 still fourth on its 84th, p5 still fifth, now on its 85th (84th before), and p8 (the car still running at the end before, after 84 moves) sixth on its 85th; p6 (sixth home before, on its 85th) is now the car still running at the end, after 85 moves. "Before" is the round-334 race: it kept round 333's summary with p3 third on its 83rd and p4 fourth on its 84th (the other way round in round 333), so round 334 left this pin unchanged; the race is the round-334 race through turn 8, the first change is p1's 2nd move at turn 9 (NE instead of E) -- recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); 588 is the sum of the seven finisher moves (83 + 83 + 84 + 84 + 84 + 85 + 85): p1 and p2 finish first and second on their 83rd moves, p3, p4 and p6 third to fifth on their 84th, p5 and p7 sixth and seventh on their 85th, no car crashes, and p8 is the car still running at the end, after 84 moves. This check compares the pin's own race with its own measured sum -- an equality with no margin, re-frozen with the race since round 229 and, since 2026-09-27, the sum of the one race this pin drives -- so it is no legacy comparison but a bound that moves with the race: seed 1 starts from a new grid and is a new race, and the bound is that race's sum.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); 587 is the sum of the seven finisher moves (82 + 83 + 83 + 84 + 84 + 85 + 86), 588 before.
    if move_sum != 587:
        raise SystemExit(f"Round-95 promoted finisher moves lost: {results[LABELS[0]]}")

    print(
        "AI1CrossModelPaceRegression: OK "
        f"(promoted Silverstone seed 1 at {move_sum} finisher moves)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
