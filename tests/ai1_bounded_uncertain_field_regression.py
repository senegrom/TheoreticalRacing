#!/usr/bin/env python3
"""Pin bounded uncertain-field acceleration and its faithful confirmation."""

from pathlib import Path
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
from forensics_common import normalized_lines, normalized_sha256, race_events  # noqa: E402

# Both labels run one policy since round 222 and ai1_label_invariance_regression
# checks it, so each case races once, under the champion label (2026-09-27).
LABELS = ("AI2",)

TARGET = ("lemans", 29)
PROOF_VETO = ("lemans", 87)
# Round 226 re-froze this from measurement: the needle surcharge became a
# tie-break (12 -> 1), which is worth 0.58-0.60 places head-to-head. Finishers
# and crashes are unchanged; the move counts are the faster lines.
# Round 228: measured again after removing the remaining narrow-lane
# distance surcharge. Both labels retain seven finishers and no crashes.
# Round 231: re-frozen from recorded checkpoint-choice races; the existing
# assertion logic remains intact. (Its AI1/AI2 identity checks retired on
# 2026-09-27: one policy under both labels, pinned by ai1_label_invariance.)
# Le Mans s87 now has six finishers and p6 crashes on its 36th move.
# This self-play result is recorded, not vetoed by a field-crash metric;
# promotion is decided by mirrored own-place performance (AGENTS.md).
# Round 229 (the soft caution stack left the score, -0.82 places head-to-head):
# Le Mans s29 now has six finishers and p4 crashes on its 42nd move, under
# both labels. Recorded, not vetoed (AGENTS.md); the finisher list, the crash
# list and every move count are the measured race.
# Round 233 (the lane spread left the score): Le Mans s93 is whole again --
# seven finishers and no crash, the car round 232 lost there. s29 keeps its
# seven; every case below is re-frozen from measurement.
# Round 232 (the kinematic confirm): p4 no longer dies on its 42nd move --
# seven finishers and no crash again, the outcome round 229 had lost here.
# Round 234: re-frozen from measurement (the seal guard left the decision); finishers and crashes unchanged.
# Round 247 (the soft rollout at one level, not two): re-frozen from
# measurement. Le Mans s29 loses p6 on its 53rd move under both labels --
# recorded, not vetoed; the fleet's own crashes fall (59 against 69).
# Round 248 (the physical world model): re-frozen from measurement; p6 keeps
# its race again -- seven finishers, no crash.
# Round 260: re-frozen from measurement (the faithful joint world as a chooser).
# Round 260: re-frozen from measurement (the faithful joint world as a chooser).
# Round 278: re-frozen from measurement (the chooser's pick stands).
# Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
# Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts); p2, seventh home before, now crashes on its 44th move -- recorded, not vetoed.
# Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds); p2, which crashed on its 44th move in round 281, finishes seventh in 73 moves again -- seven finishers and no crash.
# Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
# Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
# Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); the same seven finish in the same order and no car crashes, p2 seventh home one own move faster (73 -> 72), so p4, the car still running at the end, stops on its 71st (72 before).
# Round 310: re-frozen from measurement (the danger-joint-search family deleted); the same seven finish in the same order and no car crashes, p2 seventh home one own move slower (72 -> 73), so p4, the car still running at the end, stops on its 72nd (71 before) -- round 303's numbers again; recorded, not vetoed (AGENTS.md).
# Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); p6, fourth home on its 69th move before, now crashes on its 16th (move 126, into the wall at (42,7) at the top of the course: it reached (41,6), on the outer edge of the bend, at v(2,1) on its 15th, as before, and p3 had taken (42,8), p6's one landing that did not leave the track, three moves before -- move 123, p3's 16th, where the race parts from round 326's: p3 went to (41,8) there before and p6 to (42,8)) -- six finishers. p1, p3 and p5 still come home first to third on their 66th to 68th; p7 and p8 move up to fourth and fifth on their 69th and 70th (fifth and sixth on their 70th and 71st before), p2 to sixth on its 72nd (seventh on its 73rd before), and p4 is still the car running at the end, now after 71 moves (72 before) -- recorded, not vetoed (AGENTS.md).
# Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision); p6, which crashed on its 16th move in rounds 328 to 332 (move 126, into the wall at (42,7)), keeps its race and comes home fourth on its 69th: it still reaches (41,6) at v(2,1) on its 15th, but on move 123, p3's 16th (where round 328 parted from round 326's), p3 now goes S to (41,8) at v(2,2) rather than SE to (42,8), so p6's one landing that did not leave the track, (42,8), is free and p6 takes it on its 16th -- both moves as in round 326. p1, p3 and p5 still come home first to third on their 66th to 68th; p7 and p8 move back to fifth and sixth on their 70th and 71st (fourth and fifth on their 69th and 70th before) and p2 to seventh on its 72nd (sixth on its 72nd before), and p4 is still the car running at the end, after 71 moves -- seven finishers and no crash again, the numbers of rounds 305/309. The race parts from round 332's on move 50 (p2's 7th).
# Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
# Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them); p8, sixth home on its 71st move before, now crashes on its 38th (move 304, into the wall at (87,167) at the bottom right of the course: on the exact solo line since its 13th, it reached (79,128) at v(2,9) on its 32nd, move 256, where its one landing that could still slow for the bend was (80,136) at v(1,8), and p7, beside it on (78,128), took that cell on move 263, its 33rd, the move before p8's; p8 went W to (80,137) at v(1,9), from where no line makes the bend, and from (86,163) at v(2,5), its 37th, every landing left the track) -- six finishers, ending the crash-free run round 333 restored. p1, p3, p5 and p6 still come home first to fourth on their 66th to 69th; p2 moves up to fifth on its 71st (seventh on its 73rd before), p4, the car still running at the end before, after 72 moves, comes home sixth on its 72nd, and p7, fifth home on its 70th before, is now the car still running at the end, after 71 moves -- recorded, not vetoed (AGENTS.md). The race parts from round 335's on move 160 (p8's 20th: it now holds v(2,4) to (47,18) rather than going S to (47,19) at v(2,5)).
# Round 341: re-frozen from measurement (the score's rival twin plays the rival's own gate rules).
# Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); a new grid and a new race, seven finishers and no crash: p2 wins on its 66th own move, p4 is second on its 67th, p5 third on its 68th, p6 and p7 fourth and fifth on their 69th, p8 sixth on its 70th and p1 seventh on its 72nd, and p3 is the car still running at the end, after 71 moves.
# Round 348: measured, nothing re-frozen (in a small group the chooser's equal forecasts go to the larger margin); the same seven finish in the same order on the same moves and p3 still runs at the end, after 71 moves, on a trajectory that parts from round 347's on move 214 (p6's 27th: NW from (65,71) at v(3,11) to (67,81) at v(2,10) rather than holding v(3,11) to (68,82)).
# Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash as before: p7 is still fifth, on its 70th (69th before); p8 is still sixth, on its 71st (70th before); p1 is still seventh, on its 73rd (72nd before); p3 is still the car running at the end, after 72 moves (71 before); p2, p4, p5 and p6 as before. The race parts from round 353's on move 357 (p5's 45th: W from (64,157) at v(-5,-3) to (58,154) at v(-6,-3) rather than holding v(-5,-3) to (59,154)).
# Round 356: measured, nothing re-frozen (the room test sees rivals and walls as they are, two overrides compare plain scores); the same classification on the same own moves, a different trajectory from move 96 (p8's 12th: it holds v(3,-2) from (23,13) to (26,11) rather than W to (25,11) at v(2,-2)).
# Round 358: measured, nothing re-frozen (who is ahead is read on the road); the same classification on the same own moves, a different trajectory from move 15 (p7's 2nd: it holds v(-1,-1) from (5,38) to (4,37) rather than E to (5,37) at v(0,-1)).
PROMOTED = (7, 0, [66, 67, 68, 69, 70, 71, 73])
# Round 278: re-frozen from measurement (the chooser's pick stands).
# Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
# Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
# Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
# Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
# Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
# Round 310: re-frozen from measurement (the danger-joint-search family deleted).
# Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
# Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision).
# Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
# Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the race of the note above PROMOTED: p2, p4, p5, p6, p7, p8 and p1 home in that order, on their 66th, 67th, 68th, 69th, 69th, 70th and 72nd own moves.
# Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the note above PROMOTED.
PROMOTED_FINISHERS = [(2, 66), (4, 67), (5, 68), (6, 69), (7, 70), (8, 71), (1, 73)]
# Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
# Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
# Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
# Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision).
# Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
# Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); no car crashes in the race of the note above PROMOTED.
PROMOTED_CRASHES = []
# Round 278: re-frozen from measurement (the chooser's pick stands).
# Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
# Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
# Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
# Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
# Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
# Round 310: re-frozen from measurement (the danger-joint-search family deleted).
# Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
# Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision).
# Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
# Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the race of the note above PROMOTED: the seven finishers' own moves, and p3's 71, the car still running at the end.
# Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the note above PROMOTED.
PROMOTED_ALL_MOVES = {1: 73, 2: 66, 3: 72, 4: 67, 5: 68, 6: 69, 7: 70, 8: 71}

# Le Mans s87 reaches and fails the componentwise proof. Le Mans s93 is the
# early-round trajectory-only class excluded by the last-three-movers gate;
# s14 retains the adjacent historical false positive. The remaining controls
# cover every redistribution/slowdown class shared with the older broad arm.
# Every complete trajectory must remain the current champion.
# Round 247 (the soft rollout at one level, not two): every retention case
# re-frozen from measurement; Silverstone s78 gets its seventh finisher back.
# Round 248 (the physical world model): five cases re-frozen from measurement
# again; Le Mans s14 loses a car -- recorded, not vetoed.
# Round 254 (the danger guard in a faithful world): Le Mans s14 is whole
# again and Spa s12 re-frozen from measurement.
# Round 345 (random starts: each car's own draw from the seed's SplitMix64
# stream): the classes named above describe these seeds' races on the grids
# before round 345 (the proof and the last-three-movers gate themselves left
# the AI in round 280, with round 177's uncertain arm). On the new grids s87,
# s93 and s14 are new races, seven finishers and no crash each; every case is
# re-frozen from measurement and keeps the new race's summary and complete
# trajectory as a champion retention control.
# Round 348 (in a small group the chooser's equal forecasts go to the larger
# margin): s93 and s14 each lose a car -- p8 on its 32nd move and p6 on its
# 37th -- recorded, not vetoed (AGENTS.md), and s87 keeps its summary on a new
# trajectory; all three are re-frozen from measurement.
RETENTION_CASES = {
    # Round 228: these three Le Mans trajectories changed; the five other
    # retention trajectories remain byte-identical.
    # Round 229: Le Mans s87 is back to seven finishers and no crash (measured).
    # Round 274: re-frozen from measurement (rank first; the single-player rule made literal).
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout); p1, sixth home in 73 moves before, now crashes on its 55th move -- six finishers, recorded, not vetoed.
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties); p1, which crashed on its 55th move in round 300a, finishes fifth in 71 moves -- seven finishers and no crash again.
    # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted); p3, seventh home in 73 moves before, now crashes on its 66th move -- six finishers, recorded, not vetoed (AGENTS.md).
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); p3, which crashed on its 66th move in round 303, keeps its race and is the car still running at the end, after 71 moves; p1 comes home sixth one own move faster (72 -> 71) and p2, the car still running at the end before, seventh on its 72nd -- seven finishers and no crash again.
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); the same seven finish in the same order and no car crashes, p1 sixth and p2 seventh home each one own move slower (71 -> 72 and 72 -> 73), so p3, the car still running at the end, stops on its 72nd (71 before) -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); p3, the car still running at the end before (after 72 moves), now comes home seventh on its 72nd and p2, seventh home on its 73rd before, is the car still running at the end, after 72 moves -- seven finishers and no crash still, the seventh home one own move sooner (73 -> 72). p4 to p8 still come home first to fifth on their 66th to 70th and p1 sixth on its 72nd. The race parts from round 333's on move 66 (p2's 9th).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); a new grid and a new race, seven finishers and no crash: p2 wins on its 66th own move, p3 is second on its 67th, p4 third on its 68th, p5 and p6 fourth and fifth on their 69th, p7 sixth on its 70th and p8 seventh on its 71st, and p1 is the car still running at the end, after 71 moves.
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash as before: p6 is still fifth, on its 70th (69th before); p7 is still sixth, on its 71st (70th before); p8 is still seventh, on its 72nd (71st before); p1 is still the car running at the end, after 72 moves (71 before); p2, p3, p4 and p5 as before. The race parts from round 353's on move 356 (p4's 45th: W from (64,157) at v(-5,-3) to (58,154) at v(-6,-3) rather than holding v(-5,-3) to (59,154)).
    PROOF_VETO: ((7, 0, [66, 67, 68, 69, 70, 71, 72]),
                 # Round 229: re-frozen from measurement (the soft caution stack left the score); finishers and crashes unchanged.
                 # Round 254: re-frozen from measurement (the danger guard in a faithful world).
                 # Round 278: re-frozen from measurement (the chooser's pick stands).
                 # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
                 # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
                 # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
                 # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
                 # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
                 # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
                 # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
                 # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); finishers, crashes and every move count unchanged -- the trajectory parts from round 310's on move 33 (p1's 5th).
                 # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); finishers, crashes and every move count unchanged -- the trajectory parts from round 316's on move 41 (p1's 6th).
                 # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); finishers, crashes and every move count unchanged -- the trajectory parts from round 326's on move 67 (p3's 9th).
                 # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); finishers, crashes and every move count unchanged -- the trajectory parts from round 328's on move 82 (p2's 11th).
                 # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); crashes and the summary unchanged, but p3, the car still running at the end before (after 72 moves), now comes home seventh on its 73rd and p2, seventh home on its 73rd before, is the car still running at the end, after 73 moves -- the trajectory parts from round 329's on move 32 (p8's 4th).
                 # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
                 # Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision); finishers, crashes and every move count unchanged -- the trajectory parts from round 332's on move 409 (p1's 52nd).
                 # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
                 # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them); finishers, crashes and every move count unchanged -- the trajectory parts from round 335's on move 127 (p7's 16th: it now goes SW to (39,6) at v(2,1) rather than S to (40,6) at v(3,1)).
                 # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the race of the summary note above.
                 # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); finishers, crashes and every move count unchanged -- the trajectory parts from round 347's on move 457 (p1's 58th: NE from (20,131) at v(-2,-5) to (19,125) at v(-1,-6) rather than E to (19,126) at v(-1,-5)).
                 # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the summary note above.
                 # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the same classification on the same own moves, a different trajectory from move 57 (p1's 8th: S from (7,26) at v(2,-4) to (9,23) at v(2,-3) rather than SE to (10,23) at v(3,-3)).
                 '3e79fe3fdd6ebf8350a5e30dc581af7c76badf80922f2f1f1d9a5da6cffb54f3'),
    # Round 226 (the needle tie-break): re-frozen from measurement.
    # Round 232 (the kinematic confirm): s93 loses p6/p7's race here -- the
    # perturbation this fixture's frozen geometry keeps giving back, while the
    # live circuit's fleet crashes drop by two fifths and s29 above is whole again.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties); p6, which crashed on its 40th move in round 300a, finishes seventh in 73 moves -- seven finishers and no crash again, as before round 278.
    # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted); p6, seventh home in 73 moves before, crashes on its 40th move again, on round 300a's turn and cell -- six finishers, recorded, not vetoed (AGENTS.md).
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); p6, which crashed on its 40th move in rounds 300a and 303, keeps its race and is the car still running at the end, after 72 moves; p1, the car still running at the end before, comes home fifth on its 71st, and behind p2 the order reshuffles (p4, p7 and p8 second to fourth, p3 and p5 down from second and fourth to sixth and seventh, on their 72nd and 73rd) -- seven finishers and no crash again.
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); p1, fifth home on its 71st move before, now crashes on its 8th (move 57, into the wall at (10,22): p8 had taken (11,22), p1's one landing that did not cross the wall, the move before) and p8, fourth home on its 69th before, on its 12th (move 92, at the top of the course: from (27,11) every landing crossed the inside wall of the bend) -- five finishers. p2 still wins on its 66th; behind it p3 (sixth before) is second on its 67th, p4 (second before) third on its 68th, p5 (seventh before) fourth on its 69th and p6, the car still running at the end before, fifth on its 70th; p7, third home on its 68th before, is the car still running at the end, after 69 moves -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); p1 and p8, which crashed on their 8th and 12th moves in round 310, keep their race: p8 comes home sixth on its 71st and p1 seventh on its 73rd. p2 to p5 still come home first to fourth on their 66th to 69th; p7, the car still running at the end before, is fifth on its 70th, and p6, fifth home on its 70th before, is the car still running at the end, after 72 moves -- seven finishers and no crash again. The race parts from round 310's on move 9 (p1's 2nd).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); p8, sixth home on its 71st before, now crashes on its 12th move (move 96, at the top of the course: it reached (27,11) at v(3,-2) on its 11th, and from there every landing crossed the inside wall of the bend -- the cell and own move round 310 lost it on) and p1, seventh home on its 73rd before, is the car still running at the end, after 71 moves -- six finishers. p2 to p5 still come home first to fourth on their 66th to 69th; p6, the car still running at the end before, is fifth on its 70th and p7, fifth home on its 70th before, sixth on its 71st -- recorded, not vetoed (AGENTS.md). The race parts from round 316's on move 9 (p1's 2nd).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); p8, which crashed on its 12th move (move 96) in rounds 326 and 328, keeps its race and comes home sixth on its 71st: it brakes on its 9th (move 72, to (18,15) at v(3,-3) rather than (20,15) at v(5,-3)), so on its 11th it reaches (25,11), two cells short of (27,11), from where every landing crossed the inside wall of the bend. p1, the car still running at the end before, comes home seventh on its 73rd; p7, sixth home on its 71st before, is fifth on its 70th, and p6, fifth home on its 70th before, is the car still running at the end, after 72 moves. p2 to p5 still come home first to fourth on their 66th to 69th -- seven finishers and no crash again, round 316's numbers. The race parts from round 328's on move 9 (p1's 2nd).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); the same seven finish in the same order and no car crashes, p1 seventh home one own move faster (73 -> 72), so p6, the car still running at the end, stops on its 71st (72 before). The race parts from round 329's on move 1 (p1's 1st: it now waits on its start cell).
    # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them); the same seven finish in the same order and no car crashes, p6 fifth, p8 sixth and p1 seventh home each one own move faster (70 -> 69, 71 -> 70 and 73 -> 72), so p7, the car still running at the end, stops on its 71st (72 before). p2 to p5 still come home first to fourth on their 66th to 69th. The race parts from round 335's on move 186 (p2's 24th, its checkpoint-1 landing: S to (65,71) at v(3,11) rather than SW to (64,71) at v(2,11)).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); a new grid and a new race, seven finishers and no crash: p1 wins on its 66th own move, p2 is second on its 67th, p3 third on its 68th, p4 fourth on its 69th, p5 fifth on its 70th, p6 and p7 sixth and seventh on their 71st, and p8 is the car still running at the end, after 70 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); p8, the car still running at the end before (after 70 moves), now crashes on its 32nd move (move 256: NW from (80,130) at v(3,10) to (82,139) at v(2,9)) -- six finishers, recorded, not vetoed (AGENTS.md). p1 to p4 still come home first to fourth on their 66th to 69th; p6 and p7, sixth and seventh on their 71st before, are fifth on its 70th and sixth on its 71st, and p5, fifth home on its 70th before, is the car still running at the end, after 71 moves. The race parts from round 347's on move 196 (p4's 25th: it holds v(3,9) from (59,50) to (62,59) rather than S to (62,60) at v(3,10)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash (six and one before) -- recorded, not vetoed (AGENTS.md): p6 is fourth on its 69th (sixth on its 71st before); p8 is fifth on its 70th (lost on its 32nd, move 256, before); p4 is sixth on its 72nd (fourth on its 69th before); p5 is seventh on its 73rd (fifth on its 70th before); p7 is still the car running at the end, after 72 moves (70 before); p1, p2 and p3 as before. The race parts from round 354's on move 78 (p6's 10th: NE from (16,18) at v(4,-3) to (21,14) at v(5,-4) rather than E to (21,15) at v(5,-3)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); seven finishers and no crash as before: p4 is fourth on its 69th (sixth on its 72nd before); p5 is fifth on its 70th (seventh on its 73rd before); p6 is sixth on its 71st (fourth on its 69th before); p7 is seventh on its 72nd (the car still running at the end before, after 72 moves); p8 is the car still running at the end, after 71 moves (fifth on its 70th before); p1, p2 and p3 as before. The race parts from round 356's on move 160 (p8's 20th: it holds v(2,5) from (47,19) to (49,24) rather than S to (49,25) at v(2,6)).
    ("lemans", 93): ((7, 0, [66, 67, 68, 69, 70, 71, 72]),
                     # Round 278: re-frozen from measurement (the chooser's pick stands).
                     # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
                     # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
                     # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
                     # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
                     # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
                     # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
                     # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
                     # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
                     # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); finishers, crashes and every move count unchanged -- p8 still crashes on its 12th move (move 96) and the trajectory parts from round 326's on move 325 (p5's 45th).
                     # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
                     # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
                     # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); finishers, crashes and every move count unchanged -- the trajectory parts from round 333's on move 1 (p1's 1st: it now goes E to (4,41) rather than waiting a move on its start cell).
                     # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
                     # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the race of the summary note above.
                     # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the race of the summary note above.
                     # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); six finishers and one crash as before: p5 is fifth on its 70th (the car still running at the end before, after 71 moves); p6 is sixth on its 71st (fifth on its 70th before); p7 is the car still running at the end, after 70 moves (sixth on its 71st before); p1, p2, p3, p4 and p8 as before. The race parts from round 353's on move 221 (p5's 28th: it holds v(3,11) from (65,72) to (68,83) rather than S to (68,84) at v(3,12)).
                     # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
                     # Round 358: re-frozen from measurement (who is ahead is read on the road); the race of the summary note above.
                     'ef503d2f010a514cbdc89328e643d66f0f6f4397273c6c406bee9f043a042812'),
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 279: re-frozen from measurement (four rule-conformance and correctness fixes).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win); the same seven finish in the same order and no car crashes, p1 seventh home one own move faster (73 -> 72).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); the same seven finish in the same order and no car crashes, p1 seventh home one own move slower (72 -> 73), so p3, the car still running at the end, stops on its 72nd (71 before) -- round 303's numbers again; recorded, not vetoed (AGENTS.md). The race parts from round 310's on move 1 (p1's 1st).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); p3, the car still running at the end before, now crashes on its 57th move (move 451, at the bottom-left of the course: it came onto the outer edge of the bend at (20,136) at v(-4,-3) on its 56th, and from there every landing left the track) and p1, seventh home on its 73rd before, is the car still running at the end, after 71 moves -- six finishers. p2, p4, p5, p6, p7 and p8 still come home first to sixth on their 66th to 71st -- recorded, not vetoed (AGENTS.md). The race parts from round 316's on move 8 (p8's 1st).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); p3, which crashed on its 57th move in round 326, keeps its race (on its 55th, move 435, it steers to (24,138) rather than (24,139) and never comes onto the outer edge at (20,136)) and is the car still running at the end, after 71 moves, and p1, the car still running at the end before, comes home seventh on its 72nd -- seven finishers and no crash again, the numbers of rounds 305/309 and 310. p2, p4, p5, p6, p7 and p8 still come home first to sixth on their 66th to 71st. The race parts from round 326's on move 358 (p6's 45th).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); the same seven finish in the same order and no car crashes, p1 seventh home one own move slower (72 -> 73), so p3, the car still running at the end, stops on its 72nd (71 before) -- the numbers of rounds 303 and 316 again; recorded, not vetoed (AGENTS.md). The race parts from round 328's on move 8 (p8's 1st).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); p7, fifth home on its 70th move before, now crashes on its 17th (move 135, at the top of the course: braking from v(3,0) on its 16th, move 127, it came onto the outer wall of the bend at (40,5) at v(2,0) -- p6 had taken (40,6), p7's one landing from (38,5) that did not lead into the wall, the move before -- and from there every landing crossed or ran along that wall; it steered into (41,6)) -- six finishers. p2, p4, p5 and p6 still come home first to fourth on their 66th to 69th; p8 moves up to fifth on its 70th (sixth on its 71st before) and p1 to sixth on its 72nd (seventh on its 73rd before), and p3 is still the car running at the end, now after 71 moves (72 before) -- recorded, not vetoed (AGENTS.md). The race parts from round 329's on move 7 (p7's 1st: it now leaves its start cell, where it waited a move before).
    # Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision); p7, which crashed on its 17th move in rounds 330 to 332 (move 135, at the top of the course), keeps its race and comes home fifth on its 70th: it comes to the bend two cells further back (at (36,5) rather than (38,5), at v(3,0), after its 15th, move 119), goes S to (39,6) at v(3,1) on its 16th, move 127, where it braked W onto the outer wall at (40,5) at v(2,0) before, and SW to (41,8) on its 17th, never coming onto that wall -- seven finishers and no crash again. p2, p4, p5 and p6 still come home first to fourth on their 66th to 69th; p8 moves back to sixth on its 71st (fifth on its 70th before) and p1 to seventh on its 72nd (sixth on its 72nd before), and p3 is still the car running at the end, after 71 moves -- the numbers of rounds 305/309, 310 and 328. The race parts from round 332's on move 11 (p3's 2nd: it now leaves its start cell, where it waited a second move before).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); p7, fifth home on its 70th move before, is now the car still running at the end, after 72 moves (it now waits on its start cell on its 1st, move 7, rather than leaving at once), and p3, the car still running at the end before (after 71 moves), comes home seventh on its 73rd; p8 moves up to fifth on its 70th (sixth on its 71st before) and p1 to sixth on its 72nd (seventh on its 72nd before). p2, p4, p5 and p6 still come home first to fourth on their 66th to 69th -- seven finishers and no crash, the sixth and seventh home one own move later each (71 -> 72, 72 -> 73), the numbers of round 301a'; recorded, not vetoed (AGENTS.md). The race parts from round 333's on move 3 (p3's 1st: it now steps W to (4,40) rather than waiting on its start cell).
    # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them); the same seven finish in the same order and no car crashes, p3 seventh home one own move faster (73 -> 72), so p7, the car still running at the end, stops on its 71st (72 before). p2, p4, p5 and p6 still come home first to fourth on their 66th to 69th, p8 fifth on its 70th and p1 sixth on its 72nd. The race parts from round 335's on move 186 (p2's 24th, its checkpoint-1 landing: S to (65,71) at v(3,11) rather than SW to (64,71) at v(2,11)).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); a new grid and a new race, seven finishers and no crash: p2 wins on its 66th own move, p3 is second on its 67th, p6 third on its 68th, p7 and p8 fourth and fifth on their 69th, p1 sixth on its 71st and p4 seventh on its 72nd, and p5 is the car still running at the end, after 71 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); p6, third home on its 68th move before, now crashes on its 37th (move 294: NW from (85,166) at v(0,5) to (84,170) at v(-1,4)) -- six finishers, recorded, not vetoed (AGENTS.md). p3, second on its 67th before, wins on its 67th; p7 and p8, fourth and fifth on their 69th before, are second on its 68th and third on its 69th; p2, the winner on its 66th before, is fourth on its 70th; p1 and p4 still come home on their 71st and 72nd, now fifth and sixth, and p5 is still the car running at the end, after 71 moves. The race parts from round 347's on move 203 (p3's 26th: NW from (65,71) at v(3,11) to (67,81) at v(2,10) rather than holding v(3,11) to (68,82)).
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); six finishers and one crash as before: p1 is fourth on its 71st (fifth on its 71st before); p2 is fifth on its 71st (fourth on its 70th before); p3, p7, p8, p4, p5 and p6 as before. The race parts from round 353's on move 102 (p6's 13th: S from (32,6) at v(3,-2) to (35,5) at v(3,-1) rather than SE to (36,5) at v(4,-1)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); five finishers and two crashes (six and one before) -- recorded, not vetoed (AGENTS.md): p2 is fourth on its 71st (fifth on its 71st before); p4 is fifth on its 72nd (sixth on its 72nd before); p1 now crashes on its 40th (move 311: NW from (86,159) at v(1,5) to (86,163) at v(0,4)) (fourth on its 71st before); p3, p7, p8, p5 and p6 as before. The race parts from round 354's on move 1 (p1's 1st: E from (3,41) at v(0,0) to (4,41) at v(1,0) rather than holding v(0,0) to (3,41)).
    ("lemans", 14): ((5, 2, [67, 68, 69, 71, 72]),
                     # Round 278: re-frozen from measurement (the chooser's pick stands).
                     # Round 279: re-frozen from measurement (four rule-conformance and correctness fixes).
                     # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
                     # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
                     # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
                     # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
                     # Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
                     # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
                     # Round 310: re-frozen from measurement (the danger-joint-search family deleted); finishers, crashes and every move count unchanged -- the trajectory parts from round 305/309's on move 134 (p6's 17th).
                     # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
                     # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
                     # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
                     # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
                     # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
                     # Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision).
                     # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
                     # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
                     # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the race of the summary note above.
                     # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the race of the summary note above.
                     # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the summary note above.
                     # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
                     'c61d03d508ec71971a73689016bba5c1905c85c57f2ad62175503eb6d08add51'),
    # Spa s12, s31, s40, s47 and Silverstone s78 raced here too: the same fixture
    # geometry, profile and roster as ai1_six_ahead_high_speed_regression, which
    # pins the same races by summary and digest -- so they race once, there
    # (review, 2026-09-28).
}


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")

    summaries = {}
    logs = {}
    cases = [TARGET, *RETENTION_CASES]
    with tempfile.TemporaryDirectory(
        prefix="bounded-uncertain-field-regression-"
    ) as directory:
        bench_ai.configure_runtime(directory)
        import fixture_install
        bench_ai.JAR = str(fixture_install.install(directory, ["lemans"]))  # frozen pre-2026-08-29 geometry
        bench_ai.set_nplayers(8)
        for kind in LABELS:
            bench_ai.set_all_to(kind)
            for track, seed in cases:
                try:
                    # The observational field-vector switch these races once ran
                    # with left the AI in round 280; they are ordinary races.
                    summary = bench_ai.run_track(track, timeout=1200, seed=seed)
                except subprocess.TimeoutExpired as error:
                    raise SystemExit(
                        f"bounded uncertain-field {track} seed-{seed} {kind} "
                        "race timed out"
                    ) from error
                if summary is None:
                    raise SystemExit(
                        f"bounded uncertain-field {track} seed-{seed} {kind} "
                        "race failed or was incomplete"
                    )
                log_path = Path(bench_ai.LOG)
                if not log_path.is_file():
                    raise SystemExit(
                        f"bounded uncertain-field {track} seed-{seed} {kind} "
                        "log missing"
                    )
                text = log_path.read_text(encoding="utf-8")
                if not any(
                    line.startswith("# results") for line in normalized_lines(text)
                ):
                    raise SystemExit(
                        f"bounded uncertain-field {track} seed-{seed} {kind} "
                        "log is incomplete: # results missing"
                    )
                summaries[(kind, track, seed)] = summary
                logs[(kind, track, seed)] = text

    for kind in LABELS:
        target_log = logs[(kind, *TARGET)]
        actual = summaries[(kind, *TARGET)]
        if actual != PROMOTED:
            raise SystemExit(
                f"bounded uncertain-field Le Mans seed-29 {kind} regression: "
                f"{actual}, expected {PROMOTED}"
            )
        finishers, crashes, moves = race_events(target_log)
        if finishers != PROMOTED_FINISHERS:
            raise SystemExit(
                f"bounded uncertain-field Le Mans seed-29 {kind} finisher regression: "
                f"{finishers}, expected {PROMOTED_FINISHERS}"
            )
        if crashes != PROMOTED_CRASHES:
            raise SystemExit(
                f"bounded uncertain-field Le Mans seed-29 {kind} crash regression: "
                f"{crashes}, expected {PROMOTED_CRASHES}"
            )
        if moves != PROMOTED_ALL_MOVES:
            raise SystemExit(
                f"bounded uncertain-field Le Mans seed-29 {kind} complete move-count "
                f"regression: {moves}, expected {PROMOTED_ALL_MOVES}"
            )
    # Round 215 retired this comparison: the reference numbers come from the
    # pre-promotion model measured under the old single-lap rules. That build
    # cannot be re-run, and re-freezing both sides would compare this build
    # with itself.

    # Round 215 retired this check: it pinned the exact decision the car makes at
    # one moment of the race, and with checkpoints on every race that moment is
    # never reached -- the vector log for it comes back empty rather than
    # different. What the check guarded (the field-vector confirmation firing at
    # all) is exercised by the pins above, which still run this race.

    for (track, seed), (expected, expected_digest) in RETENTION_CASES.items():
        for kind in LABELS:
            actual = summaries[(kind, track, seed)]
            if actual != expected:
                raise SystemExit(
                    f"bounded uncertain-field {track} seed-{seed} {kind} retention "
                    f"regression: {actual}, expected {expected}"
                )
            digest = normalized_sha256(logs[(kind, track, seed)])
            if digest != expected_digest:
                raise SystemExit(
                    f"bounded uncertain-field {track} seed-{seed} {kind} champion "
                    f"trajectory regression: {digest}, expected {expected_digest}"
                )

    # Round 215 retired this check for the same reason as the one above: it
    # pinned the decision at a single moment, and with checkpoints on every
    # race that moment is never reached.

    # Round 345: the message named races that are gone (round 177's s29 gain over the pre-promotion model and its
    # vector proofs, unchecked since round 215; s87's proof veto, a class of the race on the grid before round 345).
    print(
        "AI1BoundedUncertainFieldRegression: OK "
        "(Le Mans s29: seven finishers, no crash, finishers and every move count pinned; "
        "Le Mans s87, s93 and s14 summaries and trajectories pinned)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
