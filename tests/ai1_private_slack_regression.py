#!/usr/bin/env python3
"""Pin the exact-private score-slack pace frontier and its identity vetoes.

Outcome pin. The score-slack branch (round 169) acted only where the
private-lane override found no winner of its own. On round 345's grids the ten
races below held no real switch of it (their real decisions held four switches
of the private lane itself, eight of the staged override and four of the
kinematic confirm), and a fleet scan (2026-11-12) found none in any real
decision: the 83 courses other than the Nordschleife over seeds 1-40, eight AI2
cars, one lap, random starts, 3,320 races, raced by a scratch build that prints
the legs of top-level decisions only. The private-lane override's own switch
stood in 390 real decisions there. Round 347 (2026-11-17) deleted the branch
with four other legs: removed together at every depth, in real decisions and
forecasts alike, they changed none of those 3,320 races and none of the 5,880
three-lap races of the standard screens. No race can exercise it any more; the
pin holds the races' outcomes and trajectories.
"""

from pathlib import Path
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tracks"))

import bench_ai  # noqa: E402
from forensics_common import finishers, normalized_lines, normalized_sha256, player_moves  # noqa: E402

# Both labels run one policy since round 222 and ai1_label_invariance_regression
# checks it, so each case races once, under the champion label (2026-09-27).
LABELS = ("AI2",)

HUNGARORING_SEED = 12
# Round 228: re-frozen from complete recorded races after removing the
# narrow-lane distance surcharge: seven finishers and no crashes in every case.
# Round 231: re-frozen from recorded checkpoint-choice races; the existing
# assertion logic and AI1/AI2 identity checks remain intact.
# Every case below retains seven finishers and zero crashes.
# Round 233 (the lane spread left the score, -0.65 places): every case
# re-frozen from measurement; Hungaroring s40 is whole again (seven
# finishers, no crash), Le Mans s2 still loses p4.
# Round 229 (the soft caution stack left the score, -0.82 places head-to-head):
# every case re-frozen from measurement (E:/tmp-claude/refreeze_survey.py slack).
# Hungaroring s40 now has six finishers and p8 crashes on its 33rd move, under
# both labels -- recorded, not vetoed (AGENTS.md); the other cases keep seven
# finishers and no crashes.
# Round 232 (the kinematic confirm): re-frozen from measurement. Le Mans s2 and
# Monaco s35 lose a car here (p1 dies alone at Le Mans, p1 on its 60th move at
# Monaco) while the fleet cuts crashes by two fifths in the same races and the
# bounded-field Le Mans s29 pin gets its seventh finisher back; recorded, not
# vetoed (AGENTS.md).
# Round 229: re-frozen from measurement (the soft caution stack left the score); finishers and crashes unchanged.
# Round 234: re-frozen from measurement (the seal guard left the decision); finishers and crashes unchanged.
# Round 248 (the physical world model): re-frozen from measurement; p2 crashes
# on its 30th move -- recorded, not vetoed.
# Round 260 (the faithful joint world as a chooser): Hungaroring s12 is
# whole again -- p2 no longer dies on its 30th move, seven finishers.
# Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
# Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
# Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds); p2 crashes again, now on its 28th move (six finishers) -- recorded, not vetoed.
# Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties); a car that crashed there now finishes (p2, lost on its 28th move since round 292b, is seventh on its 129th move).
# Round 303: re-frozen from measurement (aware forecasts, the chooser lab's aware promoted).
# Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); p2 crashes again (seventh home before, on its 128th move), now on its 45th, at turn 354 ((59,117)->(61,118)), and seven finishers become six: p1 (sixth before, on its 127th) now finishes fifth on its 126th and p8 (fifth before, on its 125th) sixth on its 127th; p3, p4, p6 and p7 finish as before and p5 is still the car running at the end, after 127 moves -- recorded, not vetoed (AGENTS.md).
# Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); six finishers and one crash as before, but p8 (sixth before, on its 127th move) now finishes fifth on its 125th and p1 (fifth before, on its 126th) sixth on its 127th -- the first six of rounds 303 to 310 again, each on the same own move; p2 still crashes on its 45th, at turn 354 ((59,117)->(61,118)), p3, p4, p6 and p7 finish as before and p5 is still the car running at the end, after 126 moves (127 before) -- recorded, not vetoed (AGENTS.md).
# Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); Hungaroring s12 is whole again (a car short since round 316): p2, lost on its 45th move since round 316, now finishes seventh on its 128th, so six finishers become seven; p5 is still the car running at the end, after 127 moves (126 before), and p1, p3, p4, p6, p7 and p8 finish as before -- the whole classification of rounds 303 to 310 again, each car on the same own move, on a new trajectory (the race leaves round 328's at p6's 2nd move, turn 14); recorded, not vetoed (AGENTS.md).
# Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); Hungaroring s12 loses a car again (whole since round 329): p5 (the car still running at the end before, after 127 moves) now crashes on its 46th move, at turn 365 ((60,117)->(62,118)) -- one cell east of p2's crash in rounds 316 to 328 (on its 45th, at turn 354 ((59,117)->(61,118))), at the same velocity -- and seven finishers become six; p2 (seventh home before, on its 128th) is the car still running at the end, after 126 moves, and p1, p3, p4, p6, p7 and p8 finish as before -- the six finishers of rounds 326 and 328 again, each in the same place on the same own move, but the car lost is now p5 (p2 then, on its 45th) and the car running at the end p2 (p5 then, after 126 moves), on a new trajectory (the race leaves round 329's at p2's 1st move, turn 2); recorded, not vetoed (AGENTS.md).
# Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); Hungaroring s12 is whole again (a car short since round 330): p5, lost on its 46th move in round 330, is the car still running at the end, after 127 moves, and p2 (the car still running at the end before, after 126 moves) now finishes seventh on its 128th, so six finishers become seven; p1, p3, p4, p6, p7 and p8 finish as before -- the whole classification of round 329 (and of rounds 303 to 310) again, each car on the same own move, on a new trajectory (the race leaves round 330's at p8's 1st move, turn 8); recorded, not vetoed (AGENTS.md).
# Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash as before: p1 is fifth on its 126th (sixth on its 127th before); p2 is sixth on its 127th (seventh on its 128th before); p4 is seventh on its 128th (the car still running at the end before, after 127 moves); p8 is the car still running at the end, after 127 moves (fifth on its 125th before); p3, p5, p6 and p7 as before. The race parts from round 353's on move 50 (p2's 7th: NW from (94,149) at v(3,3) to (96,151) at v(2,2) rather than holding v(3,3) to (97,152)).
# Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p8 is fifth on its 125th (the car still running at the end before, after 127 moves); p1 is sixth on its 127th (fifth on its 126th before); p2 is seventh on its 128th (sixth on its 127th before); p4 is the car still running at the end, after 127 moves (seventh on its 128th before); p3, p5, p6 and p7 as before. The race parts from round 354's on move 2 (p2's 1st: N from (86,142) at v(0,0) to (86,141) at v(0,-1) rather than E to (87,142) at v(1,0)).
HUNGARORING_PROMOTED = (7, 0, [121, 122, 123, 124, 125, 127, 128])
# Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Hungaroring s12 is a new race from a new grid: seven finishers and no crash -- p3 wins on its 121st own move, p5 is second on its 122nd, p6 third on its 123rd, p7 fourth on its 124th, p8 fifth on its 125th, p1 sixth on its 127th and p2 seventh on its 128th, and p4 is the car still running at the end, after 127 moves. HUNGARORING_PROMOTED above holds as it stands (the new race's summary has the same value); the finishers and the per-car move counts below are the new race's.
# Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the note above HUNGARORING_PROMOTED.
# Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the note above HUNGARORING_PROMOTED.
HUNGARORING_PROMOTED_FINISHERS = [(3, 121), (5, 122), (6, 123), (7, 124), (8, 125), (1, 127), (2, 128)]
HUNGARORING_ALL_MOVES = {
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the note above HUNGARORING_PROMOTED.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the note above HUNGARORING_PROMOTED.
    "AI2": {1: 127, 2: 128, 3: 121, 4: 127, 5: 122, 6: 123, 7: 124, 8: 125},
}
HUNGARORING_NORMALIZED_SHA256 = (
    # Round 237: re-frozen from measurement (every car takes the two-move duel proof).
    # Round 247: re-frozen from measurement (the soft rollout at one level, not two).
    # Round 248: re-frozen from measurement (the physical world model).
    # Round 254: re-frozen from measurement (the danger guard in a faithful world).
    # Round 274: re-frozen from measurement (rank first; the single-player rule made literal).
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 305/309: re-frozen from measurement (aware plays the mover's first five forecast continuation moves; a rival's forecast crash is no win).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); the same classification as before, a different trajectory from p8's 7th move at turn 56: every car finishes in the same place on the same own move, p2 still crashes on its 45th, at turn 354 ((59,117)->(61,118)), and p5 is still the car running at the end, after 126 moves.
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
    # Round 333: re-frozen from measurement (the mover's aware forecast plays eight own moves by its full policy in every decision).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); the same classification as before, a different trajectory from p5's 1st move at turn 5: every car finishes in the same place on the same own move and p5 is still the car running at the end, after 127 moves.
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); the same classification as before, a different trajectory from p5's 1st move at turn 5 (it now waits a move on its start cell, (87,143), where it went NE before): every car finishes in the same place on the same own move and p5 is still the car running at the end, after 127 moves.
    # Round 336: re-frozen from measurement (gates are ordinary landings wherever the exact potential prices them).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of the round-345 note above HUNGARORING_PROMOTED_FINISHERS: seven finishers and no crash, p3 home first on its 121st own move and p2 seventh on its 128th, p4 the car still running at the end, after 127 moves.
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the note above HUNGARORING_PROMOTED.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the note above HUNGARORING_PROMOTED.
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the same classification on the same own moves, a different trajectory from move 2 (p2's 1st: NE from (86,142) at v(0,0) to (87,141) at v(1,-1) rather than N to (86,141) at v(0,-1)).
    '871a937124ba346ef224c56ca602c84be2645bcc35aa514997b96835e2bd4c6c'
)

# Each case pins one false-positive class from the broader score-slack screens:
# identity swap, order redistribution, coasting, far-TTF field drift, braking,
# short-phase overlap, distant-field drift, high-energy redistribution, and a
# steering-reversal finisher swap. The final rule must leave every complete
# trajectory equal to the current champion.
# Round 260: re-frozen from measurement (the faithful joint world as a chooser).
# Round 345: random starts are each car's own draw from the seed's SplitMix64
# stream, so every case below races from a new grid. The classes above were
# found in the races on the grids before round 345 (their one-move veto lines
# went in round 215); on the new grids each case pins the champion's whole
# race on its seed, by summary and digest.
VETO_CASES = {
    # Round 226 (the needle tie-break): re-frozen from measurement.
    # Round 254 (the danger guard in a faithful world): Le Mans s2 loses a
    # car, Hungaroring s40 is whole again; four cases re-frozen from measurement.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296 (landings priced with the checkpoints they collect paid): Le Mans s2
    # keeps the car it has lost since round 254 and Interlagos s47 loses one (p2 on
    # its 57th move); six cases re-frozen from measurement -- recorded, not vetoed
    # (AGENTS.md).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts); Spa s1 loses a car (p7 now crashes on its 28th move) -- recorded, not vetoed.
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); seven finishers and no crash as before, but p5 now finishes fourth on its 69th move (fifth on its 71st before), p6 fifth on its 70th (sixth on its 72nd before), p8 (fourth before, on its 69th) sixth on its 70th and p7 seventh on its 71st (73rd before); p2, p3 and p4 finish as before and p1 is still the car running at the end, after 71 moves (73 before) -- the round-303 classification again, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before, but p8 (sixth before, on its 70th move) now finishes fourth on its 69th, p5 (fourth before, on its 69th) fifth on its 71st, p6 (fifth before, on its 70th) sixth on its 72nd and p7 seventh on its 72nd (71st before); p2, p3 and p4 finish as before and p1 is still the car running at the end, after 72 moves (71 before) -- the round-305/309 finishing order again, on a new trajectory (p7 then finished on its 73rd and p1 ran 73 moves); recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); Le Mans s2 loses a car (whole since round 296): p7 (seventh home before, on its 72nd move) now crashes on its 54th, at turn 431 ((21,136)->(18,132)), and seven finishers become six; p8 now finishes fourth on its 68th (69th before), p5 fifth on its 69th (71st before) and p6 sixth on its 70th (72nd before); p2, p3 and p4 finish as before and p1 is still the car running at the end, after 70 moves (72 before) -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); Le Mans s2 is whole again (a car short since round 326): p7, lost on its 54th move in round 326, is the car still running at the end, after 71 moves, and p1 (the car still running at the end before, after 70 moves) finishes seventh on its 72nd, so seven finishers again; p5 (fifth before, on its 69th) now finishes fourth on its 69th and p8 (fourth before, on its 68th) fifth on its 69th; p2, p3, p4 and p6 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p7 (the car still running at the end before, after 71 moves) now finishes seventh on its 71st and p1 (seventh before, on its 72nd) is the car still running at the end, after 71 moves; p2, p3, p4, p5, p6 and p8 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); seven finishers and no crash as before, but p8 (fifth before, on its 69th move) now finishes fourth on its 68th, p5 (fourth before, on its 69th) fifth on its 69th and p1 (the car still running at the end before, after 71 moves) seventh on its 72nd; p7 (seventh before, on its 71st) is the car still running at the end, after 71 moves, and p2, p3, p4 and p6 finish as before -- round 326's six finishers again, each in the same place on the same own move, with p1 and p7 as in round 328; recorded, not vetoed (AGENTS.md).
    # Round 341: re-frozen from measurement (the score's rival twin plays the rival's own gate rules).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Le Mans s2 is a new race from a new grid: seven finishers and no crash -- p1 to p7 come home in number order, on their 66th to 72nd own moves, and p8 is the car still running at the end, after 71 moves.
    ("lemans", 2): (7, 0, [66, 67, 68, 69, 70, 71, 72]),
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds); a car that crashed there now finishes (p7, lost on its 28th move since round 281, is sixth on its 82nd move).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); seven finishers and no crash as before, but p6 now finishes fifth on its 81st move (82nd before) and p7 (the car still running at the end before, after 82 moves) sixth on its 82nd, and p8 (sixth home before, on its 82nd) is the car still running at the end, after 82 moves; p1, p3, p4, p5 and p2 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before, but p5 (fourth before, on its 81st move) now finishes third on its 80th, p6 fourth on its 81st (fifth before, on its 81st), p7 fifth on its 81st (sixth on its 82nd before), p8 (the car still running at the end before, after 82 moves) sixth on its 82nd and p2 seventh on its 84th (83rd before); p4 (third before, on its 80th) is the car still running at the end, after 83 moves, and p1 and p3 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before, but p4 (the car still running at the end before, after 83 moves) now finishes third on its 80th, p5 fourth on its 81st (third on its 80th before), p6 fifth on its 82nd (fourth on its 81st before), p7 sixth on its 82nd (fifth on its 81st before) and p8 seventh on its 83rd (sixth on its 82nd before); p2 (seventh home before, on its 84th) is the car still running at the end, after 83 moves, and p1 and p3 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); seven finishers and no crash as before, but p6 (fifth before, on its 82nd move) now finishes fourth on its 81st, p5 (fourth before, on its 81st) fifth on its 82nd and p8 seventh on its 82nd (83rd before); p1, p3, p4 and p7 finish as before and p2 is still the car running at the end, after 82 moves (83 before) -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p5 (fifth before, on its 82nd move) now finishes fourth on its 81st, p6 (fourth before, on its 81st) fifth on its 81st, p8 (seventh before, on its 82nd) sixth on its 82nd and p2 (the car still running at the end before, after 82 moves) seventh on its 83rd; p7 (sixth before, on its 82nd) is the car still running at the end, after 82 moves, and p1, p3 and p4 finish as before -- the round-310 summary again (p7 then sixth on its 82nd and p8 the car running at the end, after 82 moves); recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); seven finishers and no crash as before, but p6 (fifth before, on its 81st move) now finishes fourth on its 81st, p5 (fourth before, on its 81st) fifth on its 82nd and p7 (the car still running at the end before, after 82 moves) sixth on its 82nd; p8 (sixth before, on its 82nd) is the car still running at the end, after 82 moves, and p1, p2, p3 and p4 finish as before -- the round-326 summary again, from a different classification; recorded, not vetoed (AGENTS.md).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); seven finishers and no crash as before, but p6 now finishes fourth on its 80th move (81st before), p5 fifth on its 81st (82nd before) and p8 (the car still running at the end before, after 82 moves) seventh on its 82nd; p2 (seventh before, on its 83rd) is the car still running at the end, after 82 moves, and p1, p3, p4 and p7 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); seven finishers and no crash as before, but p5 (fifth before, on its 81st move) now finishes fourth on its 81st and p6 (fourth before, on its 80th) fifth on its 81st; p1, p3, p4, p7 and p8 finish as before and p2 is still the car running at the end, after 82 moves -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); seven finishers and no crash as before, but p7 (sixth before, on its 82nd move) now finishes fifth on its 81st, p8 (seventh before, on its 82nd) sixth on its 82nd and p6 (fifth before, on its 81st) seventh on its 83rd; p1, p3, p4 and p5 finish as before and p2 is still the car running at the end, after 83 moves (82 before) -- the summary of rounds 310 and 329 again, from a different classification; recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Spa s1 is a new race from a new grid: seven finishers and no crash -- p1 wins on its 79th own move, p2 is second on its 80th, p3 third and p5 fourth on their 81st, p6 fifth and p7 sixth on their 82nd and p4 seventh on its 84th, and p8 is the car still running at the end, after 83 moves.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); six finishers and one crash (seven and none before) -- recorded, not vetoed (AGENTS.md): p7 is first on its 78th (sixth on its 82nd before); p3 is second on its 80th (third on its 81st before); p5 is third on its 81st (fourth on its 81st before); p6 is fourth on its 81st (fifth on its 82nd before); p2 is fifth on its 83rd (second on its 80th before); p4 is sixth on its 83rd (seventh on its 84th before); p8 is still the car running at the end, after 82 moves (83 before); p1 now crashes on its 29th (move 225: NW from (97,155) at v(-2,5) to (94,159) at v(-3,4)) (first on its 79th before). The race parts from round 354's on move 10 (p2's 2nd: W from (36,21) at v(0,-1) to (35,20) at v(-1,-1) rather than NW to (35,19) at v(-1,-2)).
    ("spa", 1): (6, 1, [78, 80, 81, 81, 83, 83]),
    # Round 234: re-frozen from measurement (the seal guard left the decision).
    # Round 247 (the soft rollout at one level, not two): every case below
    # re-frozen from measurement. Hungaroring s40 is whole again; Zandvoort
    # s34 loses a car. Recorded, not vetoed (AGENTS.md).
    # Round 248 (the physical world model): Hungaroring s40 loses a car again
    # and Zandvoort s34 is whole again; six cases re-frozen from measurement.
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before, but p6 (the car still running at the end before, after 127 moves) now finishes fourth on its 124th, p7 fifth on its 125th (fourth on its 124th before), p8 sixth on its 126th (fifth on its 125th before) and p2 seventh on its 128th (sixth on its 127th before); p3 (seventh home before, on its 128th) is the car still running at the end, after 127 moves, and p1, p4 and p5 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); Hungaroring s40 loses a car (whole since round 254): p3 (the car still running at the end before, after 127 moves) now crashes on its 45th move, at turn 355 ((59,117)->(61,118)) -- the cells, velocity and own move of p2's crash in the seed-12 race -- and seven finishers become six; p2 (seventh home before, on its 128th) is the car still running at the end, after 126 moves, and p1, p4, p5, p6, p7 and p8 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); Hungaroring s40 is whole again (a car short since round 326): p3, lost on its 45th move in round 326, is the car still running at the end, after 127 moves, and p2 (the car still running at the end before, after 126 moves) finishes seventh on its 128th, so seven finishers again; p1, p4, p5, p6, p7 and p8 finish as before -- the round-316 classification again, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); seven finishers and no crash as before, but p2 (seventh before, on its 128th move) now finishes fifth on its 126th, p3 (the car still running at the end before, after 127 moves) sixth on its 127th and p7 (fifth before, on its 125th) seventh on its 128th; p8 (sixth before, on its 126th) is the car still running at the end, after 127 moves, and p1, p4, p5 and p6 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); seven finishers and no crash as before, but p7 (seventh before, on its 128th move) now finishes fourth on its 124th, p8 (the car still running at the end before, after 127 moves) fifth on its 125th, p2 (fifth before, on its 126th) sixth on its 127th and p3 (sixth before, on its 127th) seventh on its 128th; p6 (fourth before, on its 124th) is the car still running at the end, after 127 moves, and p1, p4 and p5 finish as before -- the classification of rounds 305/309 and 310 again, each car on the same own move, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 345: measured again on a new grid (random starts: each car's own draw from the seed's SplitMix64 stream), the summary holds: Hungaroring s40 is a new race, seven finishers and no crash -- p1 wins on its 121st own move, p5 is second on its 122nd, p6 third on its 123rd, p7 fourth on its 124th, p8 fifth on its 125th, p2 sixth on its 127th and p3 seventh on its 128th, and p4 is the car still running at the end, after 127 moves.
    ("hungaroring", 40): (7, 0, [121, 122, 123, 124, 125, 127, 128]),
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts); a car that crashed there now finishes (p2, lost on its 57th move since round 296, is second on its 125th move).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); seven finishers and no crash as before, but p1 to p7 now finish in number order: p2 (seventh home before, on its 131st move) second on its 125th, p3 (the car still running at the end before, after 130 moves) third on its 126th, and p4, p5, p6 and p7 (second to fifth before, on their 125th to 128th) fourth to seventh on their 127th, 128th, 129th and 129th; p8 (sixth before, on its 129th) is the car still running at the end, after 128 moves, and p1 still wins on its 124th -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before, but p4, p5 and p6 (fourth to sixth before, on their 127th to 129th) now finish second to fourth on their 125th, 126th and 127th, p8 (the car still running at the end before, after 128 moves) fifth on its 128th, p2 (second before, on its 125th) sixth on its 130th and p3 (third before, on its 126th) seventh on its 131st; p7 (seventh home before, on its 129th) is the car still running at the end, after 130 moves, and p1 still wins on its 124th -- recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before, but p7 (the car still running at the end before, after 130 moves) now finishes fifth on its 128th, p8 sixth on its 129th (fifth on its 128th before) and p2 seventh on its 131st (sixth on its 130th before); p3 (seventh home before, on its 131st) is the car still running at the end, after 130 moves, and p1, p4, p5 and p6 finish as before -- the round-305/309 classification again, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); seven finishers and no crash as before, but p3 (the car still running at the end before, after 130 moves) now finishes seventh on its 130th and p2 (seventh home before, on its 131st) is the car still running at the end, after 130 moves; p1, p4, p5, p6, p7 and p8 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); Interlagos s47 loses a car (whole since round 281): p2 (the car still running at the end before, after 130 moves) now crashes on its 35th move, at turn 274 ((52,41)->(48,44)), and seven finishers become six; p3 (seventh home before, on its 130th) is the car still running at the end, after 129 moves, and p1, p4, p5, p6, p7 and p8 finish as before -- the round-296 summary again, but p2 now crashes on its 35th move (its 57th then); recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); Interlagos s47 is whole again (a car short since round 329): p2, lost on its 35th move in round 329, now finishes seventh on its 131st, so six finishers become seven; p3 is still the car running at the end, after 130 moves (129 before), and p1, p4, p5, p6, p7 and p8 finish as before -- the round-326 classification again, each car on the same own move, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Interlagos s47 is a new race from a new grid: seven finishers and no crash -- p1 wins on its 124th own move, p2 is second on its 125th, p3 third on its 126th, p5 fourth on its 127th, p4 fifth on its 129th, p7 sixth on its 130th and p8 seventh on its 131st, and p6 is the car still running at the end, after 131 moves.
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash as before: p4 is fourth on its 127th (fifth on its 129th before); p5 is fifth on its 128th (fourth on its 127th before); p6 is sixth on its 129th (the car still running at the end before, after 131 moves); p7 is seventh on its 130th (sixth on its 130th before); p8 is the car still running at the end, after 129 moves (seventh on its 131st before); p1, p2 and p3 as before. The race parts from round 353's on move 38 (p6's 5th: N from (7,92) at v(-1,-3) to (6,88) at v(-1,-4) rather than E to (7,89) at v(0,-3)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p5 is fourth on its 127th (fifth on its 128th before); p7 is fifth on its 128th (seventh on its 130th before); p8 is sixth on its 129th (the car still running at the end before, after 129 moves); p4 is seventh on its 131st (fourth on its 127th before); p6 is the car still running at the end, after 130 moves (sixth on its 129th before); p1, p2 and p3 as before. The race parts from round 354's on move 35 (p3's 5th: N from (7,88) at v(-1,-4) to (6,83) at v(-1,-5) rather than NW to (5,83) at v(-2,-5)).
    ("interlagos", 47): (7, 0, [124, 125, 126, 127, 128, 129, 131]),
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before, but p6 now finishes fifth on its 80th move (sixth on its 79th before), p7 sixth on its 81st (seventh on its 79th before) and p8 (the car still running at the end before, after 78 moves) seventh on its 81st; p5 (fifth before, on its 79th) is the car still running at the end, after 81 moves, and p1, p2, p3 and p4 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); seven finishers and no crash as before, but p5 (the car still running at the end before, after 81 moves) now finishes fifth on its 79th, p6 sixth on its 79th (fifth on its 80th before) and p7 seventh on its 80th (sixth on its 81st before); p8 (seventh home before, on its 81st) is the car still running at the end, after 79 moves, and p1, p2, p3 and p4 finish as before -- p1 to p7 home in number order again, as in round 316 (p7 then on its 79th); recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p7 now finishes seventh on its 79th move (80th before) and p8 is still the car running at the end, after 78 moves (79 before); p1 to p6 finish as before -- the classification of rounds 305/309 to 316 again (p1 to p7 home in number order, p7 on its 79th), on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); seven finishers and no crash as before, but p5 (fifth before, on its 79th move) now finishes fourth on its 79th, p6 (sixth before, on its 79th) fifth on its 80th, p4 (fourth before, on its 79th) sixth on its 81st and p7 seventh on its 81st (79th before); p8 is still the car running at the end, after 80 moves (78 before), and p1, p2 and p3 finish as before -- the round-326 summary again, from a different classification; recorded, not vetoed (AGENTS.md).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); seven finishers and no crash as before, but p4 (sixth before, on its 81st move) now finishes fourth on its 79th, p5 (fourth before, on its 79th) fifth on its 80th, p7 (seventh before, on its 81st) sixth on its 80th and p6 (fifth before, on its 80th) seventh on its 82nd; p8 is still the car running at the end, after 81 moves (80 before), and p1, p2 and p3 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); seven finishers and no crash as before, but p5 and p6 each finish one own move sooner, fifth and sixth on their 79th (80th before); p1 to p4 and p7 finish as before and p8 is still the car running at the end, after 79 moves -- p1 to p7 home in number order as before, and the round-328 classification again, each car on the same own move, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Monza s30 is a new race from a new grid: seven finishers and no crash -- p1 wins on its 78th own move, p3 and p4 are second and third on their 79th, p2, p5 and p6 fourth to sixth on their 80th and p7 seventh on its 81st, and p8 is the car still running at the end, after 80 moves.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p2 is second on its 79th (fourth on its 80th before); p7 is fourth on its 79th (seventh on its 81st before); p8 is fifth on its 79th (the car still running at the end before, after 80 moves); p5 is sixth on its 80th (fifth on its 80th before); p3 is seventh on its 81st (second on its 79th before); p6 is the car still running at the end, after 80 moves (sixth on its 80th before); p1 and p4 as before. The race parts from round 354's on move 31 (p7's 4th: E from (196,17) at v(3,-1) to (200,16) at v(4,-1) rather than SE to (200,17) at v(4,0)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); seven finishers and no crash as before: p5 is fourth on its 79th (sixth on its 80th before); p6 is fifth on its 80th (the car still running at the end before, after 80 moves); p7 is sixth on its 80th (fourth on its 79th before); p8 is seventh on its 80th (fifth on its 79th before); p3 is the car still running at the end, after 80 moves (seventh on its 81st before); p1, p2 and p4 as before. The race parts from round 356's on move 8 (p8's 1st: E from (190,17) at v(0,0) to (191,17) at v(1,0) rather than SE to (191,18) at v(1,1)).
    ("monza", 30): (7, 0, [78, 79, 79, 79, 80, 80, 80]),
    # Round 224 moved this race: still seven finishers and no crash, but the
    # car that misses out changes (car 7 finished before, car 1 finishes now)
    # and the last five finishers each take a few moves longer.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts); p8 now crashes on its 18th move -- recorded, not vetoed.
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout); a car that crashed there now finishes (p6, lost on its 18th move since round 292b, is seventh on its 120th move).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); seven finishers and no crash as before, but p3, p5, p6 and p7 keep the first four places, each one own move sooner (on their 112th to 115th), p8 (seventh home before, on its 120th) now finishes fifth on its 116th, p1 (the car still running at the end before, after 120 moves) sixth on its 118th and p2 (fifth before, on its 118th) seventh on its 119th, and p4 (sixth before, on its 119th) is the car still running at the end, after 118 moves -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before, but p2 (seventh home before, on its 119th move) now finishes second on its 114th and p4 (the car still running at the end before, after 118 moves) third on its 115th; p5, p6, p7 and p8 (second to fifth before, on their 113th to 116th) finish fourth to seventh, each three own moves later (on their 116th to 119th), and p1 (sixth before, on its 118th) is the car still running at the end, after 119 moves; p3 still wins on its 112th -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); Monaco s35 loses a car (whole since round 300a): p1 (the car still running at the end before, after 119 moves) now crashes on its 18th move, at turn 137 ((103,5)->(105,1)) -- the own move on which p8 (round 281) and p6 (round 292b) were lost here -- and seven finishers become six; p8 (seventh home before, on its 119th) is the car still running at the end, after 117 moves, and p2, p3, p4, p5, p6 and p7 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); Monaco s35 loses another car (a car short since round 328): p1, lost on its 18th move in round 328, now finishes fifth on its 117th, but p4 (third before, on its 115th move) now crashes on its 20th, at turn 156 ((108,4)->(109,2)), and p7 (sixth before, on its 118th) on its 20th too, at turn 159 ((106,3)->(107,3)) -- the corner where p1 was lost in round 328 -- so six finishers become five; p5 (fourth before, on its 116th) now finishes second on its 113th, p6 (fifth before, on its 117th) third on its 114th and p8 (the car still running at the end before, after 117 moves) fourth on its 115th; p2 (second before, on its 114th) is the car still running at the end, after 116 moves, and p3 still wins on its 112th -- recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); Monaco s35 gets a car back (two short since round 329): p4, lost on its 20th move in round 329, now finishes sixth on its 118th and p7, lost on its 20th too, is the car still running at the end, after 117 moves, but p1 (fifth before, on its 117th) now crashes on its 69th, at turn 545 ((12,109)->(11,113)), so two crashes become one and five finishers become six; p2 (the car still running at the end before, after 116 moves) now finishes fifth on its 117th, and p3, p5, p6 and p8 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); Monaco s35 is whole again (a car or two short since round 328): p1, lost on its 69th move in round 330, is the car still running at the end, after 119 moves, and p7 (the car still running at the end before, after 117 moves) now finishes sixth on its 118th, so six finishers become seven; p2 (fifth before, on its 117th) now finishes third on its 115th, p4 (sixth before, on its 118th) fourth on its 116th, p6 (third before, on its 114th) fifth on its 117th and p8 (fourth before, on its 115th) seventh on its 119th; p3 and p5 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); seven finishers and no crash as before (round 333's race, which the box loop re-froze here without a note), but p8 (fifth before, on its 116th move) now finishes third on its 114th, p1 (sixth before, on its 118th) fourth on its 116th, p2 (seventh before, on its 119th) fifth on its 117th, p4 (the car still running at the end before, after 118 moves) sixth on its 118th and p6 (third before, on its 114th) seventh on its 119th; p7 (fourth before, on its 115th) is the car still running at the end, after 118 moves, and p3 and p5 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); seven finishers and no crash as before, but p6 (seventh before, on its 119th move) now finishes third on its 114th, p7 (the car still running at the end before, after 118 moves) fourth on its 115th, p8 (third before, on its 114th) fifth on its 116th, p1 (fourth before, on its 116th) sixth on its 119th and p2 (fifth before, on its 117th) seventh on its 120th; p4 (sixth before, on its 118th) is the car still running at the end, after 119 moves, and p3 and p5 finish as before -- the finishing order of rounds 310 and 333 again, but p1 and p2 each one own move later (sixth on its 118th and seventh on its 119th then, and p4 ran 118 moves); recorded, not vetoed (AGENTS.md).
    # Round 345: measured again on a new grid (random starts: each car's own draw from the seed's SplitMix64 stream), the summary holds: Monaco s35 is a new race, seven finishers and no crash -- p1 wins on its 112th own move, p5 is second on its 113th, p8 third on its 114th, p2 fourth on its 116th, p4 fifth on its 117th, p6 sixth on its 118th and p7 seventh on its 119th, and p3 is the car still running at the end, after 119 moves.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); six finishers and one crash (seven and none before) -- recorded, not vetoed (AGENTS.md): p4 is second on its 113th (fifth on its 117th before); p5 is third on its 114th (second on its 113th before); p3 is fifth on its 117th (the car still running at the end before, after 119 moves); p7 is sixth on its 118th (seventh on its 119th before); p8 is the car still running at the end, after 117 moves (third on its 114th before); p6 now crashes on its 26th (move 206: E from (112,16) at v(1,3) to (114,19) at v(2,3)) (sixth on its 118th before); p1 and p2 as before. The race parts from round 354's on move 3 (p3's 1st: S from (94,52) at v(0,0) to (94,53) at v(0,1) rather than holding v(0,0) to (94,52)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); seven finishers and no crash (six and one before) -- recorded, not vetoed (AGENTS.md): p8 is fourth on its 115th (the car still running at the end before, after 117 moves); p2 is fifth on its 117th (fourth on its 116th before); p3 is sixth on its 118th (fifth on its 117th before); p6 is seventh on its 119th (lost on its 26th, move 206, before); p7 is the car still running at the end, after 118 moves (sixth on its 118th before); p1, p4 and p5 as before. The race parts from round 356's on move 7 (p7's 1st: E from (93,51) at v(0,0) to (94,51) at v(1,0) rather than NW to (92,50) at v(-1,-1)).
    ("monaco", 35): (7, 0, [112, 113, 114, 115, 117, 118, 119]),
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); Zandvoort s34 loses a car: p6 (seventh home before, on its 144th move) now crashes on its 33rd, at turn 262 ((51,62)->(48,66)), and seven finishers become six; p7 (the car still running at the end before, after 143 moves) now finishes fifth on its 141st, p8 sixth on its 142nd (fifth on its 141st before), and p1 (sixth home before, on its 143rd) is the car still running at the end, after 142 moves; p2, p3, p4 and p5 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); Zandvoort s34 is whole again: p6, lost on its 33rd move since round 310, is the car still running at the end, after 142 moves, and p1 (the car still running at the end before, after 142 moves) finishes seventh on its 143rd, so seven finishers again; p2, p3, p4, p5, p7 and p8 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); Zandvoort s34 loses a car again (whole since round 316): p6 (the car still running at the end before, after 142 moves) now crashes on its 19th move, at turn 150 ((59,5)->(61,1)), and seven finishers become six; p1 (seventh home before, on its 143rd) is the car still running at the end, after 142 moves, and p2, p3, p4, p5, p7 and p8 finish as before -- the round-310 classification again, but p6 now crashes on its 19th move (its 33rd then); recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); Zandvoort s34 is whole again (a car short since round 326): p6, lost on its 19th move in round 326, now finishes third on its 139th, so seven finishers again; p7 (fifth before, on its 141st) finishes fourth on its 140th, p1 (the car still running at the end before, after 142 moves) fifth on its 142nd, p4 (third before, on its 139th) sixth on its 143rd and p5 (fourth before, on its 140th) seventh on its 144th; p8 (sixth home before, on its 142nd) is the car still running at the end, after 143 moves, and p2 and p3 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p4 (sixth before, on its 143rd move) now finishes third on its 139th, p5 (seventh before, on its 144th) fourth on its 140th, p6 (third before, on its 139th) fifth on its 141st, p7 (fourth before, on its 140th) sixth on its 142nd and p1 (fifth before, on its 142nd) seventh on its 143rd; p8 is still the car running at the end, after 142 moves (143 before), and p2 and p3 finish as before -- p2 to p7 home in number order, the round-316 summary again from a different classification; recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); Zandvoort s34 loses a car again (whole since round 328): p7 (sixth before, on its 142nd move) now crashes on its 18th, at turn 143 ((57,5)->(59,1)) -- two cells west of p6's crash in round 326 (on its 19th, at turn 150 ((59,5)->(61,1))), at the same velocity -- and seven finishers become six; p8 (the car still running at the end before, after 142 moves) now finishes sixth on its 142nd and p1 (seventh before, on its 143rd) is the car still running at the end, after 142 moves; p2, p3, p4, p5 and p6 finish as before -- the round-326 classification again with p6 and p7 swapped (p7 then fifth on its 141st, p6 lost on its 19th); recorded, not vetoed (AGENTS.md).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); Zandvoort s34 is whole again (a car short since round 330): p7, lost on its 18th move in round 330, now finishes fifth on its 141st and p1 (the car still running at the end before, after 142 moves) seventh on its 144th, so six finishers become seven; p5 (fourth before, on its 140th) now finishes third on its 139th and p6 (fifth before, on its 141st) fourth on its 140th; p4 (third before, on its 139th) is the car still running at the end, after 143 moves, and p2, p3 and p8 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); Zandvoort s34 loses a car again (whole since round 331; before is round 333's race, which the box loop re-froze here without a note): p6 (fifth before, on its 141st move) now crashes on its 18th, at turn 142 ((57,5)->(59,1)) -- the cells, velocity and own move of p7's crash in round 330 (on its 18th, at turn 143) -- and seven finishers become six. It was closed out on its 14th move, at turn 110, as p7 was on its 14th in round 330: from (47,27) its one landing that clears the corner, (49,21), was held by p1, which had coasted onto it at turn 105 in both races, so it played W to v(2,-7) and (49,20) and followed round 330's p7 from there, cell for cell, into the wall (on its 12th move, at turn 94, it had coasted at v(4,-8) onto (44,34), the fastest of its three landings that clear the corner alone and the only one that leaves it a single line through it). p8 (seventh before, on its 143rd) now finishes fifth on its 141st and p1 (the car still running at the end before, after 143 moves) sixth on its 143rd; p7 (sixth before, on its 142nd) is the car still running at the end, after 142 moves, and p2, p3, p4 and p5 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); Zandvoort s34 is whole again (a car short since round 334): p6, lost on its 18th move in round 334, now finishes fifth on its 141st (it meets the corner where it was closed out, on its 14th move at turn 110, two cells further west, on (45,27) at v(3,-7), and plays S there, to v(3,-6) and (48,21)), and p7 (the car still running at the end before, after 142 moves) sixth on its 142nd, so six finishers become seven; p1 (sixth before, on its 143rd) now finishes seventh on its 143rd and p8 (fifth before, on its 141st) is the car still running at the end, after 142 moves; p2, p3, p4 and p5 finish as before -- the round-329 classification again, each car on the same own move, on a new trajectory; recorded, not vetoed (AGENTS.md).
    # Round 345: measured again on a new grid (random starts: each car's own draw from the seed's SplitMix64 stream), the summary holds: Zandvoort s34 is a new race, seven finishers and no crash -- p2 wins on its 137th own move, p4 is second on its 138th, p5 third on its 139th, p6 fourth on its 140th, p7 fifth on its 141st, p8 sixth on its 142nd and p1 seventh on its 143rd, and p3 is the car still running at the end, after 142 moves.
    ("zandvoort", 34): (7, 0, [137, 138, 139, 140, 141, 142, 143]),
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); seven finishers and no crash as before, but p2 and p4 (third and fourth before) now finish second and third, on their 79th as before, p5 (the car still running at the end before, after 80 moves) fourth on its 80th, p6 fifth on its 80th (79th before), p7 sixth on its 80th (seventh before) and p3 (second before, on its 78th) seventh on its 81st; p8 (sixth before, on its 79th) is the car still running at the end, after 80 moves, and p1 still wins on its 78th -- recorded, not vetoed (AGENTS.md).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before, but p8 (the car still running at the end before, after 80 moves) now wins on its 78th, p1 (the winner before, on its 78th) finishes second on its 80th, p2 third on its 80th (second on its 79th before), p3 fourth on its 80th (seventh on its 81st before), p4 fifth on its 80th (third on its 79th before), p5 sixth on its 80th (fourth before) and p7 seventh on its 80th (sixth before); p6 (fifth before, on its 80th) is the car still running at the end, after 80 moves -- recorded, not vetoed (AGENTS.md).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); seven finishers and no crash as before, but p4 (fifth before, on its 80th move) now wins on its 78th, p3 (fourth before, on its 80th) finishes second on its 79th, p5 (sixth before, on its 80th) third on its 79th, p2 (third before, on its 80th) fourth on its 80th, p6 (the car still running at the end before, after 80 moves) fifth on its 80th, p8 (the winner before, on its 78th) sixth on its 80th and p7 seventh on its 81st (80th before); p1 (second before, on its 80th) is the car still running at the end, after 81 moves -- the round-316 summary again, from a different classification; recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p2 (fourth before, on its 80th move) now wins on its 78th, p1 (the car still running at the end before, after 81 moves) finishes third on its 80th, p4 (the winner before, on its 78th) fourth on its 80th, p5 (third before, on its 79th) fifth on its 80th, p6 (fifth before, on its 80th) sixth on its 80th and p7 seventh on its 80th (81st before); p8 (sixth before, on its 80th) is the car still running at the end, after 79 moves, and p3 finishes second on its 79th as before -- recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); seven finishers and no crash as before, but p1 (third before, on its 80th move) now wins on its 78th, p3 finishes second on its 78th (79th before), p2 (the winner before, on its 78th) third on its 79th, p4 fourth on its 79th (80th before), p6 (sixth before, on its 80th) fifth on its 79th, p7 (seventh before, on its 80th) sixth on its 80th and p5 (fifth before, on its 80th) seventh on its 81st; p8 is still the car running at the end, after 80 moves (79 before) -- recorded, not vetoed (AGENTS.md).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); seven finishers and no crash as before, but p3 (second before, on its 78th move) now wins on its 78th, p4 (fourth before, on its 79th) finishes second on its 79th, p5 (seventh before, on its 81st) third on its 79th, p6 (fifth before, on its 79th) fourth on its 79th, p7 (sixth before, on its 80th) fifth on its 80th, p2 (third before, on its 79th) sixth on its 81st and p8 (the car still running at the end before, after 80 moves) seventh on its 81st; p1 (the winner before, on its 78th) is the car still running at the end, after 81 moves -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); seven finishers and no crash as before (round 333's race: round 331's summary from a different classification, which the box loop re-froze only in the digest below, without a note), but p2 now finishes second on its 78th move (79th before), p4 (sixth before, on its 81st) fifth on its 80th, p6 (seventh before, on its 81st) sixth on its 80th and p7 (the car still running at the end before, after 80 moves) seventh on its 81st; p8 (fifth before, on its 80th) is the car still running at the end, after 80 moves, and p1, p3 and p5 finish as before -- recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); seven finishers and no crash as before, but p3 (third before, on its 79th move) now wins on its 78th, p2 finishes second on its 79th (78th before), p1 (the winner before, on its 78th) third on its 80th, p4 (fifth before, on its 80th) fourth on its 80th, p5 (fourth before, on its 79th) fifth on its 80th, p8 (the car still running at the end before, after 80 moves) sixth on its 80th and p6 (sixth before, on its 80th) seventh on its 81st; p7 (seventh before, on its 81st) is the car still running at the end, after 80 moves -- recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Monza s145 is a new race from a new grid: seven finishers and no crash -- p1 wins and p7 is second, each on its 79th own move, p2 third on its 80th, p3, p4 and p5 fourth to sixth on their 81st and p6 seventh on its 82nd, and p8 is the car still running at the end, after 81 moves.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p1 is still first, on its 78th (79th before); p4 is second on its 78th (fifth on its 81st before); p3 is third on its 79th (fourth on its 81st before); p5 is fourth on its 80th (sixth on its 81st before); p6 is fifth on its 80th (seventh on its 82nd before); p7 is sixth on its 80th (second on its 79th before); p8 is seventh on its 80th (the car still running at the end before, after 81 moves); p2 is the car still running at the end, after 80 moves (third on its 80th before). The race parts from round 354's on move 23 (p7's 3rd: NE from (192,16) at v(2,0) to (195,15) at v(3,-1) rather than N to (194,15) at v(2,-1)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); seven finishers and no crash as before: p2 is second on its 79th (the car still running at the end before, after 80 moves); p4 is third on its 79th (second on its 78th before); p3 is fourth on its 80th (third on its 79th before); p5 is fifth on its 81st (fourth on its 80th before); p8 is sixth on its 81st (seventh on its 80th before); p6 is seventh on its 82nd (fifth on its 80th before); p7 is the car still running at the end, after 81 moves (sixth on its 80th before); p1 as before. The race parts from round 356's on move 16 (p8's 2nd: E from (192,21) at v(1,-1) to (194,20) at v(2,-1) rather than SE to (194,21) at v(2,0)).
    ("monza", 145): (7, 0, [78, 79, 79, 80, 81, 81, 82]),
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); seven finishers and no crash as before, but p8 (seventh before, on its 103rd move) now finishes sixth on its 103rd and p6 (sixth before, on its 103rd) seventh on its 104th; p1 to p5 finish as before and p7 is still the car running at the end, after 103 moves -- recorded, not vetoed (AGENTS.md).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); seven finishers and no crash as before, but p2 (seventh before, on its 104th move) now finishes second on its 103rd, p4 (the car still running at the end before, after 103 moves) third on its 103rd, p5 fourth on its 103rd (third before), p6 fifth on its 103rd (fourth before), p3 (second before, on its 103rd) sixth on its 104th and p7 (fifth before, on its 103rd) seventh on its 104th; p8 (sixth before, on its 103rd) is the car still running at the end, after 103 moves, and p1 still wins on its 103rd -- recorded, not vetoed (AGENTS.md).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); seven finishers and no crash as before, but p2 (second before, on its 103rd move) now wins on its 103rd, p3 (sixth before, on its 104th) finishes second on its 103rd, p7 (seventh before, on its 104th) third on its 103rd, p8 (the car still running at the end before, after 103 moves) fourth on its 103rd, p4 (third before, on its 103rd) fifth on its 104th, p5 (fourth before, on its 103rd) sixth on its 104th and p6 (fifth before, on its 103rd) seventh on its 104th; p1 (the winner before, on its 103rd) is the car still running at the end, after 104 moves -- recorded, not vetoed (AGENTS.md).
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); seven finishers and no crash as before (round 333's race, which the box loop re-froze here without a note), but p2 (sixth before, on its 104th move) now finishes second on its 103rd, p3 (second before, on its 103rd) third on its 103rd, p4 (seventh before, on its 104th) fourth on its 104th, p5 (third before, on its 103rd) fifth on its 104th, p6 (fourth before, on its 103rd) sixth on its 104th and p7 (fifth before, on its 103rd) seventh on its 104th; p8 is still the car running at the end, after 103 moves, and p1 still wins on its 103rd -- p1 to p7 home in number order; recorded, not vetoed (AGENTS.md).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); seven finishers and no crash as before, but p4, p5, p6 and p7 (fourth to seventh before, each on its 104th move) now finish second to fifth, each on its 103rd, p8 (the car still running at the end before, after 103 moves) sixth on its 103rd and p2 (second before, on its 103rd) seventh on its 104th; p3 (third before, on its 103rd) is the car still running at the end, after 103 moves, and p1 still wins on its 103rd -- the summary of rounds 326 and 328 again, and round 328's classification with p3 and p4 swapped (p3 then second on its 103rd, p4 the car running at the end, after 103 moves); recorded, not vetoed (AGENTS.md).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); Serpentine s38 is a new race from a new grid: seven finishers and no crash -- p1 wins on its 103rd own move, p4, p5, p6 and p7 come home second to fifth, each on its 103rd, and p2 and p3 sixth and seventh, each on its 104th, and p8 is the car still running at the end, after 103 moves.
    ("serpentine", 38): (7, 0, [103, 103, 103, 103, 103, 104, 104]),
}
VETO_NORMALIZED_SHA256 = {
    # Round 224 (rival predictor in its own lap frame): trajectory only.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); the same classification as before, a different trajectory from p4's 39th move at turn 308: every car finishes in the same place on the same own move and p1 is still the car running at the end, after 71 moves.
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); the same classification as before, a different trajectory from p7's 4th move at turn 31: every car finishes in the same place on the same own move and p1 is still the car running at the end, after 71 moves.
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); the same classification as before, a different trajectory from p5's 44th move at turn 349: every car finishes in the same place on the same own move and p7 is still the car running at the end, after 71 moves.
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 to p7 home in number order on their 66th to 72nd own moves, p8 the car still running at the end, after 71 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the same classification on the same own moves, a different trajectory from move 217 (p1's 28th: NE from (72,102) at v(2,10) to (75,111) at v(3,9) rather than N to (74,111) at v(2,9)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p3 is second on its 67th (third on its 68th before); p4 is third on its 68th (fourth on its 69th before); p5 is fourth on its 69th (fifth on its 70th before); p6 is fifth on its 70th (sixth on its 71st before); p7 is sixth on its 71st (seventh on its 72nd before); p8 is seventh on its 72nd (the car still running at the end before, after 71 moves); p2 is the car still running at the end, after 72 moves (second on its 67th before); p1 as before. The race parts from round 354's on move 2 (p2's 1st: NE from (5,40) at v(0,0) to (6,39) at v(1,-1) rather than N to (5,39) at v(0,-1)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the same classification on the same own moves, a different trajectory from move 6 (p6's 1st: NW from (6,38) at v(0,0) to (5,37) at v(-1,-1) rather than N to (6,37) at v(0,-1)).
    ("lemans", 2): 'd4db516412d039df96c7b95ed6be1e8edc57e6a065d48defcee3dd8dda2b2a48',
    # Round 279: re-frozen from measurement (four rule-conformance and correctness fixes).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 343: re-frozen from measurement (a rival whose simulated move finishes leaves the score's simulated round); seven finishers and no crash, every car in the same place on the same own move as before; the race is the round-342 race through turn 569, the first change is p2's 72nd move at turn 570 (SE instead of E).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 79th own move and p4 seventh on its 84th, p8 the car still running at the end, after 83 moves.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
    ("spa", 1): '50bed6bc80e9454c7ee6e0b7adddc5596f0d930cec464cc06977b8e494c7fc78',
    # Round 224: same finishing order and same per-car move counts, new route.
    # Round 234: re-frozen from measurement (the seal guard left the decision).
    # Round 247: re-frozen from measurement (the soft rollout at one level, not two).
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); the same classification as before, a different trajectory: every car finishes in the same place on the same own move and p6 is still the car running at the end, after 127 moves.
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves); the same classification as before, a different trajectory from p7's 3rd move at turn 23: every car finishes in the same place on the same own move and p3 is still the car running at the end, after 127 moves.
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too); the same classification as before, a different trajectory from p2's 7th move at turn 50: every car finishes in the same place on the same own move and p3 is still the car running at the end, after 127 moves.
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); the same classification as before, a different trajectory from p6's 6th move at turn 46: every car finishes in the same place on the same own move and p3 is still the car running at the end, after 127 moves.
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 121st own move and p3 seventh on its 128th, p4 the car still running at the end, after 127 moves.
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); seven finishers and no crash as before: p3 is sixth on its 127th (seventh on its 128th before); p4 is seventh on its 128th (the car still running at the end before, after 127 moves); p2 is the car still running at the end, after 128 moves (sixth on its 127th before); p1, p5, p6, p7 and p8 as before. The race parts from round 353's on move 10 (p2's 2nd: N from (86,143) at v(0,0) to (86,142) at v(0,-1) rather than holding v(0,0) to (86,143)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); seven finishers and no crash as before: p2 is sixth on its 127th (the car still running at the end before, after 128 moves); p3 is seventh on its 128th (sixth on its 127th before); p4 is the car still running at the end, after 127 moves (seventh on its 128th before); p1, p5, p6, p7 and p8 as before. The race parts from round 354's on move 3 (p3's 1st: NE from (86,142) at v(0,0) to (87,141) at v(1,-1) rather than E to (87,142) at v(1,0)).
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the same classification on the same own moves, a different trajectory from move 28 (p4's 4th: SW from (90,143) at v(2,1) to (91,145) at v(1,2) rather than S to (92,145) at v(2,2)).
    ("hungaroring", 40): 'db011d696a52cee439e5659314fbf59dbca467a784797ec9a42ab5464abdeca8',
    # Round 224: same finishing order and same per-car move counts, new route.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 291: re-frozen from measurement (the grid rule at the finish, finishing without the potential, crossings that do not finish, no field-cost veto).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); the same classification as before, a different trajectory from p7's 1st move at turn 7: every car finishes in the same place on the same own move and p3 is still the car running at the end, after 130 moves.
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); the same classification as before, a different trajectory from p6's 9th move at turn 70: every car finishes in the same place on the same own move and p3 is still the car running at the end, after 130 moves.
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy); the same classification as before, a different trajectory from p6's 8th move at turn 62: every car finishes in the same place on the same own move and p3 is still the car running at the end, after 130 moves.
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 124th own move and p8 seventh on its 131st, p6 the car still running at the end, after 131 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the same classification on the same own moves, a different trajectory from move 751 (p7's 94th: W from (100,49) at v(2,3) to (101,52) at v(1,3) rather than SW to (101,53) at v(1,4)).
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the race of the note on its finish moves above.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the same classification on the same own moves, a different trajectory from move 286 (p6's 36th: NW from (55,39) at v(-3,3) to (51,41) at v(-4,2) rather than N to (52,41) at v(-3,2)).
    ("interlagos", 47): 'e8c7aac4fd768c7b2c8ac19a1e5d01f051e21975675662d7a39e918dcbb2f87c',
    # Referee correction: turn 647 p5 N replaces an illegal NW finish;
    # every earlier move, race total and finishing place is unchanged.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy); the same summary as before (round 333's race, which the box loop re-froze here without a note), a different race from p8's 3rd move at turn 24: p7 (the car still running at the end before, after 80 moves) now finishes seventh on its 80th and p8 (seventh before, on its 80th) is the car still running at the end, after 79 moves; p1 to p6 finish as before -- p1 to p7 home in number order again, as last in round 329.
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 78th own move and p7 seventh on its 81st, p8 the car still running at the end, after 80 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the same classification on the same own moves, a different trajectory from move 447 (p7's 56th: it holds v(-1,-2) from (17,121) to (16,119) rather than E to (17,119) at v(0,-2)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the race of the summary note above.
    ("monza", 30): '677a46dc528c2ccfe6a357f87b7f86506501a8452952d3e356db33dd066194f1',
    # Round 224, the one case that changes its result: still seven finishers,
    # but car 1 finishes seventh where car 7 used to, and the race is nine
    # moves longer. The fleet cleared the change on 1460 races either side
    # (no crash moved, +19 and +133 moves in 1.85M).
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 292b: re-frozen from measurement (the chooser judges the pace landing it adds); the crash on the 18th move is now p6's, and p8, lost there since round 281, finishes sixth -- recorded, not vetoed.
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too); the same classification as before, a different trajectory from p4's 5th move at turn 36: every car finishes in the same place on the same own move and p1 is still the car running at the end, after 119 moves.
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 112th own move and p7 seventh on its 119th, p3 the car still running at the end, after 119 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the same classification on the same own moves, a different trajectory from move 423 (p7's 53rd: N from (95,65) at v(-6,4) to (89,68) at v(-6,3) rather than NW to (88,68) at v(-7,3)).
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the race of the summary note above.
    ("monaco", 35): 'c7317d3ca2b03b96d4b906c6e01643bf9d29f02f3170d8daeaefd9b51a0bedf9',
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 301a': re-frozen from measurement (the pace swap breaks only exact faithful ties).
    # Round 310: re-frozen from measurement (the danger-joint-search family deleted); identical to the round-305/309 race until p7's 11th move at turn 87.
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p2 home first on its 137th own move and p1 seventh on its 143rd, p3 the car still running at the end, after 142 moves.
    # Round 348: re-frozen from measurement (in a small group the chooser's equal forecasts go to the larger margin); the same classification on the same own moves, a different trajectory from move 402 (p2's 51st: W from (124,70) at v(8,-3) to (131,67) at v(7,-3) rather than holding v(8,-3) to (132,67)).
    # Round 354: re-frozen from measurement (place first, time second in the pace overrides and in a lost forecast's time); the same classification on the same own moves, a different trajectory from move 63 (p7's 8th: N from (26,76) at v(3,-6) to (29,69) at v(3,-7) rather than W to (28,70) at v(2,-6)).
    ("zandvoort", 34): '7f40c22c6248df55e2293195bdbb111b51d76388e7824136c52aa46fca023f21',
    # Same illegal finishing vector at turn 640; legal N preserves all counters.
    # Round 278: re-frozen from measurement (the chooser's pick stands).
    # Round 296: re-frozen from measurement (landings priced with the checkpoints they collect paid).
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time).
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy).
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals').
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 79th own move and p6 seventh on its 82nd, p8 the car still running at the end, after 81 moves.
    # Round 356: re-frozen from measurement (the room test sees rivals and walls as they are, two overrides compare plain scores); the race of the summary note above.
    # Round 358: re-frozen from measurement (who is ahead is read on the road); the race of the summary note above.
    ("monza", 145): '02802789fc5e11bff1e552de745ecc41296da7dde9c5b2fd222d7be35e655829',
    # Reject p3's wall-overlap finish at turn 819: its last two approach moves
    # and p6's nearby response move, but the full field's outcome counters do not.
    # Round 281: re-frozen from measurement (every live rival plays its scorer in the chooser's rollouts).
    # Round 300a: re-frozen from measurement (every live rival plays its scorer in every top-level rollout).
    # Round 316: re-frozen from measurement (the chooser ranks its forecasts by projected place, then time); the same summary, a different race from p5's 56th move at turn 445: p8 (the car still running at the end before, after 102 moves) now finishes seventh on its 103rd and p7 (seventh home before, on its 103rd) is the car still running at the end, after 103 moves.
    # Round 326: re-frozen from measurement (every chooser call ranks by projected place, nested ones too).
    # Round 328: re-frozen from measurement (aware's relevant rival plays its first three forecast moves by its full policy); the same summary, a different race from p7's 11th move at turn 87: p3 (third before), p5 (fifth before), p6 (seventh before, on its 104th) and p7 (the car still running at the end before, after 103 moves) now finish second to fifth, each on its 103rd move, p8 sixth on its 103rd as before and p2 (second before, on its 103rd) seventh on its 104th; p4 (fourth before, on its 103rd) is the car still running at the end, after 103 moves, and p1 still wins on its 103rd.
    # Round 329: re-frozen from measurement (a second rival in contact with the mover plays one of aware's three stronger forecast moves).
    # Round 330: re-frozen from measurement (a third rival in contact with the mover plays one stronger forecast move too).
    # Round 331: re-frozen from measurement (the relevant rival keeps its three stronger forecast moves beside the second and third rivals'); the same summary, a different race from p6's 13th move at turn 102: p1 (the car still running at the end before, after 104 moves) now wins on its 103rd, p2 (the winner before, on its 103rd) finishes second on its 103rd, p4 (fifth before, on its 104th) third on its 103rd, p6 (seventh before, on its 104th) fourth on its 103rd, p3 (second before, on its 103rd) fifth on its 104th, p5 sixth on its 104th as before and p7 (third before, on its 103rd) seventh on its 104th; p8 (fourth before, on its 103rd) is the car still running at the end, after 103 moves.
    # Round 334: re-frozen from measurement (every other live rival plays its first forecast move by its full policy).
    # Round 335: re-frozen from measurement (every rival but the relevant one plays its first two forecast moves by its full policy).
    # Round 345: re-frozen from measurement (random starts: each car's own draw from the seed's SplitMix64 stream); the new race of VETO_CASES above: seven finishers and no crash, p1 home first on its 103rd own move and p3 seventh on its 104th, p8 the car still running at the end, after 103 moves.
    ("serpentine", 38): 'd3a339ad5a46521a5630efe07371f2b57d8ace035b1cdfffe4f7554b704d302b',
}


def main() -> int:
    if not Path(bench_ai.JAR).is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")

    summaries = {}
    logs = {}
    cases = [("hungaroring", HUNGARORING_SEED), *VETO_CASES]
    with tempfile.TemporaryDirectory(prefix="ai1-private-slack-") as directory:
        bench_ai.configure_runtime(directory)
        import fixture_install
        bench_ai.JAR = str(fixture_install.install(directory, ["hungaroring", "interlagos", "lemans", "monaco", "zandvoort", "spa", "monza"]))  # frozen pre-2026-08-29 geometry
        bench_ai.set_nplayers(8)
        for kind in LABELS:
            bench_ai.set_all_to(kind)
            for track, seed in cases:
                summaries[(kind, track, seed)] = bench_ai.run_track(
                    track, timeout=1200, seed=seed
                )
                logs[(kind, track, seed)] = Path(bench_ai.LOG).read_text(
                    encoding="utf-8"
                )

    for kind in LABELS:
        actual = summaries[(kind, "hungaroring", HUNGARORING_SEED)]
        if actual != HUNGARORING_PROMOTED:
            raise SystemExit(
                f"private-slack Hungaroring seed-12 {kind} regression: "
                f"{actual}, expected {HUNGARORING_PROMOTED}"
            )

    actual_finishers = {
        kind: finishers(logs[(kind, "hungaroring", HUNGARORING_SEED)])
        for kind in LABELS
    }
    expected_finishers = {
        "AI2": HUNGARORING_PROMOTED_FINISHERS,
    }
    if actual_finishers != expected_finishers:
        raise SystemExit(
            "private-slack Hungaroring seed-12 finisher regression: "
            f"{actual_finishers}, expected {expected_finishers}"
        )
    actual_moves = {
        kind: player_moves(logs[(kind, "hungaroring", HUNGARORING_SEED)])
        for kind in LABELS
    }
    if actual_moves != HUNGARORING_ALL_MOVES:
        raise SystemExit(
            "private-slack Hungaroring seed-12 complete move-count regression: "
            f"{actual_moves}, expected {HUNGARORING_ALL_MOVES}"
        )
    # Round 215 retired the all-move comparison: its reference came from the
    # pre-promotion build under the old single-lap rules. Under checkpoints on
    # every race both builds drive different races, so a Pareto comparison
    # between them measures the rule change, not the policy.
    # Round 215 retired this check: it pinned one decision by the exact log line
    # it appears on, and with checkpoints on every race the car is somewhere else
    # by that move. The move-count pins above still hold the whole field.
    for kind in LABELS:
        digest = normalized_sha256(logs[(kind, "hungaroring", HUNGARORING_SEED)])
        if digest != HUNGARORING_NORMALIZED_SHA256:
            raise SystemExit(
                f"private-slack Hungaroring seed-12 {kind} trajectory regression: "
                f"{digest}, expected {HUNGARORING_NORMALIZED_SHA256}"
            )

    for (track, seed), expected in VETO_CASES.items():
        for kind in LABELS:
            actual = summaries[(kind, track, seed)]
            if actual != expected:
                raise SystemExit(
                    f"private-slack {track} seed-{seed} {kind} veto regression: "
                    f"{actual}, expected {expected}"
                )
            # Round 215 retired this check: it looked for one veto at one move
            # index, and the race no longer reaches that state. The digest below
            # still pins the whole trajectory.
            digest = normalized_sha256(logs[(kind, track, seed)])
            expected_digest = VETO_NORMALIZED_SHA256[(track, seed)]
            if digest != expected_digest:
                raise SystemExit(
                    f"private-slack {track} seed-{seed} {kind} champion-trajectory "
                    f"regression: {digest}, expected {expected_digest}"
                )

    # Round 345: the message named round 169's strict gain over the legacy race and the nine false-positive
    # classes, both of the races on the grids before round 345 and unchecked since round 215; it names what is
    # pinned.
    print(
        "AI1PrivateSlackRegression: OK "
        "(Hungaroring s12 pinned by summary, finishers, move counts and digest; nine more races by summary and digest)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
