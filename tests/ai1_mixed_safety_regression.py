#!/usr/bin/env python3
"""Pin the Round-93 mixed-roster safety boundary and the Gear front order."""

from pathlib import Path
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402

# Round 94's Gear seed 1 in the front ordering (slots 1-4 AI1, 5-8 AI2),
# measured 2026-09-27: the first four grid slots finish first to fourth.
# Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted); seven finishers and no crash as before, but p3, third home on its 42nd move before, is now the car still running at the end, after 43 moves, so the first four grid slots no longer finish first to fourth: p4 moves up to third, still on its 42nd move, and p5 to p8 come home fourth to seventh in grid order, p7 (the car still running at the end before) sixth on its 43rd -- recorded, not vetoed (AGENTS.md).
# Round 310: re-frozen from measurement (the danger-joint-search family deleted); seven finishers and no crash as before, and the first four grid slots finish first to fourth again, as measured on 2026-09-27: p3, the car still running at the end before, now comes home third on its 42nd move, p4 fourth, still on its 42nd, and p5, fourth home on its 42nd before, is now the car still running at the end, after 43 moves; p6 comes home fifth as before, a move sooner, on its 42nd, and p7 and p8 sixth and seventh on their 43rd as before -- recorded, not vetoed (AGENTS.md).
# Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before, but p3, third home on its 42nd move before, now comes home seventh on its 44th, so the first four grid slots no longer finish first to fourth, as in round 303: p4 moves up to third, still on its 42nd, p6 to fourth on its 42nd (fifth on its 43rd before), p7 to fifth and p8 to sixth on their 43rd (sixth on its 43rd and seventh on its 44th before), and p5 is still the car running at the end, now after 43 moves (44 before); p1 and p2 still come home first and second on their 40th and 41st. Both labels race one policy, so the three places that move between the halves follow p3's line, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 316's on move 3 (p3's 1st).
# Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); seven finishers and no crash as before, and the first four grid slots finish first to fourth again, as measured on 2026-09-27 and in rounds 310 and 316: p3, seventh home on its 44th move before, now comes home third on its 42nd and p4 fourth, still on its 42nd (third before); p5, the car still running at the end before, after 43 moves, comes home fifth on its 43rd, p6 sixth on its 43rd (fourth on its 42nd before) and p7 seventh, still on its 43rd (fifth before), and p8, sixth home on its 43rd before, is now the car still running at the end, after 42 moves; p1 and p2 still come home first and second on their 40th and 41st. Both labels race one policy, so the three places that move back between the halves follow p3's line again, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 326's on move 24 (p8's 3rd).
# Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p3, third home on its 42nd move before, now comes home sixth on its 44th (it holds its speed on its 5th move, move 35, where it accelerated NW before, and runs behind its old line from there), so the first four grid slots no longer finish first to fourth, as in rounds 303 and 326: p4 moves up to third, still on its 42nd, p5 to fourth on its 42nd (fifth on its 43rd before) and p6 to fifth, still on its 43rd (sixth before); p7 is still seventh, now on its 44th (43rd before), and p8 is still the car running at the end, now after 43 moves (42 before); p1 and p2 still come home first and second on their 40th and 41st. Both labels race one policy, so the two places that move between the halves follow p3's line, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 328's on move 7 (p7's 1st).
# Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); seven finishers and no crash as before, but p3, sixth home on its 44th move before, is now the car still running at the end, after 44 moves (on its 24th, move 187, it goes to (11,53) at v(1,6) where it went to (11,54) at v(1,7) before, and is behind its old line from there on), so p5 to p8 come home fourth to seventh in grid order, as in round 303: p7 moves up to sixth on its 43rd (seventh on its 44th before) and p8, the car still running at the end before, after 43 moves, comes home seventh on its 44th; p1, p2, p4, p5 and p6 still come home first to fifth on their 40th, 41st, 42nd, 42nd and 43rd. Both labels race one policy, so the two places that move between the halves follow p3's line, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 329's on move 187 (p3's 24th).
# Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); seven finishers and no crash as before, and the first four grid slots finish first to fourth again -- the totals measured on 2026-09-27 and in rounds 310, 316 and 328: p3, the car still running at the end before, after 44 moves, now comes home third on its 42nd (it accelerates NW on its 5th move, move 35, as in round 328, where it held its speed in rounds 329 and 330), p4 fourth, still on its 42nd (third before), and p5 fifth on its 43rd (fourth on its 42nd before); p8 moves up to sixth on its 43rd (seventh on its 44th before), p6 drops to seventh on its 44th (fifth on its 43rd before), and p7, sixth home on its 43rd before, is now the car still running at the end, after 43 moves; p1 and p2 still come home first and second on their 40th and 41st. Both labels race one policy, so the four places that move back between the halves follow p3's line, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 330's on move 7 (p7's 1st: N to (85,38), round 328's opening, where it went E to (86,39) before) and from round 328's on move 13 (p5's 2nd).
# Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them); seven finishers and no crash as before, but p7, seventh home on its 43rd move before, now comes home second on its 41st, so the first four grid slots no longer finish first to fourth -- the totals of round 326, in another order: p2, p3 and p4 drop a place each, to third, fourth and fifth, all on their 43rd (41st, 42nd and 42nd before), p5 is still sixth on its 43rd, p6 drops to seventh on its 43rd (fifth on its 42nd before), p1 still wins on its 40th and p8 is still the car running at the end, after 42 moves. The seven finishers' moves sum to 296 (293 before), and that is traffic, not pace: against the exact solo distance, 40 from every slot, p1 still loses no move and no gate landing loses one, and over all eight cars (p8, still running at the end, loses four moves in each round) the moves given up with a faster landing free stay at nine and those lost with every faster landing held by a rival rise from eight to eleven (p2's three among them: moves 130, 154 and 210, behind p1 and p7); among the seven finishers alone they go from seven to six and from six to ten. Both labels race one policy, so the three places that move between the halves follow p7's line, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 335's on move 13 (p5's 2nd: N to (86,37) at v(-1,-1) rather than NE to (87,37) at v(0,-1)).
# Round 341: re-frozen from measurement (the score's rival twin plays the rival's own gate rules); seven finishers and no crash as before, and the first four grid slots finish first to fourth again -- the totals measured on 2026-09-27 and in rounds 310, 316, 328 and 331: p7, second home on its 41st move before, now comes home fifth on its 42nd, and p2, p3 and p4 move up a place each, to second on its 41st, third on its 42nd and fourth on its 42nd (third, fourth and fifth, all on their 43rd, before); p5 and p6 still come home sixth and seventh on their 43rd, p1 still wins on its 40th and p8 is still the car running at the end, after 42 moves. The seven finishers' moves sum to 293 (296 before). Both labels race one policy, so the three places that move back between the halves follow p7's line, not a label -- recorded, not vetoed (AGENTS.md). The race parts from round 336's on move 70 (p6's 9th: SE to (57,12) at v(-4,-3) rather than S to (56,12) at v(-5,-3)).
# Round 345: measured (random starts: each car's own draw from the seed's SplitMix64 stream); every note above describes a race on the grid before round 345. Gear s1 now starts from a new grid and is a new race, with the same totals: seven finishers and no crash, and the first four grid slots, the AI1 half, finish first to fourth -- p1 on its 40th move, p2 and p3 on their 41st, p4 on its 42nd -- then p5 and p7 fifth and sixth on their 42nd and p6 seventh on its 43rd, and p8 is the car still running at the end, after 42 moves (AI1 1 + 2 + 3 + 4 = 10, AI2 5 + 7 + 6 + 8 = 26). The seven finishers' moves sum to 291.
GEAR_FRONT_MEASURED = {"AI1": (10, 4, 0), "AI2": (26, 4, 0)}


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")

    # Round 78's case, Le Mans seed 2 (the unrestricted fast two-exit proof once
    # accelerated one car into another's crash 66 moves later), is the same race
    # as ai1_private_slack_regression's Le Mans s2, pinned there by digest; it
    # raced here as label halves only (review, 2026-09-28).
    with tempfile.TemporaryDirectory(prefix="theoretical-racing-ai1-mixed-") as directory:
        bench_ai.configure_runtime(directory)
        import fixture_install
        bench_ai.JAR = str(fixture_install.install(directory, ["lemans"]))  # frozen pre-2026-08-29 geometry
        bench_ai.set_nplayers(8)

        # Round 93: player 6 used to choose S from the
        # fast L2 state below and crash 30 global moves later. The normal
        # three-round model sees that landing alive but fragile; a bounded
        # four-round scorer-rival recheck proves S dies and SW survives.
        # Round 215: the orderings are mirror images now -- one policy, two grid
        # slots -- so each carries its own totals instead of sharing one.
        # Round 345: these notes and those below describe races on the grid
        # before round 345; seed 7 now starts from a new grid (random starts:
        # each car's own draw from the seed's SplitMix64 stream) and is a new
        # race, with one crash (p7's, recorded below).
        # Round 348 (in a small group the chooser's equal forecasts go to the
        # larger margin): the race has two crashes now, p4's and p7's, on the
        # same cells (recorded below).
        expected_by_label = {
            # Round 229: re-frozen from measurement (the soft caution stack left the score); finishers and crashes unchanged.
            # Round 234 (the seal guard left the decision): re-frozen from
            # measurement. The two orderings stay exact mirrors of each other.
            # Round 247 (the soft rollout at one level, not two): p7 keeps its
            # race here, so both orderings are crash-free again.
            # Round 254: re-frozen from measurement; still crash-free.
            # Round 260 (the chooser): p7 takes the wall here again, exactly as
            # in round 234 -- recorded, not vetoed (AGENTS.md), and pinned by
            # its identity below. The two orderings stay exact mirrors.
            # Round 278 (the chooser's pick stands): p7 keeps its race, both
            # orderings crash-free again and still exact mirrors.
            # 2026-09-27: one ordering. The reverse ordering was the same race
            # with the labels swapped (one policy since round 222); the label
            # invariance pin checks that once for every pin.
            # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
            # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds); p8, seventh home before, now crashes on its 55th move and seven finishers become six, so p1, still the car running at the end, moves up to seventh -- recorded, not vetoed, and pinned by its identity below.
            # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
            # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties); p8, which crashed on its 55th move in rounds 292b and 300a, now keeps its race and comes home seventh on its 72nd, so six finishers become seven again and p1, still the car running at the end, drops back to eighth -- crash-free again, and that is what is pinned below.
            # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); p1, the car still running at the end before, now crashes on its 16th move, and p8, seventh home on its 72nd before, is the car still running at the end, after 70 moves -- six finishers; p1 stays eighth and p8 seventh, so the place sums are unchanged and only the crash count moves. Recorded, not vetoed (AGENTS.md), and pinned by its identity below.
            # Round 310 (the danger-joint-search family deleted, round 93's four-round recheck above with it): measured, nothing re-frozen -- the race takes other lines from move 383 on, but p1 still crashes into the wall at (37,1) on move 121, its 16th, the same six cars come home on the same moves and p8 is still the car running at the end, after 70 moves, so these totals and the crash identity below stand.
            # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); p1, which crashed on its 16th move in rounds 305/309 and 310, keeps its race and is the car still running at the end, after 72 moves, and p8, the car still running at the end before, comes home seventh on its 72nd -- seven finishers again; p1 stays eighth and p8 seventh, so the place sums are unchanged and only the crash count moves -- crash-free again, and that is what is pinned below.
            # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them); seven finishers and no crash as before, but p1, the car still running at the end before, after 72 moves, now comes home seventh on its 71st and p8, seventh home on its 72nd before, is the car still running at the end, after 70 moves, so one place moves between the halves, the first since round 301a' set these sums; behind p2 to p5, still first to fourth on their 66th to 69th, p7 moves up to fifth on its 69th (sixth on its 71st before) and p6 down to sixth, still on its 70th. Both labels race one policy, so that place follows p1's and p8's lines, not a label. Crash-free as round 316 left it, and that is what is pinned below. The race parts from round 335's on move 136 (p8's 17th: SW to (39,8) at v(2,2) rather than W to (39,7) at v(2,1)).
            # Round 341: re-frozen from measurement (the score's rival twin plays the rival's own gate rules); seven finishers and no crash as before, but p8, the car still running at the end before, after 70 moves, now comes home seventh on its 72nd and p1, seventh home on its 71st before, is the car still running at the end, after 72 moves, so the one place round 336 moved between the halves moves back, to the sums round 301a' set; behind p2 to p5, still first to fourth on their 66th to 69th, p6 moves up to fifth, still on its 70th (sixth before), and p7 down to sixth on its 71st (fifth on its 69th before). Both labels race one policy, so that place follows p1's and p8's lines, not a label. Crash-free as round 316 left it, and that is what is pinned below. The race parts from round 336's on move 303 (p7's 38th: NW to (84,162) at v(-1,3) rather than N to (85,162) at v(0,3)).
            # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); seed 7 starts from a new grid and is a new race, and it loses a car: p7 (AI2) crashes on its 35th move, at turn 279 -- NE from (81,147) at v(1,8) to v(2,7), its move to (83,154) cuts the track's edge -- and is placed eighth; six cars come home: p2, p3 and p4 (AI1) first to third on their 66th, 67th and 68th, p5 and p6 (AI2) fourth and fifth on their 69th and 70th and p8 (AI2) sixth on its 71st, and p1 (AI1) is the car still running at the end, after 71 moves, placed seventh (AI1 7 + 1 + 2 + 3 = 13, AI2 4 + 5 + 8 + 6 = 23) -- recorded, not vetoed (AGENTS.md), and pinned by its identity below.
            # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); p4 (AI1), third home on its 68th move before, now crashes on its 34th (move 268), on the cells of p7's crash: NE from (81,147) at v(1,8) to (83,154) at v(2,7); p7 (AI2) crashes there as before, on its 35th (move 278; move 279 before) -- five finishers, recorded, not vetoed (AGENTS.md). p2 and p3 still come home first and second on their 66th and 67th; p5, p6 and p8, fourth to sixth on their 69th, 70th and 71st before, are third to fifth on their 68th, 69th and 70th, and p1 is still the car running at the end, after 70 moves (71 before). The race parts from round 347's on move 213 (p5's 27th: NW from (65,71) at v(3,11) to (67,81) at v(2,10) rather than holding v(3,11) to (68,82)).
            # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); five finishers and two crashes as before: p7 (AI2) is fifth on its 70th (lost on its 35th, move 278, before); p8 (AI2) now crashes on its 33rd (move 264: NW from (80,130) at v(3,10) to (82,139) at v(2,9)) (fifth on its 70th before); p2 (AI1), p3 (AI1), p5 (AI2), p6 (AI2), p1 (AI1) and p4 (AI1) as before. The race parts from round 354's on move 23 (p7's 3rd: E from (5,35) at v(0,-2) to (6,33) at v(1,-2) rather than NE to (6,32) at v(1,-3)).
            "front": {"AI1": (16, 4, 1), "AI2": (20, 4, 1)},
        }
        orderings = (
            ("front", ["AI1"] * 4 + ["AI2"] * 4),
        )
        # Round 215: the move index moved with the rules, the placing did not.
        # Round 229: p6 comes home fourth now, on the same move (565) in both orderings.
        # Round 233: p6 comes home sixth now, on the same move (561) in both orderings.
        # Round 234: p6 no longer places sixth here at all; the pattern and
        # its check retire with the crash recorded below.
        for label, kinds in orderings:
            bench_ai.set_kinds(kinds)
            result = bench_ai.run_track_h2h("lemans", timeout=600, seed=7)
            if result != expected_by_label[label]:
                raise SystemExit(
                    f"Round-93 mixed Le Mans seed-7 {label} regression: {result}"
                )
            log_lines = Path(bench_ai.LOG).read_text(encoding="utf-8").splitlines()
            # Round 234: this race is no longer crash-free. The seal guard used
            # to buy p7 a line here; without it p7 arrives at (84,150) too fast
            # and takes the wall. The rule records a crash rather than vetoing
            # it (AGENTS.md), so pin the crash by its identity instead.
            # Round 247: the one-level rollout keeps p7 on the road here, so the
            # race is crash-free again and that is what is pinned.
            # Round 260: one crash again, p7 into the wall at (20,136) on move
            # 439 in both orderings -- the round-234 identity pin returns.
            # Round 278: crash-free again, and that is what is pinned.
            # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds); one crash again, p8 into the wall at (20,137) on move 440, its 55th -- recorded, not vetoed, and the round-234 identity pin returns for p8.
            # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties); crash-free again -- p8 survives move 440, its 55th, and comes home seventh on move 555, its 72nd -- and that is what is pinned, as in rounds 247 and 278.
            # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); one crash again, p1 into the wall at (37,1) on move 121, its 16th, at the top of the course -- recorded, not vetoed, and the round-234 identity pin returns for p1.
            # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); crash-free again -- the race parts from round 310's on move 6 (p6's 1st), p1 is no longer at (35,3) on its 16th move (move 121 takes it from (30,6) to (33,5)) and is the car still running at the end, after 72 moves, and p8 comes home seventh on move 555, its 72nd -- and that is what is pinned, as in rounds 247, 278 and 301a'.
            # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race from a new grid has one crash: p7 on its 35th move, at turn 279, NE from (81,147) at v(1,8) through the track's edge to (83,154) -- recorded, not vetoed, and the round-234 identity pin returns for p7.
            # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); two crashes: p4 (AI1) on move 268, its 34th, classified eighth, and p7 (AI2) on move 278, its 35th, classified seventh, both NE from (81,147) at v(1,8) to (83,154) at v(2,7) -- recorded, not vetoed (AGENTS.md), and pinned by their identities.
            # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); two crashes again: p8 (AI2) on move 264, its 33rd, classified eighth, and p4 (AI1) on move 268, its 34th, classified seventh; p7 comes home.
            crashed = [line for line in log_lines if " CRASH " in line]
            if (len(crashed) != 2 or " p8 " not in crashed[0] or "place=8" not in crashed[0]
                    or " p4 " not in crashed[1] or "place=7" not in crashed[1]):
                raise SystemExit(
                    f"Round-93 mixed Le Mans seed-7 {label} crash set changed: {crashed}"
                )
        # Round 215 retired this check: it pinned a single move by its index in
        # the log, and with checkpoints on every race and the finish-wall rule the
        # car no longer reaches that state at all (verified by replaying the same
        # race on the pre-change build). The behaviour it guarded is covered by the
        # fleet grid and the exact-optimum check.
        # Round 234 retired the p6 placing check with the crash above: p6 no
        # longer comes home sixth in this race, and the placing was a recorded
        # property of the old trajectory rather than a rule the policy owes.
        # The finishing totals pinned above cover the outcome that matters.

        # Round 94's longer finish sprint was homogeneous-only until round 354. The unrestricted
        # experiment shifted places against the frozen policy on Gear. Until
        # 2026-09-27 this summed both orderings, which is 36 places per label by
        # construction (the two orderings mirror each other), so it could only
        # fail on a crash; the ordering's own measured totals are pinned now.
        bench_ai.set_kinds(orderings[0][1])
        # Round 356: measured, nothing re-frozen (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p6 (AI2) is sixth on its 43rd (seventh on its 43rd before); p7 (AI2) is seventh on its 43rd (sixth on its 42nd before); p1 (AI1), p2 (AI1), p3 (AI1), p4 (AI1), p5 (AI2) and p8 (AI2) as before. The race parts from round 354's on move 31 (p7's 4th: it holds v(-3,-3) from (85,32) to (82,29) rather than NW to (81,28) at v(-4,-4)).
        gear = bench_ai.run_track_h2h("gear", timeout=600, seed=1)
        expected_gear = GEAR_FRONT_MEASURED
        if gear != expected_gear:
            raise SystemExit(
                f"Round-94 mixed Gear seed-1 place-boundary regression: {gear}, expected {expected_gear}"
            )

    # Round 345: the new Le Mans seed-7 race loses p7 (recorded and pinned above), so the message no longer calls
    # it safe.
    # Round 348: it loses p4 too; the message counts both.
    print(
        "AI1MixedSafetyRegression: OK "
        "(Le Mans seed 7 pinned at its two recorded crashes; Gear seed 1 mixed places pinned)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
