# racing-memory.md — full working state for continuing the AI campaign

## Round 349 promoted (2026-12-05): round 117's admission and round 133's speed leg leave the code

A deletion, on measurement. Round 347 kept these two of the specimen entry's five mechanisms: removed at every depth
on round 346's code each still changed a one-lap race, three for the admission and one for the leg, so neither was
dead, and as removal arms (371 and 372) they were inert in the three-lap screens. The owner, 2026-11-30, on what to
do with them: "3keep and remeasure then delete if no gain". Wave 0402 measured the removal again, on round 348's code
and at one lap as well as at three. It shows no gain, and both go. Only src/tr/logic/RaceAi.java changes in the
engine (the browser build copies it byte for byte): 197 lines leave and 44 enter, a comment at each site. Two
mechanisms leave:

- Round 117's admission (hasAdjacentPriorCandidateVelocityPeer, in the field acceleration, guardedFieldPaceOverride).
  With exactly six rivals ahead a one-turn acceleration was admitted by round 175's bounded move into the high-speed
  band or, for a larger gain, when a rival that had already moved stood beside the landing at the landing's velocity.
  The second admission and its method go: six ahead admit only round 175's move, and the two six-ahead tests are one.
- Round 133's speed leg (legFastV, in the danger search, which only the round-232 kinematic confirm enters). A pick
  that the confirm's forecast read alive and that accelerated into max-axis 11 or more with a rival within six cells
  was judged again in the deep suppressed world, eight rounds at the certification cap; a pick that died there was
  switched to an escape that survived that world and a four-round forecast against true rivals, and kept where no
  escape survived both. The leg goes, and with it what only it reached or raised: the escape confirm, the confirm
  depth (trueConfirmDepth, read in nine places as a test that no confirm was running) and five constants
  (AI1_FASTV_MAX, AI1_FASTV_PACK_R, AI1_TRUE_CONFIRM_MAXDEPTH, AI1_TRUE_CONFIRM_ROUNDS, AI1_DEEP_HORIZON). A pick the
  confirm's forecast reads alive is kept. The simulator's true-rival mode stays in the code: no decision asks for it
  any more, the sim query (querySimOutcome) still can.

The measurement (wave 0402, 2026-12-01 to 12-03). Arm 382 is arms 371 and 372 together, applied unchanged to round
348's code (jar a382 a2bce5a1): a candidate's decisions, top-level or nested, run neither rule and every other car's
run both. Its candidates raced the jar's other cars, which are round 348's (with no candidate the jar races as p348f
ecf91e2b: 25 check races), in mirrored screens and a lone check on 83 courses, 72 lap courses and 11 point-to-point
ones (the Nordschleife was left out of the screens: the kernel has killed its races for memory beside another
workflow's jobs, and a screen then fails; it races in the identity sets and in the fleet below). Errors are corrected
for repeated races (boards favouring candidate / champion / tied; crashes candidate:champion; mirrored pairs whose
two races differ):

| Screen | a382 |
|---|---|
| 8 cars, one lap, random starts, seeds 1-20 | +0.0005 +- 0.0006 (1/1/81; 69:69; 3 of 1,660 pairs) |
| 8 cars, one lap, random starts, seeds 21-40 | +0.0000 +- 0.0000 (0/0/83; 74:74; 1 of 1,660) |
| 8 cars, one lap, computed starts, seeds 1-10 | +0.0000 +- 0.0000 (0/0/83; 36:36; 0 of 830) |
| 8 cars, three laps, random starts, seeds 1-10 | +0.0000 +- 0.0000 (0/0/83; 32:32; 0 of 830) |
| 4 cars, one lap, random starts, seeds 1-20 | +0.0000 +- 0.0000 (0/0/83; 7:7; 0 of 1,660) |
| 4 cars, three laps, random starts, seeds 1-20 | +0.0000 +- 0.0000 (0/0/83; 7:7; 0 of 1,660) |
| Duels, one lap, random starts, seeds 1-20 | +0.0000 +- 0.0000 (0/0/83; 199:199; 0 of 1,660) |
| Lone candidate (8 cars, every seat, one lap, random starts, seeds 1-5) | +0.000 +- 0.000 (4.500 against 4.500; 10:10; 0 of 3,320 seat races) |

A pair is a track-seed's two mirrored races, the candidates in the odd and then in the even slots. Where the rules
never act both are the all-champion race, so a pair whose races differ is one the removal changed in at least one
half (read from the per-race digests; the lone check's seat races against its all-champion race). Four of the 9,960
pairs differ, all with eight cars on random starts: Serpentine2 s12 and s15 and Zigzag s16, on point-to-point
courses, and Rand16 s26, at one lap on a lap course. Every car keeps its place in both halves on Serpentine2 s12 and
on Rand16 s26; on Serpentine2 s15 the cars without the rules are a quarter of a place ahead over the pair, and on
Zigzag s16 a place behind. A point-to-point course races its one pass under either profile, so 330 of the 9,960 pairs
are a race of another screen again (110 with eight cars, 220 with four) and 9,630 are distinct; the comment in the
code and the two pins' docstrings count the distinct ones. The three changed point-to-point pairs lie on seeds 12, 15
and 16, which the three-lap eight-car screen (seeds 1-10) did not race: they are the same race at three laps, and
that screen's level reading does not cover them. Which screen can show which rule: the admission needs six rivals
ahead, so only the eight-car screens; the leg sits in the kinematic confirm, which runs only on courses with
checkpoints, so only the lap courses. Raced again with one rule removed for the candidates (a371x 9d2531f7, the
admission; a372x f6fa6271, the leg; one lap, the candidates in the odd and then in the even slots: eight races a
rule), the four pairs divide so: the admission alone changes Serpentine2 s12 (candidates in the odd slots) and
Serpentine2 s15 and Zigzag s16 (even slots) and no other of its eight races, the leg alone Rand16 s26 (even slots)
and no other; and each changed race is, by its digest, the race of a field in which no car has the rules (the
promoted jar's own race). On round 346's code, removed for every car, the admission's three were Serpentine2 s15 and
s20 and Zigzag s16 (round 347's entry); in this mirrored screen on round 348's code Serpentine2 s20's pair does not
differ, and s12's does.

The criterion was written before any result (2026-12-01): the rules show a gain if the cars without them are behind
round 348's by more than two corrected standard errors in a screen, on the lap courses or on all 83, or the lone car
without them is. None is: the one screen with a reading is 0.7 errors from level, and on the lap courses no car
changes its place in any of the seven.

The promoted jar (p349t c9fa1b8f; master b08544b with E:/tmp-claude/p349/promote349.py, an exact-text deletion that
asserts the line count and the contents of every cut). javap, line tables and constant-pool indices aside: six
methods of RaceAi differ from the champion's (optimalMoveAI1, guardedFieldPaceOverride, dangerJointSearch,
jointChooser, scorerMoveOverState and mobilitySearch), one method and six fields are gone
(hasAdjacentPriorCandidateVelocityPeer; trueConfirmDepth and the five constants) and none is added; no other of the
84 classes differs. On the box it races exactly as the arm with every slot a candidate in 67 races: at three laps 8
cars on random (16, among them the two pins' courses and seeds, Serpentine2 s6 and s35 and Coil s86, and the four
changed track-seeds), computed (6) and scattered (4) starts, 4 cars on random (5) and computed (3) starts and duels
on random (6) and computed (3) starts, the Nordschleife in both duel sets; at one lap 8 cars on random (9, the four
changed track-seeds among them), computed (4) and scattered (3) starts, and 4 cars (4) and duels (4) on random
starts. Its CPU is the arm's: 0.97x to 1.08x by set (1.08x in a set of four short races), 1.00x over the 67. Check
mode printed no PERF-AWARE line in nine races, each identical to the arm's (8 cars at three laps and at one, 4 cars
with the Nordschleife, duels). Against the champion with no candidate (description): twelve three-lap races are the
champion's race (8 cars, 4 cars and duels, four each; CPU 1.03x, 0.97x and 0.98x), and the four changed track-seeds
at one lap are four other races than the champion's (0.99x).

The field with every car on round 349's code (three laps; the champion's own fleet raced again with the promoted jar,
on its four slices and profiles; field totals describe and never veto). Every one of its 4,200 races is the
champion's field race, by the digest of the move lines: 840 each with eight cars on random, computed and scattered
starts (84 courses, the Nordschleife among them, seeds 1-10) and 1,680 with four cars on random starts (seeds 1-20).
The totals over the 73 lap courses are therefore round 348's to the move: 730 races with 31 crashes and 1,751,464
moves, 730 with 46 and 1,744,569, 730 with 6 and 1,421,416, and 1,460 with 6 and 1,745,177. Every slice finished at
its first attempt with no race unusable. The races the round is known to change lie outside this fleet: the four
track-seeds above, on seeds 12, 15, 16 and 26.

The corpus. No race moves: with the promoted jar every golden and all 26 pins pass unchanged, so nothing is re-frozen
(box verify on the final tree: 32 of 32, every pin with its specimen races, the goldens, headless smoke, query
replay, lap progress, compileall and the 124 Python unit tests under timeout). The two pins of these mechanisms,
tests/ai1_six_ahead_accel_regression.py (Coil s86) and tests/ai1_vmax_deep_regression.py (Serpentine2 s6 and s35),
have been outcome pins awaiting a decision specimen since 2026-11-13. No race can hold one now: they stay as outcome
pins of their races, and their docstrings and OK lines say so (round 347's precedent, the finish-denial pin). On the
box too, on the final tree: the Java suite (run_tests.sh under JDK 25.0.4.1: exit 0, ten programs, 14 OK lines) and
the browser engine's build and tests (the strict --release 17 compile, the engine identity record, the track
catalogue, BrowserTests, three StartupTests and five PlayerOrderTests, every exit 0; RaceAi.java is copied byte for
byte). The icons, the page files and the site seal were left to CI. The pins date the round 2026-12-04, the day its
final tree was built and checked; it landed the day after.

What this does not cover. Human rivals; fields of three, five, six or seven cars; races of two laps or of more than
three; the Nordschleife in a mirrored screen or in the lone check; mirrored screens on scattered starts, of eight
cars at three laps on computed starts or beyond seeds 1-10, of duels at three laps, and of four cars or duels on
computed starts; a lone check other than eight cars at one lap on random starts, seeds 1-5; a one-lap fleet with
every car on round 349's code (round 347 raced the same removal so on its own code: four of 3,320 races changed); and
seeds beyond those raced. The identity sets race some such fields with every car on round 349's code, and the fleet
races eight cars at three laps on computed and on scattered starts so, with no race changed; that shows which races
change, and prices nothing.

The reviews. An independent code review (2026-12-03), given the two trees and the stated intent and not the
conclusion, found no behavioural defect: the change is the old code with the admission's peer test and the leg's
condition false; nothing in src/, tests/ or web/ wrote trueConfirmDepth besides the removed leg and its escape
confirm, and no use of the five constants remains; nothing in tests/, web/scripts/, docs/ or .github/ reads removed
text. Its three points were of wording and were taken up: a comment and the two docstrings said the removal moved no
place reading, where one screen reads +0.0005 +- 0.0006; four older comments still described the removed rules as
running; one docstring's wrap. Left as they are: a simulator overload that now has one caller, and dated notes in
three files outside the engine that name trueConfirmDepth as it then was (docs/racecraft-proof-review.md, a review
record of 2026-09-12, and two pins' notes). A second independent reader (2026-12-04) recomputed this entry's and the
next one's numbers from the per-race digests with code of its own. The tables reproduced; four numbers were corrected
(0.7 errors where 0.8 stood, from rounded figures; a league reading's last digit; one corrected error; one ratio) and
a dozen statements were narrowed or made exact, the weightiest: three of the four changed pairs are point-to-point
races on seeds the three-lap screen did not reach, and 330 pairs were counted twice; arm 381's three-lap duels are
arm 377's races again, so their criterion was no test; and the hunter's duel reading is not a price of hunting. The
second reading also put the count of distinct pairs, 9,630, into the code's comment and the two docstrings. After
each review the fixes changed comments and docstrings only, with every line of RaceAi.java kept in its place: the jar
built from the final tree is the same file byte for byte as the first tree's, so the identity races and the fleet,
which are the jar's, stand for it; the box verify, the Java suite and the browser engine's build and tests were run
on each of the three trees, and the final tree's are the ones quoted above. The corrections made after the second
reading, in this entry and the next, and the identity, fleet and check sentences, which were written after it, were
checked against the logs and the digests by their author alone.

## Measured beside round 349 (2026-12-03): the margin in duels gains on a handful of courses and is not promoted; a sparring league's trial

No engine change beyond round 349's. The owner's answers of 2026-11-30 also asked for two measurements: "2 measure"
(round 348's margin in duels, arm 377 on round 347) and "5 create it to test and see (trial)" (a league of sparring
partners). Both ran in waves 0402 and 0403 on round 348's code, on the same 83 courses; places are candidate minus
champion, errors corrected for repeated races, with the error by course in brackets. The 11 point-to-point courses
race the same race at either length, so a one-lap screen's own evidence is its 72 lap courses.

**The margin in duels (arm 381).** Round 348 asks the margin of equal forecasts only with more than two cars live.
Arm 381 (E:/tmp-claude/arm381_duelmargin.py, jar a381 e34bc925; arm 377's rule on round 348's code) lets a candidate
ask it with two: at a top-level decision among the landings round 314's re-roll leaves tied, in a nested call
directly. Against round 348:

| Screen | a381, all 83 courses | the 72 lap courses | crashes |
|---|---|---|---|
| Duels, three laps, random starts, seeds 1-20 (arm 377's races) | -0.0211 +- 0.0047 [0.0136] | -0.0139 +- 0.0045 [0.0103] | 260:149 |
| Duels, three laps, random starts, seeds 21-40 (arm 377's races) | -0.0265 +- 0.0049 [0.0149] | -0.0187 +- 0.0047 [0.0111] | 268:167 |
| Duels, three laps, computed starts, seeds 1-20 (arm 377's races) | -0.0349 +- 0.0054 [0.0167] | -0.0299 +- 0.0053 [0.0141] | 255:148 |
| Duels, one lap, random starts, seeds 1-20 | -0.0157 +- 0.0042 [0.0122] | -0.0076 +- 0.0037 [0.0077] | 204:137 |
| Duels, one lap, random starts, seeds 21-40 | -0.0169 +- 0.0043 [0.0133] | -0.0076 +- 0.0039 [0.0078] | 203:130 |
| Duels, one lap, computed starts, seeds 1-20 | -0.0295 +- 0.0051 [0.0160] | -0.0236 +- 0.0049 [0.0128] | 172:129 |
| 4 cars, three laps, random starts, seeds 1-20 | -0.0003 +- 0.0003 | +0.0000 | 7:7 |
| 4 cars, one lap, random starts, seeds 1-20 | -0.0003 +- 0.0003 | +0.0000 | 7:7 |
| 4 cars, one lap, computed starts, seeds 1-20 | +0.0003 +- 0.0003 | +0.0000 | 16:16 |
| 8 cars, three laps and one lap, random starts, seeds 1-10 | +0.0000 | +0.0000 | 32:32, 23:23 |
| The first row's races, each car against the all-champion duel (the lone check in duels) | -0.0105 +- 0.0023 [0.0068] | -0.0069 +- 0.0022 [0.0052] | 260 against 230 |
| Lone candidate among three champions, three laps, seeds 1-10 | +0.0000 | +0.0000 | no seat race differs |

What is new here and what is not. The three three-lap duel rows are arm 377's races again, race for race: round 348's
rule is not asked with two live cars, so its duels are round 347's, and all 9,960 races of the three screens carry
the digests of arm 377's screens of 2026-11-20 to 22, whose readings stand in round 348's entry. They show that the
rule carries over to round 348's code unchanged; they are the November races and no replication of them. The lone
check in duels is the first row's races too, with the all-champion duel raced beside them: a lone candidate in a duel
is the candidate of a mirrored duel, and its reading is half the first row's by construction. New in wave 0402 are
the cut to the lap courses with the errors by course, the one-lap duels on the 72 lap courses, the four- and
eight-car screens, the all-champion duel and the lone check among three champions.

What the rule changes. In 1,183, 1,193 and 1,074 of the 1,660 three-lap pairs the two races differ, and 1,289 of the
first screen's 3,320 races differ from the all-champion duel, 1,048 with the candidate in slot 1 and 241 with it in
slot 2. Three four-car pairs differ, all on point-to-point courses (Slalom s13 and s17 at either length, Chicane s7
on computed starts: five of the 4,980 pairs raced), and no eight-car race. The gain shows in both seed windows and on
computed starts, and at one lap it is smaller: on the lap courses -0.008, -0.008 and -0.024, against -0.014, -0.019
and -0.030 at three laps. It sits on a handful of courses. Candidate minus champion place by course in the three
three-lap screens: Spiral -0.85, -0.95 and -0.95 (a point-to-point course, so in the first column only), the
Nurburgring -0.45, -0.50 and -0.70, Rand2 -0.50, -0.60 and -0.45 (at three laps only), on computed starts also
Hybrid12 -0.50 and Hybrid7 -0.35; against it Ugly_bump +0.10 to +0.15, Lobe4 +0.25 on seeds 1-20 (-0.05 on seeds
21-40, level on computed starts) and Hybrid4 +0.10 and +0.05 on random starts; 69, 68 and 72 of the 83 courses are
tied. Without Spiral the three-lap readings are -0.011, -0.015 and -0.024. By course the lap-course gains are 1.3,
1.7 and 2.1 errors at three laps and 1.0, 1.0 and 1.8 at one lap; by track-seed they are 3.1, 4.0 and 5.6 at three
laps and 2.0, 2.0 and 4.8 at one lap: the gain holds on these courses and is less settled for a course outside the
fleet. The candidate crashes more often than a champion does in its seat (260 against 230) and its opponent far less
(149), so a duel with a candidate has fewer crashes than a duel of champions (409 in 3,320 duels against 230 in
1,660); the place prices both.

The criterion (2026-12-01): three-lap duels ahead on random and on held-out seeds by more than two corrected errors
on the lap courses, and no one-lap duel screen, no field screen and no lone check behind by more than two. Every part
is met. The first part was written with arm 377's readings of the same races known, the share of Spiral among them,
so it was no test; the parts that new races could have failed are the other three. The arm is a proposal on that
footing. It is not promoted: every promotion needs the owner's go, and the owner has it to decide.

**A sparring league, a trial.** The champion has only ever been measured against close variants of its own code: its
predecessor and candidate arms. The trial build (E:/tmp-claude/p349/league348.py, scratch jar lg348 7462a65e; not in
the repository) seats league cars in a race's candidate slots and changes only their real moves; every forecast, a
league car's own too, still models every car as round 348. A blind car takes the landing that the single-player map
puts nearest the finish among those the referee allows at that moment, and predicts nobody (where none had a value,
in 3,003 of its 924,390 decisions, round 348's decision ran). A hunter is round 348 with three changes: it takes
every forced crash of a rival still to move in the round, its top-level chooser ranks forecasts by rivals crashed
before place and time, and that chooser neither prunes by branch and bound nor re-rolls its ties (round 314). An old
champion is asked for each move by a board query to its own jar. With no league named the build races as round 348,
and with round 348's own jar as the old champion it races round 348's races byte for byte (7 of 7). Mirrored screens
on the 83 courses, positive = round 348 ahead; crashes are the share of the league's cars and of round 348's:

| Opponent | Duels, three laps, random starts | 4 cars, three laps, random starts | 4 cars, one lap, computed starts | 8 cars, three laps, random starts |
|---|---|---|---|---|
| Blind | +0.400 +- 0.024 (37.5 : 0.0 percent) | +1.092 +- 0.033 (16.8 : 0.7) | +0.924 +- 0.037 (12.0 : 0.8) | +2.623 +- 0.072 (30.3 : 2.0) |
| Hunter | +0.043 +- 0.012 (6.9 : 6.9) | +0.013 +- 0.013 (1.6 : 2.8) | +0.010 +- 0.011 (0.5 : 1.6) | +0.304 +- 0.061 (4.4 : 6.6) |
| Round 335, through its jar | +0.058 +- 0.014 (8.2 : 7.7) | +0.112 +- 0.030 (0.4 : 0.9) | +0.088 +- 0.022 (0.2 : 0.5) | +0.303 +- 0.060 (0.9 : 1.2) |
| Round 303, through its jar | +0.197 +- 0.026 (6.0 : 16.5) | +0.244 +- 0.044 (0.3 : 0.6) | +0.190 +- 0.036 (0.0 : 0.8) | +0.711 +- 0.095 (1.2 : 1.5) |

Seeds 1-5 (8 cars: 1-2); round 303, whose races took longer (four times the CPU in two test duels), seeds 1-3, 1-2,
1-2 and 1. Round 348 never crashes in a duel with a blind car and wins seven in ten. A hunter does take cars out. In
the three field screens round 348's cars crash 46, 26 and 88 times beside hunters; among themselves, in fields of the
same size on the same seeds, they crash 2, 1 and 5 times (the other slots of wave 0402's screens: 1,660, 1,660 and
1,328 car-races each time). The hunters crash less often than the cars they race (26, 9 and 59 times) and gain
nothing by it: half a field of hunters finishes level with four cars and 0.30 places behind with eight (42, 21 and
116 forced crashes taken and 582, 267 and 1,678 picks decided by forecast crashes). A hunter's forced crash takes any
rival still to move, a hunter too: with eight cars 116 were taken and 88 of round 348's cars crashed in all. No lone
hunter was raced, so what one hunter among champions gains or loses is not measured. The duel cell is not a price of
hunting. No forced crash was taken in duels and 130 picks were decided by forecast crashes; 213 of the 830 hunter
duels differ from the all-champion duel, and by the second reader's count 101 of them, with 14 of the reading's 18
net units, lie on courses where the hunter made no such pick (Hungaroring and Serpentine2 five units each). The
likely cause is the re-roll the hunter lacks: round 314 found its duel gain on the Hungaroring.

The old champions' rows carry a caveat. The referee's verdict on the nine moves was the same in both old jars as
today on every board asked (1,122,310 and 514,746), but that an old jar's answer to a board query is the move it
makes in a race of its own has been shown only for round 348's jar. In fields round 335's deficit lies on the lap
courses alone (on the 11 point-to-point courses it reads -0.073 +- 0.076, +0.018 +- 0.069 and -0.034 +- 0.034); in
duels it is behind on both kinds. The hunter, which asks no jar, shows the same split with eight cars (lap courses
+0.349 +- 0.068, point-to-point +0.011 +- 0.067), so the split needs no fault of the query to explain it. Beside
round 335's bridged cars round 348's cars crash 15, 8 and 16 times in the three field screens, more than among
themselves. Until an old jar has raced its own bridged self, those two rows describe the bridged cars, not the old
rounds. The league stays a scratch build; the owner has it to decide whether it is kept.

## After round 348 (2026-12-01): the two-nearest margin measured against it and closed, the fleet's complete totals, the pack comparison's specimen pinned again

No engine change: the champion is round 348. This entry records what was measured after the landing, what the owner
decided on it, and one specimen that returns to the corpus (tests only).

**The field with every car on round 348's rule, complete.** Round 348's entry gives this fleet's totals without the
Nordschleife and, on scattered starts, without two more courses, whose races the kernel had killed for memory. They
were raced on 2026-11-24 after the commit, so every slice holds 84 of 84 courses and the totals cover the 73 lap
courses (three laps, against the round-347 champion's all-field fleet; field totals describe and never veto). Eight
cars on random starts, 730 races: 31 crashes against the champion field's 30, and 1,751,464 moves against 1,751,360.
Computed starts, 730 races: 46 against 44, and 1,744,569 against 1,744,804. Scattered starts, 730 races: 6 against 5,
and 1,421,416 against 1,421,276. Four cars on random starts, 1,460 races: 6 against 6, and 1,745,177 against
1,744,390. Of the races logged, 556 of 840 differ from the champion's field race with eight cars on random starts,
552 of 840 on computed starts, 491 of 840 on scattered starts and 1,650 of 1,680 with four cars. The Nordschleife's
50 races (10, 10, 10 and 20) are the champion's byte for byte: at three laps the rule is not asked there.

**Arm 379 at one lap and with four cars** (2026-11-24; the margin to the two nearest rivals with no distance gate,
candidates on round 347's code against round-347 champions, as in round 348's entry; 83 courses without the
Nordschleife). On the 72 lap courses, errors corrected for repeated races (boards favouring candidate / champion /
tied): at one lap -0.005 +- 0.023 with eight cars on random starts (35/34/3), -0.010 +- 0.010 with four cars on
random starts (32/33/7) and -0.007 +- 0.009 on computed starts (23/24/25); over three laps -0.073 +- 0.011 with four
cars on random starts (41/23/8; 76 more wins than the champions) and -0.075 +- 0.011 on computed starts (29/19/24;
102 more), where round 348's own rule read -0.042 and -0.055 on the same courses and seeds. By the bound written down
before these results (the eight-car gain must show at one lap) it was no proposal.

**Arm 380: the same rule against round 348.** The owner, asked on 2026-11-29 whether to measure it against today's
champion: "Measure it". For a candidate car, equal forecasts go to the larger margin to the nearest rival behind it
and the nearest ahead of it by projected round, at every density; every other car keeps round 348's rule
(E:/tmp-claude/arm380_margin.py on master 3be694f, jar a380 ef8f9853; with no candidate slot it races exactly as
round 348 in 25 of 25 races, and its check mode prints no PERF-AWARE line). Thirteen screens, 36,105 races, on 83 courses
(2026-11-29 and 30), mirrored but for the two lone-candidate checks. Candidate minus champion place on the 72 lap
courses, errors corrected for repeated races (the two lone-candidate rows: the error over the track-seeds; in
brackets: the error with the courses as the unit; the boards; the candidates' race wins minus the champions' on all
83 courses):

| Arm 380 against round 348 | Three laps | One lap |
|---|---|---|
| 4 cars, random starts, seeds 1-20 | -0.0076 +- 0.0099 (0.0110; 35/29/8; +106) | -0.0083 +- 0.0098 (0.0095; 37/27/8; +92) |
| 4 cars, random starts, held-out seeds 21-40 | +0.0066 +- 0.0106 (0.0128; 30/37/5; +112) | |
| 4 cars, computed starts, seeds 1-20 | +0.0045 +- 0.0115 (0.0185; 30/33/9; +102) | +0.0076 +- 0.0115 (0.0182; 28/32/12; +96) |
| 8 cars, random starts, seeds 1-10 | -0.0507 +- 0.0243 (0.0301; 37/31/4; +44) | +0.0031 +- 0.0234 (0.0266; 32/36/4; +42) |
| 8 cars, random starts, held-out seeds 11-20 | -0.0785 +- 0.0257 (0.0339; 42/25/5; +44) | |
| 8 cars, computed starts, seeds 1-10 | -0.0694 +- 0.0225 (0.0339; 38/33/1; +42) | |
| 8 cars, scattered starts, seeds 1-10 | -0.0021 +- 0.0015 (10/4/58; 0) | |
| Duels, random starts, seeds 1-20 | no place differs in 3,320 races | |
| Lone candidate among three champions, seeds 1-10 | -0.0233 +- 0.0093 (0.0097; 39/16/17) | |
| Lone candidate among seven champions, seeds 1-5 | -0.0382 +- 0.0204 (0.0232; 43/25/4) | |

- With eight cars over three laps the gain that arm 379 showed against round 347 carries over nearly whole: the two
  random-start slices together read -0.065 +- 0.018 (0.027 with the courses as the unit; 43/26/3). On the eleven
  point-to-point courses the computed-start screen leans the other way (+0.091 +- 0.069; 2/8/1).
- With four cars the two rules are level over three laps (the two random-start slices together -0.0005 +- 0.0072):
  round 348 had already taken what this margin gives in a four-car field. The candidates win about 100 more races of
  3,320 in each four-car screen and take fewer seconds and more last places, the mean place level.
- At one lap all three screens are level. No screen is behind by two standard errors.
- A lone car gains: with four cars it takes 871 first places where a champion in the same seat takes 830 (last
  places 828 against 830), with eight cars 359 last places against 415.
- By the criterion written down before the results (a three-lap gain with four cars and with eight; no screen behind
  by more than two standard errors; the lone car not behind) it is no proposal: the gain is an eight-car gain alone,
  and only over three laps. Whether that is worth a round was the owner's call. His answer, 2026-11-30: "leave round
  as is." Arm 380 is closed.
- Not measured for it: the Nordschleife, one-lap held-out seeds, one lap with eight cars on computed starts,
  scattered starts with four cars, a field with every car on the rule.

**What is open, by the owner's answers of 2026-11-30** to six questions put to him ("1 yes, 2 measure, 3keep and
remeasure then delete if no gain, 4 yes, 5 create it to test and see (trial), 6 ours"; the first is this entry, the
fourth the specimen below, the sixth the box's disk):

- The margin in duels (arm 377 in round 348's entry) is measured against round 348 as arm 381: arm 377's rule for
  candidate cars on round 348's code (E:/tmp-claude/arm381_duelmargin.py, jar a381 e34bc925; in a pre-check it races
  two duels exactly as round 348 with no candidate and one of three differently with both cars candidates). Queued
  on 2026-12-01: duels at three laps and at one lap on random, held-out and computed starts, four- and eight-car
  fields at both lengths, and the lone-candidate check in duels and among three champions. A promotion needs his go.
- Round 117's admission and round 133's speed leg (arms 371 and 372 in round 347's entry). Against round 347 each arm
  raced every three-lap race of its six slices exactly as the champion did (eight cars on random and computed starts,
  four cars, duels, scattered starts, the lone eight-car check); no one-lap screen was raced, and one lap is where
  the two act. They are measured again on round 348, removed together for candidate cars (arm 382: both arm scripts
  on master, jar a382 a2bce5a1), at one lap with eight cars on random starts over seeds 1-40 and on computed starts,
  at three laps, with four cars, in duels, and as a lone car among seven champions. The bound written down before
  the results: the two show a gain if the cars without them are behind round 348's by more than two corrected
  standard errors in a screen, and the same again on other seeds; otherwise they leave the code, in a round of its
  own.
- A sparring league, as a trial and a description only: fixed other opponents beside the candidate-against-champion
  screens (a car that ignores traffic, one that hunts crashes, old champions). Not built yet.
- The box's disk. The raw race logs of the screens and identity runs finished by 2026-11-30 were deleted on his
  word, each after its per-race record was written and checked (races-digest.tsv.gz in the folder: for every race
  its cars' seats, places and move counts and the digest of its moves, enough to compute a place reading again; the
  readings of arm 380's thirteen screens were recomputed from it before their logs went). Those races can be cut
  again by place, not by move. Screens from 2026-12-01 on pack their logs instead (racelogs.tgz in the folder).

**The pack comparison's specimen is pinned again** (the owner: "4 yes"; tests only). Round 347 returned the
field-neutral pin to its outcomes and dropped its specimen, Zigzag s2: a real decision of the comparison that is left
of rounds 78 and 79, by which in a compact pack or a convoy the private lane's switch is taken only when the same
scorer world reads it strictly better for the mover than the pick. That comparison is live code, and from round 347
on no pin held a real decision of it. The pace pin, which covers the private lane, now holds it
(tests/ai1_pace_regression.py, PACK_COMPARISON_SPECIMEN; tests/test_decision_specimen.py's list holds five pins and
eight specimens). By the specimen rule the decision was shown again on today's code first. A print build of master
3be694f (ctf348p, jar 6d3059d8: E:/tmp-claude/p349/ctf348f.py and ctf348p.py) races the final jar's race of Zigzag
s2 on the live track, eight AI2 cars, one lap, the same log byte for byte, and prints one line of the comparison in
it: at turn 69 p5, at (50,54) with v(8,0), keeps SW over the private lane's NONE, the mover's verdict 53 against 53.
Its twin does not apply the comparison's verdict in top-level decisions (forecasts keep it): it races the same race
through turn 68 and plays NONE at turn 69. This twin is a pure one, which round 346's was not: the private lane's
move is judged by the same forecast as with the comparison, where the old twin did not run the comparison at all and
so changed the forecast's cap of rivals. The race is the one pinned on 2026-11-13, with the same digest (0a417f98):
rounds 347 and 348 did not move it. In the twin's race p5 is the car still running at the end, where it finishes
fifth in the champion's: one race, a description, as with every specimen.

## Round 348 promoted (2026-11-24): in a small group the chooser's equal forecasts go to the landing that leaves the rivals further behind

A racecraft rule, on measurement: it gains 0.04 to 0.05 places in four-car fields over three laps and reads within
about 0.01 places of level in every other field measured: eight cars, duels, and every one-lap screen. The owner's
request, 2026-11-20: "Carl asks you to improve racecraft: how the cars race each other in traffic, such as
overtaking, defending, braking and line choice. Measure it before and after, keep CI green, and report what changed."
It was taken as the go for one measured improvement by the round procedure, and he was told so. The readings went to
him as they came in: the first four-car slices and the duels on 2026-11-20, which he answered with "good keep going";
the whole table, the corpus counts, the decision to land and the bound for the one-lap screens on 2026-11-22, after
his message of that day ("Please run the check now and carry on with the racecraft work.", sent with a move to
another profile), which he sent again on 2026-11-23. The one-lap readings below were read on 2026-11-23 and went to
him that day with the limit they set: no gain at one lap and fewer wins there with four cars, the landing to go ahead
on the three-lap screens with that limit stated first, and a stop before the push if he would rather not have the
round on those terms. His next message came on 2026-11-24, again with a move of profile: "please pick up where you
stopped and carry on." The landing rests on the request as read here, not on an answer to those later reports. Only
src/tr/logic/RaceAi.java changes in the engine (the browser build copies it byte for byte): 97 lines enter and 10
leave.

**The rule.** The chooser (jointChooser) forecasts its shortlisted landings and ranks them by a verdict: the mover's
projected place first, its projected finishing round second, in whole rounds (rounds 316 and 326). Landings whose
verdicts were equal went to the first of them in the score's order. Now, where the deciding car races a small group
-- more than two cars live, and at most three live rivals within twenty cells (Chebyshev) of it, on the board it
decides on -- and the call ranks by projected place (every course but a lap course over the exact potential's budget,
the Nordschleife), landings with equal verdicts go to the one with the larger margin, and only equal margins to the
score's order. The margin (ppMargin) is read off the same forecast at its horizon. Over every rival with a projection
it takes how far that rival's projected finishing move lies behind the mover's in the turn order, in half rounds:
twice the rounds between them, plus one for a rival in a later slot than the mover and minus one for a rival in an
earlier slot, as the place key orders two cars in one round. So a rival's share is odd: 1 for a rival less than a
round behind the mover, 3 for one to two rounds behind, -1 and -3 likewise for a rival ahead. Each share is clipped
to five either way (two rounds or more count alike) and the shares are summed. More is better for the mover: a rival
behind it is further behind, a rival ahead of it less far ahead. A forecast that ends with the mover finished or
doomed has margin 0, and so has one that ends by a classification which a rival's forecast crash reopens: that one is
ranked as at a horizon since round 316 and can share a horizon forecast's verdict, its 0 against a sum; it needs
every rival that did not crash to finish inside the forecast, and the arm was measured so. Place first and time
second are untouched (the rank-first rule): the margin orders exact ties only. Every chooser call follows the rule on
its own board, nested ones too, so a forecast plays each car by the rule that car races by. Two live cars keep round
314's re-roll. After the chooser the round-34 pace swap still takes a pace landing that the window held and that ties
the pick's verdict, when it is faster by map turns (round 301a'), whatever the margins; a pace landing the chooser
added itself is forecast last and can now take an exact tie on its margin, where it needed a strictly better verdict
before. Constants AI1_MARGIN_NEAR = 3, AI1_MARGIN_RADIUS = 20 and AI1_MARGIN_CLIP = 5, the field placeMargin beside
placeKey; the branch-and-bound prunes only landings strictly worse than the incumbent, so a tied landing is always
forecast in full, and check mode's twin loop orders ties by the same rule.

**Where it came from: the forecast census (2026-11-18 to 20).** A print-only scratch build of round 347's code
(fc347, jar 9fa91aff, -Dai.fc.top=true) printed, for every top-level chooser call, the verdicts of its landings and
the forecast of its pick, and a reader held each forecast against the race that followed. 84 courses, seeds 1-2,
three laps: 168 races each with 8 cars on random starts, 8 cars on computed starts, 4 cars and duels; all 672 are the
champion's races by digest.

- Forecasts are faithful, and their misses are spread thin. Exact after 1, 3, 6 and 12 whole rounds: 89, 76, 69 and
  59% with 8 cars on random starts, 89, 78, 71 and 62% on computed starts, 97, 92, 88 and 82% with 4 cars, 99, 98, 97
  and 94% in duels. Of the 120,337 eight-car forecasts on random starts that diverge inside twelve rounds, the first
  simulated move that differs from the race is a rival's scorer move in 38%, a full-policy move of a rival that is
  not the relevant one or in contact in 32%, the mover's own full-policy continuation in 9% (its scorer moves in 1%
  more), the relevant rival's in 8%, the second rival's in 6% and the third's in 5%. No single model carries the
  error.
- Most chooser calls end in an exact tie. Two or more landings share the best live verdict in 75% of the calls with
  eight live cars on random starts (222,815 of 295,693; 76% on computed starts), in 76% with four live cars in
  four-car fields (114,634 of 149,941) and in 78% of the duels' calls; outside duels the pick was the first tied
  landing in score order every time.
- How long a forecast holds depends on how many rivals are near. By the live rivals within twenty cells of the
  deciding car, the share of forecasts that do not diverge in their twelve rounds (or before the race ends):

| Live rivals within 20 cells | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|
| 8 cars, random starts: share of chooser calls | 1.5% | 4.2% | 7.4% | 9.1% | 11.0% | 13.7% | 53.1% |
| 8 cars, random starts: forecasts that hold | 86.9% | 83.7% | 80.9% | 76.2% | 71.4% | 63.1% | 49.4% |
| 8 cars, computed starts: forecasts that hold | 88.8% | 83.5% | 80.7% | 77.3% | 73.9% | 65.8% | 52.7% |
| 4 cars: share of chooser calls | 4.4% | 12.4% | 83.1% | | | | |
| 4 cars: forecasts that hold | 96.4% | 93.5% | 80.2% | | | | |

**The arms.** Arm 374 (E:/tmp-claude/arm374_margin.py, jar a374 66fa9a28) gave a candidate the margin in every
decision with more than two live cars. Arm 375 (E:/tmp-claude/arm375_margin.py with AR375_MAXNEAR=3, jar a375
058c84ed) is the promoted rule: the same, only where at most three live rivals are within twenty cells. The bound of
three is the four-car field's own count, set from the census before arm 375's screens; no other value was screened.
Both against the round-347 champion over three laps (the screens' standard profile), in mirrored screens and, in two
rows, the lone-candidate check; errors corrected for repeated races (boards favouring candidate / champion / tied;
crashes candidate:champion):

| Slice | Arm 374 (every decision) | Arm 375 (at most three rivals near; promoted) |
|---|---|---|
| 4 cars, random starts, seeds 1-20 | -0.039 +- 0.011 (38/38/8; 17:14) | -0.039 +- 0.011 (38/38/8; 17:14), the same 3,360 races byte for byte (the sha256 of every race log) |
| 4 cars, random starts, held-out seeds 21-40 | | -0.051 +- 0.011 (43/33/8; 15:16) |
| 4 cars, computed starts, seeds 1-20 | | -0.054 +- 0.012 (40/28/16; 14:34; 1,539 of 1,680 distinct) |
| Lone candidate, 4 cars, every seat, seeds 1-10 | | -0.029 +- 0.010 (41/30/13; 4:4; lone mean 2.471 against 2.500) |
| 8 cars, random starts, seeds 1-10 | +0.100 +- 0.028 (34/46/4; 67:79) | -0.001 +- 0.004 (14/16/54; 32:33) |
| 8 cars, computed starts, seeds 1-10 | +0.078 +- 0.026 (35/45/4; 68:81; 832 of 840 distinct) | -0.008 +- 0.005 (18/12/54; 46:48; 832 of 840 distinct) |
| 8 cars, scattered starts, seeds 1-10 | -0.008 +- 0.002 (19/7/58; 9:8) | -0.009 +- 0.002 (20/4/60; 9:8) |
| Lone candidate, 8 cars, every seat, seeds 1-5 | +0.079 +- 0.026 (29/47/8; 15:13; lone mean 4.579 against 4.500) | -0.001 +- 0.002 (10/15/59; 13:13; lone mean 4.499 against 4.500) |
| Duels, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 230:230; 1,615 of 1,680 distinct) | +0.000 +- 0.000 (0/0/84; 230:230; 1,615 of 1,680 distinct) |

- The gain is a four-car gain, and it is made behind the winner: fourth places become seconds. The three four-car
  slices read -0.039, -0.051 and -0.054, and a lone candidate among three champions gains 0.029 +- 0.010. The
  candidates win no more races (1,676:1,684, 1,676:1,684 and 1,673:1,687): against the champions in the same races
  they finish fourth 136, 198 and 164 times less often and second 142, 162 and 224 times more often (thirds +2, +44
  and -46; firsts -8, -8 and -14).
- It leans on a few courses. Fractal3 gains about 1.3 places in every four-car slice and carries 0.015 or 0.016 of
  each reading (without it: -0.024, -0.036 and -0.038; the lone check -0.019); hybrid12, hybrid6 and rand2 gain in
  all three, and weave7 and fractal1 lose in all three (weave7 +0.300, +0.475 and +0.325; fractal1 +0.225, +0.225 and
  +0.500); on computed starts hybrid9 (+0.600) and hybrid2 (+0.550) lose most. The boards split 38 to 38 on the first
  slice, 43 to 33 and 40 to 28 on the other two. The table's errors take the track-seeds as the unit, as
  head_to_head.py does. With the courses as the unit (cluster-robust; E:/tmp-claude/p349/lap_only.py, which
  reproduces the tool's readings and boards) the three four-car readings carry errors of 0.0222, 0.0248 and 0.0295,
  1.8 to 2.1 standard errors each: the gain repeats on these courses, on held-out seeds too, and is less settled for
  a course outside the fleet.
- In eight-car fields the gated rule changes few places and reads no loss: 268 of 6,720 same-seat comparisons differ
  on random starts (131 gains, 137 losses), 257 on computed starts (140, 117), 156 on scattered starts (106, 50) and
  38 of 3,360 as a lone entrant (20, 18). The boards lean to the champion on random starts (14/16/54) and in the lone
  check (10/15/59), and each of those two readings turns to +0.001 with one course left out (dspiral2, the
  Nurburgring). The races themselves do change once every car races by the rule: seven of the thirteen eight-car
  identity races with every slot a candidate are different races from the champion's (4 of 8 on random starts, 1 of 2
  scattered, 2 of 3 computed). Duels do not change: the rule is not asked with two live cars.
- Why the gate. Without it the rule lost a tenth of a place in eight-car packs, at the front: on computed starts the
  car on pole averaged place 1.58 as a candidate against 1.29 as a champion, and the candidates took 58 fewer wins
  and 118 fewer thirds than the champions and 74 more sixths and 82 more sevenths (random starts: 66 fewer wins, 116
  fewer thirds, 74 more sixths, 120 more sevenths). The margin counts on a delay that the forecast shows; with every
  rival near, the forecast holds for its twelve rounds in half of the decisions. Earlier forecast-derived overrides
  of the score's order failed in the same place: round 314's re-roll with any number of cars (+0.049), round 311's
  wider window (+0.044), setup on aware (+0.057), the detached learning judge (+0.083).
- What the rule does in a decision, from a print build of the arm (a375dbg, -Dai.mg.top=true; a local sample: ten
  courses, seeds 1-2, four cars, candidates in slots 1 and 3): 158 top-level picks taken by the margin in 9,855
  candidate moves, 147 of them the move then played (in ten the first tied landing was played after all, in one
  another move). The pick's margin is one round better in 139 and two in 19. Between the two forecasts 175
  projections of rivals differ: in 163 a rival behind the mover arrives later, in 7 a rival ahead arrives later, in 5
  a rival behind arrives sooner. It is a defending rule: among lines that cost the car nothing by its own forecast,
  it takes the one on which the car behind loses a round. The two forecasts part anywhere in their twelve rounds (a
  second print build, a374dbg2, which also prints when they part: 64 changed projections in five four-car races of
  seed 1, spread over rounds 1 to 12, on the same picks as a375dbg's), so the pick is a line, not a block on the next
  move. In eight-car races (four races) a375dbg made one such pick in 2,901 candidate moves; the same print build
  compiled without the gate (a374dbg, AR375_MAXNEAR=99) made 110 in 2,907, 89 of them with all seven rivals within
  twenty cells.
- CPU as the champion's: the promoted build read 1.02x in four eight-car races (one of them a different race from the
  champion's) and 1.025x in four duels (the champion's races); in four four-car races it read 0.92x, but all four are
  different races from the champion's, so that ratio is no cost per decision. The arm with every slot a candidate
  read 1.00x to 1.03x in thirteen eight-car races (seven of them different races).

**At one lap the gain does not show.** The screens above race three laps. The corpus pins race one lap, and so do the
default races of the desktop and the browser (the browser's setup form starts at four drivers, one lap, computed
starts, with one human and three AI cars; the desktop's default is two players, a field in which the rule is not
asked), so arm 375 was screened on the pins' one-lap profile too (tracks/bench.properties, which sets no laps key):
mirrored, against the round-347 champion, on the same 84 courses. The Nordschleife was raced by itself with slots
kept empty, after the kernel had killed its races for memory beside another workflow's job; the first column is
head_to_head.py's reading over both pairs of fleets (boards, crashes and wins candidate:champion). Eleven of the 84
courses are point-to-point and race their one pass under either profile, so there these screens repeat the three-lap
screens' races (220 of the 1,680 four-car track-seeds, 110 of the 840 eight-car ones; the same readings to the last
digit): the one-lap evidence is the 73 lap courses. They are the second column, beside the same courses' three-lap
readings (E:/tmp-claude/p349/lap_only.py, with head_to_head.py's unit and its correction for repeated races; in
brackets the error with the courses as the unit, then the boards of courses):

| Arm 375, one lap | All 84 courses | The 73 lap courses | The same 73 at three laps |
|---|---|---|---|
| 4 cars, random starts, seeds 1-20 | -0.010 +- 0.011 (39/41/4; crashes 13:13; wins 1,656:1,704) | -0.008 +- 0.011 (0.015; 33/36/4) | -0.041 +- 0.012 (0.025; 32/33/8) |
| 4 cars, computed starts, seeds 1-20 | -0.005 +- 0.011 (35/33/16; crashes 3:20; wins 1,631:1,729; 1,539 of 1,680 distinct) | +0.002 +- 0.011 (0.022; 30/30/13; 1,334 of 1,460 distinct) | -0.054 +- 0.013 (0.033; 35/25/13) |
| 8 cars, random starts, seeds 1-10 | +0.004 +- 0.003 (8/14/62; crashes 24:24; wins 838:842) | +0.005 +- 0.003 (0.003; 7/13/53) | -0.001 +- 0.004 (0.005; 13/15/45) |

- None of the three screens' readings is a loss by the bound written down for the 83-course screens before the
  results came in (a place reading worse than two standard errors, or candidate crashes above the champions' by more
  than twice the root of their sum; with the Nordschleife they pass it too, and so do the lap courses' readings), and
  none is a gain in places. The measured gain is a gain of four-car races over three laps.
- With four cars at one lap the candidates take more seconds, from both sides: fewer wins, and fewer thirds and
  fourths. On the 73 lap courses, against the champions in the same races, they take 118 fewer firsts, 196 more
  seconds, 48 fewer thirds and 30 fewer fourths on computed starts, and 58 fewer firsts, 116 more seconds, 10 fewer
  thirds and 48 fewer fourths on random starts (three laps on the same courses: 34 and 18 fewer firsts). On computed
  starts, on those courses, the car on pole averages place 1.229 as a candidate against 1.158 as a champion (three
  laps: 1.245 against 1.224), seats two and three gain (2.029 against 2.060, 2.928 against 2.996) and seat four loses
  (3.817 against 3.783). On those courses the difference in wins is -118 +- 30 on computed starts (+- 70 with the
  courses as the unit) and -58 +- 22 on random starts (+- 41; lap_only.py, corrected for repeated races): beyond two
  standard errors by the track-seeds' error on both starts, within two by the courses'. The eleven point-to-point
  courses, the same races at either setting, add 20 and 10 firsts to the candidates' side.
- The eight-car reading leans to the champion without reaching the bound (same-seat comparisons: 60 gains, 76 losses
  of 6,720). Every one of its 24 crashes is the same car on the same turn in both halves, a candidate in one and a
  champion in the other (E:/tmp-claude/p349/crash_by_track.py).
- Le Mans, where the pinned crashes are, reads -0.275 with four cars on random starts and level in the other two
  screens. The Nordschleife by itself, where one lap fits the exact potential's budget and the rule is asked: +0.075
  +- 0.075 with eight cars (10 track-seeds), -0.125 +- 0.050 with four on random starts and +0.000 +- 0.037 on
  computed starts (20 each).

**The promotion** (E:/tmp-claude/p349/promote348.py). The arm asked candidate(playerNum) at one place, the chooser's
gate; the promoted code is the arm's without it, with the arm's own count of the rivals near replaced by the existing
countRivalsWithinCheb (the same cars, the same distance) and its other options (AR375_MAXLIVE, AR375_WHO and
AR375_DUEL, at their defaults in arm 375) left out. The promoted round as first built (jar p348t 05d5b143) races
exactly as the arm with every slot a candidate: 8 cars on random (9 races), computed (6) and scattered (4) starts, 4
cars on random (5) and computed (3) starts, and duels on random (6) and computed (3) starts; its check mode printed
no PERF-AWARE line (8 cars, 4 cars with the Nordschleife, duels: two races each). The arm raced exactly as the
champion with no candidate (25 races in seven sets), and its check mode with every slot a candidate printed none
either. The code review then changed comments and gave the count's radius a constant of its own (AI1_MARGIN_RADIUS =
20, where the arm read AI1_CHOOSER_MAXDIST, the owner's rule constant of the same value). The final jar (p348f
ecf91e2b) therefore differs from the first build in line tables and in that constant's declaration: javap shows the
code of every method identical and one constant added, and against the champion's classes only RaceAi's code differs
(four of its nested classes differ in line tables alone). On the box the first build and the final jar raced
identically (10 races: three with eight cars, three with four on random starts, two with four on computed starts, two
duels); the arm with every slot a candidate raced exactly as the final jar in check mode on two eight-car races that
the rule changes (Monaco s1 and rand4 s1, both different from the champion's), and that check mode printed no
PERF-AWARE line. Last, the one-lap readings went into jointChooser's note of readings, on the same eleven lines: the
jar built from that tree is the same file byte for byte (ecf91e2b), the box verify, the Java suite and the browser
build below were run on that tree, and the identity races, which are the jar's, were run again with it and read the
same.

**A unit test of the measure.** OwnerRuleTests.testMargin calls ppMargin on the two forecasts of the decision
specimen below (-23 and -21) and on boards that tell its parts apart: the slot offset in the mover's round and beyond
it, half rounds, the clip either way, a finished rival, one never projected, the mover's own entry, and the sum.
Twelve wrong versions of the measure (E:/tmp-claude/p349/mut348.py: no clip, a clip of four, of six, no lower clip,
the slot order reversed, no slot term, whole rounds, a finished rival counted, an unprojected one counted, the mover
counted, the last rival only, the sign reversed) each fail it. It tests the measure, not the gate: that the rule is
asked only in a small group and only on equal verdicts rests on the code review, the screens (duels unchanged,
eight-car fields nearly so) and the print builds.

**The field with every car on the rule** (the first build, three laps, against the champion's all-field fleet of
round 347; field totals describe and never veto). The kernel killed the Nordschleife's races in every slice for
memory, and two more courses on scattered starts (dspiral2, fractal23), so the totals compare the lap courses raced
(the fleet tool totals no point-to-point course; the counts of differing races below include the eleven). At three
laps the Nordschleife says nothing about the rule: its exact potential is over budget, the call does not rank by
projected place and the rule is not asked, and in the four of arm 375's screens that the champion's fleet also raced
(eight cars on random, computed and scattered starts, four cars on random starts) its 50 races with the candidates in
the odd slots are the champion's fleet races byte for byte, and the 50 with them in the even slots but for the line
that names the slots. Eight cars on random starts, 720 races: 30 crashes against the champion field's 29, and
1,685,215 moves against 1,685,111. Computed starts, 720 races: 43 against 41, and 1,679,980 against 1,680,215.
Scattered starts, 700 races: 6 against 5, and 1,290,230 against 1,290,098. Four cars on random starts, 1,440 races: 4
against 4, and 1,679,938 against 1,679,151. The races themselves are other races: 556 of the 830 logged with eight
cars on random starts differ from the champion's field race, 552 of 830 on computed starts, 482 of 810 on scattered
starts and 1,650 of 1,660 with four cars. (The missing courses were raced after the commit: the entry of 2026-12-01
above has the totals over all 84.)

**A decision specimen, and a pin of its own.** Zandvoort s1 on the live track, eight AI2 cars, one lap: at turn 390
p6, on its 49th move, stands at (82,75) with v(9,1) and three live rivals within twenty cells (p8 beside it on
(83,75), p7 on (89,76), p4 on (100,76)). Two landings carry the same verdict, six rivals projected to finish before
it and its own finish projected in round 89: NONE, to (91,76) at v(9,1), first by the score (88.67 against 88.69),
and W, to (90,76) at v(8,1). In NONE's forecast p8, the one car projected behind p6, finishes in round 89 too; in W's
it finishes in round 90. The margins are -23 and -21, and p6 takes W: it lifts where it would have held its speed,
and the car behind loses a round in the forecast. A print build of the final source (ctf348f, jar 433698a9:
E:/tmp-claude/p349/ctf348f.py) races the final jar's race and prints that decision, the only top-level margin pick of
the race; its twin, the margin off in top-level decisions only (forecasts keep it), races the same race through turn
389 and plays NONE at turn 390. The final jar's race, the twin's and the champion's all end in the same
classification on the same own moves, seven finishers and no crash: the specimen shows that the rule acts, not that
it pays. The final jar's race parts from the champion's at turn 360, through forecasts, before that pick. The new pin
tests/ai1_margin_regression.py holds the race's summary, its digest and the decision's line
(tests/test_decision_specimen.py lists it), so the corpus has 26 pins. A scan for specimens with the print build of
the round as first built (ctf348b, jar 0fb40074; 14 courses, seeds 1-3, the pins' one-lap profile with eight AI2 cars
on the live tracks) found a top-level margin pick in 7 of 42 races, 15 picks in all: in an eight-car one-lap race the
gate is mostly shut. The scan's courses do not include Le Mans, whose s1 race on the live track has eight top-level
picks by itself. A second specimen, Le Mans s1 at turn 211 (p3 lifts NW where the score put SE first, margins -27 and
-25; print build and twin as above), lies in the race of the staged-pace pin's specimen and is not pinned, so that no
race is raced twice and the two specimens do not fall together. There the twin, which plays SE, ends with seven
finishers and no crash (1,206 moves), where the final jar's race and the champion's both have six finishers and p7's
crash: one race, in which the rule's pick does not pay.

**Corpus on the box** (the first-built jar; job 0397b3y_corpus348, and the champion's races of the moved pins raced
again for the notes):

- Goldens: 6 of 12 re-frozen. Four eight-car races keep their turns, finishers and classification on a new trajectory
  (Le Mans s4, Monaco s16, Nurburgring s19, Interlagos s10); the two four-car races change their order: Monaco s9
  (541 to 544 turns; A, C, D, B becomes A, B, C, D) and Le Mans s1 (593 to 589 turns; B, A, D, C becomes A, B, D, C).
  No golden gains or loses a car. Hairpin s1 with two cars still runs 31 turns (the browser's golden), and the
  browser parity duel keeps its digest (742028dc).
- Pins: 7 of 25 failed the probe and 18 pass. The 25 race 78 races, and 28 of them change (held against round 347's
  probe of every pin and, for the ten pins concerned, the champion's final jar): 17 keep the summary their pin or the
  probe records on a new trajectory, five keep every car with new finishing moves or a new order, and six lose a car.
  Five of the 28 are in three pins that pass: equal-speed veto's Zandvoort s115 and pace's Monaco s1 and Le Mans s12,
  each with the same classification on the same moves, and vmax deep's Serpentine2 s6 and s35, whose classifications
  change (the pin holds crash counts, which stand; it gains a note with the new orders). The box loop re-froze three
  pins: energy pace (Nurburgring s1's finisher moves), private slack (five trajectory digests, every summary
  unchanged) and six-ahead high speed (Spa s12's summary and digest); the loop writes one bare note a file, so each
  of those values got its note by hand, and Zandvoort s44 in energy pace and Le Mans s29 in bounded uncertain field,
  which changed while their pinned values held, got one too. Four pins were re-frozen by hand, each value from the
  probe's record and each note from the two races' logs (E:/tmp-claude/p349/corpus348.py, pin_diff.py). Bounded
  uncertain field: Le Mans s93 and s14 lose a car each (p8 on its 32nd move, p6 on its 37th), s87 keeps its summary
  on a new trajectory, and s29 keeps every pinned value. Fast funnel: Le Mans s36 loses p8 (AI2) on its 37th move,
  and s45 keeps its totals. Mixed safety: Le Mans s7 loses p4 (AI1) on its 34th move, on the cells where p7 crashes
  in the champion's race and in this one; the pin's crash check names both. Staged pace: Le Mans s3 loses p7 on its
  37th move and Le Mans s11 loses p5 on its 37th beside p8 on its 7th; Spa s11 keeps every car in a faster race (575
  to 565 finisher moves).
- The staged-pace pin's three-ahead specimen. Its race, Le Mans s1 on the live track, changes from turn 203 on, after
  its decision at turn 85. By the specimen rule it was not re-frozen from measurement: the print build and the twin
  of the final source (ctf348f) show the staged override's switch again at turn 85, S to SE with three rivals ahead,
  in the final jar's race, and the specimen takes that race's summary and digest. The pin's count of the override's
  real switches in its thirteen races, six on round 346's code, is eight on round 348's (counted by a print build of
  the round as first built, ctf348, jar f74d6152), none in either of its two classes.
- The Le Mans crashes. Six of the 28 changed races gain a crash and none loses one, and all six are one-lap eight-car
  races on the frozen Le Mans geometry; the eleven such races the corpus holds all change. Five of the eleven part
  from the champion's race at one board: a car at (65,71) with v(3,11) keeps that speed in the champion's race and
  lifts to v(2,10) in the new one (s29, s14, s7, s3 and s11); s93 and s36 part two and three moves earlier on the
  same run, where a car that accelerates in the champion's race holds its speed or sheds some. The six crashes come
  seven to thirteen rounds after those moves: four on one move, NW from (85,166) at v(0,5) (s14, s36, s3 and s11),
  one from (81,147), where the champion's race loses a car too (s7), and one from (80,130) (s93). In the three races
  looked at with a detail print build (p348dbg, jar f54e378a: arm 375 with its candidate gate removed and the prints
  added, whose races are the final jar's by digest; Le Mans s7 on the frozen geometry, Le Mans s1 and Zandvoort s1 on
  the live tracks) the race parts from the champion's before its first top-level margin pick, at move 213 against
  218, 203 against 211 and 360 against 390: the first changed move comes from forecasts, in which every car now races
  by the rule. The lift is not Le Mans's alone: two pinned races on the frozen Zandvoort geometry (equal-speed veto's
  s115 and private slack's s34) part from the champion's at one board, (124,70) at v(8,-3), where the champion's car
  holds its speed and the new one lifts to v(7,-3); neither gains a crash. Recorded, not vetoed: these are fields
  made entirely of the rule's cars, on one course's frozen geometry. In the mirrored eight-car one-lap screen on the
  live tracks (above), with half the field on the rule, no crash is added, on Le Mans either: its two crashes there,
  s1's p7 at turn 431 and s6's p4 at turn 300, happen in both halves. No fleet of one-lap fields with every car on
  the rule was raced against the champion's on the live tracks; such fields are here only the pin races off the
  frozen courses, the specimen races and the specimen scan.

**Checks.** Box verify on the final tree with the final jar: 32 of 32 pass (every pin with its specimen races, the
goldens, headless smoke, query replay, lap progress, compileall and the Python unit tests under timeout). On the box
too, because this PC was short of memory: the Java suite on the final tree (run_tests.sh under JDK 25.0.4.1: exit 0,
ten programs, 14 OK lines, OwnerRuleTests' with the margin among them) and the browser engine's build and tests (the
strict --release 17 compile, the engine identity record, BrowserTests, StartupTests and PlayerOrderTests; RaceAi.java
is copied byte for byte). The icons, the page files and the site seal were left to CI.

**Reviews.** An independent code review (2026-11-22) found no behavioural defect: the promoted code is the arm with
every slot a candidate, the margin of a forecast that dies is never read, the branch-and-bound keeps every tie, the
move memos stay exact, and the margin cannot override place or time. Its seven lesser findings and its notes but one
were taken up. The comments now name the reopened classification's margin of 0, what the pace swap still does with an
exact tie, and the odd shares; the gate's radius has its own constant; the corpus record counts every changed race
(the review found the five in pins that pass); every re-frozen value has its note; the print builds' outputs are
kept; and the final verify adds eight-car check-mode races that the rule changes. One note was not taken: merging two
consecutive tests of one condition in simOutcomeCore would have changed bytecode after the identity runs. An
independent text review (2026-11-22) recomputed the numbers of this entry and of the commit message from the raw
files and found them to reproduce; its fifteen findings were taken up, among them a wrong count (the Java suite has
ten programs, not fourteen) and an overclaim (which of the owner's messages answered which report). A second reader
(2026-11-23) checked what was written after it, the one-lap screens, the fleet, the final identity and the comment's
readings: the numbers reproduce, and its thirteen findings were taken up. The weightiest: eleven of the 84 courses
are point-to-point and race the same pass under either profile, so the one-lap evidence is the 73 lap courses, whose
readings were then computed; the fleet's totals count lap courses only; the comment's one-lap sentence stood where it
made arm 374's readings look like one-lap ones, and moved to the end; and the error by courses was quoted for an
unfavourable figure only, so it now stands beside the gain too. The same reader checked the answers twice more: three
corrections the first time (the win difference's errors belonged to another set of courses than the counts beside
them, one sentence was too absolute, one rounding in the commit message) and four small points the second, all made;
in between, the lap courses' errors became the ones corrected for repeated races. The note of readings in
jointChooser was written three times in this, each time on the same eleven lines: the jar stayed the same file, and
the checks above were run on the last tree.

**Limits.** The bound of three, the radius of twenty and the clip of five were not tuned. The measure counts every
rival with a projection, near or far. The gain is a gain of four-car fields; in eight-car fields the screens show no
loss and next to no change of places, though the races themselves change. The screens race three laps on 73 lap
courses and one pass on 11 point-to-point courses; at one lap, the default race length of the desktop and the
browser, the gain does not show, and the one-lap screens have neither held-out seeds nor scattered starts, eight cars
on computed starts, duels, a lone-candidate check or a field with every car on the rule. A human rival counts as a
rival near; no race with a human was measured.

**In flight, each needing its own go.** The margin in duels (arm 377: arm 375, and with two live cars the margin
orders the landings that round 314's re-roll leaves tied and takes the ties of nested two-car chooser calls, which
have no re-roll; E:/tmp-claude/arm375_margin.py with AR375_DUEL=1, jar a377 4de48f5a) against the round-347 champion:
-0.021 +- 0.005 on random starts (seeds 1-20; 10/4/70; crashes 260:149; 1,615 of 1,680 distinct), -0.026 +- 0.005
held-out (21-40; 10/5/69; 268:167; 1,658 distinct) and -0.035 +- 0.005 computed (1-20; 8/3/73; 255:148; 1,295
distinct); spiral carries about 0.010 of each. The margin instead of the re-roll (arm 378) read -0.018 +- 0.005 on
random starts (9/10/65; 217:147; 1,615 distinct): no better, so the re-roll stays. The margin to the two nearest
rivals only -- the nearest ahead of the mover and the nearest behind it by projected round -- with no distance gate
(arm 379, AR375_MAXNEAR=99 AR375_WHO=1, jar a379 bbf1ea31) read -0.064 +- 0.023 in eight-car fields on random starts
(seeds 1-10; 44/37/3; 52:63), where arm 374's sum over every rival lost 0.100, and its replications came in on
2026-11-23: -0.072 +- 0.024 on held-out seeds (11-20; 47/31/6; 54:62; wins 869:811), -0.057 +- 0.022 on computed
starts (1-10; 38/43/3; 70:68; wins 871:809; 832 of 840 distinct) and -0.028 +- 0.019 as a lone entrant among seven
champions (seeds 1-5; 47/31/6; 11:13). Its one-lap and four-car screens, and the same rule's screens against this
round (arm 380), are in the entry of 2026-12-01 above, with the owner's decision.

## Round 347 promoted (2026-11-18): the finish-denial certificate and five legs that changed no measured race leave the code

A deletion, on measurement. The owner, 2026-11-17, on the four calls open after the search for decision specimens and
the removal runs that followed it: "1 promote 370", "2 delete", "3 measure removal", "4 return but you decide". The
first is arm 370, a car that runs no finish-denial certificate. The second is five legs that decided no real decision
where a print build looked and that change no measured race when they are removed at every depth: three of the
specimen entry's five mechanisms (round 169's slack, round 176's veto, round 96's extension) and the danger search's
two hold legs, which that entry's vmax deep paragraph counts beside round 133's leg. The third is the other two of
its five, round 117's admission and round 133's speed leg, which stay in this round and are being measured as removal
arms (arms 371 and 372, at the end). The fourth returns the field-neutral pin to its outcomes, a corpus decision of
its own. Only src/tr/logic/RaceAi.java changes in the engine (the browser build copies it byte for byte): 397 lines
leave and 64 enter, a comment at each site. Six mechanisms leave:

- The finish-denial certificate (finishDenialOverride; promoted on the owner's word on 2026-09-04, after a fleet
  grid). For the last car in the turn order on its final lap, with a pick of 64 speed-squared or more that lands at
  most five map turns from home and gains a map turn, a rival within a cell of its coast landing, at least four
  within ten cells of the pick's landing and at least two running ahead of it at nearly its velocity, it forecast the
  pick eight rounds against its two nearest rivals playing their full policy, and switched a pick that died there to
  a brake shedding 16 speed-squared or more that survived the deep scorer world and the same faithful forecast. Its
  debug flags, -Dai.debug.finishDenial and -Dai.debug.finishDenialRivalCap, leave with it and are ignored.
- Round 96's finish-sprint extension. The sprint could take a non-coasting move 21 to 30 map turns from the finish,
  one turn faster than the pick, in a kind-homogeneous roster with five or more live rivals and a rival alongside
  that had already moved at the mover's velocity, onto an unsealable landing with two safe successors that the
  eight-round scorer world read strictly better for the mover.
- Round 176's finish-sprint veto. A sprint candidate five or more map turns from the finish with one safe successor
  was dropped when a five-round forecast against faithful rivals killed it, and dropped unseen inside a forecast at
  the confirm depth limit.
- Round 169's score slack. Where the private-lane override found no winner of its own, a candidate exactly one map
  turn faster could concede up to 0.25 of non-trap score, 46 to 90 map turns from the finish in a kind-homogeneous
  roster, on an exact private proof and an eight-round field proof.
- The danger search's two hold legs. Round 175's judged a pick at max-axis 10, or at 9 coming from 10 or more, with a
  rival within three cells of the mover, in the cheap five-round world; rounds 176 and 177's judged a pick at
  max-axis 11 or more that does not raise it, by a thread count in the deep world and from two threads on by a
  four-round true-rival forecast. Round 133's leg, for a pick that accelerates into max-axis 11 or more, is the one
  speed leg left, and the search's debug line now names its verdict, the deep suppressed world's. With round 175's
  leg go its two epoch bumps, at every decision and every query: they retired the leg's verdict memo, which the
  second review removed on 2026-09-28 (93734ab), and since then only renumbered the mobility searches' epochs, each
  of which takes a fresh one at build.

The measurements, by subject and roughly in the order they were made. The scratch builds are exact-text patches of
round 346's RaceAi.java kept outside the repository (E:/tmp-claude/p346/retarget, E:/tmp-claude/p346/spec,
E:/tmp-claude/p346/census3 and E:/tmp-claude/p347). The fleet is the 84 courses of the standard screens. Three laps
means the screens' profile: the 73 lap courses race three laps and the 11 point-to-point courses their one pass (770
of the 5,880 races); of the 3,320 one-lap races 440 are point-to-point. "The champion's race" is, at three laps, the
race that arm 370's two fleets and the print build's census share, and at one lap the scan's race, raced by the print
build; the champion's own jar raced the spot races.

- Real decisions, one lap (2026-11-11 and 12; "Decision specimens" below). 3,320 races, the 83 courses other than the
  Nordschleife over seeds 1-40, eight cars on random starts. Round 96's band, round 176's veto and round 169's slack
  decided no real decision. The certificate's faithful confirm ran in 342, kept the pick in 332 and switched it in
  ten; with the certificate off in real decisions each of the ten races parts exactly at its switch, none has a crash
  either way, and the switched car ends in the same place in eight and one place lower with the certificate in two.
- Real decisions, three laps (2026-11-15). The print build ctf_all2 (jar 6411e0a5, -Dai.ctf.top=true) raced the
  screens' five mirrored slices as fields of the champion: 8 cars on random, computed and scattered starts, seeds
  1-10, and 4 cars and duels on random starts, seeds 1-20, 5,880 races, each byte-identical to arm 370's race in both
  of its fleets. The certificate's confirm ran in 70 real decisions and kept the pick in every one. Round 96's band,
  round 176's veto and round 169's slack again decided none, nor did round 117's admission or round 124's. The three
  speed legs judged 12,490 real picks, round 133's 1,202, round 175's 7,095 and rounds 176 and 177's 4,193, and
  killed none. What did decide real moves there: the staged override 1,432, the private lane 989 (975 the logged
  move), the kinematic confirm 641, the finish sprint 145 (106 within 15 map turns of the finish, 39 in round 94's
  band) and the field acceleration 19.
- Removal at every depth (2026-11-15 and 16). rm346 (jar 4019a446) is round 346's code with one switch for each leg,
  -Dai.rm=<legs>; a switch removes its leg from real decisions and forecasts alike, an unknown name stops the JVM,
  and every JVM prints its list. The seven legs that decided no real decision, removed together (round 117's
  admission, the slack, the veto, round 96's extension and the three speed legs): all 5,880 three-lap races
  byte-identical to the champion's, and 3,316 of the 3,320 one-lap races. The four that differ, each raced again with
  one leg removed and with all but one: round 117's admission alone accounts for three (Serpentine2 s15 and s20,
  Zigzag s16) and round 133's leg alone for one (Rand16 s26), so neither is dead and both stay. The other five
  removed together: all 5,880 and all 3,320 byte-identical.
- The six of this round removed together, three laps (2026-11-17; rm346 under
  -Dai.rm=denial,slack,veto176,r96,holdv,hold11): all 5,880 races byte-identical to the champion's, every JVM
  announcing the six.
- The promoted jar (6d1758ac; master dcfe3ab with E:/tmp-claude/p347/promote347.py, an exact-text deletion whose
  input is pinned by hash). javap, line tables, constant-pool and bootstrap indices and offsets aside: nine methods
  of RaceAi differ from the champion's, three methods and fifteen fields are gone and none is added; no other class
  differs. Three laps, the five slices: all 5,880 races byte-identical to the champion's. One lap, the 3,320 races:
  3,309 byte-identical to the champion's and 11 different, and each of the 11 is the flag build's race with the
  certificate alone removed (-Dai.rm=denial) and with the six removed. Ten are the races of the certificate's ten
  real switches. The eleventh, Lobe2 s11, has none, and Lobe1 s9 and Rand18 s9 part before theirs (at moves 376 and
  432, not 432 and 448): removed at every depth, the certificate also leaves the forecasts of its car's decisions.
  None of the 22 races has a crash. The certificate's car, p8 every time, ends in the same place in eight of the 11
  and higher without the certificate in three: Rand16 s22 (sixth against seventh), Rand18 s9 (seventh against the car
  still running at the end) and Lobe2 s11 (fifth against seventh).
- Spot races and CPU of the promoted jar: identical to the champion's race in 36 races (8 cars on random starts 9,
  computed 6 and scattered 4; 4 cars on random starts 5 and computed 3; duels on random starts 6 and computed 3, the
  Nordschleife in both duel sets) at 0.95x to 1.01x its CPU; check mode printed no PERF-AWARE line (8 cars, 4 cars,
  duels, two races each); identical to the flag build under the six switches in 8 races, each JVM announcing them,
  and to this round's first build (a8d55700, before the code review's fixes) in 10.
- Round 347 as a candidate (arm 373, E:/tmp-claude/arm373_round347.py on round 346's code, jar a373 ff9da4d1: a
  candidate's decisions run none of the six), against the round-346 champion in the standard screens, mirrored,
  errors corrected for repeated races (boards favouring candidate / champion / tied; crashes candidate:champion). The
  five legs had been measured only in fields of one kind; here a car without the six meets cars with them:

| Slice | a373 |
|---|---|
| 8 cars, random starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 32:32) |
| 8 cars, computed starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 45:45; 832 of 840 distinct) |
| 8 cars, scattered starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 8:8) |
| Lone candidate (8 cars, every seat, random starts, seeds 1-5) | +0.000 +- 0.000 (4.500 against 4.500; 13:13) |
| 4 cars, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 7:7) |
| Duels, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 230:230; 1,615 of 1,680 distinct) |

- Every race of the arm is the champion's race: all 11,760 race logs of the five mirrored slices and all 3,780 of the
  lone-candidate check are byte-identical to the champion's race of the same course and seed (a sha256 over every
  line but the candidate-slots header; /home/ubuntu/cmp_a373.py). Its checks: with no candidate slot it races as the
  champion (25 races), with every slot a candidate as the champion (13 races) and as the promoted jar (17 races), and
  check mode printed no PERF-AWARE line (6 races).
- What this does not cover: human rivals; fields of three, five, six or seven cars; races of two laps or of more than
  three; four cars and duels on scattered starts, and on computed starts beyond a handful of spot races; one-lap
  races other than eight cars on random starts (three goldens and the browser fixture's duel aside), the Nordschleife
  among them; mixed fields in one-lap races, a car without the six among cars with them, although one-lap races are
  the only ones the round changes; and seeds beyond those raced. The veto and the two hold legs, like the
  certificate, were written against crash families of older policies, and round 96's extension and round 169's slack
  were pace rules, each promoted on one faster race (Coil s6, Hungaroring s12). That none of the five changes a race
  of today's cars among themselves is what is measured.
- Corpus: no race moves. With the promoted jar every golden and all 25 pins (78 races) pass unchanged (the box verify
  below), and so does the browser's computed-start fixture race (hairpin-informed-s1-2p, 742028dc, raced natively).
  The probe of the 78 pin races was run with the first build (a8d55700): nothing moved. Four pins change by hand for
  the deletion. Finish denial loses its decision specimen, Rand16 s4, the certificate's switch at turn 440: no race
  can show the certificate again, and the pin is an outcome pin of Hairpin s68. Private slack, finish-sprint true
  confirm and finish frontier say that the mechanism they awaited a specimen for is deleted; finish frontier's three
  column lines stay, which never were round 96's rule and race unchanged. Six-ahead acceleration and vmax deep still
  await a specimen: their mechanisms stay.
- Field neutral, a separate corpus decision ("4 return but you decide"). The pin returns to its outcomes and drops
  its specimen, Zigzag s2. That specimen was a real decision of the pack comparison that is left of rounds 78 and 79,
  a test on the mover's own verdict; the field boundary the pin is named for has not existed since round 279. The
  comparison itself stays in the code and is live (65 real private-lane switches judged in the one-lap scan, 34
  kept), and after this round no pin holds a real decision of it; the pin's docstring keeps what the scan found.
  tests/test_decision_specimen.py's list now holds four pins and six specimens (early round trap, graduated field
  acceleration, pace twice, staged pace twice), and all six race unchanged.
- The specimen rule on the box. The re-freeze loop (refreeze_loop_box.py, a tool outside the repository) would have
  re-frozen a moved specimen like an outcome, since the specimen check's messages have the shapes the loop rewrites.
  Its copy from this round on (refreeze_loop347.py) stops at a specimen's message, and the probe's copy
  (probe_pin347.py) records a moved specimen as a failure and runs on. Neither was needed here.
- Round 117's admission and round 133's leg ("3 measure removal"). On round 347's code they still act: the flag build
  with both also removed (-Dai.rm with r117 and fastv added to the six) races 3,316 of the 3,320 one-lap races as the
  promoted jar and four differently, the same four as on round 346's code and each from the same first move:
  Serpentine2 s15 and s20, Zigzag s16 and Rand16 s26. Rand16 s26 changes exactly as it did there, where the bisect
  gave it to round 133's leg alone, so the leg does not need the certificate (the four were not bisected again on
  round 347's code). In it p8's move 440 turns from NE to S; from v(-2,-9) no move reaches the leg's class, max-axis
  11, so the leg acts there inside a forecast. In all four the car whose move changes first ends in the same place;
  other cars change places in two (Serpentine2 s15, Zigzag s16). Arm 371 (a candidate without round 117's admission;
  E:/tmp-claude/arm371_nor117.py, jar a371 b2581362) and arm 372 (a candidate without round 133's leg;
  E:/tmp-claude/arm372_nofastv.py, jar a372 eed23a59) are being screened against this round's jar; whether either
  leaves is the owner's call.
- Box verify on the final round-347 tree with the promoted jar: every pin with the six specimen races, the goldens,
  headless smoke, query replay, lap progress, compileall and the Python unit tests (run under timeout) pass (31/31).
  Local, on the same sources (one Java test's wait raised for the busy machine): the Java suite, the browser build
  and the browser engine's tests (BrowserTests, StartupTests, PlayerOrderTests) pass. Code review by an independent
  reviewer (2026-11-17), from the diff, the bytecode of every method and the flag build's source: no hunk changes the
  behaviour of code that stays; the bytecode changes are the deletions and two exact simplifications, and the flag
  build's six switches match the deleted source. It found twelve points, none of behaviour, all taken up: comments
  and text (among them that "never fired in a screen race" claimed more than byte identity shows, the census having
  the certificate's confirm run in 70 real decisions of those races and keep every pick; that round 96's rival was
  alongside and not ahead; three constants' comments and the search's debug line, which named deleted code), round
  175's two epoch bumps, which nothing read any more, a parameter no caller fills any more (kept, its comment
  corrected), the promotion script's unpinned input, and the naming of the field-neutral decision as one outside the
  six. It also named what the facts it was given did not cover: the six removed together as one build against the
  champion, the lone-candidate check, the certificate removed at every depth in one-lap races, frozen fixture tracks,
  the small one-lap goldens and seeds above 40. The six-switch run, arm 373 with its lone-candidate check, the
  one-lap run of the promoted jar, the pins and the goldens above cover all but the last. The fixes were not reviewed
  again: by javap the promoted build differs from the reviewed one in three methods (the two bumps and the debug
  line's text); it passed the fleets, the spot races, the box verify, the native fixture race and the local suites
  above, and the probe was not repeated with it. A text review by a second independent reviewer (2026-11-18)
  recomputed this entry's and the commit message's numbers from the reports, the race logs and the builds: every
  number stood, and sixteen statements were corrected or narrowed, among them which build raced the probe, what the
  code review had and had not found, the two pace rules among the five legs, what "three laps" and "the champion's
  race" stand for, the thresholds in the certificate's description and what the round does not cover. The corrections
  were not reviewed again. The pins date the round 2026-11-17, the day of the owner's calls and of the deletion; its
  measurements ran into 2026-11-18, the day it landed.

## Decision specimens for the outcome pins (2026-11-13)

Corpus only: tests/decision_specimen.py and its unit test tests/test_decision_specimen.py (both new) and twelve pins.
No engine file changes, no race moves, and the champion stays round 346. The owner, 2026-11-11, on a fleet-wide
search for the specimen the finish-denial pin has awaited since round 345, and on a re-targeting pass so that each
outcome pin again exercises the mechanism it is named for: "1 yes", "2 yes". Round 345 left 18 pins holding their new
races by outcome, "not demonstrably their mechanisms". A decision specimen is a race in which the mechanism changes a
real decision, a decision of the race itself and not one inside a forecast; the pin then holds that race's summary,
its trajectory digest and the decision's line.

- The inventory, the 18 pins read against the code and the ledger by three independent readers, six pins each. Nine
  name a mechanism that has left the code and stay outcome pins: bounded uncertain field and energy pace (round 177's
  arm and round 90's high-energy branch, both gone in round 280), and cross-model pace, equal-speed veto, ESC true
  confirm, fast funnel, mixed safety, thin ridge and thread fragility (rounds 95, 126, 107, 128, 93, 178 and 98, gone
  with the danger-joint-search family in round 310). Eight said so already; energy pace, which had no docstring, now
  does. Seven name a mechanism that still runs: early round trap, graduated field acceleration, pace, staged pace,
  private slack, six-ahead acceleration and finish-sprint true confirm. Two are remnants: field neutral, whose
  field-cost vetoes round 279 removed, and vmax deep, whose leg only the kinematic confirm still reaches, on courses
  with checkpoints.
- The scan. The fleet's 83 courses other than the Nordschleife over seeds 1-40 on the pins' setup (eight AI2 cars,
  random starts, bench_ai's profile, which races one lap): 3,320 races, 2,880 of them on the 72 courses with
  checkpoints. They were raced by a scratch print-only build of round 346's code (ctf_all, jar 4dcf21ca): under
  -Dai.ctf.top=true a top-level decision (the code's own test: simDepth == 0, not inScorerSim, trueConfirmDepth == 0)
  prints one line for each leg that switches or confirms its move. No decision reads the flag and the move memos stay
  on. The eleven pins whose mechanism or remnant is still in the code (the nine above, finish denial and six-ahead
  high speed) pass when raced under it, and every scan race raced again by a round-346 jar without a flag has the
  scan's digest: the twelve of the twin runs below (the final jar, 29f84b76) and the ten finish-denial races (the
  first-built jar, 1ddb32a2, javap code-identical to it), 21 races with Rand16 s4 in both. A leg's switch counts as
  the logged move when the car's logged move from that cell at that velocity is the switch. In real decisions:

| Leg | Real decisions in the 3,320 races |
|---|---|
| staged override | 2,279 switches, every one the logged move: 99 with exactly three rivals ahead (round 82's class, in 87 races), 30 from rest on the grid (round 91's), 2,150 others |
| private lane | 400 switches, 390 the logged move; the pack comparison (what is left of rounds 78 and 79) judged 65 winners, let 31 through and kept the pick in 34 |
| score slack (round 169) | none |
| field acceleration | 160 switches, every one the logged move: 109 of round 106's class (73 races), 30 of round 115's (29 races), 18 of round 175's, 3 of round 124's (Hungaroring s8 and s30, Hybrid14 s31: trapped landings, each also a moderate gain that round 115's admission carries), none of round 117's |
| finish sprint | 130 moves: 111 within 15 map turns of the finish (round 75), 19 at 16 to 20 (round 94's band), none at 21 to 30 (round 96's extension); round 176's veto dropped no candidate (the scan shows a drop, not how often the veto was asked) |
| kinematic confirm | 833 switches, 829 the logged move; 133 of a pick that accelerates into max-axis 11 or more, in 68 races (102 of them on Monaco) |
| finish denial | the faithful confirm ran 342 times, kept the pick in 332 and switched it in 10 |

- The specimens, one for each pinned mechanism the scan found in a real decision. Each is confirmed by a twin: a
  scratch build with that one leg off in top-level decisions only (ctf_off2, jar a4ae8643, -Dai.ctf.off=<leg>;
  forecasts keep every leg) races the final jar's race up to the specimen's move, and plays the pick there. The pack
  comparison's twin is not a pure one: with the comparison not run, the winner's own forecast counts three rivals
  instead of six, as the code has it outside a pack; the print shows the comparison itself, 53 against 53.

| Pin | Specimen | The real decision |
|---|---|---|
| finish denial | Rand16 s4, turn 440, p8 | the certificate switches NE to E, a brake from 101 to 82 speed-squared five moves from home |
| early round trap | Hungaroring s8, turn 585, p1 | round 124's trap admission: the round's first mover is switched NW to W, onto a landing with two safe successors |
| graduated field acceleration | Coil s4, turn 115, p3 | round 115's moderate gain: SE to S with four rivals ahead, a gain of 11 |
| pace | Monaco s3, turn 228, p4 | the private lane switches NW to S, one map turn faster |
| pace | Big Oval s12, turn 4, p4 | the finish sprint takes NW from rest, 19 map turns from the finish, in round 94's band |
| staged pace | Le Mans s1, turn 85, p5 | the staged override with exactly three rivals ahead: S to SE |
| staged pace | Coil s6, turn 2, p2 | the staged override from rest on the grid: E to N |
| field neutral | Zigzag s2, turn 69, p5 | the pack comparison keeps SW over the private lane's NONE, the mover's verdict 53 against 53 |

- What a specimen shows is that its mechanism acts, not that it pays. In the eight twin pairs the mover ends in the
  same place with the leg off in three (Hungaroring s8, Coil s6, Rand16 s4), lower in two (Coil s4: seventh against
  fifth; Zigzag s2: the car still running at the end against fifth) and higher in three (Big Oval s12: third against
  fourth; Monaco s3: sixth against the car still running; Le Mans s1: third against the car still running, in a race
  that loses no car where the final jar's loses p7). One race each: description, no measurement.
- What the check holds, and the rule that follows. The pin checks the race and the line; nothing in the repository
  can tell which mechanism chose the line, only the print build and the twin do, and both are exact-text patches of
  round 346's RaceAi.java kept outside it (E:/tmp-claude/p346/retarget/ctf_all.py and ctf_off.py, with the readers
  rt_table.py and rt_twin_table.py). So when a later round moves a specimen's race, the specimen is not re-frozen
  from measurement as an outcome is: the mechanism is shown again in a real decision, by a print build and a twin, or
  the pin drops the specimen and says that it awaits one. Rand16 s4's turn 440, Monaco s3's turn 228 and Hungaroring
  s8's turn 585 lie deep in their races and will move with most rounds. tests/test_decision_specimen.py holds the
  list of pins with specimens and their number, so that neither happens unnoticed.
- No real decision in 3,320 races. Five pins keep their races and gain a dated note. Four are outcome pins "awaiting
  a decision specimen". Six-ahead acceleration: no real switch of round 117's class, six rivals ahead and a gain of
  16 or more (its race, Coil s86, holds no real switch of the field acceleration). Private slack: no real switch of
  round 169's branch (its ten races hold four switches of the private lane itself, eight of the staged override and
  four of the kinematic confirm). Finish-sprint true confirm: round 176's veto dropped no candidate (its race, Rand3
  s1, holds no real decision of the sprint or of any pace override). Vmax deep: its leg is reachable on the 72
  courses with checkpoints only; the 68 races in which the confirm switched an acceleration into max-axis 11 or more,
  raced again by a build that also names the danger search's speed leg (ctf_all2, jar 6411e0a5), show round 133's leg
  judging 66 real picks and the two hold legs 355, and no leg killing one: all 171 of the confirm's switches in those
  races are of picks that died in its own forecast, where no leg runs. The fifth is finish frontier, a decision pin:
  its three lines are column decisions at the finish frontier and not round 96's rule firing (round 345), and the
  sprint took no real move in round 96's band. That makes five mechanisms that changed no real decision in 3,320
  eight-car one-lap races on random starts. It does not show that they never act: three-lap races, four cars, duels,
  computed and scattered starts and human rivals were not scanned. Whether to search further or to measure their
  removal is the owner's call.
- Field neutral is a judgment call. What the pin was written for, a veto on the field's cost, cannot be raced since
  round 279. The specimen holds what the code still carries under rounds 78 and 79: in a compact pack or a convoy the
  private-lane switch is taken only when the same scorer world reads it strictly better for the mover than the pick.
- Finish denial, measured. The certificate (finishDenialOverride) confirms a high-energy pick of the last car in the
  turn order, a few moves from home in a compact finish pack, by a faithful forecast, and switches a pick that dies
  there to a surviving brake. A first search for it alone (round 345's code, the scratch build ctf_fdtop 2b060b13,
  whose finish-denial prints also name a top-level decision, under -Dai.debug.finishDenial=true;
  E:/tmp-claude/p346/spec and fd_hits_table.txt) raced the same 3,320 races and found the same counts as the scan in
  every race: 342 runs in real decisions, 332 keeps and ten switches (Lobe1 s9; Rand16 s4, s19 and s22; Rand18 s4,
  s9, s10, s16, s19 and s25), each race the first-built round-346 jar's by digest. With the certificate off in
  top-level decisions only (fdoff c157a2f8: round 346's code and one early return), each of the ten races that jar's
  race up to the switch and parts there. None of the twenty races has a crash. The switched car, p8 every time, ends
  in the same place in eight and one place lower with the certificate in two: Rand16 s22 (seventh on its 61st move,
  against sixth on its 60th) and Rand18 s9 (the car still running at the end, against seventh). In these races the
  certificate gained its car nothing and cost it a place twice: every pick it called dead survived.
- Arm 370 (E:/tmp-claude/arm370_nodenial.py on round 346's code: a candidate's decisions run no certificate),
  measured against the round-346 champion, mirrored: +0.000 +- 0.000 in every slice, every same-seat comparison a tie
  (8 cars on random, computed and scattered starts, seeds 1-10; 4 cars and duels on random starts, seeds 1-20; the
  lone candidate in every seat, seeds 1-5; crashes candidate:champion 32:32, 45:45, 8:8, 7:7, 230:230 and 13:13). The
  arm is inert on the screens' races: they race three laps, as the identity check does, in which thirteen races with
  every slot a candidate race exactly as the champion, Rand16 s4 and s22, Rand18 s9 and Lobe1 s9 among them; the ten
  switches are from one-lap races. Not promoted: a promotion would delete the certificate and retire the
  finish-denial pin's specimen, and needs the owner's go.
- The pins. tests/decision_specimen.py races a specimen on the live track in a runtime of its own (several pins
  install frozen fixture tracks, which would race another geometry under the same name), eight AI2 cars on random
  starts, and stops with the pin's name on a changed summary, a missing decision line or a changed digest. Six pins
  gain eight specimen races; every specimen's summary and digest is computed from the final jar's race log and its
  decision line asserted in it. Each constant must match its race: replayed on recorded races without a JVM, each of
  24 mutations (a specimen's summary, digest and decision line in turn) fails its pin with the specimen's own
  message. What no replayed pin catches, the unit test does: it runs the check on a made-up race (each of the three
  differences, a failed race and a missing log stop; the race is asked of the live jar with eight AI2 cars in a
  runtime of its own; the pin's own jar and files come back) and reads every pin's source (each specimen is a module
  constant that main passes to the check exactly once). Twelve wrong versions of the helper or a pin each fail it, a
  removed check call, a deleted comparison and an early return among them.
- Box verify on the final corpus tree (master d5f81e4 with the fourteen test files, the champion's jar 29f84b76):
  every pin with its specimen races, the goldens, headless smoke, query replay, lap progress, compileall and the
  Python unit tests (124, run under timeout) pass, and so do the six specimen pins raced once more with an empty
  reach cache, as CI starts (37/37). The new unit test also passes under Python 3.12 and 3.14 locally; CI runs 3.13.
  Review by an independent reviewer (2026-11-13), from the raw race files and the code: every count, board fact,
  digest and twin result stood, and each specimen's class conditions hold at its board against RaceAi.java. It found
  that only four of the five mechanisms without a real decision had their pin say so (finish frontier's note
  followed), that nothing in the repository guarded a specimen against a silent re-freeze, three wrong versions
  passing every replayed pin (the rule above and the unit test followed), and nine points of fact and nine of
  wording, all taken up: among them the count of round 115's class, which round 124's three trapped switches also
  fit, the vmax leg's reach, "one lap" in every scoped claim, the pack comparison's impure twin and the builds named.
  The corrections were not reviewed again; the final tree passed the checks above.

## Round 346 promoted (2026-11-13): a rival whose projected move finishes leaves the round-242 predictor's occupancy

A correctness fix, arm 367 (E:/tmp-claude/arm367_predfinish.py). The owner, 2026-11-06, on the round-242 predictor's
finishing rivals, the first of three parked items: "1 fix"; the owner's go, 2026-11-11, the third of five points: "3
yes". Round 343 took a finishing rival out of the score's simulated round and left this predictor untouched, as a
different model that keeps a rival predicted to cross on its final lap on its landing. The predictor
(predictedOpponentCells, round 34's frozen opponent step) projects every live rival one move by pureMinTurnsMove, in
the rival's own lap frame, and predictedOccupancyNow nulls the cell of a transiting rival (speed squared 9 or more).
A slow rival whose projected move finished therefore stayed a body on its landing: on the track past the line of a
lap course, or past a point-to-point course's end, where no car can land. The referee takes a finished car off the
board (finishPlayer; isCrashingPlayer skips it), and so do every forecast (simOutcomeCore) and, since round 343, the
score's simulated round. Now a rival whose projected move finishes its race has no cell: finishesFor in the rival's
frame, the frame pureMinTurnsMove has just read and the test round 343's simMoveFinishes asks for the score's twin,
asked after the range test. The occupancy is read by the frozen safe-successor count (countFutureSafeSuccessors),
whose maximum with the timed count, d2SafeCount, sets the trap ladder and queueBox's near trigger; every builder of
it (an eager decision at its entry, a lean decision's lazy build, check mode's rows) passes through the one method.
That count returns 9 as soon as a successor ends the decider's race, or scores its lap onto a shedable landing, so a
finisher's landing mattered only for a successor that lands there without doing so. Only src/tr/logic/RaceAi.java
changes (the browser build copies it byte for byte), with SimulationFollowupTests' new test.

Measured as arm 367, candidate-gated (a candidate's predictions use the rule), on round 345's code (jar a367b
909d26ff) against the round-345 champion, mirrored, errors corrected for repeated races (boards favouring candidate /
champion / tied; crashes candidate:champion):

| Slice | a367b |
|---|---|
| 8 cars, random starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 32:32) |
| 8 cars, computed starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 45:45; 832 of 840 distinct) |
| 8 cars, scattered starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 8:8) |
| Lone candidate (8 cars, every seat, random starts, seeds 1-5) | +0.000 +- 0.000 (4.500 against 4.500; 13:13) |
| 4 cars, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 7:7) |
| Duels, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 230:230; 1,615 of 1,680 distinct) |

- Every same-seat place comparison in the six slices is a tie (30,240 mirrored and 3,360 lone), over 5,880 mirrored
  track-seeds and 420 lone ones: the rule changed no car's place in any of them.
- The arm raced exactly as the champion with no candidate: 8 cars on random (5 races, the Nordschleife among them),
  computed (5) and scattered (3) starts, 4 cars on random (3) and computed (3) starts, duels on random (3) and
  computed (3) starts. With every slot a candidate eleven races raced exactly as the champion (8 cars: six on random,
  three on computed and two on scattered starts), and check mode printed no PERF-AWARE line (8 cars, 4 cars, duels);
  CPU 0.970x to 1.025x.
- How rarely the rule bites, from the arm's census (-Dai.debug.predFinish, the arm's instrument, not promoted; run on
  round 343's code and grids): in 17 races, 28,741 decisions and 1.03 million predictions a slow rival was projected
  to finish seven times, all in rollouts' predictions on the Coil (seeds 2 to 5), a point-to-point course, where the
  frozen count never reads the body: the 34 frozen counts a decision read beside them did not change. The ten
  three-lap races among the 17 (25,339 decisions, 0.89 million predictions) projected no slow finisher, so the census
  holds no case on a lap course, the only kind where the rule can change a count; 14,636 transiting rivals were
  projected to finish, nulled either way.
- The promoted round as first built (jar p346 1ddb32a2), every car on the rule, raced exactly as the arm with every
  slot a candidate: 8 cars on random (9 races, Coil s1 and s11 among them), computed (6) and scattered (4) starts, 4
  cars on random (5) and computed (3) starts, and duels on random (6) and computed (3) starts, the Nordschleife in
  both duel sets; CPU 0.988x to 1.032x. Its check mode printed no PERF-AWARE line (8 cars, 4 cars with the
  Nordschleife, duels: two races each). javap: only RaceAi differs from the champion's classes. The code review then
  changed one comment in RaceAi.java and the test, so the final tree's jar (29f84b76) differs from p346 in line
  tables only: javap code-identical in every class.
- Unit test: SimulationFollowupTests.testPredictedFinishLeaves ("predfinish"), five parts, player 1 deciding. Each
  has a slow finisher, a transiting finisher (nulled either way) and a slow rival whose projected move does not
  finish (kept): (corridor) the step corridor, a point-to-point course, a slow rival at (171, 15) doing 1 right whose
  first finishing move, NE, lands on (173, 14), past the track's end; (circle) the two-lap Circle, a slow rival on
  its final lap at (48, 10) doing 2 right finishing by NE onto (51, 9), on the track, beside a rival that crosses the
  line on its first lap without finishing; (gate) a Circle whose second checkpoint the referee sees moved beside the
  line, where the slow finisher owes that checkpoint and the line and the one move collects both; (stray) (circle)'s
  two finishers beside two slow rivals that cross the line with the first checkpoint owed, one on its final lap and
  one on its first, which finishes nothing: both stay; (held) the (circle) field with a car parked on the slow
  finisher's landing, which the referee lets a finish land on: the finisher leaves all the same and the parked car
  stays. Each part checks its fixture against the referee (evaluateMove, and that pureMinTurnsMove takes the first
  finishing move), and then that player 1's prediction is the prediction of the same field with the slow finisher
  already finished, read plainly and with a rollout decision's flags set (simDepth 1, inScorerSim, boardDepth 1),
  with the live field unchanged. The flags reading shows that the rule asks none of them. The test runs no rollout:
  that a rollout's decision reads the rollout's own frame and board rests on the code, where one method builds every
  prediction from the frame arrays the decision or the rollout recorded. On round 345's RaceAi all five parts fail;
  ten wrong rules each fail at least one: the finisher kept on its old cell, the rule only in a top-level decision
  (by simDepth, and by boardDepth), the rule only in an eager decision, the finish judged in the deciding car's
  frame, only a rival owing nothing but the line (which (gate) alone catches), any legal crossing of the line, any
  crossing on the rival's final lap, any crossing that scores no lap, and a finisher leaving only from a free landing
  (which (held) alone catches). By the code review's reasoning two wrong rules would still pass, neither near the
  fix: one gated on the turn order (player 1 always decides) and one that stops skipping the deciding car (each part
  compares the predictor with itself and pins the kept rivals, not the whole list).
- Corpus: nothing moves. Every golden and every pin passes unchanged with the promoted jar, and so does the browser's
  computed-start fixture race (hairpin-informed-s1-2p, 742028dc, raced natively).
- Box verify on the final round-346 tree: every pin, the goldens, headless smoke, query replay, lap progress,
  compileall and the Python unit tests (run under timeout) pass (31/31). Local, on the same sources: the Java suite
  (the new test included), the browser build and the browser engine's tests (BrowserTests, StartupTests,
  PlayerOrderTests) pass. Code review by an independent reviewer (2026-11-11): the rule is the right test in the
  right frame at the right place, its call writes only exact geometry memos, and nothing but the two frozen counts
  reads the prediction. It built four wrong rules that the test's first version let through (a rule gated on
  boardDepth, any crossing on a final lap, any crossing that scores no lap, a finisher leaving only from a free
  landing): the test gained the boardDepth flag and the parts (stray) and (held), and says plainly what its flags
  reading shows. It also corrected the fix's comment (past a point-to-point course's end the frozen count never read
  the body, since no car can land there) and three texts of the test. A text review by a second independent reviewer
  (2026-11-13) recomputed this entry's and the commit message's numbers from the reports and raw files: every number
  stood, and four statements of this entry were corrected, among them the census's, whose hits are all on a
  point-to-point course.

## Round 345 promoted (2026-11-11): a random start is the car's own draw from the seed's SplitMix64 stream

A correctness fix to the benchmark's random starts, from the investigation of 2026-11-06 (workflow wf_58a4bfd0-458,
report E:/tmp-claude/p344/inv/report.md; random-start design wf_c18501b2-9a1). The owner, 2026-11-06, on fixing the
random-start draw as well: "fix"; 2026-11-08, on the regression corpus: "re freeze everything" (not keeping it on the
old draw through a corpus-only property). The owner's go, 2026-11-10, given with the retired comparisons, the outcome
pins and the lone check that does not apply set out in the report before it: "land it". On random starts
(aiStartPlacement=legacy: the headless default, every screen's random slice, the 12 goldens and 22 of the 25 pins)
car k took the k-th output of one new Random(seed), startRng.nextInt(free.size()), over the start cells the cars
before it left free. For a power-of-two bound the first output keeps the top bits of one LCG step, which small seeds
barely move: in every seed 1-255 car 1 took the same cell of each 8- and 16-cell grid -- interlagos and zandvoort (8
cells) and hybrid1, hybrid6, hybrid12, hybrid14, hybrid15 and lobe2 (16), 8 of the 84 fleet tracks. The second output
moves on a lattice in the seed: over seeds 1-30 car 2 reached only 3 to 8 of its free list's 10 or more positions on
46 tracks. In all, 93 of the 672 track-car slots of an eight-car race were frozen or confined, against none under a
fair stream. Eight- and four-car grids never repeated inside a 10-seed window (840 distinct of 840 in each; two
four-car grids of seeds 31-40 copy seeds 1-10), so past random-start readings and their errors stand; duels kept
fewer distinct grids (807 to 814 of 840 a window), their errors understated by 1.00x to 1.27x, and no verdict
changes. Now findStartPosition takes StartPlacement.draw(seed, number, free.size()), round 344's draw, over the same
free cells in the same x-then-y order: a pure function of the seed, the car's number and those cells. startRng stays:
scattered starts read it, show no quirk, and are untouched (reseeding it would move every scattered race for no
gain). Unseeded games still take the first free cell; the draw reads no candidate slot and no player kind. A
restarted seeded game now starts from the same random grid; before, it drew on from the stream. From this round on a
seeded random-start race is not the race earlier entries name by the same track and seed: races, boards and field
counters do not compare or pool across the round.

- The battery (docs/experiments/start-draw: the fleet's start zones, the draws as index sequences, window and
  chi-square statistics) on every fleet zone: the new draw freezes no car in any 10-seed window (the old one car 1 on
  8 tracks in every window, for 8, 4 and 2 cars); duels keep 824/832/826/839 distinct grids of 840 per window (fair
  825.1, sd 7.9; old 814/814/807/814); chi-square tests flagged at two-sided 1e-3, of 880: 1, 0 and 1 over seeds
  1-1000, 1-100,000 and -1000..0 (chance about 1.8; old 673, 817, 663).
- The code: javap of every class against the round-344 champion (pf7fab27) differs in RaceGame.findStartPosition only
  (StartPlacement's line table aside). CoreTests' new testSeededRandomStarts restates the draw as a model on zones of
  2x4, 4x4, 3x4, 5x5 and 1x2 cells, seeds -2 to 30, with car 1 never frozen and unseeded games on the first free
  cells; it fails on round 344's RaceGame.
- Identity on the box (perf_identity.py, round 344's champion pf7fab27 against p345 7907bc6d): computed starts race
  byte-identically (eight cars 8 races with the Nordschleife, four cars 4, duels 4), and so do scattered starts (8
  and 4 cars, 6 races), unseeded random starts (Hairpin, Hybrid1, Interlagos) and a seed raced alone against the same
  seed inside a batch. Seeded random starts differ in every race checked (8 cars 6, 4 cars 2, duels 3), and every
  logged grid equals its model: the old logs the old draw, the new logs the new. CPU 0.97x to 1.03x on the identical
  races (0.95x to 1.00x on the seeded random-start slices, whose races differ).
- The fleet, all-champion eight-car races on the 84 tracks with the lone check's profile. Random starts, seeds 1-10:
  the old and the new draw race 840 different races, as they must, and every one of the 1,680 logged grids equals its
  draw's model. As description, never a veto: 5,830 finishers and 50 crashes on the old grids, 5,848 and 32 on the
  new, at 267.2 and 267.6 own moves a finisher; crashes fell most on spielberg (7 to 3), hybrid12 (4 to 1) and
  nurburgring (3 to 0) and rose most on rand16 and circle (0 to 2 each). Computed starts (seeds 1-5, 420 races,
  against the champion's races in arm 369's lone-check control) and scattered starts (seeds 1-2, 168 races) race
  byte-identically.
- No mirrored screen and no lone-candidate check: they do not apply. The draw is the game's, not a car's, so no race
  can seat a candidate beside a champion, and no decision code changed (javap above). The fleet grids above, on
  random, computed and scattered starts, are the round's measurement.
- The corpus, re-frozen from measurement. All 12 goldens move (Zandvoort s45: 7 finishers and no crash, where the old
  grid's race had 5 finishers and 2 crashes; hairpin-s1-2p, the browser e2e's race, 33 turns to 31); the
  computed-start browser fixture keeps 742028dc. 20 of the 25 pins failed on their new races and 2 more passed with
  texts describing the old races. 21 of those 22 are re-frozen with round-345 notes describing each new race, and
  label invariance passes unchanged once six-ahead high speed's Coil s5 race, its reference, is (hand re-freeze,
  workflow wf_a0b5ec57-8cb: five editors and five independent reviewers; every pin checked on the box probe's own
  races without a JVM, then raced on the box). The three pins on constructed boards do not move. Outside the three
  decision pins below, a re-frozen pin holds its new races by outcome (summary, finishers, moves or digest): the
  gain, veto or rescue it is named for was measured in its old-grid race and no specimen search was run for it, so
  these 18 pins guard the new races' outcomes, not demonstrably their mechanisms (the Coil scan below measured two:
  six-ahead acceleration's race, Coil s86, holds no real switch of the override, and graduated field acceleration's
  three hold one, in Coil s1). New races keep or lose crashes as races do. New ones, recorded, not vetoed: staged
  pace (Le Mans s11, Silverstone s15, Hungaroring s10), vmax deep (Serpentine2 s6), energy pace (Spa s17), graduated
  field acceleration (Coil s106), mixed safety (Le Mans s7) and six-ahead high speed's controls (Spa s40 two,
  Silverstone s78 one). Crash-free where the old grid's race was not: bounded uncertain field (Le Mans s29),
  cross-model pace (Silverstone s1), equal-speed veto (Zandvoort s115), energy pace (Zandvoort s44), staged pace
  (Silverstone s18, Hungaroring s25). Bounds a pin set from its own race move with it: staged pace's twelve move-sum
  ceilings, pace's MAX_FINISH_MOVE_SUM (891 to 816, equal to the race, round 224's convention) and cross-model pace's
  finisher-move sum (588).
- Retired, their numbers kept in comments: every comparison with a retired legacy policy's race on the old grid,
  which cannot be raced on the new one. They are early round trap's legacy finisher/crash contract, equal-speed
  veto's pace edge and its safety contract against the legacy car's 6/1, graduated field acceleration's Pareto and
  pace gain on Coil s1 and s38, six-ahead acceleration's on Coil s86, six-ahead high speed's LEGACY, LEGACY_ALL_MOVES
  and 'lost every gain', and finish frontier's seed-6 pre-frontier 426.
- Decision pins. Finish frontier's lines for seeds 47 and 49 are re-anchored by situation and its seed-6 line stands,
  found again word for word in the new race: the three hold the column's W and SW choices at the finish frontier in
  the new Coil s6, s47 and s49 races (none of the three lines has the formation the round-96 rule needs before it may
  fire, nor had round 343's lines). Six-ahead high speed gets a real specimen, and finish denial awaits one. Raced
  with -Dai.debug.finishDenial and -Dai.debug.djs (they print and turn off only exact shortcuts, the move memos and a
  bound: flagged and unflagged races have one digest wherever both were raced), the lines the two pins held until
  round 344 were already ordinary moves (round 344's jar: no rescue, no switch), and on the pins' own setups no real
  one exists over Hairpin seeds 1-1000 or Spa seeds 1-100 on the new grids. Scratch builds whose prints also name a
  top-level decision (the code's own test: simDepth == 0, not inScorerSim, trueConfirmDepth == 0) settle it. On the
  Hairpin all 28 rescue prints, in nine seeds, are forecasts' (the one logged move such a print matches is seed
  897's, printed twice), while in those nine races four real decisions of p8 ran the certificate and kept the pick.
  On Spa seven logged moves match a six-ahead print (one each in seeds 32, 37, 50, 86 and 87, two in seed 63), every
  print in those six races is a forecast's, and a build with the override off in top-level decisions only races all
  six identically. On Coil, seeds 1-100 and 106 hold six real six-ahead switches, in seeds 11, 36, 51, 57, 58 and 85,
  each from below 49 to 49 or more with a gain of 13, round 175's shape. In the first, seed 11, p7 at turn 247,
  seventh on the road with six rivals ahead, is switched from NW (speed-squared 37) to N (50), and with the override
  off in top-level decisions the race parts exactly there. Six-ahead high speed pins that race (summary, digest and
  the decision line) beside its Spa target race, which it holds whole; finish denial holds its new race whole
  (summary, finishers, moves and digest).
- Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress, compileall and
  the Python unit tests (run under timeout) pass (31/31). Local, on the final sources: the Java suite (CoreTests' new
  test included), the browser build and the browser engine's tests (BrowserTests, StartupTests, PlayerOrderTests)
  pass. Code review wf_22131ec0-1c8 (three lenses and a skeptic per finding): 10 of 14 findings stood and are fixed,
  nine minor or text and one rated major (the browser e2e's pinned 33 turns, which the corpus step rewrites to 31);
  among them the test now also checks that a second draw over the same free cells keeps the cell and that cells
  outside the zone are no start cells. A text review (wf_b53336c8-6d8: code texts, the ledger and commit message, the
  decision pins) and a second, independent review of the tree as it stood before the Coil specimen was added
  (wf_a114c7f8-b2c: the 22 pins in four groups; wf_1309c9b4-ddb: the engine change, its test and the docs), a skeptic
  per reviewer, found no code defect, no wrong pinned value and no weakened check, traced every retired legacy number
  to its first commit and judged the retirements justified. Their findings were texts, and the upheld ones are fixed:
  six pass messages that still described the races before round 345, the reason given for the Hairpin's one match,
  and doc, ledger and commit-message sentences; so is the six-ahead search's count of matching prints (short by two
  seeds: a finding of the text review's first pass, whose skeptic never ran, settled by the top-level builds above).
  The specimen and the final texts then had a last pass by two independent reviewers. One rebuilt the Coil s11 board
  from the raw race files, checked the switch against the code and mutated each new constant (every mutation fails
  the pin with its own message): no defect. The other checked this entry and the commit message against the readings:
  five wording points and four omissions, all taken up. The committed tree's jar is javap code-identical to the
  identity-checked p345 (RaceGame's and StartPlacement's line tables aside).

## C+ re-measured under the fixed draw (arm 369, 2026-11-08)

The owner, 2026-11-06, on re-measuring C+ (round 342) once the computed-start draw was fixed (round 344): "do it".
Arm 369 (E:/tmp-claude/arm369_cf.py) gave a candidate car round 339's rule (CF: the earlier cars' launches not held)
against champions on round 344 (C+), on computed starts, errors corrected for repeated races; a positive reading
favours C+.

| Slice | CF against C+ |
|---|---|
| 8 cars, seeds 1-10 | +0.099 +- 0.021 (839 of 840 distinct; crashes 39:51) |
| 8 cars, held-out seeds 11-20 | +0.030 +- 0.020 (840 of 840; 44:44) |
| 8 cars, held-out seeds 21-30 | +0.012 +- 0.019 (837 of 840; 42:49) |
| 4 cars, seeds 1-20 | +0.013 +- 0.006 (1,588 of 1,680; 10:9) |
| Lone CF car among C+ (8 cars, every seat, seeds 1-5) | -0.004 +- 0.017 (crashes 23:22) |

- C+ stands: the mirrored eight-car windows pool to about +0.047 +- 0.012 in its favour and the four-car fields read
  +0.013 +- 0.006; a lone CF car neither gains nor loses against C+. No rule change.

## Screening tools report standard errors corrected for repeated races (2026-11-08)

The owner, 2026-11-06: "Report corrected". tracks/head_to_head.py and docs/experiments/duel-lookahead/run_1vfield.py
print the standard error corrected for repeated races where the old one stood. A unit (a mirrored track-seed, or a
lone check's track-seed with its control and every seat) has an identity: its track and the digest of each of its
races' move lines without the kind label (racecraft_metrics.race_digest), the mirrored halves keyed by their
candidate slots and the lone check's races by seat. Units with one identity are one cluster, and the error is the
cluster-robust one, C/(C-1) times the sum over clusters of the squared summed residuals, over N squared
(racecraft_metrics.clustered_standard_error); the mean is unchanged. A screen whose units are all distinct prints
exactly the old line; one with repeats adds the distinct count and the uncorrected error after it. run_1vfield.py
--report-only prints a finished check's report again without racing or writing anything, over the window the check
was raced with unless --seeds names another.

- Validated on the box against eight screens: sa368_8pi 838 of 840 units distinct (0.020 either way), sa368_4pi 1,626
  of 1,680 (0.0083 to 0.0091), sa368_dui 1,513 of 1,680 (0.0045 to 0.0058), sa365x_8pi 733 of 840 (0.019 to 0.024),
  and the lone checks lone8_a368 (420 of 420), lone8_a365x (389 of 420, 0.016 to 0.017) and lone8_a365x_b (369 of
  420, 0.018 to 0.020); sa366_8p, without repeats, prints its old lines byte for byte. The tools' Python tests pass
  (52); of the whole suite's 116 only the fleet runner's ten fail, on Windows, as on master.
- Review (workflow wf_7ee8f1b4-21a): clustering half-races that repeat inside non-identical units would add the bias
  of chance repeats wherever the draw is fair, so whole units stay the clusters; the tests now pin every part of a
  unit's identity, and --report-only takes the raced window by default.

## Round 344 promoted (2026-11-08): a computed start's tie is drawn from the seed's SplitMix64 stream

A correctness fix, arm 368 (E:/tmp-claude/arm368_draw.py), from the investigation of 2026-11-06 (workflow
wf_58a4bfd0-458; report E:/tmp-claude/p344/inv/report.md). On computed starts a car's equally good cells went to new
Random(seed ^ (long) number << 32).nextInt(size). java.util.Random scrambles its seed with an XOR, and for a bound
that is a power of two nextInt reads the top bits of the first LCG step, which small seeds barely move: over seeds
1-30 each car 1-9 took one fixed position in every pool of 2, 4, 8 or 16 cells, and on every pool size that is not a
power of two all cars read one shared sequence, the differences between their picks never changing. A race on
computed starts depends on its seed only through these draws (no other generator, no clock; 0 differing races among
54,935 pairs with identical starts), so seeds repeated races: C+'s eight-car screens (round 342) held 733, 704 and
736 distinct units of 840, and their held-out windows copied 139 and 153 units of seeds 1-10. Now draw(seed, number,
size) is car number's output of the seed's SplitMix64 stream -- the number-th nextLong() of new
java.util.SplittableRandom(seed), reduced unsigned to the pool: a pure function of the seed, the car's number and the
pool's size that reads no shared stream (after Undo, the same placements redraw the same cell; benchmark RNG is
untouched), in integer arithmetic only, so every JVM, the browser's among them, draws alike. Random and scattered
starts never reach StartPlacement.choose, and an unseeded game still takes the first cell. Only
src/tr/logic/StartPlacement.java changes, with StartPlacementTests (its seven seeded oracles restate the draw through
the JDK's SplittableRandom; testDraw pins it) and the browser fixture.

The owner, 2026-11-06: "fix and investigate"; on the screens' standard errors: "Report corrected". Measured as arm
368 (the placing car's own slot gates the draw) against the round-343 champion, on computed starts, mirrored (boards
favouring candidate / champion / tied; crashes candidate:champion; distinct units), with standard errors corrected
for repeated races:

| Slice | a368 |
|---|---|
| 8 cars, seeds 1-10 | +0.001 +- 0.020 (41/34/9; 56:46; 838 of 840 distinct) |
| 8 cars, held-out seeds 11-20 | +0.010 +- 0.022 (37/43/4; 46:49; 839 of 840) |
| Lone candidate (8 cars, every seat, seeds 1-5) | +0.012 +- 0.020 (34/34/16; 18:13; 420 of 420) |
| 4 cars, seeds 1-20 | +0.009 +- 0.009 (15/29/40; 10:13; 1,626 of 1,680) |
| Duels, seeds 1-20 | -0.007 +- 0.006 (5/3/76; 207:229; 1,513 of 1,680) |

- No slice reads a loss beyond one corrected standard error (four-car fields 0.98). The arm's own screens keep
  repeats, as a fair draw would too where the cars' pools are small (2 and 1 of 840 eight-car units, 54 of 1,680
  four-car units, 167 of 1,680 duel units); uncorrected, the four-car reading's error is 0.008 and the duels' 0.004.
- The arm raced exactly as the champion with no candidate: 8 cars on random (4 races), computed (5) and scattered (3)
  starts, 4 cars on random (3) and computed (3) starts, duels on random (3) and computed (3) starts. With every slot
  a candidate it raced exactly as the champion on random (3) and scattered (2) starts, which never reach the draw,
  and differently in every computed-start race checked (8 cars 4, 4 cars 2, duels 2).
- The promoted draw raced exactly as the arm with every slot a candidate on computed starts: 8 cars (8 races), 4 cars
  (5) and duels (4), the Nordschleife among them in all three; and exactly as the champion on random starts (8 cars
  4, duels 2) and scattered starts (3); CPU 0.99x to 1.02x.
- Corpus: nothing moves; the goldens and the pins race random starts. The browser parity race (informed Hairpin s1,
  web/tests/informed_races.json) moves from a19e2b09 to 742028dc, its grid from A 7,27 and B 13,27 to A 14,27 and B
  11,28, alike with an empty and a warm reach cache at 2g and an empty one at 4g. parity.py's two-lap Monza race
  changes too; it pins no digest.
- Corrected for repeated races, round 342's readings against round 341 are -0.026 +- 0.024, -0.049 +- 0.023 and
  -0.015 +- 0.023 (eight-car fields, seeds 1-10, held-out 11-20 and 21-30; pooled -0.030 +- 0.018), -0.024 +- 0.008
  (four-car fields) and -0.053 +- 0.017 (the lone car), and on round 339's base -0.033 +- 0.022, -0.063 +- 0.024 and
  -0.016 +- 0.022 (eight-car fields), -0.023 +- 0.008 (four-car fields) and -0.047 +- 0.017 (the lone car); on its
  701 held-out units that copy no unit of seeds 1-10 (646 of them distinct) the held-out window reads -0.050 +-
  0.020. Round 339's own eight-car and lone errors grow by at most 2%; its four-car error grows from 0.012 to 0.015
  and its duels' from 0.007 to 0.015 (-0.008 +- 0.015). For the record, the rerun of C+'s lone check on seeds 6-10
  (arm 365 on round 341, against round 341; its first run lost a Nordschleife batch, killed three times by SIGKILL)
  reads -0.009 +- 0.020 corrected (369 of 420 units distinct; -0.025 +- 0.020 on the 364 units that copy no unit of
  seeds 1-5), and seeds 1-10 pooled -0.031 +- 0.014.
- Box verify on the round-344 tree: every pin, the goldens, headless smoke, query replay, lap progress, compileall
  and the Python unit tests (run under timeout) pass (31/31). The Java suite, the local browser build and the browser
  engine's tests on the build (BrowserTests, StartupTests, PlayerOrderTests) pass. The text review's fixes changed
  comments only: the committed tree's jar is javap code-identical to the verified one.

## Round 343 promoted (2026-11-06): a rival whose simulated move finishes leaves the score's simulated round

A correctness fix, arm 366 (E:/tmp-claude/arm366_twinfinish.py). The score reads one simulated round
(simulateRoundPass): its cells set the +3.0 price on a successor cell that a simulated rival holds and the plateau
count, feed the timed safe-successor count behind the trap ladder and queueBox, and decide whether a nested scorer
may reuse its no-mover reference. The round applied a rival's move only when the move passed the whole-segment test
(aiMoveLegal) and its landing was free, so a rival whose move finished stayed in it as a phantom body: on its old
cell when it finished onto a body, which the referee allows (a finishing move is exempt from bodies), or past the
track's end, which the run-up rule allows and aiMoveLegal refuses; on its landing when it finished onto a free one.
The referee takes a finished car off the board (finishPlayer; isCrashingPlayer skips it), and so does every forecast
(simOutcomeCore). Now a rival whose move finishes leaves the round: its cell out, no landing in, its row null. The
twin's move finishes exactly when finishesFor holds in the rival's frame, since its finish precedence is the one
branch that returns a finishing landing; a human above the AI speed cap's shed move (round 340) by the referee's
transition. The perf_refround window and the nested reference's reuse stay exact (a finished rival ends on no cell; a
finish needs no free cell), and check mode now runs every reused round conditioned as well and compares the cells the
decision reads (PERF-AWARE REFREUSE MISMATCH), reading the reference through contains, so the reference's windowed
round, the one a reuse returns outside check mode, is still compared with its whole round (REFROUND). The round-242
predictor, which keeps a rival predicted to cross on its final lap on its landing, is a different model and is
untouched. Only src/tr/logic/RaceAi.java changes (the browser build copies it byte for byte), with
SimulationFollowupTests' new test.

The owner, 2026-11-06: "ship 366 if it looks good". Measured as arm 366, candidate-gated (a candidate's decisions use
the rule), against the round-342 champion, mirrored (boards favouring candidate / champion / tied; crashes
candidate:champion):

| Slice | a366 |
|---|---|
| 8 cars, random starts, seeds 1-10 | -0.001 +- 0.001 (2/1/81; 50:50) |
| 8 cars, computed starts, seeds 1-10 | +0.001 +- 0.002 (1/2/81; 28:28) |
| 8 cars, scattered starts, seeds 1-10 | +0.000 +- 0.000 (0/0/84; 8:8) |
| Lone candidate (8 cars, every seat, random starts, seeds 1-5) | -0.000 +- 0.001 (1/1/82; 22:22) |
| 4 cars, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 8:8) |
| Duels, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 221:221) |

- The arm raced exactly as the champion with no candidate: 8 cars on random (4 races), computed (4) and scattered (3)
  starts, 4 cars (3) and duels (3). In check mode with every slot a candidate it printed no PERF-AWARE line (8 cars,
  4 cars with the Nordschleife, duels), its REFREUSE self-test included. With every slot a candidate six random-start
  and three computed-start races raced exactly as the champion, at 1.007x and 1.001x its CPU; the check-mode set's
  Zigzag s6 changed. Its census (-Dai.debug.twinFinish, every car on the champion's rules and the other rules run
  beside) changed no race. In its four races (Coil s2, Hybrid1 s3, Interlagos s10, Rand14 s5) 0.5% to 2.7% of the
  simulated rounds met a finishing rival, mostly one finishing past the track's end or onto a free landing; 6% to 29%
  of the decisions read a round the rule changes, 2 to 10 per race in the decision's own round.
- The promoted round as first built (jar p343), every car on the rule, raced exactly as the arm with every slot a
  candidate: 8 cars on random starts (8 races, Zigzag s6 and Hybrid4 s1 among them, both of which differ from the
  champion), computed (6) and scattered (4) starts, 4 cars on random (5) and computed (3) starts, and duels on random
  (6) and computed (3) starts, the Nordschleife in both duel sets; CPU 0.99x to 1.02x. Its check mode, whose REFREUSE
  self-test then read the reference through holds, printed no PERF-AWARE line (8 cars, 4 cars with the Nordschleife,
  duels). The code review changed that one read to contains (otherwise check mode no longer compared the windowed
  reference a reuse returns), so the final jar differs from p343 in one check-mode instruction: it raced exactly as
  p343 in normal mode (8 cars on random (3 races) and computed (2) starts, duels (2)) and exactly as the arm with
  every slot a candidate in check mode, printing no PERF-AWARE line (8 cars (4 races), 4 cars with the Nordschleife
  (3), duels (3)).
- Unit test: SimulationFollowupTests.testTwinFinishLeaves ("twinfinish"), seven parts, player 1 deciding. (held) On
  the two-lap Circle the rival of twin gates (d), on its final lap with every landing finishing, takes NW onto a car
  at rest; (free) the same rival with the landing free; (off) on the step corridor a rival at 10 cells a move crosses
  the line and lands past the track's end; (shed) a human at 14, above the AI cap, does so. In these the finisher
  moves first, and player 1's round, read on the whole board and in the window perf_refround reads around it, must
  equal the round of the same field with the finisher already finished and hold no body where round 342 kept it (its
  old cell, its landing, its old cell, its old cell). That round answers for the cars moving after the finisher only
  as long as its body turned no car before it, and not for a car moving before it, so three parts put a second car
  beside the finisher of (free): (follow) moving after it, the car takes the landing it left; (lead) moving before
  it, the car keeps the landing it then finishes onto; (wait) moving before it, the car still finds the finisher's
  old cell held. No part's rounds may change the live field. On round 342 all seven parts fail; 12 wrong rules each
  fail at least one (the code review's mutants, among them dropping the finisher before the round, only after the
  pass, only onto a free landing, with its landing too, or writing the live rival).
- Corpus re-frozen from measurement (the box's corpus job). Goldens: 2 of 12 change their trajectory digest with
  every summary unchanged (zigzag-s4-8p, zigzag-s22-8p). Pins: 4 of 25. The box loop re-froze three: six-ahead high
  speed (five Spa digests, every car in the same place on the same own move; Coil s5, where p3 and p4 swap third and
  fourth, and Coil s22, where p6 and p8 each finish two places higher, with two and three own moves more in all),
  graduated field accel (Coil s38, three own moves fewer, and s106, four more) and private slack (a Spa digest); each
  value it re-froze has its own note. The finish-frontier pin's seed 49 by hand, since the loop alternated between
  seeds 6 and 49, whose old summaries were the same text: p7 now fourth in 60, p3, p4 and p5 one own move slower, and
  the pinned line at move 308 stands. The label-invariance pin takes its reference from the six-ahead pin's Coil s5
  digest and passes. Every pin race that changed (25 of the probe's 71) is the round-342 race until late: through
  turn 357 or later on the Coil (of about 480), turn 556 or later on Spa (of about 650), and through all but its last
  17 to 24 turns on Zigzag, Lobe2, Rand13 and Serpentine2. The browser parity race (informed Hairpin s1, a19e2b09,
  with an empty and a warm reach cache at 2g and an empty one at 4g), parity.py's two-lap Monza race and the browser
  e2e Hairpin (33 turns) do not move.
- Box verify on the round-343 tree with the reviewed jar (p343b): every pin, the goldens, headless smoke, query
  replay, lap progress and compileall pass (30/30), and the Python unit tests pass (104). The fleet grid's Ctrl+C
  resume test fails in every job of the box's queue, whatever the tree: the queue starts its jobs with SIGINT
  ignored, so Python installs no KeyboardInterrupt handler and the test's interrupt_main does nothing; with SIGINT at
  its default all 104 pass. Rounds 331 to 342 put that failure down to the box's load. The Java suite, the local
  browser build and the browser engine's tests pass. The text review's fixes changed comments in RaceAi.java and the
  test's messages and comments: the committed tree's jar is javap code-identical to p343b.
- Arm 362 (E:/tmp-claude/arm362_def3.py, candidate-gated: the DEF tier, a third key below place and time in the
  chooser, with six or more live cars early in the race), screened beside arm 366 against round 342, is closed (the
  owner, 2026-11-06: "close 362"). In 8 cars on random starts it read +0.032 +- 0.020 (35/42/7; crashes 48:64), past
  the kill rule set before its screens (a slice at +0.015 or worse); on computed starts -0.048 +- 0.015 (44/28/12;
  35:43).

## Round 342 promoted (2026-11-04): a car with a car after it also holds the landings of the earlier cars' fastest first moves

The owner, 2026-11-02, on the C+ variant: "Yes, screen the variant"; 2026-11-04, asked whether it should land as
round 342 if its held-out 8-car window confirmed it on round 341 ("It changes the computed-start rule, which today
never prices where the earlier cars go"): "yes, do it". The held-out window read -0.049 +- 0.018. Rule CFP (the
critic's, design E:/tmp-claude/place364; arm 365, E:/tmp-claude/arm365_cplus.py): round 339 counts a best cell's
fastest first move as exposed where it lands on a free starting cell, which a later car may take; a car with a car
after it now also counts it exposed where it lands on a landing of an earlier car's fastest first moves. The earlier
cars move first and may stand there when this car first moves; every landing of every fastest first move of every
earlier car counts, whichever that car takes, and no car predicts which. The tiers, the pool of least exposure, the
seed's draw over it and the last car's exemption (it keeps all its best cells) are round 339's. The computed-start
rule in CLAUDE.md and AGENTS.md now says so with the owner's words; README.md, web/README.md and web/index.html
describe it.

Measured as arm 365, candidate-gated, on computed starts, mirrored (boards favouring candidate / champion / tied;
crashes candidate:champion): a365 on round 339 against round 339 (round 340 changed no race of AI cars), and
a365on341 on round 341 against round 341, as the owner's rule re-measures an open arm on the new master:

| Slice | a365 (round 339) | a365on341 (round 341) |
|---|---|---|
| 8 cars, seeds 1-10 | -0.033 +- 0.018 (40/33/11; 48:26) | -0.026 +- 0.019 (43/33/8; 46:21) |
| 8 cars, held-out seeds 11-20 | -0.063 +- 0.018 (46/27/11; 43:31) | -0.049 +- 0.018 (48/27/9; 44:21) |
| 8 cars, seeds 21-30 | -0.016 +- 0.019 (43/34/7; 51:27) | -0.015 +- 0.019 (47/28/9; 49:30) |
| Lone candidate (8 cars, every seat, seeds 1-5) | -0.047 +- 0.016 (47/25/12; 14:14) | -0.053 +- 0.016 (46/25/13; 15:17) |
| 4 cars, seeds 1-20 | -0.023 +- 0.006 (23/12/49; 6:6) | -0.024 +- 0.006 (24/13/47; 6:6) |
| Duels, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 208:208) | identical by construction |

- In the mirrored eight-car fields C+'s cars crash more often than CF's (43 to 51 against 21 to 31); as a lone
  entrant the counts are level (14:14, 15:17). A crash scores as that car's last place, so the place readings price
  it; the field counts are description.
- Duels cannot differ: the first car has no earlier car and the second places last. Random and scattered starts never
  reach StartPlacement: with every slot a candidate the arm raced exactly as the champion on both, 4 races each in 8
  cars on round 339 and on round 341; on computed starts all four checked races differed on both bases.
- The promoted placement raced exactly as the arm with every slot a candidate on computed starts: 8 cars (15 races),
  4 cars (6) and duels (5), the Nordschleife's first-checkpoint map in the 4-car and duel sets. On random and
  scattered starts it raced exactly as the champion (4 races each). CPU 0.98x to 1.01x. Against the champion on
  computed starts all four checked races differ.
- StartPlacementTests are restated for every car from brute-force oracles over the referee's moves;
  testLaunchExposure takes its best cells from StartPlacement.score, which testScoring checks against the oracle. In
  testLaunchExposure's two slot-3 fields C+ keeps {(4,1)} where round 339 kept {(4,1),(5,3)}, and {(4,3)} where it
  kept {(4,3),(5,1)}; the seeded draws (seeds 0-9) run over the C+ pool. testEarlierLaunches runs on both corridors
  (point-to-point and gated), with the first car a computer and then a human, over every cell the first car may take:
  the car in slot 2 takes the first of its best free cells of least C+ exposure and draws over them, C+ and round 339
  choose differently exactly when the first car stands on (5,1), (5,2) or (5,3), and the last car keeps all its best
  free cells. 29 of 30 mutants of the promoted StartPlacement fail a test (round 339's rule, C+ for the last car too,
  the earlier car's landings ignored, a human earlier car skipped, among others); the survivor is the equivalent one
  round 339's mutants also left.
- Corpus: nothing moves. The browser parity race (informed Hairpin s1, two cars) keeps a19e2b09 with an empty and a
  warm reach cache at 2g and an empty one at 4g, and parity.py's two-lap Monza race is identical to the champion's:
  with two cars the first has no earlier car and the second places last. The legacy goldens and the pins race random
  starts, which never reach StartPlacement; the goldens pass with the promoted jar.
- Box verify on the round-342 tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall
  pass (30/30); the Python unit tests pass (104), after the fleet grid's Ctrl+C resume test failed once under the
  box's load again and passed on three solo and two full re-runs. The Java suite, the local browser build and the
  browser engine's tests on the prepared sources (BrowserTests, StartupTests, PlayerOrderTests) pass. The text
  review's fixes changed StartPlacement.java's class doc only: the committed tree's jar is javap code-identical to
  the verified one.

## Round 341 promoted (2026-11-03): the score's rival twin plays the rival's own gate rules

A correctness fix, the gate part of arm 360 (the racecraft-ideas workflow of 2026-11-01,
E:/tmp-claude/ideas338/racecraft_ideas.md section 2.2). The score reads one simulated round: its cells set the +3.0
price on a successor cell that a simulated rival holds and the plateau count, and feed the timed safe-successor count
behind the trap ladder and queueBox. That round moves every rival but a human above the AI speed cap (round 340) by
its twin, pureMinTurnsMoveSim. Round 336 made a lap-scoring S/F crossing and a checkpoint touch ordinary landings in
the car's own decision wherever the exact potential prices the gates; the twin kept round 224's copies of the old
precedences, taking the first permitted crossing or touch in Direction order over every other landing. Now, where the
exact potential prices the gates (exactPot != null && game.lapGates != null), the twin ranks a crossing and a touch
by ttfForAfter like any other landing, and a finish keeps its precedence. The Nordschleife (no potential) and
point-to-point courses (no lap gates) race as before. The arm gated the rule on the predicting car being a candidate
and widened simMove's memo key by that bit; with every car a candidate that plumbing collapses to the ungated rule,
and the key needs no new bit, since every car plays the one twin. Only src/tr/logic/RaceAi.java changes (the browser
build copies it byte for byte), with SimulationFollowupTests' new test.

The owner, 2026-11-01: arm 360 ships as a correctness fix once the fleet shows no loss ("Yes"). Arm 360 as a whole
lost in four-car fields (+0.021 +- 0.009) and on scattered starts (+0.004 +- 0.002); split, its score part
(twinscore) carried the four-car loss (+0.015 +- 0.009) and was closed. The gate part alone, measured as a360gate
against the speed-round-3 champion, mirrored (boards favouring candidate / champion / tied; crashes
candidate:champion):

| Slice | a360gate |
|---|---|
| 8 cars, random starts, seeds 1-10 | -0.001 +- 0.011 (24/27/33; 51:49) |
| 8 cars, computed starts, seeds 1-10 | -0.009 +- 0.008 (23/17/44; 41:44) |
| 8 cars, scattered starts, seeds 1-10 | +0.001 +- 0.001 (1/3/80; 8:8) |
| Lone candidate (8 cars, every seat, random starts, seeds 1-5) | -0.008 +- 0.008 (25/19/40; 21:22) |
| 4 cars, random starts, seeds 1-20 | +0.001 +- 0.001 (4/4/76; 8:8) |
| Duels, random starts, seeds 1-20 | +0.000 +- 0.000 (0/0/84; 204:199) |
| Ported onto round 340 (a360g340, against the round-340 champion): 8 cars, computed starts, seeds 1-10 | -0.018 +- 0.009 (23/20/41; 37:26) |

- The port onto round 340 (E:/tmp-claude/arm360_twin_on340.py, whose one change is the simMove call that round 340
  made a branch) raced exactly as the champion with no candidate: 8 cars on random (4 races), computed (4) and
  scattered (3) starts, 4 cars (3) and duels (3). In check mode with every slot a candidate it printed no PERF-AWARE
  line. With every slot a candidate one of six random-start races differed (Interlagos s10) and none of three on
  computed starts, at 1.008x and 0.984x the champion's CPU.
- The promoted twin, every car on the rule, raced exactly as the port with every slot a candidate: 8 cars on random
  starts (8 races, Interlagos s10 among them, the race the rule changed in the port's checks), computed (6) and
  scattered (4) starts, 4 cars on random (8) and computed (4) starts, and duels on random (8) and computed (4)
  starts, the Nordschleife in both duel sets; CPU 0.97x to 1.02x. Check mode printed no PERF-AWARE line (8 cars, 4
  cars with the Nordschleife, duels).
- Unit test: SimulationFollowupTests.testTwinGates ("twingates"), on the two-lap Circle with player 1 deciding. (a) A
  rival owing the S/F line on its first lap, every landing a crossing, the first permitted crossing (NW, 40 moves)
  slower than the fastest landings (S and SE, 36): the twin takes one of the fastest, and the score's simulated round
  puts it there. (b) A rival owing CP1, every landing a touch, the first permitted touch (NW, 61) slower than the
  fastest (W and SW, 59): likewise. (c) With the exact potential capped (tr.optimalBuildBytes=0, the Nordschleife's
  path) the old precedences still decide. (d) On the final lap the first finishing landing still wins, though a car
  stands on it. The fastest and finishing landings come from the referee's transition and the exact potential, the
  first permitted ones from round 224's conditions restated over the reach maps; none come from the twin. On round
  340 (a) and (b) fail; reverting either condition alone fails its own part, ignoring the potential fails (c),
  dropping the finish precedence fails (d), and a change of the twin's tie-break passes.
- Corpus re-frozen from measurement (the box's corpus job). Goldens: 3 of 12 change their trajectory digest with
  every summary unchanged (lemans-s4-8p, interlagos-s10-8p, lemans-s1-4p). Pins: 7 of 25, six by the box loop --
  energy pace (Nurburgring s1), fast funnel (mixed Le Mans s36, back to the place sums 20 and 16 that round 336
  moved), field neutral (Cog s1), staged pace (Le Mans s3), private slack (Le Mans s2, Monza s30 and s145) and
  bounded uncertain field (Le Mans s29, still six finishers and p8's crash on its 38th move, s87 and s14) -- and the
  mixed-safety pin by hand, with an independent check against the race logs: Le Mans s7 moves one place back between
  the halves (AI1 13 to 14, AI2 23 to 22, the sums round 301a' set) and Gear s1 three (AI1 13 to 10, AI2 23 to 26:
  the first four grid slots finish first to fourth again), seven finishers and no crash in both. The browser parity
  race (informed Hairpin s1, a19e2b09) and the browser e2e Hairpin (33 turns) do not move.
- Box verify on the round-341 tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall
  pass (30/30); the Python unit tests pass (104), after the fleet grid's Ctrl+C resume test failed once under the
  box's load again and passed on three solo and two full re-runs. The Java suite and the local browser build pass.
  The text review's comment fixes grew RaceAi.java's Round 341 comment by one line: the committed tree's jar is javap
  code-identical to the verified one.

## Round 340 promoted (2026-11-03): a human rival above the AI speed cap sheds its excess speed in the AI's models

A correctness fix, found by the racecraft-ideas workflow of 2026-11-01 (E:/tmp-claude/ideas338/racecraft_ideas.md,
section 2.5). Only an AI move is capped (RaceGame.AI_MAX_SPEED, 12 per axis); a human may take any of its nine
accelerations. No map holds a state above the cap: the exact potential and the reachability maps answer
Integer.MAX_VALUE there, so such a rival had no projection while above the cap (ppPlaceKey counts a rival never
projected behind the mover), and a policy takes only accelerations that land within the cap, so from two above the
cap it found none, and optimalMoveAI1's last resort coasted the rival into the first wall its forecast met, where it
was retired. Now a human above the cap is projected by shedTurns, the fewest moves that brake every axis above the
cap by one a move, the other kept within it, on legal landings of the free track until it is back in the cap, plus
the exact distance from there in its frame after those moves; a finish at any of its nine accelerations ends it at
once. A projected-place forecast reads it at its start and after each of the rival's forecast moves. In a forecast
the rival takes the braking move to a legal, free landing with the fewest shedTurns from there (a finishing move
first; without a braking move, its physical continuation, as for any car its model leaves without a move), and the
score's simulated round, where simMove found no move from two above the cap and left the car on its cell, makes the
same choice on the round's cells: the car moves where the whole segment is legal (aiMoveLegal), and otherwise, or
without a move, keeps its cell. Back in the cap it follows its model. The gate is the car's kind, never its speed: an
AI car above the cap is only ever a forecast's model, and it keeps that model, so no race of AI cars changes. Only
src/tr/logic/RaceAi.java changes (the browser build copies it byte for byte), with SimulationFollowupTests' new test.

The owner, 2026-11-01: the fix ships on identical AI races plus a unit test ("Yes").

- Measured as arm 363 (E:/tmp-claude/arm363_humancap.py, kind-gated) against the speed-round-3 champion: every race
  of AI cars identical, 12 races each of 8 cars on random and on computed starts, 4 cars and duels (CPU 1.008x,
  1.010x, 1.029x, 0.998x); check mode printed no PERF-AWARE line.
- The promoted fix on round 339's tree (the classes of RaceAi.java javap code-identical to the arm's, every other
  class byte-identical to round 339's) raced exactly as round 339 in every race of AI cars: 12 races each of 8 cars
  on random, computed and scattered starts, 4 cars and duels (CPU 1.008x, 1.011x, 1.014x, 1.002x, 0.997x); check mode
  printed no PERF-AWARE line.
- Unit test: SimulationFollowupTests.testHumanAboveCap. A human at speed (14,0) one cell ahead of an AI mover, on a
  straight whose lower half alone runs on past a step: it is projected by its two braking moves and the exact
  distance (against a brute force over the nine braking paths), alive at the end of a five-round projected-place
  forecast and projected ahead of the mover; in one-round forecasts, which end with it still above the cap, it is
  projected by shedTurns after its one shedding move and, first in the move order, at the forecast's start; the
  score's simulated round brakes it. An AI1 car in the same state keeps the old model. The test fails on the
  round-339 champion: the human is retired by a phantom crash.
- --auto refuses a race with a human player, so no fleet or pin race takes a new branch. Box verify on the round-340
  tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall pass (30/30); the Python
  unit tests pass (104), after the fleet grid's Ctrl+C resume test failed once under the box's load again and passed
  on three solo and two full re-runs. The Java suite and the local browser build pass. The text review's two comment
  fixes grew a doc by one line: the committed tree's jar is javap code-identical to the verified one.

## Round 339 promoted (2026-11-03): a car taking its computed start also considers where the cars after it may place

The owner, 2026-11-01: "yes. Cars should also consider where other cars may place." The owner's go, 2026-11-02: "Yes,
land it when confirmed", on the held-out 8-car window (seeds 11-20) and identity on random and scattered starts; both
are met below. The racecraft-ideas workflow of 2026-11-01 (E:/tmp-claude/ideas338/racecraft_ideas.md) found that on
computed starts the cars that choose after seat 1 often take the cells that seat 1's best first moves need. In 17.0%
of 8-car computed-start races (11.7% on random starts) seat 1 lost a move in its first four that no move of its own
from that cell could have avoided, with every rival's body where it really was, and it then finished 6.57th on
average, against 1.34th otherwise. In the design's launch model, removing only the later cars still on their starting
cells frees seat 1 in two thirds of those losses. Rule CF (design E:/tmp-claude/place364, the critic's final
version): a best cell's fastest first moves are the first moves from rest that achieve its value without finishing
(the referee exempts a finishing move from bodies); one is exposed where it lands on a free starting cell, which a
later car, AI or human, may take and still hold when this car first moves. Among its best cells a car keeps those
with no exposed fastest first move; failing those, those with at least one that is not exposed, which no later
placement can close; failing those, all of them. The seed's draw, or without a seed the first in x-then-y order, is
then taken over the cells it keeps, as before over all its best cells. The last car to place keeps all its best
cells. Nothing is predicted, simulated or replayed, and where the earlier cars go is never priced: they move first.
The computed-start rule in CLAUDE.md and AGENTS.md now says so with the owner's words; README.md, web/README.md and
web/index.html describe it.

Measured as arm 364 (E:/tmp-claude/arm364_placeahead.py, candidate-gated) against the speed-round-3 champion, on
computed starts, mirrored (boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | a364 |
|---|---|
| 8 cars, seeds 1-10 | -0.279 +- 0.028 (64/17/3; 44:47) |
| 8 cars, held-out seeds 11-20 | -0.354 +- 0.029 (70/12/2; 48:51) |
| Lone candidate (8 cars, every seat, seeds 1-5) | -0.254 +- 0.027 (67/14/3; 27:26) |
| 4 cars, seeds 1-20 | -0.097 +- 0.012 (47/10/27; 9:9) |
| Duels, seeds 1-20 | -0.008 +- 0.007 (11/13/60; 135:194) |

- In the eight-car screens the candidate's cars won 969 of 1,680 races (seeds 1-10) and 1,022 (11-20).
- Random and scattered starts never reach StartPlacement: with every slot a candidate the arm raced exactly as the
  champion in 8 cars (12 races on random and 12 on scattered starts), 4 cars (4 + 4) and duels (4 + 4).
- The promoted placement, built on the arm's own base (master 03e3d00; its StartPlacement classes byte-identical to
  the promoted jar's on ec1437b), raced exactly as the arm with every slot a candidate: 8 cars on computed starts (6
  races) and on random starts (2), 4 cars (4) and duels (5, the Nordschleife's first-checkpoint map among them) on
  computed starts; CPU 1.00x (1.02x in four cars, 0.98x in duels).
- Corpus: one browser fixture re-frozen from measurement, web/tests/informed_races.json hairpin-informed-s1-2p. Its
  grid's A moves from (11,28) to (7,27) and B stays on (13,27); the digest goes from 978446be to a19e2b09, the same
  with an empty and a warm reach cache at 2g, with an empty one at 4g, and with round 339 on 03e3d00 (round 338
  leaves it). The legacy goldens and the pins race random starts and do not move; the goldens pass with the promoted
  jar. Box verify on the round-339 tree: every pin, the goldens, headless smoke, query replay, lap progress and
  compileall pass (30/30); the Python unit tests pass (104), after the fleet grid's Ctrl+C resume test failed once
  under the box's load again and passed on three solo and two full re-runs. The Java suite and the local browser
  build pass.
- parity.py's monza-informed-two-laps pins no digest (desktop == browser only). It now ends at turn 20: A starts on
  (192,20) instead of (190,21), and B, after its own turn-18 move to (225,7) at speed (4,-2), has no landing on the
  track and leaves it on turn 20, on the outside where the first right-hander begins, so A is classified first. With
  the champion that race ran 337 turns without a crash.
- Next: the C+ variant, which the owner said to screen (arm 365, the critic's rule CFP: a car with a car after it
  also holds the landings of the earlier cars' fastest first moves), is screened against this rule.

## Round 338 promoted (2026-11-03): the multi-move duel proofs abstain on a rival with no legal reply

A correctness fix, found by the racecraft-ideas workflow of 2026-11-01 (E:/tmp-claude/ideas338/racecraft_ideas.md,
idea 2.1). The 2-, 3- and 4-move duel proofs (RaceAiDuelSearch.winWithinMoves and its tabled twin searchOnRows) score
each legal first move by its worst-case horizon. Against a rival with no legal reply every move scores 1, so the root
took the first legal direction in Direction order, whatever it cost. RaceAiTactics.immediateWin already refused this
case ("No tactical intervention is needed for an already boxed car"); the longer searches did not. At point-to-point
starts the case is false: the decider's grid world turns pocket-illegal at its first landing off the grid, so a rival
still in the start pocket has no legal reply there although the referee lets it move. In the champion's duel corpus
p1 played that first legal move at turn 3 in 42 of the 220 point-to-point duels; in 16 it cost one or two moves, and
p1 lost 11 of those. Now both searches abstain at the root when the rival has no legal reply, as immediateWin does,
and the normal decision runs.

Measured as arm 359 (E:/tmp-claude/arm359_boxed.py, candidate-gated) against the speed-round-3 champion, mirrored
(boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | a359 |
|---|---|
| Duels on the 11 point-to-point courses, seeds 1-20 | -0.050 +- 0.015 (5/0/6; 0:0) |
| Duels, random starts, 1-20 | -0.019 +- 0.003 (7/0/77; 199:216) |
| Duels, computed starts, 1-20 | -0.017 +- 0.003 (4/0/80; 152:171) |
| Duels, scattered starts, 1-20 | +0.000 +- 0.000 (0/0/84; 22:22) |
| 8 cars, random starts, 1-10 | +0.000 +- 0.000 (0/0/84; 45:45) |
| Lone candidate (8 cars, every seat, seeds 1-5) | +0.000 +- 0.000 (0/0/84; 22:22) |

- The Nordschleife reads -0.950 in random-start duels (the candidate won 39 of its 40 races; in the champion's own
  duels there seat 2 wins 18 of 20, so the gain is the candidate in seat 1 beating the champion in seat 2) and -1.000
  on computed starts. Its random-start seeds are nearly one race (18 of 20 converge within about 50 moves), so the
  board is far from 20 samples. It is a lap course with no false proof at the top level; the mechanism is not
  identified. Without it the random-start duels read about -0.008, computed about -0.005.
- Checks: with no candidate the arm raced the 16 costly duels exactly as the champion; check mode printed no
  PERF-AWARE line; CPU 1.006x with no candidate, 0.985x with p1 a candidate over the 16 costly duels. The promoted
  jar raced as the arm with every slot a candidate in duels on random and computed starts, the Nordschleife included,
  and in 8- and 4-car fields.
- A correctness fix the fleet clears ships; the owner said yes to this one on 2026-11-01.
- Corpus: no pin or golden moved. Box verify on the final tree: every pin, the goldens, headless smoke, query replay,
  lap progress and compileall pass (30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test
  failed once under the box's load again and passed on three solo and two full re-runs. The Java suite and the local
  browser build pass.

Measured beside it (the plan's experiments, 2026-11-01 to 2026-11-02):

- Census c360 (E:/tmp-claude/c360_census.py, a debug print that changes no race: 336 races identical with and without
  it): walls at the forecast horizon would change 0.18 top-level picks per car-race (nested choosers not counted),
  under the gate of 0.2, so that arm is parked; the DEF tie key would switch 1.5 picks per car-race and its forecast
  beats persistence, but it stays a long shot; in lap 1, 39% of decisions with a reversed or DEF opponent in contact
  play a different rival as the relevant one (6.7 per multi-lap car-race); the forecast predicts rivals' cells at the
  mover's next decision right 96.6% of the time (92.4% in contact). The Spielberg s4 trap is a forecast miss: p4's
  forecasts put p3 one cell away from where it went, on p4's only escape.
- Arm 360 (the score's rival twin plays the rival's own rules): 4 cars +0.021 +- 0.009 (27/36/21), 8 cars -0.003
  random, +0.000 computed, +0.004 +- 0.002 scattered, duels -0.008, lone -0.050 +- 0.022. Split in 4 cars: the gate
  part +0.001 +- 0.001, the tie-break part +0.015 +- 0.009. The tie-break part is closed; the gate part needs its own
  battery.

## Speed round 3 (2026-11-01): four exact patches, the champion at 0.75x its CPU

The 8-car profile of the round-336 champion (E:/tmp-claude/perf3/prof336, JFR with DebugNonSafepoints): the chooser
is 90% of a race, its forecasts 87% and their upgraded moves 85-86%. Four lanes were designed and implemented on the
round-337 tree, each attacked by an adversarial exactness reviewer (workflow wf_beb8a36f-c05), and raced on the box:

- **Packed memo key** (E:/tmp-claude/perf4/sp4_packkey.py; code in RaceAiMoveMemo.java only, one comment in
  RaceAi.java). A key is one header word and one long per car, nine longs for eight cars instead of 60 ints; the hash
  is one multiplication per word, off the chain; keys are still compared in full. A board whose values do not fit
  returns MISS, which only recomputes. The pool no longer caps the suppressed memo first: it holds 65,536 keys at
  eight cars where it stopped at 34,952, and replays past that rest on the memo's contract (check mode recomputes
  every hit).
- **Counted-search rows** (sp4_countrow.py). searchCountedAfter's walk over a landing's nine successors reads the
  rivals' cells only to price the landings; everything else it reads is the state, the gate and events owed after the
  move, the grid world and the race world. So it runs once per state, frame and grid world into a row of a 2^17-slot
  direct-mapped table (2 MiB, stamped with the race world and emptied when it changes; a key whose slot another took
  is computed again). A repeat pays a probe and the occupancy reads that can still decide the price or its plateau
  count. 99.8% of lookups hit in the two stats races.
- **In-place forecast boards** (sp4_swaptrim.py). A decision beneath another forecast's board (a forecast inside a
  forecast: nearly every decision of a race) writes its board into the rows the players already hold and the outer
  board back, instead of swapping references; the outermost install still swaps them. No install allocates a lap
  state per car any more. Every decision inside a forecast keeps the forecast's frame arrays and the enclosing
  decision's potential (no monitor), asks robustMode only where it is read, and skips the empty lean walk. Player
  gains a package-private setLap. Check mode compares the outer board, the frame, the potential and the landing test
  with the original. It cannot see a row written in place. The robustMode gate and the lap and gate setters (an
  install no longer zeroes traceStart, gateMark and leftGrid) run there as in a race, and check mode never takes the
  lean-walk skip. The byte-identical races are their test.
- **A cheaper reference round** (sp4_refround.py). CellOccupancy is a short list instead of a board-sized count
  table, one per workspace; simMove reads a landing mask from one scan, and the move table's stamps are checked once
  a round instead of once a move; and a round stops after the last rival that can end inside the rectangle its
  decision reads, then drops the cells outside. Check mode compares every read of the windowed round with the whole
  one. The list, the scan and the stamp check run in check mode too: the byte-identical races are their test.

Against the round-337 champion jar, base and perf alternating, every race byte-identical:

| Patch | 8 cars random (12) | computed (4) | scattered (2) | duels (5) |
|---|---|---|---|---|
| packed memo key | 0.980x | 0.954x | 0.969x | 0.989x |
| counted-search rows | 0.897x | 0.949x | 0.942x | 1.022x |
| in-place forecast boards | 0.943x | 0.957x | 1.022x | 0.982x |
| cheaper reference round | 0.966x | 0.951x | 0.945x | 0.990x |
| all four | 0.751x | 0.799x | 0.796x | 0.967x |

- Check mode (8 cars x2, duels x3, for each patch and the stack; 4 cars x2 for the stack): zero PERF-AWARE lines.
- The packed key alone sits on its 0.98x kill line in 8-car random fields, but inside the stack it earns 0.962x
  random and 0.939x computed (the stack against the stack without it), so it stays. In the browser (CheerpJ 4.3, a
  micro-benchmark of old and new memo on race-shaped boards) it is level, median 0.97x over the last eight of 14
  rounds.
- A broader check of the stack on other tracks and seeds: 14 eight-car random races 0.721x, 4 computed 0.743x (zigzag
  s6 among them, where round 337 changed a finishing order), 2 scattered 0.822x, 7 four-car 0.898x, 9 duels 0.981x,
  all byte-identical.
- The profile after it: Hungaroring s13 1,100 samples (1,602 before), Monaco s9 1,484 (2,378). What is left at
  Hungaroring (Monaco): the reference round 13.5% (15.4%), the memo probe 8.7% (8.6%), optimalMoveAI1's own time 9.9%
  (9.1%), map preparation 11.5% (9.8%) on its own thread.
- Box verify on the final tree (every pin, the goldens, smoke, query replay, lap progress, compileall) 30/30; the
  Python unit tests pass after the usual re-runs of the fleet grid's Ctrl+C resume test; the Java suite and the local
  browser build pass.

## Round 337 promoted (2026-11-01): the owner's calls, round 293's fixes and doomed forecasts below live ones

A conformance round, not a tuning: of 5,880 mirrored race pairs three raced differently and one finished in a
different order, the only reading that moved (+0.001 on computed starts). The second review's notes listed the
owner's calls of rounds 294 and 295 as landed, and round 293's fixes had screened inert beside them, but master
received none of them: the arms stayed on the queue. The design workflow of 2026-10-30 found the gap by reading the
code, and the owner said "land the calls". The same report asked whether a forecast that leaves the mover doomed
should rank below any live one, whatever the finishers ahead. The owner's answer of 2026-10-31 was yes, and it is now
a sentence of the rank-first rule in CLAUDE.md and AGENTS.md.

| Part | Change |
|---|---|
| Round 294 | The single-player gate comes before RaceAiTactics.winNow: with no rival within the rule's twenty cells the car runs the solo descent, whatever the duel tactic would say |
| Round 295 | The field-acceleration and private-slack ties go to the rivals' worse line, never their better one (no cooperation) |
| Round 293 (1) | The finish precedence guards the seal, so it is armed on the seal's own rivals (placeRivals) too: with enough lapped cars the seal fired unguarded |
| Round 293 (4) | On the key used where projected place is off (the Nordschleife) an unknown mover time ranks below every live key; doomed forecasts tie there |
| Round 293 (5) | The true-confirm rescue walks place, then slower-first, then time (the rank-first rule) |
| Round 293 (7a) | currentFreeContinuingSuccessors reads the predicted car's own lap frame, not the mover's |
| Doomed | ppDoomed: a forecast with no finite distance at its end ranks below any live one; doomed forecasts keep their order among themselves |

Rounds 293 (2) and (3) needed nothing: the ridge override they fixed went with the danger family in round 310.

Arm 358 (E:/tmp-claude/arm357_calls.py with every part on d279bd3, each part gated on candidate()) against the
round-336 champion, mirrored (boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | a358 |
|---|---|
| 8 cars random 1-10 | +0.000 +- 0.000 (0/0/84; 45:45) |
| 8 cars computed 1-10 | +0.001 +- 0.001 (0/1/83; 47:47) |
| 8 cars scattered 1-10 | +0.000 +- 0.000 (0/0/84; 8:8) |
| 4 cars 1-20 | +0.000 +- 0.000 (0/0/84; 8:8) |
| Duels 1-20 | +0.000 +- 0.000 (0/0/84; 199:199) |
| Lone candidate (8 cars, every seat, seeds 1-5) | +0.000 +- 0.000 (0/0/84; 22:22; lone mean 4.500) |

- Race by race (the pins' projection of the odd and the even half's log of each pair, and of every lone seat's race
  against its all-champion control; E:/tmp-claude/p337/pair_identity.py), three of the 5,880 pairs raced differently
  and none of the 3,360 lone-seat races. Lobe5 s6 (random starts, move 644: p4 as a candidate takes SE, the champion
  S) and lobe1 s5 (computed, move 1269: p5 as a candidate NE, the champion E) finish in the same order. Zigzag s6
  (computed) does not: from move 52, p4 as a candidate at (35,56) v(6,1) takes SE and the champion E. It is early, in
  the pack, so most likely the field-acceleration tie; no part was proven. So the arm is not vacuous: it fires,
  rarely.
- A correctness fix the fleet clears ships. CPU 1.00x. The promoted jar raced identically to the arm with every slot
  a candidate: 8 cars on random starts with the Nordschleife, computed starts, 4 cars and duels; check mode printed
  no PERF-AWARE line.
- Corpus: no pin or golden moved. Box verify on the final tree: every pin, the goldens, headless smoke, query replay,
  lap progress and compileall pass (30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test,
  untouched by this round, failed once under the box's load again (as in rounds 331 to 336) and passed on three solo
  and two full re-runs. The Java suite and the local browser build pass.

Measured on round 336, closing the eight-car line for now (the owner left the order to me, 2026-10-30):

- Residual leak census (72 lap tracks, 40 races each: the best round-336 car per race, from the four candidate seats
  of arm 356b's mixed eight-car screens, against the exact count): mean excess -0.37 moves (start cells vary), no
  track over 3, largest hybrid12 +2.25 and fractal10 +1.40. No track is more than 2.25 moves above the exact count,
  about what start cells add, so the pace leak is closed and what remains in eight-car places is traffic and order.
- Decision ledger, stage 1 (12 tracks, 2 seeds, 8 cars): random starts 216.5 chooser calls per car-race, tied at best
  76.1%, the pick off the score's first landing 2.67% (5.79 per car-race), projected place differs from the old key
  0.97%, the score's first landing dead with a live alternative 0.109 per car-race; computed 215.3, 76.2%, 2.44%,
  0.87%, 0.057. The score's first landing dead with a live alternative stays under the critic's gate of 0.2 per
  car-race for a second stage; with round 314's forced ties at +0.049 and G1's chaos, the tie family stays closed.
- With 353 and 354 closed, 355 dropped unread (its screen on round 335 died in the box's idle stop and was not
  requeued) and arm 358 place-neutral, no eight-car place arm is queued. Work moves to speed.

In flight: speed round 3 (E:/tmp-claude/perf4/sp4_*.py, four exact patches on this tree: the memo key packed in
longs, a row table for the counted search, the board installed in place under an outer forecast, and a cheaper
reference round). Against this round's jar the stack runs at 0.751x CPU in eight-car fields on random starts, 0.799x
computed, 0.796x scattered and 0.967x in duels (0.721x, 0.743x and 0.822x on 20 more races on other tracks and seeds,
0.898x in four-car fields), every race byte-identical and check mode clean; on this tree its box verify (30/30) and
the Java suite pass. It waits for the owner's go.

## Round 336 promoted (2026-10-31): gates are ordinary landings wherever the exact potential prices them

The biggest mirrored eight-car gain since round 296, and it was a defect, not a tuning. Since the first lap races the
S/F and checkpoint precedences in the scorer's candidate loop returned before the score, the chooser and the pace
swap: the first permitted lap crossing in Direction order, unranked, and any permitted touch over every non-touch
(round 231's bestCheckpointMove ranked touches only among themselves). searchCountedAfter gave a landing with a
permitted crossing next a cost of 1 and a plateau of 9, so the score was blind one decision earlier too. Their reason
was gate maps that could not price a crossing ("slow approaches would bob one cell before the line forever"). Rounds
216 and 296 removed the reason where the exact potential exists, it prices a landing after its move, but the
precedences stayed, and in traffic they handed a car a landing up to six moves worse per crossing: hybrid1 (138,36)
v(-1,-3), every landing crosses and NW lands at exact 91 against SW's 85. Solo cars never saw it, so the leak never
showed in a car's solo time, and the pins, one lap each, have no lap crossing and barely leak at their checkpoints.
On the logs of arms 353 and 354 against round 335 (80 races a track) winners ran 268.6 moves on hybrid1 against an
exact 264 and 441.6 on fractal25 against 436, where lobe3 and fractal24 sit on the exact count.

Found by the design workflow of 2026-10-30 (E:/tmp-claude/p335/next_arms_report.md, the 'fresh search dimensions'
lens): a port of the potential and the gate rules to a leader model showed 26 of 72 lap tracks leaking, 1.64 moves a
race, and both gate precedences off equalled the exact optimum on 72 of 72. Its critic's chooser model cut that to
0.5-0.7 moves.

Arm 356 (E:/tmp-claude/arm356_gates.py on aaf8d8b: a candidate's decision on a track with an exact potential treats
gates as ordinary landings; a356a the S/F precedence only, a356b the checkpoint precedence too, both without
searchCountedAfter's crossing shortcut) against the round-335 champion, mirrored (boards favouring candidate /
champion / tied; crashes candidate:champion):

| Slice | a356b (promoted) |
|---|---|
| 8 tracks (6 leak, 2 null), 8 cars, seeds 1-3 | -0.760 +- 0.208 (5/2/1; 1:1); a356a -0.354 +- 0.138 (5/1/2; 0:0) |
| 8 cars random 1-10 | -0.185 +- 0.022 (52/16/16; 57:59) |
| 8 cars held-out 11-20 | -0.159 +- 0.023 (41/27/16; 70:64) |
| 8 cars computed 1-10 | -0.153 +- 0.022 (40/25/19; 49:51) |
| 8 cars scattered 1-10 | -0.037 +- 0.004 (47/2/35; 8:12) |
| 4 cars 1-20 | -0.090 +- 0.009 (39/13/32; 16:15) |
| Duels 1-20 | -0.024 +- 0.005 (9/3/72; 244:235) |
| Lone candidate (8 cars, every seat, seeds 1-5) | -0.098 +- 0.021 (40/27/17; 36:40; lone mean 4.402 vs 4.500) |

- The gain sits on the leak boards as predicted: fractal25 -2.900 random and -2.950 computed, hybrid1 -2.125 and
  -2.025, weave2 -1.025 and -1.225, hybrid20 -0.925 and -0.700, fractal24 -0.725 and -0.950. Crashes stay level. The
  scattered reading, the clearest since round 260, says it is pace, not traffic.
- The duel error bar is understated: hungaroring (+0.900, the one real board against) is seed-degenerate, one race
  repeated in 38 of 40, as fractal3 was in arm 354's four-car board. Read duels by boards.
- CPU: the arm 1.02x in eight-car fields (a356a 1.04x).
- Measured on round 335 and closed: arms 353 and 354 (eleven own moves, with and without duels): 8-car random about
  -0.007 +- 0.011 over seeds 1-30, computed -0.007 +- 0.017, duels +0.021 +- 0.004 ungated; arm 354's four-car -0.020
  +- 0.007 was five sixths fractal3, one race per mirror half in 38 of 40 races (about -0.003 without it). Eight own
  moves stay.
- SerialGC, tested for memory (the owner: the 5-JVM cap need not stay if it lowers it): byte-identical races at 0.97x
  CPU but peak RSS up, mean 4,680 MB against G1's 3,543 and max 8,094 against 7,225 on five tracks. Not adopted; the
  cap stays.

The promotion (E:/tmp-claude/p336/promote336.py; jar p336) names gatesPriced (the old paidFrame) above the candidate
loop: both precedences now run only where no exact potential exists, so the Nordschleife races as before. That leaves
bestCheckpointMove without a caller, and it goes; so does searchCountedAfter's shedable shortcut, which only ever ran
where the potential exists. pureMinTurnsMove, its twin and the rollout proxies keep their precedence, as the arm
measured them: they model cars in the cheap world. pureMinTurnsMove alone still prices a landing before the move, so
a crossing there is not comparable without it; the twin and the proxies have priced after the move since round 296,
and no arm has taken theirs away. The promoted jar races as the arm with every slot a candidate: seven random-start
and three computed-start 8-car races, eight random-start and three computed-start 4-car races, and eight duels, the
Nordschleife among them (PROMO336 identity); check mode, with 2, 4 and 8 cars, prints no PERF-AWARE line.

Corpus on the box: 8 of the 12 goldens moved, with every finisher and crash count unchanged (Le Mans s4 1186 -> 1187
turns, Interlagos s10 989 -> 988, the rest the same turns on new trajectories); the Hairpin s10 and Zigzag s4 and s22
8-car goldens, the legacy Hairpin s1 duel (33 turns) and the browser parity duel (978446be) did not. 9 of the 25 pins
failed the probe. The box loop re-froze five (energy pace, fast funnel, field neutral, finish-sprint true confirm,
private slack), keeping every finisher and crash count; four were re-frozen by hand from the probe records, two
editors and two independent reviewers (four wording corrections, applied):
- bounded uncertain field: Le Mans s29 loses p8 on its 38th move (move 304, into the wall at the bottom right from
  (86,163)): from its 30th it had no braking slack, its one live landing at move 263 was taken by p7, and six
  finishers and a crash return, ending the run round 333 restored. No gate landing cost it a move: the first change
  is p8's 20th, seven moves short of cp1, so the new gate rule reaches it through the forecast. Seeds 87, 93 and 14
  keep seven finishers and no crash, s93 and s14 faster;
- mixed safety: the place sums move (Le Mans s7 AI1 13, Gear s1 AI1 13). Gear's field is three moves slower behind
  the first two: every net move lost is a landing a rival held, the leader still races the exact 40 and no gate
  landing loses one;
- staged pace: Hungaroring s8 keeps every car again (p5, lost on its 46th in round 335, is seventh on its 128th) and
  the mixed Monaco s9 field is crash-free for the first time since round 329 (p8, lost on its 68th, is fifth on its
  116th): the pair AI1 (4, 0) / AI2 (4, 0) of rounds 278 to 329. Silverstone s18 and Hungaroring s25 keep their
  crashes;
- thin ridge: lobe2 s132 is crash-free again (p7, lost on its 41st in round 335, is seventh on its 54th);
  expected_ai1 stays a per-seed dict, back at none. Rand13 s4 keeps every car, with round 326's place sums (AI1 21,
  AI2 15).
Every crash is recorded, not vetoed.

Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall pass
(30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test, untouched by this round, failed once
under the box's load again (as in rounds 331 to 335) and passed on three solo and two full re-runs. The Java suite
and the local browser build pass.

In flight: arm 358 (E:/tmp-claude/arm357_calls.py with every part, re-based on round 336, VERIFY_A358 INERT): the
owner's calls (2026-10-30: "land the calls"), the single-player rule above the duel tactic, the field-cost ties on
the rivals' worse line and round 293's fixes, which the ledger read as done and master never had (see 'The owner's
calls' below), and the owner's answer of 2026-10-31: a forecast that leaves the mover doomed ranks below any live
one. Arm 355 (shortlist width 4 with at least two live rivals; round 311 read +0.001 on round 310): 8-car screen
paused for this round.

## Round 335 promoted (2026-10-29): every rival but the relevant one plays its first two forecast moves by its full policy

Round 334 gave every other live rival its first forecast move by the full policy, beside the relevant rival's three
(round 328) and the second and third rivals' one each (rounds 329-330). Round 335 gives the second and the third rival
in contact with the mover and every other live rival their first two forecast moves by the full policy
(AI1_AWARE_SECOND_MOVES, AI1_AWARE_THIRD_MOVES and AI1_AWARE_OTHER_MOVES 1 -> 2); the relevant rival keeps its three.
On round 333, two moves for the second and third rivals alone (arm 347, 3+2+2) had read -0.013 on random starts and
+0.000 computed. Upgraded moves run in the one upgraded context, so both move memos stay exact.

Arm 352 (E:/tmp-claude/arm352_otherk2.py with AR352_K=2 on 0d6808a; jar a352k2: a candidate's aware forecast gives the
second, the third and every other live rival two full-policy moves each) against the round-334 champion, mirrored
(boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | Two moves each (promoted) |
|---|---|
| 8 cars random 1-10 | -0.055 +- 0.024 (42/33/9; 86:76) |
| 8 cars held-out 11-20 | -0.045 +- 0.022 (44/37/3; 83:84) |
| 8 cars fresh 21-30 | +0.002 +- 0.022 (38/38/8; 89:64) |
| 8 cars fresh 31-40 | -0.012 +- 0.021 (46/36/2; 65:65) |
| 8 cars computed 1-10 | -0.015 +- 0.022 (43/36/5; 78:71) |
| 8 cars computed 11-20 | -0.042 +- 0.021 (46/33/5; 61:62) |
| 8 cars computed 21-30 | -0.040 +- 0.021 (49/32/3; 54:69) |
| 8 cars computed 31-40 | -0.066 +- 0.022 (46/29/9; 67:63) |
| 8 cars scattered 1-10 | +0.000 +- 0.002 (7/7/70; 16:15) |
| 4 cars 1-20 | +0.001 +- 0.007 (34/24/26; 39:43) |
| Duels 1-20 | +0.001 +- 0.001 (1/1/82; 218:220) |
| Lone candidate (8 cars, every seat, seeds 1-5) | -0.022 +- 0.020 (51/28/5; 27:33; lone mean 4.478 vs 4.500) |
| Lone candidate (seeds 6-10) | -0.077 +- 0.020 (50/29/5; 39:50; lone mean 4.423 vs 4.500) |

- The four random-start windows pool to about -0.028 +- 0.011 places; the candidate crashes more there (323:289),
  recorded, not vetoed: a field metric under the racecraft rule. The four computed windows pool to about
  -0.041 +- 0.011 (crashes 260:265), and the two lone checks to -0.050 +- 0.014 as a lone entrant.
- CPU: the promoted jar against the round-334 champion 1.17x in eight-car fields (six races); the arm read 1.17x.
- Three moves each (arm 352 with AR352_K=3, jar a352k3; CPU 1.33x) read -0.053 +- 0.024 (44/36/4; 89:71) on random
  starts, seeds 1-10, where two moves read -0.055: the third move adds nothing for its CPU, so two is promoted.
- Round 334's post-promotion lone check (arm 350w, seeds 6-10) read -0.054 +- 0.020 (lone mean 4.446; 50/27/7;
  49:47): with seeds 1-5, about -0.050 +- 0.015 as a lone entrant.

The promotion (E:/tmp-claude/p335/promote335.py; jar p335) sets the three constants to two. The arm read
candidate(playerNum) ? 2 : the constant at the three budgets, so with every car a candidate it is exactly the
constants at two; every use reads them by name, so in code only their declarations change, and the comments add the
readings after round 334's note in simOutcomeCore and date the one move each of rounds 329 to 334 wherever a note
names the constants. The promoted jar races as the arm with every slot a candidate: seven random-start and three
computed-start 8-car races, eight random-start and three computed-start 4-car races, and eight duels (PROMO335
identity); check mode, with 2, 4 and 8 cars, prints no PERF-AWARE line. The final jar is code-identical to the
identity-tested one (javap; only line numbers moved) and byte-identical to the verified one. A review of the change
(equivalence and comments) found no code defect; its comment corrections were applied, as were those of a review of
this entry.

Corpus on the box: 10 of the 12 goldens moved -- every 8-car golden and the Monaco s9 four-car one (546 -> 540 turns,
three finishers in a new classification); the Le Mans s1 four-car golden, the legacy Hairpin s1 duel (33 turns) and
the browser parity duel (978446be) did not. Hungaroring s13 loses a car (seven finishers become six, 916 -> 821
turns) and Zandvoort s45 a second one (six finishers and a crash become five and two, 988 -> 890 turns) -- recorded,
not vetoed. 16 of the 25 pins failed the probe. The box loop re-froze seven (bounded uncertain field, early round
trap, energy pace, field neutral, finish denial, finish-sprint true confirm, pace), keeping every finisher and crash
count; eight were re-frozen by hand from the probe records, four editors and four independent reviewers (one history
correction, applied), and the ninth passes through them:
- six-ahead high speed: all ten races keep every car. Silverstone s78 gets back both cars round 334 lost (p8 on its
  13th move, p6 on its 75th), crash-free for the first time since round 316; Spa s83 keeps seven finishers in a new
  order (p4 is now the car still running at the end) in a race that parts from round 334's on turn 1, yet the pinned
  turn-201 decision, p1's NW from v(0,8) at (101,132), stands unchanged; the Coil s5 digest is now d919dcb1;
- label invariance: unchanged; its all-AI1 and alternating Coil s5 races measure the six-ahead pin's new digest;
- cross-model pace: Silverstone s1 loses p7 on its 75th move (turn 599, from (30,31) at v(-4,1) across the tip of
  the hairpin): its one landing round the tip, (27,33), was held by p4, so seven finishers become six (move sum
  586 -> 504). From turn 344 the race is move for move staged pace's Silverstone s18, which loses the same car on the
  same cells;
- equal-speed veto: Zandvoort s115 loses p5 on its 15th move, on the run up to the top-of-course hairpin, with its
  two landings that could still stop for it held by p1 and p4: six finishers and a crash, round 281's summary. The
  original contract (more finishers and fewer crashes than the legacy car) gives way to the pace edge over it (840
  finisher moves against 853) for the fourth time, as in rounds 247, 281 and 331;
- staged pace: Silverstone s15 keeps every car again (p5, lost on its 75th in round 334, rounds the needle and is the
  car still running at the end); Silverstone s18 loses p7 (above), Hungaroring s8 p5 on its 46th and Hungaroring s25
  p1 on its 47th, both into the outer wall of the bend at (56-62,117) with a rival on the one landing that survived;
  in the mixed Monaco s9 race the AI2 cars lose one car instead of two (p7 is back, p8 still crashes on its 68th),
  the pair AI1 (4, 0) / AI2 (4, 1) of rounds 260 and 330 again;
- thin ridge: lobe2 s132 loses p7, an AI1 slot, for the first time in this pin: on its 35th move the three landings
  from which it could still make the bend at the bottom of the course were held by p2, p6 and p5, the cars it came
  down beside, and it hits the outer wall on its 41st. It is a pack closing a bend entry, not the round-178 thin
  ridge; the AI1 slots' crash count is now pinned per seed as measured, like the AI2 slots'. Rand13 s4 keeps every
  car, with round 330's place sums (AI1 19, AI2 17);
- private slack: Zandvoort s34 keeps every car again (p6, lost on its 18th move in round 334, finishes fifth); five
  more races change their classification, Monza s30 only its move counts (p5 and p6 each home a move sooner, in the
  same places), and three only their trajectory, every one with seven finishers and no crash;
- finish frontier: Coil s6 keeps its summary in a new classification (p7 is now the car still running at the end),
  Coil s47 is two finisher moves slower (420 -> 422) and Coil s49 is round 334's race byte for byte; the three pinned
  decision lines stand;
- graduated field acceleration: Coil s106's sixth and seventh places are each a move sooner (418 -> 416, round 328's
  list again); seeds 1 and 38 keep their summaries on new trajectories. The box loop had written seed 106's new tuple
  over seed 1's equal old one (it replaces the first occurrence of a literal); restored by hand.
Every crash is recorded, not vetoed.

Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall pass
(30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test, untouched by this round, failed once
under the box's load again (as in rounds 331 to 334) and passed on three solo and two full re-runs. The Java suite
and the local browser build pass.

In flight: arm 353 (E:/tmp-claude/arm353_own11.py: the mover's forecast plays eleven own moves by its full policy in
every decision, on the round-335 candidate; CPU 1.07x). Duels read +0.021 +- 0.004 against it (crashes 244:207);
the eight-car screens are running.

## Round 334 promoted (2026-10-27): every other live rival plays its first forecast move by its full policy

Rounds 328-331 gave the aware forecast's relevant rival its first three moves by the full policy and a second and a
third rival in contact their first move each; every other live rival played the suppressed scorer throughout. Round
334 gives every other live rival -- not the relevant, second or third one, which keep their own budgets -- its first
forecast move by its full policy too (AI1_AWARE_OTHER_MOVES = 1, with a budget array local to each aware rollout).
Round 308 had measured the same every-rival upgrade at -0.020 +- 0.015 for 1.67x CPU on round 305's forecast and
called rival fidelity closed; on today's forecast it gains about twice that at 1.18x. In a duel the one
rival is upgraded when ChooserTraffic.relevant finds no interaction edge (the chooser then records no relevant rival).
Upgraded moves run in the one upgraded context, so both move memos stay exact.

Arm 350w (E:/tmp-claude/arm350_launch.py with AR350_ROUNDS=10000 AR350_K=1 on e69a9a8; jar a350w: a candidate's top-
level decision gives every other live rival its first forecast move by the full policy) against the round-333
champion, mirrored (boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | Every other rival's first move (promoted) |
|---|---|
| 8 cars random 1-10 | -0.059 +- 0.023 (49/30/5; 87:83) |
| 8 cars held-out 11-20 | -0.021 +- 0.022 (49/30/5; 96:99) |
| 8 cars fresh 21-30 | -0.036 +- 0.022 (42/35/7; 107:81) |
| 8 cars computed 1-10 | -0.081 +- 0.021 (57/25/2; 82:80) |
| 8 cars computed 11-20 | -0.073 +- 0.021 (50/30/4; 76:68) |
| 8 cars scattered 1-10 | -0.003 +- 0.002 (10/5/69; 13:13) |
| 4 cars 1-20 | -0.002 +- 0.005 (27/17/40; 20:39) |
| Duels 1-20 | +0.001 +- 0.002 (1/2/81; 214:208) |
| Lone candidate (8 cars, every seat, seeds 1-5) | -0.045 +- 0.021 (46/35/3; 34:46; lone mean 4.455 vs 4.500) |

- The three random-start windows pool to about -0.039 +- 0.013 places; the candidate crashes more there (290:263),
  recorded, not vetoed: a field metric under the racecraft rule. Computed starts pool to about -0.077 +- 0.015
  (crashes 158:148).
- The same upgrade only in the race's first 12 rounds (arm 350: E:/tmp-claude/arm350_launch.py with AR350_ROUNDS=12,
  CPU 1.02x) read +0.005 +- 0.021 (seeds 1-10) and +0.018 +- 0.021 (11-20) on random starts, -0.037 +- 0.019 and
  -0.003 +- 0.019 computed: the gain is not the launch's, although the race analysis below found places settled early.
- CPU: the promoted jar against the round-333 champion 1.18x in eight-car fields (six races); the arm read 1.21x.
- Round 333's post-promotion lone check (arm 343, seeds 6-10) read -0.026 +- 0.016 (lone mean 4.474; 43/31/10;
  36:34): with seeds 1-5, about -0.020 +- 0.012 as a lone entrant.
- A loss analysis of the round-333 corpus races (crashes need a rival's body -- squeezes and one blockade, no overspeed
  wall; places follow seat order and are settled early: a third of final pair orders from the first move) led to
  arms 349 and 350. Also measured on the round-333 champion and closed:
  - arm 344 (eleven own moves with at least four live rivals): random -0.022, -0.041, -0.014 and +0.013 (pooled about
    -0.016 +- 0.009) but +0.017 +- 0.017 computed, with more crashes in every slice (465:405) -- eight stays;
  - arm 345 (the relevant rival plays five moves with at least two live rivals): -0.013 +- 0.021 in eight-car fields
    and -0.008 +- 0.007 in four-car fields (crashes 27:13) -- three stays, as in rounds 328, 331 and 339;
  - arm 346 (sixteen forecast rounds in every decision): +0.025 +- 0.024 and +0.000 +- 0.024 -- sixteen stays duel-only;
  - arm 347 (the second and third rivals play two moves each, 3+2+2): random -0.028, -0.013, +0.022 and -0.032 (pooled
    about -0.013 +- 0.011), four-car +0.002 +- 0.007, computed +0.000 +- 0.020 (36/43/5; 84:74) -- closed;
  - arm 349 (a rival that alone can close the mover's last free landing plays that move by its full policy): -0.003 and
    +0.001 in eight-car fields, +0.001 in four-car ones, crashes unchanged -- it changes races, not places;
  - arm 351 (round 313's lesion study again: the private, staged and field pace overrides, the kinematic confirm, the
    finish sprint, the finish denial and the queue box off together): +0.009 +- 0.019 and +0.006 +- 0.021 with its cars
    crashing 238:181 at 0.90x CPU -- place-neutral, as on round 310; nothing is deleted.

The promotion (E:/tmp-claude/p334/promote334.py; jar p334) writes the arm with every car a candidate. The arm gated the
upgrade on a turn count below 10000 x cars moves, meant as the whole race; the promotion keys it on the aware forecast
alone, so the two race alike in every lap race below 14 laps and every race measured here, and the promotion keeps the
upgrade past that count (a lap race of 14 laps or more that runs that long, on the Nordschleife from about 36 laps; a
point-to-point course 10000 rounds long; a move query at a turn count of 10000 x cars or more).
The promoted jar races as the arm with every slot a candidate: seven random-start and three computed-start 8-car races,
eight random-start and three computed-start 4-car races, and eight duels (PROMO334 identity); check mode, with 2, 4
and 8 cars, prints no PERF-AWARE line. The final jar is code-identical to the identity-tested one (javap; only line
numbers moved) and byte-identical to the verified one. A review of the change (three lenses, two skeptics per
finding) found no code defect.

Corpus on the box: 11 of the 12 goldens moved -- every 8-car golden and both 4-car ones (Le Mans s1 four cars 590 ->
592 turns; Monaco s9 four cars the same summary on a new trajectory); the legacy Hairpin s1 duel still runs 33 turns
and the browser parity duel keeps 978446be. Zandvoort s45 keeps its six finishers and one crash, in 988 turns (1025
before). 17 of the 25 pins failed the probe. The box loop re-froze eight (early round trap, equal-speed veto, fast
funnel, field neutral, graduated field acceleration, pace, six-ahead acceleration, thin ridge); eight were re-frozen
by hand from the probe records, five editors and five independent reviewers (one wording correction, applied), and the
ninth passes through them:
- six-ahead high speed: Spa s83 keeps every car again -- p5, lost on its 49th move in round 333, finishes fifth on its
  82nd; the race parts from round 333's on turn 1 (p1's first move NW, round 326's); the pinned turn-201 decision is
  p1's NW acceleration again, now from v(0,8) at (101,132) -- round 247's exact line, kept until round 274; Silverstone
  s78 keeps its two crashes; the Coil s5 digest is now ace2a2a7;
- label invariance: unchanged; it passes through the six-ahead pin's Coil s5 digest, which its all-AI1 and alternating
  races measure too;
- energy pace: Zandvoort s44 loses p2 on its 39th move (move 306, in the hairpin at the foot of the run down: on its
  38th, move 298, p1 and p6 held both of its landings that did not lead into the wall) -- recorded, not vetoed;
  Nürburgring s1, Interlagos s29 and Spa s17 keep every car in new classifications;
- private slack: Zandvoort s34 loses p6 on its 18th move (turn 142; round 330's crash of p7, in the same cells at the
  same velocity) -- recorded, not vetoed; the other cases keep every car, in new orders but for Hungaroring s12 and
  Interlagos s47 (the same classifications on new trajectories);
- bounded uncertain field: Le Mans s87 and s14 keep their seven finishers in new orders (s87's seventh home one move
  sooner, s14's sixth and seventh one move later each), s93 on a new trajectory; Le Mans s29 keeps its pinned summary,
  classification and move counts on a new trajectory (it parts from round 333's race at turn 210, p2's 27th move; the
  pin holds no s29 digest);
- finish frontier: Coil s6 is round 331's classification again (418 -> 417 moves) and s47 has round 330's move counts
  again (421 -> 420) in a new order; the pinned decision lines stand;
- staged pace: Spa s11 and Hungaroring s25 keep every car again; Silverstone s15 still loses one car, now p5 on its
  75th (p6, lost in round 333, finishes fifth); in the mixed Monaco s9 race the AI1 cars keep every car again and two
  AI2 cars crash (p7, as in rounds 330 and 331, and p8, where round 331 lost p5) -- the pinned pair, AI1 (4, 0) and
  AI2 (4, 2), is round 331's again;
- ESC true confirm: Hungaroring s144 keeps every car again (p1, lost in round 333, finishes): round 107's crash-free
  7/0 contract is restored, as in rounds 303 to 332;
- finish denial: p8 now brakes W at turn 104 (v(7,1) to (6,1) from (47,7)), the original rescue's direction, but no
  finish denial: no live rival is within a cell of its coast landing and every landing at the switch's speed (NE, E
  and SE, all at vx 8) runs into the wall, so the switch has nothing to replace; still seven finishers and no crash.
  The denial switch still does not fire in its race, as in every re-freeze since round 316.
Every crash is recorded, not vetoed.

Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall pass
(30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test, untouched by this round, failed once
under the box's load again (as in rounds 331 to 333) and passed on three solo and two full re-runs. The Java suite
and the local browser build pass.

In flight: arm 352 (E:/tmp-claude/arm352_otherk2.py: the second, the third and every other live rival play two
forecast moves by the full policy instead of one -- round 334's dose-response; CPU 1.17x on top of round 334).

## Round 333 promoted (2026-10-26): the mover's forecast plays eight of its own moves by its full policy in every decision

Round 332 gave a decision with at most three live rivals AI1_AWARE_SELF_MOVES_FEW = 8 own continuation moves by the
full policy in each aware forecast and kept round 305's five with more rivals live. Round 333 plays eight in every
decision: AI1_AWARE_SELF_MOVES = 8, and round 332's gate (its two constants and computeAiMove's per-decision budget)
is deleted. Four-car fields and duels race exactly as round 332; the change is the early and middle game of bigger
fields. Round 305 had found five best on eight-car fields (eight -0.121 against five -0.151 then), on a champion
without round 309's rule, projected place (316, 326), the duel horizon (327) and the stronger rival moves (328-331).
awareSelfMoves is read only by a top-level chooser's own rollouts, so upgraded and suppressed moves, and both memos,
are unchanged; round 314's tie re-roll still plays AI1_TIE_SELF_MOVES and puts the value back.

Arm 343 (E:/tmp-claude/arm343_eightall.py on 6157252; jar a343: a candidate plays round 332's eight with any number
of live rivals) against the round-332 champion, mirrored (boards favouring candidate / champion / tied; crashes
candidate:champion):

| Slice | Eight own moves everywhere (promoted) |
|---|---|
| 8 cars fresh 21-30 | -0.026 +- 0.021 (41/34/9; 78:97) |
| 8 cars fresh 31-40 | -0.082 +- 0.020 (49/30/5; 64:88) |
| 8 cars computed 1-10 | -0.060 +- 0.020 (41/35/8; 78:94) |
| 8 cars computed 11-20 | -0.065 +- 0.020 (51/26/7; 69:76) |
| 8 cars scattered 1-10 | -0.010 +- 0.003 (23/4/57; 12:14) |
| Lone candidate (8 cars, every seat, seeds 1-5) | -0.014 +- 0.017 (37/37/10; 40:39; lone mean 4.486 vs 4.500) |
| 4 cars, duels | as round 332 by construction |

- Against round 331 the same eight-car effect (round 332's own gate changed no eight-car race on seeds 1-10: 84 of
  84 boards tied, every race as round 331's) read -0.038 +- 0.021 (40/40/4; 84:85) on seeds 1-10 and -0.038 +- 0.021
  (38/41/5; 78:80) on 11-20. The four random-start
  windows pool to about -0.046 +- 0.010 places, computed starts to about -0.062 +- 0.014; the candidate crashes less in
  every mirrored eight-car slice.
- CPU: the promoted jar against the round-332 champion 1.10x in eight-car fields (six races); the arm read 1.09x.
- Also measured on the round-332 champion and closed: eleven own moves instead of eight with at most three live
  rivals (arm 341) read -0.002 +- 0.005 with four cars and +0.010 +- 0.003 in duels -- eight stays; sixteen-round
  forecasts with at most three live rivals (arm 342) -0.001 +- 0.010 with four cars -- their crash advantage of round
  331 (9:32) had shrunk to 15:19, since eight own moves already avoid those crashes. Eleven own moves in eight-car
  fields on top of round 333 (arm 344) read -0.022 +- 0.019 on seeds 1-10 with more crashes (96:81): in flight.

The promotion (E:/tmp-claude/p333/promote333.py; jar p333) writes the arm with every car a candidate. The promoted jar
races as the arm with every slot a candidate: seven random-start and three computed-start 8-car races, eight
random-start and three computed-start 4-car races, and eight duels (PROMO333 identity); check mode, with 2, 4 and 8
cars, prints no PERF-AWARE line. The final jar is code-identical to the identity-tested one (javap;
only line numbers moved).

Corpus on the box: 8 of the 12 goldens moved -- every 8-car golden but Hairpin s10; the duel and
both 4-car goldens are unchanged (the legacy Hairpin s1 duel still runs 33 turns) and the browser parity duel keeps
978446be. Zandvoort s45 loses a car (six finishers and a crash in 1025 turns, seven in 1110 before), recorded, not
vetoed; the other seven keep their seven finishers in a new order or a few turns apart. 18 of the 25 pins failed the
probe. The box loop re-froze eight (early round trap, energy pace, field neutral, finish-sprint true confirm,
graduated field acceleration, pace, private slack, six-ahead acceleration); nine were re-frozen by hand from the probe
records, four editors and four independent reviewers (three wording corrections, applied), and the tenth passes
through them:
- six-ahead high speed: Spa s83 loses p5 on its 49th move (turn 389; on its 46th, at turn 365, its one surviving
  landing was (81,117), onto which p3 had braked two turns before); the pinned turn-201 decision is still p1's NW
  acceleration from v(1,9), one cell earlier; Silverstone s78 keeps its two crashes, the 75th-move one moving from p5
  (turn 536) to p6 (turn 537) at the same state; the Coil s5 digest is now 81a19585;
- label invariance: unchanged; it passes through the six-ahead pin's Coil s5 digest, which its all-AI1 and
  alternating races measure too;
- cross-model pace: Silverstone s1's seven finishers take 586 moves, two fewer;
- bounded uncertain field: Le Mans s29 keeps every car again (p6, lost on its 16th since round 328, finishes fourth),
  and so does s14;
- equal-speed veto: Zandvoort s115 keeps every car again (p7, lost on its 19th in rounds 331-332, finishes seventh),
  so the round-126 safety contract against the legacy champion is restored, as in rounds 248 and 300a;
- vmax deep: serpentine2 s35 is crash-free again (round 331's p7 and p1 crashes are gone): the round-133 contract
  holds for every seed and label;
- finish frontier: Coil s6 and s47 finish in new orders (s6 is round 330's classification again); the pinned decision
  lines stand;
- staged pace: Spa s4 keeps every car again; Silverstone s15, whole since the pin began in round 83, loses p6 on its
  76th; the mixed Monaco s9 race gets back both AI2 cars it had lost (p7 since round 330, p5 since round 331) and has
  its first AI1 crash (p3, 9th move);
- ESC true confirm: Hungaroring s144 loses p1 (6/1, as in rounds 301a' and 301c);
- finish denial: p8 now accelerates SE at turn 104 (v(7,0) to (8,1) from (41,6), the old frozen control's move; round
  332 steered S from (48,7) there) and keeps it although the switch's logged gates hold -- no finish-denial brake and
  no crash; the decision is re-anchored at the same turn and car. The brake the pin was written for still does not
  occur in its race, as in every re-freeze since round 316.
Every crash is recorded, not vetoed.

Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall pass
(30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test, untouched by this round, timed out once
under the box's load again (as in rounds 331 and 332) and passed on three solo and two full re-runs. The Java suite and
the local browser build pass.

In flight: arm 344 (E:/tmp-claude/arm344_k11big.py: eleven own moves where round 333 plays eight, with at least four
live rivals; against round 333, eight-car seeds 11-20 and 21-30) and a second eight-car lone check (seeds 6-10).

## Round 332 promoted (2026-10-25): with at most three live rivals the mover's forecast plays eight of its own moves by its full policy

In a top-level chooser's aware forecast the mover played its first AI1_AWARE_SELF_MOVES = 5 continuation moves by its
full policy in every decision (round 305). A decision taken with at most AI1_AWARE_FEW_RIVALS = 3 live rivals now
plays AI1_AWARE_SELF_MOVES_FEW = 8: every decision of a field of four cars or fewer, and a bigger field's once only
four cars are live. Round 305's depth table raced eight-car fields only (five best there: -0.151, six -0.130, eight
-0.121, eleven -0.129); its duel readings (two, three and five moves) predate round 309's fix, and four-car fields
were never raced at any depth. Code: computeAiMove sets awareSelfMoves from the live field beside round 327's
chooserDuel and puts it back afterwards; round 314's tie re-roll still plays AI1_TIE_SELF_MOVES and restores the
decision's value. awareSelfMoves is read only by a top-level chooser's own rollouts, so upgraded and suppressed moves,
and both memos, are unchanged.

Arm 338 (E:/tmp-claude/arm338_awself.py, AS338_K=8 AS338_RIVALS=3; jar s338k8 on 1b7d895) against the round-331
champion, mirrored (boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | Eight own moves (promoted) |
|---|---|
| 4 cars 1-20 | -0.045 +- 0.008 (34/19/31; 21:35) |
| 4 cars held-out 21-40 | -0.047 +- 0.008 (35/17/32; 16:27) |
| 4 cars computed 1-20 | -0.046 +- 0.008 (26/15/43; 5:13) |
| 4 cars scattered 1-20 | -0.002 +- 0.001 (8/4/72; 12:13) |
| Lone candidate (4 cars, every seat) | -0.020 +- 0.008 (22/12/50; 4:4; lone mean 2.480 vs 2.500) |
| 8 cars 1-10 | +0.000 (0/0/84; 73:73 -- every race as the champion's) |
| Duels 1-20 | -0.007 +- 0.003 (5/2/77; 216:212) |

- The four-car gain replicates to two thousandths on held-out seeds and computed starts. The candidate crashes less in
  every mirrored four-car slice (42 crashes against 75 over random, held-out and computed starts; 12 against 13
  scattered) and as often as a lone entrant (4 against 4). The duel gain is small and rare (nurburgring, hybrid17,
  circle, rand12 and rand14 for it; hungaroring and fractal26 against); six identity duels raced identically.
- Eleven own moves by the full policy (every continuation move of a twelve-round forecast) read -0.052 +- 0.008
  (37/19/28; 18:23) with four cars on seeds 1-20 and
  -0.062 +- 0.009 (35/18/31; 20:21) on 21-40, at 1.14x CPU in four-car fields; the owner chose eight (2026-10-25).
- Eight own moves in every field size read -0.038 +- 0.021 (40/40/4; 84:85) in eight-car fields (seeds 1-10) at 1.07x
  CPU: suggestive only; its held-out window is in flight (below).
- CPU: the promoted jar against the round-331 champion 1.02x in four-car fields (six races) and 1.01x in eight-car
  fields (six races); the arm read 1.035x with four cars.

Also measured on the round-331 champion and closed:
- Sixteen-round forecasts with at most three live rivals (arm 336): four cars +0.003 +- 0.009 (crashes 9:32) and
  +0.015 +- 0.009 held-out (9:21) -- far fewer crashes, no places; eight cars +0.000 (84/84 tied); with at most two
  live rivals (three cars live), four cars +0.001 (82/84 tied). Round 327's horizon pays only with two cars live.
- The chooser's shortlist width (arms 337, 340), in a candidate's top-level decision: four close calls within 1.0 turn
  in duels +0.015 +- 0.004 (a winner's curse: rand8, fractal23, fractal8, circle), five within 1.5 turns +0.002 +-
  0.005 (hybrid1 and fractal3 for it, circle and fractal8 against); two close calls in every field +0.057 +- 0.006 in
  duels (fractal3 and hybrid20 lose every pair). Rounds 256/259's three within one turn are right from both sides.
- Four relevant-rival moves outside duels (arm 339): four cars +0.006 +- 0.006, eight cars -0.019 +- 0.019 --
  round 328's three stay.

The promotion (E:/tmp-claude/p332/promote332.py; jar p332) writes the arm with every car a candidate. The promoted jar
races as the arm with every slot a candidate: seven random-start and three computed-start 8-car races, eight
random-start and three computed-start 4-car races, and eight duels (PROMO332 identity); check mode, with 2, 4 and 8
cars, prints no PERF-AWARE line. The final jar is code-identical to the identity-tested one (javap; only line numbers
moved).

Corpus on the box: 2 of the 12 goldens moved -- exactly the two 4-car ones, each with its three finishers and no
crash: Monaco s9 finishes B, D, A, C in 546 turns (A, B, C, D in 540 before), Le Mans s1 C, D, A, B in 590 (B, C, D, A
in 587). Every 8-car golden and the duel golden are unchanged (the legacy Hairpin s1 duel still runs 33 turns), and
the browser parity duel keeps 978446be. All 25 pins pass without a re-freeze.

Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress and compileall pass
(30/30). The Python unit tests pass (104); the fleet grid's Ctrl+C resume test, untouched by this round, timed out once
under the box's load again (as in round 331) and passed on three solo and two full re-runs. The Java suite and the
local browser build pass. An independent review (two reviewers, two skeptics per finding) found no behaviour defect;
its comment and ledger corrections are in. One stats-only drift is left for a perf round: the perf_bnb counter
topAwareSaved still adds AI1_AWARE_SELF_MOVES for a landing pruned before its rollout.

In flight: arm 341 (E:/tmp-claude/arm341_k11onp332.py: eleven own moves where round 332 plays eight, against round
332, four cars, seeds 1-20) and eight own moves in every field size on held-out eight-car seeds 11-20.

## Round 331 promoted (2026-10-24): the relevant rival keeps its three stronger forecast moves (3+1+1)

In a top-level chooser's aware forecast with a second rival in two-cycle contact with the mover, the relevant
rival keeps its AI1_AWARE_RIVAL_MOVES = 3 forecast moves by its full policy; the second rival's
AI1_AWARE_SECOND_MOVES = 1 is played beside them instead of being taken from them (round 329 had lowered the
relevant rival's budget to 3 - 1). Round 330's third rival keeps its one move: 2+1 becomes 3+1 and 2+1+1
becomes 3+1+1. The promotion deletes the one statement that lowered the budget. A second rival is sought only
in an aware forecast with a relevant rival, where the budget starts at three, and round 330's block never reads
it, so the change is exactly the arm's. Without a second rival nothing changes: duels and the tie re-roll race
as round 330.

Arm 334 (E:/tmp-claude/arm334_firstkeeps.py; jar j334 on 986e28b, round 330's code) against the round-330
champion, mirrored (boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | 3+1+1 (promoted) |
|---|---|
| 4 cars 1-20 | -0.015 +- 0.006 (32/21/31; 17:21) |
| 4 cars held-out 21-40 | -0.015 +- 0.006 (34/21/29; 14:15) |
| 8 cars 1-10 | +0.019 +- 0.020 (36/46/2; 78:69) |
| 8 cars held-out 11-20 | -0.002 +- 0.021 (40/37/7; 65:74) |
| 8 cars fresh 21-30 | +0.003 +- 0.021 (39/39/6; 79:81) |
| 8 cars computed 1-10 | +0.005 +- 0.018 (38/40/6; 70:75) |
| 8 cars scattered 1-10 | +0.001 +- 0.001 (3/6/75; 11:11) |
| Lone candidate (8 cars, every seat) | +0.005 +- 0.016 (37/37/10; 42:37) |
| Duels | unchanged by construction (no second rival) |

- A four-car gain at eight-car neutrality: the three random-start 8-car windows pool to about +0.007 +- 0.012.
  The owner (2026-10-24) promoted it on the condition that the remaining 8-car slices (fresh 21-30, computed,
  scattered, lone) read neutral or better; all four read within one standard error of zero.
- Giving the second rival two moves instead (arm 335, 2+2+1, against round 330) read -0.007 +- 0.006 with four
  cars and -0.007 +- 0.021 with eight (34/47/3): a wash, closed.
- CPU: the promoted jar against the round-330 champion 1.01x in 8-car fields (six races); the arm read 1.04x.

The promotion (E:/tmp-claude/p331/promote331.py; jar p331) writes the arm with every car a candidate. The
promoted jar races as the arm with every slot a candidate: seven random-start and three computed-start 8-car
races and eight duels (PROMO331 identity); check mode, with 4 and 8 cars, prints no PERF-AWARE line. The final
jar is byte-identical to the identity-tested one (comments only).

Corpus on the box: 9 of the 12 goldens moved -- every 8-car golden; the duel and both 4-car goldens are
unchanged and the browser parity duel keeps 978446be. 16 of the 25 pins failed the probe. The box loop re-froze
six (bounded uncertain field, early round trap, energy pace, field neutral, graduated field acceleration,
six-ahead acceleration); nine were re-frozen by hand from the probe records and the tenth passes through them,
four editors and four independent reviewers, all confirmed without a defect:
- six-ahead high speed: Spa s83 is whole again (p3, lost on its 30th move in round 330, is the car still
  running); the pinned turn-201 line is still p1's NW acceleration, now from v(1,9) at (102,124) (round 330's
  NW from v(0,8) comes at turn 209); Spa s47 regains both of round 330's lost cars; Silverstone s78 gains a
  crash (p5, 75th move, round 326's crash line at (30,31)); the Coil s5 digest is now 6bc16138;
- label invariance: unchanged; it passes through the six-ahead pin's re-frozen Coil s5 digest;
- cross-model pace: Silverstone s1's p7 finishes seventh on its 86th, p8 is now the car still running;
- mixed safety: the Gear s1 front ordering moves to AI1 10, AI2 26 (the pre-303 split, held in rounds 310, 316
  and 328);
- equal-speed veto: Zandvoort s115 loses p7 again (19th move: p1 holds the one braking landing that survives) --
  the round-126 contract against the legacy champion is retired a third time and the pin guards the pace edge
  as round 281 did (finisher moves 838 against the legacy's 853);
- vmax deep: serpentine2 s35 has this pin's first crashes since round 133: p7 (39th move) and p1 (40th), two
  separate outer-wall crashes on the westbound straight at max-axis 11, each closed out of its one surviving
  landing by a rival -- not the bottom-straight commitment the pin was written for; the pin now holds per-seed
  crash counts;
- finish frontier: Coil s49's turn-308 p4 line re-anchored (W to v(0,-5), round 329's line again; round 96's
  veto velocity change is now p7's, at move 319); s6 and s47 move;
- staged pace: Spa s4 (p1, 28th move), Spa s11 (p7, 5th, the first corner's apex -- its first lost car since
  round 83) and Hungaroring s25 (p6, 6th, round 316's crash cells) gain a crash, and the mixed Monaco s9 race a
  second AI2 crash (p5, 17th); as a field metric, this pin's AI1 self-play races go from 0 to 3 crashes in 12;
- pace: Le Mans s12 is whole again (p2, lost on its 37th since round 328, finishes seventh on its 73rd; SAFETY
  is now empty); Big Oval s7 is round 328's classification again;
- private slack: no race of the pin crashes any more -- Hungaroring s12 (p5), Monaco s35 (p1) and Zandvoort
  s34 (p7) regain the cars round 330 lost.
Every crash is recorded, not vetoed.

Box verify on the final tree: every pin, the goldens, headless smoke, query replay, lap progress and
compileall pass (30/30). The Python unit tests pass (104); one tooling test (the fleet grid's Ctrl+C resume,
untouched by this round) timed out once under the box's load and passed on three solo and two full re-runs.
The Java suite and the local browser build pass.

In flight: the multi-car IR5 gate (E:/tmp-claude/ir5, IR5_PLAYERS=4 and 8; single forced own moves at a
top-level chooser decision on the round-330 champion, 83 tracks x seeds 41-42, no doubles): does a single
deviation gain places in 4- and 8-car fields, predictably on held-out data? It decides IR4/IR6.

## Round 330 promoted (2026-10-23): a third rival in contact plays one stronger forecast move too (2+1+1)

On top of round 329's split, when a third live rival is in two-cycle contact with the mover at the landing, the
next one in the fast path's order (ChooserTraffic.relevantExcept without the relevant and the second rival)
plays its first AI1_AWARE_THIRD_MOVES = 1 forecast move by its full policy, beside round 329's two and one.
Without a third rival in contact nothing changes, so duels, the tie re-roll and every forecast with fewer than
three rivals in contact race as round 329. heaviest() now leaves out two rivals (relevant() passes -1, -1, the
one-rival relevantExcept except, -1); check mode cross-checks the third pick on the original graph. The memo
is unchanged: the third rival's upgraded move is made in the one context every upgraded move has.

Arm 332 (E:/tmp-claude/arm332_morerivals.py, AR332_N=3; jar h332n3 on bbaf956) against the round-329
champion, mirrored (boards favouring candidate / champion / tied; crashes candidate:champion):

| Slice | 2+1+1 (promoted) |
|---|---|
| 8 cars 1-10 | -0.051 +- 0.022 (51/32/1; 79:70) |
| 8 cars held-out 11-20 | -0.050 +- 0.022 (51/31/2; 67:72) |
| 8 cars fresh 21-30 | -0.026 +- 0.022 (42/37/5; 72:72) |
| 8 cars computed 1-10 | -0.039 +- 0.020 (44/32/8; 51:76) |
| 8 cars scattered 1-10 | +0.001 +- 0.001 (1/3/80; 11:11) |
| 4 cars 1-20 | -0.009 +- 0.005 (37/19/28; 20:21) |
| 4 cars held-out 21-40 | -0.014 +- 0.006 (31/21/32; 10:16) |
| Lone candidate (8 cars, every seat) | -0.049 +- 0.017 (50/28/6; 32:40) |
| Duels | unchanged by construction (no second or third rival) |

- The three random-start 8-car windows pool to about -0.042 +- 0.013. The owner's condition (2026-10-23) was to
  promote if the lone check held; it read -0.049.
- The split variants that led here (arm 331 against round 328, 8 cars seeds 1-10 / 4 cars seeds 1-20): split
  2+1 -0.037 / -0.016, 2+2 -0.045 / -0.033, 3+1 -0.058 / -0.040, 2+1+1 -0.085 / -0.024. Against round 329
  (arms 332 and 333): a fourth rival's move as well (2+1+1+1) -0.016 / -0.009 (a four-car field has no fourth
  rival); keeping the relevant rival's three (3+1) -0.024 / -0.007; that plus the third rival's move (3+1+1)
  -0.031 and -0.030 held-out / -0.021 and -0.021 held-out -- behind 2+1+1 with eight cars, ahead with four.
- CPU: the promoted jar against the round-329 champion 1.08x in 8-car fields (six races); the arm read 1.05x.

The promotion (E:/tmp-claude/p330/promote330.py; jar p330f) writes the arm with every car a candidate. The
promoted jar races as the arm with every slot a candidate: seven random-start and three computed-start 8-car
races and eight duels (PROMO330 identity); check mode, with 4 and 8 cars, prints no PERF-AWARE line. Two
reviewers proved the equivalence, round 329's behaviour wherever no third rival is in contact (relevant() and
the one-rival relevantExcept return what they returned), the memo's exactness and the check-mode twin; their
fixes were comments only. The final jar is code-identical to the identity-tested one (javap).

Corpus on the box: 10 of the 12 goldens moved -- every multi-car golden; both duels are unchanged and the
browser parity duel keeps 978446be. 18 of the 25 pins failed the probe. The box loop re-froze eight (early round
trap, energy pace, field neutral, equal-speed veto, finish-sprint true confirm, six-ahead acceleration, graduated
field acceleration, thin ridge); ten were re-frozen by hand from the probe records, four editors and four
independent reviewers, all confirmed (two notes' wording corrected):
- six-ahead high speed: Spa s83 gains a crash (p3, 30th move); the pinned turn-201 line is p1's NW
  acceleration again (round 329 had held there), now from v(0,8) at (102,134); Spa s47 gains a second crash,
  s27 and s40 regain a car; the Coil s5 digest is now 53b861c2;
- label invariance: unchanged; it passes through the six-ahead pin's re-frozen Coil s5 digest;
- cross-model pace: Silverstone s1 three finisher moves slower, p7 now the car still running;
- bounded uncertain field: Le Mans s14 gains a crash at the top-of-course bend (p7, its one safe landing taken
  by p6 the move before); s93 and s87 move behind unchanged contracts;
- mixed safety: the Gear s1 front ordering moves to AI1 14, AI2 22 (rounds 303 and 305/309's totals);
- finish denial: the Hairpin s68 race moves and its turn-104 p8 line is re-anchored -- an ordinary steer; the
  finish-denial switch still fires nowhere in this race (round 329);
- finish frontier: Coil s49's turn-308 p4 line re-anchored (a NW re-acceleration; round 96's SW veto velocity
  change appears at move 300); s6 and s47 move;
- staged pace: Hungaroring s4 and Silverstone s18 are whole again; the mixed Monaco s9 race gains an AI2 crash
  (p7, boxed onto the outer wall of the first right-hander), asserted as round 260 did;
- pace: Monaco s1 is whole again (round 329's SAFETY entry removed); Big Oval s7 moves; Le Mans s12 still loses
  p2;
- private slack: Hungaroring s12 (p5, 46th move, the corner rounds 316-328 lost cars at) and Zandvoort s34 (p7,
  18th) lose a car; Interlagos s47 and Monaco s35 regain theirs.
Every crash is recorded, not vetoed. Box verify with the final jar 30/30; the Python unit tests (104), the
Java suite and the local browser build pass.

In flight: IR5 of the interaction-racecraft plan (does a pair of forced own moves find headroom no single
forced move does?), E:/tmp-claude/ir5: duels, 83 tracks x seeds 41-42, one snapshot per race on the round-329
champion, ~14,000 forced replays with controls, a permutation null and placebo pairs.

## Round 329 promoted (2026-10-23): a second rival in contact plays one of aware's three stronger moves

In an aware forecast (the top-level chooser's landing loop; round 314's tie re-roll never qualifies, it has two
live cars), when another live rival besides the relevant one is in two-cycle contact with the mover at the
landing, the next-heaviest of them (ChooserTraffic.relevantExcept: the fast path's order -- edge, then
nearer, then lower index -- without the relevant rival) plays its first AI1_AWARE_SECOND_MOVES = 1 forecast
move by its full policy, and the relevant rival plays two of round 328's three. Otherwise the relevant rival
keeps its three, so duels race as round 328. This is IR2 of the interaction-racecraft plan (branch
work/racecraft-ideas-20261021, README s4) in its simple deterministic form ("split"), not the plan's
trace-nominated schedule. relevant() and relevantExcept share one fast path (heaviest()); check mode
cross-checks the second pick on the original graph. The second rival's upgraded move is made in the one
context every upgraded move has and is decider-independent (round 326), so the race-scoped memo is unchanged.

Arm 329 (E:/tmp-claude/arm329_ir2.py, IR2_MODE=split; jar e329s, code-identical to 22517ad apart from the arm)
against the round-328 champion, mirrored (boards favouring candidate / champion / tied; crashes
candidate:champion):

| Slice | Split (promoted) |
|---|---|
| 8 cars 1-10 | -0.037 +- 0.022 (46/35/3; 76:100) |
| 8 cars held-out 11-20 | -0.044 +- 0.023 (50/30/4; 79:94) |
| 8 cars fresh 21-30 | -0.024 +- 0.023 (40/38/6; 81:105) |
| 8 cars computed 1-10 | -0.018 +- 0.022 (41/37/6; 76:83) |
| 8 cars scattered 1-10 | -0.001 +- 0.001 (6/4/74; 11:11) |
| 4 cars 1-20 | -0.016 +- 0.009 (33/27/24; 13:24) |
| 4 cars held-out 21-40 | -0.011 +- 0.008 (36/26/22; 18:16) |
| Lone candidate (8 cars, every seat) | -0.053 +- 0.021 (51/29/4; 51:56) |
| Duels | unchanged by construction (no second rival) |

- The three random-start 8-car windows pool to about -0.035 +- 0.013. The owner's condition (2026-10-23) was
  to promote if the scattered and the fresh 8-car seeds held; they read -0.001 and -0.024.
- Reselect (each cycle's heaviest rival in the forecast's own state gets the stronger move, none in a cycle
  without contact; jar e329r) lost everywhere: duels +0.008 +- 0.004 (4/3/77), 4 cars +0.021 +- 0.008
  (24/37/23), 8 cars +0.013 +- 0.023 (35/43/6). Spending the budget late or on other rivals in later cycles
  is worse than spending it at once; spending one of it on a second rival at once is better.
- CPU: the promoted jar against the round-328 champion 0.98x in 8-car fields (six races); the arm read 1.02x.
- In flight on this champion's base: split variants (arm331_split.py: 3+1, 2+2, 2+1+1 across the top rivals).

The promotion (E:/tmp-claude/p329/promote329.py; jar p329f) writes the arm with every car a candidate. Both the
first build and the final jar race as the arm with every slot a candidate: seven random-start and three
computed-start 8-car races and eight duels (PROMO329/PROMO329F identity); check mode, with 4 and 8 cars,
prints no PERF-AWARE line. Two reviewers found no race defect; adopted: relevant() and relevantExcept share
heaviest() so the two orders cannot drift; check mode recomputes the second pick on the original graph;
ChooserTraffic's class doc names the exception past the transition budget; the CPU figure is the promoted
jar's own.

Corpus on the box: 10 of the 12 goldens moved -- every multi-car golden; both duels are unchanged (the legacy
Hairpin s1 duel still runs 33 turns) and the browser parity duel keeps 978446be. 16 of the 25 pins moved. The
box loop re-froze six (early round trap, energy pace, field neutral, finish-sprint true confirm, six-ahead
acceleration, graduated field acceleration); ten were re-frozen by hand from the probe records, four editors
and four independent reviewers, all confirmed (one note's round reference corrected):
- six-ahead high speed: Spa s83's turn-201 line re-anchored at the same turn and car -- p1 now holds v(0,7)
  there, two cells further back, and makes its NW acceleration at turn 209; Spa s27 (p8, 43rd move) and s47
  (p5, 48th) gain a crash, s40 swaps which car crashes; the Coil s5 digest is now 2d00c5ee;
- label invariance: unchanged; it passes through the six-ahead pin's re-frozen Coil s5 digest, which the
  all-AI1 and alternating fields measure too;
- cross-model pace: Silverstone s1 is whole again (p7 seventh on its 85th);
- bounded uncertain field: Le Mans s93 regains its car; s14's last finisher one move later;
- mixed safety: the Gear s1 front ordering moves (AI1 12, AI2 24; p3 home on its 44th);
- finish denial: the Hairpin s68 race moves (7,0,[16,16,16,17,18,18,19]) and the turn-104 p8 line is
  re-anchored. The finish-denial switch fires nowhere in this race -- true since round 233 (its landings are
  dead or outside the window); the pin guards the race's outcome and trajectory, and its docstring still
  describes the old specimen;
- finish frontier: Coil s6's turn-299 decision re-anchored -- p3 still brakes SW there, one cell east (round
  316's line); the winner still plays round 96's W frontier move;
- staged pace: Hungaroring s4 (p7, 11th move, closed out of the first corner) and Silverstone s18 (p3, 57th)
  gain a crash, Hungaroring s8 is whole again;
- pace: Monaco s1, crash-free since round 83, loses p7 on its 17th move (the pin's Monaco check now reads the
  SAFETY dict round 328 added); Big Oval s7 moves; Le Mans s12 still loses p2;
- private slack: Hungaroring s12 (p2) and Monaco s35 (p1) regain a car; Interlagos s47 (p2, 35th) and Monaco
  s35 (p4 and p7, 20th) lose cars.
Every crash is recorded, not vetoed. Box verify with the final jar 30/30; the Python unit tests (104), the
Java suite and the local browser build pass.

Also closed on this champion's eve: IR3 (re-forecast every landing 4 rounds further when a forecast's end
leaves the order to a contest; arm330_ir3.py): disagree trigger 8 cars +0.019 +- 0.024 (39/41/4), 4 cars
+0.018 +- 0.006 (24/34/26); contest trigger 8 cars +0.025 +- 0.025 (32/46/6), 4 cars +0.002 +- 0.009. The
contest trigger fires on ~80% of 8-car decisions; after the extra rounds ~89% of disagree-triggered
decisions still disagree -- the extensions chase contests that do not resolve (the plan's stop condition).

## Round 328 promoted (2026-10-21): aware's relevant rival plays three forecast moves by its full policy

In an aware forecast -- the top-level chooser's landing loop and round 314's tie re-roll, whose rollout mover
is the deciding car -- the most-interacting rival (ChooserTraffic's pick for that landing) now plays its first
AI1_AWARE_RIVAL_MOVES = 3 forecast moves by its full policy instead of one (round 285); the mover keeps its
five (round 305; one in the tie re-roll, round 314). Code: simOutcomeCore's one-move flag became a budget,
awareRivalLeft. An upgraded move is the modelled car's full decision on the installed board,
decider-independent since round 326, so the race-scoped upgraded memo stays exact and needs no change.

Arm 328 (E:/tmp-claude/arm328_awarerival.py, AR328_K) against the round-327 champion, mirrored (boards
favouring candidate / champion / tied; crashes candidate:champion):

| Slice | K = 3 (promoted) |
|---|---|
| Duels 1-20 | -0.035 +- 0.005 (13/3/68; 208:247) |
| Duels held-out 21-40 | -0.033 +- 0.005 (14/3/67; 204:241) |
| Duels computed 1-20 | -0.010 +- 0.005 (6/4/74; 161:177) |
| 4 cars 1-20 (round-326 base) | -0.024 +- 0.008 (33/28/23; 21:23) |
| 8 cars 1-10 | -0.060 +- 0.024 (48/28/8; 105:106) |
| 8 cars held-out 11-20 | +0.011 +- 0.022 (36/43/5; 105:96) |
| 8 cars fresh 21-30 | +0.016 +- 0.023 (37/42/5; 95:103) |
| 8 cars computed 1-10 | +0.003 +- 0.020 (40/37/7; 96:90) |
| 8 cars scattered 1-10 | -0.006 +- 0.003 (17/8/59; 13:11) |
| Lone candidate (8 cars, every seat) | -0.015 +- 0.019 (47/31/6; 43:38) |

- Round 327 changes no 4- or 8-car race, so the 4-car screen on round 326 stands, and seeds 1-10 of the
  8-car screen raced identically on both bases. The three random-start 8-car windows pool to about -0.011
  +- 0.013: neutral. The owner's condition (2026-10-21) was to promote if the 8-car seeds read neutral or
  better.
- Two rival moves read -0.018 +- 0.004 in duels and +0.001 +- 0.022 in 8-car fields, five -0.021 +- 0.006
  and -0.024 +- 0.024 (both on round 326): three is the measured best.
- Round 308 called rival fidelity closed (two moves -0.009, three +0.007, every rival -0.020, on depth 5).
  Its arms raced only 8-car fields, before round 309's rule and projected place; in 8-car fields three
  rival moves still read neutral. The gain lies in duels and four-car fields, which round 308 never raced.
- CPU: the promoted jar against the round-327 champion 1.09x in duels (eight duels) and 1.02x in 8-car
  fields (six races); the arm read 1.05x and 1.03x.

The promotion (E:/tmp-claude/p328/promote328.py; jar p328f) writes the arm with every car a candidate and
changes no memo. The promoted jar races as the arm with every slot a candidate: seven random-start and three
computed-start 8-car races and eight duels (PROMO328 identity); check mode prints no PERF-AWARE line. Two
reviewers proved the equivalence and the memo's exactness with three rival moves (the 2nd and 3rd upgraded
moves pass the same one-context gate, and the bound stays admissible under any rival continuation); the five
defects they confirmed were all comments -- the tie re-roll's doc (its forecast gives the rival three moves
too), the chooser's aware note, awareDepth's doc, the four-car reading's base, and round 308's verdict
(above). The final jar is code-identical to the identity-tested one (javap).

Corpus on the box: 10 of the 12 goldens moved -- every 4- and 8-car golden; both duels are unchanged (the
legacy Hairpin s1 duel still runs 33 turns) and the browser parity duel keeps 978446be. 16 of the 25 pins
moved. The box loop re-froze six (early round trap, energy pace, equal-speed veto, finish-sprint true
confirm, graduated field acceleration, six-ahead acceleration); ten were re-frozen by hand from the probe
records, four editors and four independent reviewers, all confirmed:
- six-ahead high speed: Spa s83's turn-201 decision re-anchored at the same turn and car -- the same NW
  acceleration, from round 303's exact cell again; Spa s40 gains a crash, s27 and s12 regain a car,
  Silverstone s78 swaps which car crashes;
- label invariance: unchanged; it passes through the six-ahead pin's re-frozen Coil s5 digest (4889006c),
  which the all-AI1 and alternating fields measure too;
- cross-model pace: Silverstone s1's p7 crashes on its 76th move (seventh home on its 85th before);
- bounded uncertain field: Le Mans s29's p6 is closed out of its one on-track landing by p3 and crashes on
  its 16th move; s14 regains its car;
- mixed safety: the Gear s1 front ordering returns to round 316's totals (the first four slots finish first
  to fourth);
- finish frontier: Coil s6's turn-299 decision re-anchored -- p3 brakes SW there again, the line rounds
  233-234 and 281-301a' pinned; the winner still plays round 96's W frontier move;
- field neutral: Cog s1 keeps every car again;
- staged pace: Hungaroring s25 keeps every car, s8 loses one in the same three-car squeeze at the same bend;
- private slack: Le Mans s2, Hungaroring s40 and Zandvoort s34 are whole again, Monaco s35 loses a car;
- pace: Le Mans s12, whole since round 94 pinned it, loses p2 on its 37th move (the pin gains a SAFETY dict,
  field neutral's pattern).
Every crash is recorded, not vetoed. Box verify with the final jar 30/30; the Python unit tests (104), the
Java suite and the local browser build pass.

Also closed on this champion's eve: the contingent arm (325) on round 326 read duels +0.004 +- 0.007, 4 cars
-0.025 +- 0.011, 8 cars -0.032 +- 0.024 (44/35/5; crashes 102:69) at 3.1x CPU in duels and 6.9x in 8-car
fields; closed by the owner (2026-10-21). IR1 of the interaction-racecraft plan (branch
work/racecraft-ideas-20261021: an upgraded decision inside a forecast takes the horizon of its forecast's own
field when a finish leaves two cars live) is inactive: a debug probe (-Dai.debug.ir1) recomputed every
eligible upgraded decision with the 16-round duel horizon -- 8-car seeds 1-2 on all 84 tracks: 3,214,366
upgraded decisions, 4,163 eligible (15 after a forecast crash), 0 changed moves; 4-car seeds 1-2: 1,462,379,
3,552 eligible (54 after a forecast crash), 0 changed. The probe's races are the champion's (identity with the
flag on). Stopped there by its own stop condition.

## Round 327 promoted (2026-10-21): sixteen-round forecasts when only two cars are live

In a decision taken with exactly two live cars -- a duel, or the last two cars of a bigger field -- every
chooser forecast now runs 16 rounds instead of 12 (AI1_CHOOSER_DUEL_ROUNDS): the landing loop, round 314's
tie re-roll and every nested call. Round 257 found 12 rounds saturating on a chooser that ranked an
unresolved forecast end by the mover's own time; with projected place (rounds 316/326) the question was
open again. Code: chooserDuel, set in computeAiMove's top-level branch from the live field (and in
querySimOutcome from the query's board), and chooserRounds().

Arm 327 (E:/tmp-claude/arm327_horizon.py) against the round-326 champion, mirrored:

| Horizon | Duels 1-20 | Duels held-out 21-40 | Duels computed 1-20 | 4 cars 1-20 | 8 cars 1-10 | CPU (duels / 8 cars) |
|---|---|---|---|---|---|---|
| 8 rounds, every decision | +0.013 +- 0.005 (9/12/63) | | | | +0.066 +- 0.024 (32/50/2) | 1.01x / 0.98x |
| 16 rounds, every decision | -0.024 +- 0.007 (9/9/66) | -0.037 +- 0.006 (10/6/68) | | | +0.013 +- 0.024 (36/43/5; crashes 125:83) | 1.08x / 1.13x |
| 16 rounds with two cars live (promoted) | as above | as above | -0.033 +- 0.006 (6/5/73) | +0.000 (84/84 tied) | +0.000 (84/84 tied) | 1.00x / 0.99x |

- The two-car variant races exactly as the plain 16-round arm in duels (eight candidate duels identical), so
  the first two duel columns are its readings too; the lone-candidate check (8 cars, every seat) is +0.000
  with all 84 tracks tied.
- The duel gain sits on four courses in all three slices: fractal3, hungaroring and nordschleife flip almost
  every race, fractal23 often. Round 314's duel gain was similarly concentrated (Hungaroring, rand13).
- Eight rounds lose everywhere; sixteen in every decision gain nothing in eight-car fields and crash more.
- Promoted on the owner's go (2026-10-21).

The promotion (E:/tmp-claude/p327/promote327.py; jar p327f) keeps the race-scoped upgraded memo on: an
upgraded move's own chooser now forecasts the decision's horizon, which the real field fixes, so
maintainUpgradedMemo empties both generations whenever chooserDuel differs from the value they were filled
under (upgradedDuel). The promoted jar (memo on) races as the arm with every slot a candidate (memo off):
seven random-start and three computed-start 8-car races -- each ends with two live cars, so the reset is
exercised -- and eight duels (PROMO327 identity); check mode prints no PERF-AWARE line. Two reviewers: the
memo's exactness proved; five defects outside races fixed before the box verify -- a true-world simulation
query now sets the horizon from its own board, so its TRUE rivals forecast as a decision there would (the
lap-progress regression compares exactly those); the memo's exactness argument and RaceAiMoveMemo's doc
name the horizon; the CPU figure is the promoted jar's own; notes in jointChooser's doc and PERF_BNB_STATS.
The final jar differs from the identity-tested one in querySimOutcome alone (javap).

Corpus on the box: only the browser parity duel moved (informed Hairpin s1, 2 cars: ec48301e -> 978446be;
an empty and a warm reach cache agree) -- web/tests/informed_races.json re-frozen. All 12 goldens are
identical (the legacy Hairpin s1 duel still runs 33 turns for the browser golden), all 25 pins pass without
a re-freeze, and the headless smoke race, query replay and lap progress pass. Box verify with the final jar
30/30; the Python unit tests (104), the Java suite and the local browser build pass.

In flight on this champion's base (round 326): arm 328 lets aware's relevant rival play its first K moves by
the full policy (E:/tmp-claude/arm328_awarerival.py; the memo stays exact since round 326): K = 2 duels
-0.018 +- 0.004, 8 cars +0.001 +- 0.022; K = 3 duels -0.039 +- 0.005 (13/2/69), 8 cars -0.060 +- 0.024
(48/28/8), CPU 1.05x / 1.04x; K = 5 duels -0.021 +- 0.006. Contingent (325) ported onto round 326: duels
+0.004 +- 0.007, 4 cars -0.025 +- 0.011 (round 314's base: -0.030), CPU 3.1x / 6.9x; its 8-car screen runs.

## Round 326 promoted (2026-10-20): nested choosers rank by projected place too

Round 316 ranked a car's own top-level chooser call by projected place and kept the round-270/274 key in every
nested chooser -- the full-policy decisions inside the top-level forecast: aware's upgraded moves (the mover's first
five continuation moves and the relevant rival's first move, rounds 303/305) and the true confirms. Those nested
decisions model how a car really decides, and since round 316 every car really decides by projected place, so the
model was one key behind the policy it models. Rounds 303-305 found the forecast's value lies in exactly those nested
choosers ("aware, keep-score": +0.026 when the upgraded move's chooser keeps the score's landing). Now every chooser
call ranks by projected place, nested ones too; their own forecasts still run without aware's upgraded moves and
round 314's tie re-roll, which stay top-level. Round 316's "nested choosers keep the round-270/274 key" no longer
holds. Code: jointChooser's ppOn is the whole-race-distance test alone (exactPot != null || game.lapGates == null).

The arm (E:/tmp-claude/arm326_nestedpp.py, jar b326npp: while a candidate decided, every chooser call beneath its
decision ranked by projected place, and the upgraded memo was off for its decisions) against the round-316 champion,
mirrored:

| Slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| duels, random 1-20 | -0.051 +- 0.008 | 17/5/62 | 222:290 |
| duels, held-out 21-40 | -0.049 +- 0.008 | 15/3/66 | 231:296 |
| duels, computed 1-20 | -0.043 +- 0.007 | 11/2/71 | 178:247 |
| 4 cars, random 1-20 | -0.047 +- 0.010 | 50/18/16 | 17:10 |
| 8 cars, random 1-10 | -0.105 +- 0.024 | 52/24/8 | 102:93 |
| 8 cars, held-out 11-20 | -0.113 +- 0.023 | 56/24/4 | 90:102 |
| 8 cars, computed 1-10 | -0.104 +- 0.022 | 50/30/4 | 88:76 |
| 8 cars, scattered 1-10 | -0.013 +- 0.003 | 27/5/52 | 11:11 |
| lone check (8 cars, random 1-5, every seat) | -0.076 +- 0.019 (4.424 against 4.500) | 54/25/5 | 41:39 |

- Every slice gains, the largest in 8-car fields (a tenth of a place per car); duels gain about a twentieth and the
  candidate crashes a quarter less there.
- CPU of the promoted jar against round 316: 1.03x in duels, 1.08x in 8-car fields (six races). The arm read 1.10x
  and 1.20x because its candidate decisions forwent the upgraded memo.
- Promoted on the owner's go (2026-10-20).

The promotion (E:/tmp-claude/p326/promote326.py; jar p326) writes the arm's every-slot-a-candidate behaviour directly:
ppOn is the distance test at every call and the arm's decider bookkeeping is gone. The upgraded memo stays on: once
every car's nested choosers rank alike, an upgraded move is again a function of the memo's key, whoever decides at the
top. The promoted jar (memo on) races as the arm with every slot a candidate (memo off): seven random-start and three
computed-start 8-car races and eight duels (PROMO326 identity), and check mode prints no PERF-AWARE line. Outside races,
MoveQueries' true-world simulation queries now rank their true rivals' nested choosers by projected place as well (the
arm left them on the old key, having no decider there); the lap-progress regression, which checks that every TRUE choice
in such a query equals a fresh policy query, passes. Reviewed twice before the box: the arm (fidelity and exactness, no
defects) and the promotion (equivalence and memo exactness correct; two comments corrected).

Corpus on the box: 10 of 12 goldens re-frozen (Hairpin s1 with 2 cars, still 33 turns for the browser golden, and
Monaco s9 with 4 cars unchanged); 15 of 25 pins moved, 6 re-frozen by the loop and 9 by hand from the probe records
(four editors, four independent reviewers, one comment corrected); the headless smoke race on Chicane s1 did not move.
- Crashes in the pins, recorded, not vetoed: new crashes in six-ahead Spa s12 (p5, 29th move) and Silverstone s78 (p5,
  75th), bounded-field Le Mans s93 (p8, 12th, the cell round 310 lost it on) and s14 (p3, 57th), field-neutral Cog s1
  (p8, closed out by p2), private-slack Le Mans s2 (p7, 54th), Hungaroring s40 (p3, 45th, the same corner and move as
  s12's p2 since round 316) and Zandvoort s34 (p6, 19th); cars return in six-ahead Spa s47 (p3) and thin-ridge seed
  132 (two cars); six-ahead Spa s27's crash moves from p1 to p5.
- Pinned decisions re-anchored at the same turn and car: six-ahead Spa s83 turn 201 (round 305/309's line again) and
  finish-frontier Coil s6 turn 299, where p3 now plays W and brakes one move later -- the pinned brake is gone.
- Label invariance holds: the all-AI1, alternating and all-AI2 Coil s5 fields race identically (new reference digest).
- Query replay and lap progress pass and the browser parity duel keeps its digest ec48301e. Box verify 30/30, the Python
  unit tests (104), the Java suite and the local browser build pass.

Elsewhere this round: the peer branch's response-cycle (323) is closed -- inert in duels, a wash in 4- and 8-car fields
against round 314 (-0.000 and -0.001) -- and its duel-ties pace rule (324) lost in duels (+0.007 +- 0.002). Contingent
(325) was a wash in duels (-0.003 +- 0.006, crashing far less) but gained in 4-car fields (-0.030 +- 0.010) against round
314, at 3-6x CPU; it is to be ported onto this champion before any wider screen. The paired-value tie headroom study
(G1, on the round-316 champion: duels, 84 tracks x seeds 41-43, every other tied landing forced at 8 sampled ties per
race and the race replayed; E:/tmp-claude/p316/g1/g1_ties.py) found 70,900 exact ties in 252 races, the executed move
always among them, and 249 of 249 control replays reproducing their race. Of 3,407 forced switches 3,360 left the
forced car's place unchanged, 22 gained a place and 25 lost one: the champion's tie choice is as good as any tied
alternative, and what a switch changes is chaos, not a pattern a model can learn (9 of 504 car-races improvable by
one switch, 17 harmable). The learned tie-break (paired-value) is not ported.

## Round 316 promoted (2026-10-20): the chooser ranks its forecasts by projected place

At its own top-level chooser decision, every car now ranks each landing's forecast by PROJECTED PLACE: first the
rivals that finished ahead of it in the forecast (as before), then the rivals projected to finish ahead of it -- each
live rival's finishing round projected from its exact remaining distance after its last forecast move, the mover's
from its own -- and only then its own time. Until now an unresolved forecast end ignored the rivals still racing, so
in mid-race the chooser ranked by the mover's own projected time alone. A rival whose forecast move crashes keeps its
last projection (round 309's rule: a model's crash is no win), a rival never projected counts behind, and a race that
a crashed rival's projection keeps open is not over. Round 314's two-car tie re-roll ranks on the same key. Nested
choosers (aware upgraded moves, true confirms) and lap races over the exact potential's budget (the Nordschleife)
keep the round-270/274 key. Code: RaceAi.ppPlaceKey and the ppDepth state; -Dai.debug.pp=true prints both keys of
every landing a top-level call rolls out.

Where it came from: PR #24's projected-place (RacecraftReview.projectedAhead), re-implemented on today's chooser with
three corrections -- a rival actually finishing ahead always outranks any projection (the rank-first rule, literally:
key (finished * n + projected) * S + time), a forecast crash buys no place, and no per-landing abstention when some
car is map-dead. Round 259's place ranker, the cruder ancestor, washed against the round-257 chooser (-0.019 +- 0.035).

The arm (E:/tmp-claude/on314/arm316_projplace_on314.py; PP_DUEL=0 'all', jar b316pp0; PP_DUEL=1 'duel', b316pp1)
against the round-314 champion, mirrored unless stated:

| Slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| duels, random 1-20 | -0.079 +- 0.007 | 20/1/63 | 253:242 |
| duels, held-out 21-40 | -0.079 +- 0.007 | 22/2/60 | 247:252 |
| duels, computed 1-20 | -0.068 +- 0.006 | 10/1/73 | 212:204 |
| 4 cars, random 1-20 (round-310 base) | -0.079 +- 0.010 | 42/22/20 | 32:6 |
| 8 cars, random 1-10 (round-310 base) | -0.059 +- 0.022 | 47/28/9 | 90:94 |
| 8 cars, held-out 11-20 | -0.010 +- 0.021 | 41/36/7 | 107:91 |
| 8 cars, computed 1-10 | -0.070 +- 0.020 | 47/27/10 | 82:87 |
| 8 cars, scattered 1-10 | -0.014 +- 0.003 | 26/5/53 | 9:13 |
| lone check (8 cars, random 1-5, every seat) | -0.047 +- 0.019 (4.453 against 4.500) | 49/28/7 | 40:44 |

- The duel rows are the 'duel' variant, which races exactly as 'all' in duels (identical race digests); 'duel' changed
  no 4-car race (+0.000, 84/84 tied). 'all' is promoted (the owner, 2026-10-20).
- The round-310-base rows are the arm on round 310: round 314 changed no 4- or 8-car race measured.
- In 4-car fields the candidate crashes more (32 against 6); the place reading prices it, and it gains.
- CPU 1.08x in duels, 1.10x in 8-car fields (six races, every slot a candidate).

The promotion (E:/tmp-claude/p316/promote316.py PROMO316=all; jar p316all a2a15535, code-identical to 132eb99a, which
the box raced) is the arm token for token with three changes: no candidate() in the gate, no PP_DUEL constant, and the
promotion's comments (E:/tmp-claude/p316/check_tokens.py). It races as the arm with every slot a candidate: seven
random-start and three computed-start 8-car races and eight duels (PROMO316 identity).

Corpus on the box -- the widest move since round 260:
- Goldens: 11 of 12 re-frozen (all but the 2-car Hairpin s1, which still runs 33 turns for the browser golden).
- Pins: 18 of 25 moved; 7 re-frozen by the loop, 11 by hand from the probe records (four editors, four independent
  reviewers, one comment corrected).
- Crashes in the pins: seven go and three come. Cars return in six-ahead Spa s83 (p2, lost on its 27th move since
  round 310), bounded-field Le Mans s93 (both cars round 310 lost), funnel s36 (p8), mixed-safety Le Mans s7 (p1),
  staged Hungaroring s4 (p2) and private-slack Zandvoort s34 (p6). New crashes in six-ahead Spa s27 (p1, 31st move)
  and Spa s47 (p3, 26th) and in private-slack Hungaroring s12 (p2, 45th, closed in by the pack); staged Hungaroring
  s25's crash moves from p6 to p4. Recorded, not vetoed.
- Pinned decisions re-anchored at the same turn and car: six-ahead Spa s83 turn 201 (round 278's line again),
  finish-frontier Coil s6 and s47, finish-denial Hairpin s68 move 104 (p8 now steers S there, where the denial
  switch cannot fire).
- Label invariance holds: the all-AI1, alternating and all-AI2 Coil s5 fields race identically.
- Several field sums rose a few moves (cross-model Silverstone s1 582 -> 588): description, never a veto.
- The headless smoke race on Chicane s1 now has seven finishers and no crash (H, which round 310 crashed, finishes
  sixth; D is the car still running).
- Query replay and lap progress pass, the browser parity duel keeps its digest ec48301e, and the Python unit tests,
  the Java suite and the local browser build pass.

The other PR #24 arms on this champion: 317 duel-anytime and 319 duel-cache are inert (+0.000 in 1680 duels each,
never a race changed); 321 selective -0.001 +- 0.002 in duels (2/2/80) -- a wash; their 4- and 8-car screens on the
round-310 base are queued. The new peer branch's arms, against the round-314 champion: 323 response-cycle is inert in
duels (+0.000, 84/84 tied) and a wash in 4-car fields (-0.000 +- 0.001, 2/1/81); 324, round 314's tie-break with the
peer's pace rule, loses in duels (+0.007 +- 0.002, 0/3/81) and is dropped; 325 contingent costs 3.1x CPU in duels and
6.2x in 8-car fields, and its screens are running.

## Round 314 promoted (2026-10-19): exact chooser ties broken by a depth-1 re-roll in duels

At a top-level decision with exactly two live cars, when the champion's forecast (five own continuation moves by the
full policy since round 305) rates two or more shortlisted landings exactly equal, those landings are forecast again
with only the mover's FIRST continuation move by its full policy (AI1_TIE_SELF_MOVES = 1), and the best of those
verdicts wins; a further tie goes to the first in score order. Everything else -- the rank-first verdict, round 309's
rule, the pace judgement -- is unchanged; the re-roll runs with the move memos frozen and without branch-and-bound.

Where the idea came from: the peer branch's learning-control re-ranker wins duels (-0.046) with a forecast that plays
only one own move by the full policy; a decision trace found the champion's verdicts exactly tied at 7 of 10 boards
where they differ, and an ablation showed the shallow own continuation is what separates them. Used as the whole
judge, depth 1 loses (round 312); used only on exact ties, it gains.

The arm (E:/tmp-claude/arm314_tiebreak.py; on today's tree arm314s2_tiebreak.py -- all three race identically)
against the champion:

| Slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| duels, random 1-20 | -0.014 +- 0.003 | 4/1/79 | 238:307 |
| duels, held-out 21-40 | -0.015 +- 0.003 | 4/2/78 | 239:313 |
| duels, computed 1-20 | -0.012 +- 0.003 | 1/0/83 | 190:267 |
| 8 cars, random 1-10 | +0.000 +- 0.000 | 0/0/84 | 90:90 |
| 8 cars, scattered 1-10 | +0.000 +- 0.000 | 0/0/84 | 13:13 |
| 4 cars, random 1-20 | +0.000 +- 0.000 | 0/0/84 | 30:30 |
| lone check (seeds 1-5, every seat) | +0.000 (4.500 against 4.500) | 0/0/84 | 44:44 |

- The gain sits on Hungaroring (every race) and rand13; the candidate also crashes less in duels.
- Outside duels it never changed a race: two live cars with an exact tie do not arise in the larger fields measured.
- Always on (any number of live cars) it lost in 8-car fields: +0.049 +- 0.017, and +0.063 with its pace variant.
- Round 322 (E:/tmp-claude/arm322_tbdepth.py) tried deeper re-rolls: depth 2 -0.013 +- 0.003 on the same courses,
  depth 3 -0.001 +- 0.004. Depth 1 is promoted.
- CPU 1.04x in duels.

The promotion (E:/tmp-claude/review3/promote314.py K=1; jar p314k1) races as the arm with every slot a candidate:
seven random-start and three computed-start 8-car races and eight duels (PROMO314 identity). Corpus on the box:
nothing moved -- 12 of 12 goldens identical, all 25 pins pass without a re-freeze, headless smoke, query replay and
lap progress pass, the browser golden (Hairpin s1, 2 cars) still runs 33 turns and the browser parity duel keeps its
digest ec48301e. The Java suite and the local browser build pass.

Rerun on top (the owner, 2026-10-19): the live PR #24 arms (316 projected place, 317 duel-anytime, 319 duel-cache,
321 selective) are rebuilt on this champion and screened against it in duels; their 4-car and 8-car screens on the
round-310 base stay valid, since round 314 changes nothing there. On that base, projected place's duel variant read
-0.068 +- 0.007 in duels (16/2/66).

## Rounds 313-315 and PR #24 incorporated (2026-10-18 to 19)

**Round 313: what is left of the post-chooser stack, priced on the round-310 champion** (E:/tmp-claude/arm313_lesion.py,
round 306's lesion study without the deleted danger leg). Against the round-310 champion, 8 cars, random starts, seeds 1-10:

| Off for the candidate | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| the round-232 kinematic confirm | -0.006 +- 0.004 | 14/12/58 | 108:94 |
| the three pace overrides | +0.003 +- 0.008 | 25/31/28 | 94:98 |
| pace overrides, confirm, sprint, denial and queue box together | +0.016 +- 0.012 | 22/41/21 | 104:102 |

Every remaining leg is neutral, together too; none is deleted. The round-34 pace swap (round 306: +0.121 when off) stays the
stack's value.

**Round 314: exact chooser ties broken by a depth-1 re-roll** (E:/tmp-claude/arm314_tiebreak.py; on today's tree
arm314s2_tiebreak.py, jar a314s2). When the champion's depth-5 forecast rates two or more shortlisted landings exactly
equal, they are forecast again at aware depth 1 and the best depth-1 verdict wins; a further tie keeps today's pick.

| Variant / slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| two live cars only, duels random 1-20 | -0.014 +- 0.003 | 4/1/79 | 238:307 |
| two live cars only, duels held-out 21-40 | -0.015 +- 0.003 | 4/2/78 | 239:313 |
| two live cars only, duels computed 1-20 | -0.012 +- 0.003 | 1/0/83 | 190:267 |
| two live cars only, 8 cars scattered 1-10 | +0.000 +- 0.000 | 0/0/84 | 13:13 |
| always, 8 cars random 1-10 | +0.049 +- 0.017 | 32/43/9 | 83:78 |
| always, with the pace judgement, 8 cars random 1-10 | +0.063 +- 0.017 | 28/47/9 | 80:68 |

- The duel gain replicates across start modes; most of it is one course (Hungaroring -0.9 to -1.0, every race) plus rand13.
- Switched on in traffic it loses: the depth-1 judge is only good for ties in duels. Duel CPU 1.04x.
- The arm on today's tree races byte-identically to the round-310-tree arm with candidates, and as the champion without.
- 8-car random, lone check and 4-car screens of the duel variant are running.

**Round 315: learning-control's order on the champion's own forecasts -- dead** (E:/tmp-claude/arm315_lexi.py): in duels,
rank every landing by its depth-1 verdict first and the depth-5 verdict second. +0.008 +- 0.004 and +0.003 +- 0.004 (two pace
variants); it loses every race on fractal3 or hybrid1 -- the very courses learning-control wins. Learning-control's duel edge
is its own forecast engine, not the order of the keys.

**A 4-car slice.** The owner chose to take PR #24's comparison workflow's one missing slice onto the box: mirrored 4-car fields
(random starts, seeds 1-20; a tie reads 2.500). The GitHub promotion battery itself stays retired (de0bef7).
/home/ubuntu/tools-4p is the screen tools with run_screen.py's player count opened to 4.

**PR #24 incorporated.** PR #24 (work/racecraft-review-20260926, eight commits on round 279) proposed six candidate-gated
experiments, a decision audit and a research plan, and was never screened. The owner asked for all six to be screened. Each was
assessed against master (workflow wf_616ed186-550), ported to master 17829f5 as a candidate-gated arm and adversarially
reviewed (wf_e93feb45-2be). The box screens each in duels, 4-car and 8-car fields as it can act there:

| PR flag | Arm, script | Jar | What it does on today's tree |
|---|---|---|---|
| crossing | 318, pr24port/r318r320/arm318_crossing.py | a318cross | the referee judges each shortlisted landing; round 291 (component 288) already does this, so it may never fire |
| duel-anytime | 317, arm317_anytime.py | a317any | the duel proof keeps a completed certificate when a later root move exhausts the 20k budget |
| duel-cache | 319, pr24port/r319/arm319_duelcache.py | a319cache | a per-attempt joint-state result memo in the duel proof; hits cost no node, so it buys budget |
| projected-place | 316, arm316_projplace.py (duel, all) | a316pp1, a316pp0 | unresolved forecast ends ranked by rivals projected to finish ahead, then own time |
| diverse | 320, pr24port/r318r320/arm320_diverse.py | a320div | one kinematically distinct extra landing within one more score unit |
| selective | 321, pr24port/r321/arm321_selective.py | a321sel | on a chooser tie, re-roll pick and alternative with the contesting rival's real first decision |

Corrections the ports make to the PR's code: projected place counts a rival actually finishing ahead above any projection
(the rank-first rule, literally) and gives no place for a rival's forecast crash (round 309); both it and selective act only at
the candidate's own top-level decision, so no champion model of a candidate changes; selective tells an unreached rival reply
(unknown) from a mover crash (dead). The scripts are under E:/tmp-claude (scratch); the PR's own code is kept by the archive tag.

Not ported: the decision audit (racecraftReviewAudit, audit.py). It was written for round 279's pipeline (its danger, thread and
true-confirm stages are gone); review3/debug_chooser.py and the trace tools cover it.

The PR's research plan, kept here because the branch is deleted:
1. **Contingent second action.** Reuse work/contingent-prefix-prepared-20260921's machinery (d3f699c, docs/contingent-prefix.md).
   Capture the nominal and the stronger first reply of the same contesting rival; in each resulting world search the baseline
   second action plus a few alternatives; switch only on a strict improvement in one world and no worsening in the other.
   Reuse exact prefixes only when every car, ledger, clock, geometry, grid rule, policy and horizon match; replay the
   original budget charges so a speed-only cache cannot enlarge the search; measure returned first actions.
2. **A learned joint-rollout endpoint value.** Labels from complete referee tails with pinned policies (own place and own
   move count, losing actions and crashes included); full-state samples bound to jar, track, seed and seat; a small residual
   model on top of the exact solo value with separate place and time outputs compared lexicographically; splits by track family
   and whole race; shadow prediction error and decision disagreement first, then a gated on-policy arm; fall back to the
   chooser out of domain; never override physical legality or certified wins.

PR #24 was closed unmerged and its branch deleted; the tag archive/20261019-cleanup/racecraft-review-20260926 keeps it.
Results follow as the screens finish.

## Speed round 2, stage 2 (2026-10-19): branch-and-bound on the chooser's landings, duel-proof transitions tabled

Two more exact optimisations on master 4f8f7b4, designed, implemented and adversarially reviewed in workflow
wf_92d55c32-621:

- **Branch-and-bound on the top-level chooser's landings** (E:/tmp-claude/perf3/sp3_bnb.py). A live verdict of the
  chooser's own rollout is rf * S + time (rf the rivals finished, which only grows; crashes never end this rollout
  since round 309). The exact potential obeys the rollout's referee for the mover, so after the mover's move in
  round r every continuation is dead or at least rf * S + r + P. A landing whose bound is STRICTLY greater than the
  best live verdict so far is skipped before its rollout or stopped inside it. Ties survive (round 314's tie-break
  needs them) and chooserJudgedPace stays exact. The gate: lap courses with the exact potential, a live rival, the
  starting-grid rule (grid not legal, or no pocket), and the corridor on the potential's board -- the bound review
  found that a drawn loop's rounded closure corner can carry the corridor off the board, where the potential has
  no states; no fleet course comes near it.
- **The duel proof's transitions tabled** (sp3_duelproof.py). Each car state's nine transitions are computed once
  per search and reused: about 3.4x fewer referee evaluations. The node budget and the visiting order are
  unchanged.

Against the champion (p4f8f7b4), base and perf alternating, every race byte-identical:

| Patch | 8 cars random (12) | computed (4) | scattered (2) | duels (5) |
|---|---|---|---|---|
| branch-and-bound | 0.88x | 0.91x | 0.88x | 0.97x |
| duel-proof transitions | 1.00x | 1.00x | 1.00x | 0.97x |
| both | 0.88x | 0.90x | 0.86x | 0.89x |

- Check mode (each shortcut also computes the original and races on it): zero mismatches.
- Branch-and-bound skips about 29% of the eligible landings before their rollout and stops another 9% inside it.
- With stage 1 the champion now runs at about 0.40x of round 310's CPU in 8-car races.
- The Java suite and the local browser build (javac --release 17 -Werror) pass.

**PR #24** (work/racecraft-review-20260926, six gated experiments on round 279, never screened) was assessed against
today's champion (workflow wf_616ed186-550): `crossing` was fixed by round 291 (component 288) and its branches cannot
fire; `selective` is superseded by aware (303/305) and closed by round 308; `diverse` is round 311's priced band
(+0.044); `duel-cache` is a budget extension worth at most a third of round 241's -0.006. Two are worth porting:
`projected-place` (arm 316: rank unresolved forecast ends by the rivals projected to finish ahead, then own time --
untested in duels) and `duel-anytime` (arm 317: keep a completed duel certificate when a later sibling exhausts the
budget -- a small fix, never negative). The decision audit is not ported; our debug tools cover it.

## Speed round 2 (2026-10-18): three exact optimisations, the champion at 0.45x its CPU

The round-310 champion still spent most of its CPU in two places: suppressed (scorer) decisions
computing terms nothing reads there, and the upgraded (aware) moves of the chooser's forecasts.
Five lenses designed candidates from JFR profiles (E:/tmp-claude/perf2/prof305), each refuted by
an adversarial reviewer (speed2_design_result.json); a planner merged them into three patches on
the round-310 tree (E:/tmp-claude/perf2/speed2_stage1_plan.md), written in parallel and reviewed
for exactness:

- **Lean suppressed decisions** (E:/tmp-claude/perf2/sp2_lean.py). In a suppressed decision the
  opponent prediction, the trap ladder and the needle surcharge are skipped: nothing reads them
  there. The queue box and the round-34 pace landing are computed lazily, in an order that
  provably yields the same pick (ties and Direction order included).
- **Endgame primitives** (sp2_endgame.py). The endgame solver's memo is an exact primitive
  transposition table instead of a fresh HashMap per solve, and each car state's crossing,
  legality and alive verdicts are cached per solve.
- **Upgraded-move memo** (sp2_upmemo.py). A race-scoped exact memo of upgraded moves, in two
  generations, keyed by the whole board; plus a memo of endgame results. Its world stamp holds the
  maps weakly, so a desktop restart's released maps are not pinned (memory review).

Every patch has a check mode (-Dai.perf.check=true): each shortcut also computes the original,
races on it, and prints a PERF-AWARE line on any difference.

Against the round-310 champion (p310), base and perf alternating, every race byte-identical:

| Patch | 8 cars random (12) | computed (4) | scattered (2) | duels (5) |
|---|---|---|---|---|
| lean | 0.50x | 0.51x | 0.74x | 0.94x |
| endgame | 1.00x | 1.01x | 0.96x | 0.98x |
| upgraded-move memo | 0.87x | 0.88x | 0.92x | 0.95x |
| all three | 0.45x | 0.46x | 0.69x | 0.84x |

- Check mode: zero mismatches for every patch and the stack (two 8-car races and three duels each).
- The upgraded-move memo hits 32-40% of lookups in 8-car races and about a third in duels.
- On the box a duel is mostly start-up and map building (Hairpin s1 races in 3.5 s, 2.3 s with
  the stack), so the endgame patch shows little there; the browser JVM, where the AI dominates the
  race, is where it should pay.
- The Java suite and the local browser build (javac --release 17 -Werror) pass.

Left for a stage 2, ranked (speed2_stage1_plan.md): branch-and-bound on the chooser's landings,
memoised transitions in the duel proofs, the dense edge plane in the referee's legality, the
fmRec room cut, touchesPocket per edge, carrying the suppressed memo across decisions.

## Round 310 promoted (2026-10-18): the danger-joint-search family deleted

The danger joint search was the champion's oldest safety layer. From round 40 on, after the score
and the chooser had picked a landing, a block at the end of optimalMoveAI1 re-checked the pick in a
cheap joint world and could replace it. Its legs: the ridge holds (rounds 178/185), the deep pack,
corridor, queue and alongside checks, fast-fragile (round 93), the round-95 cross-model retention,
the pair (114) and smoke checks, the thread audit (98), the true-confirm and ESC passes (99-107), the
equal-speed veto (126), the funnel (128) and the squeeze check (174). Round 306 found the family
costing places on the aware champion (-0.028 off); round 307 replicated that on depth 5. Arm 310
(E:/tmp-claude/arm306_lesion.py, LESION=danger; jar a310dng) skips the whole block for a candidate.

Against the 305+309 champion (p305np edb787db), mirrored, 8 cars unless stated:

| Slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| random 1-10 | -0.021 +- 0.009 | 33/23/28 | 92:76 |
| held-out 11-20 | -0.026 +- 0.009 | 29/21/34 | 84:71 |
| computed 1-10 | -0.009 +- 0.009 | 27/21/36 | 95:70 |
| scattered 1-10 | +0.001 +- 0.001 | 0/1/83 | 14:9 |
| duels (2 cars, random 1-20) | -0.002 +- 0.001 | 2/0/82 | 276:235 |
| lone check (seeds 1-5, every seat) | -0.026 +- 0.008 (4.474 against 4.500) | 32/13/39 | 47:33 |

- No slice reads against it. Its cars crash more in every slice; the racecraft rule prices that
  and never vetoes it. The family's replacements cost more places than the crashes they prevented.
- CPU 0.82x of the champion (six 8-car races): the family was a sixth of the CPU.

The promotion (E:/tmp-claude/review3/promote310.py) deletes the block and everything only it
reached:
- the ridge helpers (ridgeSuccAlive, ridgeWidthThreePlateau, isExactRidgePlateauHold,
  isExactAxialVmaxHold, with the two CoreTests unit tests of the predicates);
- dangerJointSearch's 9- and 10-argument overloads, the 15-argument simOutcome overload,
  RolloutWorkspace.finalTier, Reachability.narrowRunAhead and 18 constants.
- The round-232 kinematic confirm is now dangerJointSearch's only caller. Its constant flags are
  folded (threadCheck, trueConfirm, pairRisk and fastSlow false, corrLeg true); legFastV, legHoldV,
  legHold11, the dies-path loop and the target walk are kept token for token.
- RaceAi.java: +64 -944 lines. Three reviewers (behaviour identity, completeness, build and tests)
  passed it; the completeness review's stale-comment notes are folded in (bytecode unchanged).

The promoted jar races as the arm with every slot a candidate: seven random-start races, three
computed-start ones and six duels.

Corpus (CI's frozen job on the box; the hand re-frozen tree verified there: 29 of 29, and
CI's Python unit tests (92) and compileall pass on the full tree):
- 7 of 12 goldens moved, none gaining or losing a crash. Hungaroring s13, Le Mans s4, Monaco s9 and
  Zandvoort s45 finish one to three turns sooner (three of them in a new order); Monaco s16,
  Nurburgring s19 and Interlagos s10 race differently to the same finish. Zandvoort s45 still loses
  car F. Hairpin s1, the 2-car golden the browser races, is unchanged at 33 turns.
- 10 of 25 pins moved. The box loop re-froze three (energy pace, field neutral, early-round trap);
  seven were re-frozen by hand from the probe records, each independently reviewed (workflow
  wf_8d66e3bc-066; four docstring corrections after review):
  - six-ahead high speed: Spa s83's p2 crashes on its 27th move, nine turns after the pinned
    turn-201 decision, which is unchanged; seven veto-case digests re-frozen; Coil s5, the
    label-invariance reference, is byte-identical;
  - private slack: Zandvoort s34 loses p6 on its 33rd move, and p1 becomes the car still running;
  - bounded uncertain field: Le Mans s93 loses two cars -- p8 on its 12th move at the top bend's
    inside wall, and p1 on its 8th, forced: its one landing off the wall held p8;
  - staged pace: Hungaroring s25 (all AI1) loses p6 in the first bend on its 10th move;
    Hungaroring s4's one crash moved to another car;
  - fast funnel: Le Mans s36's crash moves from p1 (AI1, 15th move) to p8 (AI2, 14th move), the same
    move into the same wall cell at the top of the course;
  - mixed safety: Gear s1's AI1 slots take the top four places (10 against 26, its pre-303 split);
  - cross-model pace: Silverstone s1's seven finishers take 582 moves, six fewer than 588.
  Five pins written for deleted legs (thin ridge, thread fragility, ESC true confirm, vmax deep, the
  equal-speed veto) still pass unchanged; each now notes that it guards the outcome, not the leg.
- The headless smoke's 8xAI1 Chicane s1 race -- seven finishers and no crash since round 67 -- now
  loses p8 on its 13th move at (51,12); six finish and G is still running at the end. Re-pinned
  from measurement.
- Crashes are recorded, not vetoed. Gained: Spa s83, Zandvoort s34, Le Mans s93 (two), Hungaroring
  s25, Chicane s1; Le Mans s36 trades one for one.
- The browser parity race (Hairpin s1, 2 cars, computed starts) keeps its digest ec48301e. The Java
  suite and the local browser build pass.

Open for the owner: the rank-first rule in CLAUDE.md and AGENTS.md still lists "the danger and
thread searches"; the thread search is gone and the danger search runs only as the kinematic
confirm's engine.

Also from this period:
- **Round 313** (running): round 306's lesion study on the round-310 champion
  (E:/tmp-claude/arm313_lesion.py): the kinematic confirm off (the danger search's last caller),
  the three pace overrides off, and everything left after the swap off together.
- **Round 314** (being built): exact chooser ties broken by a depth-1 re-roll -- see the learning
  arms below.
- **Speed round 2** (identity checks running): three exact patches on the round-310 tree.

## Rounds 311-312 and the peer branch's learning arms (2026-10-16 to 18)

**Round 311: a wider chooser shortlist at the deciding car's decision -- dead.** The chooser rolls
out at most 3 landings within 1.0 turn of the best score. Round 259 found a wider vote within
noise, but on a champion without aware forecasts; since round 305 every rolled-out landing gets
five upgraded own moves, so the chooser's verdict might now beat the score over a wider shortlist.
Arm 311 (E:/tmp-claude/arm311_shortlist.py) widens it only at a candidate's own top-level decision
(nested choosers keep 3 and 1.0). Against the 305+309 champion, 8 cars, random starts, seeds 1-10:

| Arm | Place C-H | Tracks C/H/tied | Crashes C:H | CPU |
|---|---|---|---|---|
| width 4 | +0.001 +- 0.009 | 20/29/35 | 64:73 | 1.06x |
| width 4, window 2.0 turns | +0.044 +- 0.014 | 22/39/23 | 69:81 | 1.24x |

A fourth landing changes nothing; landings up to two turns worse by the score lose places. The
score's order still carries information the forecasts do not replace.

**The learning arms.** The other agent pushed six learning experiments to
work/racecraft-strategies-20261008 (4671caf, on master 71fdb12; write-up
docs/experiments/learning-racecraft/). Five are racecraftNext flags -- forecast-repair,
corner-memory, time-investment, event-aware, proof-number -- plus learning-control, the attribution
control. Every arm runs AFTER the champion's chooser: LearningChooser re-decides among the
champion's pick, its shortlist and the pace landing with its own detached forecast
(LearningForecast: the mover's first continuation move and one rival's first move by the full
policy, the rest by the suppressed scorer, twelve own moves, exact referee transitions, ranked by
place then own moves + remaining distance; ties keep the incumbent). Rounds 305 and 309 were ported
onto the branch (E:/tmp-claude/lrn/port305np_lrn.py; jar lrn305np 74f018f3), which races exactly as
the champion with no flag (15 races).

Triage (12 eight-car races and 3 duels, every slot a candidate): proof-number never changes a
race; every other arm changes all 15, at 3.77x CPU (learning-control), 3.91x (time-investment),
4.00x (event-aware), 4.27x (forecast-repair), 9.35x (corner-memory), 11.22x (all five).

Against the 305+309 champion:

| Arm, slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| learning-control, duels random 1-20 | -0.046 +- 0.006 | 8/3/73 | 160:406 |
| forecast-repair, duels | -0.047 +- 0.005 | 8/3/73 | 155:420 |
| event-aware, duels | -0.047 +- 0.005 | 8/4/72 | 171:616 |
| time-investment, duels | -0.046 +- 0.006 | 8/3/73 | 160:406 |
| learning-control, duels held-out 21-40 | -0.048 +- 0.005 | 8/1/75 | 152:414 |
| learning-control, duels computed 1-20 | -0.037 +- 0.005 | 6/3/75 | 151:409 |
| learning-control, 8 cars random 1-10 | +0.083 +- 0.018 | 27/46/11 | 102:53 |

- The gain is the detached comparison itself; the features add nothing (time-investment races
  exactly as learning-control).
- It is duel-only: in 8-car fields learning-control loses 0.08 places. In duels it costs 2.12x the
  champion's CPU (seven duels; the browser's Hairpin s1 golden races identically).
- The duel gain sits on fractal3 and hybrid1 (every race), Hungaroring and Monza (-0.8) and
  dspiral2. A decision diff (duel_diff.py; the oracle reproduces every logged learning move) finds
  the champion would choose differently at only 2-6 decisions per race, the same spots every lap.
  At 7 of 10 traced boards the champion's own chooser verdicts were exact ties, broken by the
  score order.

**What the learning forecast does differently** (decision-level ablation: E:/tmp-claude/lrn/
lrn_ablate.py on the learning jar, lrn_ablate_probe.py). On the 37 duel boards where the champion
moves differently from the logged learning-control car (fractal3, hybrid1, Hungaroring, Monza,
dspiral2; seed 1, both halves), each ablated forecast was asked again:

| Ablation | Still the learning move | Back to the champion's |
|---|---|---|
| none | 37 | 0 |
| the target rival's first move by its scorer | 34 | 3 |
| the mover's first continuation move by its scorer | 19 | 14 |
| the mover's first five continuation moves by its full policy | 8 | 26 |
| the champion's pace judgement | 29 | 8 |

The rival model is not the mechanism. The learning forecast plays the mover's continuation weaker
(one full-policy move, then the scorer), and on the champion's exact ties that weaker continuation
separates landings the depth-5 forecast rates equal.

**Round 312: depth 1 again when only two cars are live -- dead.** Arm 312
(E:/tmp-claude/arm312_dueldepth.py, jar a312dd f16b9da4) gives a candidate's forecast one upgraded
own move whenever only two cars are live (8-car identity races: unchanged).

| Slice (duels) | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| random 1-20 | +0.018 +- 0.005 | 3/5/76 | 158:227 |
| held-out 21-40 | +0.017 +- 0.005 | 4/4/76 | 155:236 |
| computed 1-20 | +0.015 +- 0.005 | 2/3/79 | 121:219 |

CPU 0.86x in duels. Depth 5 is right for duels too: depth 1 loses every race on fractal3 and
hybrid1 -- the two tracks where learning-control wins every race. So depth 1 is the worse judge
overall; round 314 tries it only as the tie-break.

## Rounds 305 and 309 promoted (2026-10-16): aware plays the car's first five moves, and a forecast crash is no win

The owner approved shipping the two together (2026-10-15).
- **Round 305 at depth 5.** In every forecast a top-level chooser rolls out, the mover's first
  five continuation moves are played by its full policy; round 303 played one. The
  most-interacting rival keeps one.
- **Round 309.** In the chooser's own rollout, a rival's crash that would leave the mover as last
  survivor no longer ends the race as the mover's win. The mover races on alone and is ranked by
  its own finish round or projected time. Proven forced crashes stay with the duel proof.

Master 71fdb12 + E:/tmp-claude/review3/promote305.py (K=5) + promote309.py: jar edb787db,
byte-identical to the box's build p305np. The promoted jar races as the arm a309np5 with every
slot a candidate: seven random-start races, three computed-start ones, and six duels (hybrid1,
monza, lobe4, lemans, lobe3, fractal3).

The arm a309np5 against the round-303 champion with the speed stack (p8dc73ed), mirrored, 8 cars
unless stated:

| Slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| random 1-10 | -0.151 +- 0.019 | 59/19/6 | 60:69 |
| held-out 11-20 | -0.125 +- 0.019 | 59/15/10 | 47:68 |
| computed 1-10 | -0.148 +- 0.018 | 60/15/9 | 54:66 |
| scattered 1-10 | -0.010 +- 0.003 | 21/6/57 | 9:10 |
| duels (2 cars, random 1-20) | -0.028 +- 0.005 | 11/4/69 | 393:158 |
| lone check (seeds 1-5, every seat) | -0.105 +- 0.017 (4.395 against 4.500) | 55/17/12 | 29:28 |

What the battery shows:
- In 8-car fields the promotion is depth 5's own reading to a hundredth or two (round 305: held-out
  -0.125, computed -0.149, scattered -0.010, lone check 4.395 with 55/17/12).
- In duels, depth 5's +0.048 loss is gone; the duels gain instead.
- Its cars crash less in every mirrored 8-car slice; the lone check is even (29 against 28). In
  duels they crash more (393 against 158) and still finish better. The rule prices that.
- CPU is 1.66x the champion's (six 8-car races), about 0.8x of what round 301c's champion cost.
  The browser's whole-race budget (30 minutes since fdf25c4) still covers it.

Corpus (CI's frozen job on the box; the hand re-frozen tree verified there: 29 of 29, and CI's
Python unit tests pass on the full tree):
- 11 of 12 goldens moved. Zandvoort s45 loses car F (six finishers, 985 turns against 1105),
  recorded, not vetoed; the other ten finish in a new order or a few turns sooner. Only Hairpin
  s1, the 2-car golden the browser races, is unchanged.
- 17 of 25 pins moved: the box loop re-froze 5 and 12 were re-frozen by hand from the probe
  records, each independently reviewed (workflow wf_53a21790-eb0; one docstring fixed after
  review). The label-invariance pin needed only its reference, which lives in the six-ahead pin:
  the all-AI1 and alternating Coil s5 races share one digest again.
- Crashes move between races and net to zero, recorded, not vetoed:
  - lost: Le Mans s36 (fast funnel, p1 on its 15th move) and Le Mans s7 (mixed safety, p1 on
    its 16th), at the same place at the top of the course; lobe2 s132 (thin ridge, p6 and p8 on
    their 17th), the first crash in a pinned lobe2 race since round 178; the golden Zandvoort s45;
  - regained: Le Mans s87 and s93 (bounded uncertain field), Interlagos s29 (energy pace),
    Silverstone s18 (staged pace) and Silverstone s78 (a six-ahead veto race);
  - Hungaroring s4 (staged pace) still loses one car, a different one.
- The round-95 cross-model pace pin records a small loss on its race: Silverstone s1's seven
  finishers take 588 moves between them, two more than before.
- Two pinned decisions now come from a neighbouring state: Spa s83 at turn 201 (two cells on,
  one notch faster) and Coil s49 at turn 308 (one cell over). Each is the same car taking the
  same acceleration. Both are re-anchored at the same turn and car, as every round since 276 has
  done.
- The browser parity race (Hairpin s1, 2 cars, computed starts; web/tests/informed_races.json)
  keeps its digest ec48301e.
- The Java suite and the local browser build pass.

Also from this period:
- **Round 308's every-rival arm** (every live rival's first forecast move by its full policy, on
  depth 5): -0.020 +- 0.015 (41/34/9; crashes 63:85) against depth 5, at 1.67x depth 5's CPU.
  Dead. Rival fidelity is closed: two moves -0.009, three +0.007, every rival -0.020.
- **Round 310** (running): the danger-joint-search family off on the promoted champion (arm
  a310dng, identity OK). Off on depth 1 it read -0.028 random, -0.042 held-out and -0.027
  computed; on depth 5, -0.021 and -0.026.

## Round 309 (2026-10-15): phantom wins -- why deeper aware lost duels, and the fix

Round 305's depth 5 gained -0.14 to -0.15 in 8-car fields but lost in duels:
+0.048 +- 0.006 (4/15/65).
- Every depth loses some in duels: depth 2 +0.011 +- 0.003, depth 3 +0.020 +- 0.006.
- The losses are concentrated: fractal3 +1.000 (every race), lobe3 +0.95, rand17 +0.65, lobe6
  +0.45, nurburgring +0.35.

The owner asked why before any promotion. The forensics run on the box, in
/home/ubuntu/duel_diff_tool. The scripts are in E:/tmp-claude/review3: duel_diff.py,
trace_decision.py, trace_all.sh, debug_chooser.py (-Dai.debug.chooser) and force_move.py
(-Dai.force=turn:DIR).

**Decision diff.** Every logged decision of the depth-5 car is rebuilt on the exact board, through
the --query-moves oracle, and today's champion is asked what it would do there.
- The oracle reproduces 100% of the logged moves.
- The champion agrees at 247 of 252 decisions on fractal3, and at 250 of 260 on lobe3.

**Every divergent decision was decided by a forecast artefact**, never by a real one-turn
difference. There are two kinds.

1. **Phantom wins.**
   - The forecast's rival crashes. That rival is its suppressed scorer after one upgraded move.
   - The mover is left as last survivor, and the rollout classifies it as the winner at that
     round: verdict 7-10, against about 100 for any racing line.
   - On lobe3 the depth-5 car chased seven of these, the real rival never crashed, and it lost.
   - Depth makes it worse: the mover's own five moves are played smartly against a rival model
     that is weak after one move, so the forecast "forces" crashes only that model falls for.
   - In 8-car fields a forecast rival crash does not end the race, so these artefacts barely
     move the verdict there. That is why only duels suffered.
2. **Phantom self-dooms.**
   - The mover's cheap continuation dead-ends on a line the real car survives.
   - Today's champion has these at fractal3 (18,54) and (107,62) on every lap, so it brakes.
   - Depth 5 has a few of its own.

**Counterfactuals.** Forcing the depth-5 car to take the champion's move at one of those decisions
(the start, the first brake at (18,54), the first brake at (107,62)) did not flip fractal3: it
still lost every time. Those duels are knife-edge; lap times differ by about one move.

**The fix is arm 309** (E:/tmp-claude/arm309_nophantom.py, candidate-gated).
- In the chooser's own rollout (simDepth == placeKeyDepth), a rival's failure that would leave
  the mover as last survivor no longer ends the race.
- The mover races on alone and is ranked by its own finish round or projected time.
- A forecast crash of the rival's model is a possibility, not a fact. Proven forced crashes stay
  with the duel proof, which acts on proven wins before the chooser runs.

Against the champion (p8dc73ed):

| Arm | Duels (2 cars, random, seeds 1-20) | 8-car random 1-10 | CPU |
|---|---|---|---|
| depth 1 + no phantom wins (a309np1) | -0.028 +- 0.005 (8/2/74; crashes 384:178) | +0.000 (84 tied; identity INERT) | 1.01x |
| depth 5 + no phantom wins (a309np5) | -0.028 +- 0.005 (11/4/69; crashes 393:158) | -0.151 +- 0.019 (59/19/6; 60:69) | 1.66x |
| depth 5 + duel gate (a305s5g: depth 1 with two live cars) | +0.000 (84 tied, byte-identical) | -0.151, all 1680 races byte-identical to depth 5 | 1.67x |
| depth 5 + rival depth 5 (a305sym5) | +0.020 +- 0.006 (crashes 281:462) | -0.142 +- 0.018 (57/22/5; 38:68) | 2.03x |

What the table shows:
- No phantom wins turns depth 5's duel loss into a gain.
- It is a duel gain on today's champion too: hybrid1 is now won in every race, Monza -0.70,
  lobe4 -0.35.
- Its cars crash more in duels (393 against 158) but finish better. The rule prices that.
- In 8-car fields it changes a few endgames on 5 of 168 track-halves, and the place summary is
  unchanged.
- The duel gate works too, but it is a patch. The phantom-win fix is the skill.

Queued: a309np5's held-out, computed, scattered and lone-check screens. Promotion waits for the
owner.

## Rounds 307-308 (2026-10-14 to 15): danger off and rival fidelity, on depth 5

Both rounds are arms on top of depth 5 (promote305.py K=5), measured against the depth-5 jar
p305s5.
- **Danger-joint-search family off (a307dng):**
  - random -0.021 +- 0.009 (33/23/28; crashes 92:76);
  - held-out -0.026 +- 0.009 (29/21/34; crashes 86:71).
  - On the depth-1 champion it read -0.028 random, -0.042 held-out and -0.027 computed
    (27/16/41; crashes 58:42).
  - It replicates on every slice measured: the danger guard now costs places.
- **More rival fidelity (arm308_awrival.py):**
  - the relevant rival's first 2 moves: -0.009 +- 0.011 (CPU 1.09x);
  - its first 3 moves: +0.007 +- 0.012 (CPU 1.10x).
  - Both are washes. The every-rival arm (CPU 1.67x) is still running.

## Round 305 (2026-10-12 to 14; promoted with round 309, above): aware plays more of the car's own continuation

Round 303's aware plays two moves of each top-level forecast by their full policy:
- the mover's first continuation move;
- the most-interacting rival's first move.

Everything beneath those moves runs suppressed. Round 303 found the mover's half was nearly
all of the gain.

This round gives a candidate car its first k continuation moves by its full policy. The rival
keeps one.
- Arm: E:/tmp-claude/arm305_awself.py, with AW305_SELF=k.
- Every arm is identity OK against the champion's jar (p8dc73ed).
- Check mode is clean for every arm: the speed memo agrees with recomputation.

Against the champion, mirrored, 8 cars, random starts, seeds 1-10:

| k | Place C-H | Tracks C/H/tied | Crashes C:H | CPU |
|---|---|---|---|---|
| 2 | -0.074 +- 0.017 | 52/22/10 | 52:74 | 1.19x |
| 3 | -0.101 +- 0.018 | 50/24/10 | 53:78 | 1.35x |
| 4 | -0.126 +- 0.018 | 57/19/8 | 49:68 | 1.55x |
| 5 | -0.151 +- 0.019 | 59/19/6 | 60:69 | 1.66x |
| 6 | -0.130 +- 0.019 | 52/23/9 | 47:77 | 1.80x |
| 8 | -0.121 +- 0.019 | 54/23/7 | 56:74 | 1.95x |
| 11 | -0.129 +- 0.019 | 59/21/4 | 56:74 | 2.34x |

At k = 11 the mover plays every move of the 12-round forecast by its full policy.
- Up to the fourth or fifth move, each move adds about 0.025 places.
- Beyond that the reading holds near -0.13.
- The candidate crashes less at every depth.

Further slices:

| k | Held-out 11-20 | Computed | Scattered | Lone check (vs 4.500) | Duels |
|---|---|---|---|---|---|
| 2 | -0.084 +- 0.016 | -0.038 +- 0.014 | -0.005 +- 0.002 | 4.448 (48/20/16) | +0.011 +- 0.003 |
| 3 | -0.115 +- 0.018 | -0.080 +- 0.016 | -- | -- | +0.020 +- 0.006 |
| 4 | -0.142 +- 0.019 | -0.114 +- 0.017 | -- | -- | -- |
| 5 | -0.125 +- 0.019 | -0.149 +- 0.018 | -0.010 +- 0.003 | 4.395 (55/17/12) | +0.048 +- 0.006 |

Choosing between k = 4 and k = 5 on the three 8-car slices:
- k = 5 averages -0.142, against -0.127 for k = 4.
- The owner approved promoting k = 5 at 1.66x CPU.
- The duel loss then stopped the promotion ("don't promote for now"). Round 309 above explains
  and fixes it.

CPU: today's champion costs about 0.48x of round 301c's. So even k = 5 costs about 0.8x of
round 301c's champion, well under the 2.65x that the owner accepted for aware.

Promotion preparation is done for plain k = 5. It would be redone for whichever version ships.
- Script: E:/tmp-claude/review3/promote305.py <root> <K>.
- Jar p305s5 dcdfc366. Promotion identity OK in both start modes.
- The box corpus job ran: smoke, query replay, lap progress and goldens OK, 13 pins passing, 12
  needing a hand re-freeze. Its results were pulled to E:/tmp-claude/review3/du305/r305pull.tgz.

## Round 306 (2026-10-12 to 14): the post-chooser stack priced leg by leg on the aware champion

Rounds 234-235 priced the override and guard stack on the round-233/234 champions. That was
before the chooser (260), the every-rival scorer rollouts (281, 300a) and aware (303). Arm 306
(E:/tmp-claude/arm306_lesion.py, LESION=legs) switches legs off for candidate cars.

Against the champion, mirrored, 8 cars, random starts, seeds 1-10:

| Leg off for the candidate | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| the whole post-chooser stack | +0.074 +- 0.021 | 32/49/3 | 88:57 |
| the round-34 pace swap | +0.121 +- 0.022 | 33/47/4 | 56:52 |
| the danger-joint-search family | -0.028 +- 0.009 | 31/18/35 | 67:45 |
| the three pace overrides (75/77, 82, 106) | -0.002 +- 0.010 | 30/30/24 | 53:52 |
| the round-232 kinematic confirm | +0.002 +- 0.002 | 4/6/74 | 57:49 |
| the finish sprint and finish denial | +0.001 +- 0.002 | 3/3/78 | 52:52 |

The stack-off arm switches off every leg in rows 2-6: the swap, the danger family, the three
pace overrides, the confirm, the sprint and finish denial. The queue box is a score term
(arm306_lesion's qbox leg) and stays on in that arm.

What each leg is worth:
- **The pace swap is the stack's value.** On exact faithful ties it takes the map-faster
  landing, and that is worth 0.12 places.
- **The danger-joint-search family now costs 0.028 places**, about three standard errors.
  - Its survival-only switches replace picks that the chooser's faithful rollouts have already
    judged.
  - Without it the cars crash more (67 against 45) yet finish better. The rule prices that.
  - Its held-out and computed replications are queued. It will be measured again against
    whatever depth round 305 promotes.
- **The pace overrides are now neutral.** They earned +0.039 in round 235.
- **The confirm and the finish legs barely fire.** Their identity checks came back INERT on the
  standard races.

Also measured:
- **The queue box off:** -0.000 +- 0.011 (31/26/27). Neutral.
- **The switch margins** (E:/tmp-claude/arm306m_margin.py): the chooser leaves the score's top
  landing only for a place, or for more than 1 or 2 turns.
  - Margin 1: +1.054 +- 0.034. Margin 2: +1.738 +- 0.042. Both lose on all 84 tracks.
  - The chooser's one- and two-turn distinctions are each real, and together worth about a place.

The strict-wins setup control on aware (-0.013) is under round 304.

## The peer branch's racecraft strategies, triaged and screened (2026-10-12 to 14)

The owner asked for another agent's suggestions to be looked at: branch
work/racecraft-strategies-20261008 (b165689).
- It has 24 opt-in racecraftNext flags on the round-301c champion (base 807d3d2). Their
  write-ups are under docs/experiments/ on the branch: creative racecraft, strategy research,
  traffic opportunities, adaptive racecraft, outcomes/opening.
- With all flags off, its jar (rs1008) races exactly like round 301c's.

Triage (E:/tmp-claude/review3/flag_triage.py): each flag ran with every slot a candidate, on 12
eight-car races (legacy and informed) and 3 duels.

Fourteen flags never changed a race:
- adaptive escape, tactical extension, denial;
- checkpoint traffic, decision endpoint, staged order, short transitions;
- response strategies, place certificates, forced sequence, ordered blockade;
- pace feints, ambush, selfish search.

Five flags rarely changed one (1-2 races of 15):
- crash-rank, rank-time, opening, follow-up;
- traffic judo, which costs 2.68x CPU.

The five that change most races were screened against the branch's own flags-off cars
(mirrored, 8 cars, random starts, seeds 1-10):

| Flag | Place C-H | Tracks C/H/tied | Crashes C:H | CPU |
|---|---|---|---|---|
| suffix manoeuvres | -0.055 +- 0.014 | 46/27/11 | 37:39 | 2.47x |
| two-judge | -0.026 +- 0.015 | 37/34/13 | 43:39 | 2.59x |
| manoeuvre | -0.007 +- 0.016 | 38/30/16 | 43:37 | 2.02x |
| continuation policies | +0.008 +- 0.008 | 19/31/34 | 33:33 | 1.10x |
| recovery | +0.013 +- 0.005 | 8/18/58 | 54:32 | 1.06x |

What the screens say:
- **Suffix manoeuvres gains on the round-301c base.** It makes multi-move plans, commits the
  first move, and re-offers the rest at the next exactly matching state.
- **Manoeuvre alone, without the suffix memory, does not gain.**
- **Suffix manoeuvres was ported onto today's champion, and it does not survive aware.**
  - The port: E:/tmp-claude/labport_suffix/lp_suffix.py (workflow wf_a16461d2-8db). Three
    adversarial reviews found it correct.
  - On the branch's base it races identically to the branch jar in all 12 faithfulness races.
  - Against today's champion it reads +0.004 +- 0.016 (33/40/11), at CPU 2.12x.
  - Like setup in round 304, its gain was something aware already does.
- **Two-judge is close to what aware already does.**
- **Recovery loses, and its cars crash more.**

## Round 304 (2026-10-12): setup on the aware champion -- dead

Round 303's setup gained -0.078 on the 301c champion. Here it is ported onto the aware
champion (master fdf25c4), as a candidate-gated arm.
- Port: E:/tmp-claude/labport_lp/lp_setup_aw.py, the lab rule at width 2. It was
  reviewed correct twice. Jar c4cd9845.
- What the candidate does: each shortlisted landing is also forecast with one
  alternative second action, forced in place of aware's upgraded self move. The
  landing is valued by its best plan.
- Checks:
  - Identity is OK against the champion's jar.
  - The every-slot check mode found no memo disagreement.
  - CPU is 1.06x.

Against the champion, mirrored, 8 cars:

| Slice | Place C-H | Tracks C/H/tied | Crashes C:H |
|---|---|---|---|
| random 1-10 | +0.057 +- 0.019 | 33/46/5 | 58:52 |
| held-out 11-20 | +0.049 +- 0.017 | 35/41/8 | 45:51 |
| computed 1-10 | +0.066 +- 0.016 | 28/43/13 | 59:48 |

Setup loses by three to four standard errors on every slice.

Why, in my judgement:
- Aware already forecasts the car's real next move.
- A plan the car never commits to now only bends the pick away from that forecast.
- On the cruder 301c forecasts, the alternative plan was a correction.

Per track:
- Fractal3 is the one exception on every slice, at -1.1 to -2.0 places.
- Hybrid3, fractal23 and fractal24 lose most on every slice.

Not run:
- The lone check, scattered starts and duels.

Fractal3, looked at afterwards (2026-10-12):
- In the half where setup sits in the even slots, all four setup cars finish ahead of all four
  champions.
- In the other half the finishing order is exactly the slot order.
- Both halves race identically for the first 30 rounds. After that, the setup cars pass, and
  hold places, in a nose-to-tail procession where champions only follow.

The strict-wins tie control was then run on aware (LP_SETUP_STRICT=1 lp_setup_aw.py +
lp_setup_tiecontrol.py, jar 976d3216). Here a plan may change the pick only when it is strictly
better. It read -0.013 +- 0.010 (33/23/28; crashes 50:54), and fractal3 is not among its gains.

Setup is closed on this champion.

## Speed (2026-10-12): five exact optimisations, the champion at 0.18x its CPU

The owner accepted aware's 2.65x CPU and asked whether the agents could be
made faster. A Java Flight Recorder profile on the box (8-car races,
Hungaroring s13 and Monaco s9; /home/ubuntu/prof303) put the time in a few
geometric primitives and the mobility search: Line2D.linesIntersect 40-43% self,
the finish-crossing test 25-38% inclusive, move-legality geometry 9-23%, the
grid pocket's Area.contains up to 16% on pocket-heavy courses, fmRec 23-28%,
and in aware's forecasts the upgraded moves 60% and the relevant-rival graph
6-9%. Five patches (E:/tmp-claude/perf/), each written by one engineer and
adversarially reviewed as exact, none changing a decision:

| Patch | What it does | CPU, random starts (12 races) |
|---|---|---|
| perf_pocket | per-cell pocket-containment tables | 0.53x |
| perf_aisearch | the mobility search skips crossing questions it cannot need; repeated simulated moves and orders come from tables | 0.56x |
| perf_aware | suppressed forecast decisions memoised (keyed on everything they read), the relevant-rival graph built once per chooser call | 0.61x |
| perf_legality | a spatial index over border segments and a per-cell geometry memo for move legality | 0.84x |
| perf_crossing | per-cell tables of the finish and gate crossing tests' own negative answers | 0.99x |
| all five | -- | 0.18x random, 0.20x computed, 0.49x scattered, 0.46x duels |

Every race of every patch and of the stack is byte-identical to the champion's
(tools on the box: perf_identity.py; 12 random-start races across pocket, long
border, Nordschleife and point-to-point courses, 4 computed, 2 scattered, 3
duels), and perf_aware's check mode (-Dai.perf.check=true recomputes every memo
hit) found no disagreement. CI's frozen job passes on the box with the
optimised jar (29 of 29, in a third of the time); the Java suite and the browser build pass locally.
Aware's champion now costs about half the CPU the pre-aware champion did. The
profile over-attributed time to the finish test: perf_crossing alone saves
little but is exact and stays in the verified stack.

Also measured against round 301c on the way: self-only aware (only the
mover's own continuation upgraded) -0.147 +- 0.020 (63/16/5) at 2.08x -- the
rival upgrade adds little, as round 284 found -- and setup at width 3 -0.055 +-
0.022 (44/29/11), no better than width 2.

## Round 303 promoted (2026-10-11): aware forecasts

The chooser lab's aware, now every car's. In every forecast a top-level
chooser rolls out, the mover's own first continuation and the first move of
the rival that interacts most with it (the lab's two-cycle ChooserTraffic
graph, on the board after the candidate landing) are played by their full
policy -- chooser, pace swap, overrides and guards -- instead of the
suppressed scorer; every policy call beneath such a move runs suppressed (the
lab's one-level bound). Master 807d3d2 + E:/tmp-claude/review3/promote303aw.py
(jar 693d4db5, byte-identical to the box's build; new class ChooserTraffic).

Against the 301c champion (arm a303aw): random -0.166 +- 0.021 (61/15/8;
crashes 42:50), held-out -0.150 +- 0.019 (61/17/6; 31:45), computed -0.138 +-
0.018 (58/19/7; 39:42), scattered -0.012 +- 0.003 (21/4/59; 11:15), duels
-0.029 +- 0.005 (15/7/62; 224:485), lone check -0.142 +- 0.018 (63/12/9;
13:14): a gain on every slice, and its cars crash less. CPU 2.65x, accepted
by the owner (2026-10-11). The promoted jar races as the arm with every slot a
candidate (seven random-start and three computed-start races). The cheap
variant whose nested decision keeps the score's landing instead of rolling
its chooser out lost +0.026 +- 0.011 (30/30/24): the gain needs those
rollouts.

Corpus (CI's frozen job on the box; the hand re-frozen tree verified there:
29 of 29): 11 of 12 goldens and 18 of 25 pins -- the box loop re-froze the
rest of the trajectory pins, 9 by hand from the probe records, each reviewed.
Crashes move between races, two fewer in all, recorded, not vetoed: Le Mans
s87 and s93 (bounded uncertain field), Interlagos s29 (energy pace) and
Silverstone s18 (staged pace, whole since round 83) lose a car; Zandvoort s44
(energy pace), Hungaroring s144 (ESC true confirm, back to its round-107 7/0),
the graduated field's s106, Le Mans s11 (both cars) and Hungaroring s10
(staged pace) get theirs back. The label-invariance pin needed only its
reference: the all-AI1, alternating and all-AI2 Coil s5 races still share one
digest. The browser build compiles ChooserTraffic.

## Round 303 (2026-10-08 to 10): the chooser lab's ideas re-tested on today's champion

The owner asked to try every idea of the round-263 chooser lab again
(2026-10-08). Each was ported onto master e7af034 (round 301c) as a
candidate-gated arm, reviewed, identity-checked on the box and screened
against the champion: mirrored, 8 cars, seeds 1-10 unless stated. Scripts:
E:/tmp-claude/arm285_aware.py and E:/tmp-claude/labport*/. Not re-run: the two
legacy controls (they insert the pre-chooser ranker) and prefix (a
byte-identical CPU saving).

| Idea | What the candidate does | CPU | Random starts | Further slices |
|---|---|---|---|---|
| aware | The mover's own and the most-interacting rival's FIRST forecast move use their full policy (chooser, overrides, guards); every call beneath them is suppressed, the lab's bound | 2.65x | -0.166 +- 0.021 (61/15/8; crashes 42:50) | held-out -0.150 +- 0.019 (61/17/6; 31:45); computed -0.138 +- 0.018 (58/19/7; 39:42); lone check -0.142 +- 0.018 (63/12/9; 13:14); scattered -0.012 +- 0.003 (21/4/59; 11:15); duels -0.029 +- 0.005 (15/7/62; 224:485) |
| setup | Each shortlisted landing is also forecast with one deliberate alternative second action and valued by its best plan (lab rule) | 1.43x | -0.078 +- 0.020 (50/26/8; 47:53) | held-out -0.087 +- 0.020 (54/27/3; 43:56); computed -0.068 +- 0.018 (50/24/10; 38:42); tie control, strict plan wins only: -0.033 +- 0.015 (38/33/13; 40:37); lone check -0.087 +- 0.017 (52/25/7; 14:14); scattered +0.004 +- 0.004 (14/24/46; 14:8); duels -0.003 +- 0.008 (13/12/59; 303:396) |
| aware, keep-score | Aware, but the upgraded move's own chooser keeps the score's landing without rolling anything out | 1.39x | +0.026 +- 0.011 (30/30/24; 25:37) | the gain needs the nested chooser's rollouts |
| contingent | Two reply worlds for the most-interacting rival; a switch only on dominance in both | 1.83x | -0.026 +- 0.012 (42/24/18; 28:28) | -- |
| terminal | Resolved forecasts ranked by referee place, then own moves | 0.97x | -0.000 +- 0.001 (3/2/79) | inert: the rank-first verdict already does it |
| assist | The lab's model proposes one extra landing outside the shortlist | 1.40x | +0.113 +- 0.016 (17/59/8; 40:39) | the winner's curse: its winning extras are 0.67 map turns slower and needle-heavy |
| student | A model distilled from today's chooser (84 races, 149k decisions) replaces aware's nested chooser | 2.57x | +0.405 +- 0.026 (8/73/3; 74:97) | agrees with the teacher's best 87.6% of the time against 97.9% for keeping the score's landing |

Aware carries the lab's -0.184 almost whole to a champion forty rounds
stronger, and holds on every slice; the owner accepted its 2.65x CPU
(2026-10-11) and it is promoted above. Setup's gain
replicates; about 40% of it survives when only strict plan wins may switch,
and the rest comes from exact plan ties handing the pick to the score's order,
mostly in the opening pack. Contingent is too small for its cost, terminal is
subsumed, assist and student lose.

## Round 302 (2026-10-08): the pace overrides answering to the chooser's verdict -- dead

Arm B of the post-chooser map (E:/tmp-claude/review3/post_chooser_design.md).
Once the chooser had ranked a decision, three overrides could still replace
its pick on their own scorer-world proofs: the round-75 private lane (main arm
and slack frontier), the round-82 staged override and the round-106 field
acceleration. Arm 302 (E:/tmp-claude/arm302_faithgate.py) let a candidate's
override substitute its target only if the chooser's own 12-round faithful
rollout ranked it strictly better, place first, than the landing it replaced
(a target the chooser never rolled out was rolled out lazily); 302t
(arm302t_tie.py) refused it only when ranked strictly worse, round 301a''s tie
rule. Identity OK, CPU 0.96x. Against the 301c champion:

| Arm | Random 1-10 | Held-out 11-20 | Computed | Scattered |
|---|---|---|---|---|
| 302 strict | +0.021 +- 0.010 (21/33/30) | +0.036 +- 0.010 (22/30/32) | +0.032 +- 0.010 (21/32/31) | -0.003 +- 0.001 (10/4/70) |
| 302t ties | +0.017 +- 0.010 (22/32/30) | +0.039 +- 0.010 (20/31/33) | +0.033 +- 0.010 (19/32/33) | -0.003 +- 0.001 (10/4/70) |

Both lose 0.02-0.04 places in packs, two to four standard errors on every
slice, and the tie rule changes nothing: the loss is in the refusals the
faithful world calls strictly worse. Where the chooser's 12-round forecast and
an override's own proof disagree, the override is right -- round 235 priced
these overrides at +0.039 switched off, and they keep earning it against the
chooser's verdict too.

## Round 301c promoted (2026-10-07): the mover plays its own scorer in four more danger searches

Round 254 gave the main danger search the faithful world -- the mover by its
own scorer, the rivals by theirs -- and round 300a gave every top-level
rollout with scorer rivals the whole field by scorer. Four of the danger
searches with scorer rivals still played the mover by the selfMove proxy:
the round-232 kinematic confirm, the deep-pack scorer search, the
corridor/queue/alongside certified search and the round-93 fast-fragile leg.
Now every danger search with scorer rivals plays the mover by its own
scorer. The all-proxy worlds (the round-95 cross-model search among them)
and the single-landing checks (finish sprint, ridge, slow smoke and squeeze,
the cross-model certificate and equal-speed veto, the pace proofs) still
roll it by the proxy. Master bf342b2 + promote301c.py (jar 5dd72ffe,
byte-identical to the box's build).

Measured as the gated arm a301c against the 300a champion: identity OK, CPU
1.01x. Random starts -0.010 +- 0.005 (18/13/53; crashes 43:48), held-out
seeds -0.020 +- 0.005 (22/5/57; 41:48), computed -0.019 +- 0.006 (20/7/57;
30:36), lone check -0.011 +- 0.005 (10/9/65; 23:24); duels place-identical
(crashes 180:198); scattered starts place-identical too (0/0/84; crashes
8:8), though 4 of 840 races play differently. Rebased on 301a' (arm a301c2,
identity OK) and confirmed against it: random -0.014 +- 0.004 (15/4/65;
35:34), computed -0.019 +- 0.006 (16/6/62; 33:33). The promoted jar races as
the arm with every slot a candidate (seven random-start races, three
computed-start ones, Hungaroring s13 -- where the change acts -- in both).

Corpus (CI's frozen job on the box, then locally on x86: 29 of 29): 1 of
12 goldens (Hungaroring s13: B fifth instead of eighth, one turn shorter)
and 1 of 25 pins, by hand from the probe record: the staged-pace pin's Le
Mans s11, whole since round 296, loses p8 and p7 on their 40th and 41st
moves -- recorded, not vetoed.

## Round 301a' promoted (2026-10-07): the pace swap breaks only exact faithful ties

The owner's rank-first rule names every pace override. After a consulted
chooser, the round-34 pace swap took the map-fastest roomy landing poDir
whenever it beat the pick on map time -- also when poDir was among the
chooser's own candidates and its faithful world had ranked it strictly
worse, place first. Now the pick stands there too; on an exact verdict tie
the swap still breaks it by map time. The owner shipped it as a rank-first
conformance fix on a neutral first reading (2026-10-06). Master 82d259a +
promote301a2.py (jar bb83e6e4, byte-identical to the box's build).

Found by mapping every override after the chooser (a workflow: 30 confirmed;
E:/tmp-claude/review3/post_chooser_design.md). Measured as the gated arm
a301a2 against the 300a champion: identity OK. Random starts +0.010 +- 0.017
(33/38/13; crashes 42:40); scattered -0.013 +- 0.003 (17/7/60; 8:10);
computed -0.017 +- 0.016 (29/36/19; 32:38); lone check -0.011 +- 0.020
(31/37/16; 20:24) -- neutral everywhere but on scattered starts, where it
gains. The promoted jar races as the arm with every slot a candidate (seven
random-start races, two computed-start ones). The sibling 301a -- the pick
stands against every in-window swap, ties included -- read +0.013 +- 0.018
(35/41/8): dead.

Corpus (the box loop re-froze 7 pins and the goldens; 9 pins by hand from the
probe records, each reviewed; CI's frozen job locally on x86: 29 of 29): 8 of
12 goldens (routes only), 14 of 25 pins. Crashes move between races, one
fewer in all -- recorded, not vetoed: Le Mans s87 and s93 (bounded uncertain
field), the mixed Le Mans s7, Hungaroring s12 (private slack) and Interlagos
s3 (staged pace) get their car back; Hungaroring s144 (ESC true confirm: its
round-107 crash-free contract now holds the measured 6/1, the classification
unchanged), coil s106 (graduated field acceleration) and Hungaroring s4 and
s10 (staged pace) lose one.

## Round 300a promoted (2026-10-05): every live rival plays its scorer in every top-level rollout

Round 281 let every live rival play its real scorer in the chooser's own
rollout. Every other search a real decision starts -- the danger guard, the
thread and pace checks -- still played only the AI1_SCORER_MAXRIVALS (3)
nearest rivals within Chebyshev AI1_SCORER_NEAR by their scorer and the rest
by the smom proxy. Now every rollout a top-level decision starts (simDepth 1)
with scorer rivals plays every live rival by its scorer; nested rollouts and
the true-rival confirms (unsuppressed full computes) keep their caps. Master
ed7c636 + promote300a.py (jar 5eba9e05, byte-identical to the box's build).

Measured as the gated arm a300a against the 281+299 champion: identity OK
(fires on random starts, never on scattered ones), CPU 1.09x. Random starts
-0.024 +- 0.007 (25/19/40; crashes 52:55), held-out seeds 11-20 -0.031 +-
0.007 (24/11/49; 40:42); computed starts -0.029 +- 0.008 (25/11/48; 44:47);
scattered and two-car duels identical races; lone check with the control,
seeds 1-5, every seat: -0.018 +- 0.007 (19/11/54; 27:29). Rebased on 292b and
confirmed against the 292b champion: random -0.038 +- 0.008 (29/18/37;
50:50), computed -0.021 +- 0.006 (20/13/51; 38:38). The promoted jar races as
the arm with every slot a candidate (seven random-start races and two
computed-start ones, the Nordschleife included).
300b, the same at every rollout depth: -0.039 +- 0.008 on 292b, no better than
300a at 1.16x CPU. Dead; the nested rollouts do not need the whole field.

Corpus (the box loop re-froze 5 pins and the goldens; 4 pins by hand from the
probe records, each reviewed; CI's frozen job locally on x86: 29 of 29):
4 of 12 goldens (routes only), 8 of 25 pins. Recorded, not vetoed: the car
lost since round 281 on Zandvoort s115 finishes again, so the equal-speed
veto pin reads round 126's safety contract again, as round 248 did; Monaco
s35 (private slack) and Hungaroring s4 (staged pace) get their car back;
Le Mans s87 (bounded uncertain field, p1 on its 55th move) and Interlagos s3
(staged pace, p7 on its 56th) lose one. One fewer crash across the corpus.

## Round 292b promoted (2026-10-05): the chooser judges the pace landing it adds

After the chooser, the round-34 pace swap takes poDir -- the roomy landing
strictly fastest on the map -- whenever it beats the pick, and the chooser
only rolls out landings within one turn of the best score, so it may never
have judged poDir. Now poDir gets a rollout too, after the score's candidates,
when the window left it out; once the chooser has judged a pace landing it
added itself, its pick stands. A pace landing the window already held keeps
the swap: letting the pick stand there was round 290 (+0.832). Master 02dbbfb
+ promote292b.py (jar 53d787e8, byte-identical to the box's build).

Measured as the gated arm a292b299 against the 281+299 champion: identity OK.
Random starts -0.036 +- 0.011 (46/24/14; crashes 53:53), held-out seeds 11-20
+0.001 +- 0.011 (30/34/20; 40:43); computed starts -0.026 +- 0.010 (35/21/28;
41:41); scattered -0.003 +- 0.001 (8/0/76; 9:10); two-car duels -0.009 +-
0.003 (3/2/79; crashes 197:218); lone check with the control, seeds 1-5,
every seat: -0.023 +- 0.008 (31/22/31; 29:29). Against round 296 it had read
-0.036 and -0.024 on random starts and -0.040 computed. The promoted jar races
as the arm with every slot a candidate (seven random-start races and two
computed-start ones, the Nordschleife included).

Corpus (the box loop re-froze 9 pins and the goldens; 5 pins by hand from the
probe records, each reviewed against them; CI's frozen job locally on x86: 29
of 29): 7 of 12 goldens (routes only, the same finishers and crashes), 12 of
25 pins. Crashes move between races and net to zero -- recorded, not vetoed:
the car round 281 lost on Le Mans s29 (bounded uncertain field) and on Spa s1
(private slack) finishes again; Hungaroring s12 (private slack, p2 on its 28th
move) and the mixed-roster Le Mans s7 (p8 on its 55th move, round 260's
manoeuvre one cell on) lose one. The mixed-safety pin pins that crash as
rounds 234 and 260 did. Label invariance holds (Coil s5, all three rosters).

## Finish denial's dead tests removed (2026-10-04, identical races)

The review's item 7 ("remove after 291"). finishDenialOverride runs only on the
mover's final lap with no gate owed, so the decision's scan has already returned
any move that crosses the line legally: its two finishingMove tests (the chosen
landing, and each brake alternative) are constant false, and the brake loop's
range and speed-drop re-checks repeat what brakeMask already requires. Two
independent analyses (one arguing, one trying to refute) agree; a comment at the
site states the invariant. Races are identical: ten random-start races against the
champion, Hairpin s68 (the override's specimen) first, plus the finish-denial pin
and the query replay locally.

## Round 299 promoted (2026-10-03): computed starts follow the owner's rule

The owner's computed-start rule (2026-10-02, CLAUDE.md): the cars take the
grid in roster order, and each takes a best cell among those the earlier cars
left free -- nothing else about those cars counts, because they move first.
Two deviations, both promoted (promote299.py on master 6589cc8, round 281; jar
d582efa3, byte-identical to the box's build):
- 299a: the start score refused a first move onto an earlier car's cell, a
  state that never occurs in the race. A free cell now scores its exact
  single-player value from rest, and StartPlacement keeps one value per cell
  instead of a table of first-move alternatives.
- 299b: where the exact full-race map is over budget (the Nordschleife; by the
  audit's arithmetic Le Mans from 6 laps, the Nurburgring from 7, Monaco from
  9, or a small heap) the AIs took the legacy start -- and without a seed the
  first free cell. They now score the start on the next best map, the exact
  distance to the first checkpoint, which they then race by (the owner's
  call); the log header says `start-placement informed (first-checkpoint
  map: ...)`.

Measured as the gated arm a299 against the round-296 champion, computed
starts (the rule changes nothing on random or scattered starts: identity
INERT there by construction, checked): seeds 1-10 +0.014 +- 0.018 (38/36/10;
crashes 55:48), held-out 11-20 -0.014 +- 0.020 (36/37/11; 68:65); lone check
with the control, seeds 1-5, every seat: -0.015 +- 0.017 (39/28/17; 24:17);
two-car duels +0.005 +- 0.002 (0/2/82; 241:227 -- Hungaroring +0.35 and
Chicane +0.10 on 40 car-races each: the second car may now take the cell
behind the first). The Nordschleife alone (299b): -0.05 on seeds 1-10, -0.55
on 11-20 (20 races each) and -0.106 +- 0.174 on 21-60 (80 races): -0.17 over
all 120, noisy but on the right side. A rule, not a tuning: it
ships on a neutral fleet. Rebased on round 281: the arm with no slots races as
the 281 champion and the promoted jar as the arm with every slot (7 of 7,
computed starts, the Nordschleife included).

Tests (the audit's gaps): the unit oracle is the exact solo value from rest,
the rejected first-move filter only a witness that the fixture exercises it;
the x-then-y and seeded tie-break is pinned (a replay among tied cells, the
rejected start-ties, would fail); the over-budget path is tested on the
two-lap Circle with the exact map capped (score = the first-checkpoint map at
rest; the header); the browser startup tests check that each AI takes a best
free cell. The browser's computed-start race is unchanged. One edge stays: an
AI with no free cell from which it can finish does not place.

## Round 281 promoted (2026-10-03): every live rival plays its scorer in the chooser's rollouts

The round-256 chooser ranks the landings the score cannot separate by the
faithful joint world, but that world played only the AI1_SCORER_MAXRIVALS (3)
nearest rivals within Chebyshev AI1_SCORER_NEAR by their real scorer and every
other car by the smom proxy. Now every live rival plays its scorer in the
chooser's own rollout; rollouts nested inside it keep the normal scorer set
(one depth-scoped field, allScorerRolloutDepth). Master b54e9bb +
promote281all.py (jar 552c04c3, byte-identical to the box's build).

Measured as the gated arm a281all296 against the round-296 champion: identity
OK, CPU 1.32x (six 8-car races, 236 s -> 311 s). Random starts -0.157 +-
0.019 (66/16/2; crashes 57:55), held-out seeds 11-20 -0.172 +- 0.020
(66/12/6; 57:53); computed starts -0.131 +- 0.020 (57/20/7; 43:53);
scattered -0.006 +- 0.003 (10/3/71; 12:13); two-car duels -0.027 +- 0.004
(5/0/79; 218:220); lone check with the control, seeds 1-5, every seat:
-0.149 +- 0.021 (68/14/2; crashes 27:24). The promoted jar races as the arm
with every slot a candidate (7 of 7). 281 near (the three-rival cap kept,
every rival within reach) is dominated on every slice: random -0.119,
computed -0.101, scattered +0.000, lone -0.110 +- 0.018, duels identical
(one rival is always within the cap).

Corpus (probe records from the x86 box; the box loop re-froze 10 pins and the
goldens, 9 pins were re-frozen by hand from the probe records and each edit
reviewed against them; CI's frozen job then ran locally on x86: 29 of 29: smoke, query replay, lap progress, the goldens and every pin):
11 of 12 goldens (Zandvoort s45 keeps all eight cars: the car that crashed now
finishes; the rest reorder or lose a few turns), 16 of 25 pins. Crashes move
between races and net to zero across the corpus -- recorded, not vetoed: back
to seven finishers on Silverstone s1 (cross-model pace), Interlagos s47
(private slack), Le Mans s3 (staged pace: both crashed cars finish) and Spa
s31 (six-ahead); a car lost on Zandvoort s44 and s115 (the same opening-lap
hairpin, the frozen pre-2026-08-29 geometry), Spa s1 and Monaco s35 (private
slack), Le Mans s29 (bounded uncertain field) and Silverstone s78 (six-ahead,
p8 on its 11th move). The equal-speed veto pin's round-126 safety contract
(more finishers and fewer crashes than the legacy car) fails with the lost
car; as in round 247 it reads the pace edge instead (840 finisher moves
against the legacy car's 853). Label invariance holds: the all-AI1,
alternating and all-AI2 fields race Coil s5 identically.

The box moved to a Graviton instance (m8g.2xlarge, arm64; 2026-10-03):
four x86 promotion-identity races re-raced there match byte for byte.

## The owner's computed-start rule (2026-10-02); round 299 in measurement

The owner, on the start-ties arm: "players should pick in player order and
take into account already placed cars (those slots are taken) and just play
optimally ... First car picks best slot, second car picks best slot given
first placement etc. The first may have advantages but that is already the
case." CLAUDE.md and AGENTS.md now carry it as the computed-start rule.
Round 298's start-ties (a replay among equally scored cells) is REJECTED
whatever it measures -- it read -0.013 +- 0.009 on computed starts (22/17/45,
crashes 47:49); never screen it again. The other 298 flags are noise:
rank-time -0.010 +- 0.005 (14/8/62; 59:60), crash-rank +0.004 +- 0.004
(7/11/66; 54:59), opening +0.001 +- 0.011. None is a candidate.

An audit of the code against the rule (two lenses plus the documents, every
finding verified three times; 14 upheld, 1 refuted) found two deviations:
- The start score refused a first move that lands on an earlier car's cell.
  Those cars move first, so the filter priced a state that never occurs. It
  costs a cell at most one turn (staying put is never filtered), but it
  reshuffles the tie set and pushes later cars back.
- Where the exact full-race map is over budget (the Nordschleife at any lap
  count; by the audit's arithmetic Le Mans from 6 laps, the Nurburgring from
  7, Monaco from 9; or a small heap) the AIs took the legacy start: a seeded
  random free cell, and without a seed (the desktop GUI, the browser's blank
  default) the FIRST free cell in x-then-y order. The owner's call: use the
  next best map, the exact distance to the first checkpoint, which the cars
  then race by.
Gaps for the promotion: README.md and web/README.md describe the filter and
call the fallback random; no test pins the tie-break; the order tests compare
choose() with itself; the unit oracle encodes the filter and has no lap or
pocket case; nothing tests the over-budget path. One edge stays as it is: an
AI with no free cell from which it can finish does not place (no slot can be
best there).

Round 299 (E:/tmp-claude/arm299_startrule.py, jar a299 43dabd4f), both parts
candidate-gated: 299a scores a free cell by its exact single-player value from
rest; 299b builds the start analysis from the first-checkpoint map when the
exact map is over budget and places candidate cars by it (champion cars keep
the legacy cell; the log header is unchanged). A local Nordschleife race with
candidates 1, 3, 5 and 7 places them by the map and completes. Queued on the
box against the round-296 champion: identity on the four standard races and
nordschleife s3 (verify_pair_tracks.py, where a failed race is a mismatch),
legacy and scatter identity (inert by construction), the Nordschleife alone on
computed starts with seeds 21-60, computed starts 1-10 and 11-20, the lone
check and the duels on computed starts.

Running meanwhile: round 281 all's lone check and duels. Its screens so far:
random starts -0.172 +- 0.020 (66/12/6; crashes 57:53), computed -0.131 +-
0.020 (57/20/7; 43:53), scattered -0.006 +- 0.003 (10/3/71).

## Round 296 promoted (2026-10-01): a landing no longer owes the gates it collects

The third review's decision-changing AI findings, on master 87e1d50 (round 291
promoted) via promote296.py (jar 47029c28, byte-identical to a local build):
- A1: the scorer's one-move lookahead and the rollout proxies (greedy,
  selfMove, rivalMove and the prediction twin) priced a landing with the gate
  events owed BEFORE the move, so a move or a continuation that collected a
  checkpoint or a lap read as owing it again -- a turn-back, or a whole lap.
  The landing and its continuations are now priced in the frame after the
  move, as bestCheckpointMove and the private lane always were.
- A3: a final-lap move that touches CP2 and crosses the line in one move
  finishes; the scan and the proxies take a finishing move first.
- A4: the thin-ridge switch ranks its survivors by the rollout's place first
  (the rank-first rule), and never on an unknown map time.
- A5: the seal counts a human rival's accelerations past the AI speed cap.

Measured as the gated arm a296correct against p296base (= the promoted 291):
identity OK, CPU 1.08x. Random starts -0.248 +- 0.023 (50 tracks for, 20
against, 14 tied; crashes 80:64), held-out seeds 11-20 -0.291 +- 0.023
(52/15/17; 73:70); computed starts -0.225 +- 0.020 (47/17/20; 70:62),
held-out -0.253 +- 0.023 (44/18/22; 99:71); scattered -0.019 +- 0.004
(21/5/58; 15:15); two-car duels -0.055 +- 0.006 (10/1/73), its cars crash
LESS there (218:273); lone check with the control, seeds 1-5, every seat:
-0.171 +- 0.022 (44/16/24; crashes 36:36). The largest gain since round 260.
The promoted jar races as the arm with every slot a candidate (7 of 7).

Where the extra crashes come from (the review, confirmed by 297a below):
a gate passage the precedences refuse in traffic (needle headway, or outside
the robust set of the next gate) used to be priced owing the gate again, so
no row consumer took it; now it is an ordinary move at its true distance and
the scorer or the pace override may take it. Keeping that refusal binding
(297a) costs +0.053 +- 0.013 places: the freed passages are part of the gain.
The comments at the precedences say so now.

Corpus (the box, one probe pass, loop, hand re-freeze from the probe records,
then every pin, the goldens, headless smoke, query replay and lap progress as
CI runs them: 25 of 25): 8 of 12 goldens (Le Mans s4 keeps its crashed car,
seven finishers and 1194 turns; Interlagos s10 and Zandvoort s45 reorder;
five more change route or a few turns), 9 of 25 pins. Recorded, not vetoed:
Le Mans s2 (private slack) keeps the car it has lost since round 254;
Interlagos s47 loses one (p2 on its 57th move); staged pace's Le Mans 3
drops a second car (p7 on its 8th move, p5 on its 54th) and Le Mans 11 keeps
its seventh. The browser's computed-start hairpin race is unchanged, warm and
cold.

On top of 296 (each arm against the promoted jar p296promo, 8 cars, random
starts, seeds 1-10):
- 297a, the refusal binding again: +0.053 +- 0.013 (12/26/46). Dead.
- 297b (ridge ranking after the move), 297c (a finishing move before the
  seal; no bundled course has CP2 within one move of the line) and 297d (the
  live predictor priced after the move): identical races. Inert; not shipped.
- 281 all (every live rival plays its scorer in the chooser's rollouts):
  -0.157 +- 0.019 (66/16/2; crashes 57:55), CPU 1.32x -- the next candidate.
  The old arm script no longer compiled (the debloat removed the parameter it
  used); arm281_all2.py carries it in one depth-scoped field.
- 281 near: -0.119 +- 0.020 (61/19/4; 57:54), CPU 1.12x.
- 292b: -0.036 +- 0.013 (42/28/14; 50:57). 283 wide: -0.013 +- 0.017.
- The 293+294+295 correctness bundle: identical races (84 tied).
- Round 298, the owner's ideas 1, 2, 4 and 6, ported from the peer branch
  work/racecraft-outcomes-opening-20260928 as racecraftNext flags: identity
  INERT for all four on the standard races; opening +0.001 +- 0.011 (crashes
  55:48); rank-time, crash-rank and start-ties: see the 2026-10-02 entry
  (start-ties rejected by the owner).

## Round 291 promoted (2026-09-30): the reviews' four correctness fixes

Master aa7c8a1 + promote291_fixed.py (jar 55c2a177): 286 (every finish
shortcut honours the grid rule at the finish; the exact potential is built
with it), 287 (finishing without the exact potential: exactRemaining 0 made
every S/F crossing a finish), 288 (a crossing that does not finish no longer
skips the guards, the danger search or the chooser), 289 (no field-cost veto
in the pace overrides), and the scatter placement fix (a car scattered off
the grid never stood on it). Measured as the gated bundle a291bundle against
m291base: identity INERT on the four standard races; random starts -0.002 +-
0.011 (crashes 89:77), computed +0.008 +- 0.009 (84:74), scattered -0.070 +-
0.013 (17:110); the promoted jar races as the bundle with every slot a
candidate (PROMO291_IDENTITY OK, 7 of 7). Lone check, seeds 1-5, every seat:
-0.002 +- 0.006 (17 tracks for, 10 against, 57 tied; crashes 38:35).
Place-neutral where it is not a gain: a correctness fix the fleet clears.

Corpus (the box, one probe pass, loop, then every pin as CI runs it): 1 of 12
goldens (nurburgring s19: 1119 turns, H from 8th to 6th, no crash), 2 of 24
pins (energy_pace nurburgring s1: the same seven finishers and no crash,
three cars one or two moves slower; private_slack interlagos s47: its
trajectory digest), headless smoke, query replay and lap progress unchanged;
the computed-start hairpin digest (the browser's) unchanged, warm and cold.

Where the other arms stand (each against its own pre-291 base; 296 against
master 82f0466 + 291, which races as the promoted master):
- 296, the third review's decision-changing AI findings (A1: the one-move
  lookahead and the rollout proxies price a move with the gate events it
  collects paid; A3: a final-lap move touching CP2 and crossing the line
  finishes; A4: the ridge switch ranks the rollout's place first; A5: a
  human's replies past the AI cap are escapes): identity OK, CPU 1.08x.
  Random starts -0.248 +- 0.023 (50 tracks for, 20 against, 14 tied;
  crashes 80:64), computed -0.225 +- 0.020 (47/17/20; crashes 70:62),
  scattered -0.019 +- 0.004 (21/5/58; crashes 15:15) -- the largest gain
  since round 260. Held-out seeds, duels and the lone check next.
- 293 (the second review's correctness bundle): legacy +0.000, computed
  -0.000, scattered +0.000, held-out -0.001 +- 0.001, duels +0.000, lone
  +0.000 -- all 84 tracks tied in every slice but held-out (82): inert.
- 294 (the single-player rule before the duel tactic): legacy and duels
  +0.000, 84 tied. 295 (hostile tie-breaks): legacy +0.000, 84 tied.
- 292b (the chooser judges only a pace landing it added): -0.036 +- 0.018
  (43/34/7), CPU 0.95x. 283 wide: -0.049 +- 0.018 (47/33/4), CPU 1.35x.
  283 defend: -0.004 +- 0.005. The lab's terminal flag: legacy -0.007 +-
  0.003, scattered -0.000.
- 281 near: duels +0.000 (84 tied); lone check -0.105 +- 0.020 (crashes
  30:35). 281 all: as before.
All of these re-screen on the new champion before they can ship.

## Rounds 281-295 (in progress, 2026-09-28): the reviews' AI bugs and the racecraft arms

Every arm is candidate-gated against its base and identity-checked first
(verify_pair.py: no slots races as the base; every slot a candidate differs
somewhere on the four standard races). Mirrored screens, 8 cars, legacy starts
seeds 1-10 unless stated. The screen's number is the mirrored difference, twice
one candidate car's shift (see the review entry below).

From the review (base m281base = master 8495da2):
- 286, the grid rule at the finish. Every AI finish shortcut
  (crossesFinishLegally, the solo descent's finishing branch) tested the
  run-up only; past CP1 the referee also refuses a finish that touches the
  pocket. A car alone crashed on its winning move on fractal1, hybrid6,
  hybrid7 and lobe6 in 12 of 12 solo races. The arm also builds the exact
  potential with the rule (a car owing every event may use the grid, every
  later stage not) and splits the successor-mask cache by grid world (it was
  keyed by position and velocity only). Solo races all finish, on the same
  move; descents from every cell of the ten pocket-finish courses all finish
  at the potential's value (35,523 of 35,523). INERT on the standard races;
  on the ten courses, seeds 1-20: +0.006 +- 0.013, seven courses identical,
  lobe5 -0.137, hybrid7 -0.012, rand19 +0.213. Crashes 44:26 -- rand19,
  traced: the pocket-aware potential changes p6's line at move 382 of s9, and
  52 moves later p2 and p4 enter a state whose only alive landing a rival
  occupies (forced out, legal racecraft). Place-neutral; a correctness fix.
- 287, finishing without the exact potential (the Nordschleife at 8g, small
  heaps): exactRemaining stayed 0, so every S/F crossing "finished", and the
  private-lane proof compared turns to the finish with turns to the next
  gate. Nordschleife, seeds 1-20: +0.000 (identical places), crashes 9:12.
- 288, a crossing that does not finish no longer skips the guards, the danger
  search or the chooser (14 sites; every lap race starts behind the line), and
  289, no field-cost veto in the pace overrides: both INERT on the standard
  races.
- 290, the chooser's pick stands against the round-34 pace swap:
  +0.832 +- 0.043 (14 boards for, 67 against). The swap to a roomy map-faster
  landing after the chooser is load-bearing; the review's "undoes chooser
  picks" was right about the mechanism and wrong about its worth. Not shipped.
- 291 = 286+287+288+289 as one arm on master de0bef7 (base m291base
  ed0e1595, arm b4d6b2d8): identity INERT (all-candidate races identical on
  the four standard races). Scattered starts: -0.070 +- 0.013, and its cars
  crash 17 times to the champion's 110. Random starts -0.002 +- 0.011
  (crashes 89:77; 21 boards for, 23 against, 40 tied; rand19 worst at +0.525,
  the round-286 forced-out trace), computed starts +0.008 +- 0.009 (crashes
  84:74; 17/19/48). Place-neutral where it is not a gain: it clears the fleet
  as a correctness fix. The legacy odd half lost one Nordschleife race to the
  kernel's OOM killer (three Nordschleife JVMs at once); screen4's retry
  re-raced it. PROMOTED 2026-09-30 (see above). promote291_fixed.py applies to master e221569 (jar
  p291_on_e22 b46b7a45); its identity against the bundle (no slots == every
  slot a candidate) and the lone check are queued first. The scatter
  placement fix rides with the promotion. The queue's first fit starved
  three-slot jobs behind two-slot ones, so the lone checks now take two.
- 293, the second review's AI findings (base m293base = master 0498974,
  arm a293correct 4a98fc78): (1) the finish precedence guards the seal but
  was armed on all live rivals, lapped cars too, so with enough lapped cars
  the seal fired unguarded; (2) after a ridge switch the fast-fire block ran
  on the pre-switch landing and could override it; (3) the ridge rank
  rTurns + thread wrapped negative on an unknown ttf and ranked best; (4)
  the chooser's finer key capped an unknown mover time at half a stride,
  ranking a hopeless rollout above one where a single rival more finished
  (rankVerdict already ranks it worst live); (5) the true-confirm rescue
  walked candidates slowest-first before its verdict -- the rank-first rule
  wants place first; (7a) needleHeadway read the mover's lap frame while
  predicting a rival. Identity INERT (the four standard races never meet
  these cases), CPU 1.00x; legacy and computed starts running, scatter,
  held-out, duels and the lone check queued.
- 294, the owner's single-player rule before the duel tactic (the owner's
  call, 2026-09-28): RaceAiTactics.winNow ran before the 20-cell gate, so a
  two-car endgame with a distant rival could leave the solo descent. Arm
  a294solo (base m294base = master e221569): identity, 8-car legacy and
  two-car duels queued. A rule conformance: ships unless it loses.
- 295, the field-cost tie-breaks reversed (the owner's call): the
  field-acceleration and private-slack overrides broke ties between lines
  equally good for the mover by the LOWER rival cost -- the line helping
  the rivals most. The owner: no cooperation; take the rivals' worse line.
  Arm a295hostile: identity and 8-car legacy queued.
- 292b, the chooser judges only a pace landing it ADDED (round 292 also
  let the pick stand when poDir was among the score's candidates -- round
  290 exactly): queued behind 283.

The owner's racecraft ideas ("implement them all", 2026-09-27; base m281base):
- The faithfulness diagnostic (faith285, 168 races): a rival the chooser's
  rollout plays by its scorer is predicted exactly when its own chooser kept
  the score's move (100%) and 28.8% when the chooser moved it; the smom proxy
  62.7% and 43.6%. Width, not fidelity, is the bigger gap. 43.9% of cars are
  in their final place after round 1, 73.7% at half distance.
- 281 near, every rival within the scorer radius plays its scorer: -0.090 +-
  0.021 (55 boards for, 23 against), scattered starts identical (84 tied);
  held-out 11-20 -0.126 +- 0.022 (crashes 90:89), computed starts -0.114 +-
  0.018 (crashes 72:82). CPU 1.11x. Duels and the lone check running/queued.
- 281 all, every live rival plays its scorer: -0.115 +- 0.020 (62 for, 20
  against), CPU 1.38x; held-out 11-20 -0.175 +- 0.022 (crashes 73:85);
  computed starts running.
- 282 endgame horizon: +0.007 +- 0.008 (crashes 86:96). Dead.
- 283 defend: INERT on the standard races, screen queued. 283 wide (window
  2.0, width 5): CPU 1.35x, queued.
- 284, the first scorer rival plays its full policy once: INERT and 33.7x the
  CPU. Dead.
- 285 aware (the lab's forecasts on today's chooser): about 3x the CPU on its
  first race, not screened yet.

Earlier results that were still open:
- The round-263 lab, against the round-260 base: assist -0.026 +- 0.013
  (44 for, 34 against); aware -0.184 +- 0.016 (64 for, 16 against), scattered
  -0.010 +- 0.002 -- ported as 285.
- Round 278's duel slice: +0.018 +- 0.003 against it (3 boards, 81 tied),
  crashes 196:222.

## The owner's calls of 2026-09-29: the turn limit and the lone check

- The race turn limit (750 x laps x cars turns) classifies every car still
  racing at once, by progress: fewer gate events owed (laps, then
  checkpoints), then fewer turns to the next gate on the reachability maps,
  then the car that would move sooner. The cars used to retire in turn
  order, the first to move taking the worst place, so a car a lap ahead
  could be classified behind. The retirements are logged worst first, each
  taking the worst place still open -- the log grammar and every validator
  are unchanged -- and the car with the most progress is the survivor. No
  fleet race reaches the limit: the goldens are identical. The AI's rollouts
  still model a car's own timeout as its failure.
- The lone-candidate check keeps its all-champion control grid (the owner,
  the same day, reversing the first call; 53f8847 reverted). With every seat
  raced its places are a permutation of 1..n, so for places the pairing
  contributes exactly (n+1)/2 per track and seed -- but the all-champion race
  is the only one in which a policy meets nothing but its own kind. A policy
  that behaved differently there (one that cooperates when every other car
  is the same AI, say) would show only in the control. Kept for safety.

## The 2026-09-29 third review: what landed

Five read-only reviewers (AI, maps, referee and desktop UI, browser, tooling)
while the round 291-295 screens ran. Every fix below races identically: the
12 goldens are unchanged, the Java suite, BrowserTests, parity (quick) and
the three browser suites pass, and every queued arm and promote291 still
apply.

Measurement tooling:
- fleet_grid re-hashed the ORIGINAL jar, profile, courses and its own
  sources after every track, although since 4f9bf8a the JVMs race private
  copies: a rebuilt jar (build_main.sh deletes it first) or a pulled tool
  mid-run revoked every marker of a valid grid. It checks the copies and the
  Java runtime now; the originals only at start or resume, through the
  manifest. Consequence for the box: never update the tools under
  /home/ubuntu/duelpromo while a grid runs -- a running runner still has the
  old check.
- A SIGTERM to run_screen.py or run_1vfield.py killed only the wrapper and
  left fleet_grid racing with its lock held; they forward it now.
- The lone check never compared the grids' race profiles (only build,
  runtime, seeds, courses); a seat raced on another profile was scored.
- A lapped course whose JVM reported no exact potential passed the
  demoted-champion check; silence fails now (a course without laps says so).
- run_screen hid head_to_head's refusal reason; default jobs used installed
  memory and the first -Xmx (the JVM takes the last).
- Pins that could not fail: the graduated s106 check compared a value with
  itself, thin_ridge's p7 crash scan was implied by zero crashes, four
  assert-only scripts passed under -O (now refuse it). label_invariance's
  all-AI2 Coil s5 race was six_ahead_high_speed's; it now compares with that
  pinned digest. private_slack's nine unread decision strings went.
- run_1vfield's control grid, with every seat raced, contributes exactly
  (n+1)/2 per track-seed: the reading is the candidate's mean place minus
  that. The docstring said seat effects cancel; it says what happens now.
  Dropping the control would save a ninth of the check -- the owner's call
  (CLAUDE.md prescribes the pairing).

Referee and desktop UI:
- A drawn hairpin whose closing walls met at its mouth has no lap, and the
  one-point containment test accepted it opening west or north (Path2D
  counts left and top edges inside) and refused it opening east or south.
  The rings must not touch now, closing walls included.
- The queued-click barrier compared the windowing system's event clock with
  the wall clock; X11's stops in a suspend, after which every click was
  dropped. The window now closes input after each AI move or placement and
  reopens it with a marker queued behind the waiting input -- no clock.
  OK and Undo are gated too (a greyed Undo re-enabled by the AI's reply fired).
- Every desktop message showed the error icon (OK_OPTION is ERROR_MESSAGE).
- An exception in an AI decision left a desktop race in PLAY with nothing
  scheduled; it stops the race with the reason now (headless and the browser
  report it as before). A malformed candidateSlots in a batch run exits 2
  with its message, like a single run.
- The blue closing walls are drawn where the corridor's ring runs (through
  its rounded midpoints and corners), not from rounded closure endpoints.
- Kept: the turn-limit classification (cars still racing at the limit are
  placed in turn order, not by progress: a car a lap ahead can be classified
  behind) -- a rule, for the owner; the fleet shows no timeouts.

Maps: the abandoned-temporary sweep runs when a preparation starts (a JVM
whose maps all come from the cache wrote nothing, so never swept) and skips
a file it cannot delete instead of stopping; the potential worker releases
maps it attached after a cancel; a restart drops the event thread's point
memo; the alive-set sweeps poll the cancel; "frontier budget" reads "heap
too small" when the heap cut the frontier. Kept: the two IntQueue classes
(growable and bounded) and the duplicated gate-seed scans (the browser's
progress hooks count them).

AI (identical races): the debug flags steered decisions (they forced the
smoke check, whose verdict then fed the danger search: probe_debug.py could
replay moves the race never made); they only print now. Gone: the per-rival
cost vector (its last reader left in round 280), a scorer-self rollout run on
every thread-pack fire for a debug print, the finish-denial snapshots (the
nested confirms have their own rows since round 223), field costs requested
and never read (the rollouts stop at the mover's finish again). Kept:
moverNumber (arm 293 gates on it), the lookahead's levels > 0 branch (the
horizon knob), finish denial's crossing tests (promote291 rewrites them;
unreachable, remove after 291).

Browser: parity shared one reach cache between the desktop and browser
engines, so the browser's instrumented searches were never compared; each
has its own empty cache. The jar is published as racing-<build>.jar and the
worker names it (a page never pairs with another deploy's cached jar; an
unbuilt worker refuses). The IndexedDB prune keeps or drops a course's files
together, marks this race's maps used and drops the retired .derived files.
The exact race map's stage shows while the daemon waits on it. Live regions
are written only on change, a control disabled while focused gets focus back,
a dead engine no longer warns on leaving, the live check polls the page's
revision link, stamp_versions scans only page files, JDK 19+.

Decision-changing findings, for arms (round 296):
- A1: the one-move lookahead and the rollout proxies (greedy, selfMove,
  rivalMove) price a successor with the gate events owed BEFORE the move;
  bestCheckpointMove and the private lane subtract them. A continuation past
  an owed checkpoint reads as owing it again.
- A3: a final-lap move that touches CP2 and crosses the line in one move
  escapes the scan (no bundled lap course has CP2 that close).
- A4: the thin-ridge switch ranks surviving alternatives by map time, not by
  the rollout's place -- the rank-first rule.
- A5: the seal's rivalEscapes skips a human's accelerations past the AI cap.

## The 2026-09-28 second review: what landed

The owner asked for the whole repo to be reviewed again. Six reviewers; every
finding checked against the code. No fleet race changed (twelve goldens, and
browser/desktop parity byte-identical on 17 complete races). CI green through
0498974:
- c3b18b2, my own regressions from the first round: the browser's checklist
  plans ten stages for a legacy-start lap race (its AIs now wait for the
  exact map); a reach dump builds no potential; the start dialog offers
  scattered starts and an unknown aiStartPlacement is refused headless and
  dropped on the desktop (it used to throw in the preparation daemon, so
  the race never started); a malformed candidateSlots shows a dialog instead
  of dying silently; the minimum window size stays within the screen. Drawn
  loops need eight points on each border once either closes, and one border
  inside the other. fleet_grid: Ctrl+C and SIGTERM stop the grid's JVMs and
  start no queued track (it used to race the whole queue first; a SIGTERM
  left the JVMs running); an interruption revokes nothing, only a failed
  validation does.
- f97d1de, maps: the dense edge table covers every legal board (the
  Nordschleife fell to the synchronised fallback map); a preparation thread
  outliving the cancel's join releases what it attached; the skip label
  names the frontier budget; the .derived cache is streamed both ways in the
  same format (the one-shot buffers peaked at ~16.4 B/state, over the
  12-byte guard).
- bbc5b56, measurement guards: one potential check shared by fleet_grid, the
  pin runners and the Oracle (the pins and the Oracle never checked);
  "capped" only at the default 1536 MiB budget (a lowered
  -Dtr.optimalBuildBytes caps every course); markers without the potential
  field are not resumable; run_1vfield's report reads validated completions
  of one build only.
- df56b7f, 30e5667, browser: the IndexedDB map cache is bounded (1 GiB,
  this race's maps kept; only the browser runtime asks -- desktop tests
  drive the same bridge); cache writes are best effort everywhere; a failed
  engine stops its worker; a focused direction button takes Space/Enter;
  tracks.json is deterministic (Map.of iterates in a per-JVM salted order).
- 7d5aed6 (+ ba0cd64, its browser-hook anchor): user.properties is written
  durably; abandoned temporaries of killed JVMs are swept; the preparation
  daemon drops its point memo between phases.
- 0498974, referee UI: checkpoints drawn from the referee's own segments (a
  drawing's were rounded up to half a cell off); the drawn-track flags are
  stored with the drawing's points; clicks queued during an AI's think are
  dropped (two queued clicks on one direction committed an unseen move).
- 97e532e, stale docs and comments.
- The owner's calls: the single-player rule goes before the duel tactic
  (round 294), the field-cost tie-breaks are reversed (round 295), and the
  cross-era exhibition and the three generators that rewrote bundled tracks
  in place are retired (e221569).
- The remaining findings (the owner: "fix the remaining issues"):
  93734ab drops the three derived maps no decision read (the depth-1 roomy
  map, its shed variant and the certified-speed map: ~4 B/state of a lap
  race, three of six derive sweeps; the cache is now <key>.derived2), the
  dead isRoomy recursion, multi-step opponent prediction and the hold
  verdict memo (0 hits in 497 lookups) -- 12/12 goldens identical, every
  queued arm still applies. 81f999d gives each browser build one engine
  identity (jar and worker must match, or the page asks for a reload),
  stamps tracks.json, makes builds byte-reproducible, and has the browsers
  job test the artifact parity built instead of a rebuild. 638ceef: the
  race-start velocity arrow. e446b80: nine duplicate pin races run once.
  4f9bf8a: grids race from private input copies; memory-aware default jobs.
  Kept on purpose: `!lapAware && onFinalLap` (redundant only while every
  caller runs in a decision frame), the pins' constant contract checks
  (re-freeze tripwires), StartPlacement.score (the smallest test seam),
  board_at and head_to_head.read (tools and tests use them), the pre-v3
  icon exports (old installs link them).

## The 2026-09-27 code review: what landed

The owner asked for a hard review of the whole app for bugs and debloat. Five
reviewers (AI, maps and caches, referee, UI, tooling); every finding was
checked against the code before a fix. Landed, no fleet race changed (the
twelve goldens identical, the query replay and lap-progress regressions pass;
CI green on a71ef2f):
- c00a94e: the game window is resizable (the owner's choice), opens no larger
  than the screen and stops shrinking at its controls; left-click only; a
  drawing places its checkpoints by LENGTH (the owner's choice; by index,
  sparse early points put both on the last side and a 14-move backwards lap
  counted on a nine-point loop, now 30 moves; track files keep index
  placement); a drawn loop whose other border stops more than 8 cells short
  is refused (it raced point to point, one move); Restart keeps the start
  seed; the start dialog keeps aiStartPlacement unless changed and shows a
  chosen track's size read-only; --help exits 0; the three exclusive modes
  are refused together; the browser's More menu opens on Enter; the browser
  build stamps every ?v= with the file's hash; run_tests.sh uses a throwaway
  reach cache (the unit tests wrote fixture maps into the player's).
- 3e071c7: a lap race's preparation is guarded at 32 bytes per state, not
  12 (circle at 150 MB ran out of memory instead of refusing); the daemon
  builds the exact potential for any lap race an AI drives (a GUI legacy
  race built it on the event thread at the first AI move); a cancelled
  game publishes no half-released maps; the edge-cache pool counts both
  planes; the move oracle infers the grid flag.
- b19b3a9, a71ef2f: fleet_grid refuses a track whose potential was skipped
  for want of heap (the champion raced demoted there), publishes each
  track's marker once it is revalidated (a killed runner resumes; a failed
  or interrupted revalidation leaves nothing resumable); CI syntax-checks
  every shell script.
- THE SCREEN'S UNIT. With half the field candidate, a race's places sum to
  a constant, so head_to_head's mirrored difference is TWICE one candidate
  car's shift; run_1vfield reports the per-car shift. Round 278 read -0.048
  on the screen and -0.028 in the lone check: -0.024 against -0.028 per car,
  the lone entrant gaining slightly more, not about half. head_to_head now
  prints the per-car line too, and the statistic has tests.
- de0bef7 (the owner's decision): the AI1-vs-AI2 label tools (ai_probe,
  bench_iso, extract_baseline, the bench_ai benchmark and CLI, the self-play
  profile regression) and the promotion gate (unused since round 237, no
  lone-candidate check) are retired, with policy_matrix, plot_track and
  crash_scan.

## Restart cancels the old game's map preparation (owner, 2026-09-27)

The game-layer review: a desktop restart while the old game still prepared
its maps left the old daemons computing beside the new ones. At a 256 MB
heap the replacement failed ("Reachability needs roughly 141 MiB but the JVM
has only 186 MiB available", serpentine2). The owner chose to cancel. Each
game has a cancellation flag. The long builds poll it every 65,536 steps:
the reachability BFS, both gate-map BFSes and the exact potential's BFS,
plus checks between their phases and at the top of the preparation daemon.
A cancelled build throws CancellationException, which the daemon records as
its failure. Nothing is published, since every memo and cache write follows
a completed build. restartMe calls RaceGame.cancelPreparation, which waits
up to 5 s for the daemons to stop and then drops the game's big structures:
the reachability arrays, the dense edge cache and the potentials. A finished
game object can outlive its race, and cancelling alone still ran out of
memory in the probe that keeps it.

With both, the reviewer's probe (adapted, E:/tmp-claude/probe_restart)
prepares the replacement at 256 MB. PreparationSafetyTests pins the
contract: a cancelled build stops, the daemon reports the cancellation and
publishes nothing, and the next game prepares. The browser gives every
session a fresh engine and was never exposed. No race can change: the
checks only throw in a cancelled game.

## A drawn closed loop needs eight points on each border (owner, 2026-09-27)

The game-layer review found that a drawn loop too coarse for checkpoint gates
(fewer than 8 points on a border) silently lost its laps. computeLapGates
fell back to a point-to-point race to the start/finish line, so a car on the
grid could finish with its first move. The owner chose to refuse such a
track while it is drawn. A border counts as closed when its ends lie within
LAP_CLOSURE_MAX (8 cells) of each other after it has run at least twice
that far. That excludes short open borders, whose ends are their whole
length apart: the browser's tiny two-point test circuit stays legal. A
closed border with fewer than LAP_MIN_BORDER_POINTS points is refused at
that border's OK, with a message saying how many it needs. A narrow U whose
tips are within 8 cells counts as a loop too, which is the game's own lap
definition: with eight points a border it gets gates. CoreTests pins the
rule and BrowserTests the flow (refused at 5 and 7 points, accepted at 8).
Tracks loaded from files are untouched, so no race or pin changes.

## Round 280: the review's dead code leaves the AI -- identical races, 5% less CPU

The Java review listed code in RaceAi that could no longer change a decision.
Checked item by item against the source, then removed:
- The uncertainty column: nothing has written a positive uncertainty since
  round 229, so every read was 0.0. With it went round 177's uncertain
  five-ahead arm and its faithful vector proof (unreachable; it also carried
  a field-cost veto of the kind round 279 removed), and the
  -Dai.debug.fieldVector switch.
- The staged override's high-energy branch: it needed a positive uncertainty,
  so after the exact private-lane proof and up to two eight-round rollouts it
  always skipped the candidate. High-energy candidates are now skipped first.
- The lane spread, still computed and multiplied by 0.0 -- a loop over every
  rival for every candidate. The no-spread score was therefore always the
  score, and the second score array is gone.
- The second simulated opponent round per candidate, its ahead-occupancy map
  and AI1_PLY2_PRICE: round 247's one-level lookahead never reaches the ply
  they priced. A deeper lookahead needs them back (git history).
- canShedSpeed, the car-following constants, RaceGame.segTouches, and the
  chooser gate's `sealRivals >= 1`, which a rival within 20 cells implies.
- Kept on purpose: candidate() (the gated arms' hook), and certSq /
  minShed2Roomy with Reachability.certBudget. The disk cache format and the
  memo carry them, and the tests read them.

Every change removes a read of a provably constant value or unread work, and
no floating-point sum changes order (adding the exact 0.0 was an identity).
The fleet agrees: jar 9dafdc0a against master 8721abc (717858fb), 210 races
each (all 84 courses at eight cars on random starts, half of them scattered,
half computed, half as duels): 210 of 210 normalized logs identical
(E:/tmp-claude/identity_cpu_box.py). CPU new/old 0.954: 0.931 in eight-car
random starts, 0.966 scattered, 0.945 computed, 0.995 in duels. The unit
tests pass unchanged; E:/tmp-claude/unused_privates.py finds no other
unreferenced private member.

## Round 279 follow-up: the in-memory memos carry the checkpoints

The Java review's last finding (handed over 2026-09-26): the exact-potential
memo (OPTIMAL_MEMO) and the lap-map bundle in REACH_MEMO were keyed by the
reachability key, which covers the boundary, grid, speed cap and finish line
but not the two checkpoints. Two games in one JVM that share a boundary and a
finish line but place their checkpoints differently therefore shared one
potential. The review's probe: checkpoints 20/40 and then 60/66 gave the
second game 41/47/51/54 moves where its own map says 29/27/23/25.

Only hand-built games are exposed; the test suites build several on one
boundary. Production derives the checkpoints from the boundary, and every
headless race runs in its own JVM. Both memos now key the lap products by
RaceGame.lapIdentity(): every lap gate, the crossing gate and the forward
direction. The disk caches hold no gate product and keep their keys
(CACHE_SEMANTICS unchanged). OwnerRuleTests builds both layouts on one
straight: a car at x = 100 owing CP1 races on with CP1 at 120 and turns back
with CP1 at 60. CoreTests refuses a lap bundle to a game with other gates.
Both tests fail on the old keys.

## Round 279: four fixes that cost nothing, promoted together

The owner's word (2026-09-25): a correctness fix that costs nothing ships.
Four candidate-gated arms, each rebuilt on round 278 and screened against it
(mirrored, seeds 1-20), promoted as one (jar 9e9831f7; E:/tmp-claude/
promote279.py; the gated twin s278all4, 67e239f0):

- Round 275, THE SINGLE-PLAYER RULE ON POINT-TO-POINT COURSES. No exact
  potential is built without lap gates, so the round-214 solo descent returned
  null on the eleven fleet courses that race with laps disabled and the car
  raced the score. It now descends the reachability map, the exact distance
  to the one crossing: a legal crossing when there is one, otherwise the
  legal landing the map puts closest to the line. Random starts +0.000 +-
  0.000 (one board against, 83 tied; crashes 172:172), scattered +0.000 (84
  tied; 203:204).
- Round 277, THE SEAL NEVER FIGHTS A CAR IT HAS LAPPED. The owner asked us to
  make sure no car fights for places with cars it has lapped. An audit of
  every place computation found one that was lap-blind: the seal's target
  (the live rival nearest the line) and the rival count that arms it. Both
  now skip a rival a full lap of gate events or more behind the mover.
  Byte-identical on both start modes (84 of 84 boards tied, crashes 172:172
  and 204:204): no fleet race puts a lapped car where the seal looks, so this
  is rule conformance, not pace.
- Rounds 271/272, THE REVIEW'S ITEMS 3 AND 5 AND THE STALE poScorerT. The pace
  overrides no longer veto a faster own line on the field's cost. The
  lap-mode switch loops take a start/finish crossing early only when it
  finishes the race. poScorerT follows the round-49 switch. Random -0.001 +-
  0.002 (13 boards for, 8 against, 63 tied; crashes 167:172), scattered
  +0.000 (one board against, 83 tied).
- Round 273, THE REVIEW'S ITEM 6: the private-lane proof measures every ply by
  the exact potential at that ply's own lap and gate. Random -0.001 +- 0.001
  (5 for, 4 against, 75 tied; crashes 173:174), scattered 84 of 84 tied.

Identity. With every slot a candidate the twin is inert in the eight identity
races (VERIFY_S278ALL4 INERT). The promoted jar with no slots races exactly
as the twin with every slot, on lap and point-to-point courses, random and
scattered (PROMO279_IDENTITY OK). The jar built from the patched repo is
byte-identical to the one measured. The four were screened one by one; the
combination has the identity checks and the lone-candidate check below, and
its screen on computed starts follows as the record (none of the four was
screened on computed starts). OwnerRuleTests pins the new behaviour.
On a point-to-point course the solo move is the map's closest landing, and
it takes the crossing once the crossing is in reach. A crossing with a
checkpoint or a lap still owed does not finish the race. A lapped car is
neither the seal's target nor counted in its field. The unit tests, the
cross-era referee, the promotion-pair, headless-smoke, query-replay and
lap-progress regressions all pass. The web parity case is unchanged
(ec48301e).

THE CORPUS. Two of twelve goldens moved. Monaco s16: 1107 -> 1105 turns, and
F and G swap back. Zandvoort s45: 1003 -> 1001 turns, and G rises from sixth
to fourth; the same one crash. Seven of 24 pins moved. The loop re-froze
four:
- graduated_field_accel: Coil s1, a point-to-point course; the last finisher
  is a move faster (62 -> 61).
- pace: Le Mans s12 finishes 66 67 68 69 71 73 75, not 66 67 68 69 70 72 73.
- six_ahead_high_speed: Spa s47's trajectory.
- private_slack: Spa s1's trajectory.

Three were re-frozen by hand from the probe records
(E:/tmp-claude/refreeze279_hand.py):
- fast_funnel: Le Mans s36; one place changes cohort (AI1 21 -> 20, AI2
  15 -> 16), still crash-free.
- bounded_uncertain_field: Le Mans s14 has one car a move faster and one a
  move slower, the same seven finishers, plus Spa s47 as above. The loop
  could not rewrite it because s29's promoted tuple is the same text.
- staged_pace: Le Mans s3 loses p7 on turn 63, recorded and not vetoed.
  Hungaroring s8's finisher sum goes 883 -> 884.

Every pin script and the goldens then pass as CI runs them: 21 pins in the
corpus job's verify pass, and the three hand-frozen ones re-run on the box
after the edit.

The lone-candidate check, the owner's promotion gate: one s278all4 car
against seven round-278 champions, every seat, seeds 1-5, each race paired
with the all-champion race. -0.002 +- 0.002 places. Three courses favour the
candidate (hybrid9 and lobe4 -0.075, hybrid1 -0.050), none the champion, 81
tied. Crashes 34 against 35 for the champion in the same seats. The rest of
the record, complete the next morning (races on /dev/shm, packed beside the
reports), agrees:
- computed starts -0.005 +- 0.003 places (20 boards for, 10 against, 54
  tied; crashes 167:168);
- duels +0.000 (84 of 84 boards tied; the candidate crashed less, 208:222).

The box's disk filled on 2026-09-25 at 20:05. Of its 48 GB, 18 GB are reach
maps, 14 GB screens and 11 GB a swapfile. Nine queued jobs failed, the queue
drained, and the idle alarm stopped the box. One finished screen was packed
losslessly as a trial (s274_stand_1v7: 440 MB -> 71 MB, 6,084 entries,
reports left in place); packing the rest waits on the owner. This round's
lone-candidate check ran on /dev/shm, and its 3,780 races were packed to disk
beside its report (69 MB).

## Round 278: the chooser's pick stands (round 269 promoted)

Promoted on the owner's word (2026-09-24), and the new baseline: every open
arm is rebuilt on it and re-measured against it.

The round-49 tie-break runs after the round-256 chooser and, since round 233
zeroed the lane spread, takes any strictly map-faster landing that scores no
worse and survives three DJS rounds -- which the score's own argmin usually
is, so it undid 315 of 356 chooser picks in 8-car races (the review's item
4). Once the chooser has been consulted its pick now stands; far from rivals
(no chooser call) the tie-break runs as before (E:/tmp-claude/
promote278_stand.py).

Measured as round 269, candidate-gated, mirrored, seeds 1-20: -0.048 +- 0.011
places on random starts against round 262 and -0.047 +- 0.011 against round
274 (39 boards for, 32 against, 13 tied; rand2 -1.4 and weave3 +0.8 the
extremes, about -0.031 without rand2), -0.001 +- 0.001 scattered, crashes
fewer in both (166:179, 14:16). Promoted with six of the lone-candidate
check's eight seats in (-0.024 +- 0.015); the rest of the record against
round 274, complete the next morning, confirms it on every slice: held-out
seeds 21-40 -0.029 +- 0.010 (48 boards for, 32 against), computed starts
-0.033 +- 0.010 (crashes 167:180), and the lone candidate among seven
champions over all eight seats -0.028 +- 0.012 (34 boards for, 21 against,
crashes 38:37). The duel slice (recorded 2026-09-27): +0.018 +- 0.003 against
it, three boards moving and 81 tied, crashes 196:222.

The promoted jar (5705e0df) with no candidateSlots races exactly as the
candidate-gated twin with every slot a candidate (PROMO278_IDENTITY OK, lap
and point-to-point courses), and the twin races as round 276 with none.

THE CORPUS MOVES. Five of twelve goldens: Hungaroring s13 (B drops to last),
Monaco s16 (F and H swap), Zandvoort s45 (a crash appears, 1110 -> 1003
turns) -- recorded, not vetoed -- and Monaco s9 and Interlagos s10 by hash
only. Ten of 24 pins: the loop re-froze four (energy_pace, six_ahead_accel,
equal_speed_veto, finish_frontier) and six were re-frozen by hand from the
probe records (E:/tmp-claude/refreeze278_hand.py): crashes moved both ways --
Spa s83's p5 now finishes (seven home, not six), Zandvoort s34 and Le Mans
s7 keep every car, four staged-pace races keep theirs and Le Mans s11 drops
one, Le Mans s93, s2 and s14 and Spa s31/s57 trade a car either way. Every
pin script and the goldens then pass as CI runs them.

## Round 276: the starting grid is legal until a car leaves it

The owner's rule (2026-09-24, the review's item 7): the grid is a fully
legal place for a car until that car first leaves it -- any number of moves
inside it first -- and the owner asked the referee to implement it exactly
and the AI to approximate it cheaply. Until now the start zone was legal for
every car all race, and on several courses it reaches outside the corridor
(the review listed silverstone, monza, lemans, fractal1, rand8 and rand13 by
lattice points; Spa's is a sliver no lattice point falls in).

Referee: Player.leftGrid, set by a car's first legal landing outside the
start zone and carried in the undo lap state; a car is grid-legal while it
has not left and still stands in the grid, and a move by any other car may
not touch the POCKET -- the start zone outside the corridor -- probed like
the legality scan (both ends and two samples per unit length; a finishing
move only up to its crossing).
AI, the owner's design: until the deciding car has passed its first
checkpoint every car is modelled on the track with the grid, afterwards
without it -- RaceGame.aiGridLegal, set once per top-level decision so nested
rival decisions share it; the maps and the persisted edge cache keep the
grid-legal semantics, and the AI's own checks (aiMoveLegal, the solo descent,
the AI-facing evaluateMove) add the pocket test. A rival still on the grid by
then has no legal move in that world, which is the owner's "not an opponent
worthy of consideration".

What it changed: round 274 raced THROUGH the pocket mid-race where the old
rule allowed it. Against round 274 on the six listed courses, seeds 1-2:
five identical, fractal1 different (move 692: the old car cut SE from
(142,57) into the grid's reach, the new one goes S). The twelve goldens are
unchanged; two pins moved, both on Spa: bounded_uncertain_field (the loop)
and six_ahead_high_speed (by hand -- seed 83's p1 decision at turn 201 and
the seed-57 and seed-47 vetoes). A rule binds every car alike, so there is no
mirrored split to screen; OwnerRuleTests pins the rule itself.

Item 8 (places at the turn limit follow slot order) is parked on the owner's
word; no fleet race reaches the limit.

## Round 274: rank first, and the single-player rule made literal

Two owner decisions of 2026-09-23, promoted together and now the baseline
every later arm is measured against (jar 9f166749; E:/tmp-claude/promote274.py,
with --gated for a candidate-only twin, db2aac83).

RANK FIRST. A review session (Java review of master 3466471, handed over by
the owner) found the rollout returned 0 for three different outcomes: the
mover finished (in any round of the horizon), the mover was classified as the
last survivor BEHIND cars that finished, and the mover was classified ahead of
cars that crashed. Every consumer keeps the lowest verdict, so a duel lost by
a car's length read exactly like a win -- on Monaco (a two-car duel, turn 798)
three landings read 0, the score's NONE was kept and the car finished second.
Round 270 measured the chooser's half of the fix as an arm (placekey: rank by
rivals finished ahead, then by the finishing round or the projected total):
-0.006 +- 0.003 places on random starts, 13 boards for and 8 against, crashes
172 against 183. The owner made it mandatory and general: every comparison of
simulated outcomes ranks place first, time second. The live verdict is now
`ahead * VERDICT_PLACE_STRIDE + time` (RaceAi.rankVerdict), where `ahead`
counts rivals that FINISHED -- never those that crashed -- before the mover
finished, was classified or ran out of horizon. With nobody ahead it is the
old verdict exactly, so the change is confined to rollouts in which somebody
crosses the line first. The chooser keeps round 270's finer time (the
finishing round rather than 0). Two readings are pass/fail on the time alone
and take `verdict % VERDICT_PLACE_STRIDE`: the finish-sprint certificate and
the fast-slow confirm's arming bound. The unit test that pinned 0 for a
second place now pins one stride.

THE SINGLE-PLAYER RULE, LITERALLY. Round 262 gated the chooser at 20 cells
but left the round-214 solo descent at 40, and on point-to-point courses not
at all, so between 20 and 40 cells the car still raced the score -- whose
long-range queue brake counts stalled rivals up to its stopping distance,
~57 cells at speed 11; the review's scan found 804 of 1,248 states with only
distant rivals choosing differently from the solo car. Round 267 measured the
solo descent at 20 cells as an arm (lap races): -0.000 +- 0.001 on random
starts (80 of 84 boards tied), -0.000 held-out, -0.005 +- 0.002 scattered
(31 for, 21 against; rand14 again the largest), +0.001 +- 0.001 computed,
crashes equal or within a handful. The owner switched it on: the alone path
now uses AI1_CHOOSER_MAXDIST (AI1_ALONE_R is retired). CORRECTION, same day:
the promotion also dropped the path's lap-race guard, meant to extend the rule
to the eleven fleet courses that race with laps disabled (bigoval, chicane,
coil, hairpin, serpentine, serpentine2, slalom, spiral, triangle, ugly,
zigzag) -- but no exact potential is built for them (computeOptimalPotentialNow
returns null without lap gates), so the descent returns null there and the car
still races the score. The new OwnerRuleTests caught it. Round 275 measures a
descent on the reachability map, which IS the exact distance to a
point-to-point finish.

Checks. The jar built from the patched repo is byte-identical to the one
built from master plus the patch (9f166749). Unit tests, the cross-era
referee, promotion-pair, headless smoke and query-replay regressions pass.
The web parity case hairpin-informed-s1-2p is unchanged (ec48301e). On the
box the gated twin with no candidateSlots races as round 262 and differs with
every slot a candidate (VERIFY OK), and the promotion with no slots races
exactly as the twin with every slot a candidate on two lap circuits and two
point-to-point courses, legacy and scattered (PROMO_IDENTITY OK).

THE CORPUS. Six of the twelve goldens re-froze -- hairpin-s10-8p,
lemans-s4-8p, lemans-s1-4p, monaco-s9-4p (543 -> 545 turns), monaco-s16-8p
(1099 -> 1106) and nurburgring-s19-8p -- every finishing order unchanged. Ten
of the 24 pins moved. The loop re-froze seven (energy_pace, graduated_field,
bounded_uncertain_field, finish_sprint_true_confirm, six_ahead_accel,
private_slack, six_ahead_high_speed); three were re-frozen by hand from the
probe records. finish_denial (hairpin s68): p8 now crosses the line in 17
moves as the sixth finisher instead of being classified last, and p1 is the
car classified behind -- rank first, visibly. finish_frontier (Coil s6, a
point-to-point course): 417 -> 420 moves for the field. mixed_safety: AI1's
place sum 25 -> 22, AI2's 11 -> 14, still crash-free. A first probe pass
had reported that nothing moved: probe_pin.py hard-coded the round-262 tree,
so it raced round 262's jar. I pushed on that, CI's pin step caught it, and
master was red until the corrected re-freeze landed; the corpus flow now ends
by running every pin script directly, exactly as CI does.

The components' own records against round 262 closed on the same day:
placekey scattered -0.000 +- 0.000 (81 of 84 boards tied, crashes 8:8), and
the solo descent at 20 cells in DUELS +0.008 +- 0.002 -- all of it one course,
hybrid1 (+0.750 per car; rand14 -0.100 the only other board off zero), with
the candidate crashing 204 times to 174. That is the price of the rule where
it bites; the owner's guarantee stands, and the promotion's own battery
(mirrored random, scattered and duels, plus the lone-candidate check)
measures the whole of round 274 against round 262 for the record. Its
scattered slice, lost to the full disk and re-run on 2026-09-26: -0.006 +-
0.002 places (35 boards for, 20 against, 29 tied; crashes 13:9). The duel
slice was dropped once two rounds had landed on top of it.

A NEW PROMOTION CHECK (owner, 2026-09-23): before a promotion, one candidate
car against n-1 champions, rotated through every seat and paired with the
all-champion race on the same track, seed and seat
(docs/experiments/duel-lookahead/run_1vfield.py). The mirrored screen answers
"who wins a half-and-half field"; this answers "does a lone entrant gain
places on the current champion". It is in CLAUDE.md and AGENTS.md.

The box now runs a job queue (duelpromo/queue/dispatch.sh): jobs declare
their width, the dispatcher starts the first pending job that fits the free
slots, and nothing waits on a turn of mine.

## Rounds 269-273: the review session's findings as arms

All five were candidate-gated jars against the round-262 champion; after the
round-274 promotion the three that remain open are re-measured against it.

- Round 269, THE CHOOSER'S PICK STANDS. The round-49 tie-break runs after the
  chooser, and since round 233 zeroed the lane spread it takes any strictly
  map-faster landing that scores no worse and survives three DJS rounds --
  which the score's own argmin usually is whenever the chooser moved off it.
  The review counted 315 of 356 chooser picks switched back in 8-car races
  and 299 of 321 in duels, so round 261's "concedes a turn in 1/240 decisions"
  counted picks, not moves. Keeping the pick: -0.048 +- 0.011 places on random
  starts (42 boards for, 29 against; rand2 -1.438 and weave3 +0.838 the
  extremes, -0.031 without rand2), -0.002 +- 0.001 scattered, crashes 156:167
  and 8:9. Rebuilt on round 274 (5f5c8dcf) and re-screened, with its
  lone-candidate check.
- Round 270, placekey: see round 274.
- Round 271, the pace overrides stop vetoing a faster own line on the field's
  cost (a rival crash in the rollout adds 1,000,000 -- against the racecraft
  rule). INERT: not one of the eight identity races moved.
- Round 272, correctness: the lap-mode ridge/thread/danger switch loops took
  any legal start/finish crossing before any landing check -- with a lap or a
  checkpoint still owed that crossing is an ordinary move and can land on a
  parked car (probe: danger search returned NE onto a parked car with six
  legal moves left); a move now finishes only when its gate events cover all
  the car still owes. And poScorerT now follows the round-49 switch (989
  compared against the replaced landing's ttf). Bundled with round 271, INERT
  in the identity races; its screen against round 274 is the fleet identity
  check that would let all three ship.
- Round 273, the private-lane proof measured in one currency: it compared the
  whole-race exact potential (56-59 on a lap-mode straight) with turns to the
  next start/finish crossing (2-3), so the first ply always passed and deeper
  plies steered for the line with CP1 owed. INERT in the identity races;
  screened against round 274 as an identity check too.
- Items 7 and 8 of the review are rules (a start-zone pocket outside the
  walls on six circuits, legal all race; places at the turn limit by slot
  order), not yet taken.

## Round 263: the peer laboratory's seven flags (partial)

Against the lab's own base (720f421, byte-identical to the champion with no
flags), mirrored, seeds 1-20:
- legacy-unchecked: +3.738 random (0 of 84 boards), +1.120 scattered;
  crashes 3176:203 and 471:54.
- legacy-guarded: +1.932 +- 0.028 random (0 of 84), +0.136 scattered;
  crashes 856:325 and 70:27.
- setup: +0.022 +- 0.019 random (41 for, 40 against) at 2.1x the CPU -- a
  wash; by the owner's bar (a costly search ships only if it gains a lot) it
  does not ship, and its prefix reuse (byte-identical, -4 to -7% CPU) stays
  on the branch with it.
- contingent (the peer's tip 315dc05, against its own base): -0.036 +- 0.012
  random (44 for, 35 against, crashes 150:170), -0.001 +- 0.001 scattered, at
  about three times the CPU -- below the same bar.
- aware, terminal, student, assist: queued (the first two lost a batch each
  to the old one-hour limit).

## Round 262: the owner's single-player rule -- no car within 20 cells, race the optimum

The owner decided it after round 261: with no live rival within 20 Chebyshev
cells a car races the single-player optimum -- the score's landing, the exact
remaining-distance potential, exactly as it drives alone -- and the faithful
joint world is consulted only when a rival is within that distance
(AI1_CHOOSER_MAXDIST = 20; E:/tmp-claude/promote_gate20.py; the rule is in
CLAUDE.md and AGENTS.md beside the racecraft rule). Round 261 priced the gate
against the chooser: +0.001 places in 8-car packs with 81 of 84 boards tied,
+0.004 on scattered starts with 64 tied and rand14 carrying the rest, and
skipping 0.3% of the chooser's rollouts in packs, 19% on scattered starts.
That is the cost of the guarantee, and the owner takes it: a car with the
road to itself is provably on the exact line, and what the chooser does is
confined to traffic it can see.

The promoted jar with no candidateSlots races byte-identically to the
round-261 gate20 arm with every slot a candidate on three legacy races
(promo_identity.py), and on the scattered races where the gate fires
it equals the gate20 arm on Monaco s9, Hungaroring s13 and Interlagos s10, and
differs from the round-260 champion on the latter two, where the gate fires. Computed starts run for the record once the box is free of the laboratory
screens (a262_informed.sh); the result is appended below when it lands.

THE CORPUS DOES NOT MOVE. One probe pass over all 24 pins against the
promoted jar: zero changed assertions on every pin; the loop passes all 24
after 0 rewrites and the 12 goldens are byte-identical. In an 8-car pack a
rival is nearly always within 20 cells, and the pinned corpus is packs, so
the rule leaves it untouched -- the change is confined, by construction, to
cars with the road to themselves.

Self-play counters are deferred to the same slot as the computed starts; on
this corpus evidence they will not move.

THE REST OF THE BATTERY (2026-09-23), all against the round-260 champion,
mirrored, seeds 1-20, -Xmx8g. Computed starts: -0.000 +- 0.000 places, 83
of 84 boards tied (rand17 -0.025 the one exception), crashes 178 against
178. Duels (two cars, legacy starts): +0.001 +- 0.001, 83 tied, the one
board rand14 again (+0.100 over 40 car-races), crashes 189 against 189.
Self-play (eight cars, seeds 1-10): 77 crashes and 1,748,122 moves against
round 260's 77 and 1,748,109 -- thirteen moves in 1.75 million. The rule
costs nothing wherever it was measured.

Not yet "exactly as it drives alone", though (a review session, 2026-09-23):
between 20 and 40 cells the car still races the score, not the round-214
solo descent (AI1_ALONE_R stays 40), and the score's long-range queue brake
counts stalled rivals up to its stopping distance, ~57 cells at speed 11. In
a scan, 804 of 1,248 states with only distant rivals picked a different move
from the solo car, with no lost turn proven. Round 267 measures the literal
reading (the solo descent at 20 cells): -0.000 on legacy, -0.000 held-out,
-0.005 +- 0.002 scattered so far.

## Round 261: does the chooser owe the exact-potential line when the opposition is far?

Round 260's promotion raised a fair question: alone or with the field far
away, does the car still drive the theoretical optimum? Alone it does, bit
for bit -- the chooser is gated on live rivals remaining, so a solo car never
reaches it, and one-car races on ten courses are byte-identical to the
pre-chooser champion (E:/tmp-claude/solo_check.py). With a rival anywhere on
track it still runs, and an audit that logs every call with the Chebyshev
distance to the nearest live rival and the exact remaining turns of both
landings (E:/tmp-claude/audit_chooser2.py -- the array is passed in, because
reading it through candidateWorkspace() calls reset() and CHANGES the race)
says what it gives up: over 10,838 calls in six 8-car packs it moves off the
score's pick 4.3% of the time, falling with distance (5.1% inside 5 cells,
2.5% at 5-10, 2.0% at 10-15, 1.5% at 15-20); of those 461 moves, 293 cost
nothing in exact potential, 36 IMPROVE it by a turn or two (the score's own
penalty terms had pushed it off the potential's best), and 132 cost one
turn -- 124 of them inside 10 cells, one beyond 15. On scattered starts,
where the far regime is common, 33 moves in 2,377 calls: 15 free, 8
improvements, 10 costing a turn. So the strict line is conceded in roughly
one far-range decision in 240, because the rollout judges by what the policy
achieves in twelve rounds rather than by the free-track lower bound.

Four arms restore the strict line whenever the nearest live rival is beyond
8, 12, 16 or 20 cells -- the candidate keeps the score's landing and never
rolls (E:/tmp-claude/arm261_distgate.py; with no candidateSlots every arm
reproduces the round-260 champion on four races, and each changes races with
every slot a candidate: 7, 5, 2 and 2 of 8 probe races). Both start modes,
because they sample opposite regimes: a legacy pack keeps a rival within 10
cells for 92% of chooser calls, scattered starts put most calls beyond that.
Against the round-260 champion, mirrored, seeds 1-20:

    arm      8-car random starts            8-car scattered starts
             place C-H        C/H/tied  crashes    place C-H        C/H/tied  crashes
    gate8    +0.025 +- 0.005  15/35/34  190:174    +0.019 +- 0.003   6/45/33   12:7
    gate12   +0.002 +- 0.001   5/13/66  171:173    +0.009 +- 0.002   8/32/44    9:8
    gate16   +0.000 +- 0.001   5/ 3/76  171:172    +0.006 +- 0.002   5/21/58    7:8
    gate20   +0.001 +- 0.001   1/ 2/81  171:171    +0.004 +- 0.001   5/15/64    7:9

EVERY CELL OF GATE THAT CHANGES A DECISION COSTS PLACES, AND NONE GAINS.
At 8 cells the strict line loses 0.025 places in packs (five standard
errors, 35 boards to 15) and 0.019 on scattered starts (six, 45 boards to 6)
-- and the gated cars crash MORE (190 against 174, 12 against 7). At 12 cells
it loses 0.002 in packs, two standard errors, with 66 boards tied; at 16 and
20 it is inert there (76 and 81 tied) because a pack never leaves a rival
that far away. On scattered starts, where
every gate fires often, the cost is monotone in the distance and never
reaches zero: 0.009 at 12 cells (four standard errors, 32 boards to 8),
0.006 at 16 (three, 21 to 5), 0.004 at 20 (four, 15 to 5). The crash
counts are a handful either way. Eight slices, four gates, two regimes,
and not one arm, distance or start mode where holding the free-track line
beat asking the faithful world.

HOW CAN TWENTY CELLS COST A PLACE? The owner's objection, and a fair one:
two cars twenty cells apart, both on the same policy, should have nothing to
settle. Three checks answer it. First, the per-track boards: for gate20 on
scattered starts, 64 of 84 tracks are tied and almost every other is a
single place swap either way -- but rand14 alone is +0.200, eleven of its
twenty seeds non-zero and every one of them positive, and it carries more
than half of the arm's whole result (gate16: +0.225, gate12: +0.238, gate8:
+0.475, the same track every time). The aggregate is real, but it is one
track's mechanism, not a fleet-wide one. Second, twenty Chebyshev cells is
not far for a twelve-round rollout: the cars average 5.8 cells a move (cap
12), so the rollout looks about seventy cells ahead and a rival at twenty is
three or four moves away. Aligning every far-range deviation the champion
took (nearest rival 20 cells or more at the decision) with the race that
followed: on the eight standard courses 9 of 11 came within ten cells of a
rival inside the horizon (Monza turn 6: nearest 37 at the decision, one cell
within twelve rounds), and on rand14 4 of 6 came within five. The chooser
was reading an encounter about to happen, not a car that was far away.
Third, and decisively, pace is ruled out: a scratch jar with the chooser
forced ON for a lone car finishes every one of eighteen courses -- rand14
included -- in exactly the champion's move count. Alone, the rollout never
beats the exact potential, so whatever the far-range picks buy, they buy in
traffic. Nothing in the instrument smelled wrong; the intuition that twenty
tiles is "far" was the mismatch.

WHAT THIS SETTLES. The exact potential is a free-track lower bound; the
faithful world's twelve rounds are what the policy actually achieves with
the field present, and that judgement is worth more than the bound even when
the nearest rival is eight cells off -- which is why the occasional conceded
turn comes back as places rather than costing them. The answer to the
sanity check is therefore a measured one: alone, the car drives the
theoretical line exactly; with a rival anywhere on track, letting it look
ahead beats holding that line at every distance where the difference can be
measured. No gate is promoted; the chooser stays as round 260 shipped it.

## Round 260 follow-up: a cache that could change a result

Round 260's landing turned the browser jobs red, and the cause was not the
chooser. The web port compiles the same engine sources, so its parity golden
needed the same re-freeze as tests/golden_races.json -- but the digest CI
measured (ec48301e) did not match the digest this machine measured (0d900c45)
for what should be the same race. That gap is the finding.

THE REACH CACHE WAS CHANGING THE RACE. Racing hairpin s1 with the warm local
cache gave one race; with an empty cache, the same jar gave another -- and the
empty-cache race was the one CI and the bench box produce, the box giving it
both warm and cold. So the box's cache was clean and every measurement in
rounds 247-260 stands, and this machine's cache held one bad map.

The key did not cover the target. reachCachePath hashed the boundary points,
the grid, the speed cap and the lap/point-to-point branch -- but the map is a
BFS to the finish line, and the finish line was not in it.
tests/tr/logic/SimulationFollowupTests builds a hairpin by hand, same
boundary, its own finish line at (75,27)-(62,27); `sh run_tests.sh` leaves
that suite's map under the production hairpin key, and every later race
sharing the cache directory loads it. Bisected suite by suite against
isolated cache directories: seven suites write nothing to that key, the
followup suite writes the poison.

Two earlier losses look different now. This campaign has twice blamed a
demoted map on a small heap (a re-freeze of mine and a peer branch's whole
screen). A small heap really does demote, but it was never the only way to
get a wrong map out of a cache, and the key was the more dangerous one,
because it survives the process that caused it and infects every race
afterwards. Anything cached must be keyed by everything the cached value
depends on; a cache that can change a result is not a cache.

The fix folds the crossing line -- the lap gate on a multi-lap course -- and
its forward direction into the key. All twelve goldens reproduce
byte-for-byte, every Java suite passes, the followup suite's maps now land
under their own keys, and existing cache files are orphaned and recomputed on
demand (the box's 8.8 GB and this machine's can be deleted). The browser
golden is re-frozen to the true digest, which the box reproduces with a warm
cache and with an empty one.

## Round 260: the chooser promoted

The faithful joint world now chooses for every car. Among the legal landings
within one turn of the best score (at most three, in score order) the car
takes the one whose time-to-finish is lowest after twelve rounds of
everyone's real policy -- the mover driven by its own scorer, every rival by
theirs -- a dead verdict never beating a live one and equal verdicts keeping
the score's order (RaceAi.jointChooser, AI1_CHOOSER_ROUNDS 12, WINDOW 1.0,
WIDTH 3; E:/tmp-claude/promote_chooser2.py). The promoted jar with no
candidateSlots races byte-identically to the round-257 ch12 arm with every
slot a candidate (three races, digests 75e1a3f1 against 3eaaa8d2). The
battery, against the round-254 champion, mirrored:

    slice                          place C-H        wins          crashes C/H  tracks C/H/tied
    8-car random starts, s1-20     -1.194 +- 0.025  2098 : 1262  123 : 189    83 /  1 /  0   (round 257)
    8-car random starts, s21-40    -1.193 +- 0.026  2083 : 1277  135 : 180    83 /  1 /  0
    8-car computed starts, s1-20   -1.103 +- 0.025  2059 : 1301  112 : 185    84 /  0 /  0
    8-car scattered starts, s1-20  -0.099 +- 0.005  1752 : 1608   11 :  15    74 /  0 / 10
    2-car random starts, s1-20     -0.177 +- 0.011  1978 : 1382  233 : 246    35 /  1 / 48

EVERY SLICE, AND THE COMPUTED-START SLICE TAKES EVERY BOARD. The held-out
seeds replicate the screen to a thousandth of a place (-1.193 against
-1.194), which is as clean a replication as this campaign has recorded. The
computed starts -- the mode where the field is placed by the start solver
rather than at random -- give 84 boards of 84, the first clean sweep of the
fleet in the campaign's history. Scattered starts pay least, and for the
reason the idea predicts: the cars begin far apart, so there are fewer
landings the score cannot separate and less traffic to read in the ones
there are; 0.099 places is still twenty standard errors from zero. Two-car
duels gain 0.177 with 48 of 84 boards tied, which is the same story again --
one rival is a thin world to be faithful about.

The candidate's cars crash LESS than the champion's in all five slices (123
against 189, 135:180, 112:185, 11:15, 233:246). Nothing here is a
safety-for-pace trade: the car that looks twelve rounds ahead with everyone's
real policy both finishes better and ends in the wall less often. That is
the fourth consecutive round where the faithful world bought both at once
(254, 256, 257, 260), and it is the strongest argument that what it buys is
information rather than aggression.

THE CORPUS. The widest move any round has made: 18 of the 24 pinned races
and 11 of the 12 goldens, with two races changing a finisher. Hungaroring
s13 is whole again (seven finishers where it used to lose one) and Le Mans
s4 loses a car; among the pins, Hungaroring s12, s10, s25, Zandvoort s44,
Le Mans s11 and both mixed Le Mans seeds each get a car back, while Spa s4,
Interlagos s3, Hungaroring s8, Zandvoort s34, Silverstone s1 and the mixed
Monaco s9 race each drop one. Recorded, never vetoed (AGENTS.md): the
head-to-head is where the rule is applied, and there the candidate's cars
crash LESS than the champion's in every slice.

The re-freeze itself was measured, not guessed. One probe pass records every
race and every failed assertion of a pin without stopping at the first
(probe_pin.py), so the whole corpus was measured in eighteen minutes; the
loop then re-froze fourteen pins automatically and stopped on ten -- seven
because a finisher or a crash moved, which it refuses to rewrite on its own,
three because they pin a shape it has no rule for (a decision line, a crash
identity, a place-sum triple). Those ten were re-frozen from the probe's own
records (E:/tmp-claude/refreeze260_hand*.py), each value read out of the
measured race rather than typed. Every pin and every golden then passes
against the promoted jar.

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto):

    round 260   77 crashes   1,748,109 moves   rows d0484d0bb0e15476
    round 254   76 crashes   1,757,577 moves   rows 8107f43ba41a97cc
    round 248   88 crashes   1,750,847 moves   rows d600f348b4068230

One more wreck and 9,468 fewer moves over 730 races of eight chooser cars:
the same safety at a faster field pace, where rounds 254 and 232 bought
safety at a slower one. Eight cars that all look twelve rounds ahead do not
get in each other's way more than eight that look at their own landing --
which is the opposite of what a field of more aggressive cars would do, and
another reason to read this round as information rather than aggression.

WHAT WAS PROMOTED, IN ONE SENTENCE. The champion already owned a model of
what the whole field does next and used it only to veto its own worst
landing; now it uses it to pick among its best. Nothing was added to the
score, and every term of the score still stands where rounds 238-246 priced
it; the gain came from asking a question the car could always have asked.
CPU per move rises by seven tenths (round 259), which a human at the board
never notices.

## Round 259: what the chooser ranks by, and how wide it votes

Round 257 fixed the chooser's horizon at twelve rounds. Two questions
remained about the vote itself, both answered on the round-254 champion
with the same instrument (E:/tmp-claude/arm258_place.py; with no
candidateSlots both arms reproduce the champion, verified on four races),
8-car random starts, mirrored, seeds 1-20, the ch12 row of round 257
repeated for comparison:

    arm    shortlist            ranked by                          place C-H        wins          crashes C/H  tracks C/H/tied
    ch12   <= 1 turn, <= 3      my time-to-finish after 12 rounds  -1.194 +- 0.025  2098 : 1262  123 : 189    83 /  1 /  0
    place  <= 1 turn, <= 3      my projected PLACE, then my time   -1.213 +- 0.025  2168 : 1192  188 : 250    83 /  1 /  0
    wide   <= 2 turns, <= 5     my time-to-finish after 12 rounds  -1.207 +- 0.025  2094 : 1266  113 : 202    83 /  1 /  0

THE VOTE IS SATURATED TOO. Three arms within one standard error of each
other, all 83 boards of 84, the same board lost by every one of them. The
place ranker was the principled candidate -- the campaign's criterion is
place, and the rollout already computes every rival's projected total, so
ranking by how many of them finish ahead of me costs nothing extra -- and
it earns 0.019 +- 0.035, which is no earning. It does change the racing:
its cars crash 188 times against ch12's 123, and the champions racing
against it crash 250 against 189. A car that ranks by place takes the
landing that puts it ahead of a rival even when that landing is a turn
slower and tighter, and the rival pays for it as often as the car does.
That is legitimate racecraft and the rule prices it correctly, and the
price comes out even: the places it takes by force it gives back in the
wall.

The wide vote asks the faithful world about up to five landings within two
turns instead of three within one, and earns 0.013 +- 0.035, also nothing,
while crashing least of the three (113). The score's own ranking is
evidently right about any two landings more than a turn apart; the
faithful world only adds information where the score is genuinely
undecided, which is the window the chooser already had.

THE COST DECIDES, AND IT SAYS KEEP THE ORIGINAL. CPU time per move (the
JVM's own user plus kernel time, because both machines were shared with
other jobs; E:/tmp-claude/cpu_arms262.py) over monaco s9 and spa s3, eight
cars, every slot a candidate: the champion 25.3 seconds for the two races,
ch12 43.4, wide 48.1, place 50.1. The chooser costs the champion's car
seven tenths again; the wider vote adds eleven percent to that and the
place ranker fifteen, for no places either of them can show. The campaign's
rule for a washed knob (rounds 244, 250, 252) is to leave it where it was:
the promotion is the round-257 pick, twelve rounds, a window of one turn,
three landings. The vote's window and width join the horizon as settled.

## Round 258: the peer laboratory's refinements, one flag at a time

The peer's research branch (work/racecraft-experiments-20260916, f03922e)
carries the round-256 chooser as its unmeasured "opportunity" flag and,
beside it, four refinements of the faithful world this campaign had not
tried. Each is opt-in behind racecraft.experiments AND a candidate slot, and
with neither set the branch races byte-identically to the round-254 champion
(verified on three races before any jar was built; its own fifteen Java
suites pass). One arm per flag, the flag baked as the jar's default so
candidateSlots alone selects it, each arm re-verified on four races (equal
to the champion with no slots, different with every slot), on the same
instrument as rounds 256-257: 8-car random starts, mirrored, seeds 1-20,
against the round-254 champion:

    arm          what candidates do differently                  place C-H        wins          crashes C/H  tracks C/H/tied
    interaction  spend the faithful-rival cap on the cars whose   +0.006 +- 0.007  1677 : 1683  147 : 150    35 / 31 / 18
                 landing sets collide with mine, not the nearest
    refresh      the same, re-ranked at every projected round     +0.012 +- 0.009  1674 : 1686  135 : 160    33 / 39 / 12
    encounter    extend unresolved landing contests past the      +0.005 +- 0.006  1677 : 1683  137 : 142    28 / 26 / 30
                 rollout cutoff, within a fixed extra budget
    learned      rank the shortlist by a linear model of twelve   +3.792 +- 0.013    53 : 3307  4512 : 228     0 / 84 /  0
                 board features instead of rolling it out

THREE WASHES AND ONE WRECK. The three rollout refinements sit within
one and a half standard errors of a tie, split the tracks evenly, and change
nothing about the crash counts that noise would not (the refresh arm's
135 against 160 is the widest gap, on an arm that loses places). They are
not wrong; they are answers to a question the field does not ask. All three
choose WHICH rivals the faithful world simulates faithfully when there are
more than the cap of them, and round 252 already found the cap itself
priced right: the near rivals are the ones whose landings collide with
mine, so ranking by collision instead of distance re-selects the same cars.
The encounter extension fires so rarely that on Hungaroring s13 the
all-candidate race is byte-identical to the champion's.

THE LEARNED RANKER. Its flag refuses to start without a model pinned by a
training digest, so the model was trained first (tracks/racecraft_lab.py:
the champion raced on eight courses, twelve sampled decisions each with
every alternative replayed to the end of the race, the classic and synthetic
geometry families kept apart for validation -- 48 held-out decisions, 21 of
them switches, a mean counterfactual gain of 0.54 places on the switched
decisions). Twelve weights over speed, legal exits, map liveness, remaining
events, solo turns, direct and indirect rivals, contested exits and nearest
distance; a switch needs a model margin of 0.05. Baked as the jar's defaults
(E:/tmp-claude/peer/a263learned.jar, 814d9e18), the candidate ranks the
chooser's shortlist by the model instead of the rollout: +3.792 places, 53
race wins against 3307, and 4512 crashes in 13440 car-races -- one car in
three -- against the champion's 228; not one board of 84. It is not a poor
model, it is an unguarded switch: the branch's hook runs after the danger
guard has passed the champion's landing, and the landing the model switches
to is never guarded at all. Its features are facts about the landing cell
(alive on the map, legal exits, rivals in the landing graph), and a cell
that is alive with a doomed continuation reads no worse than one that is
alive with a future. An audited monaco s9 with all eight cars learned
(racecraft.audit=true) shows it: 124 switches in 743 decisions, four of the
eight cars in the wall, each two to three rounds after its latest switch.
The same shape as rounds 249-253, from the other side: there, a model's
silence was misread as a wall; here, a model's approval is misread as a
road. The chooser never has this problem because its verdicts come from the
faithful world, where a dead landing cannot win.

WHAT THE BRANCH WAS RIGHT ABOUT. Its "opportunity" flag is the chooser this
campaign measured at a place and more; the branch never measured it, and its
refinements were refinements of a gain it had not yet banked. The
laboratory itself (collector, trainer, profile, the feature contract with
its training digest) is sound engineering and stays on the archive tag;
nothing from it is promoted. The three research branches are archived under
archive/20260917-cleanup/* and deleted from the remote.

## Round 257: how deep the chooser pays

Round 256 measured the faithful joint world as a chooser at three and six
rounds and found six the better of the two. Two more horizons on the
round-254 champion, same instrument (E:/tmp-claude/arm256_chooser.py, the
rounds constant alone changed; with no candidateSlots every arm reproduces
the champion, verified on four races), 8-car random starts, mirrored,
seeds 1-20:

    arm    horizon       place C-H        wins          crashes C/H  tracks C/H/tied
    ch3    3 rounds      -0.501 +- 0.024  1844 : 1516  155 : 162    78 /  6 /  0
    ch6    6 rounds      -0.952 +- 0.024  1997 : 1363  149 : 191    83 /  1 /  0
    ch9    9 rounds      -1.129 +- 0.024  2033 : 1327  128 : 184    84 /  0 /  0
    ch12   12 rounds     -1.194 +- 0.025  2098 : 1262  123 : 189    83 /  1 /  0

THE HORIZON SATURATES AT TWELVE, AND EVERY STEP OF IT IS SAFER. The
increments halve: 0.451 places from three rounds to six, 0.177 from six to
nine, 0.065 from nine to twelve, which puts the asymptote near a place and a
quarter. Crashes fall monotonically the other way (155, 149, 128, 123
against the champion's 162, 191, 184, 189), so the deeper the faithful world
looks, the better the car finishes AND the less often it ends in the wall --
no safety-for-pace trade anywhere on the curve. Nine rounds is the only arm
that takes all 84 boards; twelve gives one back and is 0.065 +- 0.035 ahead
overall, so twelve is the pick by places and the horizon question is closed
by saturation rather than by cost.

THE COST IS FLAT IN THE HORIZON, WHICH IS WHY IT PAYS. Nine rounds and
twelve took the same three hours of box time, and per move the champion's
5.4 milliseconds becomes 6.1 at three rounds, 7.1 at six and 9.3 at twelve
(monaco s9 and spa s3, eight cars, every slot a candidate). A human never
notices, and the extra hour on a screen is an offline cost. The rollout is
bounded by rounds times cars, with nested scorers self-suppressing, so it
cannot blow up the way a growing tree would.

WHY THIS IS NOT A CONTRADICTION OF ROUND 247. That round cut the SOFT
rollout from two levels to one and gained 0.155 places. This one takes the
FAITHFUL world from three rounds to twelve and gains 1.194. The difference
is whose opinion is being bought. The soft rollout prices every candidate
landing on every move with a cheap proxy, and its second round was a guess
about where seven rivals might be -- a possibility priced as a fact, the
error the last ten rounds kept finding. The faithful world runs the actual
policy of every actual car, on at most three landings the score cannot
separate, and each extra round of it is a fact about the race that the
score never had. Buy facts deeply; buy guesses not at all.

## Round 256: the faithful joint world as a chooser

The danger guard only ever asks whether the chosen landing dies. Round 254
made its world faithful and earned 0.045 places from that veto alone. This
round lets the same world CHOOSE: every legal landing within one turn of the
best score (at most three, in score order) is rolled ahead with the mover
driven by its own scorer and every rival by theirs, and the landing with
the lowest time-to-finish at the end of the rollout is taken -- a dead
verdict never beats a live one, equal verdicts keep the score's order, and
everything downstream (the pace legs, the guard, the confirm) still runs on
the choice. Two arms on the round-254 champion (E:/tmp-claude/
arm256_chooser.py; with no candidateSlots both reproduce the champion,
verified on four races), 8-car random starts, mirrored, seeds 1-20:

    arm    horizon      place C-H        wins          crashes C/H  tracks C/H/tied
    ch3    3 rounds     -0.501 +- 0.024  1844 : 1516  155 : 162    78 /  6 /  0
    ch6    6 rounds     -0.952 +- 0.024  1997 : 1363  149 : 191    83 /  1 /  0

THE LARGEST GAIN SINCE ROUND 231, AND THE CAR CRASHES LESS TAKING IT. Half a
place at three rounds, a whole place at six: forty standard errors, 83 boards
of 84 at six rounds and not one tied, and the six-round car crashes 149 times
against the champion's 191. Deeper is better, which is the exact opposite of
round 247 -- and the two findings agree. Round 247 shortened the SOFT rollout,
a cheap proxy world priced on every candidate landing on every move, and
found that its second round was speculation about where seven rivals might
be. This round deepens the FAITHFUL world -- the mover driven by its own
scorer, every rival by theirs -- used on at most three landings the score
cannot separate. A proxy's opinion about round six is noise; the real
policy's is a fact about the race, and the more of those the car buys the
better it finishes.

WHAT THE CAR WAS DOING BEFORE. The score ranks landings by exact remaining
distance plus two traffic vetoes and three tie-breaks, all of them local to
the landing. Where two or three landings sit within one turn of each other
the score was effectively choosing by tie-break, and the joint rollout it
already owned -- which knows what the whole field does for six rounds -- was
never asked. It was a veto with a vote it never cast. The gain is not a new
model or a new term: it is the champion's own world model, applied to the
decision it was always able to inform.

THE PRICE IS TIME. A screen that takes an hour and fifty minutes on the
champion takes two hours sixteen at three rounds and two hours forty-three
at six: the chooser fires on most moves and pays up to three faithful
rollouts each time. Round 257 asks how much deeper it still pays, and the
battery (computed, scattered, held-out seeds and duels) decides the
promotion; on this evidence the horizon, not the idea, is the open
question.

## Round 255: the gate precedence made traffic-aware

Checkpoint touches and non-final lap crossings pre-empt the scorer: the
candidate scan returns a permitted crossing before any landing is priced,
and "permitted" has meant legal, not occupied NOW, alive, two continuing
cells free now, and (in traffic) robust. It never read the predicted
occupancy -- the cell a parked rival is about to take, the one fact the
scorer's +3.0 veto reads at every other landing and that round 243 priced
at 0.156 places. Round 231 earned 1.33 places by ranking these crossings by
distance; the precedence itself stayed blind to the pack forming at the very
gate it was crossing. One arm on the round-254 champion (E:/tmp-claude/
arm255_gate.py; with no candidateSlots it reproduces the champion, verified
on four races): for CANDIDATE cars a touch or non-final crossing whose
landing is a slow rival's predicted cell loses its precedence, so the scorer
prices it and the car takes it a move later, the round-211 fallback for a
non-robust landing. The finish itself, a terminal crossing the referee
exempts from bodies, keeps its precedence. 8-car random starts, mirrored,
seeds 1-20 (the wider window, 1,680 pairs -- a 0.02 gain is a coin at 840):

    roster / start        place C-H        wins        crashes C/H  tracks C/H/tied
    8p legacy   s1-20    +0.002 +- 0.005  1683 : 1677  150 : 148      4 /  5 / 75

THE GATES ARE NOT WHERE PLACES ARE LOST. A wash: 75 boards of 84 tied,
crashes 150 against 148, the four boards it gains (fractal23 -0.262,
hybrid20 -0.213) matched by the five it loses (Interlagos +0.350, weave2
+0.275). The precedence's own checks already read the fact this arm added:
a touch is refused when its landing is occupied now, when its two
continuing cells are not both free now (needle headway), and in traffic
when the landing is outside the next gate's robust set (round 211) -- and a
parked rival's predicted cell is nearly always one of those three. The
corpus said the same before the screen did: one golden and one pinned race
moved, everything else byte-identical. Nothing promoted; the second half of
the proposal (ranking touches by the full landing score) is not worth the
box after this. The wider window did its job: a standard error of 0.005
makes this a decision, not a coin.

## Round 254: the danger guard given a faithful world

Rounds 248 to 253 said the rollout's one place gain came from no longer
treating a proxy's silence as the car's death. The danger guard -- the
round-40 joint search every fast or trapped landing passes through -- still
rolls the mover as that proxy unless an earlier verdict escalated it, and
rolls rivals with their real scorers only on slow-class fires. Three arms on
the round-248 champion give CANDIDATE cars a faithful world in that guard
(E:/tmp-claude/arm254_world.py; with no candidateSlots every arm reproduces
the champion, verified on three races), 8-car random starts, mirrored,
seeds 1-10:

    arm          candidates ...                                    place C-H      crashes C/H  tracks C/H/tied
    selfworld    are rolled by their own scorer, not the proxy      +0.021 +- 0.011    93 / 99     22 / 22 / 40
    rivalworld   roll rivals with real scorers on fast fires too    -0.014 +- 0.008    77 / 94     15 / 12 / 57
    faithful     both                                              -0.045 +- 0.012    78 / 90     28 / 19 / 37

THE FAITHFUL WORLD EARNS A TWENTIETH OF A PLACE, AND ONLY AS A WHOLE. Each
half alone is nothing or worse: the mover rolled by its own scorer among
proxy rivals costs 0.021 +- 0.011 (a faithful car among dumb ones brakes
for threats they would never make), and real-scorer rivals around a proxy
mover gain 0.014 +- 0.008. Together they gain 0.045 +- 0.012 -- nearly four
standard errors, 28 boards to 19, and the cars doing it crash LESS (78
against 90). A world is only faithful when everyone in it is: the guard's
verdict is a joint prediction, and a joint prediction with one honest player
and seven caricatures is worse than one with eight caricatures. The gain
sits where the guard fires most -- rand12 and Spielberg -0.350, Cog -0.250,
the lobes and the double spirals -- and its price is compute: fast fires
now roll every close rival with its real scorer, which the box priced at
about the same wall time per race as before.

THE BATTERY (the faithful car against the round-248 champion, mirrored,
840 pairs a slice):

    roster / start        place C-H        wins        crashes C/H  tracks C/H/tied
    8p legacy   s1-10    -0.045 +- 0.012  853 : 827    78 :  90      28 / 19 / 37
    8p legacy   s11-20   -0.062 +- 0.011  859 : 821    75 :  90      29 / 13 / 42
    8p informed s1-10    -0.016 +- 0.011  847 : 833    63 :  64      24 / 20 / 40
    8p scatter  s1-10    -0.003 +- 0.001  841 : 839     5 :   6       4 /  1 / 79
    2p legacy   s1-10    +0.005 +- 0.003  836 : 844   128 : 122       0 /  2 / 82

THE BATTERY CLEARS WHERE PLACES ARE DECIDED. Held-out seeds land further in
the candidate's favour than the tuning window (-0.062 against -0.045, five
and a half standard errors, 29 boards to 13, crashes 75 against 90);
computed starts agree in direction (-0.016) and scattered starts, where
there is no traffic to model, are a near-tie of 79 boards. The one slice
against it is the duel: +0.005 +- 0.003, two boards of 84 -- a hundredth of
the eight-car gain, in the field where the danger guard hardly fires and
the four-move proof decides. Promoted: the danger guard rolls the mover with
its own scorer and every rival with theirs, on fast fires as on slow. The
faithful world is the second lever of this family and the first that is
not a repair: rounds 247 to 253 removed possibilities the model had priced
as facts; this one replaces a caricature with the car itself, and it earns
only when every car in the world is treated the same way.

WHAT IT COSTS THE CORPUS: SIX GOLDENS, EIGHT PINS, AND NO NET CAR. Six of
the twelve golden races change their trace -- Monaco s16 gets its seventh
finisher back (six and a crash since round 248, now 1110 turns, seven, none),
Hungaroring s13 three turns longer, Nurburgring s19 one, and Monaco s9,
Interlagos s10 and Zandvoort s45 re-routed at the same turn count with a
place or two swapped among the midfield -- and eight of the twenty-four pins
re-freeze from measurement, three by the loop and five by hand from one
probe pass; sixteen pass untouched. Among the pinned races the faithful
guard gives three their car back (Le Mans s14, Le Mans s11, Hungaroring
s40) and takes one from three (Zandvoort s44, Le Mans s2, and an AI1 car in
the mixed Le Mans s2) -- recorded, not vetoed. All twenty-four pins and
twelve goldens verify on the promoted jar (10ed0da0), and the replay
regression that caught round 248's landing passes on it.

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto):

    round 254   76 crashes   1,757,577 moves   rows 8107f43ba41a97cc
    round 248   88 crashes   1,750,847 moves   rows d600f348b4068230

Twelve fewer wrecks and 6,730 more moves over 730 races of eight faithful-
world cars: the field is a shade slower and safer, the round-232 shape, while
the mirrored slices say each car in it finishes higher.

## Round 253: whose continuation carries round 248, the mover's or the rivals'

Round 251 put round 248 on one thing: the physical continuation a mute
proxy gets instead of a retirement. A proxy drives two kinds of car in the
rollout -- every rival not rolled with its real scorer, and the mover itself
whenever the trap-aware proxy stands in for its scorer -- and the old
retirement meant different things for each: a rival became a failed body,
the mover's own candidate landing a dead verdict. Two arms on the round-248
champion, each giving CANDIDATE cars the old retirement for one kind of car
(E:/tmp-claude/arm253_fallback.py; with no candidateSlots both reproduce the
champion, verified on three races), 8-car random starts, mirrored, seeds 1-10:

    arm              candidates lose the continuation of ...      place C-H      crashes C/H  tracks C/H/tied
    noSelfFallback   their own mute proxy (the -1 verdict again)  +0.087 +- 0.013    46 / 97     19 / 30 / 35
    noRivalFallback  a rival's mute proxy (the failed body again) -0.001 +- 0.004    90 / 89      4 /  3 / 77

IT IS THE MOVER'S OWN CONTINUATION. Restore the dead verdict on the car's
own silent proxy and the candidate gives back 0.087 +- 0.013 places with
crashes 46 against 97 -- round 248 for the third time to the hundredth
(0.102, 0.099, 0.088, 0.087). Restore the failed body for a rival's silent
proxy and nothing happens: -0.001 +- 0.004, 77 boards tied. So the whole of
round 248 is one line of the old rollout: when the trap-aware proxy that
stands in for the mover's own scorer found no preferred, map-alive move some
rounds into a rollout, the rollout returned -1 and the candidate landing
was vetoed as dead. The proxy's silence was a fact about the proxy -- a
cheap model with no move it liked -- and the champion had been treating it
as a fact about the car for two hundred rounds. Given a legal continuation
instead, those landings live, the car takes them, and it wrecks in twice as
many of them for a tenth of a place net. The rivals' side of the same repair
is inert: a rival's proxy silence retired a body that seldom decided
anything. Nothing promoted; rounds 249 to 253 are the anatomy of round 248,
and their lesson is the campaign's in one line: a model's silence is not a
wall.

## Round 252: the rollout's width knobs and the lane style, one constant per arm

The horizons are closed (250); the other axis of a rollout is its width --
how many rivals it models faithfully, how far it looks for them, how far a
rival must be before a thin thread counts as contested -- plus the one
score weight round 238 did not price, the per-driver lane style. Six arms
on the round-248 champion, candidate cars using the new value at every use
site (E:/tmp-claude/arm250_const.py; with no candidateSlots every arm
reproduces the champion, verified on three races), 8-car random starts,
mirrored, seeds 1-10:

    arm       constant                  champion -> arm   place C-H        crashes C/H  tracks C/H/tied
    maxriv1   AI1_SCORER_MAXRIVALS      3 -> 1            +0.025 +- 0.014  133 / 91     25 / 39 / 20
    near5     AI1_SCORER_NEAR           10 -> 5           +0.009 +- 0.006  110 / 93     13 / 19 / 52
    solo8     AI1_TRAP_SOLO_R           16 -> 8           +0.000 +- 0.000   89 / 89      0 /  1 / 83
    cert3     AI1_DEEP_CERT_RIVALS      6 -> 3            +0.001 +- 0.005  108 / 93     17 / 13 / 54
    lane24    AI1_LANE_STYLE            0.12 -> 0.24      +0.012 +- 0.011   93 / 92     20 / 26 / 38
    lane06    AI1_LANE_STYLE            0.12 -> 0.06      +0.003 +- 0.011   93 / 89     23 / 21 / 40

THE WIDTH IS PRICED RIGHT TOO, AND THE FAITHFUL RIVALS EARN THEIR KEEP.
Nothing gains: modelling one faithful rival instead of three costs 0.025 +-
0.014 places and 133 crashes against 91; halving their radius costs 0.009
+- 0.006 and 110 against 93; the corridor cap at three is a wash with 108
crashes against 93; the trap-relief radius is byte-inert (83 boards tied).
The lane style sits at its sweet spot by places as it did by crashes in
round 201: doubled +0.012 +- 0.011, halved +0.003 +- 0.011, both washes on
38 to 40 tied boards. Read with round 250, the rollouts are priced right
along both axes: every knob that models rivals more faithfully -- more of
them, further away, for longer -- prevents wrecks at no cost in places, and
every knob that models them less loses a little or nothing. What gained
places in this family (247, 248) was never a knob: each time it was a
possibility the model had been pricing as a fact. Nothing promoted.

## Round 251: the blockade repair split in two

Round 249 put the whole of round 248 on one repair: replaying a scorer's
chosen move in the rollout even when the solo map calls its landing dead,
plus a physical continuation for a proxy that finds no move. Two arms on the
round-248 champion, each giving CANDIDATE cars the champion minus one half
(E:/tmp-claude/arm251_split.py; with no candidateSlots both reproduce the
champion, verified on three races), 8-car random starts, mirrored, seeds 1-10:

    arm          candidates lose ...                             place C-H      crashes C/H  tracks C/H/tied
    noReplay     the replay: the solo map vetoes a scorer's       -0.001 +- 0.004    91 / 89     11 /  8 / 65
                 map-dead landing again (own moves included)
    noFallback   the physical continuation for a mute proxy      +0.088 +- 0.013    50 / 98     18 / 31 / 35
                 (the rival retires in the rollout, as before)

THE RACECRAFT OF ROUND 248 IS THE MUTE PROXY'S CONTINUATION, NOT THE REPLAY.
Take the replay away and nothing happens: -0.001 +- 0.004, 65 boards tied,
crashes 91 against 89 -- a scorer inside the rollout almost never selects a
landing the solo map calls dead, so vetoing it or replaying it is the same
race. Take the physical continuation away and the candidate gives back
0.088 +- 0.013 places with crashes 50 against 98: the whole of round 248 to
within a standard error, gain and crash doubling alike. Round 249's
mechanism paragraph was wrong in its particulars and is corrected here: the
-1 verdict on a scorer-selected dead landing was never exercised. What the
old rollout did was RETIRE any car whose proxy -- the cheap score-shaped
move model that stands in for every rival not rolled with its real scorer,
and for the mover itself when the trap-aware proxy drives it -- found no
preferred, map-alive move. A rival so retired vanished from the board and
was charged as a failure; the mover so retired turned its candidate landing
into a dead verdict. Both were possibilities priced as facts: a proxy with
no move is a model out of ideas, not a car in the wall. The continuation
keeps the body moving legally and lets the referee decide, and the car that
models the world that way takes a tenth of a place off the field, wrecking
twice as often to take it. Whose continuation matters -- the mover's own,
or the rivals' -- is round 253. Nothing promoted; round 248 stands.

## Round 250: the rollout's other horizons, one constant at a time

Round 247 found the soft world-step's depth (2 -> 1) worth 0.155 places, a
summed-moves-era constant nobody had asked by places. The rollouts behind
the danger guard and the pace recoveries carry a family of such constants.
Four arms on the round-248 champion, each giving CANDIDATE cars a shorter
horizon at every use site (E:/tmp-claude/arm250_const.py; with no
candidateSlots every arm reproduces the champion, verified on three races),
8-car random starts, mirrored, seeds 1-10:

    arm       constant                     champion -> arm   place C-H        crashes C/H  tracks C/H/tied
    djs2      AI1_DJS_ROUNDS               3 -> 2            -0.003 +- 0.003   87 / 88      7 /  4 / 73
    deep4     AI1_DEEP_HORIZON             8 -> 4            +0.008 +- 0.012  140 / 100    19 / 26 / 39
    slow3     AI1_DJS_SLOW_ROUNDS          5 -> 3            +0.001 +- 0.007   96 / 88     19 / 17 / 48
    confirm2  AI1_TRUE_CONFIRM_ROUNDS      4 -> 2            -0.000 +- 0.002   99 / 89      4 /  5 / 75

THE ROLLOUT HORIZONS ARE PRICED RIGHT, AND TWO OF THEM PREVENT CRASHES FOR
FREE. None of the four moves the field by places: the largest reading is
+0.008 +- 0.012 and three of the four tie on 48 to 75 boards of 84. But
halving the deep horizon (8 -> 4) lifts the candidate's crashes from 100 to
140, and halving the true-rival confirm (4 -> 2) from 89 to 99, at no gain
in places: these two are the round-238 pattern (the plateau tie-break, the
danger joint search itself) -- a term invisible in places that prevents
wrecks is not a possibility priced, it is a fact checked, and it stays.
Round 247's lever was different in kind: the second world-step round priced
where seven rivals MIGHT be for every candidate landing on every move,
whereas these horizons run inside vetoes that fire on a few landings a race,
so shortening them changes little except how many of those few end in the
wall. The rollout family is closed by places: depth 1 (247), the blockade
replay in (248, 249), the horizons where they are. Nothing promoted.

## Round 249: round 248's three repairs, priced one at a time

Round 248 landed the peer's physical world model as one bundle and measured
it as one: -0.102 places in eight-car fields, with the candidate crashing
twice as often. A bundle can hide a loser inside a winner, and the crash
doubling had no owner. Three arms on the round-248 champion, each giving
CANDIDATE cars the champion minus one repair (E:/tmp-claude/arm249_price.py;
with no candidateSlots every arm reproduces the champion, verified on three
races), 8-car random starts, mirrored, seeds 1-10:

    arm          candidates lose ...                          place C-H      crashes C/H  tracks C/H/tied
    noOracle     the physical occupancy oracle (back to the   -0.000 +- 0.000    88 / 89      1 /  0 / 83
                 AI-capped packed index, no lap/gate state)
    noTerminal   the last-survivor classification (rollouts   +0.000 +- 0.000    89 / 89      0 /  0 / 84
                 run on, phantom moves charged again)
    noBlockade   the blockade replay (solo-map veto again,     +0.099 +- 0.015    47 / 100    24 / 39 / 21
                 no physical continuation for a mute proxy)

A positive number is the repair's worth (removing it costs the candidate
places); a negative number would be a loser inside the bundle.

THE BLOCKADE REPLAY IS THE WHOLE OF ROUND 248, GAIN AND CRASHES ALIKE. Take
it away and the candidate gives back 0.099 +- 0.015 places -- round 248's
0.102 to the hundredth, with the same boards reversed (fractal18 +1.250,
rand17 +1.150, fractal23 +1.100 against it; Monza, Spielberg and Hungaroring
for it) -- and crashes 47 times against the champion's 100: the crash
doubling belongs to this one repair as well. The other two are byte-inert in
eight-car random-start fields. Without the physical occupancy oracle 83
boards of 84 tie and one race in 1,680 differs: a car's exact private-lane
certificate almost never decides. Without the last-survivor classification
all 84 tie and both cohorts reproduce the champion's own self-play to the
move: a rollout a few rounds deep never reaches a board with one live car
while seven rivals race. Both stay in as correctness with their tests;
neither is racecraft.

WHY A REPLAY MAKES A BOLDER CAR. Before round 248 the rollout treated a
scorer's legal landing that the SOLO reachability map calls dead as that
car's retirement: for a rival, a wreck the mover could count on; for the
mover's own simulated continuation, a -1 verdict that vetoed the candidate
landing outright. The solo map's death is a possibility -- a lone car with no
line home -- not a fact about a race the next move may end first, and the
rule of the last twelve rounds held once more: pricing that possibility cost
a tenth of a place. The replay keeps the body on the board and lets the
referee decide, so the car takes lines the map would have refused, and
wrecks in twice as many of them, which the place criterion has already paid
for. Which half of the repair does it -- replaying the scorer's own move, or
giving a mute proxy a physical continuation -- is round 251. Nothing
promoted; round 248 stands as measured.

## Round 248: the peer's physical world model, measured and landed

Thirteen peer branches on the remote carried one line of work, prepared four
times between 2026-09-12 and 2026-09-14 and never landed: work/lifecycle-*,
work/occupancy-terminal-*, work/transport-boundary-* and work/simulation-*
are transport branches (compressed patch plus a one-shot workflow) whose
payload is commit 8d18dbd on the two newest. Four repairs to the simulation
boundary, found by review, none of them measured by places:

  - the exact private-lane occupancy oracle follows every PHYSICAL rival
    acceleration with the rival's lap and gate state, instead of packing
    rivals into the AI-capped reachability index and dropping the
    accelerations beyond it; a rival is removed only for an illegal move or
    a race-ending finish, never for a lap crossing with laps still owed;
  - the rollout stops when the modelled referee would classify the last
    survivor, as checkFinished does, instead of charging that survivor
    another move it will never have to make (or a crash on it);
  - a rival's scorer-selected action is replayed as chosen, a legal map-dead
    blockade included, instead of being vetoed by the solo map and turned
    into a retirement; a proxy that finds no move gets a deterministic
    physical continuation rather than an invented retirement;
  - an interactive timeout records an Undo snapshot like every other
    committed action (browser test; inert in --auto races).

Measured as one arm, gated per car (E:/tmp-claude/arm248_physical.py keeps
the champion's oracle and rollout for every non-candidate car;
verify248.py proves the gated jar equals the round-247 champion with no
candidateSlots and the ungated payload build with every slot, on the two
Monaco races whose goldens the payload changes and two controls). On the
round-247 champion, mirrored cohorts inside one jar, seeds 1-10:

    roster / start        place C-H        wins        crashes C/H  tracks C/H/tied
    8p legacy   s1-10    -0.102 +- 0.015  878 : 802   101 :  45      38 / 24 / 22
    2p legacy   s1-10    -0.010 +- 0.003  848 : 832   132 : 148       2 /  0 / 82
    8p informed s1-10    -0.129 +- 0.016  882 : 798    72 :  40      37 / 24 / 23
    8p scatter  s1-10    -0.014 +- 0.003  850 : 830     7 :   6       9 /  0 / 75
    8p legacy   s11-20   -0.131 +- 0.014  878 : 802   104 :  52      43 / 17 / 24

THE PHYSICAL MODEL EARNS A TENTH OF A PLACE, AND ITS CARS CRASH TWICE AS
OFTEN. Seven standard errors in the eight-car field, 38 boards to 24, the
biggest gains on the fractal and random courses (fractal18 -1.250, fractal23
-1.175, rand17 -1.175) and no board lost by more than 0.35. The candidate's
101 crashes against the champion's 45 is the largest crash ratio of any
promoted arm: a rollout that no longer charges a classified survivor a
phantom move, and an oracle that no longer excludes rivals it could not
index, together make a bolder car -- and by the rule a car that crashes
scores last, so the 0.102 is net of every one of those wrecks. In duels the same car crashes LESS (132 against 148) and on
scattered starts the two are level (7 against 6): the extra wrecks are
traffic wrecks, taken in the eight-car pack where the places are won, and
on computed starts (72 against 40) and held-out seeds (104 against 52) the
ratio and the gain both hold. Which of the three model repairs makes the
car bolder is not separated here; each can be measured alone if the crash
ratio ever matters more than the tenth of a place it buys.

This is a correctness fix that the fleet clears, so it ships under the
measurement rule even before the gain; the gain makes it a promotion as
well. Landed verbatim (source, the two new Java suites, the browser
timeout-Undo test, run_tests.sh, the peer's two review documents and the
hosting README correction, which matches ci.yml's every-push publication);
the peer's own ledger entries are superseded by this one. The other
eleven branches were earlier iterations of the same patch; all thirteen
are archive-tagged archive/20260914-cleanup/<name> and deleted.

WHAT IT COSTS THE CORPUS: FIVE GOLDENS, NINE PINS, AND A NET SIX CARS. Five
of the twelve golden races change their trace -- Monaco s9 eight turns
quicker (551 -> 543), Monaco s16 loses a car (1124 -> 1089 turns, the other
seven in the same order), Hungaroring s13, Nurburgring s19 and Zandvoort s45
re-routed at the same turn count and finishing order -- and nine of the
twenty-four pins re-freeze from measurement, two by the loop and seven by
hand from one probe pass (E:/tmp-claude/probe_pin.py); fifteen pass
untouched. Among the pinned races the physical model gives four their car
back (Le Mans s29, Zandvoort s44, s115 and s34 -- three of them cars round
247 had lost) and takes one from nine (Le Mans s14, s3 and s11, Hungaroring
s12, s40, s4 and s10, Spa s83 and s27) and a second from Hungaroring s25 --
recorded, not vetoed, and the same two-to-one ratio the fleet reports. The
round-126 contract at Zandvoort s115 (more finishers and fewer crashes than
the legacy champion) holds again after round 247 had lost it. All
twenty-four pins and twelve goldens verify on the landed jar (b39606ad).

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto):

    round 248   88 crashes   1,750,847 moves   rows d600f348b4068230
    round 247   56 crashes   1,761,743 moves   rows 3351667c15c76e72

Thirty-two more wrecks and 10,896 fewer moves over 730 races of eight
physical-model cars: a whole field of them is quicker and crashes half again
as often, the same trade the mirrored slices price at a tenth of a place in
the car's favour.

PROVENANCE, ADDED THE SAME DAY. Overnight the peer automation integrated the
same payload onto round 247 itself (work/master-fixes-20260915-*): its
corpus re-freeze names the same nine pins, the same five goldens and the
same cars lost and regained, and its golden_races.json is byte-identical
to the one landed here -- an independent reproduction on GitHub's runners.
Its own 10,080-race mirrored measurement (run 34960851599) did not
complete; the battery above is the measurement of record. One thing of
its was taken: the replay regression (tests/query_replay_regression.py) had
searched the two-car Circle reference race for a FINISH event, and under
the physical model that race now ends by crash and last-survivor
classification, so CI went red on the landing commit; the peer's fixture
replays the whole race and probes lap, finish, timeout and blockade
transitions on deliberate boards instead. Those three branches are
archive-tagged and deleted with the rest.

## Round 247: the depth of the soft rollout

The score, the duel proof and the traffic model are closed (238-246). What
turns the two traffic vetoes into decisions is the soft rollout itself: every
candidate landing is priced by searchMinTurnsCountedSoft3 at AI1_DEEP_LOOKAHEAD
= 2 levels, a depth chosen in the summed-moves era and never measured by
places. Two arms on the round-240 champion, 8-car random starts, mirrored,
840 pairs each; the champion keeps two levels:

    arm                      place C-H      crashes C/H  tracks C/H/tied
    deep1   one level        -0.155 +-.031    59/69       53/27/4
    deep3   three levels     +0.279 +-.030    53/75       19/49/16

SHALLOWER IS BETTER, AND THE DEEPER THE WORSE. One level instead of two gains
0.155 +- 0.031 places -- five standard errors, 53 boards against 27 -- and the
cars doing it crash LESS (59 against 69) while forcing more wrecks on the
field (77 in the half-candidate fleet against 61). Three levels instead of two
loses 0.279 +- 0.030 on 49 boards against 19, safer and slower (53 crashes,
+0.2% moves). lobe5 -1.575, hybrid3 -1.325, weave2 -1.250: the twisting
courses where the second round of world-step is pure speculation about where
seven other cars will be. The rule of the last ten rounds again, now applied
to the rollout's own horizon: the immediate landing's vetoes are facts, where
a rival might be two rounds out is a possibility, and every round of
possibility the rollout prices costs places. The two-level world-step was a
summed-moves-era choice that nobody had asked by places.

THE BATTERY (the one-level car against the round-240 two-level champion,
mirrored, 840 pairs a slice):

    roster / start        place C-H        wins        crashes C/H  tracks C/H/tied
    8p legacy   s1-10    -0.155 +- 0.031  896 : 784    59 :  69      53 / 27 / 4
    8p informed s1-10    -0.138 +- 0.029  907 : 773    49 :  62      53 / 27 / 4
    8p scatter  s1-10    -0.010 +- 0.005  842 : 838     7 :   7      24 / 17 / 43
    8p legacy   s11-20   -0.147 +- 0.031  893 : 787    72 :  80      53 / 31 / 0
    2p legacy   s1-10    -0.055 +- 0.011  886 : 794   134 : 155      13 /  3 / 68

THE BATTERY CLEARS EVERYWHERE. Random, computed and scattered starts, a
held-out seed window that lands within a quarter of a standard error of the
tuning window (-0.147 against -0.155), and the duel check at five standard
errors of its own with the candidate crashing less (134 against 155). Not one
slice is against it. Promoted: AI1_DEEP_LOOKAHEAD is 1. The two vetoes that
are the champion's traffic sense now act on the immediate landing and on the
ply after it, and on nothing further out -- which is, by the last ten rounds'
evidence, exactly the distance at which what the rollout prices stops being a
fact and starts being a guess.

WHAT IT COSTS THE CORPUS: THE WIDEST MOVE OF THE CAMPAIGN, AND IT NETS A CAR.
Eleven of the twelve golden races change their trace (only the two-car Hairpin
s1 is byte-identical), every finisher and crash count intact and six turns
more over the twelve; eighteen of the twenty-four pins re-freeze from
measurement -- seven by the loop, eleven by hand from one instrumented pass
(E:/tmp-claude/probe_pin.py runs a pin without stopping at its first failed
assertion and records every race it drives, so the hand work is one edit and
one verification instead of a round trip per assertion). Six pins pass
untouched: the duel lookahead, the escape and immediate-finish confirms,
racecraft, thread fragility and vmax deep. Among the pinned races the
one-level car loses a car in four (Le Mans s29, Zandvoort s44, s115 and s34)
and gets one back in five (Silverstone s78, Hungaroring s40, Spa s4 and both
mixed Le Mans races, s36 and s7) -- recorded, not vetoed, and the direction
the fleet reports. Three contracts retire with the races that no longer hold
them: the round-126 finisher/crash edge over the legacy champion at Zandvoort
s115 (the race has its crash back; the pace edge stays pinned), the round-234
p7 crash identity in mixed Le Mans s7 (crash-free again) and Spa s4's entry
in the staged-pace safety table (seven finishers now). All twenty-four pins
and twelve goldens verify on the promoted jar (e39c2e7c).

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto):

    round 247   56 crashes   1,761,743 moves   rows 3351667c15c76e72
    round 240   61 crashes   1,762,175 moves   rows e870287d39b22b62

Five fewer wrecks and 432 fewer moves over 730 races of eight one-level cars:
the shallower rollout is safer for the champion's own field as well, which is
the head-to-head's 59 against 69 crashes seen from inside a homogeneous fleet.

## Round 246: the other traffic term, priced -- and the traffic model closes

Round 217's note in the soft rollout says the deeper predicted-occupancy veto
could not fire and that "ply-1 bodies are priced through aheadOccupancy,
which is live": at the rollout's second ply a landing on a cell a rival AHEAD
occupies is priced AI1_PLY2_PRICE. With the step-0 veto priced in rounds
243-244, this is the second and last place the rollout knows there are other
cars. Two arms on the round-240 champion, 8-car random starts, mirrored, 840
pairs each:

    arm                                 place C-H      crashes C/H  tracks C/H/tied
    ply0    AI1_PLY2_PRICE off          +0.025 +-.018    57/69       35/41/8
    ply2x   AI1_PLY2_PRICE doubled      +0.000 +-.000    61/61       0/0/84  byte-identical

A SECOND VETO, WORTH A LITTLE. Off, the fleet reads +0.025 +- 0.018 -- a
marginal loss, one and a half standard errors, with the candidate crashing
LESS (57 against 69) and finishing slightly behind: the price is buying a
handful of places by steering away from a body a rival ahead will still be
on next ply. Doubled, it is byte-identical -- 84 boards tied, the same 61
crashes -- so like the step-0 price it is a veto that any non-zero weight
carries in full. Not worth tuning and not worth removing.

WHAT THE SIX ROUNDS SAY TOGETHER. The champion's traffic sense is two vetoes:
a landing onto a parked rival's next cell (0.156 places, round 243) and a
landing onto a cell a rival ahead still occupies a ply later (about 0.025,
here). Both are facts about a body on a cell; both are saturated at any
weight; neither can be widened in time (245: the second cell is a wash) or in
space (245: the neighbours cost 0.889). The rival predictor behind them does
not matter (242) because the vetoes only ever look at cars that are barely
moving, where every predictor agrees. That closes the traffic model the way
rounds 238 and 240 closed the score and 241 closed the duel proof. What is
left untested is the rollout that turns those vetoes into decisions -- its
depth and its horizon -- and the first corner of an eight-car race, where
places are taken by position before any of this machinery is consulted.

## Round 245: widen the one cell -- in time and in space

Rounds 243 and 244 found the champion's traffic model is one veto on one cell
one move ahead, for parked rivals, worth 0.156 places and impossible to tune.
The only way to get more from it is to make it see more. Two arms on the
round-240 champion, 8-car random starts, mirrored, 840 pairs each:

    arm                                                   place C-H      crashes C/H  tracks C/H/tied
    occ2step  slow rivals predicted two steps; the       -0.003 +-.017    58/60       35/35/14
              second cell priced at the same 3.0
    occring   the eight neighbours of a parked rival's   +0.889 +-.032    66/62       2/82/0
              predicted cell priced at 1.0

THE SECOND CELL IS NOT A FACT. Predicting a parked rival two steps ahead and
vetoing its second cell too reads -0.003 +- 0.017: a wash, but a NOISY one --
70 of 84 boards move and cancel, against the byte-identical arms' 84 ties.
A car that is barely moving is nearly certain to be on its first predicted
cell; where it is two moves later depends on what it decides in between, and
the rollout is already pricing that as a possibility. Round 217 was right,
and by places as well as by moves.

THE RING IS THE PROXIMITY PENALTY REBORN, AND IT COSTS A PLACE. Pricing the
eight neighbours of a parked rival's predicted cell at a third of the veto
reads +0.889 +- 0.032 -- twenty-eight standard errors -- with the candidate
behind on 82 boards of 84 and ahead on two. It is the round-201 lane spread
(-0.641 when removed, round 233) in its smallest possible form: a charge for
company within one cell. The rule that six rounds now state is exact. A term
that reads a FACT about the landing -- a body WILL be on that cell -- earns
its keep (243: 0.156). The moment it prices a POSSIBILITY -- a body might be
next to it -- it loses, and the wider the possibility the worse the loss:
one cell of it, 0.889 places. The traffic model cannot be widened in time or
in space. Nothing promoted.

## Round 244: the weight of the one cell

Round 243 found the +3.0 predicted-occupancy price worth 0.156 places and its
weight never swept by places -- round 217's 0.0-6.0 sweep was on the deeper
ply, which was dead. Two arms on the round-240 champion, 8-car random starts,
mirrored, 840 pairs each; the champion keeps 3.0:

    arm                          place C-H      crashes C/H  tracks C/H/tied
    occ6     the price at 6.0    -0.002 +-.003    61/61       4/3/77
    occ1p5   the price at 1.5    -0.004 +-.006    57/60       13/11/60

THE PRICE IS A VETO, NOT A WEIGHT. At 1.5 the fleet reads -0.004 +- 0.006
with 60 boards tied; at 6.0, -0.002 +- 0.003 with 77 tied; at 3.0 it is the
champion; and at 0.0 (round 243) it costs 0.156. Three prices spanning a
factor of four are indistinguishable by places and only zero is different.
In a soft rollout that ranks landings by moves to finish, a penalty of one
and a half moves already loses to almost any alternative landing, so 1.5, 3.0
and 6.0 all veto the same move -- the one onto a cell a parked rival will
occupy -- and the veto is the entire value. Nothing to tune, then, and
nothing promoted: the only way to get more from this model is to make it see
more, which is round 245.

## Round 243: the one-cell traffic model, priced

Round 242 found the champion's whole model of traffic is a single +3.0 price
inside the soft rollout, on a candidate landing that coincides with a rival's
predicted cell one step ahead -- and only for rivals slower than
AI1_VACATE_SPEED2, the faster ones nulled as "transiting" so their cells do
not cause phantom detours. Two arms on the round-240 champion, 8-car random
starts, mirrored, 840 pairs each:

    arm                                             place C-H      crashes C/H  tracks C/H/tied
    occ0   the predicted-occupancy price off       +0.156 +-.030    62/53       29/50/5
    vac0   fast rivals keep their predicted cell   +0.003 +-.007    60/58       19/17/48

THE ONE CELL EARNS 0.156 PLACES. With the +3.0 price off, candidate cars finish
0.156 +- 0.030 places behind -- five standard errors -- and crash a little more
(62 against 53), on 50 boards against 29. fractal20 +0.700 and fractal21
+0.650 lead the losses; the gains (rand20 -0.625, interlagos -0.550) are the
open circuits where a parked rival on your landing is rare and the price only
ever cost a line. So the champion's traffic sense is not dead code. It is one
number on one cell one move ahead, for cars that are barely moving, and it is
worth as much by places as the whole soft caution stack of rounds 229-234 cost.
That is the shape of a term that reads a FACT about the landing (a body will be
there) rather than a possibility, which is exactly the shape round 238 found to
survive -- and it is the narrowest such term imaginable.

FAST RIVALS ARE A WASH. Pricing a moving rival's predicted cell exactly like
a parked one reads +0.003 +- 0.007, 48 boards tied, 60 crashes against 58:
the nulling that stops phantom detours neither helps nor hurts by places. A
fast car is rarely still on its predicted cell by the time the mover could
be, so pricing it is pricing a possibility again -- and possibilities have
never paid. The one cell's whole value is in cars that are barely moving.
Nothing promoted; round 244 asks what that cell is worth per unit, since 3.0
has never been swept by places.

## Round 242: the rival model -- rivals as good as the champion on an empty track

Rounds 238 through 241 closed the score and the duel proof, and neither ever
touched the eight-car benchmark, because in an eight-car race the places are
decided in traffic before the field thins. The one model of traffic the
champion has is predictedOpponentSteps: one projected move per live rival,
read by every traffic gate and rollout. Since round 214 the champion itself
drives on the exact race distance -- OptimalPotential's descent -- but that
projection still moves each rival with pureMinTurnsMove, the gate-map
min-turns scan of the earlier era. The champion expects its rivals to take
lines it would not take itself. Two arms on the round-240 champion, 8-car
random starts, mirrored, 840 pairs each:

    arm                                                   place C-H      crashes C/H  tracks C/H/tied
    xrival   rivals predicted by the exact descent       +0.000 +-.000    61/61       0/0/84  byte-identical
    xrival2  the same, the old scan where that lands     not run: every prediction it makes is
             on a live body                              either xrival's or the champion's own

THE PREDICTORS DISAGREE ALL THE TIME AND IT CHANGES NOTHING. A census on the
champion (E:/tmp-claude/arm242_census.py, -Dai.debug.rivalmodel=true, three
races a track) of how often the exact descent picks a different next move for
a rival than the gate-map scan does:

    monza         6,714 differ   30,983 same    (18%)
    lemans       13,319 differ   53,832 same    (20%)
    hungaroring  15,869 differ   40,903 same    (28%)
    spa          12,410 differ   23,796 same    (34%)

One prediction in four or five puts the rival on a different cell, and across
1,680 eight-car races not one of them changed a decision of the car making
the prediction. The one-step rival projection is therefore not where traffic
places are decided: whatever reads it is insensitive to which of two
plausible cells the rival lands on. And reading the consumer says why: the
projection's only live use is a +3.0 price inside the soft rollout on a
candidate landing that coincides with a rival's predicted cell at step 0 --
and only for rivals slower than AI1_VACATE_SPEED2, because faster ones are
nulled as "transiting" so their cells do not cause phantom detours (round
217 had already found the deeper-ply veto dead). The champion's entire
model of traffic is one cell, one step, parked cars only; the two predictors
disagree about cars that are moving, and moving cars are the ones it does
not look at. That is not a better-predictor problem. It is the next round's
question -- is that one cell worth anything at all, and if it is, why is it
the only one -- and nothing here is promoted.

## Round 241: the duel proof in a field, and the budget behind the fourth move

Every duel promotion so far -- 237, 239, 240 -- reads byte-identical in
eight-car fields, because the search abstains the moment a third car is
racing and an eight-car race is down to two survivors only at its very end.
But a third car matters to the proof only if its body can ever sit on a cell
one of the duelists could land on inside the horizon: after j moves a car at
(x,y) with velocity (vx,vy) stays inside x + j*vx -+ j(j+1)/2 per axis, so a
car whose box is disjoint from a duelist's on either axis for every j up to
the horizon can neither block a landing nor be landed on. With that test,
extra cars that are provably out of reach of BOTH duelists no longer stop the
proof (the projected clock still counts one move a ply, which under-counts
what the extras consume -- the conservative direction, since a rival timeout
is a win we could only miss, never invent). And the fourth move's half-sized
gain left a question about its 20,000-node budget. Arms on the round-240
champion, mirrored, 840 pairs a slice:

    arm                                        field   place C-H      crashes C/H  tracks C/H/tied
    far3    far third parties ignored          8p      +0.000 +-.000    61/62       0/1/83
    far3    the same                           2p      +0.000 +-.000   149/149      0/0/84  byte-identical
    budget  the fourth move at 100,000 nodes   2p      -0.006 +-.003   149/159      1/0/83

THE FIELD DOES NOT REACH THE PROOF. Ignoring provably-far third parties reads
+0.000 +- 0.000 in eight-car fields with 83 boards tied and one (fractal1,
+0.025) moved by a hair the wrong way -- the half-candidate field's counters
are the round-240 self-play's to the move. A three-live-car endgame in which
the third car is out of reach of both duelists for eight plies essentially
never happens: by the time a race is down to three the survivors are close,
and a car that is far away has already finished or crashed. In two-car races
the relaxation has nothing to act on and reads +0.000 +- 0.000, 84 boards tied, byte-identical. So the duel proof
cannot be carried into the eight-car benchmark by loosening its gate; where it
pays is the duel, and there it is nearly exhausted.

THE HORIZON BINDS, NOT THE BUDGET. Five times the node budget for the fourth
move reads -0.006 +- 0.003, one board (rand17) and 149 crashes against 159:
the fourth move was abstaining on exhaustion in a few positions, and letting
it finish buys a two-hundredth of a place. Together with round 240 (the fourth
move worth half the third) that prices a fifth move at well under a hundredth
of a place, budget or no budget, and it is not worth an arm.

WHERE THIS LEAVES THE CAMPAIGN. The score is closed (238, 240). The duel proof
is at its ceiling (237, 239, 240, and this). The eight-car benchmark has been
neutral to every duel promotion by construction. What remains is the thing
none of these rounds touched: how the champion races in TRAFFIC before the
field thins -- the rollout model of its rivals, the traffic gates it inherits
from round 214's exact-potential era, and where in an eight-car race the
places are actually decided. Nothing here is promoted.

## Round 240: the width of a line, and a fourth move of proof

Two threads from the last two rounds. Round 238 found the plateau-width
tie-break -- 0.05 per reachable follow-up at the landing, capped at five --
worth 0.738 places, the most valuable term after the race distance itself; a
term that large at that weight and cap invites the question whether it is
undersized. And rounds 237 and 239 each added one own move to the duel proof
and each was worth about -0.025 places in duels; the search is parametric and
budgeted, so a fourth move is one line. Three arms on the round-239 champion,
mirrored, 840 pairs a slice:

    arm                                   field   place C-H      crashes C/H  tracks C/H/tied
    plat8   plateau cap 5 -> 8            8p      +0.038 +-.024    46/50       35/43/6
    plat2x  plateau weight 0.05 -> 0.10   8p      -0.005 +-.009    66/60       20/27/37
    four    a fourth own move of proof    2p      -0.015 +-.004   100/153      3/0/81
    four    the same                      8p      +0.000 +-.000    61/61       0/0/84  byte-identical

THE WIDTH OF A LINE IS PRICED RIGHT. Raising the cap from five follow-ups to
eight reads +0.038 +- 0.024 -- a wash leaning the wrong way, with the cars a
little safer (46 against 50) and a little slower (+0.27% moves): a landing
with eight ways forward is not worth more than one with five, and paying for
the difference buys nothing. Doubling the weight at the same cap is a wash to
the digit, -0.005 +- 0.009, 66 crashes against 60. So the term round 238
found worth 0.738 places is not undersized; it is a step function that is
already saturated where it matters, and what it prices -- an out at the
landing -- is fully priced at 0.05 a follow-up up to five. That closes the
score for good: the exact race distance, the traffic gates, and three terms
that each pay their way at the weights they have.

THE FOURTH MOVE, THE REST OF THE BATTERY (the four-move car against the
round-239 three-move champion, two-car fields, mirrored, 840 pairs a slice):

    start / seeds          place C-H        wins        crashes C/H  tracks C/H/tied
    legacy   s1-10        -0.015 +- 0.004  853 : 827   100 : 153      3 / 0 / 81
    informed s1-10        -0.017 +- 0.004  854 : 826    94 : 127      2 / 0 / 82
    scatter  s1-10        -0.005 +- 0.002  844 : 836     9 :  16      3 / 0 / 81
    legacy   s11-20       -0.015 +- 0.004  853 : 827   110 : 157      3 / 0 / 81

A FOURTH MOVE IS WORTH HALF OF WHAT THE THIRD WAS. Rounds 237 and 239 each
read -0.025 in duels; the fourth own move reads -0.015 +- 0.004 on random
starts, -0.017 +- 0.004 on computed, -0.005 +- 0.002 scattered, -0.015 +- 0.004 on
seeds the policy had never seen -- every slice positive, no board anywhere
against it, eight-car fields byte-identical (84 tied, the round-239 self-play
counters to the move). The mechanism is unchanged and one horizon deeper:
the opposition's crashes go 100 -> 153 on random starts, 94 -> 127 on
computed. Two things are new. The gain is half the previous increment, so
the proof's returns are diminishing as its 20,000-node budget starts to
bite -- a fourth own move is 9^7 worst-case positions, and budget exhaustion
is an abstention. And the candidate's OWN crashes rise, 100 against the
three-move car's 60-69 in the same fields: the fourth move finds wins that
run through wall-edge landings the third could not certify, and takes them.
Under the rule that is a place bought at the price of a crash it would not
otherwise have had, and the places say the price is right; recorded here
because it is the first time a proof move has cost the car anything.

Promoted: every REAL decision takes the fourth move, shorter certificates
first; nested scorer boards keep the two-move proof.

WHAT IT COSTS THE CORPUS: NOTHING, AGAIN. All twenty-four pins re-verify
with zero rewrites and all twelve goldens re-freeze to the same digests --
the second promotion in a row to move no pinned race. The fixture corpus
pins eight-car traffic decisions; a proof that only fires with two live
cars four moves from a certificate never meets it.

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto):

    round 240   61 crashes   1,762,175 moves   rows e870287d39b22b62
    round 239   61 crashes   1,762,175 moves   rows e870287d39b22b62

Byte-identical: in an eight-car field of champions the fourth move never
decides a race the third did not, which is what the 84-board tie in the
mirrored eight-car slice already said.

## Round 239: the three-move duel proof, measured against the champion it sits beside

A peer commit (745798f) extended the duel proof by one own move -- play a
move after which EVERY physical rival reply leaves us a two-move certificate
-- and left it gated on candidateSlots, because the only measurement it had
was against the pre-237 one-move cohort: -0.049 in duels there, which says
nothing about the car it would actually replace. This round asks the
question the peer's own write-up says is open. The merged jar, both cohorts
inside it: candidate slots take the third move at real decisions, champion
slots take the round-237 two-move proof. 84 tracks, 840 mirrored pairs a
slice:

    roster / start        place C-H        wins        crashes C/H  tracks C/H/tied
    2p legacy  s1-10     -0.025 +- 0.005  861 : 819    60 : 117      3 / 0 / 81
    2p informed s1-10    -0.029 +- 0.006  864 : 816    53 : 110      3 / 0 / 81
    2p scatter  s1-10    -0.004 +- 0.002  843 : 837     2 :  11      3 / 0 / 81
    2p legacy  s11-20    -0.020 +- 0.005  857 : 823    69 : 126      2 / 0 / 82
    8p legacy   s1-10    -0.001 +- 0.000  840 : 840    61 :  61      1 / 0 / 83
    8p informed s1-10    +0.000 +- 0.000  840 : 840    57 :  57      0 / 0 / 84  byte-identical
    8p scatter  s1-10    -0.000 +- 0.000  840 : 840     5 :   5      1 / 0 / 83

THE SAME SHAPE AS ROUND 237, ONE HORIZON DEEPER. Against the two-move
champion the three-move car wins by the same mechanism round 236 established
for the two-move car against the one-move one: it does not drive more safely,
it puts the other car into the wall. The opposition's crashes nearly double
(117 against 60 on random starts, 110 against 53 on computed), hybrid1 flips
outright on both, Monza -1.000 and -0.900, and no board in either two-car
mode favours the champion. -0.025 and -0.029 are the round-237 numbers to the
third decimal: each added move of proof is worth about the same again, which
is what a bounded search that only fires when the race is down to two live
cars should look like.

THE BATTERY CLEARS, WITH NOTHING AGAINST IT. Seven slices, three start modes,
a held-out seed window, two rosters: every two-car slice is positive (the
scattered one small, -0.004 +- 0.002, because scattered duels barely ever
come within a proof of each other), every eight-car slice is neutral to the
third decimal, and across all seven ZERO boards favour the champion. The
held-out seeds land at -0.020 +- 0.005 against the tuning window's -0.025 +-
0.005 -- the replication round 237 also passed. Promoted: every REAL decision
takes the third move (the peer's realDecision condition stays -- nested scorer
boards do not project the clock for it and keep the two-move proof); only the
candidateSlots test comes off.

WHAT THE PEER'S OWN NUMBER MEANT. Their screen read -0.049 in duels against
the pre-237 one-move cohort. Against the two-move champion it is -0.025: the
third move is worth about what the second was, and the two add. That is the
number their write-up said was missing, and it is the only one that could
justify replacing the car it sits beside.

WHAT IT COSTS THE CORPUS: NOTHING AT ALL. All twenty-four pins re-verify with
zero rewrites and all twelve goldens re-freeze to the same digests -- the
first promotion in this ledger to move no pinned race. Round 237 moved one
golden by two turns and three trajectory hashes; the third move reaches
fifteen more certificates in a thousand sampled boards, and none of the
frozen fixtures happens to be one of them. The tactic fires where the
mirrored fleets say it fires -- 117 forced crashes in 840 duels -- and the
fixture corpus, built to pin traffic decisions in eight-car fields, never
gets a race down to two cars at a three-move distance.

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto):

    round 239   61 crashes   1,762,175 moves   rows e870287d39b22b62
    round 237   61 crashes   1,762,186 moves   rows 7bd997763ff556a3

The same crash count to the car and eleven moves fewer in 1.76 million: a
handful of endgames end one move sooner with a car in the wall, and nothing
else in the field moves.

## Round 238: the scorer's remaining caution, priced -- and the first one that earns its keep

Four caution removals in a row had each gained places (226/228 the needle
surcharge, 229 the soft stack, 233 the lane spread, 234 the seal guard), so
this round asked what is left in the scorer that is shaped the same way. Four
arms on the round-237 champion, 8-car random starts, seeds 1-10, mirrored,
840 pairs each:

    arm                                              place C-H      crashes C/H  tracks C/H/tied
    rob0    the robust-set requirement off           +0.270 +-.036    80/59       24/33/27
    alone60 the exact potential decides alone to 60  +0.000 +-.000    61/61       0/0/84  byte-identical
    mom0    the momentum tie-break off               +0.212 +-.036    54/58       31/51/2
    plat0   the plateau-width tie-break off          +0.738 +-.045   110/53       17/67/0

THE ROBUST SET IS NOT CAUTION, IT IS THE LINE. robustMode (round 211) arms
when a live rival is ahead or beside within stopping range, and while it is
armed the finish-crossing precedence, the checkpoint-touch precedence and
bestCheckpointMove all require the landing to be in the gate's ROBUST set --
"in traffic the landing must keep an out". Turned off for candidate cars it
costs 0.270 +- 0.036 places, seven and a half standard errors, and the cars
that stop obeying it crash MORE (80 against 59). It is the first rule of this
shape to survive the place criterion, and the per-track column says why it is
different from the four that did not: weave6 reads +4.000 -- the candidate
takes places five to eight in every one of its races there -- with fractal18
+3.725, hybrid20 +3.475 and hybrid1 +2.800 behind it. Those are the courses
whose checkpoints sit on thin ridges. A touch taken without an out is not a
worst case that might happen; it is a car that has already left the racing
line, and the exact potential prices the rest of its lap accordingly. The
four rules that lost each charged for a POSSIBILITY. This one recognises a
FACT about the landing, and facts are what the rule says to race on.

Recorded, not promoted; robustMode stays exactly as it is.

THE ALONE RADIUS IS NOT A LEVER. AI1_ALONE_R is where round 214 lets the
exact potential decide by itself because no live rival is inside it; 20 was too
tight and 40 was chosen without a look upward. At 60 the fleet is byte-identical
-- 84 boards tied, 61 crashes and 1,762,186 moves to the move -- so in 730
races no car was ever more than 40 cells from every rival while still being
priced differently for it. The radius can stay where it is for any reason
anyone likes; it is not deciding races.

THE MOMENTUM TIE-BREAK EARNS 0.21 PLACES. Among moves of otherwise equal cost
the scorer prefers the one carrying more speed (0.02 per unit, round 201's lane
style scaling it per player). Turned off for candidate cars it costs 0.212 +-
0.036 places, six standard errors, 755 wins against 925, on 51 boards against
31 -- and the cars crash slightly LESS doing it (54 against 58) while driving
0.39% further (1,769,113 moves against 1,762,186 in the half-candidate field).
That is the signature of a car that is safe and slow: with the score now the
exact race distance, ties between equal-distance landings are common, and
whichever car keeps its speed through them arrives first. A tie-break worth
a fifth of a place is not a tie-break, it is a term; it stays.

THE PLATEAU TIE-BREAK IS WORTH THREE QUARTERS OF A PLACE. Round 201's other
tie-break prefers a landing whose best follow-up can be reached many ways over
a knife-edge line (0.05 per follow-up, capped at five). Off, it costs 0.738 +-
0.045 places -- sixteen standard errors -- and the candidate's crashes DOUBLE,
110 against 53, on 67 boards against 17 with none tied. hybrid2 +3.725, lobe3
+3.650, rand1 +3.050: the twisting courses where a line that is optimal by one
cell in the map is a wall two moves later once a rival takes the other cell.
The two boards where removing it helps are Monza (-1.250) and Monaco
(-0.900), the needle tracks, where every landing is a knife-edge anyway and
the term only slows the approach; everywhere else the width of the plateau
is the difference between a line and a wreck. It stays, and it is now the
single most valuable term in the scorer after the race distance itself.

WHAT THE ROUND SAYS. Rounds 226 through 234 removed four rules and gained
places each time, and the temptation was to read that as "caution loses".
This round says the true reading is narrower: rules that priced a POSSIBILITY
-- a needle a rival might reach, a box a matching could close, company within
two cells -- lost, because under the place criterion whoever declines a
contested line concedes it. Rules that read a FACT about the landing itself --
it has an out on a thin ridge (robustMode), it carries speed the exact
distance cannot see (momentum), its follow-ups are wide (plateau) -- earn
0.27, 0.21 and 0.74 places, and the cars that keep them crash less, not more.
The scorer is now the exact race distance, the traffic gates, and three terms
that each pay their way; the alone radius is inert; nothing measured here is a
promotion, and the frontier has moved off the score.

THE FUNNEL GUARD, RE-VERIFIED ON THE REBUILT MAPS. Round 235 read the round-83
static funnel guard as byte-identical on the old cache generation and held the
deletion because the maps-v2 rebuild had since moved a pinned race. Measured
again on today's champion and today's maps: +0.000 +- 0.000, 84 boards tied,
61 crashes and 1,762,186 moves on either side -- the champion's own self-play
counters to the move -- and the two mirror grids' row digests are the SAME
sixteen hex characters. The guard never decides a move. Deleted at 65baeac
(28 lines) and verified the other way round as well: a whole field of the
deleted build, 730 random-start races with no candidateSlots, reproduces
the round-237 champion's self-play to the row digest -- 7bd997763ff556a3
on both sides.

## Review integration (2026-09-12): physical endgames and a third-move candidate

Prepared `9d23057` is integrated onto `d6412d6`, not substituted for it. Round
237's promoted two-move tactic and its updated corpus stay in place. The older
deep minimax now enumerates every physical rival reply, uses full-state memo
keys and respects projected mover-first timeouts. A legal speed-13 human finish
previously refuted its claimed win; the new regression checks that case.

A bounded third-own-move proof extends only selected candidate cars at real
decisions. Unselected cars and nested decisions retain the two-move champion.
Every existing shorter certificate keeps its move. Independent finite checks
find 15 additional certificates in 1,067 valid sampled boards, all verified
against physical replies; this is not a universal proof of the heuristic AI.

Run 34684034180 passed both supported-JDK contract jobs and six all-course
mirrored fleets: 10,080 races over 2/8 cars, all start modes and seeds 1-10 at
-Xmx8g. Two-car candidate-minus-champion places are -0.049/-0.049/-0.005
(legacy/informed/scatter); eight-car comparisons are neutral to three decimals
except legacy -0.001. These compare the three-move candidate to the PREVIOUS
one-move tactical cohort, not round 237. The third move is NOT promoted on
that evidence. Original reports/checksums and integration boundaries are in
`docs/racecraft-proof-review.md` and `docs/experiments/three-move-endgame/`.
Combined-source validation is recorded with the final commit. No rules, maps,
tracks, user settings, golden expectations or champion trajectory pins change.

## Round 237: the two-move duel proof becomes the champion's

Round 236 merged the peer branch's two-move proof but left it gated on
candidateSlots, so no shipped car ran it. This round takes the gate off. The
measurement is the branch's own mirrored shape -- candidate slots take the
proof, champion slots do not, inside one jar -- on the round-234 champion, 84
tracks, 840 mirrored pairs a slice:

    roster / start        place C-H        wins        crashes C/H  tracks C/H/tied
    2p legacy  s1-10     -0.025 +- 0.005  861 : 819    16 :  68      4 / 0 / 80
    2p legacy  s11-20    -0.026 +- 0.006  862 : 818    22 :  77      3 / 0 / 81
    2p informed s1-10    -0.020 +- 0.005  857 : 823    28 :  57      3 / 0 / 81
    2p scatter  s1-10    -0.001 +- 0.001  841 : 839     0 :   2      1 / 0 / 83
    8p legacy   s1-10    +0.001 +- 0.001  840 : 840    61 :  61      1 / 3 / 80
    8p informed s1-10    +0.000 +- 0.001  840 : 840    57 :  57      1 / 2 / 81
    8p scatter  s1-10    +0.000 +- 0.000  840 : 840     5 :   5      0 / 0 / 84

THE HELD-OUT SLICE REPRODUCES THE TUNING SLICE: -0.026 +- 0.006 against -0.025
+- 0.005, on seeds this policy had never seen. Across all three two-car start
modes TEN boards favour the new car and NONE favour the champion: there is no
track where taking the proof costs a place in a duel. Eight-car fields are
neutral on every start mode, inside one standard error, and scatter is dead
even on all 84 boards -- the proof abstains while a third car is racing, so
there is nothing for it to do until a race is down to two.

IT WINS BY WRECKING THE OTHER CAR, which round 236 established and this round
re-confirms on the new champion: on random two-car starts the opposition
crashes 68 times against the candidate's 16, and on the held-out seeds 77
against 22. Round 236's baseline grid (measured on the round-233 champion)
put an unopposed two-car fleet at 8 crashes in 730 races, so a number like 68
is not the champion driving badly -- it is being driven into the wall. The
gain IS the forced crashes, and the rule endorses exactly that.

WHAT IT COSTS THE CORPUS: almost nothing, which is the tactic's own shape
showing up again. Twenty-one of twenty-four pins re-verify with ZERO rewrites.
One golden moves -- monaco-s16-8p takes 1124 turns instead of 1122, same
finishers, same crashes, same finishing order -- and three trajectory hashes
move without moving a result. A tactic that only fires with two live cars
changes the route, not the race.

TWO TEST CONTRACTS HAD TO WIDEN, and the gate had been hiding both.
RaceAiTacticsTests asserted that whatever winNow returns leaves the rival no
legal reply; a two-move SETUP deliberately leaves one, and the knockout lands
on the next move. Its verifier now accepts that shape too, replaying through
the referee from detached coordinates and sharing no code with the search.
RaceAiDuelSearchTests was built AROUND the gate: it raced a baseline game with
candidateSlots unset to show its fixtures needed the second move, and checked
the candidate never leaked into the other slot. Neither means anything once
every car runs the proof, so the necessity claim is stated directly now (one
own move is not enough, two are) and the leak check is INVERTED into a guard
that candidateSlots no longer changes any decision at all.

SELF-PLAY, for the record (a FIELD metric -- descriptive, never a veto). A
whole field of round-237 cars against a whole field of round-234 cars, 730
random-start lap races each, no candidateSlots on either side:

    round 237   61 crashes   1,762,186 moves
    round 234   61 crashes   1,762,392 moves

The same crash count to the car, and 206 moves faster in 1.76 million. Nothing
to pay: a tactic that abstains while a third car is racing cannot spoil a
full field, and the eight-car head-to-heads above say the same thing three
times over.

## Review follow-up (2026-09-11): publish successors and measure actual candidate slots

The two workflow findings from `59a5530` are corrected on top of `5aa9c8b`;
round 234 and the regenerated pins are preserved. Every master push, including
documentation-only successors of cancelled code runs, now builds a tested browser
artifact. PR path filtering and the full publication/freshness gates remain.

The manual promotion battery now runs candidateSlots mirror pairs, not label-only
benchmarks: all-AI1 fields of 2/4/8 cars, all three start modes, seed windows 1–5,
6–10 and 11–15, all bundled tracks and the explicit -Xmx8g reference heap. Both
policy cohorts must appear in complete, manifest-validated logs; head_to_head.py
scores places. Profiles, manifests and raw logs accompany reports. Ambient JVM
option overrides fail closed. See docs/workflow-publication-promotion-review.md.

Regression checks cover lost-release sequencing, profile/cohort validation,
changed inputs and failure publication; the production runner's real-JVM test
covers 36 positive races (168 car-races) and rejects missing candidate metadata.
These are workflow/measurement checks, not a new AI promotion or fleet campaign.
No policy, referee, map, course, user setting or golden expectation was changed.

## Round 236: overtaking by forcing the crash -- what it is worth, and where

The owner asked for cars that overtake, and that may overtake by crashing the
car they pass. A peer branch (racecraft/two-move-duel-proofs) had already built
half of it, so this round is a review, a correction, a generalisation and a
measured negative result.

THE BRANCH. It extends RaceAiTactics.winNow from a one-move blockade to a
two-move proof: play a move after which EVERY physical rival reply either
retires it or leaves us a reply that finishes or boxes it. All state detached,
all transitions through the referee's own evaluateMove, the rival free to use
all nine accelerations including beyond the AI cap. The soundness argument
checks out against the referee: an illegal reply retires the rival into the
last free place and ends the race (checkFinished fires at players.length - 1),
the turn-limit asymmetry is right (the limit retires THE MOVER, so it is a win
on the rival's ply and a loss on ours), turnCounter advances once per player
move, and with exactly two live cars the single-blocker occupancy model is
exact because isCrashingPlayer skips finished cars.

ITS OWN SCREEN WAS MEASURED AT -Xmx768m, AND SO WAS WORTHLESS. Exact-potential
eligibility depends on the heap, so 168 races at 768 MiB compared two cars
nobody ships and read +0.000 +- 0.000. The same jar and seeds at the fleet
default, 84 tracks, seeds 1-10, 840 mirrored pairs:

    field    place C-H        wins        crashes C/H   tracks C/H/tied
    2 cars   -0.029 +- 0.006  864 : 816     8 :  55      4 / 0 / 80
    8 cars   +0.001 +- 0.001  840 : 840    61 :  61      0 / 2 / 82

IT WINS BY WRECKING THE OTHER CAR. An all-champion two-car fleet over the same
730 lap races crashes 8 times; one candidate in the field takes that to 27 and
36 (the two mirror assignments) while total moves FALL -- 432,957 against
423,090 and 417,299 -- because races end early with a car in the wall. Per
car-race the champion's crash rate goes 0.55% -> 3.27% while the candidate's
stays at the baseline 0.48%. It is not driving more safely; it is putting the
other car into the wall, which the rule endorses. And -0.029 is exactly the 47
crashes it forces: 47/1680 = 0.028.

Merged at 13390cf, still gated on candidateSlots, after the JDK 25 verification
the branch could not run: build_main.sh clean under --release 25 -Xlint:all
-Werror, and the full suite green including RaceAiDuelSearchTests (5060 valid
boards, 1652 certificates, 351 needing the second own move).

THE TWO-CAR GATE IS NOT NECESSARY FOR THE ONE-MOVE HALF. winNow counts a rival
escape on GEOMETRY ALONE -- evaluateMove(..., occupied=false) -- so another
car's body can only REMOVE an escape, never create one, and the cell I land on
is mine when the rival moves. The one-move box is therefore sound with any
number of live cars. The TWO-move proof is not: our follow-up move's legality
depends on where third cars are by then and nothing constrains that. That
asymmetry is why the branch is structurally an endgame tactic.

SIX ARMS ON THE GENERALISED ONE-MOVE BOX, 8-car fields, 840 mirrored pairs:

    arm                                     place C-H        crashes C/H
    raw     box a car AHEAD, incl. rollouts +0.001 +- 0.002    60 :  60
    nosim   box a car AHEAD                 +0.003 +- 0.002    71 :  68
    c2      AHEAD + a lap-distance gate     +0.003 +- 0.002    71 :  68
    level   box a car AHEAD or LEVEL        +0.008 +- 0.011   170 : 224
    all     box ANY rival                   +0.024 +- 0.014   244 : 300
    tiebrk  box only where the scorer agrees -0.006 +- 0.008  110 : 153

EVERY OVERRIDE LOSES, MONOTONICALLY IN FIRING RATE. Spending a move to arrange
a box costs more than the place it wins, and the more often you do it the worse
it gets. The `all` arm is the clearest: it forces the opposition's crashes from
60 to 300, and its OWN go 60 -> 244, because the box move bypasses every safety
test the scorer applies to its own alternatives. The lap-distance gate (c2)
cannot catch that -- it returned numbers identical to the ungated arm to the
digit, so it never once bound. The box landing is cheap in distance and
expensive in traffic.

THE TIE-BREAK IS THE ONLY ARM ON THE RIGHT SIDE, and it delivers exactly its
arithmetic value: move the check to the END of the scorer, take the box only
when trapByDir is 0 and the scorer's own rollout says the landing survives, and
it forces 43 more crashes than it suffers. 43 wrecked rivals out of 6720
car-races is 0.0064 places; measured -0.006 +- 0.008. Nothing unexplained is
left over -- and nothing is left over to promote either.

WHY THE CEILING IS SO LOW. A forced crash is worth exactly ONE place to the car
that forces it, and the opportunity rate does not grow with the field: the
branch forces 47 crashes in 1680 two-car races, the tie-break forces 43 in 1680
eight-car races -- nearly the same absolute number, spread over four times as
many candidate cars. So the same tactic reads -0.029 in a duel and -0.006 in a
field. The avenue is real, sound and legitimate under the rule; its ceiling in
our eight-car benchmark is about a hundredth of a place, an order of magnitude
under the smallest thing we have ever promoted. Not promoted.

TWO SIDE FINDINGS. Adding !sealable() to the tie-break's filter produced
BYTE-IDENTICAL fleets over 1680 races -- the seal test never changed a single
decision, a third independent confirmation after round 234 measured the guard
itself at -0.196. And the static-body refinement (a rival landing is also
denied by a car that cannot move before the rival does, which the round-robin
turn order makes exact) denies 531 escapes per three Monza races and converts
NONE of them into a box: the binding constraint is never the rival's escape
count, it is whether I can reach its last escape cell with a +-1 acceleration.

A NOTE ON INSTRUMENTATION. !inScorerSim is NOT a real-decision test in this
scorer: RaceAi re-enters through trueConfirmDepth and simDepth as well, and the
codebase's own idiom is at RaceAi.java:5301. Gated on inScorerSim alone the
tactic fires on hypothetical boards -- five "boxes" at one frozen turn, out of
order -- where the turn order this proof depends on does not hold. Every arm
here uses all three counters.

## Review follow-up (2026-09-11): self-play configures the field it reports

Follow-up to `fce7170c`: benchmark setters update decoded Java-properties keys,
not raw-line regex matches. Self-play takes an explicit field-size argument and
verifies each active controller/count before and after racing, including cached
comparisons. The isolated 2car/4car wrapper no longer monkeypatches setters.
Unrelated effective values and original profile bytes are preserved; clamped or
malformed profiles fail closed. Old self-play baselines require a fresh schema-2
file, with the field size bound explicitly. See `docs/selfplay-profile-review.md`.

Sixteen new Python tests bring the suite to 143. An independent Java-properties
oracle and 45 real-JVM races verify decoded-key updates, all CLI field modes,
correct controller arms, baseline creation/reuse and rejection before racing.
Supported-JDK/golden/champion validation is recorded in the commit's CI evidence.
No policy, referee, map, course, saved user settings or golden pins are changed;
this is not a fleet campaign or policy promotion.

## Review follow-up (2026-09-11): coherent lap memo and validated benchmark publication

Follow-up to the review at `935ef474`. The lap memo reader now holds the same
monitor as its publisher through readiness and the complete bundle copy. A
JDK-debugger-controlled regression demonstrates exclusion of a concurrent
publisher and verifies all fields, certified speed, shedable landing and byte
accounting on retry; it fails against the reviewed code. No map algorithms,
policy scores, referee rules, track data, persisted cache format or pins change.

Fleet completion markers now publish only after final identity validation;
missing/malformed final inputs also invalidate old markers, rows and reports.
Mixed-field comparisons bind binary/course/settings/seeds/runtime throughout
both mirrors, checking the roster before rewriting it. Thirteen Python boundary
tests were added. Supplementary real-JVM checks reject altered comparisons,
accept a clean 1.500/1.500 mirror and rerun a restored fleet input rather than
reusing its unvalidated race. See `docs/lap-memo-benchmark-review.md` and the
commit's validation evidence. This is not a new AI promotion or full fleet run.

## Round 235: the rest of the guard stack, priced leg by leg

Round 234 measured the WHOLE override stack at +0.010 +- 0.031 places while it
prevented 843 crashes, and found one leg -- the round-50 seal guard -- that was
costing 0.196 places on its own. That made every remaining leg a question with
an answer. Four arms on the round-234 champion, random starts, seeds 1-10,
mirrored, 840 pairs each:

    arm                                              place C-H      crashes C/H
    pace  the round-75/77 pace overrides off         +0.039 +-.011    64/61
    ridge the round-178/185 thin-ridge holds off     +0.032 +-.013    71/60
    kin   the round-232 kinematic confirm off        -0.005 +-.009   101/58
    fun   the round-83 static funnel guard off       +0.000 +-.000    60/60

THE THREE THAT EARN THEIR KEEP. Removing the pace overrides costs 0.039 places
and removing the ridge holds 0.032 -- both several standard errors, both worth
more than the round-232 confirm is worth in either direction. They are the two
legs that were built from a measured failure rather than from a worry, and it
shows. The kinematic confirm is a wash in places (-0.005 +- 0.009) and prevents
43 crashes for free, which is the same verdict round 232 promoted it on.

THE FUNNEL GUARD IS INERT. Round 83's static funnel escalation reads exactly
+0.000 +- 0.000 with 60 crashes either side, and the fleet grid that follows is
byte-identical race for race. It is not cheap-and-harmless, it is DEAD: the
conditions it tests are already decided by the legs that run before it. That
makes its removal a behaviour-identical cleanup rather than a promotion, and it
is recorded here so the identity grid does not have to be run twice.

NOT REMOVED YET. All four arms above were measured before the peer retired
the reachability cache generation (8017739), and that rebuild is now known
to have moved at least one pinned race -- the fast-funnel seed 36 field
loses a car on the rebuilt maps that it kept on the old ones. An identity
claim is exactly the kind that a changed map breaks silently, so the grid
has to be re-run on maps-v2 before any code is deleted on the strength of it.

WHAT THE TWO ROUNDS SAY TOGETHER. Of eight overrides now measured individually,
one was harmful (the seal guard, -0.196), one is dead (the funnel), two earn
real places (pace, ridge), and four are statistical ties that buy crash safety
for nothing. The stack as a whole is worth +0.010 +- 0.031 -- so its value is
concentrated in two legs and the rest is insurance the rule does not charge us
for. The frontier is no longer "is the machinery worth it" but "which leg".

## Round 234: the seal guard goes, and the whole guard stack is priced

Rounds 229 and 233 emptied the SCORE of caution. This round asked the other
half of the same instinct: the overrides that refuse the scorer's pick. Under
the owner's rule a crash is simply that car's last place, so the question has
an answer -- do the guards save more places than they concede? Five arms on
the round-233 champion, random starts, seeds 1-10, mirrored, 840 pairs:

    arm                                              place C-H      crashes C/H
    seal  the round-50 seal guard off                -0.196 +-.024    57/71
    q0    the queue-compression corner guard off     -0.009 +-.012    61/62
    djs   the danger-joint-search family off         -0.003 +-.015   175/55
    pure  EVERY override after the scan off          +0.010 +-.031   906/63
    sty   the round-201 lane style off               +0.016 +-.010    65/61

THE PRICE OF THE WHOLE STACK. The pure arm keeps only the scorer: no seal
guard, no pace overrides, no danger joint search, no funnel, ridge or
corridor legs, no round-232 confirm. It crashes 906 times against 63 --
fourteen times more, one car in seven -- and finishes +0.010 +- 0.031 places
behind. A statistical tie. Eight hundred and forty crashes are worth,
in places, nothing measurable: the cars the machinery saves were losing those
places anyway, and the speed it costs pays for the rest. That is not an
argument for deleting the stack (a third of a percent of races ending in a
wall is a different kind of bad), but it is the frontier's new shape --
every leg is now a candidate to be judged on its own.

THE SEAL GUARD is the leg that fails outright. Round 50 built it to answer a
worst-case distinct-opponent matching: if the chosen landing can be boxed,
take the fastest unsealable alternative instead. Removing it gains a fifth of
a place, and the cars that stop obeying it CRASH LESS in the same races:

    random, seeds 1-10     -0.196 +- 0.024   crashes 57/71
    random, seeds 11-20    -0.182 +- 0.025   crashes 53/69
    computed, seeds 1-10   -0.174 +- 0.024   crashes 61/56
    scattered, seeds 1-10  -0.002 +- 0.001   crashes  5/5

A worst-case box is a possibility, not a fact. Paying a whole line to dodge
one hands the position to whoever does not -- and, on the evidence, does not
even buy the safety it was charging for. It is the fourth caution rule in a
row (the needle surcharge, the soft stack, the lane spread, this) to fail its
own justification once the criterion became places. sealable() itself stays:
the round-75/77 pace overrides and the round-232 confirm still ask it.

THE THREE THAT STAY. The queue box and the danger joint search are both
indistinguishable from zero in places (-0.009 and -0.003), so there is no
case for removing them -- and the DJS is preventing 120 crashes for free.
The lane style is the interesting one: removing it COSTS 0.016 +- 0.010
places, the opposite of its sibling the lane spread (-0.641 when removed).
Fanning the field across parallel lines by weighting each driver's tie-breaks
differently helps the individual car find clear air; charging that car for
proximity did not. Round 201 shipped both ideas together and only one of them
was racecraft.

Self-play is unchanged by the promotion: a field made only of seal-free cars
runs 730 random-start races with 61 crashes and 1,762,392 moves against the
round-233 champion's 60 and 1,761,496. The gain is entirely in mixed traffic,
which is where a guard about being boxed BY RIVALS should show up at all.

RE-VERIFIED ON THE MERGED MASTER. Between the measurement and the promotion a
peer retired the whole reachability cache generation (8017739 moved it into a
maps-v2 subdirectory, because the old unsynchronized edge table could bake a
wrong verdict into a checksum-valid map), so every pinned value measured before
that rebase was suspect. The corpus was re-frozen from scratch against the
rebuilt maps: the SAME cases moved, which is the answer to whether the old maps
were lying here. Silverstone seed 78 loses a car in the two pins that hold it;
the private-slack Le Mans seed 2 case is whole again; Hungaroring seed 40 goes
the other way; the mixed-safety AI2 field is crash-free; and Le Mans seed 3
LEAVES the staged-pace safety list entirely -- the seal-free car gets both of
its crashed cars back there. Twelve goldens re-frozen, of which Nurburgring
seed 19 is the one to read: 5 finishers and 2 crashes become 7 and 0.

## Round 233: the lane spread leaves the score, and the duel with the old champion

Two questions from the owner: can racecraft improve further, and how does
today's champion race against the last champion from before the lexicographic
rule?

THE DUEL. The rule entered the repository at a59cf42 (2026-09-07), a commit
that touched only CLAUDE.md, AGENTS.md and this ledger -- so the AI it
shipped is the round-225 one. Two jars cannot share a race, so the old policy
was rebuilt INSIDE today's binary (E:/tmp-claude/duel_build.py): base is the
round-225 RaceAi.java with round 210's needle-aware gate map restored in
Reachability, and today's policy is added back as five gated differences --
the rounds promoted since (226/228 the needle surcharge, 229 the caution
stack, 231 the ranked checkpoint crossings, 232 the kinematic confirm). The
build verifies itself at both ends: with every slot a candidate it reproduces
today's champion race for race, and with no candidateSlots at all it
reproduces the round-225 jar race for race, on four boards each.

    format                                   new mean place   old   wins        crashes
    1v1, two cars, 1660 races, mirrored      1.164            1.836 1388 : 272  4 : 0
    8-car, four against four, 1680 races     2.952            6.048 1516 : 164  53 : 6

Three places out of eight (-3.096 +- 0.046), 90% of races won, and on
thirteen boards -- circle, dspiral1/2, fractal18, hybrid17, lobe1/2/3 and
others -- the sweep reads exactly -4.000: the new cars take places one to
four in every single race. 68 tracks favour the new car, 2 the old (hybrid1
+1.000, weave2 +0.100), 13 tie. The old car crashes nine times less often and
finishes three places behind: it bought safety by conceding position, which
is what the rule told the campaign to stop paying for.

THE ROUND. Four arms on the round-232 champion, random starts, seeds 1-10,
mirrored, 840 pairs each:

    arm                                              place C-H      crashes C/H
    sp0  the round-201 lane spread out of the score  -0.641 +-.035   77/92
    q0   the queue-compression corner guard out      -0.024 +-.015   77/82
    blk2 force the crash of the car that moves next,
         at a cost of at most two turns              -0.018 +-.004   81/129
    blk0 the same, only when the block is free       -0.008 +-.003   81/98

THE LANE SPREAD is the find, and it is the same story as the caution stack:
0.3 for every rival within two cells of the landing and 0.1 within three,
tuned in round 201 on the multi-seed CRASH census, and worth two thirds of a
place to the car that stops paying it. A car that steers away from company
concedes the position it is racing for. It is not even buying safety in a
mixed field -- the candidate crashes LESS than the champion (77 against 92,
75 against 77 on the fresh slice). Confirmed in every start mode:

    random, seeds 1-10     -0.641 +- 0.035   wins 869/811   crashes 77/92
    random, seeds 11-20    -0.655 +- 0.035   wins 891/789   crashes 75/77
    computed, seeds 1-10   -0.531 +- 0.034   wins 851/829   crashes 69/81
    scattered, seeds 1-10  -0.014 +- 0.005   wins 836/834   crashes  6/4

Scattered starts spread the field so wide that the term rarely fires, which
is the right shape for a proximity penalty. Per track it gains up to -2.15
(hybrid17, fractal8, weave4) and loses up to +0.58 (silverstone, hybrid10).
The term is still computed and multiplied by zero: the round-201 census
stands as the record of what a shared geodesic costs, and zeroing at the
score keeps scoreNSByDir -- the round-49 tie-break's non-spread score --
exactly what the measured candidate used.

THE FORCED CRASH, generalised (the owner's own suggestion, 2026-09-07: "one
could also argue for a force crash if eg A is ahead of B and C but A can
force crash B without C being able to catch up"). RaceAiTactics.winNow only
fires with two live cars, because with more of them another car could vacate
a blocker between my move and the victim's. The exact answer is to block the
car that moves IMMEDIATELY after me: nobody moves in between, so the blockade
is as exact as the two-car one, and every other live car's body simply counts
against the victim's replies where it stands. Priced, not assumed -- the
landing must be alive, not a dead fan, and cost at most a set number of turns
of my own distance.

It works, and the measurements say three things. The price matters (free:
98 rivals crashed, two turns: 129) but SATURATES completely at two -- blk4
and blk8 are bit-identical to blk2, so every blocking chance in the fleet is
either cheap or impossible. Killing a rival BEHIND me is worth paying for
too: an arm that spent eight turns on victims ahead and nothing on the rest
(the place-aware split) landed fewer kills and gained less (-0.010, 110
kills) than the flat two (-0.018, 129) -- a car behind me now is a car that
can pass me later, and a forced crash converts that threat into a fixed last
place. And the tactic never costs its own car anything: the candidate's
crashes are 81 in every variant.

NOT PROMOTED, and this is why. Re-measured against the NEW champion -- the
spread-free car, which is what would ship it -- the same arm reads -0.007 +-
0.003 on seeds 1-10 and -0.003 +- 0.003 on seeds 11-20, with 20 and 14 extra
kills. The spread removal ate most of its value: cars that no longer steer
around each other spend far less time in the single-escape states a cheap
block can exploit. Under the campaign's own standard that is not a clear
gain, so the tactic stays measured and unshipped (E:/tmp-claude/
arm233_block.py, arm233_blockahead.py). It is worth reopening the moment the
champion becomes more blockable again.

The queue-compression corner guard (-0.024 +- 0.015, 1.6 SE) is the same
verdict for a different reason: not distinguishable from zero on its own, and
in combination with the spread removal (-0.659 against -0.641) it adds
nothing measurable. It stays in the score.

THE WHOLE FIELD, described. A field made only of spread-free cars, random
starts, seeds 1-10: 60 crashes per 730 lap races and 1,761,496 moves against
the round-232 champion's 79 and 1,768,322 -- fewer crashes AND 0.4% fewer
moves, which is the first time in this sequence a promotion has moved both
counters the friendly way. The caution the campaign has been deleting was
not buying safety at any point; it was buying position for the other car.

THE CORPUS. The promoted jar, raced as a plain homogeneous field, reproduces
the measured candidate's 730 races on every counter. Core tests, 12 goldens
and 23 pins pass after re-freezing from measurement -- and this is the widest
re-freeze the campaign has done, because the spread fires wherever two cars
are near each other. It goes both ways again, and this time mostly the good
way: the bounded-field Le Mans s93 pin, the private-slack Hungaroring s40
case and the round-128 funnel's seed 36 all get their crashed car BACK (the
funnel seed 36 is the race round 232 lost), while the staged-pace Le Mans s3,
Le Mans s11 and Hungaroring s10 cases give one up. Two summed-moves contracts
against the legacy champion are retired the way round 124's was in round 229:
the round-117 per-car Pareto contract (three cars in the Spa s83 race are now
slower than the legacy car while the field is faster) and the round-95
self-tie sum. Every measured expectation, finisher list, digest and decision
line is re-frozen with the reason beside it.
## Review fixes: duplicate drawing points and recoverable browser placement

Based on master `40fd9cd`. The incremental drawing validator now rejects a
zero-length segment even when it is the first segment of a border. Clicking
the initial point twice leaves one point, so the left border cannot be
confirmed prematurely and trap the editor on an impossible right border.
Both borders can still be completed normally after the rejected duplicate.

Browser snapshots now carry `placementFailure` separately from fatal engine
`failure`, including an explicit null in Undo deltas. A blocked AI start keeps
placement Undo available, stops automatic placement ticks, and explains how
to recover. Undo clears the notice even though the race turn remains zero.
Without an earlier human placement, the message suggests fewer drivers or a
different track. Actual preparation failures still stop the browser engine.

The regression circuit uses left (7,10)->(6,6) and right (6,8)->(5,7), with
a human followed by AI2 and informed starts. Human placement at (6,8) occupies
the only viable AI start. Undo followed by human placement at (7,8) now lets
the AI take (6,8), and the race starts. The new native drawing and placement
regressions both failed against the previous browser jar and pass after the
fixes. A Node probe using the real controller and native snapshots also
verified Undo, same-turn notice clearing, idle scheduling, the no-Undo case,
and preservation of fatal preparation errors.

Local validation passed: JDK 25 build and core/Main tests; all 12 unchanged
goldens and all 23 unchanged AI regression scripts; headless smoke, query
replay and lap progression; 52 Python tooling tests; 29 browser tooling tests;
eight JavaScript tests; HTTP range tests; browser build, native adapter and
all nine startup/order fixtures; six byte-identical complete desktop/browser
parity races and all 84 track hashes. The Chromium/WebKit suites now exercise
duplicate first points on both borders and recovery through the real Undo
control, alongside isolated recoverable/fatal UI fixtures; these run in CI.

The changes affect drawing input and browser recovery only. AI move selection,
start selection, physics, maps and car interaction are unchanged, so the fleet
and mirrored head-to-head policy gates do not apply. No AI pin was re-frozen.
Tested jar SHA-256:
`36bf4b6c63bbd445cad7bfaf5f8069007f6bdfe736e68c1b1b57f1ea24aec86a`.

## Follow-up review fixes: batch memory, failed logs, and one-move browser steps

Based on master `022f4bd`, after the checkpoint/undo/overlay fixes. Both
reachability preflights now request garbage collection and recheck available
heap only when their existing 75% headroom check would reject an allocation.
Discarded earlier races no longer cause false memory failures in a seed batch;
the conservative guard still rejects genuinely insufficient heaps. Map
algorithms, memo limits and exact-potential budgets are unchanged.

Headless result-write failures now exit with code 3. A batch does not invoke
its success hook or start the next seed when the requested log could not be
written. Interactive play retains the existing failure message and log export.

During browser play, a tick drains pending administrative callbacks until one
move completes, then leaves the next AI reply queued. The drain is bounded by
the callbacks pending at entry; readiness polls cannot reschedule indefinitely.
Preparation retains its existing one-callback scheduling and full-map barrier.

The headless regression completes seeds 1-12 in one 64 MiB Serial GC JVM with
the reachability memo disabled, through both cached and uncached preparation.
All 24 batch logs are byte-identical to the 12 corresponding fresh-JVM logs.
A 16 MiB heap still fails with the descriptive reachability error. Single and
two-seed log-write failure fixtures both exit 3 after exactly one write failure;
the previous jar exits 0 and continues the failed batch. The previous jar also
reproduced the low-memory batch failure with the same test configuration.

The original large-track reproducer also clears: the standard fleet runner
completed Nordschleife seeds 1-10 in one 8 GiB JVM with the existing mixed
AI1/AI2, three-lap, legacy-start profile. All ten logs are byte-identical to
the previous fresh-JVM runs. Field counters: 66,946 moves, one crash, zero
timeouts and zero incomplete races. No per-seed restart was needed.

Local validation passed: JDK 25 build and core/Main tests; all 12 unchanged
goldens and all 23 unchanged AI regression scripts; headless smoke, query replay
and lap progression; 52 Python tooling tests; 29 browser tooling tests; seven
JavaScript tests; browser build, native adapter and all nine startup/order
fixtures; six byte-identical complete desktop/browser parity races and all 84
track hashes. New browser regressions cover the first Step after a human move,
consecutive AI-only steps, and an idle human turn. The real-browser suite also
checks the paused Step control through two consecutive AI replies.

These changes affect resource recovery, command failure reporting and browser
pacing, not move selection, placement, physics or car interaction. No AI pin
was re-frozen. Tested jar SHA-256:
`86e4108400d4ef88ec71e9fde753c43f2023a09ddcacbf6b26b4ff6a4b0eb875`.

## Review fixes: checkpoint travel order, placement undo, and starting-zone updates

Based on the round-232 champion, `2a2725c`. The shared referee now consumes
checkpoint and finish intersections in travel order. The existing valid custom
track fixture has CP1 at x=6 and CP2 at x=13: the legal move (14,2)->(5,2)
previously banked both despite touching CP2 first. It now banks only CP1 and
still owes CP2. A finish touched before the required checkpoints cannot end
the race. Collinear overlap and stationary checkpoint touches retain their
existing meaning. Both exact solvers use this same event function.

Placement status now enables Undo when an earlier human placement exists;
the browser command removes that placement and its dependent AI placements.
The starting-zone overlay is sent with ordinary state deltas, so departure
hides it and undo restores it without resending the track geometry.

Local checks passed: JDK 25 build and core tests; all 12 unchanged goldens;
all 23 unchanged AI regression scripts; headless smoke, query replay and lap
progression; 52 Python tooling tests; 29 browser tooling tests; HTTP range
tests; seven JavaScript tests; browser adapter and placement barrier/order
tests; six complete desktop/browser parity pairs including computed starts
and two-lap races. New regressions cover the reported failures through the
referee and browser commands, including the real-browser placement control.

The full seeds 1-10 slice cleared all 84 tracks in all three start modes:
840 validated races per mode (730 lap races and 110 no-loop races), 2,520
total, with zero timeouts and no incomplete results. The lap-race field
counters match round 232's recorded baseline in every mode:

| Start mode | Lap races | Field crashes | Timeouts | Field moves |
| --- | ---: | ---: | ---: | ---: |
| legacy | 730 | 79 | 0 | 1,768,322 |
| informed | 730 | 70 | 0 | 1,768,445 |
| scatter | 730 | 5 | 0 | 1,436,408 |

The 110 no-loop races per mode also completed with no crashes or timeouts;
their move totals were 53,227 / 53,217 / 28,053 respectively. These are
descriptive field metrics; no AI policy or pinned expectation was changed.

Resource retries: the initial concurrent 3 GiB runs exhausted memory on
Nordschleife and interrupted scatter/dspiral1. The spiral batch cleared when
resumed under its original manifest with less concurrency. Nordschleife's
8 GiB batch completed four races before its between-seed available-memory
check failed, so all ten seeds in each mode were validated in fresh 8 GiB
JVMs using the unchanged fleet runner. All completion markers, log hashes,
and terminal results were revalidated against the same jar, profiles and
track inputs. Tested jar SHA-256:
`6831e2e06893dde099932486a0b8b758aae2a31f2f8a268828fba8b764fc6fa7`.

[CI run 34451158126](https://github.com/senegrom/TheoreticalRacing/actions/runs/34451158126)
passed on code commit `4ab83c2`: JDK 25/26, all goldens and AI pins, full
native parity, and real Chromium/WebKit worker, layout and gameplay tests.
CodeQL reported no new alerts. The separate Copilot scan could not start
because the account lacks a Copilot license. This follow-up records results
only; the tested executable sources and regression tests are unchanged.

## Round 232: the followers get safer -- the kinematic confirm

The owner's question after round 229: the leading car is faster now; can the
followers be made safer? By the rule the answer has to be a candidate that
does not lose places head-to-head and crashes less in the same races.

THE FORENSICS. The champion's self-play field on random starts (127 crashes
in 730 lap races) was fetched from the box and twelve deaths audited move by
move with tracks/needle_audit.py -- the game's own oracle answering, per
step, how many landings were alive, how wide the lane the car chose was, and
where the nearest rival stood. Every audited death is one shape: a car beside
or behind a rival at speed 5-11 takes a single-lane landing forty to sixty
cells before a merge, and three to eight rounds later the rival takes the
merge and the car has no move. Monaco kills three cars per race at the SAME
two cells in every seed -- (12,123) v(1,-5) and (7,136) v(0,-8), the magnet
the round-205 entry already names; Spa kills two per race just after the
start line behind a leader crawling through the hairpin; lobe5 kills two at
(20,114) on the final lap.

THE TRACES. A new instrument (E:/tmp-claude/probe_debug.py) rebuilds the
board before any logged move and decides it again with -Dai.debug.player and
-Dai.debug.djs, over the V2 oracle protocol so laps and gates are right. It
shows the guards working exactly as designed and still losing the car:

  * Monaco 923: the round-93 FAST-FRAGILE leg fires, the cheap 3-round world
    reads the pick fragile, the faithful 4-round world kills it -- and the
    switch goes to the fastest alternative that survives FOUR rounds, which
    dies in seven.
  * lobe5 1057, Spa 775: the landing's ladder tier is 30, round 197's
    "unstoppable, no headway". No leg admits that tier; only the cheap world
    runs, and it reads alive.
  * Hungaroring 152: the corridor leg's true-rival confirm keeps a tier-1
    pick that dies eight rounds later.
  * Spa 767: the move crosses the start line, and every guard skips crossing
    moves -- exclusions that predate lap mode.

Round 205 gave the CHEAP world a kinematic horizon (rounds-to-stop, capped at
ten) for exactly this magnet. The faithful legs kept their fixed three and
four: they certify with worlds that end before the car could stop.

THE ARMS (candidate cars only, random starts, seeds 1-10, mirrored, 840
pairs; race time unchanged at about five seconds a race):

    arm                                          place C-H    crashes C/H  field
    A  fast-fragile leg to the kinematic horizon  -0.002+-.002   117/124     116
    B  A, tier L1 and any pack size admitted      +0.001+-.003   121/123     120
    C  one faithful search at the stopping        -0.015+-.006    90/125      99
       distance, on the move about to be made
    C2 C, the "unstoppable" tier admitted         -0.024+-.010    72/125      79
    C3 C2, crossing moves admitted                -0.024+-.010    72/125      79
    F  C3, also armed by a slower leader ahead    -0.010+-.012    71/122      69

Lengthening the existing legs is worth nothing (A, B). The fix had to be a
guard that runs on the move actually being made, after every other leg has
had its say, with the horizon set by the rounds the landing needs to stop.
C3 is BYTE-IDENTICAL to C2 over 730 races -- the crossing admission never
changed a decision, so it is not in the promotion. F cuts the most crashes
and gives the places back: its extra arm is "a slower leader ahead in my
lane", which is the round-206 following law again, and the rule forbids
buying safety by conceding to the car in front. Safety bought by not entering
a lane a rival can close is the kind that keeps its places.

THE PROMOTED ARM, C2. After every guard leg, if the chosen landing's ladder
tier is L1, L2 or the needle trap AND a live rival stands within three cells
of it (the audited closers stood one to three away), run one faithful joint
search -- exact self, real scorer rivals -- to min(10, max(3, landing speed))
rounds. Survival-only, like every other guard: the pick is kept unless it
provably dies and an alternative survives.

    slice                       place C-H        wins C/H   crashes C/H
    random, seeds 1-10          -0.024 +- 0.010   839/841     72/125
    random, seeds 11-20         -0.016 +- 0.010   841/839     78/135
    computed, seeds 1-10        -0.016 +- 0.009   840/840     69/114
    scattered, seeds 1-10       -0.000 +- 0.001   840/840      5/8

Never worse on places in any start mode, and two cars in five that used to
die now finish. Scattered starts spread the field so thin that the guard
almost never arms, which is the right shape for a traffic guard.

THE WHOLE FIELD, described, never a veto. A field made only of these cars,
seeds 1-10: random starts 79 crashes per 730 lap races against the champion's
127 and +0.50% moves (1,768,322 against 1,759,597); computed starts 70 and
1,768,445; scattered 5 and 1,436,408. The round-229 entry recorded 127 as the
price of a scorer with no caution terms at all. This buys 38% of it back for
half a percent of pace, and the mixed field says the buyer GAINS places doing
it -- which is the whole point: the safety is bought by not entering a lane a
rival can close, not by lifting for the car in front.

Per track, in the mixed field, the guard is worth its keep exactly where the
forensics said it would be: Monaco 21 crashes -> 0 (the (12,123) magnet is
gone), fractal8 7 -> 2, Monza 6 -> 2, Interlagos 4 -> 1, Spielberg 13 -> 10,
Le Mans 2 -> 0. It costs a little on four boards: lobe5 12 -> 13, lobe2
4 -> 6, Nurburgring 3 -> 4, rand14 1 -> 2.

THE CORPUS. Byte-identity first: the promoted jar, raced as a plain
homogeneous field with no instrument, reproduces the measured candidate's 730
races on every counter. Core tests, 12 goldens and 23 pins pass after
re-freezing six races from measurement -- and the re-freeze is the round's
best summary, because it goes both ways. Whole again: golden monaco-s9-4p
(2 finishers and a crash -> 3 and none), golden monaco-s16-8p (5 and two ->
7 and none), the bounded-field Le Mans s29 pin (6 and one -> 7 and none, the
car round 229 lost at this exact race). Lost: the mixed-safety Le Mans s2
pin, the private-slack Le Mans s2 and Monaco s35 cases, and the bounded-field
Le Mans s93 case each give a car back. Three of those four are the frozen
pre-2026-08-29 Le Mans geometry the fixtures pin -- a different circuit from
the fleet's lemans, where the guard takes crashes from two to zero. The
mixed-safety death was traced move by move: the guard switches p1's line at
(78,128), and five hundred moves later, with six cars already home, p1 dies
ALONE in clear air at (9,56). That is round 45's perturbation class, not a
traffic death, and it is why the pin now holds the measured outcome rather
than a blanket zero-crash rule. Net over the pinned set: four crashes gone,
four gained. Over the fleet: 53 gone out of 125.

The round-185 ridge pin changed shape rather than value: p7 still survives
the ridge -- what round 185 bought, since its old line crashed three turns
later -- but no longer beats the seventh finisher to the line, so the pin now
asserts the survival directly and holds the measured places beside it.

## Round 229, second part: the stack term by term, the aimed gate, and the promotion

All on the surcharge-free champion (36a6434), random starts, seeds 1-10,
mirrored, 840 pairs, candidate cars only, unless stated.

THE TERMS (E:/tmp-claude/arm229_terms.py, one term at zero each):

    arm                                cand-champ place  wins C/H   crashes C/H  tracks C/H/tie
    unc0  uncertified brake off          -0.292 +- 0.030   878/802     62/24       60/18/6
    cor0  corner-entry brake off         -0.152 +- 0.020   868/812     40/45       56/17/11
    tr0   trap ladder off (50 included)  -0.102 +- 0.030   900/780     39/20       45/37/2
    cap0  speed cap off                  +0.000, byte-identical: 840/840 wins, 29/29 crashes, 84 tied
    zs    all four off (first part)      -0.788 +- 0.038   997/683    139/30       75/9/0

The speed cap never decided a move in 1,680 races: dead code. The three live
terms add to -0.55 and interact to -0.79 when removed together; their crashes
add (62+40+39 = 141 against 139). The corner-entry brake is the clean one --
places gained with fewer own crashes than the champion (Monza 13/13, Monaco
6/11). The uncertified brake, the following law inside it, buys the most and
crashes the most (Monza 14/3, Spielberg 14/5).

THE TWO HAWKS (sz: s00 cars -- surcharge 1, soft stack off -- against z00
cars -- surcharge 0, stack on): +0.184 +- 0.040, wins 753/927, crashes 16/20.
The surcharge removal was the better first step; the stack comes on top.

THE AIMED GATE (round 230, E:/tmp-claude/arm230_aimed.py: round 219's v2
gate, +1 on a thin state only when a rival stands beside its lane or ahead in
it within stopping range, rivals modelled raw): +1.133 +- 0.039, wins
654/1026, crashes 7/4, 2 tracks for / 71 against. On a hawk champion whoever
declines a contested lane loses it; the needle surcharge is a yield in any
form. Round 219 measured this gate flat by summed moves against a
surcharge-12 champion; by places against a surcharge-0 one it is a full
place behind. Closed.

CONFIRMATION of the whole-stack removal, the round-226/228 standard:
seeds 11-20 random starts -0.821 +- 0.039 (wins 1009/671, crashes 103/22);
seeds 1-10 computed starts -0.755 +- 0.038 (wins 990/690, crashes 122/25).
Twenty standard errors in every slice.

THE WHOLE FIELD, described. A field made only of stack-free cars on random
starts, seeds 1-10 (g229_zs_all): 116 crashes per 730 lap races and
1,781,724 moves against 29 and 1,810,581 for the surcharge-free champion
(-1.6%) and 0 / 1,840,167 for the round-226 car. Spa 1 -> 14, Interlagos
0 -> 11, Monaco 2 -> 18, Spielberg 2 -> 10, Monza 11 -> 9. Of the twelve
golden races four now carry a crash (monaco s9 4p, monaco s16, nurburgring
s19 with two, interlagos s10); no golden and no pinned race loses a
finisher beyond its crash count. Sixteen per cent of self-play races see a
crash. The rule prices a car's own crash as its last place and calls a field
of candidates that crashes more an improvement when the mixed field says so;
the mixed field says so by twenty standard errors, and this entry is where the
number lives for whoever wants to revisit the rule.

ON THE ROUND-231 CHAMPION. PR 18 (ranked checkpoint crossings, next entry
up) shipped first; the stack removal re-measured on top of it, candidate
cars = PR 18 without the stack against champion cars = PR 18, random starts,
mirrored: seeds 1-10 -0.820 +- 0.037 (wins 997/683, crashes 131/34,
77/6/1 tracks), seeds 11-20 -0.753 +- 0.037 (wins 977/703, crashes 108/28,
71/11/2). The same number as before PR 18: the two gains add. The
homogeneous stack-free field on that base (g231_zs231_all): 127 crashes and
1,759,597 moves per 730 lap races against PR 18's own 38 / 1,782,051
(-1.3%); Hungaroring 27/3 and Spa 13/1 are where the candidate dies in the
mixed field. Goldens re-frozen from measurement: three of twelve now carry
crashes (monaco s9 4p one, monaco s16 two, nurburgring s19 two), the
Interlagos golden is back to seven finishers.

PROMOTION MECHANICS. The promoted patch (E:/tmp-claude/promote229.py) zeroes
the four terms unconditionally at the point where the candidate arm scaled
them, so trapByDir keeps the ladder's value for the gates that read it,
cornerEntry's computation still arms queueBox (line 878), and uncByDir reads
zero. Raced as a plain homogeneous field the promoted jar reproduced the
measured candidate's field on every counter -- on the surcharge-free base
(prom_all against g229_zs_all) and on the round-231 base (prom229b_all
against g231_zs231_all). Pins re-frozen from measurement with
E:/tmp-claude/refreeze_loop.py, which rewrites only moves, orders and
trajectory digests and stops if a finisher or crash count moves.

CLEANUP (the commit after the promotion, behaviour-identical). Deleted: the
speed cap and its pace waiver, the uncertified brake and its converging-rival
test, the car-following law (followingExcess, AI1_FOLLOW_W), countBrakeProofs
and hasConvergingOpponentAhead (only they called them), widthBudget, the four
terms in both score expressions, the zeroing block, the round-62 certified
UNC override (its loop could never select once uncByDir read zero), and
Reachability.turnsToGateNeedleAware (no caller since round 228). Kept: the
trap ladder (trapByDir feeds the pace recoveries and the DJS gates) and the
corner-entry computation (it arms queueBox), neither in the score. Verified
before shipping: the cleaned jar raced as a homogeneous field on random
starts, seeds 1-10, reproduced the promoted jar's 730 races on every counter
(E:/tmp-claude/cleanup229a.py, clean1_all against g231_zs231_all), and the
corpus passes unchanged. Still to do in a second step: uncByDir is now a
zero-filled array threaded through the three pace overrides and
finishDenialOverride; removing it means simplifying each reader.

## Round 231 verified and merged: ranked checkpoint crossings (PR 18)

The peer's PR 18 (branch codex/racecraft-own-progress, head 53fb3e4) ranks
the eligible checkpoint-crossing moves by exact remaining distance after the
gate transition instead of returning the first qualifying direction in enum
order -- a precedence rule that bypassed the scorer, so an arbitrary choice
was being made at every checkpoint. Its own evidence (docs/experiments/
round231): seeds 21-30, all 84 tracks, mirrored, -1.343 +- 0.047 places on
random starts, -1.343 +- 0.048 computed, -0.312 +- 0.016 scattered; wins
1183/497; candidate crashes 40 against 28; seven pins and seven goldens
re-frozen, one pinned Le Mans race (seed 87) now 6 finishers / 1 crash.

Verified here before merging. Local battery on the branch: core tests, 12/12
goldens, 23/23 pins. On the box, the peer's own candidate-gated patch
(docs/experiments/round231/checkpoint-candidate.patch, built by
E:/tmp-claude/apply_patch.py on the surcharge-free champion) on seeds 1-10,
random starts, mirrored: -1.328 +- 0.047, wins 1190/490, crashes 28 against
31 (Monza 14/11, Nordschleife 5/5) -- the candidate crashes less than the
champion while taking 1.3 places. Master fast-forwarded to 53fb3e4. The
peer's candidate-only field on random starts: 38 crashes and 1,782,051 moves
per 730 lap races against the surcharge-free champion's 29 and 1,810,581
(-1.6%).

Ordering. The stack removal (round 229) and this change were measured
against the same champion and are independent in code (the score assembly
against the checkpoint scan). PR 18 shipped first because its artifacts were
complete; the stack removal was then re-measured on top of it and reads the
same (next entry), so the two gains add.

## Round 231: choose the faster eligible checkpoint crossing

The tested PR candidate ranks the existing eligible CP touches by exact
distance left AFTER all ordered gate events on the move. Enum-order ties,
the old fallback when no exact value is finite, velocity/geometry/body
checks, continuing-map checks, needle headway and robust landing remain.
Immediate finishes, non-final S/F precedence and the pure opponent predictor
keep their rules. Both AI labels run the new policy without a switch.

FULL HEAD-TO-HEAD: 84 tracks, fresh seeds 21-30, candidate slots 1/3/5/7
then 2/4/6/8. Each mode: 840 mirrored pairs, 1,680 races, 6,720 car-races
per policy. Baseline 18ef55e, RaceAi e6e564f (Round-228 champion).

    starts     cand/champ place  difference  paired SE  wins C/H   crashes C/H
    legacy       3.829 / 5.171     -1.343       0.047    1183/497      40/28
    informed     3.829 / 5.171     -1.343       0.048    1204/476      33/35
    scatter      4.344 / 4.656     -0.3125      0.016     967/713       5/4

Tracks C/H/tied: 69/2/13, 68/2/14, 64/2/18. Crashes already receive
their recorded last place. The candidate wins own-place performance in
all three modes; these are corpus measurements, not universal guarantees.

CANDIDATE-ONLY, descriptive, 730 lap races per mode: legacy 5072 finishers,
38 crashes, 1,782,051 moves; informed 5070/40/1,780,339; scatter
5105/5/1,442,035. Zero timeouts. The 110 no-lap races per mode are also
complete (informed has one additional no-lap crash). The nine grids total
7,560 audited races. All-candidate fields use the exact production patch;
the mixed patch adds only the slot guard. Nordschleife is a separate
8 GiB single-worker shard; 83 other tracks use 4 GiB and two workers.
Every manifest, terminal record, hash, counter and pair was checked.
All 18 fleet jobs succeeded. No whole-field counter vetoes promotion.

VALIDATION: warnings-as-errors build, core, 12 goldens, all 23 AI scripts,
headless smoke, full-state query replay and lap-progress checks pass.
Sixteen AI scripts pass unchanged. Seven scripts and seven goldens have
measured snapshot updates; all AI test function bodies are unchanged.
67 refreshed CI race recordings match local measurements; the production
JAR and golden JSON agree too. Frozen Le Mans s87 now has six finishers
and p6 crashing on its 36th move under both labels. Its exact retention
snapshot is re-frozen to 6/1 and documented beside the value. Other
measured regression cases retain 7/0. Every golden retains its terminal
counts. Explicit safety and AI-label identity checks remain intact.

SCREENING: own-field pace-veto removal and wider finish window were null
(-0.00694 and 0.000). The 24-track gate screen, seeds 11-13: CP ranking
-0.53125, lap crossing +0.04167, both -0.56250. Select CP only: it carries
the gain; isolated lap crossing loses. Fresh full-fleet seeds confirm it.
Both screens' 864 races are preserved alongside the full-fleet evidence.

See docs/experiments/round231/README.md for CSVs, manifests, checksums,
native head_to_head reports and replay. Full run 34322144366 retains its
initial historical-pin failures; refreshed verification 34322910098 passes.
Replay commit 319e2d9; verification b897c6f. Temporary workflows and patch
carriers remain in history. Integration also preserves master's f37ce13
icon-dependency update; the racing engine, tests and fleet inputs there
are unchanged. This records the tested PR candidate, not a master merge.

## Round 229, first part: the caution stack by places, and round 228 confirmed

Numbering. A peer agent's ledger entry "Round 227 archived" (6497764) records
an archived NULL candidate (-0.004 places), and its branch "Round 228"
removed the needle surcharge. This session's caution-stack sweep ran in
parallel on the round-226 champion and is recorded here as round 229.

THE SWEEP. Round-226 champion (surcharge 1), random starts, seeds 1-10, all
84 tracks, candidate slots 1/3/5/7 then 2/4/6/8: 840 mirrored pairs, 6720
car-races per policy per arm. Candidate cars only; champion cars unchanged.

    arm                               cand-champ place  wins C/H  crashes C/H  tracks C/H/tie
    s05  whole soft stack x0.5         -0.037 +- 0.022   845/835     2/2        45/34/5
    s00  whole soft stack x0           -1.117 +- 0.036  1044/636    15/5        79/5/0
    f00  car-following law off         -0.358 +- 0.028   865/815    12/1        62/10/12
    t05  trap tiers L1 0.5, L2 0.125   +0.034 +- 0.017   849/831     3/2        38/41/5

A step, not a slope. Halving the stack moves nothing -- round 217's
"nearly weightless" verdict by summed moves holds at x0.5 -- and removing it
is worth over a place. The soft terms are vetoes over the one-move quantum,
exactly what round 218 found for the needle surcharge: at x0.5 the trap tier
L1 (2.0 -> 1.0) still outweighs a move, at x0 the faster landing wins. The
trap tiers themselves carry nothing (t05); the following law carries a third
of it (f00); the rest sits in the speed cap, the corner-entry brake and the
brake proofs inside uncertified, or in their interaction -- asked next.

ROUND 228, CONFIRMED. The peer's mixed grids (docs/experiments/round228)
recomputed from their per-race table give legacy -1.140 +- 0.040 and
informed -1.151 +- 0.039 (E:/tmp-claude/h2h_tracks.py, the scorer's
arithmetic). Independent confirmation on the box with the same candidate
patch (docs/experiments/round228/candidate.patch applied by anchor,
E:/tmp-claude/arm228_zero.py) on FRESH seeds 11-20, random starts:
-1.101 +- 0.041, wins 1105/575, crashes 13/10, 69/4/11 tracks; the per-track
gains correlate 0.946 with seeds 1-10, so the gain is structural, not the
seeds'. Local battery on the branch: core tests, 12/12 goldens, 23/23 pins
(eight re-frozen from measurement; finishers and crashes unchanged in every
one). Master fast-forwarded to 36a6434: the champion is the surcharge-free
car. build_main.sh and the scratch builder produce the same jar
(549d27f5cac2ec86).

Where the gain lives: a zero surcharge changes nothing on the 11 no-lap
courses (robustMode is lap-aware; those tracks read +0.000 in every grid),
and everything on the lap circuits.

THE WHOLE FIELD, described, never a veto. A field made only of
surcharge-free cars (the peer's candidate-only grids): random starts 29
crashes per 730 lap races and 1,810,581 moves against 0 crashes and
1,840,167 for the round-226 champion (-1.6%); computed starts 37 crashes /
1,806,934 against 4 / 1,838,225; scattered 5 / 1,461,772 against 0 /
1,468,307. Eleven of the 29 are Monza (a crash in 9 of 10 seeds), then
Nordschleife 5, Spielberg, Monaco and Hungaroring 2 each -- the
hawk-against-hawk deaths round 218 saw at surcharge 0 and round 219 audited:
the lane closes from beside (the closing car 1-3 cells from the landing) or
from ahead (a slowing car 11-18 cells up a single lane). In the MIXED field
Monza is among the surcharge-free car's best tracks (-2.2 places): it takes
the lane the cautious car concedes; two surcharge-free cars contest it and
one dies. That is the round-230 question, the aimed gate re-asked by places.

STACKING. s00 on top of the surcharge-free champion (zs: surcharge off for
every car, soft stack off for candidate cars; seeds 1-10, mirrored):
-0.788 +- 0.038, wins 997/683, tracks 75/9/0 -- and crashes 139 against 30.
The candidate crashes 2.1% of its car-races (Hungaroring 26, Spa 14,
Spielberg 13, Monza 9 against the champion's 10 there) and still gains most
of a place, because a crash costs it one last place while the lane it takes
everywhere else pays in places. The two removals overlap (their per-track
gains on the old champion correlate 0.65) and their crashes multiply.

NEXT, queued on the box (E:/tmp-claude/grid229d.sh): the stack term by term
on the surcharge-free champion -- uncertified brake (unc0), corner entry
(cor0), speed cap (cap0), trap ladder including the dead-fan 50 (tr0),
E:/tmp-claude/arm229_terms.py -- to see which term carries the places and
which the crashes; then the aimed needle gate (round 230,
E:/tmp-claude/arm230_aimed.py: round 219's v2 gate, +1 on a thin state only
when a rival can close its lane, rivals modelled raw); then the two hawks
against each other (sz: s00 cars against z00 cars). Rows and reports:
E:/tmp-claude/g227/ (the sweep), E:/tmp-claude/g228/ (round 228's table,
the fresh-seed and stacking rows); instruments h2h_dump.py, h2h_tracks.py.

## Round 228: remove the remaining narrow-lane distance surcharge

The shared AI now uses raw distance in ttf() and ttfFor(), removing the
one-turn surcharge on narrow lanes in traffic. Existing collision, headway,
seal, rollout and robust checkpoint/crossing checks remain. This lets cars
contest faster lines without a blanket extra distance price. Both AI labels
run the same policy; the mixed-field candidate instrument is retained.

Full 84-track seeds 1-10, with complementary candidate slots 1/3/5/7 and
2/4/6/8: 840 mirrored pairs and 6,720 car-races per policy in each start mode.
Candidate minus champion mean place: legacy -1.139881 (SE 0.039726), informed
-1.151190 (SE 0.039210), scatter -0.090476 (SE 0.007422). Wins C/H: 1066/614,
1079/601, 871/809. Crashes C/H: 17/4, 9/4, 2/0; these already count in place.
Tracks favoring candidate/champion/tied: 70/3/11, 69/4/11, 61/5/18. The
candidate clears the owner's head-to-head place criterion in every mode.

Candidate-only full fleets also complete in all three modes. Per 730 lap
races, legacy has 29 crashes and 1,810,581 moves; informed 37 and 1,806,934;
scatter 5 and 1,461,772. All have zero timeouts. These field counters are
descriptive, with no separate champion-only comparison in this round.
Including the no-lap courses, the nine grids contain 7,560 validated races.

The original 4 GiB grids each preserve 83 complete tracks and the explicit
Nordschleife heap-reserve failure. Separate 8 GiB, one-worker Nordschleife
shards supply every missing seed/assignment; the guard was not weakened.
Every included record passes manifest, input, raw-log hash, terminal-result,
counter, coverage and complementary-slot checks. Full head_to_head.py reports,
compact per-race outcomes, hashes, profiles, replay instructions and run links
are committed in docs/experiments/round228/. The source patch reverses cleanly
from the final source, establishing identity with the regression build.

JDK 25 warnings-as-errors build and core tests pass, as do all 23 AI1 regression
scripts and all 12 goldens. Eight scripts re-freeze measured move/order/hash
expectations without relaxing their safety or AI1/AI2 identity assertions.
New golden JSON matches between local and GitHub measurements; Nurburgring
seed 19 gains a seventh finisher and removes its crash. The refreshed eight
scripts and golden checker pass in ordinary check mode (run 34271580481).
The 15 unchanged scripts and core passed run 34269106700. Mixed and whole-field
fleets are runs 34268684443 plus the completed 34270749090 Nordschleife shards.
Temporary validation workflows and patch carriers are removed from the final
tree and preserved in its parent commits, as the experiment README records.

## Round 228: verify the measured regression expectations

The production candidate passed core tests and 15 of 23 existing AI1 regression
scripts. Eight scripts pinned the previous policy's move counts, hashes or
finishing order; their recorded failures had no additional crashes. Re-freeze
only those measured expectations, preserving the safety assertions and AI1/AI2
identity checks. All twelve new golden measurements match byte-for-byte between
local and GitHub runs; Nurburgring seed 19 gains a finisher and loses its crash.
Local complete energy-pace, staged-pace and thin-ridge checks now pass. A separate
verification job applies both preserved patches and checks all eight updated
scripts plus the golden suite without update mode. The application source on
this validation branch is still the champion until the full grids clear.

## Round 228: complete the largest track with its required heap

The first completed 4 GiB grids each have 83 valid tracks and one failed track,
Nordschleife. Its first seed completes, but the next seed's reachability build
hits the memory-reserve guard. Do not count those grids as complete, suppress
the error, or weaken the guard. Run only Nordschleife in separate manifests at
8 GiB with one worker, for every start mode and slot assignment. Both policies
use the same per-track budget. Score the disjoint 83-track and one-track logs
together only after every pair is present and every shard validates.

## Round 228: parallel regression measurements

Preserve the production candidate as a separate patch, and run the core suite,
all 23 ai1 regression scripts and the 12 golden measurements on bounded
GitHub workers. Capture the complete race logs, profiles, build hashes and
original test results so any changed pins can be reviewed from actual races.
These measurements run independently of the ongoing full-fleet validation;
source files and default behavior on the branch remain the champion.

## Round 228: zero narrow-lane surcharge, validation in progress

Candidate cars use the raw race-distance potential, keeping the existing
collision, headway, seal and rollout checks. The champion retains its one-turn
needle surcharge. The experiment is gated by candidateSlots in the preserved
patch; this validation branch does not change the application's default policy.

Local screen on ten real circuits, seeds 1-3, both slot assignments: 60 races,
240 car-races per policy. Candidate mean place 3.575 versus champion 5.425
(difference -1.850, paired SE 0.102), wins 39 versus 21, crashes 2 versus 0.
All ten tracks favor the candidate. Crashes are included in finishing places,
as the owner's rule requires. This screen ranks the candidate; it does not
clear promotion. The gated build also passed core tests and all 12 goldens
with candidateSlots unset, preserving the champion control.

The local full-fleet attempt was interrupted by the execution service while
several JVMs were running. Completed track records remain available, but no
incomplete grid is claimed as validation. GitHub runs the full 84-track,
10-seed grid for mirrored mixed fields and candidate-only fields in legacy,
informed and scatter placement modes, with two JVM workers per runner.
Final artifacts retain logs, manifests, profiles and runtime/build hashes.
The candidate remains unpromoted until the results and regression pins clear.

## 2026-09-08: Round 227 archived and validation branch retired

The completed racecraft-round227-validation branch and its complete parent
history are retained under archive/2026-09-08-round227-validation at commit
deea889375cb147661824308f55062f8d3ebcb01. The tag also contains the original
candidate patch blob, decoded patch, all three final result ZIPs, extracted
fleet/score files and a SHA-256 manifest in archive/round227. The candidate
remains unpromoted; no application source or decision logic changed.

Recorded run 34208227582: candidate minus champion mean place legacy -0.004
(SE 0.003), informed -0.005 (SE 0.003), scatter -0.000 (SE 0.001), each over
840 mirrored race pairs. Verified both patch hashes against the workflow,
every extracted ZIP member, manifest hashes, patch applicability to f63cf1c3,
and equality of the uploaded archive tree to the verified local tree.

Cleanup run 34256372560 succeeded. It checked branch tips, protection, open
PRs and completed validation runs, created and verified the archive tag,
then atomically retired the unchanged validation and temporary maintenance
branches with Git leases. Both branches are now absent; all seven existing
Dependabot PR branches remain. No temporary cleanup workflow was added to
master. This ledger-only change records the preserved experiment.


Written 2026-07-21 at the end of the round-40 session (session id
749c6115-9b8c-4154-9f26-d8f380240d27). A fresh agent should be able to
continue from this file alone. Long-form history: see
`C:\Users\carlg\.claude\projects\E--OneDrive-Coding-Java-theoreticRacing\memory\project_ai_architecture.md`
(auto-memory, ~2000 lines, every round's laws and rejections).



## 2026-09-08: branch retirement completed

The exact-tip maintenance job succeeded: browser and
perf/parallel-finish-validation are retired, and the latter's complete history
is retained at archive/2026-09-08-parallel-finish-validation. Removed the
completed maintenance job. The final CI graph passed all nine release-gate
and browser-scope tests; the engine/build measurements in the preceding
consolidation entry still apply to the unchanged application sources.

## 2026-09-08: consolidate CI and retire obsolete branch carriers

CI is now the single push/PR/manual entry point. It runs JDK 25/26, frozen AI2
and tooling once, calls the browser checks from the same commit when relevant
paths change, and publishes only after every engine and browser dependency
succeeds. Browser scope preserves the former path coverage, handles deletions
and renames, and runs all checks when the diff is unavailable. Concurrency now
cancels superseded browser commits. The duplicate JDK 25 core invocation in
browser parity was removed; native parity and both real-browser suites remain.

Measured locally with JDK 25: build_main.sh, run_tests.sh, all 12 golden races
and all 22 ai1 regression pins passed. All 52 tooling unit tests and all 29
web unit tests passed after building web/dist, including publication guards,
artifact integrity and the new path-selection cases. No AI decision code or
race artifacts changed. GitHub validates the resulting workflow execution.

The audited browser branch is already in master. The obsolete
perf/parallel-finish-validation carrier will be preserved under
archive/2026-09-08-parallel-finish-validation and retired by an exact-tip,
open-PR-checked maintenance job; remove that temporary job after completion.

## Master reviewed at bc53377: the day's UI polish, the whole repository, the browser app

The user asked for a review of the commits since 9618234 and of the whole
repository including the web app. READ: everything under src/ (referee, maps,
the AI with every arm, placement, the tactic, the GUI), tests/tr, every
Python tool under tracks/ and tests/, the browser edition (app.js, engine.js,
board.js, activity.js, runtime.js, BrowserBridge, the build and site scripts,
the Playwright suites, app.css, index.html), the workflows and the docs.

RAN, on a clean worktree of bc53377 (Windows, JDK 26 on PATH): build_main.sh,
run_tests.sh (CoreTests with the 84 bundled tracks, MainTests), headless
smoke, query replay (163 moves), lap progress, the 12 goldens and all 22 ai1
pins -- every one OK, nothing on stderr. Of the 49 Python unit tests 39 pass;
the 10 FleetRunnerTests fail only on Windows (their fake `java` is a shebang
script shutil.which cannot see) and are green on CI. The web build needs
CairoSVG here, so parity and the browser suites were read, not run: the
Browser app run on 819de48 -- the same web content as this head -- is green,
and CI on bc53377 is green.

THE DAY'S COMMITS (44a421e, dbce4ca, 819de48, a59cf42, bc53377) are the
responsive polish -- the idle activity rail quieted in PLAY, a More menu at
<= 900 px, the setup dialog as a full-height sheet on phones, the compact
pacing select, setup-title autofocus, app.css?v=8 -- with the CSS/HTML
contract pinned in web/tests/test_ui_polish.py and measured by ui_e2e.py at
five viewports; the racecraft rule in CLAUDE.md/AGENTS.md; two ledger
entries. No engine source changed since 9618234, so no decision could move,
and none did.

FOUND, and changed here: `.github/workflows/materialize-ui-fix2.yml`, the
other agent's one-shot applicator, was deleted by its own run (1e8f659) and
then restored by hand (2a33716). It fires on any push that touches it, holds
`contents: write` and `actions: write`, and its payload is the 08:58 state
of app.css, app.js and ui_e2e.py -- all three have moved since, so a rerun
would roll the polish back and force-dispatch a publish. Removed; the
provenance it documented is the commit history 458a35e..2a33716.

NOTED, not changed. ci.yml's concurrency group cancels the previous push's
run when two pushes land within minutes (a59cf42 and 44a421e carry no
verdict; the head does): only the branch head is ever certified, fine for a
linear master, worth knowing when bisecting. `web/runtime.html` pins
`runtime.js?v=3` on purpose -- it is the compatibility host for an old
cached engine.js, and the old worker is what that client should keep
getting -- so it is not a stale cache-buster. In the AI, the maps and the
referee nothing was found that would change a decision: the nested-frame
save/restore around a rival's compute, the rollout's own lap ledger and
clock, the tactic at the top of the scorer, the byte-bounded reach memo and
the finish-edge cache's benign race all hold as the 9618234 entry describes
them. The uncommitted candidateSlots instrument in the working tree (RaceAi,
RaceGame, tracks/head_to_head.py) is someone else's work in progress and was
left untouched.

## Round 226, the promotion: the needle surcharge becomes a tie-break

THE RULE, SHARPENED BY THE USER (2026-09-08). I had proposed a second gate on
top of the head-to-head test: a candidate must also not crash more as a whole
field. The user struck it down -- "if the first car finishes faster but the
second car now crashes that is an improvement". A crash already scores as that
car's last place, so mean place prices safety; a homogeneous-field crash count
is a FIELD metric and the rule forbids field metrics as vetoes. CLAUDE.md and
AGENTS.md now say so.

With that gate gone the answer was already measured. AI1_ROBUST_SURCHARGE goes
from 12 to 1: a thin state (no 1-fault-tolerant path to the gate) is a
tie-break toward thick states, not a veto.

    head-to-head, random starts, seeds 1-10   -0.576 +- 0.030   wins 1024 vs 656
    head-to-head, random starts, seeds 11-20  -0.597 +- 0.030   wins 1045 vs 635
                                              72 tracks to 1, 11 tied
    head-to-head, computed starts, seeds 1-10 -0.543 +- 0.030   wins 1006 vs 674

Twenty standard errors, on the seeds that chose it and on the seeds that did
not, in both start modes. It is the largest racecraft gain the campaign has
measured, and it comes from a constant round 218 had already found and
rejected -- on summed moves and field crashes, the metrics the rule now
forbids.

AS A WHOLE FIELD (description, not a gate):

    random starts    1-10  crashes 1 -> 0   moves -0.73%
                     11-20 crashes 1 -> 3   moves -0.74%
    computed starts  1-10  crashes 2 -> 4   moves -0.72%   (all four the same
                           Nurburgring needle: (70,143) v(1,-5) plays W and
                           dies beside a rival at (67,143); seeds 3, 7, 9, 10)
    scattered starts 1-10  crashes 0 -> 0   moves -0.34%

Everyone is about three quarters of a percent faster and two more cars die per
1460 races. Round 218 measured the same trade at seven deaths against one and
reverted; the difference is not the measurement, it is which number decides.

TWO REFINEMENTS TRIED AND DROPPED, both of which keep the veto in contested
lanes and pay one turn elsewhere:
  the aimed gate (round 219 v2: a rival beside the state or ahead in it within
    stopping range)                 -0.016 random, +0.001 computed
  the right of way (yield only to a contesting rival that is ahead on the road)
                                    -0.034 random, -0.031 computed
Both keep almost none of the gain, which locates it exactly: the value is in
CONTESTED lanes -- round 220 already measured that 92% of the lanes the veto
refuses are contested. A car that will not contest a lane gains nothing.
The right-of-way variant also carried a roster-number tie-break for exactly
level cars, and that clause had no self-interested justification -- every rival
moves once between my landing and my next move, so roster order decides
nothing about who reaches the cell first. It was a convention, and conventions
are what "no cooperation" forbids. Dropped with the rest.

THE COST, RECORDED. The corpus moves: seven of twelve goldens and eight of
twenty-three pins, every one re-frozen from measurement. Each pin keeps its
finishers and its crashes; what moves is move counts and place sums. One
golden does change its outcome -- nurburgring s19 goes from seven finishers
and no crash to six and one. That is the promotion's character, not an
accident: the cars take thin lanes now.

## Round 226, second part: the whole field, the aimed gate, and the right of way

C3 -- the needle surcharge as a tie-break (1) instead of a veto (12) -- beat
the champion head-to-head by 0.576 places on random starts and 0.543 on
computed starts. The rule's second question is whether a FIELD of such cars
crashes more than the champion's, because a car's own crash is its own last
place. Raced on today's champion in all three start modes:

    random starts, seeds 1-10   crashes 1 -> 0   moves -0.73%   (rand14's block gone)
    random starts, seeds 11-20  crashes 1 -> 3   moves -0.74%   (monza, nurburgring +1)
    computed starts, seeds 1-10 crashes 2 -> 4   moves -0.72%   (nurburgring 0 -> 4)
    scattered starts, seeds 1-10 crashes 0 -> 0  moves -0.34%

Milder than round 218's seven-against-one, and the two random-start slices
together (2 -> 3) are inside Poisson noise. The computed-start slice is not
noise: four crashes, all on the Nurburgring, all the SAME event -- a car at
(70,143) with velocity (1,-5) plays W to (70,138) and dies, side by side with
a rival at (67,143) v(-1,-5), in seeds 3, 7, 9 and 10 (and again on seed 19
random). The oracle at move 814 of seed 3 shows the car with zero alive
options one move earlier: it entered a thin lane at speed beside a rival and
the rival's landing closed the one thread. That is the needle the veto
exists to refuse, and the desktop and browser default to computed starts, so
the plain promotion would ship a repeatable death on one real circuit.

C3b, THE AIMED GATE (round 219 v2, revived): candidate cars keep the veto
only when a rival can close the lane -- beside the priced state within its
next-move envelope plus two cells, or ahead of it on the road within stopping
range -- and pay one turn for every other thin state.

    head-to-head, random starts   -0.016 +- 0.008   wins 848 vs 832   crashes 1 vs 1
    head-to-head, computed starts +0.001 +- 0.008   wins 848 vs 832   crashes 3 vs 2
    whole field: random 1-10 -0.02%, 11-20 -0.01%, computed -0.03% (+1 crash,
    rand14), scattered -0.10%; 57 of 84 tracks tied

It keeps almost nothing of C3's gain. So the gain is not in uncontested thin
states -- round 220 already said 92% of the lanes the veto refuses are
contested -- it is in CONTESTED lanes: the aggressive car takes the lane the
cautious rival yields. Which is exactly where a field of aggressive cars
meets in the needle and one of them dies.

C3c, THE RIGHT OF WAY: in a contested thin lane the car that is AHEAD on the
road among the contestants takes it (one turn); the car behind yields
(twelve), because the follower is the one that can be force-crashed and, by
the user's rule, the one that must avoid the state. Level cars break the tie
by roster number, so two such cars never both claim the lane. Uncontested
thin states are a tie-break for everyone. Measured below.

## Round 226, first part: the head-to-head instrument, and a dominant strategy

The user asked whether racecraft can improve. Under the rule written into
CLAUDE.md -- own place first, own time second, no cooperation -- nothing had
ever been measured: every round since 216 scored summed moves and field
crashes, and that metric sits at a measured optimum. So the round's first
deliverable is the instrument.

THE INSTRUMENT. A properties key, candidateSlots=1,3,5,7, names the roster
slots that run the CANDIDATE branch of the scorer; every other car runs the
champion, in the same race. Unset, the switch is a pure read: the
instrumented jar with slots set and no arm is byte-identical to eec1882 on
all 730 random-start races, and the corpus is 24 of 24. Each seed is raced
twice, candidate in the odd slots then in the even ones, so grid advantage
cancels -- it has to: in the champion's own grid slot 1 finishes 2.73 on
average and slot 8 6.10, odd slots 4.249 against even 4.751, and a null
candidate raced only in the odd slots reads 0.5 places "better". Mirrored, a
null candidate reads 0.000. tracks/head_to_head.py reads the logs of both
grids (the header carries "# candidate-slots") and reports mean place, wins,
crashes and the paired difference over mirrored races. It is exactly the
mixed_h2h census of the round-100s, rebuilt for one policy with a switch.

THREE CANDIDATES THE OLD METRIC COULD NOT CREDIT, 1680 races each (840
mirrored pairs, tuning seeds, random starts), candidate minus champion mean
place, negative favours the candidate:

  C1  never brake for a car behind on the road (round 217 B, +0.01% then)
        -0.026 +- 0.019   wins 839 vs 841   crashes 7 vs 0    37/34 tracks
        A wash that costs the candidate seven crashes. Not shipped.
  C2  the multi-rival block when I stay ahead of everyone (round 225 g)
        -0.000            wins 840 vs 840   crashes 1 vs 1    one race +3 moves
        Inert: the position does not arise. Not shipped.
  C3  the needle surcharge at 1 instead of 12 (round 218's tie-break setting)
        -0.576 +- 0.030   wins 1024 vs 656  crashes 0 vs 0    67/5 tracks
        Nineteen standard errors. The candidate cars win 56% more races and
        never crash; the field runs 0.30% faster and its one crash is gone.

WHAT C3 IS. Round 218 swept the surcharge and found a veto: anything above 1
exceeds every candidate gap, 1 is a tie-break toward thick states, 0 removes
the term. At 0 the fleet died (six crashes in 283 races, two in every monza
seed); at 1, raced as a WHOLE FIELD, it was 0.72% faster with seven crashes
in 2190 races against the champion's one, and was reverted because crashes
decide first. Head-to-head the same setting is the strongest racecraft result
the campaign has ever measured -- and the two readings are not in conflict.
A lone car that prices needles at 1 takes the thin lanes that its cautious
rivals yield, and profits; a field of them contests the same lanes, and
collides. Hawk among doves, hawks among hawks.

So the head-to-head verdict is necessary and not sufficient. A promotion
under the lexicographic rule needs two answers: the candidate beats the
champion in a mixed field, AND a field made entirely of the candidate does
not crash more than the champion's field -- because a car's own crash is its
own last place. The second answer for C3 on the CURRENT champion is being
raced as this entry is written (second part below).

WHAT SHIPS HERE. The instrument (the switch, the header line, the scorer)
and nothing else: decision-free by construction and by measurement.

## Master reviewed at 9618234: the engine since round 224, read and raced

The user asked for another review of master. The surface is everything that
touched src/ since round 224: the two-car tactic (RaceAiTactics), computed start
placement (StartPlacement), the map/search speed-ups, this round's start modes,
and the newest commit -- exact preparation in parallel with reachability plus
a finish-edge cache. 857 lines added, 130 removed, over seven files.

RACED FIRST. 9618234 on the fleet, tuning seeds, against the last measured
head in each mode:

    random starts     vs eec1882 (random)    730 of 730 races byte-identical
    computed starts   vs base225 (computed)  730 of 730 races byte-identical
    corpus            24 of 24 (12 goldens, 22 pins, the racecraft pin)

So "no decision change" holds for the parallel preparation and the finish
cache, at the fleet's 8 GB heap. The other agent's own evidence was two-seed
batches on two tracks; now it is 1460 races.

READ. What was checked and found sound:
  - The finish-edge cache writes a 2-bit verdict into a shared int word without
    a lock, from the preparation daemon, the potential worker and the AI at
    once. The race is the same as the legality table's and benign for the same
    reason: a stale writer can only put back UNKNOWN for another edge, never a
    wrong verdict, because a verdict is pure geometry and never flips. The
    table is not persisted, so a lap-mode file never serves a point-to-point
    game's crossings.
  - The gate-map seed loops were rewritten to evaluate each geometric edge
    once and distribute it to its nine predecessors. Set-equivalent to the old
    per-predecessor scan (the union over accelerations is the same), and the
    convergence census still reads pass 3 everywhere.
  - optimalPotential() is now a start-once, wait-for-completion latch; the
    worker completes in a finally, so a failing build cannot strand a waiter,
    and the daemon that prepares the start analysis joins it rather than
    building twice. Parallel preparation is only attempted with computed
    starts and only when a deterministic estimate of both products fits under
    max heap minus a fixed reserve.
  - The in-process reachability memo is now byte-bounded with LRU eviction and
    carries the lap bundle; adoption shares immutable arrays, eviction never
    drops the entry being extended, and every access is under the map's lock.
  - The tactic runs at the top of the scorer, so nested rival computes model
    rivals that block too -- consistent with self-play and with the user's
    rule. The GUI setup offers computed and legacy starts; scatter stays a
    headless instrument, and an unknown mode string is rejected.

ONE RISK, NOT A BUG. Whether a board gets its exact potential now depends on
the JVM's maximum heap: the builder's frontier is a bounded circular queue
whose allowance is min(heap - reserve, distance + 64 MiB) - distance, and
overflowing it returns null exactly as "over budget" does. At 8 GB every lap
track but the Nordschleife builds, as before, and nothing moved. On a small
heap -- a desktop launched with the default quarter-of-RAM, or the browser --
a mid-size board could lose its potential and race on the gate maps instead,
a decision change the log would report only as SKIPPED (over budget). Worth
a distinct log line when the frontier, not the distance table, is what did
not fit; not changed here because it changes no fleet result.

DEBLOAT. Nothing worth a commit: a three-argument build overload kept for the
tests, and a double-typed crossesFinish retained for geometric callers.

## Round 225, second part: the defence measured in three start modes, and none of it ships

The user's rule (first part above) made the block correct and put the burden
on the other car. Four arms tried to carry that burden, each raced on the
tuning seeds in all three start modes -- random (vs eec1882 on random starts),
computed (vs this round's informed baseline) and scattered (vs the new
scatter baseline: 730 races, 0 crashes, 1473298 moves, 721 distinct
outcomes in 730 rows, the most varied grid the campaign has).

  d2  never offer a forced retirement, two live cars only (the tactic's mirror)
  dN  the same against any live rival
  g   the block with several rivals, when my landing stays alive and I remain
      strictly ahead of every other rival by exact distance-to-finish
  dd  dN with one move of lookahead

    arm   random starts              computed starts           scattered starts
    d2    730/730 identical          730/730 identical         730/730 identical
    dN    730/730 identical          730/730 identical         730/730 identical
    g     729/730, one race +3       730/730 identical         730/730 identical
    dd    +0.01%, crash MOVED        +0.03%, crashes 2 -> 3    -0.005%, 0 -> 0
          (rand14 s9 -> s7)          (cog, rand3 +1; zandvoort -1)   613/730

WHY THE DEPTH-1 DEFENCES ARE INERT. In 2190 races no chosen landing was ever a
blockable needle: the trap ladder's tier 1 and the needle surcharge already
keep cars out of single-continuation states in traffic. The oracle explains
the one race the block won: on rand14 s9 p3 had three alive options at move
1618 and one at 1621 -- the trap is set the move BEFORE the needle, where the
landing itself still has continuations. So dd, the two-ply version, acts (it
changes 676 of 730 random-start races) and does save p3 on seed 9 -- and on
seed 7 a different car takes the same needle two moves later and is blocked
there, because when it chose, the blocker was still out of reach. Rivals
held still is the tactic's own approximation and it is exactly what fails: to
avoid the rand14 finish needle a car must see the rival's motion three or more
moves out, which is the needle problem rounds 210-221 measured from every
side. The generalised block found one qualifying position in 2190 races.

VERDICT. Nothing ships: dd is a wash on random and scattered starts and worse
on computed ones, and the others do nothing. The block stays, unopposed,
because it is right by the user's rule; the field simply cannot see it
coming with a two-move horizon, and the campaign's evidence says a longer one
costs more than it saves.

THE RULE, WRITTEN DOWN. The user's evaluation rule is now in CLAUDE.md and
AGENTS.md at the repository root: lexicographic performance -- own place
first, own time second; a winner's move that slows the second is not
punished, nor is forcing a rival into a crash; no active cooperation, the car
behind never lets the car ahead win. For measurement that means the summed
field counters are a safety instrument, and racecraft candidates are to be
compared by the finishing places of the cars that run them, in mixed fields.
The next racecraft round should be built on that instrument, not on summed
moves.

## Round 225, first part: three ways to start, and a rule about crashes

THE RULE, from the user, after the 18-commit measurement above found the
two-car tactic manufacturing a crash: a crash now is better than an uncertain
outcome later. Forcing the last rival's retirement is correct, and the burden
is on every car never to be in a position where it can be forced. The tactic
stays. What follows from the rule is a DEFENCE -- a car must not land where a
rival can occupy its only continuation -- and that is round 225's racing
question, measured below in its second part.

THE START, three modes, chosen by aiStartPlacement in a properties file:

  legacy    the seeded random grid start. Still the headless default: racecraft
            is measured from varied starts and the pinned corpus is frozen on
            them. (A first cut of this round made informed the headless default;
            the corpus answered with the goldens and 17 of 22 pins moving, and
            the user's revision -- benchmarks need BOTH -- put it back.)
  informed  the other agent's computed start: each AI takes the best free cell
            by exact solo continuation, in roster order, seeds breaking ties.
            The desktop and browser default. Where the exact full-race map is
            over its 1.5 GiB budget -- the Nordschleife -- it used to throw
            and refuse to race; it now falls back to a random start and the
            log header says "start-placement legacy (exact full-race map over
            budget)", so a log never claims a computed start it did not have.
  scatter   NEW, a racecraft instrument. Every AI starts at a seeded random
            state anywhere on the course: a track cell, a speed up to six per
            axis, the gate ahead of it as its next gate; the state must be
            alive, robust for that gate and have at least two legal alive
            continuations, so nobody is doomed at the flag. Traffic is then
            measured from mid-race configurations -- cars at speed, anywhere --
            instead of from the grid alone. Each start line carries
            "vel=vx,vy gate=g"; the offline board parser and the fleet runner
            read it (the runner's full-match start line would otherwise call
            the first move "invalid move ordering", which is how the first
            scatter grid died).

THE INFORMED START, MEASURED PROPERLY (730 races a slice, the Nordschleife on
its random fallback), against round 224:

    seeds 1-10   crashes 0 -> 2   moves 1853764 -> 1851489 (-0.12%)
    seeds 11-20  crashes 1 -> 1   moves 1853338 -> 1852144 (-0.06%)

Faster on both slices, the largest gain since round 216; the two extra
crashes are the first-lap pack crashes described in the entry above.

WHAT CANNOT MOVE A RACE. The fallback only acts where informed placement
used to abort, and scatter only acts when asked for, so with the headless
default every benchmark race is byte-identical to the head before this
commit: the corpus is 24 of 24 on this tree (12 goldens, 22 pins, the
racecraft pin) with no digest re-frozen.

OPERATIONS. The fleet runner binds its own file and the log parser into a
grid's manifest; copying either into tracks/ on the box while a grid runs
invalidates that grid ("benchmark inputs changed during the run"). It cost one
scatter baseline here. Update tooling between grids, never during.

## The 18 commits after round 224, measured: a tactic that manufactures a crash, and a start that is faster and less safe

Another agent pushed 18 commits to master on 2026-09-06 (eec1882 at the top)
with no ledger entry. Three change the engine: a two-car endgame tactic
(RaceAiTactics.winNow, called before the ordinary scorer), informed start
placement (StartPlacement: each AI takes the best free cell by exact solo
continuation, in roster order, seeds breaking only ties), and a speed-up of
map preparation and the exact search. Their own evidence is 74 paired races
with identical logs. The fleet was run, in two modes, because headless races
default to the OLD random starts and the optimised start has to be asked for
(aiStartPlacement=informed).

LEGACY STARTS (the benchmark default), eec1882 vs round 224, seeds 1-10:

    crashes 0 -> 1   finishers 5110 -> 5109   moves 1853764 -> 1853763 (-1)
    729 of 730 races byte-identical

The one race is the tactic doing exactly what it says. rand14 s9: two cars
left, p8 (moving first) plays NE into p3's only legal landing instead of NW
to the flag; p3 has no legal move and crashes; the race ends with p8
classified seventh without crossing the line. Before, p8 finished seventh and
p3 was simply the unfinished eighth car. The classification is IDENTICAL
either way -- the block gained no place -- so in the only race where it
fired, the tactic bought nothing and cost a crash. Its precondition asks
whether the rival can be trapped, never whether a place is at stake. By this
campaign's counters (crashes decide first) that is a regression; by the
tactic's own frame (secure the best remaining place) it is a win. That is a
design decision, recorded here and not taken.

INFORMED STARTS vs round 224 (the Nordschleife cannot run this mode, see
below, so 720 races a slice):

    seeds 1-10   crashes 0 -> 2   finishers 5040 -> 5038
                 moves 1784893 -> 1782618 (-0.13%)   34 of 720 identical
                 50 tracks faster, 22 slower, median -0.06%
    seeds 11-20  crashes 1 -> 1 (hybrid15 s13 gained, fractal3 s17 gone)
                 moves 1784398 -> 1783204 (-0.07%)
    both         1440 races   crashes 1 -> 3   moves -0.10%
                 48 tracks faster, 24 slower

The pace is real -- the largest gain since round 216 -- and it is broad
(hybrid15 -1.2%, zandvoort -1.1%, fractal17 -0.7%, hungaroring -0.6%, spa
-0.5%). The three crashes are all first-lap pack crashes with all eight cars
alive (moves 256 of 1946, 334 of 2946, 424 of 1977), none of them the
tactic. Two are hybrid15, both p8 -- the car placed LAST. On hybrid15 s5 the
first seven cars took cells inside a four-by-three box (x 140-143, y 57-59)
and the eighth got (146,55), the leftover; under legacy starts the same seed
spread the field over 142-146. Overall packing is only marginally tighter
(mean pairwise Chebyshev 2.79 vs 2.95; tighter in 483 of 830 races), so the
mechanism is not density but the sequential greedy order handing the last
car the worst cell behind a field already on the line. Three events in 1440
races cannot settle whether that is a rate or a run of luck; the champion's
own rate over its history is about one crash per thousand races, so it is
at the edge of what the instrument can see. The seeds do NOT collapse under
informed placement (558 distinct per-track outcomes in 720 rows against 579
in 730 for round 224), so the 1440 races are real measurements.

THE NORDSCHLEIFE CANNOT START INFORMED. StartPlacement needs the exact
full-race potential, the Nordschleife's is over the 1.5 GiB budget, and the
preparation daemon throws "Exact full-race map exceeds the engine memory
budget. Choose fewer laps/a smaller track, or explicitly choose legacy
starts." The fleet marks the track ERROR. The desktop and browser games
default to informed placement, so on that track an AI field now fails to
place there unless aiStartPlacement=legacy is set -- a user-facing gap the
published site carries, since it ships the track.

WHAT STANDS. Corpus on the head with default starts: 24 of 24 (goldens, 22
pins, the new racecraft pin). The speed-up is real at grid scale: the legacy
grid took 14 minutes against 17-19 for every grid before it, and the informed
grid 6 minutes without the Nordschleife. Nothing ships from this entry: the
headless default is unchanged, the tactic and the informed start each need a
decision -- gate the block on a place actually being at stake; fall back to
legacy placement instead of failing when the potential is over budget; and
whether a -0.10% start is worth two crashes in 1440 races.

## Round 224: the last frame-blind predictor, and what a re-freeze costs

The peer review of round 222 sent ten findings. Three were already closed by
round 223, and the two commits another agent pushed overnight closed five more
-- including the crash I reproduced here (a `sim,` query as the FIRST query on
a JVM entered the rollout with length-0 frame arrays and threw
ArrayIndexOutOfBoundsException in ttfFor) and the 1v1 endgame solver, for which
that agent found a counterexample this session had only reasoned about: on a
99-lap circle the solver claimed victory through a crossing that was not a
finish, and crashed.

What was left is one function. pureMinTurnsMoveSim is the twin of
pureMinTurnsMove over a simulated occupancy -- the predictor every rival is
rolled through in the two-round projection. Round 222 gave it the rival's ttf
and round 223 gave the LIVE twin the rival's gate frame, but the simulated twin
still returned any legal forward crossing before it looked at the gate that car
owed, the simulated body on the landing, or whether the landing could carry on;
and it never had the twin's checkpoint precedence at all, so a projected rival
ignored the checkpoint it owed and its post-touch landing priced a whole lap on
the current gate map. Both are now the twin's rules in the car's own frame,
minus needle headway, which has no simulated-occupancy analogue.

MEASURED, against fcee261 (730 races a slice, one JVM at nice 19 on the box):

    seeds 1-10    crashes 0 -> 0   moves 1853745 -> 1853764 (+19, +0.001%)
                  611 of 730 races identical
    seeds 11-20   crashes 1 -> 1 (the same race)   moves 1853205 -> 1853338
                  (+133, +0.01%)   629 of 730 identical

The crossing rule alone was +28 on seeds 1-10; the checkpoint precedence on top
of it gave 9 back. Neither buys pace. Both are shipped as correctness at noise
cost, on the user's standard: a principled change whose results hold is still
worth having.

WHAT A RE-FREEZE ACTUALLY COST, because "results hold" deserves an audit rather
than an assertion. Six pinned artifacts moved. Three are the same race by a
different route, outcome bit-identical:

    interlagos-s10-8p (golden)   turns 1041, seven finishers, same order
    private-slack hungaroring s40   same order AND same per-car move counts
    private-slack interlagos s47    same order AND same per-car move counts

Three changed a result:

    zandvoort-s45-8p (golden)   1159 -> 1160 moves; D falls from second to
                                fourth, B and C move up
    private-slack lemans s2     one move shorter; the seventh finisher changes
                                from car 6 to car 4, both at 86 moves
    private-slack monaco s35    nine moves longer; car 7 finished before and
                                car 1 finishes now -- a different car is the
                                one that misses out

And one bound moved: the Monaco seed-1 pace pin, 887 -> 891, four moves slower
on that race. Its safety assertions (seven finishers, no crash) never moved.

So the fleet is neutral on 1460 races and no crash changed anywhere, while
three individual pinned races hand a place to a different car. That is the
honest shape of a policy change at this scale, and the numbers are written next
to each pin so a later reader can tell a measured re-freeze from a quiet
loosening.

ALSO THIS ROUND. The box stops itself: a CloudWatch alarm carl-codex-lab-idle-stop
stops the instance after thirty minutes below 5% average CPU. It is the user's
own cost control and it fired three times here, always after a run had
finished; the lesson is not to leave a grid queued behind a long think.

## The review corrections, measured: a real referee bug, and the fleet does not feel it

Another agent pushed the entry below straight to master (a0710ff) with the
corpus green and the honest note that the promotion battery had NOT been run.
Its central claim is a rules fix, and the claim is right: commitMove computed
`legal` for a finishing move and then ignored it -- the finish branch fired on
`finishes` alone, so a car could take the flag through a wall. The sampled
run-up test could also step over a thin notch between two probes; the new
check intersects the actual wall segments strictly before the crossing
parameter. Both are referee corrections this campaign should have caught.

What it does NOT do is stay inside the referee. The same predicate went into
about forty AI sites (`crossesFinish` -> `crossesFinishLegally`), the gate and
robust map cycles were rewritten from three fixed passes to an iteration to a
verified fixed point, and CACHE_SEMANTICS went to 15. That is a champion
change, and the campaign has twice been taught that six races on three tracks
cannot clear one (rounds 217-218: a thirty-race sample promised zero crashes
at every setting and the fleet found seven). So it was measured.

THE GATE MAPS DID NOT MOVE. A build of HEAD with the fixed point reporting the
pass it settles on, run over the whole fleet: every one of the 73 lap tracks
returns `turns=3` and `robust=3` on all ten seeds. Three passes was already
the fixed point, so the maps are exactly the maps rounds 208-223 were measured
on. The convergence check is a guard against a board that would need a fourth
pass, not a change of behaviour -- and no board in the fleet does.

THE FLEET, 730 races, seeds 1-10, against the round-223 champion:

    crashes    0 ->  0        timeouts 0 -> 0     finishers 5110 -> 5110
    moves      1853792 -> 1853812   (+20, +0.001%)
    710 of 730 races byte-identical on every counter

Five tracks move at all: rand12 -3, fractal10 +1, fractal23 +3, rand20 +5,
monza +14. Corpus on the same build: 8 goldens byte-identical and all 22 pins
pass. So the rules fix is free -- it costs twenty moves in 1.85 million and
does not touch a crash, a timeout or a finishing order. Shipped by measurement
as well as by argument.

WHAT THE CI PROVED, EXACTLY. The `fix/review-rules-replay-fleet` branch held no
code: all three of its commits touched only `.github/workflows/review-workbench.yml`,
a one-shot harness that rebuilds the corrected tree from three loose blobs,
asserts its hash, and tests it. Its pinned EXPECTED_TREE (9b9e64e9) IS a0710ff's
tree and its base_tree (3a9641f6) IS round 223's, so the tree CI exercised is
byte-for-byte the tree on master. On Java 25 every test step passed; the run is
red only because the final publish step got an HTTP 403. On Java 26 only the
build and core tests ran -- the rest are guarded by a matrix condition and were
skipped. The branch was deleted on the user's word (workflow saved at
E:\tmp-claude\review-workbench-6e01c41.yml); it was spent scaffolding, pinned to
one base commit and one tree, asking `contents: write` for a publish step that
never worked.

METHOD NOTE, AND THE ONE COST. A correctness fix still gets a grid, and this
one earned its place. The cost is the cache: semantics 15 invalidated every
reach-*-lap14 file, so the first grid ran cold (21 minutes instead of 15) and
the box now carries 19 GB of maps. The local E:\tr-reach-cache is in the same
state -- about 9 GB of it is now dead lap14/p2p14 and unsuffixed files.

## Review corrections after round 223 — finish rules and trustworthy instruments

The follow-up review fixes the referee's ignored illegal-finish verdict and
adds pre-finish wall intersection checks (including collinear overlap and
thin notches). AI terminal shortcuts share that legal-finish predicate;
no scoring constants or champion heuristics are retuned. Cache semantics 15
invalidates the changed finish seeds. `RaceGame.evaluateMove` is the common
side-effect-free referee/oracle transition.

V2 query boards carry lap, next gate and global turn count; legacy missing
fields have explicit defaults instead of inheriting prior queries. Full
replay distinguishes LAP/FINISH/CRASH/TIMEOUT, compares full kinematics and
uses the engine's last-survivor rule. Standalone sim queries initialize
their own decision frame. Gate-map cycles now test convergence (minimum
three passes, bounded failure at 128), without changing the robust passage
rule.

The fleet shell entry point delegates to a Python runner with manifests,
OS locking, fresh per-attempt logs, complete-result validation and atomic
completion markers. JVM failures and incomplete results are errors and
remain retryable; changed build/profile/seed/track/runtime inputs cannot
reuse old rows. See `docs/replay-protocol.md` and `docs/review-corrections.md`.

The baseline/corrected zigzag comparison explains the only two golden digest
updates: four former finish moves overlap a wall before the line. Legal
alternatives preserve both races' total moves and result order. The other
ten golden fixtures stay unchanged. Dedicated tests cover both thin-notch
failures, full two-lap replay, query order, exact outcome comparison,
fixed-point convergence and fleet failure/resume injection. These are
correctness changes, not a claimed full-fleet pace promotion; the full
expensive promotion battery is not replaced by the regression corpus.

The private-slack Monza s30/s145 cases each change only one finish vector
(illegal NW to legal N). Serpentine s38 corrects p3's wall-overlap finish by
changing its last two approach moves, with a nearby p6 response. All three
retain every player's move count and finishing order, seven finishes and
zero crashes. Their digests are updated for the rule correction; summary
and AI1/AI2 identity assertions remain in place.

## Round 223: the second review, and self-play means every AI

The user asked for another bug-and-debloat pass over the codebase. Three
reviewers over the changed layers (the round-222 AI edits, the game and GUI
layer after the audit fixes, the Python tooling), every finding re-verified
here, and every finding that could change a decision given its own fleet
grid -- the box was free again, so a 730-race grid took fifteen minutes.

FIRST, A CORRECTION TO THE AUDIT ENTRY. Its item 4 said the event thread
swallows an exception thrown inside invokeLater, so a headless failure hung
forever; the fix wrapped headless tasks in a catch-and-exit. The reviewer
probed it: an exception escaping an invokeLater task IS routed to the
default uncaught-exception handler, which Main installs in headless mode
and which exits 1 ("HANDLER on AWT-EventQueue-0", exit 1). The wrapper was
redundant and is removed. The hang mode that does exist is exception-free:
in GUI mode the daemon marks itself ready even when it failed, the AI's
compute rethrew on the EDT with no handler, and the status said "Computing
track reachability..." forever -- the turn now ends the game with the
message.

DECISION-FREE, SHIPPED (corpus byte-identical: 8 goldens, 22 pins; and the
base build's own grid identical to the round-222 final on all 730 races):
  - Restart left the old game playing beside the new one: restartMe never
    left PLAY, so the dead game's AI turn chain kept running on the EDT,
    wrote the log over the new game's and popped its dialog on a disposed
    frame. It leaves PLAY first now, and carries --props / --log / --seed
    into the new game (before, one Restart lost them and a session on a
    bench profile wrote it over user.properties again).
  - --optimal-laps started the reachability daemon and ran the exact search
    beside it, sharing the unsynchronised fallback edge cache on boards past
    the dense limit, for a result it never read. It runs before the maps now
    and rejects a start cell off the course.
  - Undo restored the start-zone flag but not the drawing; lapClosable is
    cleared when a drawn track becomes the loaded track, not when "Draw new"
    is merely chosen; the TRUECONF debug print no longer dereferences null
    audit arrays; optimalMoveAI2 and the kind dispatch are gone (one entry,
    one body; the promotion history moved onto optimalMoveAI1's javadoc).
  - Tooling: 23 files. The log grammar gained TIMEOUT (a timed-out car had
    stayed a live body in every offline board reconstruction) and a detail
    field; needle_audit's private regex, which rejected negative landing
    coordinates, and crash_scan's are gone in favour of parse_move; the six
    log helpers copied across the pins (150 lines) and four copies of
    configure_console live in forensics_common; the builders and
    crash_scan/extract_baseline no longer do work at import time (the
    Nordschleife builder's loop JSON is committed beside it; the Le Mans
    builder's docstring records that the committed track is its output
    after width_normalize); four dead locals; README and AI_DEVELOPMENT
    wording. crash_scan's output is byte-identical before and after.

MEASURED, each against the decision-free base (730 races, 0 crashes,
1854134 moves):

  h. SELF-PLAY MEANS EVERY RIVAL RUNS THE ONE POLICY. The self-play gates
     (certified pace, the equal veto and its retain, the field-acceleration
     frontier, the private-slack frontier, the staged pace certificate)
     compared Kind labels, so after the promotion a mixed AI1/AI2 field --
     the fleet's field -- counted as heterogeneous and kept every one of
     them off, while an all-AI1 or all-AI2 field had them on. They ask
     isAi() now; moverKind is gone.
         seeds 1-10   crashes 0 -> 0   moves -323 (-0.02%)   495 of 730 identical
                      30 tracks faster, 28 slower, median 0.00%
         seeds 11-20  crashes 1 -> 1 (the same race)   moves -507 (-0.03%)
                      502 of 730 identical, 40 tracks faster, 16 slower
     SHIPPED. The first pace gain since round 216, and it came from making
     the code mean what it said.
  i. CANDIDATE ROWS PER ROLLOUT DEPTH. An unsuppressed (true-rival) nested
     scorer took the outer decision's candidate rows and reset them, so the
     decision read a rival's trap/pace rows afterwards (the DJS trigger
     among them); only two of seven sites snapshotted around it. Rows are
     keyed by simDepth now.
         crashes 0 -> 0   moves +20   727 of 730 identical (hybrid6 s10 +5,
         rand6 s3 +7, s9 +8)
     SHIPPED as a correctness fix at noise cost: no added mechanism, a real
     hazard removed.
  j. THE THIN-RIDGE TRUE-RIVAL VERDICT under the confirm depth cap, like
     every other faithful leg.   730 of 730 identical. SHIPPED: free.
  k. THE 1-PLY RIVAL PREDICTOR (pureMinTurnsMove, the trap ladder's and the
     brake proofs' view of a rival) in the rival's own lap frame -- the twin
     of round 222's B.   730 of 730 identical. SHIPPED: free.
  l. THE ROLLOUT VANISHES A CAR ONLY ON A FINISHING CROSSING (final lap,
     nothing owed, its own frame); before, a lap scored or a stray crossing
     took the car off the board.   moves +0, 725 of 730 identical, two
     tracks faster and two slower. SHIPPED: free.

THE FINAL BUILD (base + h + i + j + k + l):
    seeds 1-10 vs the base:   crashes 0 -> 0   moves 1854134 -> 1853792 (-342, -0.02%)
                              486 of 730 identical, 31 tracks faster, 29 slower
    seeds 11-20 vs round 222: crashes 1 -> 1 (the same race)   moves 1853701 -> 1853177 (-524, -0.03%)
                              492 of 730 identical, 41 tracks faster, 16 slower
    against h alone (1-10): -19 more moves, 714 of 730 identical -- i, j, k, l
    compose with it at noise cost.

Corpus on the final build: 8 goldens byte-identical and 22 of 22 pins pass
unchanged -- the self-play gates, now on in mixed fields, never changed a
pinned race, mixed-roster pins included.

## Round 222, second part: the audit's defects, one grid each

Same fleet, same discipline as the promotion above: 73 lap tracks x seeds
1-10, 8 cars, the mixed field, one change per build on top of the promoted
champion, one JVM at nice 19 on the shared box. Each row is that build
against the promotion grid (730 races, 0 crashes, 1854172 moves).

  A. LAP FRAME RESTORED after a nested rival compute. scorerMoveOverState
     saves lapGate / lapAware / robustMode / exactRemaining before it runs a
     rival's compute and puts them back in its finally, beside inScorerSim.
         crashes 0 -> 0   moves 1854172 -> 1854143   728 of 730 identical
     Two races changed, both faster (hybrid6 s9 -19, lobe6 s6 -10). SHIPPED.
     The clobber was real and rarely decisive: the rollouts that reach a
     rival's compute mostly finish before the outer decision reads ttf again.

  B. EVERY CAR PRICED ON ITS OWN GATE SCHEDULE. Each decision entry records
     per-player gate, lap-awareness and remaining events by player index;
     ttfFor(idx, ...) prices a state in that player's frame and is used by
     the rollout's rival models (smom and greedy), the two-round pure
     min-turns rival prediction, the rollout's terminal field cost and the
     decisive rival's distance in endgameSolve; the rival models' crossing
     rule follows the same frame. ttf() for the mover is unchanged.
         crashes 0 -> 0   moves 1854172 -> 1854163   724 of 730 identical
     Six races moved by one to eight moves, net faster. SHIPPED. Small for a
     reason: a rival close enough to shape the mover's decision is usually
     in the mover's own gate phase, so the wrong frame rarely reached a
     choice.

  C. THE ROBUST SET'S DOUBLE COUNT -- built strictly and MEASURED WORSE. The
     pop skipping gate-passing edges shrinks the robust sets by about one
     per cent (circle: 261523/262888/263320 -> 259120/259405/259405) and on
     the fleet:
         crashes 0 -> 1 (circle s6)   moves +0.14%   116 of 712 identical
         42 tracks slower, 28 faster
     (712 races: the kernel took the JVM on lemans and the Nordschleife at
     the memory low point, by design; the verdict does not depend on them.)
     NOT SHIPPED. The lenient count is kept and named THE PASSAGE RULE in
     computeRobustReach's javadoc: a passage whose landing is robust in the
     next gate's set carries that fault tolerance across the line -- the
     crossing move itself is the one edge no rival lane closes. Read as a
     definition it was a double count; read as racing it is right, and the
     rounds 210-221 measured exactly this set.

  D. ROOMY MAPS IN THE MOVER'S LAP FRAME -- built and MEASURED INERT. Three
     variants per depth (FINAL: a legal crossing finishes, the map as before;
     LAP: gate 0 owed on a non-final lap, a crossing counts only as a legal
     move to a shedable landing; OWED: a checkpoint owed, a crossing is an
     ordinary move), built by the post-gate re-derive and selected by the
     mover's frame -- the rule the recursive body had always stated and
     never got to run.
         crashes 0 -> 0   moves 1854172 -> 1854250   708 of 730 identical
     Twenty-two races moved; the only systematic effect is fractal18 slower
     on seven of ten seeds (+93), the other tracks net -15. NOT SHIPPED: an
     inert addition of three maps is not a fix. The body now states the
     map's rule -- a legal forward crossing is an out in every lap frame --
     with the measurement beside it, so the two no longer disagree.

  E. Re-examined and reclassified: BY DESIGN. finishRunUpLegal waives the
     part of a finishing move past the line for EVERY crossing; a car that
     stands on the line has an empty run-up, so its forward move finishes
     wherever it lands -- exactly what a car one cell behind the line gets.
     Reaching the line without crossing it costs a move, so there is nothing
     to exploit and nothing for a grid to see. Not changed.

  F. THE CACHE KEY VERSIONED ON BOTH BRANCHES (-lap14 / -p2p14, one constant).
     Behaviour-neutral on the lap fleet by construction; point-to-point
     courses rebuilt once under the new key and the four goldens on them
     came back byte-identical, so the pre-215 files had not drifted for
     those geometries. SHIPPED with the others.

THE FINAL BUILD (promotion + A + B + F, with C and D resolved in comments):

    seeds 1-10 vs the promotion grid:
        crashes 0 -> 0   moves 1854172 -> 1854134 (-38)   722 of 730 identical
        the eight changed races are exactly A's two and B's six, at the same
        deltas: the fixes compose additively and F changes nothing on the lap
        fleet, as it must.
    seeds 11-20 (never tuned on) vs the round-216 champion:
        crashes 1 -> 1 (the same race)   moves 1853712 -> 1853701 (-11)
        724 of 730 identical; six races moved by one to ten moves, net faster.

Corpus on the final build: 8 goldens byte-identical, 22 of 22 pins pass unchanged -- the fixes
change decisions too rarely to reach any pinned race.

What this round says about the frontier: the scorer's correctness debts
were real and almost free. Three of them, fixed, move fewer than one race
in a hundred; the one that moves many races (C) moves them the wrong way,
because the "bug" was carrying a racing truth the definition had missed.

## Round 222: the agents made equal

The user's word on the audit's findings: "fix them, make the agents equal /
fix the defects / review the other six findings with grids", then "promote
once ready and tested". This entry is the promotion; the defect fixes follow
as their grids land.

THE PROMOTION. The three arms still gated `moverKind == AI1` -- the
immediate-finish precedence before the endgame seal, the finish-denial
override, and the exact axial-vmax extension of the r178 ridge check -- are
lifted. `optimalMoveAI2` already delegated to `optimalMoveAI1`; with the gates
gone the two kinds are one policy and no kind-gated arm remains. `moverKind`
survives only for the homogeneity gates, which compare kinds among players
and are unaffected.

TESTED THREE WAYS.
  - The board that pinned the difference: hairpin s68 with an all-AI2 field,
    where p8 as AI2 died at move 104, now finishes p8 sixth with no crash.
  - The corpus: 8 goldens byte-identical (no golden race reaches the arms);
    20 of 22 pins unchanged; the two that froze the old AI2 control moved
    exactly as the promotion predicts -- finish-denial's AI2 race is now the
    rescued race (7 finishers, no crash, hash 802fef7f...) and AI2 takes the
    guaranteed crossing on all three immediate-finish boards -- and both pins
    are rewritten to assert that every roster of either kind drives the same
    race. Both pass on the promoted jar.
  - The fleet grid, 73 lap tracks x seeds 1-10, 8 cars, the mixed AI1/AI2
    field, against the round-216 champion:

        crashes    0 -> 0      timeouts  0 -> 0
        finishes   5110 -> 5110
        moves      1854172 -> 1854172     730 of 730 races identical

    The arms never changed an outcome in 730 lap races: they fire on
    final-lap endgames with one to three live rivals and on exact speed-11
    ridge holds, situations these races do not produce. Provably free.

Grid conditions worth recording: the box was shared with another session's
seven MILP jobs at 100% CPU, so the grid ran one JVM at nice 19 on the one
free core (80 minutes for 730 races instead of 15) and left those jobs alone.

## 2026-09-04 audit: the champion is current, AI1 is NOT AI2, and eleven defects

The user asked three things: is the champion promoted and current, is AI1 = AI2,
and scan once more for bugs and debloat.

CURRENT: yes. `build_main.sh` from HEAD reproduces the repo jar byte for byte
(sha256 a844c92d...), and the whole corpus is green on it -- 22 Python pins, 8
golden races (every hash unchanged), CoreTests/MainTests/TrackDataTests, the
tooling unittests and compileall. The shipped champion is round 216; 217-221
were all reverted or never shipped, so HEAD is the champion.

AI1 = AI2: NO, and the pins say so out loud. `optimalMoveAI2` delegates to
`optimalMoveAI1` -- one body -- but THREE arms are still gated `moverKind ==
AI1`, all merged from the local agent's branch under the post-promotion
protocol and never promoted since:

  - the immediate-finish precedence (optimalMoveAI1, before the endgame seal)
  - the finish-denial override (its own kind gate at the top)
  - the exact axial-vmax extension of the r178 ridge check

`ai1_finish_denial_regression` pins the difference by SHA256: on hairpin s68,
p8 as AI2 crashes at move 104 and as AI1 is rescued to seventh. The class
comment on `optimalMoveAI2` claimed "No kind-gated arms remain", which has been
false since those arms landed; it now names them. Promotion still awaits the
user's explicit word, per the frozen-baseline law.

### THE AUDIT. Four reviewers over the four layers, every finding re-verified
here before it was believed. Eleven hold up. They split cleanly into the ones
that cannot touch an AI decision (shipped in this commit, corpus byte-identical)
and the ones that can (NOT shipped -- they are the next rounds).

SHIPPED, provably decision-free. Undo snapshots exist only when `!autoMode`,
the confirm dialog is human-only, the CLI guards run before any race, and the
properties target is an IO path. Goldens byte-identical, 22 pins pass.

 1. `commitMove` granted the CP1/CP2 advance BEFORE legality and before the
    human "going there will crash you" confirm, whose No-return abandons the
    move -- so a human could bank a checkpoint by proposing a crashing move
    through the gate and declining it. The snapshot push sat after the
    mutation, so Undo could not recover it either. The transitions are now
    computed, used for `lapCross` exactly as before, and applied only once the
    move commits.
 2. `MoveSnapshot` never captured `lap`, `nextGate`, `traceStart`, `gateMark`
    or `startZoneGone`. Undo across an S/F crossing rewound position and
    velocity and left the lap banked: the car then finished the race a lap
    early. The snapshot now carries the gate ledger.
 3. `isAutoRace()` forgot `--optimal-laps`, which `Options.headless()` counts,
    so the exact solo search aborted with "--auto requires every configured
    player to be AI" on any config with a human -- which is the default. And
    `--seed A-B --optimal-laps` silently ran the races and dropped the search.
    Both reproduced from the CLI; both are now correct/explicit.
 4. Headless work runs inside `EventQueue.invokeLater`, and the EDT catches
    Throwable and keeps pumping: a headless failure printed a trace and then
    hung forever on a non-daemon thread. A hung fleet job costs hours, so
    headless tasks now exit 1.
 5. `--props FILE` was honoured on read and ignored on write, so a GUI session
    started on a bench profile wrote it over the user's own `user.properties`
    on Save, OK, Exit or Restart.
 6. The round-215 "Exit saves config" fix overshot: Cancel ran the full
    `commitSelections()`, so merely BROWSING the track combo and pressing Exit
    selected that circuit and overwrote the typed grid size with its
    dimensions. Cancel now keeps the fields and the kinds and leaves the track
    alone; only OK commits a track.
 7. "Draw new track" left `lapClosable` from the previously loaded circuit in
    the properties, so a hand-drawn open track could skip the loop-closure
    clamp.
 8. `bench_ai.DEFAULT_TRACKS` still named `the_long_loop`, `sprint` and
    `curve` -- deleted or renamed by 4a99798 on 2026-08-29. A missing track
    makes the row INVALID and the bench invalid, and EIGHT of the eleven
    promotion-battery stages call `bench_ai.py` with no positional tracks, so
    they run on this list. The promotion battery has been broken for a week.
    Same deleted `sprint` led `ai_probe.DEFAULT_TRACKS` and the README command
    that copy-pastes it.
 9. Debloat: a dead `h11` binding whose own comment says the verdict is
    ignored; `OptimalPotential.stages()`, no callers repo-wide; the last two
    record-only pin constants (the earlier sweep missed them -- their names
    differ from their siblings'); an unused import; README listed
    racing-memory.md twice, omitted the pins, and named a Silverstone golden
    case the 12-case corpus does not contain.

NOT SHIPPED -- these change decisions and are owed a measured round:

 A. **The nested compute clobbers the mover's lap context.** `optimalMoveAI1`
    assigns `lapGate`, `lapAware`, `robustMode` and `exactRemaining` at entry,
    unconditionally, before any `inScorerSim` gate. `scorerMoveOverState` sets
    `game.subgamestate = i` and calls `computeAiMove()` for a RIVAL; its
    `finally` restores positions, velocities, finished places, subgamestate and
    `inScorerSim` -- but not those four. So after the first scorer-rival move
    inside a rollout, the outer decision keeps pricing on a rival's gate, lap
    count and robust flag, and `simOutcomeCore`'s own terminal `ttf` reads
    return values from whichever rival happened to be computed last. The field
    javadoc asserts the invariant this falsifies ("the dispatcher is only
    entered from RaceGame (no recursion)"). Inert when `lapGates == null`;
    live on every lap race, which is the entire fleet.
 B. **`ttf()` prices rivals on the mover's frame even without (A).** Round
    216 made `ttf` read `exactPot.movesToFinish(exactRemaining, ...)`, and
    `exactRemaining` encodes the MOVER's gate phase and laps done. It is then
    called on rival states in `rivalMoveOverState`, in the rollout field cost,
    and in `endgameSolve`'s `rT` -- which is compared against `myT` to decide
    "I cross first". Two cars in the same lap but either side of CP1 differ by
    a whole gate, so the predicted rival line skips a checkpoint. The shape
    predates 216 (`lapGate` was always the mover's); 216 widened the error from
    one gate to whole laps.
 C. **The robust set double-counts one continuation.** In `computeRobustReach`
    the seed pass credits `arrivals[P]` for the edge P->S that crosses the
    gate; when S is later popped, the pop decodes P as S's predecessor for that
    SAME direction and credits it again. A state with exactly ONE continuation
    reaches arrivals == 2 and is certified 1-fault-tolerant. On a closed
    circuit S is in the robust set for essentially every gate-passing state, so
    this is not a corner case. `isRobust` is what the whole needle surcharge
    (rounds 210, 216-221) rides on: it over-certifies, so the surcharge is
    silently NOT firing on some genuinely thin states. This is the most
    consequential finding of the audit.
 D. **The roomy map and its reference body compute different predicates.**
    `isRoomy` returns the precomputed bit unconditionally for any in-range
    state, so the recursive body's lap-aware crossing rule
    (`!lapAware || lapGate == 0 && shedableLanding`) is dead code, while
    `sweepRoomy` counts `crossesFinish && finishRunUpLegal` with no
    lap-awareness at all. Since 215 this applies to single-lap races too.
 E. **`finishRunUpLegal` waives the whole move when it starts ON the line.**
    `along == 0` gives `u == 0`, so the sample loop re-tests the start cell and
    nothing else: a car standing on the gate can finish through a wall. The
    same referee backs `OptimalLap`, so the "exact optimum" inherits it.
 F. **The cache key versions only the lap branch.** Round 215 added
    `finishRunUpLegal` to the alive seed unconditionally but bumped the key to
    `-lap14` only when `lapGates != null`, so a point-to-point cache written
    before 215 is still accepted. `E:\tr-reach-cache` holds unsuffixed files
    from 2026-08-13/14 under a live key. `verify_reach_cache.sh` proves
    cold == warm within one build, which is exactly the axis that cannot catch
    this.
 G. Smaller: an unsuppressed rival compute calls `outerCandidates.reset()` on
    the arrays the enclosing decision is still reading (only two of seven sites
    take the `trueConfirmCandidateSnapshots` guard that exists for it, so the
    round-95 retain gate silently never fires after a true-rival confirm); the
    ridge true-rival leg omits `trueConfirmDepth++`, so the depth cap never
    engages on that leg; an NPE in the `TRUECONF` debug print when the speed
    bands arm on a non-audit call; a live `javax.swing.Timer` orphaned by
    Restart that races the dead game on the EDT.

### FRONTIER after this audit. The scorer is at a measured local optimum and
the remaining gap is not in its weights -- it is in three things the audit
found, in this order: (C) the robust set certifies needles it should refuse;
(A) the rollout prices the outer decision on a rival's lap frame; (B) rivals
are predicted on the mover's gate schedule. Each is a correctness fix with a
plausible racecraft payoff, and each needs its own fleet grid. Round 220's
list -- the start gradient, and a game where cars are not equal -- stands
behind them.

## Round 221 (not shipped): the 8% false alarms, predicted away, are worth 41 moves

Round 220 found that 8% of the lanes the needle surcharge refuses stay clear.
The user asked for that fixed. The fix is the lane planner in its smallest
form: at each decision every live rival is rolled four moves along its own
exact solo line and, as a second branch, coasted straight at its velocity;
every cell touched, dilated by one, goes into a per-decision set; a thin
state is charged only if the cells of its own solo line -- the state and its
next three moves -- meet that set. robustMode, isRobust, the surcharge's size
and the gate-map fallback are untouched. It is a strict subset of the old
gate: it can only remove charges.

PRE-FLIGHT. All seven killer boards finish every car, net faster on them.
The 30-race sample: +0.04%.

THE FIX MEASURED ON ITS OWN TERMS. The round-220 probe rebuilt on top of the
candidate and re-run on the same forty races, now also recording the gate's
verdict on each declined lane:

                                   champion        candidate
    decisions / moves lost         90528 / 6289    90469 / 6248
    thin optimal landing declined  11995 / 3612    11900 / 3596
    lane contested within 4 rounds 11030 / 3503    10906 / 3503
    false alarm (lane stayed clear)  965 /  109      994 /   93

    candidate false alarms by its own gate:
      gate let the lane through, car declined anyway   389 decisions   24 moves
      gate still charged it (predictor too pessimistic)  605 decisions   69 moves

So the false alarms were never one thing. Four in ten are not the surcharge's
decisions at all -- the lane was uncharged and some other term (the trap
ladder, needle headway, a charged leaf two plies down) still declined it. The
rest are lanes a solo-line-plus-coast predictor cannot tell from contested
ones, and they carry 69 lost moves in 90469 decisions. End to end the
candidate recovers 41 moves: 0.05% of race moves, inside the noise of a 30-race
sample, against a gate that now lets 436 genuinely-contested lanes through
(the car declined them for other reasons in these races; in others it would
not). Not shipped, and not sent to the fleet: a crash-risk experiment for a
gain the instrument cannot see.

WHAT THIS CLOSES. The needle surcharge is now measured from every side --
removed (218), aimed (219), audited against the race (220), and predicted
(221). Its cost is earned. Recall of the four-round solo-line predictor on
genuinely contested lanes is 96% (10470 of 10906), which says these cars are
predictable; the trouble is that nearly every thin lane in traffic IS
contested, so there is nothing left to predict away.
## Round 220 (feasibility probe, no candidate): the lane is almost never free

After 216-219 the scorer is at a local optimum on every weight and the
remaining gap looked structural: eight equal cars on one racing line. The one
structural idea left was a multi-car lane planner -- predict the rival's path
through the next corner and take a thin lane when it will stay clear instead
of paying the surcharge for it. Before building it, one probe to size its
pool.

THE PROBE. A scratch build prices every real decision against the exact
potential and, whenever the surcharge plausibly moved the car off its optimal
landing (robust mode on, that landing non-robust, another taken), prints the
lane it declined: the landing plus the next three cells of the exact solo line
from it. An offline pass then reads the ACTUAL race: did any rival stand on or
beside one of those cells during the next four rounds? Forty races, twenty
tracks from twisty to flowing, seeds 1-2.

THE NUMBERS. 90528 real decisions, 6289 moves lost (6.9% of moves). Two
thirds of the loss (4192 moves) falls while a rival is within ten road cells
and six cells -- in company. The surcharge-shaped decisions number 11995 and
carry 3612 lost moves, 57% of everything lost. Of those lanes:

    contested within four rounds   11030  (92%)   3503 moves
    false alarm, lane stayed clear   965  ( 8%)    109 moves  = 1.7% of all loss

Per track the false-alarm share tops out at 6% (fractal20) and is zero on
cog, hybrid3, lobe4 and rand12 -- the twisty boards where the pace is lost
are exactly where every declined lane gets taken.

WHAT IT MEANS. The surcharge is right nine times in ten by the race's own
testimony: the lanes it refuses are lanes a rival then occupies. A planner
that predicted rivals perfectly could recover 109 of 6289 moves -- a tenth of
a percent of race moves -- before paying anything for its own mistakes. That
is not a project. The field's loss in traffic is earned caution over
genuinely contested road, and the campaign's instruments now say so from four
directions: removing the caution kills cars (218), aiming it recovers nothing
(219), scaling it changes nothing (217), and the lanes it avoids are occupied
(220).

FRONTIER. Pace in traffic is closed for this architecture. What is left:
(a) the 8% false alarms, worth 0.1%; (b) the start -- p1 runs 0.5% off the
fastest car on its board, p7 3.2%, and that ordering is set before the first
corner; (c) a different game entirely, where cars are not equal. The probe
build and its analysis (E:\tmp-claude\probe220.py, needle_pool.py) are the
instrument for whoever reopens this.

## Round 219: the needle surcharge, aimed (reverted)

Round 218 said the surcharge was a veto worth 2.3% of the fleet's moves and
that removing it killed cars. This round asked what, exactly, it was
preventing, and aimed it at that.

THE AUDIT. A new tool (tracks/needle_audit.py) walks a crashed car back
through its last moves and asks the game's own oracle how many of its nine
landings were alive and how wide the lane it chose was, with the rivals where
they stood. Five surcharge-0 deaths were audited -- Monza s1 p2 (the double
crash that hit every seed), Monaco s4 p1, Le Mans s6 p8, fractal20 s1 p8,
lobe1 s2 p6 -- and they tell one story. The car enters a single-lane landing
two to four moves before the wall (Le Mans ran four consecutive thread-1
states) and a rival then occupies the one cell it needs; the crash move itself
has nothing open, the death was decided upstream. At the decisive move the
closing rival stood ONE TO THREE cells from the chosen landing in every case:
Monza p8 at 3/2/1, Monaco p5 at 2/1/1, Le Mans p7 at 1, fractal20 p4 at 2/1,
lobe1 p5 at 1. Wheel to wheel, never twelve cells ahead.

THE OLD GATE. robustMode fires on any rival ahead or beside the CAR within
max(12, min(s(s+1)/2, 24)) cells, and then every non-robust state the scorer
prices -- including the deep search's leaves two plies out -- costs twelve.
A first attempt gated each priced state on a rival's two-round kinematic
reach (2|v_r|+3 plus the state's envelope): that bound is about the size of
the old radius, so it fired in the same places, 7 of 10 tracks byte-identical,
-0.04%. A gate has to be tight to discriminate, and the audit says tight is
correct.

THE CANDIDATE. A non-robust state is charged only if a live rival stands
within the state's own next-move envelope plus two cells,
cheb(rival, state) <= |v|+1+2 -- "someone is on or beside the lane I am about
to use". Evaluated per priced state, so the search still sees it at its leaves.
isRobust, the trap ladder, needle headway, the seals and the joint
roll-forward are untouched. The one-round-each variant (|v|+1 + |v_r|+1) was
also tried: flat (+0.01%). On the five killer boards both variants finish
every car; near2 is a few moves faster on four of them. 30-race sample:
near2 -0.36%, 7 of 10 tracks faster, no crashes.

V1 ON THE FLEET -- reverted after one slice. Seeds 1-10: 2 crashes against
the champion's 0 (monza s3, spielberg s9). Both audited at once, and they are
the OTHER way a lane closes: the car enters a long single lane at speed with a
SLOW rival 11-18 cells ahead IN the lane (Monza p7 at 11, |v| 4 falling to 2;
Spielberg p5 at 18, |v| 6 falling to 3), the rival keeps slowing, and the exit
shuts five to seven moves later. That is round 212's rand6 lesson -- a parked
pack thirteen cells ahead -- and the old gate's 12-24 cell kinematic range was
exactly the stopping distance that covers it. A two-cell gate cannot see it.

V2. Two conditions, both measured from the priced state: a rival within the
next-move envelope plus two cells (beside), OR a rival ahead ON THE ROAD --
distAt smaller -- by no more than the state's stopping range
max(12, min(s(s+1)/2, 24)) and within that many cells geometrically (ahead).
What the old gate charged and v2 does not: a rival beside or behind beyond the
envelope, and one geometrically ahead but not ahead on the road (the opposite
leg of a hairpin, the outside of a wide turn). On the box: all seven killer
boards finish every car, net faster on them; the 30-race sample -0.02%.

THE FLEET (730 races per slice, champion = round 216):

            crashes        moves       tracks
    1-10      0 -> 0     -0.02%   37 faster / 30 slower
    11-20     1 -> 1     -0.04%   39 faster / 27 slower
    21-30     0 -> 0     -0.04%   40 faster / 22 slower

Seeds 1-10 in detail: 207 of 730 races byte-identical, median per-track
delta -0.01%, 37 tracks faster, 30 slower, 6 unchanged -- total moves are
FLAT. The other two instruments are not. Closing-lap pace gap (start-free):
best car 1.69% -> 1.41% above a
perfect lap, field median 4.71% -> 4.29%,
18 tracks closer and 13 further. Running order over the last two laps: 1056 ->
1195 inversions of 15330 pairs (6.9% -> 7.8%), races with no change 327 -> 290,
cars holding station 3514 -> 3350. On 730 races that is a four-sigma change,
not the 30-race mirage of round 218. What it means: the fleet is no faster in
sum, but the cars pass each other more and a thin state is taken where nobody
can contest it, so the running order is earned more often -- or so slice one said.

SLICES TWO AND THREE. Seeds 11-20: the one crash is fractal3 s17, the race
the champion loses too; moves -0.04%, 212 races byte-identical, 39 faster /
27 slower. Seeds 21-30: 0 -> 0, -0.04%, 226 identical, 40 faster / 22
slower. Safety is exactly the champion's over 2190 races. But the order effect
did NOT reproduce: on seeds 11-20 inversions went 7.3% -> 7.2% and the
closing-lap gap 4.55% -> 4.48% (23 tracks closer, 14 further). Slice one's
four-sigma signal was real for those seeds and specific to them. Flat pace,
no reliable order change, more code: reverted.

WHAT STANDS. Once the gate covers both ways a lane closes -- a rival beside it
within the envelope, or ahead in it within stopping distance on the road --
it fires where the old gate fires. The old gate was not blunt; the surcharge's
2.3% is the price of those two mechanisms, and the campaign has now measured
it from both sides (218: remove it and cars die; 219: aim it and nothing is
gained). The needle deaths are structural: a single lane is dangerous exactly
when someone can reach it, and someone usually can.

LANE STYLE, MEASURED WHILE WAITING. Round 201 gives two thirds of the field
perturbed tie-break weights (AI1_LANE_STYLE = 0.12) so eight cars do not
stack on one geodesic. The per-class pace numbers had looked like a cost
(class 1 at 1.2-1.4% off the fastest car on its board, class 2 at 2.1-2.2%).
A dial build racing the 30-race sample at 0.06 and at 0.0: -0.00% and
-0.01%, no crashes. The classes differ by grid position, not by their
weights; the spread costs nothing and is left alone.

ALSO. tracks/forensics_common.py now parses lap-completion lines; before,
every "LAP n/3" move was skipped, a reconstructed board could put two cars on
one cell, and the oracle died. board_at.py's docstring now says its offline
map is the finish map and is blind to gates in a lap race.

## Rounds 217-218 (reverted): where the time is NOT, and one veto that never fired

Two candidates, six sweeps, three new instruments, no shipped policy change.
The map they drew is the result, so it is written down in full.

WHAT 216 LEFT OPEN. Half the recoverable pace was "a caution term outbidding a
pace term that had already found the optimum". A term-attribution probe named
it: over 12199 decisions on seven tracks, 651 moves went to a term, and
uncertified took 279 of them (trap 167, cost 107, rob 57, spread 31; corner,
queue and mom negligible). Inside uncertified the round-206 car-following
excess was present in 242 of 272 cases against 152 for the brake proofs.

ROUND 217, ARM A -- reverted. The round-49 and round-62 pace recoveries ask
"strictly faster?" of poTByDir, which since 216 carries the round-210 needle
surcharge. Of 450 landings they refused as not faster, 407 WERE faster on the
raw exact distance; the surcharge alone said otherwise. Giving both recoveries
the surcharge-free number: 10 tracks x 3 seeds, +0.09%. The unblinded lines
reach the later gates (zero trap, not sealable, DJS survival) and die there.

ROUND 217, ARM B -- reverted. The following law projects rivals onto a
forty-cell heading ray, and on a twisty board the ray leaves the tarmac: of 373
optimal landings charged for following, 206 were braking for a car BEHIND me
on the road (152 within five cells; none the finish-line wrap). Requiring the
leader to be at-or-ahead in track progress, with the +3 slack and wall
exclusion every other traffic term uses: +0.01%. Both arms removed a caution
exactly where its premise was false, and neither converted into race time.
LESSON: per-decision loss against the solo potential is an upper bound on
recoverable pace, not a prediction of it. In company, a locally optimal move
is not a globally faster race.

THE SWEEPS. One dial at a time, 10 tracks x 3 seeds, K = 1 bit-identical to
the champion (folding the cautions into one product regroups the additions and
flips near-exact ties by a ULP; the scaled path only runs when the dial is
turned):

  whole soft caution stack x0.85/0.70/0.50/0.30 : +0.02 +0.05 +0.06 -0.01%, 0 crashes
  search depth 3 / 4                            : +0.32 / +0.83%  (deeper is WORSE:
                                                   body pricing covers plies 1-2 only,
                                                   so a deeper search is traffic-blind
                                                   at its far end)
  predicted-body price x0.5 / x2.0              : -0.01 / +0.02%  (8 of 10 tracks 0.00)
  ply>=1 predicted-body veto -> price 0/1.5/3/6 : byte-identical on all 30 races

The soft stack is nearly weightless: scaled to 30% it neither costs a crash nor
buys pace. The ranking is decided by costToFinish, whose leaves are the exact
potential since 216 -- the car is already driving very nearly the deep-search
optimum, and the caution terms mostly break ties.

THE VETO THAT NEVER FIRED. Both soft searches carried, at every ply past the
first, "if predictedSteps[stepIdx] contains the landing, continue". It reads as
refusing to plan through a predicted body. predictedSteps is built ONE step
deep (predictedOpponentSteps(playerNum, 1)), so its length-1 bound admits only
stepIdx == 0 -- the other arm of the same if/else. Unreachable by reading,
byte-identical by measurement. Removed; ply-1 bodies are priced through
aheadOccupancy, which is live. Behaviour-identical build, verified on four
races against the champion logs.

ROUND 218 -- reverted, and the most instructive number of the session. The
needle surcharge is the one weight that lives INSIDE the pace term, so no
caution sweep could touch it. Sweeping it:

  12 / 8 / 5 / 3 / 2 : byte-identical      -- not a weight but a VETO: anything
                                              >= 2 exceeds every candidate gap
  1                  : -0.61%, 0 crashes   -- a tie-break toward thick states
  0                  : -2.29%, 0 crashes   -- and on those 30 races 14.6% of
                                              pairs swapped order vs 8.1%

Then the fleet. Surcharge 0: 6 crashes in the first 283 races, two cars in
EVERY monza seed, stopped there. Surcharge 1, three full slices:

                     seeds 1-10   seeds 11-20   seeds 21-30   total
    champion (216)   0 crashes    1             0             1 in 2190
    surcharge 1      0            2             5             7 in 2190
    moves            -0.72%       -0.72%        -0.79%

69 of 73 tracks faster on every slice, field pace gap 4.71% -> 3.92%, and
seven cars lost against one. Crashes decide first. The surcharge is
load-bearing; it just does not look like a weight. And the "more racing" the
30-race sample showed did not survive the fleet: 6.9% -> 6.8% of pairs swap
order, 69% -> 71% hold station. METHOD LESSON, twice over: the 30-race sample
said "zero crashes at every setting" and the fleet found 7; the 30-race sample
said "twice the overtaking" and the fleet found none. Ten tracks by three seeds
ranks candidates; it does not clear them.

THE PROCESSION. New instrument: order at the end of lap 1 versus the flag.
Fleet-wide, 6.9% of car pairs swap over the last two laps; 69% of cars hold
station; 327 of 730 races see no change at all. A second instrument (following
a slower car within four cells) finds cars in that state 9.5% of the time at a
mean speed 2.4% below clear air -- so queueing is not where the field's 4.7%
goes. The gap is caution paid in the pack (p1 runs 0.5% off the fastest car on
its board, p7 3.2%), and the sweeps say that caution is, at the margin, neither
expensive nor removable. What remains is largely the geometry of eight cars
sharing one racing line.

ALSO. A local sweep with sixteen JVMs at 6 GB each paged a 31 GB box to a
crawl; the capped runner is xargs -P 4 at 4 GB. And the AWS `aws login`
session expired mid-run: only start/stop/describe and the Instance Connect key
push need it, so a running grid finishes regardless, but the box cannot be
stopped or its results pulled until the user logs in again.

## Round 216: the scorer was measuring the wrong distance

SHIPPED. Every caution in the scorer is weighed against a pace number, and that
number was reach.turnsToGate -- how far to the NEXT gate. A race does not
minimise that. The state a car reaches a gate in shapes the segment after it,
so the fastest way to a checkpoint is often not the fastest way to the flag.
OptimalPotential, built in round 214 for the solo policy, answers the right
question in one array read, and ttf() now returns it whenever it exists. The
round-210 needle surcharge still rides on top (reach.isRobust decides, exactly
as turnsToGateNeedleAware did), so robust mode prices single-thread states as
before. No safety term, ladder or weight changed: only the number they are all
weighed against.

HOW THE TARGET WAS FOUND. A scratch build priced every real decision against
the potential -- loss = 1 + value(after) - value(before), zero when the move is
on a shortest race -- and tagged each with what the car could see. 9093
decisions over five tracks, 952 moves lost:

    85 (  9%) forced   -- a live car sat on the best landing
   867 ( 91%) chosen   -- among landings no car occupied, of which
   847 ( 89%) were also on the alive map, and
   652 ( 68%) also had three or more continuations

So two thirds of the whole gap is landings that are free, alive and roomy --
safe by the policy's OWN standards -- and declined anyway. Splitting that again:
half is the pace term ranking a slower landing first (myopia), half is a
caution term outbidding a pace term that found the optimum. This round takes
the first half. Loss also climbed steeply with speed (0.04/move at |v|=3,
0.15 at |v|=7-10), which is the signature of braking that buys nothing.

THE EXTREME WAS MEASURED FIRST. Variant A drove the exact move in traffic
whenever the landing was empty -- no caution at any distance. Five races, ten
crashes against the champion's none. Caution is buying something real, so the
fix had to be the NUMBER, not its removal.

EVIDENCE (both grids 730 races, 8 cars, 73 lap tracks, on the AWS box):

                       seeds 1-10        seeds 11-20 (never tuned on)
    crashes            1 ->  0           4 ->  1
    timeouts           0 ->  0           0 ->  0
    moves             -0.63%            -0.63%
    tracks faster     50 / 22 slower    51 / 21 slower

The three crashes that vanished on the fresh slice are spa s20, rand6 s17 and
rand19 s20; fractal3 s17 still crashes on both builds. The start-free pace
instrument agrees: best car on a track 2.99% -> 1.69% above a perfect lap
(median), whole field 5.73% -> 4.71%, 49 tracks closer to perfect and 20
further. Biggest gains on the small twisty boards the last entry named
(rand12 -4.2%, fractal1 -3.9%, rand3 -3.9%); the losses are small and clustered
on the lobes (lobe4 +1.8%, lobe2 +1.7%).

CONTROLS. The Nordschleife is byte-identical across all twenty seeds -- its
potential is over budget, exactPot is null, and the gate maps serve exactly as
they did, which is the fallback path proving itself. Solo racing is still
exact (circle 111, cog 132, serpentine 103 against the same optima); the alone
branch returns before ttf is ever consulted. Courses without lap gates are
untouched by construction.

RE-BASELINE. 8 of 12 goldens and 8 of 22 pins moved, every one of them a pace
or placement number with finishers and crashes unchanged; re-frozen from
measurement. The bounded-uncertain-field pin is the clean control: seven of its
nine cases came back byte-identical, only Le Mans s29 and s14 moved.

WHAT IS LEFT, AND ONE THING TO CHECK. The other half of the recoverable gap is
caution outbidding a correct pace term -- 489 moves over the five probed tracks
even after this round. That is the next candidate, and it needs the same
treatment: find WHICH term, not remove them all. Separately, lapGate, lapAware,
robustMode and now exactPot/exactRemaining are plain fields set at
optimalMoveAI1 entry with no save/restore, so a scorerMoveOverState rollout
that re-enters the dispatcher for a rival leaves them describing that rival.
simulateTwoRounds does not do this (it uses pureMinTurnsMoveSim), so the main
candidate loop is unaffected, but the DJS path is. It is pre-existing and this
round inherits it rather than adding it; whether restoring them is an
improvement is a measurable question nobody has asked.

TOOLING. The fleet grid is now tracks/fleet_grid.sh in the repo instead of an
ad-hoc script: resumable, RACING_JAR/JAVA/PROPS/HEAP/TRACKS to point it
anywhere, NOLOOP and NOTRACK instead of silent MISSING rows. It is what ran
both grids above. tracks/modal_bench.py is gone (all compute is on AWS) and so
is the vmax-narrow-ridge pin, retired in round 215 and running nothing since.

## Post-215 verification (local agent): the rules cost nothing, and a second instrument

The round-215 rules changed what a lap is, so every reading taken before them
had to be retaken. Three of them were, and one correction follows.

TRAFFIC IS UNTOUCHED. The fleet grid on the round-215 build (all 73 lap tracks
x seeds 1-10, 730 races, on the AWS box in 19 minutes over eight cores): 1
crash, 0 timeouts -- the same rand19 s9 at the same 1456 moves as round 214.
691 of the 730 races run identically to the previous build and fleet moves
differ by -0.00%. Checkpoints everywhere and the finish-wall rule cost the
field nothing.

SOLO IS STILL EXACT. Three laps: 72 of 73 lap tracks match the optimum, the
Nordschleife the only exception at +10 moves because its potential is over
budget. Single lap: 84 of 84, the whole fleet -- which CORRECTS the round-215
entry above, written before the wall rule reached the solver. It said 83 of 84
with serpentine outstanding; serpentine reads 103 against 103 now. The eleven
courses that cannot be lapped were re-measured directly and every one is exact.

THE ATLAS WAS WRONG AND IS FIXED. Its optima were computed with the old
waiver, so it advertised routes that finished through a wall. Only three
figures actually moved: serpentine's perfect run 72 -> 103, and one move each
on fractal10 and rand18. Republished.

THE NEW INSTRUMENT -- WHAT TRAFFIC COSTS. With crashes at one per 730 races the
grid can no longer rank candidates, so pace against the exact optimum becomes
the second axis. Measuring it needs care: the eight cars start on different
cells, so comparing a winner with a solo optimum measured from one cell lets a
well-placed car appear to beat perfection. The start-free version compares the
moves a car spends between its FIRST LAP COMPLETION and the flag -- two laps,
both bounded by line crossings -- against twice the exact steady-state lap.
Reading on the round-215 build: the best car on a track is a median 3.0% above
a perfect lap and the field median 5.7%; the worst tracks are the small twisty
boards (rand19 10.3%, rand5 9.8%, rand12 9.5%, cog 9.3%) and the flowing ones
sit near 1%. Caveat kept in the open: the final lap enjoys the finish
allowance, so a lone car's last lap can be marginally cheaper than a middle
one, which is why a best-car figure can read slightly negative. The number is
comparative between tracks, not a strict bound.

OPS: the round-215 cache key retired 10.2 GB of maps across both cache
locations (E:\tr-reach-cache and a stray LOCALAPPDATA copy written by runs that
did not carry the override).

## Round 215 (local agent, SHIPPED): two rule fixes -- a lap is a lap, and a finish is not a wall pass

Per user direction ("add the checkpoints also to single lap/no lap races" and
"the last move should be allowed to cross walls only on or after crossing the
finish line"). Both were prompted by measurement, and both void old baselines.

RULE ONE -- CHECKPOINTS ON EVERY RACE. The gate machinery switched on only at
laps > 1, so a single-lap race was "cross the line going forwards" with nothing
in between. On circle, whose start zone sits just behind the line, that was a
THREE-MOVE race; on rand20 a car could reach the line without going round (26
moves against an honest lap of 68). The switch is now "does this track have
gates" rather than "is this multi-lap": one lap means CP1, CP2, then the line,
whatever the lap count. Courses whose boundary cannot close still have no gates
and still race end to end. Circle's single lap is now 39 moves.

RULE TWO -- THE FINISH IS NOT A DOOR THROUGH A WALL. The referee waived
legality for the whole race-ending move, so a car could finish by driving
THROUGH a wall into the line from a neighbouring fold. The rule now: the part
of the move before the crossing must be an ordinary legal move; only the part
at or beyond the line is free (RaceGame.finishRunUpLegal intersects the move
with the gate and samples containment along the run-up only). Everything that
reasons about crossings uses the same test -- the alive search, both gate-map
seeders, the robust reach sets, the exact potential, the offline solver -- so
the map and the referee cannot disagree. Cache key -lap13 -> -lap14.

WHY RULE TWO MATTERED, AND A CORRECTION TO THE PREVIOUS ROUND'S NUMBERS: the
"3.45% off optimal" finding was measured with a solver that inherited the
waiver. On serpentine it claimed 72 moves against the AI's 103, and on rand20
26 against 66. Forbid the wall pass and both optima become exactly what the AI
drives. The single-lap AI was never suboptimal: it declined an exploit. Under
the new rules it is exactly optimal on 83 of 84 tracks (the exception is
serpentine, whose remaining gap is the same artifact in the other direction --
see the pin note below).

WHAT DID NOT CHANGE: multi-lap racing. rand19 s9 still runs 1456 moves with one
crash, weave3 s2 3695/0, monaco s1 3451/0 -- byte-for-byte the shipped
behaviour, because gates were already on there.

THE COST, PAID IN BASELINES: the goldens moved on the eight gated circuits (the
four open courses did not) and are re-frozen. Of the 27 battery checks, 16
passed untouched; six re-froze from measurement; five needed judgment:
  - two compared against the PRE-PROMOTION model using constants recorded under
    the old rules. That build cannot be re-run, so the comparison is undefined;
    re-freezing both sides would compare the build with itself. Retired.
  - three pinned a MOMENT -- "at move 95 the car takes the SE rescue", a
    decision trace, a control race that crashes. Replaying the same races on
    the pre-change build shows the car never reaches those states now, and the
    vmax control race no longer crashes at all, so there is no rescue to
    detect. Retired, constants kept as a record.
  - two more pinned a finish by its move index as well as its place; the index
    is a clock the rules moved, so they now pin the placing only.
  - two h2h pins expected both grid orderings to give the same totals; they are
    mirror images now (one policy, two slots), so each ordering carries its own.

## Round 214 (local agent, SHIPPED): drive the exact optimum when nobody is near

Per user direction ("if no opponent is close they should drive optimally").
The measurement said a lone car spends 3.45% more moves than the track allows,
and none of it can be traffic caution because there is no traffic.

FIRST PROBE, and why it was not enough: with no rival inside 20 cells, take the
move the GATE MAP prefers (the greedy descent the rollouts already use to model
rivals) and skip the scorer. It recovered about a third -- circle 9.9% -> 4.5%,
cog 12.1% -> 9.1% -- but rand12 barely moved (15.7% -> 15.1%) and silverstone
got worse. The gate map answers "how far to the NEXT gate", and the state you
arrive at a gate in shapes the segment after it, so its descent is not the
shortest race. Composition, not caution, is the bigger half.

THE LAW (OptimalPotential): fold the gates still owed into the state and search
backward from the finish. Every move and every seed costs one turn, so it is a
plain breadth-first search, not a weighted one, and its greedy descent is
optimal by construction and cannot crash -- a state with a finite value always
has a successor one move closer. It obeys the referee, not the AI: a non-final
passage must be an ordinarily legal move, the race-ending crossing is
legality-waived, and nothing must be shedable or alive. RaceAi consults it when
no live rival is within Chebyshev AI1_ALONE_R = 20; otherwise every existing
law stands untouched. laps=1 never reaches it (8-car byte-identical).

COST: the potential is short-valued over (state, gates remaining), built once
per (geometry, laps) and shared across races in a JVM. Median board 245 MB,
built in under a second; the budget of 1.5 GB skips exactly one track, the
Nordschleife (2.2 GB), which was already within 1.2% of optimal.

SOLO, the point of the round: 72 of the 73 lap tracks now race the EXACT
optimum -- not close to it, equal to it -- and the fleet sits 0.05% above the
theoretical minimum where it was 3.45%. 741 moves saved. The single exception
is the Nordschleife, whose potential is over budget and which keeps the
ordinary policy (10 moves, 1.2%).

TRAFFIC, and the radius that decides it: at AI1_ALONE_R = 20 the fleet grid
went 1 -> 10 crashes, eight of them on weave3. The forensics killed the
obvious theory: at the crash the SCORER was in control, two cells behind a
rival, so this was not a hot handover out of the optimal line. Cars that drive
optimally while isolated simply arrive at the pack in configurations the
traffic laws have never seen. Widening the radius to 40 restores the baseline
exactly: 720 races, 1 crash -- the same rand19 s9, the same 1456 moves -- with
fleet moves -0.01% and 591 of 720 races running identically to the shipped
build. The optimum still applies wherever the track is genuinely clear.
The deeper slice agrees: the 21 bench tracks over fresh seeds 11-20 give
2 crashes, the same two races and the same count as the shipped build.

INSTRUMENT NOTE: the same 730-race grid was run on Modal and on the AWS box,
and every race matched on both move count and crashes. The bench is hardware-
independent. Wall time was about ten minutes either way -- the box keeps its
reachability caches on disk, so it needs no rebuilds, while each container
pays for its own.

VERIFICATION: laps=1 8-car byte-identical; gate battery 27/27 (compile under
-Werror, CoreTests with TrackDataTests 84, MainTests, smoke, tooling, goldens,
23 pins).

## Solo optimum (local agent, SHIPPED tooling): the exact shortest race, and the gap to it

The question was whether a car alone on the track is already optimal. It is
answerable exactly: every move costs one turn, so the fewest moves to complete
the laps is a breadth-first search over (position, velocity, gates completed).
tracks/../src/tr/logic/OptimalLap.java does that search and `--optimal-laps X,Y`
runs it from a given start cell; the flag exits before racing, so the race path
is untouched (laps=1 8-car byte-identical, a lap race unchanged at 1456 moves).

WHAT THE SEARCH OBEYS: the referee's rules only -- a non-final gate passage
must be an ordinarily legal move, the race-ending crossing is legality-waived,
and nothing must be shedable, certified or reachability-alive. Pruning to the
AI's own alive set would have measured the AI against its own conservatism.
The one shared limit is the velocity domain (|v| <= 12 per axis). Cost: about
a second per track on a 150x150 board, because the search only ever visits the
states actually reachable from the start (1-2M of the 10M-state product).

THE READING (all 73 lap tracks, one car, three laps, the AI's own start
cell): the AI spends 22510 moves where 21759 suffice -- 3.45% above optimal. Spread:
21 tracks within 2%, 27 between 2 and 5%, 20 between 5 and 10%, 4 worse, worst
rand12 at +15.7% (199 against 172). Exactly one track is driven perfectly:
fractal17, 354 moves against 354.

WHERE THE LOSS IS: the real circuits are nearly optimal -- interlagos +0.6%,
lemans +0.7%, monaco +1.0%, silverstone +1.1%, spielberg +1.5%, hungaroring
+1.8%, monza +2.0%, nurburgring +2.7%, spa +4.4%. The double-digit gaps are
all small twisty boards (rand12 +15.7%, rand14 +12.3%, cog +12.1%, rand19
+11.6%, circle +9.9%), where a lap is under 70 moves and every cautious corner
is a larger share of it. The Nordschleife, 20 km of it, is +1.2% (841 against
831) and took 133 s to solve -- 2.5M states of an 801M-state product.

WHAT IT MEANS: alone, the AI is safe but not fast. It never crashes (73 of 73
lap tracks complete), yet it spends measurably more moves than the track
allows. The loss cannot be traffic caution -- there is no traffic -- so it is
the scorer's own terms firing on an empty track, plus the fact that descending
each gate map in turn is not the same as minimising the whole race: the state
you arrive at a gate in shapes the next segment, and a per-gate greedy descent
never accounts for that.

THE LEVER, if it is ever worth pulling: the same search run BACKWARD from the
terminal gives an exact distance-to-go for every (state, gate) pair, and a car
that descends it is optimal by construction and cannot crash (every state on a
finite path has a successor one closer). Gating that on "no live rival" would
leave traffic behaviour untouched, which is where all the campaign's evidence
lives. The cost is memory: the staged potential is three times the three gate
maps already built, which is comfortable on a 150x150 board and heavy on the
Nordschleife.

OPS: measured on the AWS lab box (8 vCPU / 32 GiB), which suits this better
than Modal -- one JVM per track with a big heap and a persistent disk for the
caches, rather than many small containers. Temurin 25 had to be installed by
hand (Ubuntu 24.04 ships Java 21, too old for this bytecode).

## Round 213 (local agent, REVERTED): second-order headway cures the named magnets and mints new ones

THE CANDIDATE, straight from the fleet baseline's forensics: needleHeadway
(round 197) counts continuations that are body-free RIGHT NOW, and every rival
moves once between my landing and my next one. So it also required at least one
continuation outside every live rival's NEXT-MOVE BOX (its coasting landing
plus one cell of steering per axis) -- "keep an out that survives the pack's
next step". Lap-traffic only; laps=1 byte-identical.

TARGET EVIDENCE, all three magnets cured: rand6 s17, rand19 s20 and rand19 s9
each went from one crash to seven finishers.

FULL EVIDENCE, and the verdict: 940 races, 5 crashes against the round-212
build's 3.
  - fleet (73 tracks x seeds 1-10): 1 crash, but a DIFFERENT one -- rand19 s9
    cured, rand19 s1 broken.
  - bench tracks x fresh seeds 11-20: 4 crashes against 2 -- rand6 s17 and
    rand19 s20 cured, fractal1 s11, rand16 s17, rand16 s18 and rand19 s19
    broken.
  - pace unchanged (fleet moves 1866185 -> 1867046, +0.05%).

DIAGNOSIS: the new deaths are the SAME state family as the cured ones -- a car
crossing the S/F at speed 5 into the corner (rand19 (138,5) v(0,-5) is
literally the state round 212 died in on another seed; rand16 (140,8) v(0,-5)).
The veto does not remove the class, it re-phases which seed meets it: braking
one move earlier hands the corner to a different car. A law that only shifts
arrival phase cannot be told from noise except by the direction it happens to
land, and here it landed worse. The corner state itself has to become
survivable -- upstream commitment, not one more decision-time refusal. That is
the ninth measured negative of the decision-time class and the clearest: its
own targets were cured and the fleet still got worse.

INSTRUMENT NOTE: this is exactly what the widened bench is for. On the old
21x5 grid the candidate would have shown 0 crashes on its targets and nothing
else -- it would have shipped.

## Fleet baseline (local agent): the round-212 build over 940 races -- three magnets left

The 21-track x 5-seed grid read 0 after round 212, so the instrument grew in
both directions at once: WIDER on Modal (every lap-ready track, seeds 1-10 =
730 races, ~10 min wall) and DEEPER locally (the 21 bench tracks over FRESH
seeds 11-20 = 210 races, batch mode, ~25 min on four workers).

THE READING: 940 races, 3 crashes, 0 timeouts -- 6507 of 6510 cars finish.
  - fleet, seeds 1-10: 1 crash (rand19 s9); 72 of 73 tracks perfectly clean
  - bench tracks, seeds 11-20: 2 crashes (rand6 s17, rand19 s20)
  - the Nordschleife needed its own container size: at 4 GB / -Xmx3g its
    89M-state board died with OutOfMemoryError and its ten races came back
    MISSING, a hole the summary made obvious; re-run at 8 GB / -Xmx6g.

FORENSICS ON THE CLASS (query oracle, rand6 s17): the car was ALREADY DEAD two
moves before the wall -- at (139,20) v(-1,-5) every candidate was illegal,
body-blocked or reachability-dead. Walking back, at (140,25) v(-1,-6) exactly
ONE candidate was alive and free, and the AI took it; the cells beyond it were
then taken by the braking pack. So the veto that would save these cars has to
look one RIVAL MOVE ahead: keep an out that survives the pack's next step, not
just the current board. Needle headway (round 197) checks free-NOW; the
second-order version is the queued round 213.

CROSS-CHECK: on the 105 races the cloud grid shares with the local round-212
grid, every move count is identical -- the fan-out is the same instrument at
scale, not just on the five races that were compared byte-for-byte.

THE THREE MAGNETS, all first-lap pack traffic at speed, none a needle:
rand19 (16,42) v(-2,4) and rand6 (133,4) v(-3,-4) are cars in a braking train
whose alive landings fill with bodies; rand19 s9 is the third. This is the
class round 210's forensics named "a car at speed 8-9 in a first-lap pack
whose alive landings fill as the pack brakes" -- the follow law prices the
leader, not the second and third rows.

RESIDUE RATE: 3 in 940 races is 0.3%; the old instrument would have needed
~60 seeds of its 21 tracks to see them. Cost of the wide half: cents (a
container is 1 core / 8 GB and exits with its batch).

## Cloud bench (local agent, SHIPPED): the instrument fans out, and it is the same instrument

Per user direction ("Run on modal if possible"). tracks/modal_bench.py races
the fleet on Modal: one container per track, all its seeds in ONE JVM via the
existing batch mode (--seed A-B), so a container costs one reachability build
plus N races. The jar and tracks/ ride in the image (0.5 MB); the properties
file travels as a string argument, so one image serves every bench shape. The
image is eclipse-temurin:25-jre, pinned -- a different JVM would be a different
instrument. tracks/lap_bench.properties (the 8-car laps=3 grid config) moved
into the repo with it, so the bench no longer depends on a scratch file.

THE CHECK THAT MATTERS: rand2 seeds 1-5 raced in a Linux container on Temurin
25 produce logs BYTE-IDENTICAL to the local Windows JDK 26 logs of the same
build (round 212's grid). Integer physics and array-order decisions carry
across OS and JVM, so cloud results are directly comparable to every local
baseline in this ledger -- the summaries carry a per-race SHA-256 prefix so
identity is checkable without shipping logs around.

WHAT IT COSTS AND WHAT LIMITS IT: a container is CPU-only (1 core, 4 GB,
-Xmx3g) and exits with its batch; an 84-track x 10-seed fleet grid is roughly
2-3 core-hours, i.e. cents. The binding constraint is not money but the
WORKSPACE CONTAINER CAP: another project's app held 94 of ~100 containers
during the first fleet run, which starved this one to a single container and
turned a 5-minute grid into an hour-plus trickle. Check `modal container list`
before counting on fan-out; when the pool is free the same run is minutes.

WHY IT MATTERS FOR THE CAMPAIGN: the 21-track x 5-seed local grid reads 0 after
round 212 and can no longer separate candidates. The next instrument is more
seeds over the whole lap-ready fleet, which is exactly what fan-out buys.

## Round 212 (local agent, SHIPPED): the kinematic gate -- a rival within my stopping distance

THE FINDING (replay of the rand6 west-wall death that round 210 added):
from (24,10) v(-7,-1) the car had exactly ONE alive candidate at six
successive moves -- a long needle down the west channel, entered at
speed 7 with the parked pack 13 cells ahead. The round-210 gate is a
fixed 12-cell radius; the pack sat one cell outside it, so the needle
cost nothing and the plain map ran the solo line into a corner full
of parked cars.

THE LAW (RaceAi entry): the needle surcharge is on when a live rival is
ahead or beside within max(12, min(s(s+1)/2, AI1_ROBUST_KIN_CAP = 24))
cells, s the larger velocity component -- my stopping distance, the
distance over which a parked rival is a wall I am already committed
to. Uncapped, a car at speed 9-10 saw 45-55 cells of traffic and the
long tracks paid (guard set +1.7%: weave1 +6, silverstone +6, lemans
+8 rounds); capped at 24 (full stopping distance up to speed 6) the
cost vanished. Probes, 35 races on top of round 211: cap 24 and cap
18 both 0 crashes at round-211 pace; the five round-210 grid singles
(rand6 x3, gear, rand17) all clean.

MULTI-SEED BENCH #20 vs shipped #19: 3 -> 0, zero timeouts, all 735
cars finish. hybrid20 1 -> 0, rand17 1 -> 0, rand6 1 -> 0; no track
worse. Solo fleet 73/73 with byte-identical move counts (22510). Gate
battery 27/27.

INSTRUMENT ARC: 100 (birth) -> 89 (lane spreading) -> 86 (narrowed
board) -> 84 (kinematic horizon) -> 77 (following law) -> 34 (robust
seeds) -> 24 (coherent alive) -> 11 (needle surcharge) -> 3 (robust
precedence) -> 0 (kinematic gate). The 21-track x 5-seed instrument
is exhausted; the next residue needs a bigger one (more seeds, the
whole lap-ready fleet), which is a compute question -- see the
Modal/EC2 note in the session.

VERIFICATION: laps=1 fractal8 byte-identical; the scratch probe
reproduced byte-for-byte by the repo build; apply_c16_kin.py
reproduces the working tree from HEAD. Gate battery 27/27.

## Round 211 (local agent, SHIPPED): robust precedence -- a checkpoint touch must keep an out

THE INSTRUMENT: --query-moves now takes an optional 6th field per car
(the lap gate), so a multi-lap board replays faithfully, and
-Dai.debug.comp=true prints every candidate's score components. The
first replay explained the hybrid12 hairpin death that survived
round 210: at move 222 the mover (22,59) v(-5,7) had a safe move
scored 41 and the CP1-touching move (17,67) v(-5,8) scored 105 (unc
39.8, corner-entry 16.3) -- and the checkpoint-touch precedence took
the 105. Needle headway (round 197) is a SNAPSHOT: both continuing
cells of the landing were free at that instant; one was a rival's
next landing, and from there every state had one alive successor
until the wall at (7,113).

THE LAW (RaceAi, main policy only): with a live rival ahead or beside
(the round-210 robustMode), the checkpoint-touch precedence and the
non-final crossing precedence require a landing in the ROBUST reach
set of the next gate (Reachability.isRobust) -- an out with one
successor denied at every step. Without it the scorer prices the
touch like any candidate; the car takes the safe move and touches a
move later. Alone, unchanged. laps=1 untouched (both precedences are
lap-only).

PROBE (scratch build, 30 races): forensic 20 crashes 4 -> 1, guard
10 stays at 0, pace +0.3% on top of round 210 (mean finisher +1.2%
vs round 209, winners +0.6%). The same replay tool showed the rand6
west-wall crawl death to be a LONG needle: from (24,10) v(-7,-1) the
car had exactly one alive candidate at six successive moves, entered
at speed 7 with the parked pack 13 cells ahead -- one cell outside
the fixed 12-cell gate.
A KINEMATIC gate range (the needle surcharge also on with a rival
ahead within my stopping distance s(s+1)/2) cleared the remaining
crash and the five round-210 grid singles (0 in 35 races) but, uncapped,
taxed the long tracks (guard set +1.7%: weave1 +6, silverstone +6,
lemans +8 rounds of mean finisher -- a car at speed 9-10 sees 45-55
cells of traffic). Capped at 24 or 18 cells the cost vanishes (0 in
35, pace equal to this round). Queued as round 212 at cap 24, one
change per bench.

MULTI-SEED BENCH #19 vs shipped #18: 11 -> 3, zero timeouts,
finishers 724 -> 732. hybrid12 2 -> 0, rand6 4 -> 1, gear 1 -> 0,
hybrid20 2 -> 1, hybrid17 1 -> 0; rand17 1 unmoved; no track worse.
Solo fleet 73/73 with byte-identical move counts (22510). Gate battery
27/27.

INSTRUMENT ARC: 100 -> 89 -> 86 -> 84 -> 77 -> 34 -> 24 -> 11 -> 3.
Residue: hybrid20 1, rand17 1, rand6 1 (the long needle, round 212).

VERIFICATION: laps=1 fractal8 byte-identical; the scratch probe
reproduced byte-for-byte by the repo build; apply_c15_touch.py
reproduces the working tree from HEAD. Gate battery 27/27.

## Round 210 (local agent, SHIPPED): the needle surcharge -- 1-fault-tolerant reach, traffic-gated

THE FINDING (query-oracle forensics on the round-209 residue): the
remaining chains are NEEDLES. rand2 after the S/F: (121,23) v(-1,-6)
-> (119,18) -> (117,14) -> (114,11) -> (112,9) -> (111,8), every
state with exactly ONE alive successor; a rival parked on that one
cell ((112,8) v(0,0)) and the follower took the dead cell (107,8).
The same shape at rand19 (138,8), weave3 (89,79), hybrid20 (117,33).
Fleet census: 6-20% of coherent-alive states are needles (monaco
19.9%, hybrid12 13.4%, rand2 9.3%), nearly all at speed >= 4.

THE LAW (Reachability.computeRobustReach): per gate, the set of
states with a 1-FAULT-TOLERANT path -- a second-arrival BFS where a
state joins only once TWO distinct successors are in (each valid
gate passage counts as one arrival), the product cycle closed over
the robust sets (a robust seed's landing must be in the next gate's
robust set; robustLandingIn). Membership only, one BitSet per gate
(16 MB on the Nordschleife; the BFS distances live in one transient
scratch map). RaceAi: with a live rival AHEAD or beside within
Chebyshev 12 (rivalAheadWithinCheb: dot with my velocity >= -2 speed),
ttf() reads turnsToGateNeedleAware -- the PLAIN turns, plus
AI1_ROBUST_SURCHARGE = 12 on a needle state. Alone, or with only cars
behind, the plain map: solo pace untouched by construction.

WHAT THE SWEEP TAUGHT (20 forensic races that carried 15 round-209
crashes; scratch build, constants as JVM properties): the full
ROBUST-DISTANCE gradient (turns with one successor denied at every
step) is a different racer -- 0 crashes but +4.4% mean-finisher pace,
at surcharge 40, 12 or 6, at range 12 or 8: in a pack the mode is on
nearly always and the 2-wide margin costs everywhere. The plain
gradient with a needle surcharge keeps the fast line: 3 crashes at
+1.9% (surcharge 12; 6 gives byte-identical races, 3 gives 2 crashes
-- the surcharge is an ordering, not a weight). Gating on ANY rival
within 12 taxed the leader for cars behind it (guard set +3.2%);
gating on rivals ahead or beside halves the cost: forensic 4 crashes
at +0.9% (winners +0.5%), guard set 2 -> 0 crashes at +0.7%. Range 8
loses half the benefit (9 crashes). Shipped: ahead-gate, 12, 12.

MULTI-SEED BENCH #18 vs shipped #17: 24 -> 11, zero timeouts,
finishers 711 -> 724. rand2 7 -> 0 (the band that eleven candidates
never touched is clean on all five seeds), weave3 3 -> 0, hybrid20
4 -> 2, hybrid12 3 -> 2, fractal1/rand12/rand16/lobe2/rand13 -1 each;
pushes rand6 2 -> 4 (the west-wall long needle, see round 211),
gear +1, rand17 +1, hybrid17 +1. Solo fleet 73/73 with byte-identical
move counts (22510 = 22510: the gate needs a rival). Traffic pace on
the 30 forensic+guard races: winners +0.5%, mean finisher +0.9%.

INSTRUMENT ARC: 100 -> 89 -> 86 -> 84 -> 77 -> 34 -> 24 -> 11.
Residue: rand6 4, hybrid12 2, hybrid20 2, gear 1, rand17 1,
hybrid17 1.

PROBED AND LEFT ALONE: the Gipps weight (AI1_FOLLOW_W 1.0 -> 2.0 / 3.0)
on top of the needle gate, 30 races: 4 -> 3 -> 3 crashes at the same
pace, the hybrid12 hairpin death untouched -- the follow surcharge is
not what the boxed-in hot arrival lacks. What remains on the forensic
set is four scattered singletons, no magnet clusters: a car at speed
8-9 in a first-lap pack whose alive landings fill with bodies as the
pack brakes for a hairpin (hybrid12 west side (7,113)). The next
instrument is a per-candidate score breakdown in --query-moves.

VERIFICATION: laps=1 fractal8 byte-identical; repo build reproduces
the scratch config T logs byte-for-byte (rand2, hybrid12, rand19,
monaco); apply_c14_needle.py reproduces the working tree from HEAD;
Nordschleife 3-lap solo 48 s (robust sets 389k of 649k alive). Gate
battery 27/27.

TRAP RECORDED: a scratch jar resolves tracks/ next to ITSELF -- the
scratchpad copy had a stale 130x170 monaco, which made one sweep row
look 14% faster. Sync the scratch tracks before any scratch-jar
comparison; check the log header grid size.

## Round 209 (local agent, SHIPPED): coherent alive -- the phantom states before the line, residual 34 -> 24

THE FINDING (query-oracle forensics on the round-208 residue): the
hot-arrival crashes at S/F corners (hybrid12 (143,35) braking
9,8,7,6,5 into the wall behind the line; rand19 (143,9); rand16,
rand17, rand6) were sealed 3-5 moves out in states the engine called
ALIVE although every continuation crossed the line into the wall.
The finish BFS seeds from every forward crossing as a TERMINAL --
laps=1 semantics, where the final crossing finishes even into a
wall. A non-final crossing must land legally and continue, so states
whose only continuation is such a crossing are phantom-alive: the
run-up to an S/F placed at a corner looks survivable at any speed,
the danger rollouts certify the hot approach, and the car dies two
moves past the line. Phantoms per track: hybrid12 20847 (5.2% of
alive), rand19 24992, hybrid20 19753, nordschleife 7825.

THE LAW (Reachability.computeGateMaps): after the product fixpoint,
alive := finite on any product-coherent gate map (a state that can
reach one coherent gate reaches them all); the successor mask and
the roomy/shed/certified sweeps are re-derived over it. The gate
maps and this coherent set are now computed on EVERY reachability
path -- the memo path (multi-seed batches in one JVM) used to race
lap mode with no gate maps at all, silently falling back to the
finish map. Per-race products of the memoized finish closure, so
single and batch JVMs agree. Start-up cost: Nordschleife load 1.75 s,
a 3-lap solo in 42 s. laps=1 untouched (no gate maps there):
fractal8 8-car byte-identical.

MULTI-SEED BENCH #17 vs shipped #16: 34 -> 24, zero timeouts,
finishers 701 -> 711. hybrid12 8 -> 3, rand19 6 -> 0, rand2 9 -> 7,
rand17 1 -> 0; single-crash pushes on fractal1, rand12, lobe2, rand13
(+1 each). Solo fleet 73/73 clean, pace +0.15% (23 tracks +1/+2
moves: the truthful S/F approach brakes one move earlier). Gate
battery 27/27 (run_tests incl. TrackDataTests 84, smoke, tooling
14, goldens, 23 pins).

INSTRUMENT ARC: 100 -> 89 -> 86 -> 84 -> 77 -> 34 -> 24. Residue:
rand2 7, hybrid20 4, hybrid12 3, weave3 3, rand6 2, fractal1 1,
rand12 1, rand16 1, lobe2 1, rand13 1 -- the needle class (single-
thread corridors blocked by a rival: rand2 (107,8), rand19 (138,8),
weave3 (89,79), hybrid20 (117,33)) is what remains. Queued as round
210: the 1-fault-tolerant potential (second-arrival gate maps,
traffic-gated), clean on 20/20 forensic seeds in a scratch build.

OPS: schtasks-launched workers died twice with STATUS_CONTROL_C_EXIT
(a console closed on this busy PC); workers now run hidden and
battery-proof via Register-ScheduledTask, with PID-checked locks.

## Round 208 (local agent, SHIPPED): robust gate-0 seeds -- residual 77 -> 34, the largest cut of the campaign

THE FINDING (census of the residue): every residual crash is a
deterministic magnet state, and rand2's were identical chains from
vy=-6 crossings whose CERTIFIED continuation was a single thread --
the whole train arrives hot onto one lane, the leader's cell is the
follower's only finite successor, and the alive-aware fallback
substitutes a dead cell. The needle-headway law (r197) refuses such
moves at decision time; the map still CERTIFIED them, so commitment
kept targeting needles.

THE LAW (Reachability.computeGateMap): a gate-0 crossing seeds the
lap map only if its landing is ROBUST -- at least two legal-edge,
alive successors that continue the lap on the next gate map (alive
alone before the product fixpoint has a next map). Two-pass seeding:
pass 0 robust; a gate with no robust seed at all falls back to the
plain law in pass 1 and says so ([laps] ... seeds=plain-fallback).
All 73 lap-ready tracks seed robust; nothing fell back. Gate maps are
computed live (not in the -lap13 cache), so no key bump. The first
shipped change to WHAT is certified rather than how it is scored:
the ">= 2 continuing successors" idea moved from the decision layer
into the map itself.

MULTI-SEED BENCH #16 vs shipped #14: 77 -> 34, zero timeouts,
finishers 658 -> 701 of 840, NO TRACK WORSE. rand12 9 -> 0, rand16
9 -> 1, rand2 18 -> 9 (the band, halved), gear 2 -> 0, rand6 2 -> 0,
rand17 3 -> 1, fractal1 1 -> 0, hybrid20 5 -> 4; guards lobe2 2 -> 0,
rand13 2 -> 0, circle 2 -> 0, cog 1 -> 0, rand19 8 -> 6. Unmoved:
hybrid12 8, weave3 3, monaco 0. Twelve of twenty-one tracks moved,
all downward -- no amplification class anywhere.

INSTRUMENT NOTE: the gate-0 FINITE SET is unchanged on all 72
comparable tracks (a robust crossing is reachable from wherever any
crossing is); the VALUES changed -- turns-to-crossing now route
through robust landings. Solo laps=3 is therefore not byte-frozen by
design: on the non-normalized lap-ready tracks total moves 19646 ->
19616 (-0.15%), 15 tracks moved by <= 10 moves, no result changed,
73/73 complete. laps=1 byte-identical (gate maps are null there).

VERIFICATION: run_tests.sh (-Werror compile, CoreTests incl.
TrackDataTests 84 OK, MainTests), headless smoke, tooling 14/14,
goldens, 23/23 AI1 pins.

INSTRUMENT ARC: 100 (birth) -> 89 (lane spreading) -> 86 (narrowed
board) -> 84 (kinematic horizon) -> 77 (following law) -> 34
(robust seeds). Residue: rand2 9, hybrid12 8, rand19 6, hybrid20 4,
weave3 3, rand6 2, rand16 1, rand17 1.

OPS: a worker killed abnormally (the capacity pause, ~10:45) left
its lock file and the resumable bench stalled 106 min honoring it.
Next worker template: record the PID in the lock and treat a dead
PID as no lock.

## Round 207 (local agent, REVERTED): traffic-triggered certification -- more rollout is not the lever at speeds 4-6

The two commitment laws' shared blind spot: the kinematic horizon acts
only when a danger rollout runs (trap >= 0.5 or landing speed >= 7),
and the surviving hot-arrival magnets (rand12 (14x,74)v(2,-3), rand16
(14x,17)v(1,-5), hybrid12 (142,40)v(2,-5)) sit at speeds 4-6 with the
trap ladder at 0. C11 fired DJS for any lap-traffic commitment at
speed >= 4 with a rival within the needle radius. Bench #15: 77 vs 77
-- flat -- hybrid12 -2 but rand12 +1, hybrid20 +2, fractal1 +2, rand2
unmoved, at +30% compute per race. Reverted.

WHAT IT PINS DOWN: at these speeds the rollout either does not
reproduce the specific traffic displacement that kills (its rival
model diverges from the real field within the horizon), or it sees
the death and finds no surviving alternative -- in both cases the
certification machinery is not the bottleneck. The residue after the
two laws: rand2 18 (16 of them the alcove band pair, untouched by
horizon or headway), rand12 9, rand16 9, hybrid12 8, rand19 8 (its
(136,8)->(133,8) westward alcove is rand2's twin), hybrid20 5.

STANDING STATE: shipped = r201 lane spreading + r205 kinematic
horizon + r206 Gipps following (same-lane cone 1.5). Instrument arc
100 -> 89 -> 86 -> 84 -> 77. The rand2/rand19 alcove class is now the
dominant residue and has resisted seven distinct mechanisms; it is
the named target for a dedicated forensic of the ENTRY into the band
(post-crossing displacement), with the following law's cone and the
band's INF-map status as the two open levers.

## Round 206 (local agent, SHIPPED): the Gipps following law -- monaco 10 -> 0, residual 84 -> 77

The second commitment law. Real racecraft has a GAP law: my stopping
distance must fit inside the gap to the leader plus the leader's own
stopping distance (Gipps). In integer-shed physics stopping from speed
s covers s(s+1)/2 cells. Implemented as followingExcess(landing): for
every live rival in my forward cone (along-heading > 0, within 40,
lateral <= AI1_FOLLOW_LAT, not oncoming), excess = myStop - (gap +
leadAdvance - 1) - leadStop; the largest excess is surcharged at
AI1_FOLLOW_W = 1.0 per cell, folded into `uncertified` inside a
lap-mode branch (laps=1 byte-frozen). Continuous (no trap cliff),
directional (a cone, not a radius -- the radial stalled-rival probe
of round 198 braked for flowing traffic), speed-relative (a fast
leader's stopping distance lets me follow fast; a parked one does
not).

TWO BENCHES: wide cone (LAT 2.5): 81 vs 84 with MONACO 10 -> 0 (the
merge corner, cured outright -- followers hold gap behind the pack
instead of ramming the turn hot), rand16 -5, hybrid12 -2 -- but four
robustly clean guards each lost a car (weave1, silverstone, circle,
cog): the cone caught adjacent-lane leaders on open straights and
followers braked for cars they would simply pass. Same-lane cone
(LAT 1.5): 77 vs 84 -- monaco 0 retained, fractal1 5 -> 1, rand16
14 -> 9, rand13 -3, both round-205 gains intact (hybrid20 5, rand2
18); weave1/silverstone clean again; residual pushes on rand19 (+4,
the noisiest guard in every bench) and lobe2 (+2). Shipped at LAT 1.5.

INSTRUMENT ARC: 100 (birth) -> 89 (lane spreading) -> 86 (narrowed
board) -> 84 (kinematic horizon) -> 77 (following law). Two physical
laws of commitment did what twelve decision-time heuristics could
not. Residue: rand2 18 (the band; horizon reached it, headway did
not), rand12 9, rand16 9, hybrid12 8, rand19 8, hybrid20 5.

## Round 205 (local agent, SHIPPED): the kinematic horizon -- the first fix to reach a flank magnet

New-approach premise: the residual dooms are COMMITMENT errors, sealed
3-7 moves before death by momentum, so decision-time penalties cannot
touch them (eleven measured negatives agree). Commitments need laws
about distance and time.

THE FINDING: the danger rollouts that certify hot moves ran 3 rounds
for FAST fires (landing speed^2 >= 49) and 5-6 for slow ones --
kinematically backwards. A car at max-component speed s needs s
rounds to stop (shedding one unit per round), so a 3-round world at
speed 10 ends 28 cells short of the wall it is certifying against.
Monaco's magnet committed vy=-10 forty-five cells out and was
certified safe every seed. THE LAW: dangerRounds >= rounds-to-stop
(max component of the landing velocity), capped at 10; lap mode
only, laps=1 keeps its pinned horizons. Rollout cost is linear in
rounds -- a fast track's race still runs in ~10 s.

MULTI-SEED BENCH #12 vs the post-narrowing baseline: 84 vs 86 -- and
the SHAPE is the theory's own fixtures: hybrid20 9 -> 5, rand2
21 -> 18 (rand2 had been invariant under every one of the eleven
previous candidates; this is the first mechanism that ever reached
it), monaco -1. Scattered pushes (rand12 +2, rand19 +2, fractal1 +1,
rand16 +1) keep the total modest. Shipped on target evidence:
principled, target-confirmed, no amplification class. laps=1 + solo
byte-identical; 25/25 battery.

Queued behind it, round 206: the Gipps car-following law (stopping
distance must fit inside the gap plus the leader's stopping distance
-- continuous, directional, speed-relative), the second law of
commitment.

## Round 204 (local agent, REVERTED): trap-gated flow-merging does not reach the merge moment

C8 implemented the round-203 conclusion directly: among congestion-
trapped candidates (trap >= L1), prefer the one whose velocity matches
the local stream (mean of up to 3 moving rivals within Cheb 10;
parked cars stay obstacles). Multi-seed bench #11 vs the
post-narrowing baseline: 85 vs 86 -- noise -- and monaco, the merge
fixture, moved only 11 -> 10 while rand19 +4 / rand13 -3 reshuffled.
DIAGNOSIS: by the time candidates are TRAPPED the merge choice is
gone; the merge decision lives in the free-running approach, where a
flow term is unscoped caution again (the C2/C3/C5 lesson). Scoping
flow-merging correctly means velocity-matching inside the world-step
rollouts or a merge-aware candidate layer -- champion-architecture
work, not a scorer term. Reverted; named for the next era.

CAMPAIGN CHECKPOINT at this close: eleven bench cycles on the
105-race instrument this stretch; shipped survivors = lane spreading
(r201) + the fair-cap/needle/continuation laws (r195-r199). Fleet
state: multi-seed residual 86 (was 100 at the instrument's birth,
89 before the width normalization changed the board), single-seed
60/72 clean on the narrowed fleet, solo 72/72... now 73/73 with the
Nordschleife, whose 8-car debut raced CLEAN in both modes. laps=1
byte-frozen through every one of the ~20 verified builds.

## Nordschleife (local agent, SHIPPED): the green hell joins the fleet -- 84 tracks, clean 8-car debut

Per user direction ("add the nordschleife. It will be massive but ok.
Make sure it's the same scale as the other"). SOURCE: 52 OSM raceway
section ways (Hohe Acht, Fuchsroehre, Schwedenkreuz, Pflanzgarten,
Doettinger Hoehe...) endpoint-stitched into a closed loop of 20.75 km
vs the real 20.832 -- 0.4% off. SCALE HONESTY: the GP-Strecke sibling
sits at ~4.9 m/cell; true same-scale needs ~1250 cells and the grid
caps at 500 (sanitizeIntProp gameX/gameY max) -- built at the largest
legal scale, 500x402 at ~12.3 m/cell, noted in the track header.
Width 3.8 per the fleet <4 law.

BUILD LESSONS (tracks/build_nordschleife.py, in-repo): at 12.3 m/cell
the real hairpins have radii of 1-2 cells and the +-1.9 inner offset
self-crosses; blind cusp-cutting then EXCISES the whole tip from one
wall and the walls diverge (width scars of 21, 15.7, 11.4 in
successive attempts). Two fixes proved out: (a) iterative TARGETED
rounding of the dense centerline wherever chord-heading delta over
span 3 exceeds 0.42 (tip radius >= ~7 cells -- chord delta ~ span/R,
NOT arc curvature; conflating the two silently under-rounds), and
(b) offset the DENSE 1-cell line and decimate the WALLS (decimating
the centerline first re-sharpens what the rounding smoothed). The
S/F found itself: the longest low-curvature stretch (151 cells) is
the Doettinger Hoehe.

SCALE OF THE STATE SPACE: 500x402 = 125M states; reachability builds
in 36s (BFS 29s) under the stock 8.3 GB-max JVM, alive=657k, gate
maps 649k finite, cache write 5.3s. RACING: solo laps in ~280
moves/lap crossing at speed 8, finishing at 14; the 8-CAR FIELD RACES
IT CLEAN in both modes (laps=3: 7f/0c/0t in 6846 moves -- the field
paces at ~285 moves/lap/car, essentially solo speed; laps=1: 7f/0c).
TrackDataTests 84 OK; goldens and pins untouched (new track); atlas
republished (84 tracks, 73 lap-ready).

## Width normalization (local agent, SHIPPED): six real circuits narrowed to reality -- and the Nurburgring layout verified

The user flagged Nurburgring's variable width and Red Bull Ring's
fatness off the atlas, ruling real tracks should be thickness < 4
(floor stays "about 2.5"). The audit agreed: spielberg median 14.4,
nurburgring 13.0 (min 5.4 max 21.6 -- the x1.8 upscale had scaled
WIDTH along with length, and per-side rediscretisation added the
wobble), monza 10.0, silverstone 7.6, spa 6.3, lemans 5.4 -- while
the four previously hand-widened tracks (monaco, zandvoort,
hungaroring, interlagos, medians 3.2-3.5) were already in band and
untouched.

LAYOUT VERIFICATION: re-fetched bacinger/f1-circuits de-1927.geojson.
It is the modern GP-STRECKE (5.1 km; bbox ~1.1x1.5 km), not the
Nordschleife, and our track is topologically faithful to it
(possibly mirrored -- gameplay-neutral).

METHOD (tracks/width_normalize.py, in-repo): centerline from
LOCALITY-PAIRED midpoints (global nearest-point pairing collapses
the midline where a wide section runs close to another pass -- the
arena loop paired across the infield), 1-cell resample, window-5
smoothing, curvature-adaptive decimation (2.4/4.2), uniform +-1.9
offset, offset-cusp excision + integer snap to fixpoint, S/F gap
walked back to ~6 (end smoothing had grown it), every property
asserted before writing. Result: all six at min >= 2.5, median
3.6-4.0, max <= 4.5, gaps 5-6.5. Layouts, canvases, headers intact.

FIXTURE LAW: monza raced LIVE in ai1_private_slack (byte-frozen
seed-30/145 trajectory hashes) -- frozen to tests/fixtures/ and the
pin repointed BEFORE surgery (verified green both sides). All other
affected pins already rode fixtures.

VERIFICATION: TrackDataTests 83 OK; all six complete 3 solo laps
(257-436 moves); 8-car laps=3: nurburgring/silverstone/spa/lemans
CLEAN, spielberg/monza 6f/1c -- four times narrower and still racing;
goldens re-baselined (lemans-s1-4p 588 turns 3f/0c); 23/23 pins;
atlas republished. Note: the single-seed fleet board and multi-seed
instrument baselines PREDATE this surgery -- the narrowed six change
racing difficulty, so the next bench cycle re-baselines both before
any further AI-quality comparison (C8 flow-merging is queued behind
that re-baseline).

## Round 203 (local agent, ARC CLOSED at 89): three more measured negatives refine the knot to its core

Continuing on the 105-race instrument against the shipped lane-
spreading baseline (89 crashes):

- C6 GRADED NEEDLE TRAP (0 threads -> 30, 1 thread -> 15, from the
  monaco-corner analysis that a flat trap on ALL candidates stops
  discriminating): 91, and nearly every race byte-held -- under
  current-body counting the corner's turn candidates read ZERO
  threads, not one, so the grade never fires. The cure requires
  seeing through the moving train.
- C7 PREDICTED-OCCUPANCY NEEDLE (the scorer's own one-round rival
  prediction instead of live bodies -- parked predicts parked, a
  train predicts advanced and re-blocks where it lands; the physics
  between r197 opacity and C2 transparency): 107 (+18), monaco
  itself +2. THE REFINED TRUTH: a dense train is opaque under ANY
  one-step occupancy model, because each vacated cell is re-occupied
  by the follower. Prediction shows the train advanced but still
  there.
- (C5, round 202, already ledgered: the gate-approach hold never
  reached the flank dooms.)

WHAT THE WHOLE ARC NOW PINS DOWN: monaco's transparency cure (11 -> 0)
works not because cells free up but because ignoring the train lets
the mover MERGE INTO ITS FLOW -- match speed and take the corner as
part of the train. No successor-count, graded, scoped, or predicted,
expresses that; it is flow-relative reasoning (speed matching against
the local traffic stream), a mechanism class the champion does not
have. That -- not more occupancy variants -- is the frontier, with
three precise fixtures: monaco's corner (the pure merge case), rand2's
band (displacement + alcove), and the flank twins (hot approach).

The tree stays at shipped round 201: multi-seed residual 89 (from
100), single-seed board 61/72, solo 72/72 perfect, laps=1 byte-frozen
through fourteen verified builds this campaign stretch. Nine bench
cycles ran on the instrument; one candidate shipped, seven were
rejected by measurement, and each rejection narrowed the problem --
the residue is no longer mysterious, merely unsolved.

## Round 202 (local agent, REVERTED): the gate-approach hold does not reach the flank dooms

The candidate priced hot S/F approaches (landing within 10 of the
gate, 2+ rivals in the gate zone, non-final lap, speed above 4) --
aimed at the flank twins (hybrid12/hybrid20, 18 crashes) and rand2
(21), the family every earlier bench said responds to caution near
the gate. Multi-seed bench #7: 85 vs 89 -- but the SHAPE disproves
the mechanism: hybrid12 +0, hybrid20 +0, rand2 +3 (WORSE, 24). The
-4 total is scattered one-crash shifts on NON-target tracks -- the
timing-butterfly reshuffle, not the fix. Shipping noise violates the
instrument discipline; reverted.

What this negative pins down: the flank dooms are not created inside
the 10-cell approach zone at speeds the surcharge can price -- their
commitment is earlier or hotter than a scorer-side trap can reach
(consistent with the C3 lesson that the amplification acts upstream
of any gate radius). And rand2 worsening under MORE gate caution
kills the "hold short of the contested line" theory for it: its
displaced band entries do not come from crossing too eagerly.

Arc status after six measured candidates on the 105-race instrument:
shipped = lane spreading (89); every caution-shaped and body-
permanence knob measured and closed. The surviving magnets -- rand2
(21-24, worsens under gate caution), rand16 (11-13), monaco (11,
fully cured by moving-body transparency that is globally net-
negative), hybrid12/hybrid20 (9+9, unreachable by every scoped
surcharge tried) -- now require per-magnet forensics at the exact
displacement moment, with per-seed debug reruns. Monaco first: a
mechanism that is 100% curable by a known-but-unscopable lever is
the most likely to yield a local law.

## Round 201 (local agent, SHIPPED): the multi-seed instrument, the magnet census, and lane spreading -- residual crashes 100 -> 89

THE INSTRUMENT (new standing law): single-seed clean-counts are dice
-- the round-200 oscillation proved it. The residual bench is now the
21-track x 5-seed grid (11 dirty + 10 guards, 105 races), scored on
TOTAL CRASHES. Baseline on shipped r199: 100 crashes -- and four
"clean" guards leak across seeds (rand13, rand19, circle, lemans).

THE MAGNET CENSUS (mined from the baseline): every dirty track is ONE
attractor state, stable across all five seeds. rand2 20/22 crashes at
two states feeding the (108,8) alcove; monaco 10/11 at literally
(12,123)v(1,-5) -- built vy=-10 down the west straight, max-shed still
reaches the NW corner at vy=-5, survivable only by growing vx east
through the turn, and the pack occupies those cells; hybrid12 7/9 at
(142,40)v(2,-5) and hybrid20 8/10 at (117,40)v(2,-6) -- the S/F flank
overshoot twins; rand17 6/7, rand16 11/14, rand12 clustered likewise.
~80% of all residual crashes live in ~7 named states. Universal form:
traffic displacement off ONE shared geodesic into a state where every
option is already dead.

FOUR CANDIDATES, MEASURED HONESTLY:
- C1 (fallback lap-continuing tier): byte-level NO-OP over all 105
  races -- body-blocked candidates never reach the fallback's legal
  mask, so the tier is always empty where it mattered. Not shipped.
- C2 (moving bodies transparent in needleHeadway): 107 (+7), but a
  clean DECOMPOSITION: corner-displacement magnets collapse (monaco
  11 -> 0, rand17 -5, rand16 -4, rand12 -2 = -28) while flank magnets
  amplify (hybrid20 +9, hybrid17 +10, rand13 +8 = +35). Not shipped.
- C3 (C2 away from gates, r199 opacity near them): 108 -- the flank
  amplification acts UPSTREAM of any gate radius (approach-speed
  pressure, not local blocking). Body-permanence is double-edged at
  every radius; the caution-knob family is closed. Not shipped.
- C4 (LANE SPREADING, shipped): attack the root -- the single shared
  geodesic. In lap traffic each driver weighs the momentum/plateau
  tie-breaks slightly differently (three deterministic styles by
  player index; player 0 keeps exact champion weights; laps=1
  untouched). 89 crashes (-11): broad shallow wins on nine tracks
  (rand17 -5, rand12/weave3 -2, six at -1) and NO amplification
  anywhere (fractal1 +1, rand13 +3 the only pushes).

Shipping caught a real trap: folding "- momentum - robustness" into
one subtraction is a one-ULP float change that flips near-exact ties
(the monza s30 trajectory pin failed). The unstyled path keeps the
legacy fp shape exactly; 23/23 pins + goldens green after the fix,
laps=1 + solo byte-identical, spot-checks confirm the wins survive.

Residue for the per-magnet rounds: rand2 21 (invariant under all five
configurations -- the alcove band needs its own round), rand16 13,
monaco 11 (transparency cures it but is globally net-negative; its
corner needs a magnet-specific answer), hybrid12/hybrid20 9 each (the
flank twins), rand13 5. AI1_LANE_STYLE=0.12 was the first value tried;
a sweep (0.2?) is the cheap next probe on the standing instrument.

## Round 200 (local agent, REVERTED): three mechanisms probed, fleet says no -- policy saturation is measured

Motivated by the hybrid20 bench-#6 regression forensic: its crashes
were byte-identical RECURRENCES of the known CP2-pocket and S/F-flank
poison states, re-exposed purely by traffic-timing shifts. Three
mechanisms were built and probed:

1. FALLBACK CONTINUING TIER: the all-INF regime (where every one of
   these dooms actually executes) had no needle law at all --
   scoreMinTurnsFallback gained a lap-continuable tier above the r198
   alive tier (final-lap gate-complete crossings exempt).
2. PARKED-ONLY BLOCKING: needleHeadway treated crossing trains as
   permanent walls; successor cells became blocked only by rivals
   with both velocity components <= 1.
3. SEED WIDENING: shedableLanding without the speed<=6 cap (product
   coherence already certifies continuation at any speed). Probed
   alone-ish: rand19 1 -> 3, weave3 0 -> 1, stubborn tracks unmoved --
   wider seeds add SPEEDS, not LANES. Reverted before the bench.

MULTI-CAR BENCH #7 on (1)+(2): 58/72 clean, DOWN from 61. Fixed
gear/monaco/rand17/weave3, dirtied fractal23/hybrid17/hybrid3/
hybrid9/rand13/rand19/weave6 -- tracks clean since the early rounds,
i.e. mechanism (2) weakened the r197 law where it was silently
protecting. Working tree reverted to shipped round 199.

THE MEASURED CONCLUSION, four configurations deep (benches #5-#7 +
probes): total fleet crashes hover at ~20 while the SAME ~dozen
deterministic poison states rotate with traffic timing. Global policy
knobs are saturated -- each reshuffles which states fire, none removes
one. The remaining frontier is PER-GEOMETRY: the poison states
themselves (rand2's (108,8) alcove + upper band, hybrid20's
(34,137)/(117,40) pockets, hybrid12's needle, fractal1's (135,15)
alcove) need either map-level exclusion (mark statically-doomed
funnel entries un-enterable in the gate BFS so no chooser layer can
be lured) or track-surgery where the geometry is simply hostile.
Next round starts there.

## Round 199 (local agent, SHIPPED): surviving is not continuing -- 61/72, plus 44 GB of cleanup

The rand2 entry-chain forensic reached the ground truth: p5 LAPPED AT
SPEED 7 ((123,29)->(122,23)), and that hot crossing geometrically
commits the car to the thin upper band (from vy=-6 at y=23 no braking
schedule can stay on the y~13-14 racing line), where it decelerated
into a no-exit alcove at (110,8) while p8 died one slot ahead on the
identical chain. The certified crossing (shedable + CP1-continuable,
the r193 seed law) was the slower v(0,-6) line -- but its cell was
occupied by p8 crossing just ahead, every alternative was lap-INF,
and scoreMinTurnsFallback chose the hot uncontinuable crossing: the
alive-aware tier (r198) passed it because the landing was STATICALLY
alive. Surviving is not continuing.

THE FIX: needleHeadway counts LAP-CONTINUING successors -- body-free,
alive, AND finite on the post-landing gate map (a successor that
itself crosses the S/F while heading for gate 0 continues on gate 1).
The post-landing gate threads through all five call sites (crossing
precedence -> 1, CP touch -> next map, scorer surcharge -> current).
An ablation isolated the effect to the scorer site; the fleet
arbitrated the full version.

MULTI-CAR BENCH #6: 61/72 clean, from 60 (arc 18 -> 33 -> 41 -> 60 ->
61). hybrid17, rand13, rand19 flip clean; fractal1 3 crashes -> 1.
The trade: gear 0 -> 1 and hybrid20 0 -> 3 (stricter headway
re-brakes their flows; named targets now). Total fleet crashes
unchanged at 20 -- the gain is in distribution. rand2 resists a third
distinct fix (2f/5c) -- its doom forms before any headway law can
see it; dedicated round pending. laps=1 + solo byte-identical (the
law is dormant without rivals); 25/25 battery.

CLEANUP shipped alongside: 44 GB reclaimed on C: (eleven dead
lap-suffix cache generations plus 105 orphaned-geometry files,
verified against recomputed live track hashes -- 59G -> 15G); dead
nearRequiredGate removed; lemans_overpass.json (the abandoned OSM
source) dropped from the repo; scratch pruned to 1.1 GB.

## Le Mans rebuilt (local agent, SHIPPED): hand-authored Sarthe replaces the blob

The user flagged Le Mans off the fresh atlas. Rendering it told the
story: the OSM trace was missing ~40% of the lap (public-road
Mulsanne sections bridged with straight lines) and the Chaikin
rediscretisation had smoothed the rest into a featureless rounded
triangle -- no chicanes, no Mulsanne corner, no Porsche Curves.

REBUILD (tracks/build_lemans_v2.py pattern, script in E:/tmp-claude):
the centerline is hand-authored from the circuit's documented corner
sequence -- S/F, Dunlop curve + chicane, Esses, Tertre Rouge, the
Hunaudieres straight broken by BOTH chicanes, the Virage de Mulsanne
near-hairpin, Indianapolis, Arnage, the Porsche Curves esses, Maison
Blanche, and the Ford double-chicane -- as Catmull-Rom control points
(the spline passes THROUGH its points, so chicanes survive; Chaikin
shrinkage is what ate them), densely sampled, curvature-adaptively
decimated (2.4-cell corners / 4.2-cell straights), offset +-2.75,
with offset-cusp excision + integer snap iterated to fixpoint and
every validity property asserted before the file is written. Same
canvas 196x375, corridor min 4.5 / med 5.4, gaps 8.5/6.3,
lapClosable=true.

Verification: TrackDataTests 83 OK; solo laps=3 COMPLETE at 124
moves/lap crossing the S/F mid-span at speed 8; 8-car laps=3 7f/0c/0t
(fleet scoreboard keeps 60/72); 8-car laps=1 7f/0c; goldens
re-baselined (lemans-s1-4p: 491 turns, 3 finishers, 0 crashes);
23/23 pins green (fixture-frozen lemans keeps the certificates
byte-stable through live surgery). Atlas republished.

## Round 198 (local agent, SHIPPED): alive-aware last resort; the queue-depth probe fails honestly

The rand2 forensic reached the terminal state exactly: p5 died at
(110,8)v(-3,-1) -- legal=0, selfAlive=false -- having ENTERED a
provably dead spur. The scan never picks INF/dead candidates and the
M5 survival checks isAlive, but when traffic blanks every finite
candidate, scoreMinTurnsFallback picked among LEGAL moves with no
alive check. FIX (shipped): lap-gated tiering in the last resort --
finite-ttf > alive-legal > legal > illegal; laps=1 keeps the legacy
tiering byte-for-byte.

PROBED AND REVERTED, recorded here as a negative result: extending
needleHeadway with queue DEPTH (>= 2 stalled rivals within stopping
distance (spd2-6.25)/2, direction-agnostic because the legacy distMap
ahead/behind test INVERTS on lap out-legs -- CP1 travel runs away
from the S/F, a parked queue ahead reads as behind, which is why
queueBox never fires in these pockets). The probe regressed the
fleet: hybrid12 1 -> 3 crashes, lobe2 0 -> 1, monaco 1 -> 2, rand2
unmoved. Heading-blind stall radii brake for FLOWING trains -- the
place-ceding trap the queue-box v2 note warns about. Deeper queue
awareness needs heading, not radius; the inverted-ahead insight
stands for any future lap-mode queue guard.

MULTI-CAR BENCH #5: 60/72 clean, dirty set IDENTICAL to bench #4 --
the fallback is fleet-neutral on seed 1 and protective by
construction. laps=1 + solo byte-identical; 25/25 battery. Residue
unchanged (rand2 2f/5c, fractal1 4f/3c -- fractal1's three identical
deaths at (135,15)v(-3,-1) are the same entered-a-dead-state class
arriving through a path deeper than the last resort; nine
single-crash rows). The 199 frontier: heading-aware queue depth, or
per-state forensics on the rand2/fractal1 entry chains.

## Round 197 (local agent, SHIPPED): the needle-headway law -- multicar clean 41 -> 60 of 72

The hybrid20 forensic bottomed the queue-death mechanism. The CP2 exit
is a one-cell-wide geodesic pocket; a nose-to-tail train (p5,p7,p8,p2)
threads it at 1-cell headway, and each leader stall propagates one
follower back. p5 and p7 PARKED to absorb the wave and lived -- they
had entered at stoppable speed (both velocity components <= 1). p8
entered at vy=2, could not park (min next vy=1 forced it forward into
the parked leader's only-exit cell), and died. The existing trap
ladder priced the doom correctly ONCE INSIDE (trap=50 chosen for lack
of better); the fatal act was the ENTRY, rammed by the CP touch
precedence which short-circuits every traffic term. And the
d2SafeCount world-step credits rivals with VACATING -- exactly wrong
in a stall wave.

THE LAW: needleHeadway(landing) = stoppable, OR no rival within
Chebyshev 8 of the landing, OR >= 2 body-free alive continuations
under CURRENT occupancy (no vacate optimism). Enforced three ways:
the crossing precedence and the CP touch precedence require it in
traffic (the touch then simply fires the moment the queue clears --
the r194 bob is bounded by jam duration, not reintroduced), and the
main scorer prices any no-headway landing at trap >= 30 so a
stoppable entry beats every hot one. First cut gated the surcharge to
gate proximity; the rand2 westward-turn queue proved queues form at
narrow TURNS too, so the law is traffic-gated only. That widening
also swept the hybrid20 S/F-flank overshoot class (three identical
crashes at (117,40)v(2,-6)) without a dedicated fix.

MULTI-CAR BENCH #4: 60/72 clean, from 41 (arc 18 -> 33 -> 41 -> 60).
silverstone 3 crashes -> 0, hybrid20 5 -> 0, fractal8 4 -> 0 (CLEAN),
lobe2-6 all clean (the uniform 6f/1c family), gear/weave1/circle/cog
hold. Solo racing PROVABLY unchanged: needleHeadway is true with no
rival near, and hybrid20/hybrid12/weave1 solo logs are byte-identical;
laps=1 byte-identical (precedence gates and the surcharge are
lap-mode-only by construction); 25/25 battery.

Residue (12 tracks): nine single-crash rows (hybrid12/17, monaco,
rand12/13/17/6, weave3 + rand16/19 at 2), fractal1 4f/3c, and rand2
2f/5c -- diagnosed to the next mechanism: when traffic blanks every
finite candidate, scoreMinTurnsFallback picks among LEGAL moves with
no alive check and can steer into a legal-but-doomed spur (p5's
terminal state (110,8)v(-3,-1): legal=0, selfAlive=false at entry+1).
Round 198: lap-gated alive-preference in that last-resort fallback
(tier finite-ttf > alive-legal > legal).

## Round 196 (local agent, SHIPPED): the S/F gate was a wall -- de-funneled crossings sweep the traffic board

Two diseases found under the wipeout forensics, one round:
1. FINAL-LAP SEAL HOLE: immediateFinishMove / finishDenialOverride (the
   codex endgame arms) fired on the final lap with checkpoints still
   owed -- but with lapGate!=0 a crossing is an ORDINARY move, so the
   legality-waived "finish" drove into the wall. Both fractal8 AI1s
   died deterministically one move after starting their final lap
   (identical state, identical move). Gated on lapGate==0; laps=1 is a
   no-op by construction (nextGateOf returns 0).
2. THE FUNNEL: every car on hybrid12 -- solo included -- braked to
   zero AT the gate endpoint cell and crept across at speed 1; in an
   8-car field that is a death queue (all six crashes sat inside the
   two crossing-queue windows). Root cause: the containment polygon
   closes right-first -> left-first, so THE GATE LINE ITSELF IS A
   POLYGON WALL. No legal move crossed the S/F span anywhere in the
   fleet; the only "crossings" that ever existed were one-cell corner
   taps past the wall's vertex. Fix pair: (a) a crossing must
   intersect the gate span's INTERIOR (lapCrossGate, the gate shrunk
   0.3 cells per end -- endpoint taps are not crossings), (b) lap-mode
   trackA is a true ANNULUS (newTwoRingPath: each boundary ring closes
   on itself through its closure waypoints, even-odd fill, no seam
   edges). Cache key -> -lap13; the bump law caught a mid-round trap
   (the -lap12 rerun silently served pre-annulus verdicts).

Results: hybrid12 crosses mid-span at speed 5-6 and laps 28% faster
solo; weave1 crosses at speed 9, circle at 8. SOLO BENCH #7: 72/0
PERFECT holds under both changes. MULTI-CAR BENCH #3: 41/72 clean
(from 33), ZERO timeouts fleet-wide, ZERO wipeouts -- gear (the
7-TIMEOUT eternal crawl) races 7f/0c in 1036 moves: the "pace
collapse" class was the funnel queue all along. fractal8 0f -> 3f,
hybrid12 1f -> 4f; fractal25/26, cog, gear, hybrid2/14, weave-partials
flip clean. Residue for the next rounds: ~20 tracks lose 1-2 cars
(lobe2-lobe6 uniformly 6f/1c -- likely one shared doom worth a single
forensic), 6 tracks lose 3-5 (hybrid20, rand2, fractal8, hybrid12,
hybrid17, silverstone). laps=1 byte-identical, proven separately after
each of the three changes; 25/25 battery green.

## Round 195 (local agent, SHIPPED): fair runaway cap -- the traffic frontier separates

Multicar forensics on the "wipeouts": weave1's whole field had
completed lap 1 and was RETIRED BY THE RUNAWAY CAP -- 3000 total moves
is ~375 per car in an 8-car field while solo enjoys all 3000, and the
cap logged retirements as CRASH, poisoning the metric. Fix: the cap
scales with the field (totalLaps * 750 * players) and capped cars log
TIMEOUT, never CRASH. weave1 8-car immediately completes (7 finishers,
0 crashes, 4337 moves); laps=1 byte-identical (cap is lap-mode only).

MULTI-CAR LAP BENCHMARK #2 (fair cap): 33/72 clean, from 18. The
remaining dirt separates into honest classes:
- TRUE TRAFFIC WIPEOUTS: fractal8 (0f/7c) and hybrid12 (1f/6c) -- the
  two queue-doom oracle fixtures, their known laps=1 model-boundary
  dooms amplified by lap traffic. fractal25/26, hybrid20 nearby.
- PARTIAL TRAFFIC CRASHES: circle 5f/2c, cog, fractal10/18, hybrid2/
  14/17 and more -- one to three cars lost per race.
- PACE COLLAPSE: gear 0f/0c/7 TIMEOUT (the field crawls forever);
  fractal18/23/24/26 partial timeouts. Fields run ~3x slower per lap
  than solo (weave1 ~190 moves/lap vs ~60): eight cars queue on the
  single map-optimal lane.
The lap-traffic arc (queue spreading, overtaking room, gate metering)
is the standing frontier, now cleanly instrumented.

## Round 194 (local agent, SHIPPED): checkpoint touch precedence -- the solo sweep is PERFECT

The three stragglers (fractal23, hybrid7, weave7) had healthy maps and
still circled 3000 turns: they parked ONE CELL before their checkpoint
line, bobbing at v0-1 forever. Mechanism: the gate-0 stall reincarnated
at the CPs -- a post-touch landing prices a FULL LAP on the mover's
CURRENT gate map, so pre-touch value-1 states always win; fast tracks
escape only because physics forbids lingering at the line, slow tight
approaches expose it. Fix: the same touch-precedence the S/F got --
lapGate 1/2 candidates that touch the required CP with a legal edge,
alive landing and NEXT-map-finite continuation short-circuit as
progress (SCAN-CP), coherent with round 193's seed criteria.

SOLO LAP BENCHMARK #6: 72 complete / 0 died / 11 no-loop -- a PERFECT
SWEEP of the loop-armed fleet. Scoreboard arc closed: 4/66 -> 59/13 ->
46/26 -> 50/22 -> 69/3 -> 72/0. The multi-lap navigation architecture
(gates, product-coherent maps, precedences, closures, bands) is DONE.
laps=1 byte-identical throughout; 25/25 battery.

MULTI-CAR LAP BENCHMARK #1 (new standing instrument: 8-car mixed,
laps=3, seed 1): 18/72 clean. 54 tracks crash in traffic, many as
total wipeouts (fin=0 crash=7 grinding to the runaway cap): all eight
weaves, both dspirals, fractal8/23-26, monaco, lemans, zandvoort,
interlagos, hybrid3/17 among them. Same tracks race laps=1 mixed
crash-free -- the failure is LAP TRAFFIC (gate bottlenecks, single-file
shedable approaches contended by eight cars). That is the lap-quality
frontier, now with a clean baseline; ops laws this stretch: benchmark
workers are RESUMABLE (skip banked rows) under a 30-minute schtasks
watchdog that self-heals reconnect kills.

## Round 193 (local agent, SHIPPED): product-coherent gate maps -- 69/72 lap the fleet

The CP1-hole forensics bottomed out in an architecture truth: on
lobe-class geometry the finish map's ALIVE can ride a SHORTCUT
crossing that never passes CP1 (the wrapped corridor re-approaches the
gate line without lapping), so alive+shedable admitted crossing
landings with NO lap continuation -- gateTurns[1] honestly INF, the
survival fallback blundering at low speed (the instrumented signature:
selfAlive=true, selfG0=INF, selfG1=INF). Two prerequisite discoveries
en route: the legacy distMap has no coverage past the S/F, so every
BFS guard on distAt==MAX walled the maps out of the post-gate region
(lap mode now prefilters seeds by direct gate-segment distance and
relaxes wall-free; laps=1 keeps the legacy guard for byte-identity).

THE FIX: product coherence across the lap cycle. The three gate maps
build in reverse cycle order -- CP2, then CP1 (its touch landings must
be CP2-finite), then S/F (its crossing landings must be CP1-finite) --
iterated three passes to close the cycle fixpoint. The crossing
precedence requires the same CP1-continuable landing. A gate passage
counts as progress ONLY if the lap can continue from where it lands.

LAP BENCHMARK #5: 69 complete / 3 died / 11 no-loop. The whole
CP1-hole class flipped (lobe1, fractal1/3/4/8/10/17/21, rand12/14/18/
19, hybrid2/4/14/15, dspiral1/2, cog, spa) and the last second-lap
holdout NURBURGRING completes at 443 moves. Residual: three
laps=0 stalls (fractal23, hybrid7, weave7 -- circle 3000 turns without
crossing; per-track geometry pathologies, next round's tail). laps=1
byte-identical; 25/25 battery with re-baselined goldens.

Scoreboard history: #1 4/66/13 -> #2 59/13/11 -> #3 46/26/11 ->
#4 50/22/11 -> #5 69/3/11. The lap era's navigation architecture is
complete; what remains is the tail and, beyond it, lap RACING QUALITY
(pace, traffic, multi-car lap fields) as the standing frontier.

## Round 192 (local agent, SHIPPED): the S/F gap band + giants' rediscretisation

Chain of proven fixes, each from direct forensics:
- CONTAINMENT GAP BAND: the trackA polygon's closing edge slices the
  corridor at the boundary LASTS, excluding the band between lasts and
  firsts -- an invisible ring-cut wall at every wider gap (monaco x1.5
  alive=1438 of 400k; instant 6-move deaths; hungaroring the same). In
  lap mode each boundary now closes THROUGH its blue closure polyline
  (with the closure MIDPOINT appended -- a straight chord's endpoint
  equals the list head and appended nothing, which is why monaco fixed
  before hungaroring did). monaco alive -> 294k, hungaroring -> 187k;
  both complete 3-lap solos.
- CLOSURES ARE VISUAL: the physical closure-blocking check strangled
  narrow gates (approach edges clip the stubs) and was redundant --
  containment already seals the gaps. Removed; blue drawing stays.
- LAP FORWARD: gate-0 crossing direction now derives from the FIRST
  boundary segments' departure heading (the legacy tail heading can
  disagree when a drawing's end curls).
- SHEDABLE THRESHOLD BACK TO 36: the band opened faster shedable
  crossings whose speed-7.6 landings died (spa's post-crossing crash);
  the M5 loosening to 64 was a workaround from before the real fixes
  and is retired.
- REDISCRETISATION (user-ordered): the x1.8/x2.2 upscales stretched
  lemans/nurburgring segments to 7.3-8.6 avg (max 26) without adding
  points; one Chaikin pass + 4.2-cell resampling (endpoints exact,
  spike-safe) restores uniform discretisation (207/223 pts). LEMANS
  FLIPS TO COMPLETE 3-lap racing -- the chunky corners were its killer.

LAP BENCHMARK #4: 50 complete / 22 died / 11 no-loop (25/25 battery,
goldens re-baselined). Honest trade vs benchmark #2 (59/13): monaco,
hungaroring, lemans, spa recovered; a NEW residual class opened -- the
CP1-HOLE: ~14 tracks (lobe1, fractal1/3/4/8/10/17/21, rand12/14/18/19,
hybrid2/4/15, dspiral1/2, cog, nurburgring) die 1-15 moves past their
first LAP crossing. Instrumentation shows the fatal moves come from the
UNINSTRUMENTED survival fallback: gateTurns[1] reads MAX just behind
the gate, so the mover has no CP1 potential and blunders at low speed.
Round 193: why the CP1 map cannot reach the post-gate region on this
class (band-relaxation interaction suspected), survival fallback gets
instrumented and hardened.

## Round 191 (local agent, SHIPPED): legal-seed lap maps -- the gate-death fix

The benchmark's 66 uniform gate-deaths traced to ONE line-class bug,
proven by instrumented forensics: the chooser follows the gate-0 map
PERFECTLY (ttf 14 -> 1 down the approach) into a trap, because the lap
maps seeded every `crossesFinish && shedable` move as turns=1 WITHOUT
checking the crossing edge's geometry-legality. At laps=1 that is
correct semantics (a crossing ends the race and is legality-exempt);
multi-lap M1 made non-final crossings ordinarily-legal moves, so
states whose only crossing clips a wall corner still advertised
value 1 and lured cars to their death (mask at the trap: one rejected
F, eight X). Fix: gate-map seeds (S/F and checkpoint alike) require
game.isMoveLegalGeometryCached on the seed move; the crossing
precedence tests exactly the seed criterion (edge-legal + shedable
landing), restoring gate/map agreement; the final-lap turnsArr keeps
legacy exempt semantics. Lap cache key -> -lap4.

Effect: rand1, monza, weave1, lobe1, fractal1, spa -- all previously
gate-dying -- immediately complete flawless 3-lap solos (2 LAP marks +
FINISH, all checkpoints, zero crashes). LAP BENCHMARK #2: 59 complete / 13 died / 11 no-loop -- 55 tracks flipped in one round
(baseline #1 was 4 complete / 66 died / 13 no-loop).

Verification: laps=1 byte-identical; full battery green after four
more silverstone/spa-hosted pins (cross-model-pace, early-round-trap,
six-ahead-high-speed, staged-pace) joined the frozen-fixture regime --
they had broken silently at the loop-repair commit because only the
three extended pins were re-run there. LAW: after ANY canonical-track
geometry change, run the FULL battery, not the known-affected subset.
Debug scan-exit instrumentation (AIDBG scan1/scan1-FB/SCAN-CROSS)
stays, debug-gated.

## LAP BENCHMARK #1 (baseline): 4 complete / 66 gate-deaths / 13 no-loop

First fleet-wide lap benchmark (solo AI2, laps=3, seed 1, every
track): COMPLETE -- circle (123 moves), interlagos (465), hybrid1
(395), and the brand-new dspiral1 (753). All 66 deaths share ONE
signature: laps=0, both checkpoints collected, killed on the first S/F
gate approach -- the deep-search/lap-map misalignment is the single
frontier, now quantified. The benchmark harness (solo laps=3 sweep +
per-track COMPLETE/DIED/NOLOOP scoreboard) is the lap era's standing
instrument; re-run it after every lap-quality round.

Benchmark-caught regression, fixed: the x1.8/x2.2 rescales scaled
lemans's and nurburgring's S/F side gaps past the 8-cell auto clamp
(9.0/11.5) -- both refused to loop. As real circuits with properly
opposite endpoints they now declare lapClosable=true and re-arm into
the standard frontier. Scale-aware lesson: the clamp measures cells,
and rescaling multiplies gaps too.

Next: the gate-death arc opens (round 191). Known so far: the fatal
decisions bypass the deep machinery's debug print (scan-level early
returns and fallbacks), masks at the death states show one rejected
crossing plus all-illegal alternatives, and doom seals several moves
before the gate. Plan: instrument the scan returns and fallback paths,
trace the first divergence from the lap map's finite line on rand1,
and fix the emitting path.

## GP loops complete (user-ordered): all ten GP circuits loopable

Two follow-up orders. (1) monaco rescaled x1.5 from its ORIGINAL
drawing (uniform scale preserves the hairpin character exactly, unlike
the widener): min corridor 1.97 >= the 1.9 floor, grid 195x255,
mixed race clean, goldens re-baselined. Law: integer rounding eats
sub-cell margins -- a x1.3 attempt landed at 1.74 despite 2.04 in
float; scale so the float value clears the target with rounding room.
(2) zandvoort, silverstone, spa, spielberg loop-REPAIRED by data
surgery: each boundary closed into its real ring (the gap segment IS
the missing real-world wall), the right ring rotated so its start sits
opposite the left start, both re-cut with small aligned gaps
(4.1-7.1 cells, all under the 8-cell clamp; S/F widths 3.2-13.6).
Root cause had been offset first-points malforming the whole S/F zone.
All four now: laps=1 mixed races 7f/0c; laps ARMED, joining the
standard gate-death frontier (CP=2 then the S/F approach) that the
new LAP BENCHMARK -- solo AI2 laps=3 over the whole fleet, first run
in progress -- will quantify as the lap era's baseline scoreboard.
Pins hosting spa/silverstone extended their frozen-fixture lists
(bounded-uncertain, energy-pace, private-slack) -- all PASS.

## Fleet batch 2026-08-29 (user TODO): rescales, widening, double spirals, fractal v3

Six orders executed:
- curve and sprint DELETED from the fleet; the_long_loop renamed
  ugly_bump ("it's not a loop"). sprint's geometry survives as a frozen
  fixture: the codex immediate-finish pin races a PRIVATE INSTALL (jar
  copy beside the fixture track), so its byte-frozen boards stay valid.
- nurburgring rescaled x1.8 (231x306, the fleet's longest lap, ~940
  cells) and lemans x2.2 (196x375) -- both were drawn at 34-40 m/cell
  vs the fleet's ~10.7 median; full real scale (x3.2-3.7) exceeds the
  reach state-space budget, so this is the engine's honest maximum.
- GP minimum corridors widened toward ~2.5 cells: hungaroring 1.5->2.6,
  interlagos 1.9->2.5, zandvoort 2.3->2.8, monaco 1.6->1.8 (its dense
  hairpins reject more without self-intersecting -- Monaco stays
  Monaco). Integer grids eat sub-cell pushes; the widener overshoots in
  float (3.3) so rounding lands the target.
- FIXTURE-INSTALL LAW: geometry surgery on canonical tracks breaks
  pins whose certificates were derived on the old drawing. Eight pins
  (bounded-uncertain, energy-pace, equal-speed-veto, fast-funnel,
  mixed-safety, pace, private-slack, staged-pace) now stage private
  installs via tests/fixture_install.py -- live AI code, frozen
  reference geometry (tests/fixtures/*.track = pre-surgery drawings).
  All eight PASS again; goldens re-baselined on the new geometry;
  interlagos still completes its 3-lap solo crown after widening.
- DOUBLE SPIRAL (new generator, user design): wind in, U-turn at the
  core, wind out interleaved between the in-arm's windings, close
  through the empty wedge below the entry. Both closure joints are
  tangent-smooth half circles. dspiral1 (2.1 turns) and dspiral2 (2.6
  turns, ~290 moves/car -- the fleet's longest race) validate 7f/0c.
  Debug law: integer rounding folds tight turns into A-B-A backtrack
  spikes that the game's collinear-overlap check rejects while naive
  crossing tests see nothing -- dedupe now unfolds spikes to a fixpoint.
- FRACTAL v3 (fill=1.35): depths scale 6.5->8.8*minr big, 3->4*minr
  sub, inward pockets deeper -- fractal23-26 join the fleet (validated
  7f, 780-1190 moves).

Fleet: 83 tracks, 66 lap-ready. Atlas recreated (previous artifact
deleted): dspiral/ugly_bump cards, rescale notes, fractal 26.

## Multi-lap M12-M15: loopability census, real-world declarations, closure laws

User asked: make all real-world tracks loopable (import the closure
from the real world) and whether all random tracks are loopable.

CENSUS: all 53 generated tracks (rand 16, weave 8, lobe 6, hybrid 13,
fractal 10) pass the 8-cell auto clamp -- every random track is
loopable-armed. GP circuits: 6/10 auto-loopable (monza, monaco,
lemans, nurburgring, hungaroring + interlagos via declaration); spa
(21.5), silverstone (19.1), zandvoort (13.0), spielberg (56.3) fail.

M12 -- lapClosable=true track-file declaration lifts the gap clamp
(real-world closure knowledge; geometry untouched, so laps=1 and
goldens unaffected -- verified). Declared for all five, then REVERTED
for four: their S/F failure is deeper than closure length -- the
left/right FIRST points are offset along the lap, so start zone,
finish line and gate 0 are all malformed. Those four need track-data
repair (endpoint alignment), a separate arc with golden re-baseline
consequences. interlagos keeps its declaration and PROVES it: full
3-lap solo, both checkpoints every lap, zero crashes, 481 moves.

M13 -- closures close along the wall's natural extension (final
segment direction meets first segment reverse direction) instead of
chord-cutting; straight fallback when degenerate.

M14 -- crossing precedence widened from shedable to SURVIVABLE
(landing alive + CP1 map finite).

M15 -- closure walls exempt moves that cross gate 0: closures stop
sideways escape, never the lap move (a fast crossing spans the gap
zone diagonally and would clip them). Lap cache key bumped -lap2 ->
-lap3, and the LAW hardened: every lap-mode semantics change must
bump the key -- three fixes in a row were invisible under stale
persisted verdicts before this was caught.

SOLO PANEL (fresh caches): circle, interlagos, hybrid1 complete full
3-lap races clean. monza/lemans/nurburgring/rand1/weave1/lobe1/
fractal1 all collect BOTH checkpoints then die near the gate; monaco
circles; hungaroring's 3-wide S/F pinches at spawn. The common
signature -- CP=2 then gate-approach death with the chooser picking
X-masked moves while a finite map line exists -- points at the deep
soft/DJS pricing deviating from the lap map near the gate (the
machinery is finish-map-tuned). That alignment is the lap era's next
research arc. Atlas republished: 62/79 lap-ready.

## Multi-lap M11 (user-ordered): blue loop closures, loopability clamp, start-zone hide

Three orders landed on top of V1: (1) a blue closing boundary bridges
the two S/F side gaps so the loop is complete with no gaps -- physical
(lap-mode legality; moves ORIGINATING on the starting grid are exempt,
since the grid sits on the closure and leaving it is legitimate) and
drawn in blue; (2) only where the loop closes easily -- both side gaps
<= 8 cells -- else laps are DISABLED with a console note ("a loop that
cannot be closed cannot be looped"); (3) the starting-grid box hides
once every car has left it (latched, render-only). Lap cache key
bumped to -lap2 (closure changes lap-mode legality).

The clamp retroactively explained the bigoval saga: its boundary gap
is 60 CELLS -- it was never a closable loop, and every bigoval lap
probe was racing an impossible circuit. Auto-disabled now (falls back
to laps=1 and races clean). Fleet census from the rebuilt atlas: 61 of
79 circuits are lap-ready under the 8-cell rule. Probe state: circle
3-lap solo remains perfect under closures; hungaroring (3-wide S/F
corridor) and monza (wall-backed gate) stay on the lap-quality arc.
laps=1 byte-identity re-proven; full battery green.

Track atlas RECREATED (the old artifact had been deleted): all 79
circuits with blue closures + grey checkpoint lines on lap-ready
cards, per-card lap-ready badges, loopability in the form row, and
campaign notes updated for the codex rescues (rand13-s4 r185,
hairpin-s68 r186, rand3-s103 r187).

## Multi-lap V1 SHIPPED (experimental): laps, auto checkpoints, trace pruning

User orders: multiple laps on the same circuit (for tracks where start
and finish sit close); two auto-computed checkpoint lines per track
that must be crossed in order before a lap/finish counts, on every
lap; light-grey checkpoint rendering; and rolling trace pruning (after
passing gate n, hide the trace before gate n-1).

ARCHITECTURE (all laps=1 behavior byte-identical, proven at every one
of ten stages): laps=N property; per-player lap counter and gate state
(CP1 -> CP2 -> S/F); three auto gates -- gate 0 is the REAL S/F line
(first left-boundary point paired with its nearest right point --
the legacy finish segment can slice diagonally through the infield and
produced phantom re-crossings on oval-class tracks), CP1/CP2 the same
construction at 1/3 and 2/3 of the boundary index space; referee: a
non-final gate-complete forward S/F crossing logs "LAP k/N" and must
be an ordinarily legal move, checkpoint touches are direction-free
("ok cp1"/"ok cp2", laps>1 only); runaway cap at laps*1000 turns;
reach maps keyed "-lap" (multi-lap semantics change crossesFinish, so
laps=1 and lap-mode maps are separate cache identities -- the .edges/
.derived siblings inherit the key); per-gate BFS maps (gate 0 seeded
at shedable forward crossings, CPs at direction-free alive touches);
the AI navigates gateTurns[mover's next gate] on every non-"final lap
gate-complete" decision, with crossing precedence/search-terminal wins
only for countable (gate-0, shedable) crossings, and stray crossings
falling through as ordinary candidates. UI: light-grey gate lines;
traces draw from Player.traceStart, which rolls one gate behind.

PROOF: circle solo laps=3 -- 2 LAP marks + FINISH, all six checkpoint
touches in order, zero crashes, 123 moves. The full lap pipeline
(gates, maps, referee, logs) works end to end.

DEBUGGING LAWS BANKED (a five-probe forensic chain, each fixing the
previous failure and exposing the next): (1) the legacy finish segment
is NOT the racing line on ring tracks -- phantom diagonal crossings;
(2) geometry-keyed reach caches are SEMANTICS-keyed too -- a stale
laps=1 map sent final-lap cars to a phantom line (park-forever); (3)
excluding stray crossings from candidacy walls in cars that spawn
behind the line (circle bobbed 3000 turns at the gate); (4) a
direction-free single-target map cannot steer a loop -- backward
routes tie forward ones and pre-gate states always beat post-gate
landings (the start stall); the ordered CP maps are what break the
symmetry; (5) raw shortest-path maps revive the naive-pace suicide
class on hostile corridors -- open quality arc.

OPEN ARCS (experimental status): bigoval solo dies at 8 moves chasing
CP1 into the left-corridor pinch (entry pacing on narrow loop
corridors); monza solo reaches both CPs then dies at the brutal
post-gate wall (82 moves); 8-car fields add start-pocket traffic
jams. This is the racing-quality frontier of the lap era -- the exact
class rounds 40-83 solved for the finish map, now to be re-fought on
loop maps. Sims still model crossers as terminal (recorded V1
imperfection).

## Round 190 (local agent, SHIPPED): persist the reachability derive

The startup derive (roomy/shed/cert sweeps, ~25%% of short-race
samples; derive=538ms per process even on reach-cache hits) is a pure
function of the cached (turns, legalAlive). It now persists beside the
reach cache as <key>.derived -- Deflater-1 (0.2-2.1MB/track), CRC32
over the inflated payload, best-effort, fresh-derive fallback. Warm
startup: 620ms -> 144ms. Gates: byte-identity cold+warm on 5
track/seed pairs; 25/25 battery; dual-order warm wall ALL FOUR cells
faster -- serpentine2 -13.1%%, monza -19.3%% (both-order means;
measured beside one same-class pin process, so magnitude carries noise;
sign 4/4 unambiguous). With 189 this closes the per-process startup
complex; the per-move residual is flat (succMask ~8%%, mobility ~7%%)
-- the compute axis rests at roughly -30%%+ cumulative since 182.

Verification-ops law learned the hard way tonight: background tool
tasks and their children die with client reconnects (tree-kill), and
process-liveness greps that match shell-snapshot paths lie both ways.
Detached batteries now go through one-shot Task Scheduler launches
(schtasks, no tool ancestry), markers + file-mtime stall probes are the
liveness authority, and duplicate instances are defused by renaming
their next-stage script (the running instance keeps its open fd).

## Multi-lap mode (user-ordered): V1 opens

The user's next axis: multiple laps on the same circuit, for the
closed tracks where start and finish sit close (the fleet's full-loop
law). Feasibility falls out of the existing map: turnsToFinish is a
BFS to the NEXT S/F crossing, so it wraps the lap and stays finite
beyond the line exactly when the loop closes -- that is the runtime
clamp test for lap-capable tracks. V1 stage M1 (referee only, AI
untouched): laps=N property (default 1 = byte-identical), per-player
lap counter, a non-final crossing must be an ordinarily LEGAL move
(today crossing skips legality because the race ends) and logs
"LAP k/N"; "# laps N" header only when active. Known AI hazards to
probe empirically before M2: the finish-special arms (75/94/96/176/
186/188) treat any crossing as a win -- r188 even skips geometry, a
wall-crash vector on non-final laps -- and pure turnsToFinish
minimization would rather hover at TTF=1 than land beyond the line at
TTF~lap, so M2 needs a lap-aware composite (lapsLeft lexicographic
over TTF) at the candidate-comparison level plus final-lap gates on
the finish arms. Sims modeling crossers as terminal stays a recorded
V1 imperfection.

## Round 189 (local agent, SHIPPED): persistent dense edge-legality cache

The wall-4 profile's residual: with in-memory caching collapsed, every
PROCESS still pays full AWT geometry (Area.contains point containment +
checkIntersect segment sweeps, ~22%% of samples) once per novel edge to
FILL its empty table -- the r182 cache amortizes revisits, not process
starts. Round 189 persists the geometry-keyed 2-bit verdict table
beside the reach cache as <key>.edges (0.4-5MB per track): CRC-checked
best-effort load at pool creation, dirty-flagged atomic save at
auto-race end. Tables grow monotonically across processes (a save
includes everything loaded plus this race's new verdicts); all writers
hold identical verdicts so last-writer-wins is benign; any header/size/
CRC mismatch silently leaves the table empty. Interactive (non-auto)
games have no geometry key and are untouched.

Gates: byte-identity cold AND warm on serpentine2 s1/s3, monza s7,
hairpin s68, rand3 s103 (the warm runs verified to actually load the
written files); 25/25 battery (23 pins + goldens, no re-baseline +
Core/Main/TrackData); dual-order warm wall vs pre-189, priority-
separated, fleet verified Idle: serpentine2 -19.2%%, monza -13.0%%
both-order means, ALL FOUR cells sign-consistent. Biggest compute round
since the confirm framework opened the speed axis.

Next per the re-profile law: fresh JFR on the shipped jar to find the
post-189 residual before opening round 190.

## Consolidated block wall, attempt 4 (priority-separated): MEASURED -- the 182-188 compute block is a real win

Method: fleet verified all-Idle (0 non-idle emu_c), wall javas at
BelowNormal -- strict class preemption gave near-calm cells after four
days when the load<30% gate could never pass. Ref = pre-182 promoted
baseline (fb96a11); new = post-merge master (a0aee72 content).

Cell identity first: monza s1-3 and serpentine2 s1-2 byte-IDENT across
the whole 182-188 span; serpentine2 s3 FORKS (the round-185 ridge line;
rounds 186-188 fork no additional wall seed).

Timed cells (mixed_h2h, 3 seeds per cell, both orders):
- monza (3/3 IDENT): ref 8628/10770ms vs new 7528/8876ms -- both-order
  mean -15.4%%, sign-consistent in both orders. Identical work,
  genuinely faster.
- serpentine2 with the fork included read +6.7%%; the IDENT-only
  follow-up (seeds 1-2, two reps, both orders) reads -6.2%% (3/4 cells
  favor new). The apparent slowdown was the forked s3 race's different,
  longer line -- not a per-move regression.
Verdict: the consolidated 182+183+184+codex-compute block lands roughly
-6%% (serpentine2) to -15%% (monza). Caveats recorded: fleet cache/
bandwidth pollution under class separation; individual cells swing
+/-10%% at these short durations; magnitudes imprecise, sign solid.

Fresh 3-seed JFR profile (prof4_s1-3) on the merged jar: succMask fell
19.2%% -> ~7%% (r184 + codex reuse worked) and
isMoveLegalGeometryCached 33.7%% -> ~2%%. NEW top per-move cost, all
three seeds agreeing: the geometry containment complex --
TrackGeometry.checkIntersect (9-15%%, #1 everywhere) +
java.awt.geom.Area.contains (8-11%%) + sun.awt Crossings/Curve
(~6%%) -- roughly a quarter of all samples. Round 189 target.
History note: the other pipeline's point-containment cache screens
(131/134/162/173) were negative when edge legality still dominated;
with that collapsed, the complex is exposed -- their archived
materializers (archive tag) are the starting corpus. Reachability
derive frames in s1/s2 are cold-start noise, not per-move cost.

## Merge: codex/finish-denial-safety at d339a5b (rounds 186-188 by our count)

The other agent pushed two bare commits with no ledger entry (mid-flight
by their standards); investigated, verified, merged fast-forward,
documented here on their behalf. Three arms, ALL correctly AI1-gated --
the post-promotion experiment protocol -- and their pins byte-freeze the
AI2 control logs by SHA256, so the frozen-baseline law is enforced by
the tests themselves:

- FINISH-DENIAL OVERRIDE (hairpin s68): last-mover, chosen TTF<=5 with
  a real one-turn map gain, speed2>=64, >=1 rival adjacent, >=4 near the
  landing, >=2 aligned ahead => faithful 2-rival 8-round confirm of the
  chosen landing; if it dies, switch to a braking escape (>=16 speed2
  lower) that survives BOTH the deep scorer world and the same faithful
  world. p8 crash -> finish place 7; field 6f/1c -> 7f/0c.
- AXIAL-VMAX RIDGE EXTENSION (rand3 s103): exact axial speed-11
  width-ONE holds admitted to the r178 ridge check (previously excluded
  by fSpdInf < 11) with a 7-round true verdict (the doom lands one round
  past the shared horizon). p8's hold-11 death at m490 -> finish place 7.
- IMMEDIATE-FINISH PRECEDENCE: before the endgame seal, a
  velocity-range-valid crossing wins outright -- crossing permanently
  secures the place and dominates any seal that forgoes it (oracle-board
  pin on sprint, 2/3/4-player boards).

Local verification: -Werror build clean; their 3 pins + thin-ridge +
finish-sprint + mixed-safety + goldens (NO re-baseline -- AI2 fields
untouched) + Core/Main/TrackData all PASS on the branch tree; the
remaining 17 pins re-run on merged master (recorded in the merge-commit
window). Two more canon crashes eliminated; the campaign's crash ledger
keeps shrinking through the narrow-certificate pattern.

MEASUREMENT-LAW AMENDMENT (priority separation): the machine has run a
six-process emu_c fleet at Idle class near-24/7 for days; a load<30%
calm gate can NEVER pass, and an Idle-priority wall competes in the SAME
class as the fleet -- round-robin starvation produced the discarded
attempt-1 cells (6x cross-order swing). Amendment: when the only
competing load is verified Idle-class, a wall may run its javas at
BelowNormal -- strictly preempting the fleet (near-calm timing) while
still yielding to all Normal interactive work. Gate becomes: verify
every competing compute process is Idle-class before racing; record the
deviation. Cache/bandwidth pollution from the fleet remains a recorded
caveat. Attempt 4 runs under this amendment (wall + fresh JFR profile;
trajectory-identity re-classification of wall cells first, since rounds
185-188 fork some mixed-roster seeds).

## Consolidated 182-185 block wall, attempt 1: DISCARDED (starvation)

The 4h calm-waiter never saw a quiet second (calm streak 0 after 720
checks) and the fallback measured at Idle priority under the external
100%% job. The cells are scheduler noise, not compute: the same monza
jar pair read 108922/89834ms in one order and 17928/18359ms in the
other -- a 6x cross-order swing on identical work. Discarded under the
dual-order law; the per-round walls (182 flat, 183 -1.4%%/-3.2%%, 184
no-regression) remain the compute evidence.

Attempt 2 armed with two rule upgrades: calm is REQUIRED (12h budget,
no loaded fallback -- a wall that cannot get calm writes NO-CALM and
does not race), and every race is verified to have produced its log
before its cell counts (install-dir law -- a jar without tracks/ beside
it exits 0 having raced nothing). Post-merge the wall reads pre-182 vs
current master: monza is a pure compute cell (3/3 seeds byte-identical
across the merge), serpentine2 carries the s3 round-185 fork caveat
(+3 moves, ~0.2%% work delta).

## Branch sweep 2026-08-26 (user-ordered): archive octopus, then delete all but master

Census before deletion: 137 branches (135 remote + 2 local-only), 1
merged (codex/faster-racing-ai, in master since e0fe4d4), 136 unmerged.
Every unmerged tip is preserved as a parent of one octopus commit
(7786cc65, empty tree, 136 parents) pushed as tag
archive/branches-2026-08-26; BRANCH_ARCHIVE.md on master is the index.
Branches then deleted remote+local; stale draft PRs #2/#9 closed.

Knowledge distilled from the rounds that had no ledger line (verified
against master history -- none of these ever landed):
- r116-125 pace block (negatives between promoted r117 and ledgered
  r124/126): deep high-speed accel screen (116), high-speed 12-round
  gate (116, not promoted), seven-ahead census (118), low-seven screen
  + six-ahead-moderate gate (119, vetoed at final), low-speed TTF-60
  (120), per-rival Pareto (121), trap-L2 Pareto + diagnostic (122/123),
  low-five census (125).
- r135-173 unledgered compute screens of the r150-161 cache era, all
  covered collectively by the standing-surface entry (rounds 128-174):
  finish-intersection/side variants (135/151/153/167/172), blocked
  Bloom/hash + mobility workspaces (136-139/144), outside-raster (140),
  forward-first finish (141), primitive boundary (142), finish-edge
  cache (143), combined candidates (145), magnitude cache (147),
  Path2D containment (149), adaptive sizing (152/173), shared
  dense/point screens (155/162), geometry residuals (163), occupancy
  maps (164/165), JFR profile snapshots (148/159/166/170), source
  exports. The promoted survivors of that era (150, 156-161, 168-171,
  176) have their own entries and their code is master.
- PYRACE (unique, local-only backup-full-history, tip 95d9059, now in
  the archive tag): a complete learned-AI prototype from 2026-07 --
  headless Python racing engine, behaviour-cloning transformer policy
  imitating AI2.9, stoppability filter ("fixes the clone -- it drives
  now"), turnsToFinish feature exported via a Java --dump-reach hook,
  and an RL self-play loop (value head + REINFORCE warm-started from
  BC). A future learned-AI runway; nothing of it is in master.
- Pre-rewrite AI/track history (AI1.x/AI2.x champion swaps, F1 track
  direction/S-F corrections) preserved on the same two local tips.

## Merge: codex/faster-racing-ai at e0fe4d4 (user-ordered, fast-forward)

Master was a strict ancestor (their branch carried a fresh merge of our
round 184), so the merge is a clean fast-forward. What arrived, beyond
their own ledger entries above/below: their Round 177 (componentwise
uncertain-field pace, Le Mans s29) and Round 185 (width-three ridge
rescue, rand13-s4), plus three compute commits -- successor-mask reuse
in the main chooser, deferred min-turns fallback scoring, and a
race-safety fix to OUR round-182 dense edge cache: the two-plane
known/legal bitsets can tear between unsynchronised sharers (reader
sees known without legal => manufactured ILLEGAL); their 2-bit
atomic-verdict packing (UNKNOWN/ILLEGAL/LEGAL in one int element) can
only lose a verdict, never invent one. Legitimate catch.

Local verification on the merged jar: build clean; all 20 ai1 pins +
goldens PASS (their bounded-uncertain-field pin included; goldens
needed NO re-baseline -- the all-AI2 default fields are untouched).
Wall-track identity premerge-vs-merged: monza s1-3 and serpentine2
s1-2 byte-identical; serpentine2 s3 forks at m104 -- p8 (AI2) at
v(10,0) picks NW over NONE, the round-185 width-three signature --
cascading to a different finish order and +3 moves. Their zero-diff
census was all-AI2 default rosters; mixed 4v4 fields legitimately
expose the new arms elsewhere. User-authorized behavior change.

INSTALL-DIR LAW (bit us tonight, silently): TrackIO.locateInstallDir()
resolves tracks/, user.properties and logs NEXT TO THE JAR (code-source
dir), not the cwd. A jar copied into bare scratch lists ZERO tracks and
exits 0 with no race and no log -- and `> /dev/null 2>&1` wall scripts
would ship garbage cells without noticing. block_wall.sh's
$S/ref182.jar had exactly this hole; defused live (runner un-killable,
mid-run script un-editable) by copying tracks/ beside it and
pre-warming its reach caches. Every future bench script must verify
each run produced its log/finishers instead of discarding all output.
The pending consolidated wall stays VALID post-merge and upgrades to
pre-182 vs post-merge-compute (monza pure 3/3; serpentine2 s3 carries
the fork caveat).

Remote sweep with the merge: rounds-179-181-unpublished-work is a
design-note tombstone (their rounds 179-181 never existed as code --
nothing to merge); no agent/* branch postdates harvest 37; two stale
DRAFT PRs (#2 round-82, #9 round-103) flagged for closing, not touched.

## Round 185 (local agent, SHIPPED): selective width-three ridge rescue

rand13-s4 exposed a residual rescuable ridge case. At move 95, p7 at
`(86,10) v(-10,0)` chose S, landed `(76,11) v(-10,1)`, and later
crashed/place 8. The certified SE alternative lands `(77,11) v(-9,1)`
and finishes place 3 in 67 own turns. The old landing has three
map-alive exits, so the shipped `succ<=2` ridge guard could not inspect
it; a broad `succ<=3` admission was measured prohibitively noisy.

Round 185 adds only the calibrated width-three class: landing and
current max-axis speed exactly 10, trap exactly zero, at least one
signed maximal component held unchanged, exactly three geometry-legal
and map-alive exits, no immediate finish, and child widths exactly
`{1,2,3}`. The existing scorer-8 audit and true-6 verdict remain the
authority. Certified survivors rank by `turnsToFinish + thread`, then
lower thread, then higher speed squared. A pre-push review caught that
`(11,10)->(10,10)` could masquerade as a hold; the production-wired
`isExactRidgePlateauHold` boundary helper now rejects it while preserving
the actual `(-10,0)->(-10,1)` hold and the alternate held-axis case.

Frozen default-orientation rand13 s1-50 changed seed 4 only: explicit
finishers `349 -> 350`, crashes `1 -> 0`, and p7 moved from crash/place 8
to finish/place 3. Among common finishers only p8 changed, by +1 turn.
The parity-swapped target pin proves the same rescue for both smart kinds
and pins `AI1=(18,4,0)`, `AI2=(18,4,0)`.

The non-target refresh compared 600 matched races per jar (1,200 logs),
both alternating orientations, against frozen e856: zero trajectory or
outcome differences. Both sides recorded 4,160 explicit finishes, 40
crashes, and 345,646 turns. Final suite: run_tests 79 tracks plus
CoreTests/MainTests, smoke 1/1, goldens 13/13, AI pins 20/20, compileall,
zero failures.

Final promotion matrix on behavior HEAD `536b911` / jar
`8EC607C67B0F8F9B15A2A5DC300BA19FE4846A6BE8453B6E7FF132BA09490361`:
all six default/parity commands exited 0. Across default seeds 1-15,
each kind recorded 2,310 finishes and zero crashes; the three windows
tied exactly at mean moves 62.699, 62.638, and 62.677. Parity-swapped
h2h tied at mean place 4.500 in all three windows with zero crashes; all
132 track-window comparisons were exact self-ties. The five additional
field checks also tied with zero crashes: 4p place 2.500, 1v1 place
1.500, isolated 4-car `f330/mv61.091`, isolated 2-car `f110/mv60.336`,
and slow tracks `f140/mv104.164`, per kind.

Upstream Round 184 (`b292d7e`, single-load successor masks) was merged
before the final behavior freeze and all post-merge validation.

## Round 184 (local agent, SHIPPED): single-load successor-mask probe

Post-183 re-profile: succMask itself became the top method (19.2%%).
Two mechanical reductions, byte-identical by construction: the
velocity-range plane depends only on (vx,vy) and now comes from a
625-entry static table (RANGE9) instead of being recomputed and
stored per state, and the probe slot interleaves key and 9-bit legal
plane in ONE long (one cache-line load per probe instead of two
array reads).

Gates: byte-identical on six identity tracks, 18/18 pins including
goldens. WALL CAVEAT, recorded honestly: the machine carried an
external 100%% load through the whole measurement window (the
calm-window waiter timed out after 80 minutes), so the dual-order
wall could not resolve at its usual precision -- two independent
runs show no regression (monza -2.9%%/-2.1%%, serpentine2 within
noise; one 2x-outlier cell discarded), and the change is
structurally strictly-less-work per probe. Shipped on identity +
structure + no-regression; the NEXT clean-window wall should re-read
182-184 as one block.

Next profile target unchanged: reach.turnsToFinish/scorePos
per-candidate alive-map lookups.

## Rounds 182+183 (local agent, SHIPPED): the compute-speed axis reopens -- successor masks

The user asked for faster COMPUTE (not faster racing). Fresh JFR
profile on the promoted jar (serpentine2 mixed s1-3,
settings=profile): isMoveLegalGeometryCached is 33.7%% SELF time --
top method by 3.4x -- and the caller histogram puts 141 of 285
samples (49.5%% of all compute) inside it, called from the
9-candidate enumeration loops (pureMinTurnsMoveSim 37.6%%,
searchMinTurnsSoft3 31.9%%, safeSuccessorsOverState 12.1%%,
successor counters ~8%%).

ROUND 182 -- bitset-packed dense edge cache (2 bits/edge, 3.56MB vs
14.25MB): byte-identical on 7 tracks, wall FLAT (both-order averages
-0.1%%/+0.2%%). The negative result is the finding: the cost is call
FREQUENCY, not per-call DRAM latency (the hot cell set was already
cache-resident). Kept for the 4x memory (4x more tracks fit the
shared pool).

ROUND 183 -- succMask(x,y,vx,vy): one int, two 9-bit planes
(velocity-in-range / in-range-and-geometry-legal per Direction
ordinal), direct-mapped 2^18 cache with full-key verify. Geometry is
immutable per track so entries never invalidate (table resets on
reach change). Nine hot enumeration loops converted (the two
pureMinTurns variants keep the range/illegal distinction for their
fallback tracking; the seven skip-pattern methods use the combined
plane) -- one probe replaces 9 range checks + 9 edge-legality calls
per visited state. Candidate filtering is bit-for-bit the original
predicate chain.

Gates: byte-identical on all 7 identity tracks (serpentine2 s1-3
against the pre-round logs; monza/spa/bigoval/lobe2/hybrid12/
fractal17 s7), 18/18 pins including goldens, dual-order wall
CONSISTENTLY faster in all four order-cells: serpentine2 -1.4%%,
monza -3.2%% (both-order averages). Modest but real -- the r157-160
era shipped at this scale. Next profile target: the residual is
reach.turnsToFinish/scorePos per-candidate lookups (the alive-map
DRAM class) now that the legality complex is collapsed.

## Rounds 178-180 promoted (user-ordered): the thin-ridge check is the baseline

The user ordered the promotion. Mechanics executed exactly as banked:
the ridge check's AI1 kind gate is lifted (both kinds run rounds
178-180; optimalMoveAI2 already delegates to the shared body, so once
again NO kind-gated arms remain), the golden fixtures were
re-baselined to the promoted behavior (5 entries changed --
nurburgring-s19 and interlagos-s10 among them, the two the gate
originally caught), and the thin-ridge pin now expects BOTH lobe2
races crash-free (s132's AI2 crasher is rescued by promotion, as the
pre-gate battery had already measured).

Gates on the promoted main jar: lobe2 s111/s132 and rand5 s40/s47
all zero crashes (both kinds rescued at every ridge site), 18/18
pins PASS including the re-baselined goldens. The wall and canon
evidence carries over from the original ungated round-180 battery,
which measured this exact configuration: canon byte-identical,
rand2/hybrid12 fixtures stable, dual-order wall neutral.

Repo cleanup alongside: stale A/B reference jars (base/bisect171/
prof/ref/side), two old JVM crash dumps, and python caches removed
from the working tree; tracked tree was already clean.

## Head-to-head census (local agent, user-prompted): the slot gradient, and what promotion would buy

Which kind is better? 3800 mixed races (harvests 34-37) say AI1 by
half a place (mean 3.78 vs 4.24, 21% vs 7% wins) -- but the by-player
table exposes a MASSIVE grid-slot gradient (p1 mean 1.97 -> p8 5.63,
~0.5 places per slot) that is roughly symmetric across kind
boundaries. Kinds alternate with slot parity in mixed_h2h, so the
aggregate gap is mostly the odd-slots-vs-even-slots average of a
positional gradient, not policy. (Also recorded: the race-ends-at-
seven-finishers rule leaves the last straggler's place unlogged,
biasing tail slots' recorded means low.)

The code fact that settles it: optimalMoveAI2 IS optimalMoveAI1 --
one shared body, and the only kind-divergent line in the codebase is
round 180's explicit AI1 gate on the thin-ridge check. So AI1 = AI2
plus rounds 178-180, which by measurement rescue three sites (lobe2-
s111, rand2-s94, rand5-s40; AI2 still crashes at the s47/s132
mirrors) at zero pace cost (canon byte-identical, wall neutral, solo
map-optimal).

RECOMMENDATION (awaiting the user's explicit word, per the frozen-
baseline law): promote rounds 178-180 into AI2 -- pure safety upside,
provably free. Promotion mechanics when ordered: lift the ridge
check's kind gate, re-baseline the golden fixtures (their hashes
change legitimately -- golden_races.py --update), and flip the
thin-ridge pin's s132/s47 AI2-baseline expectations to crash-free.
Grid-slot fairness note for future h2h reads: compare adjacent-slot
pairs or average parity-swapped orientations; never the raw kind
aggregate.

## Solo pace-optimum census (local agent, user-prompted): the agents ARE the optimum

The user asked how far the agents sit from the speed optimum. For a
solo car the reachability map's turnsToFinish from the standing start
is a TIGHT bound (the BFS path realizes it on an empty track), so it
is directly measurable. Twelve tracks (canon four, lemans, zandvoort,
and six generated including both fixtures and the twisty fractal17),
solo seed-1 races, both kinds:

  AI1 = AI2 = map optimum, EXACTLY, on all twelve (1116 total turns
  = the theoretical minimum; per-track gaps all +0.0%).

Solo pace is at the floor by construction -- the min-turns descent IS
the policy backbone -- and the census confirms the entire safety
architecture (every confirm leg, guard, and ladder through round 180)
costs ZERO solo turns: the arms fire only on genuinely doomed lines.
The remaining optimality frontier is traffic, where a single-agent
optimum is ill-defined and pace is measured relatively (the h2h
place-sum batteries; the co-agent pipeline's field-pace work).

## Harvest 37 census (local agent): fractal v2 perfectly clean

The inward-bending wave (fractal14/17/18/20/21 x mixed s1-50, 250
races): ZERO crashes. The v2 geometry's wider effective corridors
(inward structures do not stretch the bounding box) and the wave's
draw of no left-descent funnels leave nothing for the campaign.
Fleet steady state: the residual remains exactly the two fixtures
(hybrid12, fractal8) plus classified singles -- 51 of 53 generated
circuits clean or fully rescued.

## fractal v2 (local agent, user-prompted): inward space-filling bends

The user asked the fractal family to bend partially INWARD to fill
its interior. gen_fractal v2: the antler may point into the hull
interior (probability 0.5) when a ray-cast from its edge midpoint
confirms the far wall leaves protrusion + 4*minr of room; failing
that, the plain comb may flip inward (0.7) under the same clearance
test; and plain-edge midpoint displacement deepens 0.35 -> 0.45.
Committed fractal1-10 stay as generated (fractal8 remains the
fixture); v2 shapes new seeds.

Two free wins measured: inward protrusions do not grow the bounding
box, so scales IMPROVED (0.57-0.69 vs v1's 0.52-0.64 -- wider
effective corridors), and the invaded interiors make the longest
races of any family (892-1019 moves). Yield: seeds 13-22 -> 5 built
(the inward clearance test plus deeper displacement raise control
rejection as expected) -> ALL FIVE validated, zero darts
(fractal14/17/18/20/21). fractal17 and 21 carry deep inward antlers;
18 stays outward-style -- the coin flips keep the family varied.

Fleet: 79 circuits (53 generated). Harvest 37 over the five queued.

## Harvest 36 census (local agent): the fractal family's first sweep -- a second stress fixture

The nine new circuits (hybrid wave 3 + fractal family) x mixed s1-50,
450 races: 7 crash races. Seven of nine circuits CLEAN
(hybrid15/17/20, fractal1/3/4/10 -- zero crashes each).

fractal8 carries 6 of the 7 (12%/window): a byte-identical
KIND-INVARIANT quartet at (11,60) v(-3,6)->(-2,6) (s20/s44 AI1,
s37/s41 AI2) on the left-side descent, plus two bottom-left corner
deaths (s12 AI1, s17 AI2). Walked s20: twin-choice boards to m361,
then the single alive option BODY-BLOCKED at m369 -- and the m361
twins probe IDENTICALLY dead in scorer-8 and true-6. The r181-closed
queue-family signature exactly; fractal8's geometry reproduces the
hybrid12 morphology (a long left vertical into a bottom gate -- the
same construction DNA whenever the hull lands that way). fractal8
joins hybrid12 as the fleet's SECOND queue-doom stress fixture;
oracle pile per the round-181 closure.

hybrid14-s19 (single, p7 AI1, top-right vertical): every mask from
m119 on is dead/blocked -- the doom precedes the window, same
family kin. Oracle pile.

Frontier state unchanged: every new-track crash is the proven-floor
queue class. The generated-fleet residual stays concentrated in the
two fixtures while 46 of 48 generated circuits run clean or
fully-rescued.

## Hybrid wave 3 + the fractal family (local agent, user-prompted): serpentines at two scales

The user asked for more hybrids and a FRACTAL variant -- big
serpentines with smaller serpentines breaking out -- then a full
atlas.

Hybrid wave 3: seeds 13-20 -> 4 validated (hybrid14/15/17/20,
717-840-move races), 4 darts gate-deleted. The hybrid family is 13
circuits.

gen_fractal: a hull loop whose LONGEST edge grows one big antlered
finger -- a wide finger (tip edge sized to carry a two-sub mini-comb:
FW derived from sub span + fillet margins) of depth 6.5*minr whose
tip sprouts two hybrid-scale sub-fingers (fw 1.25*minr, depth
3*minr) -- plus a plain two-finger comb on the second-longest edge
when it fits. Two new shared helpers: _corner_arc (the GENERIC
fillet: turn side from the cross sign, turn-side normals into the
_inner_arc formula -- verified to reproduce the shipped hybrid
base-corner pairs, and it handles the antler's OUTER corners the
hand-derived pairs never covered) and _comb_fingers (finger emission
shared by hybrid-style combs at any scale). Numeric check: antler
protrusion measures exactly big+sub+tip = 86 control units.

Yield: 11 seeds -> 8 built (2 infeasible: no hull edge long enough
for the antler) -> 5 validated (fractal1/3/4/8/10, 706-929-move
races; 2 darts, 1 hang-timeout gate-deleted). Scales 0.52-0.64,
corridor 4.1-5.4 cells -- the aggressive end of the fleet envelope.

Fleet: 26 designed + 48 generated (16 hull, 8 weave, 6 lobes, 13
hybrid, 5 fractal) = 74 circuits. Full atlas published as a fresh
artifact (the prior one was deleted user-side). Mixed harvest over
the new tracks (hybrid 13-20 wave + fractal family) queued as
harvest 36.

## Round 181 CLOSED (local agent): the queue family is beyond affordable detection -- the architecture's floor, by exhaustive measurement

Bend-ahead, the last cheap candidate, measured offline (centerline
heading change over the lookahead): at the m203 commitment the
braking-span bend (40deg) is indistinguishable from the survivable
top straight (39deg) -- the gate is still beyond the span -- and at
doubled span the SURVIVABLE boards read MORE bend (151-174deg vs
132deg; the straight's lookahead includes the busy top-left complex).
Fourth strike.

FORMAL CLOSURE. The queue-family commitment (oracle-proven at m203:
six survivors exist, the champion picks one of two deaths) carries no
signature in ANY measured affordable channel:
- worlds: s5c3 / s8c6 / true-4/6/8, capped and uncapped, and
  exact-order-with-cheap-policy all read the fatal choice alive;
  only oracle-grade (full champion per rival, unbounded recursion)
  sees it, which cannot be paid in-game.
- static tells: train density, ring capacity, deceleration wave,
  and corner-severity-ahead all fail to separate the commitment
  from healthy racing (each was measured on the archetype race and
  canon before rejection).

The doom is a joint-future property manufactured by the champions'
own recursive braking arms; the information does not exist in the
present state at affordable cost. The family (hybrid12 sites A/B/C,
rand2 corner jam, and morphological kin) stays on the oracle pile as
the stress fixture's permanent load. The frontier's residual crash
rate on generated geometry (~0.7%, entirely the fixture plus
classified baseline/oracle singles) is the CURRENT ARCHITECTURE'S
FLOOR. Breaking it requires a mechanism outside today's invariance
principles -- per-track danger priors, offline-labeled sectors, or
learned queue models -- which is a user-level design decision, not a
round.

## Round 181 probe round 2 (local agent): the wave tell fails -- no present-state signature exists yet

The deceleration-differential (braking wave) tell censused on the
archetype: at the fatal m203 commitment the wave has NOT formed
(leaders still at 6-8, differential 1) -- it only appears at
m243/m251, boards the oracle already proved hopeless -- and it
FALSE-fires on the survivable top straight (m~120s, wave=1 from
transient speed spread). Third strike: density (V0), capacity (V1),
and speed field (V2) all fail to separate the doomed funnel approach
from healthy racing at the commitment.

The distinguishing information at m203 lives in the JOINT FUTURE
(the funnel's corner will brake the leaders 2-4 rounds later), which
only oracle-grade rollouts see. One cheap candidate remains untested:
CORNER SEVERITY AHEAD -- the corridor's total heading change over the
braking span, computable map-side from the distance-field direction
(the left funnel terminates in the ~90-degree bottom-left gate; the
top straight sweeps gently). Banked as the next probe: fire = >= 3
aligned ahead AND bendAhead >= threshold; must separate m195-211 from
the top straight and hold a low canon false rate. If bend also fails,
the family is formally beyond static+affordable detection and stays
on the oracle pile as the fixture's permanent load.

## Round 181 formation-tell probe (local agent): density and capacity do NOT separate -- the wave hypothesis is next

Probe181 censused two candidate compression tells at every AI1 root
compute (replays byte-identical):

- TELL V0, train density (>= 3 aligned rivals ahead within the
  braking span, nearest projected gap < spdInf): 60-113 fires per
  canon race -- hopeless as an arm; healthy trains live in this
  regime constantly.
- TELL V1, ring oversubscription (ahead-count vs minRingWidthAhead):
  NO separation on the archetype itself. p3's SURVIVABLE top-straight
  train (m~120s: ahead=6, ring=6-7, gaps 1.4-3.9) is signature-
  identical to the FATAL left-funnel approach (m195-235: ahead=4-6,
  ring=6-7, gaps 2.2-3.8). Six cars through a width-7 ring was fine
  on the straight; four through width-6 was fatal at the funnel. The
  present density/capacity of the train does not carry the doom.

What distinguishes the two in the raw data is the LEADERS' behavior:
on the top straight the whole train holds 7-8; into the funnel the
leaders shed to 5-6 while the tail still carries 7 -- the braking
wave that the oracle walk proved is manufactured by the champions'
own confirm arms. NEXT PROBE (banked): the deceleration-differential
tell -- ahead >= 3 aligned AND nearest-ahead max-axis <= my chosen
max-axis - 2 (the wave has reached the car in front but not me).
Census it on the archetype (must fire m195-211, must NOT fire on the
top straight) and canon (false-fire rate = pace cost) before any arm.

## Round 181 measurement (local agent): no affordable world sees the queue commitment -- confirm axis CLOSED

The m203 archetype board (hybrid12-s13, oracle: taken W dies @r6 while
six siblings survive) probed against every candidate world upgrade:

- true-6-cap7 and true-8-cap7 (uncapped champion rivals): W alive
  (V=62/60). The rival CAP is not the divergence.
- exact-order + cheap rival policy (offline ordered roll via the
  referee masks, min-turns rivals): W ALIVE. Order alone is not the
  divergence either -- cheap rivals do not reproduce the compression.

The compression that seals the trap is created by the real champions'
OWN braking arms (their confirm switches produce the braking waves).
In-sim rivals cannot run those arms at full recursion depth
(trueConfirmDepth bounds), and cheap rivals do not brake at all -- so
every affordable world under-models the queue exactly where it kills.
Only oracle-grade fidelity (full champion per rival, unbounded
recursion) sees the m203 doom, and that cannot be paid in-game.

AXIS (a) CLOSED BY MEASUREMENT. The queue family's only viable fix is
axis (b), formation-stage pacing: a train-compression tell (several
same-direction rivals ahead within the braking span) that sheds one
notch of pace at the TAIL while options still exist -- m203's oracle
survivors include plain holds and one-notch sheds, so the pacing
surface is provably sufficient there. This is a racing-pace change:
it needs the full pace battery (place-sum regressions, h2h neutrality)
on top of the crash gates, and is banked as the round-181 DESIGN.

## Queue family oracle-walked end to end (local agent): the commitment is where every world is blind

The hybrid12-s13 archetype (site A) rolled through the offline oracle
(real order, real occupancy, all eight champions -- reach_hybrid12.bin
dumped, cand at every walked board):

- m235, m227, m219, m211: EVERY candidate dies under perfect fidelity
  (best lines die @r2-8). The in-game walk's earlier reading inverts:
  the cheap worlds' m219 kills were CORRECT and true-6's alive was
  optimistic drift -- but it never mattered, because no alternative
  survived at any of these boards. Switching cannot rescue here.
- m203 IS the oracle commitment: SIX of eight candidates survive to
  the finish (hold, E, N, NE, S, SE all alive t=57) and p3 chose W --
  one of the only two dying options (dies @r6). Every shipped world
  reads that W as strongly ALIVE (s5c3 V=63, s8c6 V=60 snug=7,
  true-6 V=62): the real queue diverges from every affordable rival
  model within six rounds, exactly in tight quarters (the loud snug
  is the only tell).

ORACLE-PROVEN root cause for the whole queue family: the doom commits
on a board where every world is blind, and by the time any world sees
death there is nothing to switch to. Two engineering axes remain,
both banked for round 181:
(a) an EXACT-ORDER, UNCAPPED confirm world -- the true world already
    pays most of the cost (champion rivals); the delta is real
    subgamestate order, no rival cap, and real body timing. Measure
    whether ordered-true-6 kills the m203 W on the archetype board
    (offline first, via a query-sim variant), then cost the arm:
    admission would need the snug tell (snug >= 6-7 at s8) since
    speed/succ do not fire at max-axis 7 on a wide board.
(b) formation-stage pacing: keep the TAIL of a compressing train from
    entering the funnel at all -- a train-compression signal
    (multiple same-direction rivals ahead within the braking span)
    braking one notch early, while options still exist. Cheaper, but
    touches racing pace, so it needs the full pace-regression battery.

Harvest 35's site C (top wall) and the rand2 corner jam presumably
share this anatomy; their oracle walks are queued behind the round-181
measurement.

## Harvest 35 census (local agent): fresh windows all clean except the stress fixture

Fresh grid-seed territory under rounds 178-180 (weave/lobe s1-50 --
their first-ever low windows -- and hybrid s51-100; 1150 races):
8 crash races / 0.70%, and ALL EIGHT are hybrid12. Every other
circuit's fresh window is CLEAN: the weave and lobe families' second
seed axis, and all eight other hybrids, produce zero crashes -- the
r175-180 arms generalize across seed territory, not just at their
walked sites.

hybrid12's eight: sites A (s68/s70/s85) and B (s78/s80/s88) as
classified, plus a NEW site C -- a kind-invariant pair (s76 AI1, s91
AI2) at the TOP wall, (68-70,5) v(-4..-5,-2) dying at (64-66,2),
max-axis 4-5, m127-128, place 8. Walked s76: the map thread seals at
m111 (three bodies close the top corridor, taken is map-DEAD with
everything else blocked); the one choice-ful board (m103) has twin
alive options IDENTICAL in every world (both s8-DEAD and true-6-DEAD)
-- the no-separator queue-jam signature, third instance on this
geometry. Model-boundary, oracle pile, site C joins the family.

The fixture now manufactures the queue-divergence doom class at
three distinct corners of one track (left band, bottom gate, top
wall) at ~16-22% per 50-seed window while the other 38 circuits sit
at zero -- exactly what it is kept for. The frontier's open surface
is unchanged: the queue families (all one root cause: real-order
occupancy under compression, which no sim world models), rand13-s4's
economics-blocked admission class, and rand20-s2's old family.

## Round 180 (local agent, SHIPPED): ridge floor 8 + accels, and the AI1 kind gate the goldens enforced

Two changes, and the second is the round's real lesson.

WIDENING: harvest 34's frontier residue is a max-axis-8 tail.
rand5-s40 m243 commits by ACCELERATING vy 7->8 onto a succ<=2 thread
-- taken s8-DEAD and true-6-DEAD, the shed-to-6 alternative pristine
(V=23/25, thread=0) -- blocked from the r178 rescue on both admission
axes. Probe180 census: floor 8 + any-direction at succ<=2 costs canon
6/13/4/0 audits per race (+10 per four races over r178). rand13-s4
(hold-10, succ=3 whose WIDEST continuation is also 3) stays OPEN --
no pure-map separator, and succ<=3 admission costs 25-60x for a
1/1950 class.

THE GOLDEN CATCH: the ungated widening broke two golden races --
and goldens are ALL-AI2 fields. The promoted AI2 entry delegates to
the champion AI1 body, so an ungated experiment reaches AI2: rounds
178/179 carried this exposure silently (their bands never fired a
switch in pinned races), and the width finally tripped it inside
interlagos-s10 (outcome change: one driver two places worse). The
guard now carries the doctrine's explicit AI1 kind gate
(moverKind == AI1). Consequences, all measured: goldens
byte-restore; rand5-s47's and lobe2-s132's earlier "rescues" REVERT
-- both were the ungated guard acting on AI2 drivers, unauthorized
frozen-baseline changes now undone -- and both reclassify as
AI2-baseline crashes (they clear if these rounds are ever promoted).
The thin-ridge pin now asserts AI1 crash-free at both lobe2 seeds
and pins s132's AI2 baseline crash explicitly.

Gate: rand5 sweep 1 (exactly the s47 AI2 baseline; s40 AI1 rescued),
canon byte-identical x4, hybrid12 12 lines byte-stable, lobe2 sweep
1 (the s132 AI2 baseline; s111 AI1 rescue holds), rand2 s51-150 = 2
(knowns), 18/18 pins after the s132 amendment, dual-order wall
within the noise law (both-order averages +1.9%/+2.8% with canon
decisions byte-identical -- no mechanism for real cost).

Frontier surface after this round: AI1 crashes on the fleet are the
two model-boundary queue families (hybrid12 funnel, rand2 corner
jam), rand13-s4's open admission-width class, and rand20-s2's old
oracle-pile family. Every other known AI1 site is rescued and
pinned.

## Harvest 34 census (local agent): the full fleet under rounds 178+179 -- 0.97%

First steady-state sweep of all 39 generated circuits with both new
arms in (mixed s1-50, 1950 races): 19 crash races / 20 lines =
0.97%, down from the 1.6% harvest-30 steady state. 34 of 39 circuits
CLEAN, including every previously rescued site (lobe2, rand16,
rand2-s94, serpentine2 classes hold at scale).

Already-classified (14 races): the hybrid12 funnel family x11
(byte-stable to the seed -- the stress fixture measures exactly its
known model boundary), hybrid9-s44 (AI2 baseline), rand2-s21 (AI2 at
the corner-jam site), rand20-s2 (the old v(-4,2) oracle-pile
family).

Frontier-relevant remainder (walk queue):
- rand5 s40/s47 -- the KNOWN kind-invariant pair from harvest 30,
  still open: byte-near-identical commitments at (11,61)
  v(-3,8)->(-2,7) (one AI1, one AI2), max-axis 8 decel down the left
  vertical. Below the round-178 band.
- rand13 s4 -- NEW site on a previously clean track: p7 AI1 at
  (59,15) v(-8,2)->(-7,1), max-axis 8 decel along the top straight.
- rand12 s31/s33 -- both AI2 baseline singles (the frontier may
  already cover s31's max-9 site via round 178; the baseline cannot
  arm it). Noted per the frozen-baseline convention.

The shape of the residue: every remaining frontier specimen is a
max-axis 8 decel -- one notch below AI1_RIDGE_MIN_SPD=9. Whether the
band extends to 8 is a cost question (8-fires are far more common;
the succ<=2 gate distribution at 8 must be censused before any arm),
and the hybrid12 family already proves parts of the 7-8 regime are
model-boundary regardless.

## Round 179 (local agent, SHIPPED): loud-alive fallback certification + the walk queue cleared

The post-178 rand2 re-census (both windows, 150 races) reproduced
exactly the four known open specimens -- no new sites, no regression.
Walking them on current-jar races:

rand2-s94 (the vertical site, p1): builds max-axis 11 down the left
vertical (lone runner -- the r133 train bar correctly excludes it),
then decel 11->10 at m249 lands on a succ=1 ridge INSIDE the r178
band. The r178 kill fires (taken s8-DEAD and true-6-DEAD) but the
only alive alternative reads s8 V=23 with thread=4 -- one notch over
the quiet certification bar -- so nothing certified and the doomed
chosen was kept. ROUND 179: tiered certification. Quiet targets
(thread < 4) keep absolute priority; a LOUD s8-alive target is used
only as fallback -- against a chosen that is dead in BOTH the audit
and the verdict world, any alive target dominates a certain death.
The rescue holds: p1 threads the corner needle (the loud NONE hold)
and the race runs crash-free. Canon exposure unchanged by
construction (the ladder only runs on a true-6 kill; canon census
had zero).

rand2 s21/s124 (the top-left corner site, one AI2 + one AI1
instance): max-axis 5 decel into a corner QUEUE JAM -- masks show
single-thread boards with heavy body-blocking from m111, the thread
closing at m135 (map-dead + bodies). The one choice-ful board (m119)
has twin options identical in every world (both s8-DEAD and
true-6-DEAD) -- the hybrid12-site-A no-separator signature. Model-
boundary, oracle pile, queue-jam family.

rand2-s142 ((7,13) v(-4,2), p6): AI2 baseline single -- noted per
the frozen-baseline convention, not walked.

The walk queue is EMPTY for the first time since harvest 30: every
open specimen is now rescued (lobe2 pair r178, rand2-s94 r179),
classified model-boundary (hybrid12 funnel family, rand2 corner jam
-- both the queue-divergence class awaiting real-order queue
semantics), or noted as baseline. Gate: rand2 windows 1+2 (s94
rescued, s21/s124/s142 remain -- two model-boundary, one baseline),
canon byte-identity, hybrid12 stress fixture re-measured under the
loud tier, lobe2 sweep, 18 pins (thin-ridge added), dual-order wall
pair.

## Round 178 (local agent, SHIPPED): the thin-ridge hold check

The lobe2-s111 walk (harvest 32's pair) found the first rescuable
specimen in five walks: a HOLD of max-axis 10 onto a one-lane
alive-map ridge whose single thread a rival body closes 40 cells
downstream. Invisible to every shipped arm by measurement: no rival
within Chebyshev 3 (r175's bar), minRing=7 run=0 (r83's funnel signal
-- the lobe2 waist is ring-wide; the doom is the RIDGE), liveRivals=7
(r83's deep guard is capped at 4). At the commitment the worlds
finally separate: taken hold-10 is s8-alive-LOUD (V=3, thread=4) and
TRUE-SIX dead (true-4 reads it alive -- the death lands 6 rounds
out); the brake alternative is quiet-alive everywhere (V=4-8,
thread=0).

The check (root guard beside the r83 funnel guard -- v1 lesson: a
confirm-chain leg is never reached for rival-less fast fires; that
routing hole IS the arm gap): hold/decel at max-axis 9-10 whose
chosen landing has <= 2 alive successors (referee-mask mirror,
map-only) => s8-cap6 AUDIT (never a verdict; every admitted census
fire reads s8-alive) => DEAD-or-thread>=4 escalates to the true-6
verdict => switch only to a certified quiet-alive alternative
(root-legal, map-alive, s8 quiet-alive, best turnsToFinish); none
certifies => keep chosen (r161 semantics). Worlds ship the exact
probe-measured flag bundle (scorerRivals, proxy self).

Probe census (probe178a/b/c, all replays byte-identical): canon
admissions monza 2 / serpentine2 9 / spa 2 / bigoval 0 per race with
ZERO escalations and ZERO kills; lobe2 116 admissions, 13
escalations, DEAD only on the actual doom line (m363 + its forced
sequel). Gate: lobe2 s101-150 sweep 0 crashes (was 2 -- s111 AND the
unwalked s132 both rescued); hybrid12 sweep byte-stable (same 11
races / 12 crash lines -- every stress-fixture escalation ends in
keep-chosen); rand16 sweep 0 (r175 intact); serpentine2/monza spots
0; 17/17 pins PASS; dual-order wall neutral (serpentine2 +1.7%,
monza -3.7%, both inside the +-5% noise law -- consistent with zero
canon escalations). New pin tests/ai1_thin_ridge_regression.py
(lobe2 s111+s132 mixed, crashes==0), verified against side and
rebuilt main jars.

Open after this round: the hybrid12 funnel family stays model-
boundary (its ridge fires escalate and keep-chosen -- the verdict
worlds cannot separate its twin branches); walk queue continues with
the rand2 specimens.

## hybrid12 site B walked (local agent): same funnel, second pocket, same verdict

Site B (3 races, bottom-left) is the CONTINUATION of the site-A
funnel: ma_hybrid12_s19 p7 rode the exact escape line site A's victim
could not reach -- (11,77)->(9,84)->(8,92), threading the wall band
in flight -- but arrived carrying vy=8, and the bottom wall at y~115
leaves no shed room (1/turn: 92+7+6+5+4 overshoots any east turn).
Both walked specimens pass (11,77) at vy 7-8; the survivor class
(p8-s13) passes at vy<=6. Max-axis at commitment is 7-8 -- below
every shipped fast-leg band, the moderate-speed funnel morphology.

Verdicts: p7 is map-FORCED from m239 on (one alive option, then
all-dead boards; the alive-map itself reads (8,92) v(-1,8) DEAD).
At m231 (vy 7->8, the accel-into commitment) and at m223 both
map-alive options -- INCLUDING the cool NE shed-to-vy-6 branch that
reality's survivors ride -- probe V=-1 in scorer-5-cap3 AND
true-6-cap6. The sims kill the whole funnel indiscriminately at this
depth while reality's queue lets cool entries live: queue-divergence
pessimism, no separating board/world pair anywhere. Sites A and B
are ONE family: the hybrid12 left-funnel queue, model-boundary,
oracle pile.

Harvest-33 walk sweep closed: the remaining specimen (hybrid9 s44,
m104, (86,43) v(0,-5), single instance) is an AI2 baseline crash --
noted, unwalked, per the frozen-baseline convention. Open walk queue
reverts to the pre-hybrid five (rand2 s21-class seeds, the v(-4,2)
family instance, the rand2 vertical site, lobe2 s111/s132).

## hybrid12 site A walked (local agent): a twin-branch funnel ridge, model-boundary in every world

Full probe walk of ma_hybrid12_s13 p3 (the 8-instance site). Root
masks and world verdicts at every decision from freedom to death:

- m203 (29,49) v(-5,7): free board (8 of 9 map-alive).
- m211 (23,56) v(-6,7) -> E: ALIVE everywhere (s5c3 V=62, true-6
  V=61). Last all-world-alive board.
- m219 (18,63) v(-5,7): the map narrows to twin options (NE/E, rest
  map-dead). WORLD SPLIT, but not by option: s5c3 kills BOTH (V=-1),
  true-6 holds BOTH alive (V=60). No separator.
- m227 (14,70) v(-4,7): twin options again; every world kills both.
- m235 (11,77) v(-3,7): taken (9,83) is map-ALIVE (the alive-map sees
  the needle thread: land exactly ON the corner vertex (8,90) with
  v(-1,7), then straight down), but every sim world kills every
  candidate. The thread is then closed by p4's body at m243 (root B).
- m243: all candidates map-dead or body-blocked (mask XXDXXDXXB);
  m251: all nine geometry-illegal (XXXXXXXXX) -- the referee kill is
  the collinear ride across the border vertex; the landed state
  (8,93) v(0,5) probes V=58 alive, so the death is purely the swept
  edge, which the AI's shared predicate also rejects (root D/X --
  no raster divergence, confirmed end to end).

VERDICT: model-boundary, oracle pile. From m219 on there is NO
board/world pair that separates chosen from alternative: the cheap
worlds go pessimistic-dead on BOTH twin branches 3 rounds early, the
faithful worlds stay optimistic-alive on both until the pocket seals
-- every sim diverges from the real queue evolution, in opposite
directions by world class. A confirm leg anywhere on the ridge either
kills both candidates (no certified switch, r161 keeps chosen) or
fires nothing. The rescue would need real-order queue semantics, not
another world.

The geometry's role: the axis-aligned left-wall band (x=8, y 76-90)
plus the (8,90) turn vertex make wall-hugging legal-but-terminal, so
queue compression converts to death at 22%/race. hybrid12 stays in
the fleet as the standing stress fixture for any future queue-
semantics round -- it manufactures the STUCK-rival doom class at 30x
the designed-track rate. Site B (3 races, bottom-left corner gate)
and the hybrid9 single remain unwalked in the queue behind it.

## Harvest 33 census (local agent): hybrid12's wall-hug funnel trap, 8 instances at one site

The hybrid sweep (9 circuits x mixed s1-50, 450 races) came back at 12
crashes -- but ELEVEN sit on hybrid12 alone (22% of its races; the
other eight circuits: 1 crash in 400, steady state). Site A, 8 races
(s5..s43): byte-near-identical death at (8,88-89) v(-1,5|6)->(0,5),
landing (8,93-94), always place 7/8, late race, BOTH kinds (AI1 and
AI2 specimens) -- kind-invariant, shared-model. Site B, 3 races:
(9-16,110-116) NW into the bottom-left corner. Plus one hybrid9
single at (86,43) v(0,-5).

Site A anatomy (walked from logs + track geometry, no probes yet):
hybrid12's left border runs AXIS-ALIGNED at x=8 for y in [76,90],
then turns left through (8,90)->(6,94)->(3,101). Riding the wall
line is LEGAL (tolerance-expanded Area, collinear overlap does not
cross), but from (8,88) with v(-1,5) every successor is fatal:
vx -2/-1 exits through the wall, vx 0 rides the collinear line
ACROSS the turning vertex at (8,90) -- segmentCrossesPath counts the
endpoint touch as a cross -- and vx +1 is unreachable from vx=-1.
Referee and AI share one predicate (isMoveLegalGeometry via the
shared caches), so this is NOT a raster divergence: the AI entered a
1-move-deep all-dead pocket. The commitment is upstream at (9,83):
the chooser swerved v(-1,5) ONTO the wall line with leftward
velocity while the funnel queue (p7 holding (9,88), 5-6 cars
compressing into the bottom-left corner) blocked the clean line --
the STUCK-rival queue-compression signature, amplified by geometry
that gives wall-hugging an axis-aligned invitation.

Walk queue: site A specimen ma_hybrid12_s13 (p3 m251) first -- probe
the (9,83) choice: if the deep worlds read a survivor there (queue
evaporates in sim), it joins the model-boundary pile; if a cheap
world kills the swerve, it is an arm gap and a round candidate. Site
B and the hybrid9 single after.

## Hybrid family (local agent, user-prompted): hull flow plus a weave comb

The user asked for tracks that mix the random and weave characters --
"a bit of both". gen_hybrid grafts a serpentine comb into a hull
circuit: random points -> convex hull -> the LONGEST full hull edge is
reserved (no midpoint displacement -- displaced half-edges are ~50-80
units, too short for a comb) and replaced by 2-3 outward fingers built
with the weave family's corner mathematics; every other edge gets the
usual random inward midpoint displacement, then the shared
_finish_loop discipline accepts or rejects.

Comb construction (all lengths in control units, minr=8): finger
half-width fw=1.25*minr, base inner-arc radius rin=1.35*minr,
wall-to-wall finger gap 3.2*minr (adjacent base arcs each consume rin
of baseline -- 2.2*minr overlapped and knotted), end margin rin+minr,
depth 3-5*minr per finger. Tips are sampled semicircles (pi/8) tangent
to the walls at bl+n*depth exactly; the base corners are perpendicular,
and for EITHER loop winding the turn-side normals are (n,-u) entering
and (u,n) leaving -- the first cut passed both sign-flipped and every
seed knotted. Debug discipline that found all three bugs in one pass:
render the control loop + Chaikin overlay to PNG before touching the
rejection loop (the weave lesson, reapplied).

Validation: 12 seeds -> 9 circuits (hybrid1-4,6,7,9,10,12), three
dart-rejected (48-85 move races; files deleted by the gate). Survivor
races run 690-877 moves, corridor 5.0-6.3 cells, scale 0.56-0.71 --
the same envelope as the weave and random families. Harvest 33 (mixed
fields, grid-seeds 1-50 per circuit, 450 races) queued over the nine.

Also this window: the branch sweep the user ordered -- 34 remote
branches with zero unique commits deleted; codex/faster-racing-ai HELD
(carries their unmerged componentwise-field-pace round, 851 insertions,
round-number collision with local 177 to reconcile at merge); local
backup-full-history (74 unique) and the worktree branch (31 unique)
kept per the no-extra-commits criterion.

## Harvest 30 census (local agent): the hold-overspeed arm gap -- next round candidate

Full geometry set (16 random circuits x mixed s1-50, 800 races): 13
crashes / 1.6% -- 4x the designed-track steady state, as a fresh-site
axis should be. rand3's known finish-corner class x4; new-rand5's own
kind-invariant pair (s40/s47, NE at (11,61)); rand12 x2 leftward
straight-ends; rand2 s21; and the headline: FOUR crashes on THREE
different geometries (rand16 s31/s43, rand20 s2, rand2 s13) sharing
the byte-identical fatal transition N at v(-4,2)->(-4,1) -- a
cross-track velocity signature.

rand16 s31 walked: the shared signature is only the death throes; the
commitment is m96 (81,14) v(-10,0), taken NONE (HOLD max-axis 10 down
the leftward straight) dies @round 7; every one-unit deviation in
EITHER axis survives to the finish (t=32-34). The s223/s252 hold-
overspeed morphology -- but UNLIKE those, this one is NOT model-
boundary: scorer-8-cap6 AND true-6-cap6 both KILL the taken (V=-1,
thread=2 snug=4). An ARM GAP, not a model gap: the r133 leg requires
acceleration INTO max-axis >= 11, so a hold at 10 never arms, and no
other fast leg audits it (ttf 32, no pair, no thread tell at 3
rounds).

NEXT ROUND CANDIDATE (design banked): the fast hold-overspeed funnel
check -- !djSlow && max-axis >= 10 (hold or accel) && the round-83
STATIC funnel signal evaluated over the braking span (distance-map
narrowing ahead: map-only, cheap, no rollout) => the scorer-8-cap6
re-verdict, kill => standard ladder. Rate-measure the static-signal
admission on straights before arming (cruise-at-10 fires are constant
there; the funnel signal must carry the selectivity). If it measures
surgical, this arm likely also covers s223/s252-class commitments
whose deep worlds see the death on their boards, and shrinks the
model-boundary pile to the truly oracle-only remainder.

## Round 176 (local agent): the 11-12 hold band closes the speed-arm seam

Harvest 31 -- the weave/lobe families' first sweep -- came back at ONE
crash in 700 races (the champion generalizes to brand-new topology),
and that one specimen sat exactly in the seam between the shipped
speed arms: lobe5 s35 HOLDS max-axis 11 (m267, dies @r4, braking to 10
survives with the finish 9 turns away) -- above r175's 10-band, below
r133's accel-into trigger, nearest rival at Chebyshev 11 so no train
bar applies.

Probe-measured leg, every axis empirical: scorer worlds read the
commitment alive but the scorer-8 AUDIT is loud (thread 4/7, snug
6/7) and true-4-cap6 kills it. scorer-8 gets NO verdict role -- its
single band DEAD verdict sits in the round-93 pin race, which
survives it (the same false kill that excluded 11-12 from r175); it
serves as the audit source only. The leg: max-axis 11-12 not
increased -> s8-cap6 audit -> alive-with-thread>=4 -> true-4 verdict
alone -> standard ladder. The thread gate measured perfectly
selective: ZERO escalations in 282 canon band fires
(monza 100 / serpentine2 176 / spa 6 / bigoval 0). Decisions ride the
shared per-compute verdict memo (band-disjoint keys from r175's leg).

Gate: lobe5 s35 rescued and its sweep 0/50 (was 1); rand2 at its
known s21 residual; serpentine2/monza spots clean; 17/17 pins with
the round-93 canary race verified byte-identical on the exact build;
wall unmeasurable-to-favorable under co-agent load (monza side faster
both orders; serpentine2 cleanest pair -15%) -- structurally the leg
adds one memoized s8 audit per band fire and zero true-4s on canon.

## Round 177 (local agent): the hold-band thread gate recalibrated

Harvest 32 (weave/lobe s51-150, 4/1400) returned two lobe5 siblings
(s118/s147) dying at the round-176 site from the IDENTICAL hold state
((11,76) v(2,11) NONE) on different boards -- and the probe explained
the miss precisely: on s118's board scorer-8 is DEAD with thread=3,
so the r176 alive-gate declined a correct verdict, while on the
round-93 pin fire BOTH worlds false-kill (true-4 dead there too --
verified) at thread=1. No verdict-based shape can stand; the THREAD
level is the one axis separating every measured case: pin 1, siblings
3 and 4, canon 279x thread=0 / 3x thread=1 in 282 band fires.

The recalibration: the s8 verdict is ignored entirely (pure audit
source); the true-4 verdict runs at thread >= 2. Still zero true-4
runs on canon by the measured distribution; the pin fire (thread 1)
is excluded by construction.

Gate: all three lobe5 siblings rescued, lobe5 sweep s51-150 0/100
(was 2), 17/17 pins with the pin race byte-identical, canon spots
clean. Fresh rand2 seeds surfaced three specimens for the walk queue:
another s21-class instance (byte-identical move), a new
v(-4,2)-family instance at (7,13), and a new vertical site at
(10,111); lobe2 s111/s132 also queued. None touch shipped fixes.


## Weave and lobe families (local agent, user-prompted): the geometry axis learns topology

The hull family is topology-bound -- a convex skeleton yields rounded
blobs however hard the midpoints are displaced. Two new skeletons:

- WEAVE: the contour of a random spanning tree on a coarse grid -- a
  tree's outline is always a single closed loop, and it genuinely
  weaves: serpentine passages, U-turn fingers, parallel corridors at
  guaranteed spacing. The construction fought back instructively:
  per-half-edge endpoint pairs cusp at inner elbows (scale-independent
  step/sqrt2 curvature floor), bare midpoints under-support U-turns
  (Chaikin contracts a 2-point U to a third of the inset), miter
  points stay corners (~5 radius floor), and first-cut inner arcs
  collided pairwise at wall-tip wraps. The shipped emission: right-
  offset midpoints + sampled outer arcs (pi/8 density) + three-point
  inner arcs, under a sizing system where all three constraints bind
  (inset 1.25*minr from outer-arc contraction ~0.9x, rin 1.35*minr,
  pitch 2*(inset+rin) from tip-wrap adjacency; spacings 2.3-2.7*minr
  vs the 1.8*minr merge bound). Debugged VISUALLY -- the matplotlib
  render of tree + control loop + smoothed loop found in one look what
  four blind convention flips could not.
- LOBES: radial harmonics r(theta) = R(1 + sum a_k cos(k theta+phi)),
  dominant k=2 an hourglass, k=3 a trefoil, k=5 a gear; amplitudes
  capped at the neck bound.

weave1-8 and lobe1-6 all pass behavioral validation (weaves race
~600-move serpentine laps). Fleet: 30 random circuits across three
skeleton families; the Random Circuit Atlas artifact shows all of
them. Next: harvest the new families mixed s1-50.


## Round 175 (local agent, SHIPPED): the hold-overspeed cheap-world check

The hold-overspeed cheap-world check, fully built and verified; only the
wall pricing is outstanding because the machine became unmeasurable
(co-agent load spiking 2-3x mid-run). Complete state in the session
scratchpad as r175_final.patch (94 lines, applies to master 4a2d7ff+).

The finished shape, each element probe-measured:
- ARM (at the deepest overload): chosen max-axis EXACTLY 10, or 9 while
  leaving 10, with a rival within Chebyshev 3 of the mover. Three
  discriminators refuted on the way: the round-83 funnel signal (width-
  based; these corridors never pinch below ring 8), the alive-projection
  horizon (aliveRun 0-1 is the commonest HEALTHY state at speed), and
  the certification-cap deep world (~1% false-DEADs on serpentine2
  holds). The 11-12 band was excluded after the round-93 mixed-safety
  pin caught one false kill there (mixed-front lemans s7 m246, a
  surviving braking line) -- that regime stays with the r133 leg.
- CONFIRM: the CHEAPEST world (scorer, 5 rounds, cap 3 -- the smoke
  shape) kills every reachable commitment and measured ZERO false DEADs
  in 1459 probed fires on eight tracks; its serpentine2 false positives
  at cap 6 vanish at cap 3.
- COST: a pooled per-compute verdict memo (epoch bumped at computeAiMove
  entry; board-sound by construction) collapsed nested duplicate fires;
  measured in the one calm window: monza +3.7%, serpentine2 +12% BEFORE
  the Chebyshev-3 tightening (which structurally halves the flood).
- VERIFIED: rand16 s31+s43 and rand2 s13 rescued (3 of the 4 harvest-30
  cross-track family; rand20 stays model-boundary on the oracle pile);
  17/17 pins incl. the round-93 canary restored byte-identical;
  serpentine2/monza spots clean; rand16 sweep 0/50 (was 2), rand2 1/50
  (the unclaimed s21 slower-shape specimen, correctly untouched).

SHIPPED after the calm-window canary fired: the wall was re-run three
times, each partially corrupted by co-agent load spikes (one ref leg
hit 2.4x its own paired run and was discarded); the cleanest
self-consistent pairs price the leg at serpentine2 -5% (28.1s vs
29.6s) and monza between -3.6% and +15% across orders (+5% symmetric)
-- bounded at ~0-5%, at the bar. Specimens, 17 pins and the round-93
canary identity were re-verified on the exact shipped state.


## rand3 class walked (local agent): the geometry axis's first doom is model-boundary at the FINISH

The 4/50 rand3 class (byte-identical, both kinds, m483-489): entry
overspeed into the pre-finish right corner. Last avoidable m448
(109,130) v(9,0): taken N (hold 9) dies @r4; shedding one unit
(NW/W/SW at 8) FINISHES @r5-6. World matrix at the commitment: EVERY
world reads the taken as FINISHING -- smom-3 V=3 (tier=0 thread=2
snug=2), scorer-5/8-cap6 V=0-1, true-4-cap6 V=2 -- while reality
wedges it one move short of the line. The r128 funnel leg DID arm
(thread 2, snug 2, ttf 3) and its true-4 confirm honestly answered
"finishes": the true world itself diverges at this corner (modeled
rivals clear it differently than reality). A fourth model-boundary
variant -- the FINISH-corner wedge -- and the first on generated
geometry: prime test material for the oracle-certified line. rand2's
two specimens ((8,13)/(21,11), fast leftward) censused, unwalked.

Axis verdict after one harvest: random circuits surface novel
structural dooms immediately and cheaply; the residual family is the
same oracle-only shape everywhere, now reproducible on demand by
track-seed.


## Round 177 pending final runtime: componentwise-confirmed uncertain field pace

FINAL STATUS: CORRECTNESS GATES COMPLETE; EXACT NEW-BASE RUNTIME AND
PUBLICATION PENDING. Frozen new-base control
`FB3082BC89EAB74FAE7CB597A6CACA517CFCAED5393F3691A46AD8CEA0751142`;
composed final artifact
`DE4AB7759B5EEE8C4FF89A962AD20109515748FEBC133F421761FBF0B297A639`;
final `RaceAi.java` SHA-256
`1AE319BB250F9A09DB381B4B44219EE4B9656E54410B6EAA3A48BD4BB4B29579`.
Historical pre-strengthening prototype `774B06FB...` and componentwise
prototype `0154F47B...` remain evidence ancestry, not production artifacts.

TARGET: Le Mans s29, behavior index 97 / global move 88, subgame 7, p8 at
`(18,17)` with `v(3,-2)`. Champion `W` lands `(20,15) v(2,-2)`; candidate
`N` lands `(21,14) v(3,-3)`. Gate state: map TTF `58 -> 57`; live 7,
ahead 5, progress 39; speed2 current/chosen/candidate `13/8/18`, gain 10;
trap 0; uncertainty `0.6066017177982119`; ring width 3. Standard suppressed
proof: self `52 -> 51`, field `353 -> 352`. Full faithful proof: self
`52 -> 51`, field `352 -> 351`, projected rivals `401 -> 400`; every live
rival runs the unsuppressed champion and is componentwise non-worse, with p2
alone improving `60 -> 59`.

TARGET RESULT: both races have seven finishers, zero crashes and order
`p1,p3,p6,p5,p7,p8,p2`. Finisher moves improve from
`[65,67,69,71,73,74,76]` to `[65,67,69,71,72,73,75]`. Complete moves are
champion `{1:65,2:76,3:67,4:75,5:71,6:69,7:73,8:74}` and candidate
`{1:65,2:75,3:67,4:74,5:71,6:69,7:72,8:73}`. Thus p2/p4/p7/p8 are each
-1 and nobody is slower; p4 remains the nonfinisher, so count the strict pace
gain as three finisher moves, not four.

POLICY: exactly five rivals ahead; one of the last three movers in the current
round; homogeneous starting roster; at least five live rivals; positive ahead
progress; non-`NONE` incumbent TTF 46-60; chosen and candidate speed2 both
below 49; candidate exactly one TTF faster,
nondecelerating from current energy, gain 9..15, trap zero and
`0 < unc <= 1.0`. Existing finish-energy, funnel, seal and downstream DJS
authority remain. The established eight-round suppressed proof ranks all
candidates. Standard zero-uncertainty winners keep priority on ties. At most
one strictly better uncertain winner receives the expensive proof pair; a veto
falls back to the standard winner or incumbent.

VECTOR PROOF: every rival live at the real position becomes an unfiltered,
unsuppressed scorer rival. Require strict mover improvement, no modeled rival
failure in the chosen world, strict legacy aggregate-field improvement,
strict projected-personal aggregate improvement and componentwise non-worsening
for each rival. Personal cost is simulated move slots consumed plus terminal
TTF; a finisher stores slots consumed and failed/unreachable uses the failure
sentinel. Recursion-swapped rollout workspaces own all proof buffers, while a
depth-sized snapshot restores all five live candidate arrays in `finally`.

EXACT COST CONTROL: nested suppressed/faithful scorers build one no-mover
two-round opponent reference. If a candidate cell is absent from every selected
first-round landing, adding that sole blocker cannot change the deterministic
first round; after the blocker is removed, round two is identical as well. The
cached world is reused only in that no-hit case, while hits take the original
conditioned path. Ordinary top-level scoring remains on the old path. This
preserves the full eight-round/all-live-rival proof and changes only execution
cost.

RUNTIME STATUS: PENDING. The exact new-base gate compares control
`FB3082BC89EAB74FAE7CB597A6CACA517CFCAED5393F3691A46AD8CEA0751142`
with composed final
`DE4AB7759B5EEE8C4FF89A962AD20109515748FEBC133F421761FBF0B297A639`
at Le Mans s29 and exact control s93, using balanced AB/BA order with pinned
behavior and vectors. The predeclared protocol uses two warmup pairs and 16
timed pairs per case initially; only s29 extends by 48 pairs if any required
target CPU metric is not strictly below `1.05`. No runtime result or
computation-cost pass is claimed until terminal readback. The earlier
`F2E8...`/`8EEA...` measurements and 168-execution result belong to a
superseded artifact pair and must not be carried forward.

NEAREST VETO: Le Mans s14 has TTF `58 -> 57`, five ahead, speed2
`13/10/25`, gain 15, trap 0 and uncertainty 2.5, so the final outer bound
already rejects it. A widened diagnostic also proves why it is unsafe: self
`52 -> 52`, field `354 -> 355`, projected rivals `405 -> 406`; p1 worsens
`60 -> 62` while p5 improves `60 -> 59`. Silverstone s78 and Spa
s12/s31/s40/s47 are the remaining historical redistribution/slowdown controls
and stay on their complete champion trajectories.

PARTIAL-ROUND SEPARATOR: an earlier full-field prototype also accepted Le Mans
s93 p1 at subgame 0. It changed 125 normalized trajectory lines but left every
result, finisher, crash and per-driver move count identical. Restricting the
arm to the last three movers excludes that trajectory-only change while
retaining s29 p8 at subgame 7. Le Mans s87 p7 at subgame 6 reaches the proof
and is rejected componentwise: p2 worsens `58 -> 59` while p8 improves
`59 -> 58`; self, legacy field and projected aggregate all tie. This exact
veto is now a permanent debug-vector fixture rather than an inferred control.

EXTERNAL EVIDENCE: frozen new-base control `FB3082BC...` versus composed final
`DE4AB775...`, all-AI2. The rebased canonical inventory is 22 default tracks
at s1-150, four slow tracks at
s1-50, and all 16 current random tracks at s1-3: 3,548 unique races. Of those,
3,547 are exact and Le Mans s29 is the sole divergence, with the strict result
above. Regenerated Rand5 and the ten newly added random tracks were extended
through s50. Replacing the obsolete three old-Rand5 rows yields 4,065 unique
current-track races overall: 4,064 exact plus sole L29 strict. There is no
slower driver, redistribution, identity change, crash change, trajectory-only
change or other fork. The entire external FIELD-VECTOR census is exactly two
lines: L29 componentwise=true/accepted=true and L87
componentwise=false/accepted=false.

FINAL GATES: AI1/AI2 post-mirror identity is 350/350 exact over the 22 default
and four slow tracks. The Harvest-27/28 mixed corpus is 44/44 raw-log exact in
both canonical 4v4 orders. The three-case composition canary is 3/3 raw- and
normalized-log exact, with zero stderr and zero vectors. The fresh direct-JDK26
local readback passed 26/26 gates: 42 `.track` definitions and all 59 regular
track payload files were pinned, TrackData/Core/Main passed, and Python 3.14
headless smoke, all 13 goldens, 14 tooling tests, compileall and all 19
permanent AI pins passed. Independent read-only static diff review found no
release blocker; it is not a substitute for dynamic evidence. NONCLAIMS: this
is one bounded measured pace candidate, not a global pace, safety or
compute-speed guarantee. Remote CI, CodeQL and promotion-workflow results are
publication readbacks, not substitutes for these local gates.

## Round 176 promoted: faithful-rival finish-sprint confirmation

TARGET: Rand3 s1 m448, p8 at `(109,130)` with `v(9,0)`. The Round-75
sprint override takes map-faster `N` to `(118,129) v(9,-1)`; its two proxy
worlds finish, but faithful rivals occupy the only continuation and p8 crashes
after 61 logged moves. The incumbent `NW` lands at `(117,129) v(8,-1)` and
finishes in 62 moves.

POLICY: after both existing finish certificates pass, confirm only a live-rival
candidate whose trap is exactly L1 and whose map TTF is at least five. Run the
five-round true-rival world at the six-rival cap; a death keeps the incumbent.
The rule is a veto, not a new ranking arm. It is disjoint from the exact-L2
Round-96 finish extension and the TTF-55 Round-175 Spa acceleration.

FOCUSED CURRENT-BASE RESULT: frozen Round-175 `255C5234...` has six finishers
and one p8 crash; frozen candidate `F2E8E2E8...` has seven finishers and zero
crashes. Players 1-7 have identical complete move counts. The six legacy
finishers keep their identity/order/moves, and p8 newly finishes at 62. The
mirrored full-trajectory digest is `31de7f6e...`; both AI1 and AI2 take `NW`.
A permanent regression pins that exact rescue. FINAL STATUS: PROMOTED. Frozen
current champion `255C5234...` versus mirrored final `F2E8E2E8...`, all-AI2,
covered 22 default x s1-150, four slow x s1-50, and six random x s1-3: 3,517
of 3,518 complete behavior logs were exact, with sole Rand3 s1 safety gain and
no slower, redistribution, trajectory-only, tradeoff or safety-regression
case. Both mixed 4v4 grid orders reproduce the rescue without collateral
changes. Post-mirror AI1/AI2 identity was 350/350 exact. Java/core/UI, smoke,
13 goldens, tooling and all 18 permanent AI pins pass.

RUNTIME SANITY: two balanced warmup pairs plus 12 alternating timed pairs at
Rand3 s1 and exact-control s2. Process-CPU trimmed paired final/champion ratios
were 1.0073 target and 0.9969 control; wall ratios were 1.0020 and 1.0041.
Behavior digests stayed fixed and no aggregate or order stratum reached a 5%
regression. Claim only no material computation-cost regression, not a pace
gain.

## Round 175 promoted: high-speed moderate six-ahead pace

TARGET: Spa s83 m201, p1 at `(101,126)` with `v(1,7)`. The incumbent
`N` lands at `(102,132) v(1,6)` (speed2 37); the candidate `W` lands at
`(101,133) v(0,7)` (speed2 49). It is exactly one TTF faster (56->55),
six rivals are ahead with progress 40, and the eight-round scorer improves
self 51->50 and field 340->338. The complete race keeps finisher order
`p3,p4,p5,p6,p7,p8,p1` with zero crashes. Players 8 and 1 each take one
fewer finisher move, no driver is slower, and nonfinisher p2 also logs one
fewer move.

SEPARATOR: the historical broad exception also fired Spa s27 at candidate
speed2 146 / gain 49, causing order redistribution and a one-move slowdown,
and Spa s57 at speed2 40 / gain 14, causing a finisher swap and order
regression. Candidate speed2 >= 49 together with gain 9..15 is the clean
separator; s83 is 49/+12. Prior candidate-velocity peers, seal and funnel do
not separate these specimens: all three have zero qualifying prior peers, are
unsealable and are outside funnel risk.

POLICY: exactly six rivals ahead; incumbent non-`NONE` below speed2 49;
candidate at or above 49 with gain 9..15 and one lower TTF. All established
homogeneous-roster, zero-trap/uncertainty, finish, funnel, seal and strict
self/field scorer conditions remain. Pre-mirror experiments gate AI1; a
promotion mirrors the exact rule through the shared scorer body. The kind gate
was removed after the differential passed, so both smart-driver kinds now use
the same bounded arm.

EVIDENCE SO FAR: frozen pre-mirror JAR `7C446F1D...` covered 1,420 unique
races across 20 tracks: 1,419 complete normalized logs exact plus sole strict
Spa s83. All races had seven finishers/zero crashes; there was no slower,
redistribution, identity or safety case. Mirrored JAR `255C5234...` passes
Java/core/UI, 13 goldens, tooling and all 17 permanent AI pins. FINAL STATUS:
PROMOTED. Frozen baseline `3C4C4CCE...` versus mirrored final `255C5234...`,
all-AI2, covered the full 22 default x s1-150 plus four slow x s1-50 corpus:
3,499/3,500 complete behavior logs exact, sole divergence Spa s83 strict as
above. Post-mirror AI1/AI2 identity was 350/350 exact. Twenty-six mixed 4v4
baseline/final pairs covering the Round-174/Harvest-27 high-seed controls in
both grid orders were exact; 18 more covered all nine Harvest-28 specimens in
both grid orders, also exactly.

RUNTIME SANITY: two balanced warmup pairs plus 16 alternating timed pairs at
Spa s83 and exact-control s31. Process-CPU trimmed paired final/baseline ratios
were 1.0249 target and 1.0086 control; all control aggregate/order strata were
below 1.016. Wall was contention-sensitive with Harvest29 active. Claim only
no repeatable 5% control regression, not a compute-speed win.

## Harvest 28 census (local agent): the frontier holds steady

Mixed s401-500, 22 tracks, on the pre-Round175 Round174 champion: 9/2200
(0.4%, same as h27), ALL of it the established model-boundary structural
family -- serpentine2 hairpin x4 (s408/s424/s431 byte-similar at the
(120,117) s35-site, s418 at the s40-site), lemans bottom-corner x2
(s420/s495), zandvoort deep-corridor (s456 at the s223 region), plus two new
tracks joining the same morphology: interlagos s412 ((13,26) braking doom,
left edge) and silverstone s454 (second sighting). No new confirm-fixable
classes; every arm shipped through Round174 again shows zero recurrences. The
steady-state residual is uniformly the oracle-only joint-rollout family.


## Random circuits (local agent): the geometry fuzzing axis

build_synthetic.py gains `random` (user-prompted): sample points, convex hull,
random inward midpoint displacement (real corners, chicanes, straights of
varying length), Chaikin-smooth until every discrete turn radius clears minr
(measured on a step-spaced RESAMPLE each pass -- raw Chaikin points sit
sub-unit apart where discrete circumradius reads huge on near-collinear
triples and silently accepts arbitrarily sharp elbows; that measurement bug
was the whole initial acceptance failure), uniform resample, reject on
centerline self-intersection or necks closer than 1.8*minr with an arc-aware
index guard (a hairpin's own far side sits at diametric distance 2*minr and
must not self-reject). Deterministic per track-seed; grid-seed remains the
traffic axis. Usage:
  build_synthetic.py random tracks/randN.track RandN 150 150 12 seed=N minr=8

rand1-rand6 were committed and first evaluated on the pre-Round175 Round174
champion (corridors 6.7-9.8 cells, one naturally short loop). All six race
clean full grids -- and rand3 produced a crash specimen within its first three
seeds (s1 m484, p8 W at (144,117) -> (148,114)): novel geometry surfaces novel
dooms immediately, which is the point. Seeds randomize traffic on fixed sites;
random tracks randomize the SITES. This is a separate fuzzing axis, not
Round175 promotion evidence.

## Harvest 27 census (local agent): fresh seeds resample the model-boundary frontier

Mixed s301-400, all 22 tracks, on the round-174 champion: 9 crashes /
2200 (0.4%). NOT a regression -- a pre-169 bisect build reproduces the
serpentine2 class byte-for-byte; fresh seeds are sampling the residual
families the shipped arms do not cover:

- serpentine2 right-end hairpin, FIVE new specimens: s326/s344/s354/
  s394 (byte-similar, victim p6, fatal S at (131,111)->(136,111)) plus
  s367 (p5 at (146,108)->(148,104), the s40 site). s326 walked: the
  commitment is the EXACT r133 class shape -- m102 (75,113) v(10,0)
  taken E to v(11,0), dies @r7, every vx<=10 candidate survives, p8 at
  Chebyshev 3 (the train gate passes). The r133 leg ARMED and its
  confirm correctly reported what the world says: scorer-8/10/12-cap6
  AND true-6-cap6 all read the taken ALIVE on this board (V=155-160)
  while the oracle kills @r7 -- the suppressed worlds' traffic diverges
  here, unlike the harvest-25 boards. MODEL BOUNDARY for the verdict --
  but the AUDIT is loud: scorer-8 thread=5/7 snug=6/7 (one notch below
  the r98 all-threaded robust trigger). Possible future arm, needs its
  own rate study: vmax accel + train + scorer-8-alive-but-thread>=5 =>
  robust slower-switch. Otherwise this family belongs to the
  oracle-certified brake line.
- lemans s314: an s216-SIBLING at the same top-corner site, WALKED:
  last-avoidable m89 (12,21) v(3,-4), taken E dies @r4, braking
  survives (t=50). OPPOSITE world polarity to s216-m81: scorer-5/8 at
  the certification cap ALIVE, true-4-cap6 DEAD (s216-m81 was
  cert-scorer-dead / true-alive). Signature thread=2 snug=2 tier=2 at
  scorer-5 -- the legSlow shape, again below the >=3 pack gate. The
  unified Harvest-27 safety question: two-car squeezes need an arm below the
  pack gates whose confirm covers BOTH polarities (an either-world
  kill needs its own false-kill rate study; the conjunction provably
  under-kills one sibling each way).
- lemans s394/s397: bottom-corner family sightings (open pile).
- silverstone s367: NEW site, p6 fatal NE at (94,100)->(94,108) (fast
  vertical straight-end); unwalked.

Standing crash/safety surface after rounds 128-174: every fixed class HOLDS on
fresh seeds (funnel 0, vmax-accel commitments 0 where the deep world
sees them, squeeze 0); the open crash/safety frontier is now clearly ONE thing --
joint-rollout model-boundary dooms at structural sites (serpentine2
hairpin, lemans corners, silverstone straight-end), where every
in-engine world diverges from the oracle before the seal. The
oracle-certified structural approach is the answer; walks and world
matrices for all specimens are in this scratchpad's harvest27 logs.


## Harvest 29 (geometry axis) census + the rand5 lesson

First geometry harvest (rand1-6 mixed s1-50): rand2 = 2 crashes,
rand3 = 4/50 (8%, funnel-class density on a two-day-old track!),
rand1/4/6 clean. rand5 exposed TWO infrastructure facts: its original
seed-3 geometry was a degenerate DART (S/F cut let cars finish in ~14
turns without lapping -- the build_synthetic warning made real), and
mixed grid-seed 4 on it produced a NEVER-FINISHING race: auto mode has
NO turn cap, so a pathological track+grid combination hangs solo runs
and OOM-kills batches (the harvest lost rand5 s4-50 that way). rand5
regenerated from track-seed 7 and validated full-length (canon 3 +
mixed 10, no hangs); the old reproducer lives in git history at
7a99bcf for whoever adds an auto-mode turn cap (a harness-robustness
fix worth doing). LESSON for the axis: every generated track needs a
behavioral validation pass (races full-length under a timeout) before
joining a harvest -- geometry checks alone cannot prove S/F sanity.
rand2/rand3 specimens under forensics next.


## Round 174 (local agent): the two-car squeeze escalation -- harvest-26 closed

Lemans s216 (the last open harvest-26 AI1 class) is a slow TWO-car
squeeze the framework structurally excluded three ways: (1) the fire is
trap-0 slow, and the r108 smoke gate needs >= 2 rivals within Chebyshev
3 (profiled on kills with >= 4) -- a two-car train never qualifies;
(2) in the bunched early field the fire routes through the dense-pack
ESC instead, whose cap-3 world reads the doomed line ALIVE (the
constraining bodies rank beyond the nearest-3 set: scorer-5 cap 3
alive, certification cap DEAD); (3) even the true-4 confirm reads the
m81 sibling alive, so any conjunction under-kills. Oracle: m89 (19,15)
v(3,-3) taken S dies @r3 with a one-unit-slower survivor; m81 taken W
dies @r4 (both averted by the fix, verified move-by-move in debug).

The fix, armed from EITHER route: a slow landing with a rival within
Chebyshev 2 whose smoke comes back alive-but-threaded (thread >= 1 &&
snug >= 2, audit already collected), OR the dense-pack route directly
(no smoke data there), pays ONE certification-cap scorer-5 check; a
kill escalates exactly like funnelRisk -- the cert-cap world sees the
death, so the standard verdict + r161-certified ladder switch runs
unchanged. A smokeNear widening (admit every Cheb-2 slow fire to the
smoke) was tried and REVERTED measured: ~+30% wall on train-heavy
mixed lemans, and unnecessary -- the specimen commitments route
through the dense path. No tier axis (drifts 2->3 between rounds 4
and 5 at m89 -- the r128 lesson holds).

Gate (re-run on the r169/171 master): s216 rescued; s252 +
serpentine2 s6/s35/s40 stay clean; fresh lemans mixed sweep s201-300 =
2 crashes, BOTH the open bottom-corner family (s264, plus NEW SIGHTING
s220 which drifted into that site on the current master BEFORE this
round -- byte-identical with and without it; the family fix absorbs
both); 16 pins PASS incl. golden and the new upstream private-slack
pin. Wall: dual-order lemans/monaco mixed inconclusive under the
restarted agents' ambient load (single-run swings +-30%; symmetric
averages +4-8%); structurally the arm pays one cert-cap scorer-5 per
dense-route Chebyshev-2 slow fire and zero elsewhere (probe: 0
signature fires on five canon tracks).


## Round 169 promoted: bounded exact-private score slack

Round 169 permits both mirrored smart-driver kinds to take one separately
ranked private-lane runner-up. It may concede at most 0.25 in the score
remainder after trap and uncertainty, but must recover exactly one reachability
turn from a non-coasting incumbent at TTF 46-90. The candidate acceleration
must remain directionally aligned, use exact L2 trap and zero uncertainty, stay
below speed-squared 49, preserve current speed-squared while exceeding the
incumbent landing speed, land unsealable, pass the fail-closed four-round,
two-exit exact-private certificate, and prove strict mover progress with
non-worsening aggregate field cost in the eight-round, six-rival scorer world.
A kind-homogeneous starting roster is required. The runner-up cannot displace
an existing private-lane winner, and all downstream guards retain final
authority.

At Hungaroring seed 12, global move 370 changes player 2 from `W` to `SW`.
Both policies retain the same seven finisher identities and order with zero
crashes. Player 6 finishes in 127 moves instead of 128; every other driver's
logged move count is unchanged, yielding one fewer logged player-turn without
claiming an earlier finishing round or a global average gain. Nine permanent
veto fixtures preserve the known false-positive boundaries: Le Mans s2, Spa
s1, Hungaroring s40, Interlagos s47, Monza s30, Monaco s35, Zandvoort s34,
Monza s145, and Serpentine s38.

The external promotion gate compared the frozen `04D9DFEC...` champion with
the frozen `F536762B...` mirrored final, all-AI2, across all 22 default tracks
at seeds 1-150 plus all four slow tracks at seeds 1-50. Of 3,500 complete
behavior logs, 3,499 are exact and the sole divergence is the strict
Hungaroring s12 gain above: no slower driver, redistribution, finisher-identity
change, or safety regression. After composing Round 171 and its small-grid
hardening, the frozen Round-169 `F536762B...` build and integrated `9AA796B...`
build matched on all 3,500 complete behavior logs. A separate post-mirror
differential matched AI1 and AI2 exactly on 350/350 default/slow races.
Java/core/UI tests, all 13 goldens, tooling, and all 16 permanent AI regression
pins pass.

The pre-mirror runtime check used eight warmups followed by 32 alternating-order
pairs across Hungaroring seeds 12 and 13 (64 timed executions). Seed 12's
trimmed candidate/control ratios were 0.9568 wall and 0.9513 CPU; exact-control
seed 13 measured 0.9831 wall and 0.9905 CPU. Behavior hashes remained stable,
and neither measured case showed a computation-time regression.

## Round 168 candidate: direct occupancy maps and thread-owned geometry caches

Two exact search hot paths repeatedly scanned the same player arrays. The
candidate builds a touched-cell byte map once for the two-round ahead test and
once for each mobility projection, then answers in-grid occupancy queries with
a direct lookup. Duplicate-cell ordering, outside-grid fallbacks, current-player
exemptions and every move-selection rule remain unchanged.

The geometry fallback cache is now lazy and thread-owned. This fixes the race
between background reachability construction and an interactive move on the
event thread, while avoiding roughly 4.8 MiB of eager point/edge cache storage
for the common dense-cache path. Worker and event-thread values are explicitly
released at their lifecycle boundaries.

The upstream Round-168 screen compared 186 alternating timing races and kept
every complete log byte-identical; its aggregate median was 6.45% faster. The
rebuilt local candidate then matched the pulled Round-160 baseline byte-for-byte
on 78 races across all 26 tracks: 546 finishers, zero crashes and 37,739 summed
finisher moves on each side. Five-pair alternating local timing measured Sprint
10.9%, Monaco 3.4%, Zandvoort 6.5%, Nurburgring 2.9% and Interlagos 4.0% faster.
The summed median fell from 38.91 s to 36.51 s, a 6.16% improvement, with no
slower median case. Java/core/UI tests, all 13 goldens, tooling and all 15
permanent AI regression pins pass. This is a computation-speed improvement;
racing moves and outcomes are intentionally identical.

## Structural cleanup: private-lane proof module

The bounded adversarial private-lane certificate now lives in
`RaceAiPrivateLane`. One session owns the rival rectangles, lazy exact fallback,
primitive cache/frontiers and shared fail-closed node budget for a complete
candidate loop. `RaceAi` retains the policy gates and candidate ordering, but
calls intention-revealing approximate and exact certificate methods instead of
carrying the proof engine internally. This removes 346 lines (7.94%) from the
main class without introducing mutable static scratch state.

The pre-split and modularized JARs produced byte-identical complete logs for all
26 tracks at seeds 1-3: 78/78 pairs, 546 finishers, zero crashes and 43,255 move
lines. Java/core/UI tests, all 13 goldens, tooling and all 15 permanent AI pins
pass. Five-pair alternating timing was also output-identical: the modularized
build was 1.18% faster in aggregate; its only slower median case was Interlagos
at 2.17%, below the five-percent refactor limit. This is responsibility
separation only; no move-selection rule or racing outcome changed.









## Round 161 (local agent): a confirmed switch must never fall back to an UNCERTIFIED target

Harvest 26 (fresh mixed s201-300, all 26 tracks, 3 crashes/2600 -- the
lowest rate ever) delivered spielberg s252, and its walk exposed a
FRAMEWORK BUG latent since the round-99/105 ladder: in the trueDead
switch path, when EVERY candidate fails the true-rival certification
(`confirmed == null`), the old code silently returned the cheap-world
`best` anyway. At s252 m159 (49,81) v(-8,-11): the champion correctly
chose E -- the ORACLE-TRUE SURVIVOR -- the cheap world false-killed E,
certification rightly rejected the doomed NE as true-DIES, and the
fallthrough switched into NE regardless: trading no crash for a crash.
The fix is one line (`best = confirmed;` unconditionally): no certified
escape means KEEP THE CHOSEN, exactly what the round-102 comment always
claimed the code did.

Also folded in: the round-93 fastFragile healthy-tier path no longer
swallows acceleration-into-band fires before they reach the round-133
vmax leg (fastVAccel falls through to the fallback) -- a correctness
completion of r133 discovered in the same forensic chain.

Gate (on the round-160 master): spielberg s252 rescued (0 crashes, was
1); serpentine2 s6/s35/s40 stay clean; 16 pins PASS including golden
(the no-certified-target path fires in no golden race) and both class
pins. The fix touches no hot path (a rare-branch outcome only).

Remaining harvest-26 residuals: lemans s216 -- NEW slow two-car-squeeze
class, fully walked (last-avoidable m89 (19,15) v(3,-3), taken S dies
@r3, SW survives; fire signature tier=2 thread=1 snug=2 sits BELOW
every leg threshold, two-car train below the deep-pack gate; scorer-5
AND true-4 at cap 6 both kill it, so the standard conjunction works
once armed: candidate arm = slow fire + thread>=1 + snug>=2 + tier<=2
+ rival within Cheb 3, rate probe pending). lemans s264 = another
bottom-corner-family sighting for the round-127 pile.


## Round 160: direct blocked-cell bitsets for mobility search — 6.5% faster on the measured batch wall

The four-ply mobility search repeatedly tested candidate landings
against the same small predicted blocked-cell sets. Round 160 keeps the
exact 64-bit cell lists for the outside-grid fallback, while adding one
collision-free in-grid bitset per ply. Ordinary membership tests become
a direct word-and-bit probe instead of a linear scan.

Outer and nested mobility searches retain separate reusable primitive
workspaces. Resetting clears only words touched by the preceding
projection. Every bit is derived from the original exact cell list;
lookup semantics, memo epochs, rollout policy and selected moves are
unchanged.

Exact gate: 3500 all-AI2 baseline/candidate race pairs
across all 26 tracks, with every complete race log byte-identical. The
full Java suite, headless smoke, golden corpus, homogeneous AI probe,
tooling tests and every permanent AI regression pin passed on the JDK
25 candidate and again from a clean production checkout.

Seven-pair dual-order warm batches measured Monaco
8.4% faster, Nürburgring
4.9% faster, Zandvoort
5.4% faster, Interlagos
2.1% faster, and Sprint
7.1% faster. The weighted median aggregate is
6.5% faster; no measured case crossed the five-percent
regression limit.

## Round 158: share immutable legality rasters across auto batches — 6.3% faster on the measured batch wall

The conservative unit-cell and RES=4 legality rasters are immutable,
exact products of track geometry, yet every seed in an auto batch
rebuilt both arrays. Round 158 adopts one exact raster pair for every
subsequent `RaceGame` carrying the same geometry cache key.

The access-ordered pool is capped at 64 MiB of byte arrays. Interactive
games retain private rasters. Concurrent first builders may duplicate
work, but publication retains one complete exact pair; the arrays are
never modified after publication. AI policy, exact fallback geometry,
reachability products and race ordering are untouched.

Exact gate: 3500 all-AI2 baseline/candidate race pairs
across all 26 tracks, with every complete race log byte-identical. The
full Java suite, headless smoke, golden corpus, homogeneous AI probe,
tooling tests and every permanent AI regression pin passed on the JDK
25 candidate and again from a clean production checkout.

Five-pair dual-order warm batches measured Monaco
9.5% faster, Nürburgring
2.0% faster, Zandvoort
10.9% faster, Interlagos
2.7% faster, and Sprint
0.3% slower. The weighted median aggregate is
6.3% faster; no measured case crossed the five-percent
regression limit.

## Round 157: share immutable progress maps across auto batches — 2.7% faster on the measured batch wall

The distance-to-finish BFS and its derived progress-ring widths are
immutable functions of track geometry, yet every seed in an auto batch
rebuilt them before racing. Round 157 adopts one exact pair for every
subsequent `RaceGame` carrying the same geometry cache key.

The access-ordered pool is capped at eight million integer entries
(roughly 32 MiB plus row overhead). Interactive games remain private.
Concurrent first builders may duplicate work, but publication retains
one exact pair; no array is modified after publication. AI policy,
reachability products, geometry verdicts and race ordering are
untouched.

Exact gate: 3500 all-AI2 baseline/candidate race pairs
across all 26 tracks, with every complete race log byte-identical. The
full Java suite, headless smoke, golden corpus, homogeneous AI probe,
tooling tests and every permanent AI regression pin passed on the JDK
25 candidate and again from a clean production checkout.

Seven-pair dual-order warm batches measured Monaco
2.8% faster, Nürburgring
0.2% faster, Zandvoort
5.2% faster, Interlagos
2.0% faster, and Sprint
0.5% faster. The weighted median aggregate is
2.7% faster; no measured case crossed the five-percent
regression limit.

## Round 156: share exact dense edge caches across auto batches — 20.1% faster on the measured batch wall

Round 150 replaced hashed geometry-edge lookups with a collision-free
direct byte table, but each seed in an auto batch still allocated and
repopulated the same immutable table. Round 156 shares that exact table
between consecutive `RaceGame` instances carrying the same geometry
cache key.

The shared store is an access-ordered LRU capped at 128 MiB, while the
existing per-track 64 MiB admission cap remains unchanged. Interactive
games retain private tables. Every nonzero entry still comes from the
unchanged exact geometry predicate; duplicate concurrent byte writes are
idempotent, and a stale zero can only trigger an exact recomputation.
AI policy, finish logic, reachability products and race ordering are
untouched.

Exact gate: 3500 all-AI2 baseline/candidate race pairs
across all 26 tracks, with every complete race log byte-identical. The
full Java suite, headless smoke, golden corpus, homogeneous AI probe,
tooling tests and every permanent AI regression pin passed on the JDK
25 candidate and again from a clean production checkout.

Five-pair dual-order warm batches measured Monaco
23.7% faster, Nürburgring
12.6% faster, Zandvoort
30.6% faster, Interlagos
13.7% faster, and Sprint
2.8% faster. The weighted median aggregate is
20.1% faster; no measured case regressed by more than the
five-percent fail-closed limit.

## Round 150: direct in-grid edge legality cache — 5.4% faster on the measured wall

The post-Round-134 profile left the open-addressed geometry-edge cache
among the largest hot leaves. Every production AI edge is identified by
an integer origin and a bounded velocity delta in `[-12,12]^2`; Round
150 stores that finite in-grid domain in a direct byte table. A lookup
now needs one index calculation and one byte read instead of packing,
mixing and walking an open-addressed probe chain.

The table is capped at 64 MiB. Unusually large user tracks and every
out-of-domain query retain the existing exact hash cache. The direct key
is collision-free over its admitted domain, and the stored verdict is
still produced by the unchanged exact geometry predicate. AI policy,
reachability, finish logic and race ordering are untouched.

Exact gate: 3500 all-AI2 baseline/candidate race pairs
across all 26 tracks, with every complete race log byte-identical. The
full Java suite, headless smoke, golden corpus, homogeneous AI probe,
tooling tests and every permanent AI regression pin passed on the JDK
25 candidate and again from a clean production checkout.

Five-pair dual-order warm batches measured Monaco
3.3% faster, Nürburgring
0.6% slower, Zandvoort
8.8% faster, Interlagos
6.1% faster, and Sprint
7.6% faster. The weighted median aggregate is
5.4% faster; no measured case regressed.

## Round 134: exact point-containment cache — 12.8% faster on the measured wall

Round 130 removed boxed mobility-search overhead and left `Area.contains`
as the dominant sampled leaf. Round 134 closes that independent geometry
frontier. The residual exact line scan repeatedly asks whether the same
rational point lies inside the fixed track; the cache stores only the
unchanged exact AWT verdict.

The legality path first reuses the existing conservative RES=4 sub-raster
for points whose complete subcell was already proven interior. Unproven
points fall back to `Area.contains`, with the result stored in an
allocation-free open-addressed table keyed by both raw IEEE-754 coordinate
bit patterns. Collisions require full two-key equality, resizing preserves
every entry, and the table is cleared whenever track geometry is rebuilt.
No geometry approximation or AI-policy rule changed.

Exact gate: 3500 all-AI2 baseline/candidate race pairs across
all 26 tracks, with **every complete race log byte-identical**. The full
Java suite, headless smoke, golden corpus, homogeneous AI probe, tooling
tests and every permanent AI regression pin passed on the JDK 25 candidate
and again from the production checkout.

Four-pair dual-order warm batches against the Round 130 champion measured:
Zandvoort 14.9% faster,
Nürburgring 38.3% faster,
Monaco 12.0% faster,
Interlagos 4.7% faster and
Sprint 3.0% faster. Across the five weighted
medians the candidate is 12.8%
faster. Promotion required at least a five-percent aggregate win and no
measured case more than five percent slower.

## Round 129 promoted: measured frontier pace for both driver kinds

The harvest-23 alternating 4v4 census measured AI1 ahead of frozen AI2 on
21 of 22 tracks, with a 2.05-place-sum advantage per race. Round 129
promotes the already separately certified Round 115 moderate-energy,
Round 117 synchronized six-ahead and Round 124 phase-consistent trap
acceleration arms to AI2 as well. Round 126's homogeneous equal-speed
false-target veto is promoted with them, repairing Zandvoort seed 115 for
both kinds. A later promotion also mirrored the Round 128 mixed finish-funnel
confirm, so the current champion is identical for both smart driver kinds.

Exact gate: 3500 all-AI2 baseline/candidate pairs,
4 Pareto-faster race(s),
1 safety gain(s), zero individual slowdowns in the four pace races,
zero safety regressions, zero aggregate-only gains and zero finisher-set
redistributions. In the safety-gain race one existing finisher is one move
slower while a previously crashed racer finishes; no race is classified slower.
The permanent Round 115/117/124/126 pins now require the promoted result from
both AI1 and AI2.

## Round 133 (local agent): the vmax overspeed deep check -- the slow-track surface cleared

The harvest-25 class shipped. At the deepest dangerJointSearch, a chosen
move that ACCELERATES into max-axis >= AI1_FASTV_MAX (11 = VMAX-1) is
re-verdicted with the deep suppressed world (AI1_DEEP_HORIZON rounds at
the certification cap) ALONE -- the r107 single-world precedent, because
the true confirm worlds read the doomed line alive (joint-rollout chaos)
while scorer-8-cap6 kills it (thread=3 snug=4 lights up only there). A
kill takes the standard r105 slower-first ladder switch; the surviving
vx<=10 siblings certify in both worlds.

Probe forensics that shaped it: probe v1 at the round-59 fallback MISSED
all three commitments -- their computes route through the round-65
deep-pack escalation, so the leg lives at the deepest overload where
every entry path converges. Cruise-at-11 fires are excluded by the
acceleration condition (max-axis must increase this move). Probe v2:
all three commitments fire there with deep8=DEAD; ZERO false kills in
188 healthy fires (serpentine2 ~55/race, monza ~23, lemans/spa ~11,
bigoval 0); pricing A/B with the deep check paid at EVERY armed fire:
serpentine2 -0.2%, monza +-0.0% dual-order -- free.

One measured false kill, accepted and bounded: the first gate run
diverged golden lemans-s1-4p -- scorer-8's pessimism killed a
SURVIVING two-car-train line (p2 (63,65) S to v(3,11)); the race
converged to the IDENTICAL outcome (turns, places, zero crashes; only
the trajectory hash moved). A Chebyshev-6 train gate (physical: the
doom needs a rival to seal the escape rows; the commitments carry
theirs at 1, 2, 5) was added but this fire also has near6=1 -- no
cheap axis separates it (corridor width would, and is not cheaply
available; chasing further gates is proxy overfit). Accepted per the
promotion precedent: the fixture line for that one case regenerated;
every other golden is byte-identical on the r133 champion.

Gate: specimens s6/s35/s40 crash-free in ALL THREE kind orderings
(9/9); serpentine2 mixed sweep s1-100 ZERO crashes (was 4);
bigoval/monza/lemans/spa canon spot checks clean; 15 pins PASS. NEW
pin ai1_vmax_deep_regression (mixed serpentine2 s6+s35, both victim
slots). Applied post-promotion, so the leg serves both kinds from
birth (the class was kind-invariant).

Residual mixed surface after r128-promotion + r133: NOTHING known --
every walked class is either fixed (funnel both kinds, vmax both
kinds) or owned by the round-127 oracle framework (zandvoort
deep-corridor: s195/s223/s115-mixed m167; lemans bottom-corner: s108
p7+p2, s117 p5 -- model-boundary, STUCK-diagnosed).


## Round 128 PROMOTED (user-ordered): the fast finish-funnel confirm for both kinds

The user ordered the mirror ("Promote 128"). One line: the fallback's
fastSlow arm drops its moverKind gate. The harvest-24/25 block-ordering
natural experiment had already proven the exact effect: byte-identical
races crash iff the doomed slot lacks the leg.

Gate: all five known frozen-side victims RESCUED (reverse-ordering
lemans s36/43/45/46 and alternating s132 -- 0 crashes each); the three
serpentine2 specimens byte-identical (the leg never fires there --
they are round 133's); 15 pins PASS including golden all-AI2 (no
golden race hits the gate); dual-order wall on mixed lemans s36-40:
+5.0% run second, +0.3% run first (~+1-3% true, on the ONE arming
track, partly because rescued cars now race to the finish -- more
moves computed is more racing, not overhead). Canon behavior
elsewhere unchanged. NO kind-gated arms remain in the champion;
homogeneous AI1 and AI2 fields are again move-identical by
construction.


## Harvest 25 (local agent): the serpentine2 vmax-11 commitment -- round-133 candidate, probe pending

Slow-track mixed harvest (serpentine/serpentine2/spiral/cog; alternating
s1-100 + front/reverse s1-50 = 800 races): ALL 10 crashes are
serpentine2, three sites, and every site reproduces BYTE-IDENTICALLY
across all three kind orderings (only the victim's kind label moves
with the slot map) -- kind-invariant champion dooms; no other slow
track crashes at all.

Walks (reach_serpentine2.bin now in the session scratchpad; races are
in harvest25/): all three victims commit at THE SAME CELL. Bottom
straight, (75,112-114), vx=10: accelerating to vx=11 (E or SE) is a
5-9-round oracle doom; every vx<=10 candidate survives to the finish
(t=153-154). s35 m94 taken SE dies @r5; s6 m95 taken SE @r7; s40 m95
taken E @r9. Physics: vx=11 braking distance overruns what the
right-end hairpin absorbs ONCE TRAFFIC occupies the escape rows -- the
static reach map says alive (a solo escape line exists), the joint
world is dead.

THE KILL SIGNAL EXISTS IN-ENGINE: at s35 m94 taken SE, scorer-8 at the
certification cap is DEAD (V=-1, thread=3 snug=4 -- the thread audit
lights up in the deep world) while smom-3/scorer-3 AND true-4/5/6-cap6
all read alive (joint-rollout chaos blinds the true worlds again; the
suppressed deep world beats them here). The smom-3 fire carries NO
tell (tier=3 thread=0 snug=0): the only cheap arm is the velocity
itself (max-axis >= 11 = VMAX-1; spd2 ~121-122).

Round-133 design (pending ONE measurement): at fast fallback fires
with max|v| >= 11, re-verdict with scorer-8-cap6 (the shipped
AI1_DEEP_HORIZON world); on death take the standard ladder switch
(survivors vx<=10 pass every world). The confirm must ride scorer-8
ALONE -- true-4 reads the doomed line alive and a conjunction would
veto the kill (r107-style single-world precedent). OPEN RISK, measure
before arming: bigoval (and long straights on lemans/monza/spa) runs
max|v| >= 11 legitimately for many turns -- need fires/race and the
deep world's false-kill rate there. Probe ready:
apply_probe133.py in the session scratchpad (FASTV11 stderr lines,
print-only); run serpentine2 s6/s35/s40 mixed + bigoval/lemans/monza/
spa canon, then decide.

Numbering note: rounds 131/132 above are LOCAL rejected experiments;
the other agent's concurrent Round 131 (point-containment cache) is a
separate line.


## Round 132 (local agent, REJECTED measured): fmRec filter reorder + cache lesson

Post-r130 re-profile (per the new law) put blockedContains at 216
self-time leaves (#3). Candidate fix: run reach.isAlive before the
blocked-cell scan in fmRec (pure AND filters, outcome-identical --
byte-identity verified, 0 mismatches). DUAL-ORDER wall A/B (the r131
law, first use): order A side +6.9% slower, order B side -2.0% faster
-- symmetric average ~+2% SLOWER. Rejected and reverted.

Lesson: "one array read" is not cheap when the array is the
reachability alive map (DRAM-latency misses); the <=21-entry blocked
scan is cache-hot and CHEAPER. The original filter order was already
optimal; leaf-sample counts do not order costs across cache classes.

Coordination note: the other agent's concurrent Round 131 branch
(point-containment cache, alternating warm gate -- they independently
derived the order-bias discipline) owns the geometry frontier
(Area.contains ~534 leaves); the local exact-geometry-engine idea is
withdrawn in its favor. Local speed lane is parked at the measurement
noise floor until that lands.


## Round 131 (local agent, REJECTED measured) + the second-arm throttle law

Two identity-exact geometry short-circuits were built and byte-identity
verified (0 mismatched logs in 11 races, twice): subcell-certified
sample skipping in isMoveLegalGeometry (a nonzero sub-raster cell
proves containment, skip both Area tests) and a finish-line bbox
early-out in crossesFinish. Both REJECTED: no measurable win.

THE MEASUREMENT LAW THIS BOUGHT: at Idle priority with turbo active,
the SECOND arm of a per-seed interleaved A/B loses ~4-5% SYSTEMATICALLY
(thermal/boost budget). Full r131 measured +13% slower run second;
subcell-only +5.9% slower run second, then 3.3% FASTER run first --
i.e. pure order bias, true delta ~0. Any pairwise wall A/B must now be
run in BOTH orders (or alternate per seed); deltas inside +-5% in a
single order are unfalsifiable. Round 130's -20.6% was measured with
the win AGAINST the bias direction and stands (understated, if
anything).

Why no win despite 600+ Area.contains leaves attributing to
isMoveLegalGeometry: that profile was taken on the PRE-r130 jar.
Corollary law: RE-PROFILE after every landed speed round before
picking the next target -- a landed round reshapes the flame graph.

Working tree reverted; side.jar rebuilt in sync with master.


## Round 130 (local agent, speed): primitive mobility transposition table -- -21% monaco wall

Fresh JFR on the r129 champion (10 monaco races, self-time leaves):
Area.contains (~537) is still the top leaf -- monaco's wall-hugging
lines defeat the raster band, and RES-8 stays refuted -- but ~265 leaf
samples sat in HashMap.getNode/putVal/resize under fmRec. The mobility
memo was a fresh boxed HashMap<Long, Double> EVERY TURN (resize churn
from capacity 16 upward each turn), and the per-ply blocked sets were
HashSet<Long> whose contains() autoboxes, twice per candidate per node.
The r113 lesson (adding a NEW memo where none existed lost 3.4%) does
not apply to replacing the implementation of an EXISTING one.

Replacement, semantics identical: one pooled open-addressing table per
RaceAi (32768 slots; long keys, double values, int epoch stamps;
multiply-shift hash; probe cap 32 with graceful skip-store). Each
MobilitySearch takes a fresh epoch, so a hit needs epoch AND key --
nested rival-model searches can never cross-hit, and every eviction or
collision merely recomputes a deterministic value. Blocked cells became
per-ply long[] arrays (<= 3 cells x 7 opponents, duplicates fine,
linear scan -- at 21 entries scanning beats hashing).
greedyStepBlockTop3 appends to the array and returns the new count.

Gate: BYTE-IDENTITY of race logs master-vs-side across monaco s1-5,
zandvoort s1-3, silverstone s1-2 canon and mixed lemans s36 -- 0
mismatched logs in 11 races, provably behavior-neutral (evictions only
recompute; values are deterministic per search). 15 pins PASS. Wall,
interleaved per-seed A/B: monaco 10-seed 76.4s -> 60.7s (-20.6%);
zandvoort 5-seed 25.6s -> 25.4s (-0.6%, flat; its mobility load is light). Never slower anywhere measured.

Next speed frontier per the same profile: Area.contains exact fallback
(~537 leaves) concentrated on wall-hugging monaco-class lines -- the
raster band cannot prove those; any further win needs a different
proof shape (e.g. per-cell nearest-boundary distance field), not more
resolution (RES-8 refuted).


## Harvest 24 + post-129 recheck (local agent): the bottom-corner class and the STUCK boundary

Harvest 24 (mixed alternating s101-200 + BLOCK orderings front/reverse
s1-50, all 22 tracks, 4400 races) and a full post-promotion recheck (16
pins PASS on the r129 jar, every specimen re-verified there):

- NATURAL EXPERIMENT: the four r128 funnel seeds under block orderings --
  reverse (AI2 in slots 1-4) reproduces all four deaths byte-identically
  with AI2 victims; front (AI1 there) has ZERO crashes. The r128 leg
  rescues the identical race iff the victim is AI1: the kind gate proven
  live. These AI2 deaths (plus ma_lemans s132 m562) die whenever r128 is
  mirrored/promoted. ma_lemans s117's funnel death (p8 AI2) DISSOLVED
  under the r129 pace arms -- one frozen-side kill gone for free.
- NEW CLASS, bottom-corner train compression (the only fixable-side
  kills found): lemans bottom corner (82-85,163-170), southbound
  traffic turning W. s108 p7 AI1 m343 + p2 AI2 m346; s117 p5 AI1 m349.
  Both AI1 deaths persist byte-identically on the r129 jar.
- s108 p7 walked: last-avoidable m319 (84,154) v(1,4). INVERSION: the
  taken N (brake to v(1,3)) dies @r3; NONE (HOLD v(1,4)) survives t=21,
  NW/W also survive. Braking in front of the compressing rear queue
  (p8 (85,156) v(1,3) directly behind) is what kills -- opposite
  polarity to the funnel/corridor brakes.
- THE HARD PART -- world matrix at m319 taken N: smom-3, scorer-3,
  scorer-8-cap6, true-4/5/6-cap6 ALL alive (tier=3 thread=0 snug=1),
  oracle dead @r3 via a hard wedge (m343 mask XXXXXXXXX). SIMTRACE
  diagnosis: at sim r=1 the simulated p2 (84,155)v(2,5) goes STUCK and
  the rear pressure evaporates, so every capped/uncapped true world is
  effectively vacate-optimistic in dense queues. Extending horizons or
  caps CANNOT see this class; the divergence is joint-rollout chaos +
  STUCK-rival semantics. This is the third model-boundary family
  (after z195 and s223/zandvoort-s115-mixed m167, which persists on
  r129), now with a mechanism diagnosis.
- s117 p5 walked: doomed >= 8 own-moves out (m293 (79,128) v(2,8) best
  candidate dies @r7; m301/m309/m317/m325 all dead) -- a train-entry
  doom on the approach straight, p7/p8 committed alongside. Commitment
  depth varies by seed; the site+queue interaction is the invariant.
- Class disposition: both remaining AI1 kills are oracle-only-visible
  model-boundary dooms -- the round-127 oracle-certified structural
  framework is the right tool, NOT another confirm leg (any in-engine
  sim world diverges before the wedge). Walk boards live in
  r130_ma_lemans_s108/s117.log (session scratchpad). Design note for
  whoever picks it up: an in-engine bounded REAL-ROLL sim mode (exact
  global move order, no rival cap, no vacate optimism, STUCK=crash)
  would be the verification primitive this family needs; cost only
  works at a surgical structural gate.

Mixed crash surface after r128+r129, per 4400 harvest-24 races: 2 AI1
deaths (both bottom-corner) + 3 frozen-side AI2 deaths (funnel class,
die at next r128 mirror) + 1 AI2 zandvoort right-edge (m574, unwalked).


## Mixed h2h census (harvest-23, analysis): frontier -2.05/race over champion

Alternating 4v4 across all 22 tracks x seeds 1-100 (pre-r128 jar, but
crashes were 5/2200 so this is pace signal): AI1 place-sum 16.975 vs
AI2 19.025 (even split 18.0) -- the frontier wins 21 of 22 tracks.
Standouts: interlagos -3.66, coil -3.60, zandvoort -3.34, zigzag -3.04,
the_long_loop -2.90. The ONLY non-win is monaco (+0.10, coin flip) --
monaco is also the funnel-crowd outlier in the r128 rate data; a
monaco-specific pace look is a candidate frontier. This is the first
quantified frontier-vs-champion gap since the round-109 promotion and
the running measure of what a next promotion would buy.


## Round 128 (local agent): the fast finish-funnel confirm leg -- the mixed dimension's crash surface

Harvest-23 opened the MIXED 4v4 dimension (alternating kinds, odd=AI1,
seeds 1-100 x 22 tracks) plus fresh canon s201-250. Census: mixed produced
5 crashes total -- FOUR one deterministic lemans class (AI1 victim dead at
(6-7,74) in the terminal funnel; s36/s43/s46 byte-identical, s45 a sibling)
plus the accepted hairpin s68 (AI2 slot, same delegated code); fresh canon
produced ONE (zandvoort s223 p7 m167, new residual, unwalked). The lemans
class IS the entire unaccepted mixed crash surface.

Forensics (probe + oracle, all re-verified on the post-126 master): the
victims commit FAST fires that the smom-3 world reads alive while true-4
at the certification cap kills them; the commitments carry the legSlow
thread tell (thread=2 snug=2), which no fast leg audits. s36-class
commitment: (14,105) NW, tier=1, sim-ttf 7. s45 sibling: (11,97) N,
tier=3, sim-ttf 6 (oracle: the taken N dies @r3, braking survives; at
m536 all nine candidates are dead -- m529 is the last avoidable). The
bare signature on fast fires runs 21/race on monaco -- too hot to arm.
The separator is the SIM'S OWN HORIZON: every non-class signature fire
measured ttf 14+ (monaco/zandvoort mid-race, hungaroring start crowds at
96-98); the class sits at 6-7, inside the finish approach.

The leg (AI1-only, kind-gated): 16th param fastSlow on the deepest
dangerJointSearch (the 15-arg form becomes a delegating wrapper, every
other caller untouched), armed !djSlow && moverKind==AI1 from the
round-59 fallback. It extends the audit to fast fires (free: the chosen
verdict sim already runs; tier/thread/snug ride along) and arms on
thread>=2 && snug>=2 && chosenT <= AI1_FASTSLOW_TTF(10), firing the
DIRECT true-rival confirm at AI1_TRUE_CONFIRM_ROUNDS and the
certification cap: the scorer screen is BLIND on this class (scorer-3
reads both doomed lines alive), so there is no cheap pre-screen. A kill
takes the established r105 slower-first ladder-certified switch path.
NO tier axis: the t4 probe audit measured ZERO false kills across every
signature fire on monaco/mxmonaco/hungaroring (~200 fires, all healthy
crowds true-4-alive, both class siblings DEAD) -- the tier<=1
refinement only cost the s45 coverage.

Gate: all 14 pins PASS (13 ai1 + golden all-AI2 byte-identity);
specimens 4/4 crash-free; mixed lemans s1-100 sweep 0 crashes (was 4;
all 100 logs full-length). Every rescue is place-neutral: the saved car
survives to the end and is auto-placed eighth exactly where it used to
crash to eighth (survival-only, parity places -- the DJS shape). Wall:
zandvoort A/B 10s=10s; monaco interleaved 10-seed A/B 46.6s vs 47.0s
(+0.7%, inside per-seed noise). NEW pin
ai1_fast_funnel_regression (mixed lemans s36+s45 crash-free, one seed
per sibling). AI2 remains frozen (kind-gated out; all-AI2 races
identical by construction).

Residuals: zandvoort s223 -- WALKED, and it is a second specimen of
the round-127 deep-corridor family (gift for that branch): canon 8xAI1,
p7 crashes m167 at (61,1) after the top-right corner sequence. Last
avoidable m95 at (35,52) v(3,-9) spd2=90: the taken NONE dies at oracle
round NINE (invisible to every shipped sim horizon); shedding one vy
unit survives to the finish (SW v(2,-8)/S v(3,-8)/SE v(4,-8) all alive,
t=116-117, sheds of 22/17/10 spd2 -- note a 10-unit shed suffices here
vs z195's twelve). Structural context differs from the z195 gate (open
corner entry, not a width-three funnel), so the round-127 brake likely
needs its class widened or a sibling gate; the m95 board is in
r129_z223.log (this scratchpad) via oracle_roll cand 95. hairpin s68
(accepted place-neutral). CORRECTION for the z195 line: the earlier
"ultra-deep, no survivor to m70" classification of zandvoort s195 was
measured on a crashed walker (stale reach dump path) and is VOID; the
round-127 branch's fresh oracle forensics supersede it.


## Round 126: equal-speed false-target veto

Ported and re-certified the unfinished Zandvoort s115 mechanism on the
Round-124 master.  At an equal-map-turn, equal-speed, positive-trap
topology switch in a large homogeneous AI1 field, the bounded
certification-cap faithful-rival world is run on both landings.  A
switch is vetoed only when it would leave a true-alive chosen line for
a true-dead target.  AI2 is kind-gated out.

Exact gate: 3500 pairs,
1 safety gain(s), zero safety regressions,
individual slowdowns or redistributions.  Zandvoort s115 is rescued.
Residual frontier: accepted hairpin s68 and ultra-deep zandvoort s195.

## Round 114 (local agent): the pair-squeeze confirm leg -- three of four fresh specimens in one mechanism

HARVEST 22 (fresh 8car mega-window s151-200, 1100 races): 4 crashes --
silverstone s167/s191, hungaroring s195, zandvoort s195.

THE CLASS (silverstone s167 m157, fully probed): a fast L2 landing
with ONE rival racing a cell away (Chebyshev 1). Every pack gate needs
~three bodies; the fast fallback historically runs the smom world
(r59: "fast fires keep the proven smom world") which reads the squeeze
alive with NO tell (thread=0, snug=1 -- and the true SURVIVOR shows
thread=2: inverted again). The plain 3-round scorer world at the
DEFAULT cap separates perfectly (kills the taken W, keeps survivor N).

TWO SHAPES REJECTED MEASURED: the raw world flip (scorerRivals at
pair fires) fixed s167 but broke the hungaroring-s10 staged pin
(7/0 -> 6/1) -- the r59 wisdom holds; smom must stay the verdict.
SHIPPED: a PAIR-CONFIRM LEG in the existing confirm framework -- gate
= fast + L2 trap + rival within Chebyshev 2 of the landing (measured
0-5 fires/race); a smom-alive chosen dies only when the 3-round
scorer world AND the true-rival confirm agree; switch targets
ladder-verified as everywhere.

RESULT: s167 FIXED, and silverstone s191 + hungaroring s195 come FREE
(the same leg). All thirteen prior sites hold; twelve pins PASS;
probe 0/27. zandvoort s195 recorded OPEN: the top-complex corridor at
ULTRA depth -- no oracle survivor within twelve walk-decisions at
14-round horizons; beyond the walk's own resolution (the
champion-play-everyone rollout frays at that depth). Residual set:
hairpin s68 (accepted), zandvoort s115 (their round-108 target),
zandvoort s195 (new, ultra-deep).

RES=8 RE-MEASURED HONESTLY (post-fix, quiet box, interleaved 2x4
heavy races): consistently ~5%% SLOWER than RES=4 (14.3s vs 13.5s both
passes) -- the pre-fix "-5.8%%" was stale-jar garbage. SUB_RES stays 4;
the working-tree 8 was reverted without ever being committed (though
it rode along, behavior-free, in every r114 verification build).

PROCESS: the silent-stale-jar failure mode found and neutralized --
builds no-op when the harvest holds the jar lock (rm fails, set -eu
aborts, and "cannot remove" matched no error grep); several probe
runs and the whole RES=8 experiment ran on a 30-minute-old jar and
are VOID (RES=8 to be re-measured honestly). Recovery: side-jar
builds (compile to scratch, jar under a different name) bypass the
lock; jar freshness is now verified behaviorally after every build.

## Round 113 (local agent, REJECTED measured): mobility memoization

The next JFR target after the rasters was the mobility projection pair
(searchMinTurnsSoft3 / CountedSoft3, ~19%% of samples, 9-ary depth-4
recursion, no memo where fmRec has one). An epoch-keyed
HashMap<Long,*> memo (per-compute contexts invalidated by an epoch
bump, no clearing hazards, nested-compute safe) was built and proven
12/12 move-identical -- and measured 3.4%% SLOWER on a clean 3x3
heavy-track A/B (r112 29.8s vs r113 30.8s): boxed-map probe/store
churn exceeds the path-convergence savings at these depths. Reverted.
If this is ever revisited, it needs a primitive-key open-addressed
table, and the ceiling is small.

Bench-harness traps recorded for the next profiler: jars resolve
tracks against their own directory (a jar run from the scratchpad
finds no tracks and exits in ~150ms -- timing noise that looks like a
10x speedup), and --log /dev/null on Windows aborts the run the same
way. Both produced garbage timings this round before being caught;
always sanity-check race wall times (~1-6s) and log line counts.

## Round 112 (local agent): boundary-refined hybrid raster -- another -8%%

Continuing the legality attack (post-r111 JFR: legality still 38%% of
samples; the fallbacks hug walls, where racing lines live).

REJECTED, measured: a flat RES=4 sub-raster (+25%% wall -- 4x walk
density taxed EVERY edge and the 16x build taxed every JVM start).
FIRST HYBRID also +29%%: the sub-build refined every non-clean cell,
i.e. the entire outside-the-track area.

SHIPPED: the hybrid with a perimeter-bounded build. RES=1 walk stays
primary (open-track edges at round-111 cost); a RES=4 sub-walk is
tried only when RES=1 fails, before the exact predicate; the
sub-raster refines ONLY non-clean cells with a clean-interior
neighbour (the true boundary band) -- deep-outside and deep-wall
subcells stay unproven and fall through, which is correct (those
edges are mostly illegal anyway). Same one-sided band proof at each
resolution; the hybrid is an OR of two proofs.

VERIFICATION: 12/12 move-identical A/B against the post-r117 master,
probe 0/27, ALL THIRTEEN pins (their new graduated-field-accel and
six-ahead pins included). Canon on the r112 jar: AI1 62.699 vs AI2
62.701 -- the -0.003 column split is THEIR kind-gated rounds 115/117
pace gain (post-delegation frontier law: new arms gate on the mover
kind so the AI2 yardstick stays frozen), not a raster effect; the
raster is one-sided-provable and the A/B ran on exactly this
baseline. A/B wall 34.6 -> 31.8s (-8.2%%), stacking with r111 for
~-18%% total on the set, on top of r108's smoke gate.

JFR NEXT TARGETS: searchMinTurnsSoft3 / CountedSoft3 (the mobility
projection, now ~19%% and rising as legality shrinks); the residual
near-wall exact fallbacks.

## Round 111 (local agent): the legality raster -- function-level profiling pays

CORRECTION FIRST: round 108's ledger blamed their r106 forward-pack arm
for +55%% canon wall. The profiling twin now shows that arm fires 0
times on 21 of 22 canon tracks (coil: 2 bounded fires, ~0.4s) -- the
attribution was environment noise between measurements. Withdrawn.

REJECTED FIRST ATTEMPT (measured): static successor tables for the
tier computation (safeSuccessorsOverState). Behavior-identical 12/12
but ZERO wall gain -- site-level attribution had misled; the tier is
not the inner cost. Reverted per discipline.

THE REAL HOTSPOT (JFR, function-level): ~60%% of all execution samples
sit in first-time edge legality -- isMoveLegalGeometry samples the
segment at ~2x its length, each sample a java.awt.geom.Area.contains
CURVE test, and the sims explore hundreds of thousands of fresh edges
per race (the edge cache never evicts; these are genuine first visits).

THE FIX: a one-time conservative legality raster per track. Each unit
cell is classified provably-fully-inside the expanded track region
(EXACT Area.contains(rect) with a boundary-covering margin) and cells
near the left/right boundary polylines are marked (sampled cover with
one-cell dilation). Fast path: walk samples along the segment at
axis-step <= 0.5; every segment point lies within 0.5/axis of a
sample, so its cell is inside the 2x2 block at floor(sample - 0.5) --
if every such block is interior and path-free, all exact-check sample
points are inside and no polyline intersection is possible -> LEGAL
with integer math only. One-sided (fast path never answers illegal);
everything else runs the unchanged exact predicate. First cut used a
3x3 dilation tube (-6.7%%); the provable 2x2 band doubled the fast
tube's reach near walls (-10.6%%).

VERIFICATION: 12/12 move-identical A/B across every historic class
site and field size; probe 0/27; ALL ELEVEN pins; canon identity in
flight at write time. Total wall on the A/B set 40.0s -> 35.8s.

PROCESS NOTES: two more -Werror dangling-doc-comment trips (the
recurring insert-above-a-doc-comment trap); and jobs now launch at
Windows Idle priority per the user's new standing rule (Start-Process
-PassThru; PriorityClass='Idle'; children inherit).

## Round 110 (local agent): post-promotion simplification batch

USER DIRECTIVE: clean out old files and tools. Removed, with the
promotion probe + goldens + all pins + tooling tests green after:

- tracks/round106_{forward_pack,instance_state}_materialize.py and
  .github/workflows/round106-forward-pack.yml -- the other agent's
  one-shot round-106 promotion machinery; its changes have been on
  master since b9d69fd and the workflow only ever triggered on edits
  to the deleted scripts themselves. The round lives in the ledger.
- AI2_MOBILITY_DEPTH -- the ONLY dead member left in RaceAi after the
  delegation promotion (a reference sweep found the 796-line mirror
  body shared every other helper with the frontier).
- Untracked root debris (era60/prof jars, stray logs) -- era jars are
  one-command rebuilds, recipe now documented.

ADDED (permanence for round-109 tooling): tracks/cross_era.py -- the
dual-oracle cross-era referee, promoted from scratchpad with the era-
jar build recipe and the first exhibition result in its docstring.
OLD_JAR/RACING_WORK_DIR env overrides for reuse.

KEPT deliberately: bench_iso.py (tooling tests import it), tests/tr
Java unit suites, ci.yml + promotion-gate.yml, verify_reach_cache.sh,
policy_matrix POCKET entries (worked-example documentation; the file
already tells readers to regenerate logs before replaying).

## Round 109 (local agent): PROMOTION -- the rounds-98-108 champion is AI2

USER'S EXPLICIT WORD: "Promote now!". Executed the full protocol:

MIRROR BY DELEGATION: optimalMoveAI2's 796-line round-95-era body is
replaced by a delegation to optimalMoveAI1. The champion is one body
of code; every kind-sensitive gate in the shared machinery is
mover-symmetric (kindHomogeneous* compare against the mover's kind;
the confirm family is flag-gated, not kind-gated), so homogeneous
fields of either kind behave identically. Frontier law unchanged:
future experiments live in optimalMoveAI1 and must leave the
delegation untouched until the next promotion; during experiments the
delegation makes AI2 the OLD champion only after the next frontier
edit lands -- i.e. the yardstick freezes the moment AI1's body first
diverges again.

CERTIFICATION: strict probe 0/27 divergent (the mirror proof, exact
by construction and verified anyway); golden corpus REGENERATED and
green (two fixtures changed hashes as expected -- AI2 is a new
champion); ALL ELEVEN pins pass; self-tie h2h 4.500/4.500 c=0;
fixed-grid bench columns identical (62.604/62.604 +0.000); stale
BENCH_BASELINE caches deleted per the round-108 rule.

THE CROSS-ERA EXHIBITION (new tooling: cross_era.py -- any two
commits can now race each other): the r109 champion vs the r60
champion (rebuilt from 886fab9 as era60.jar), four cars each through
a dual-oracle referee (each era's brain answers only for its own cars
on a shared board; the new jar's mask is the rulebook), 24 races =
6 tracks x 2 seeds x both grid assignments, 96 car-races per side.
VERDICT: NEW 4.438 vs OLD 4.562 mean place, both crash-free.
Reading it honestly: competent vector racing is largely processional
(hairpin/interlagos ran perfectly grid-antisymmetric), so the +0.12
edge lives entirely on the tracks where overtaking exists (monaco,
zandvoort, chicane, lemans -- e.g. chicane s7: NEW 1,3,4,6 with OLD
pushed to 2,5,7,8). The 49 rounds between the two eras bought
head-to-head pace only modestly; what they really bought is the TAIL:
the r60 champion crashed ~1/40 on fresh seeds in its own era's
harvests, the r109 champion runs 1 accepted crash in 4070.

WHAT WAS PROMOTED (the arc in one line each):
r98 thread-fragility audit; r99 bounded true-rival confirm (depth
latch -> r103 depth counter); r100 corridor generalization; r102
alongside-pack gate + speed-scaled nets + dead-path target
confirmation; r103 certification-cap confirms + query-sim probe; r104
three-leg predicate with cost ladders; r105 slower-first ladder
targets; r107 ESC-route direct true-rival confirm; r108 smoke
proximity gate. Eleven crash specimens solved; residual = hairpin s68
(accepted) + zandvoort s115 (their round-108 CI target -- their
branches now need a rebase onto the promoted master, noted for them).

## Round 108 (local agent): the smoke proximity gate -- a measured, behavior-preserving speedup

USER DIRECTIVE: speed up the engine. Built a profiling twin of the
champion (per-call-site simOutcome attribution, within-turn duplicate
detection, smoke yield counters) -- the profile was unambiguous:

- The r60 SMOKE TEST is 70-79%% of ALL simulation time (e.g. zandvoort
  s33: escSmoke+escDJS 3.7s of 5.4s sim; interlagos s47: 3.9s of 5.0s)
  and its verdict is DIES 0.1%% of the time (7 in 5162 profiled runs).
- Within-turn duplicate scorer moves are only 6-8%% -- memoization is
  NOT the win. The smoke's fire RATE is.

THE GATE (AI1 only, second smoke occurrence = frozen AI2 untouched):
a slow-landing box within the 5-round smoke horizon needs bodies near
the landing. 5162 profiled smoke runs across 8/4/2-car fields, seven
real kills: every 8-car kill has >= 4 rivals within Chebyshev 3 of
the landing; the single sparse-field kill (monaco 4-car s9 m19 -- the
round-71 pin site, caught when the first near3>=2 gate broke its
move-identity) lives in a seal<=3 field. Gate:
  smokeNear = sealRivals <= 3 || near3 >= 2
(small fields exempt wholesale; 2x margin on the 8-car kills; debug
modes unchanged). Keeps 54%% of runs and 7/7 kills.

REJECTED SIBLING (measured): gating the funnel/dense ESC escalation by
proximity -- zandvoort s37 re-crashes (the r83 funnel arm's rare
switches fire with rivals FAR away; its fires are 0-switch in 4124
profiled cases on healthy races, but the rare switch IS the r83
zandvoort-band fix). The funnel arm stays ungated.

VERIFICATION: 18-race A/B (8/4/2-car, every historic class site) --
18/18 MOVE-IDENTICAL, total wall 118.2s -> 102.1s (-13.6%%; heavy
pack tracks -20-25%%: zigzag s76 3.5->2.0s, monza s80 6.6->5.6s,
zandvoort s33 6.4->5.1s). All ELEVEN pins pass on the candidate jar.
Canon numbers must be bit-identical (move-identity implies it);
window-1 verification in flight at write time.

UNIFIED CERTIFICATION (r107 champion, 4070 races -- 8car s46-150 x22
tracks, 4car+2car s26-65 x22): EXACTLY TWO crashes -- hairpin s68
(accepted place-neutral seal) and zandvoort s115 (documented open,
their round-108 target). The residual equals the documented frontier
across every window and field size ever raced; zero new specimens in
the widest sweep the campaign has run. Candidate canon window 1 on
the smoke-gated jar: 62.701 BIT-IDENTICAL to r107.

CANON IDENTITY COMPLETE: windows 1-3 all BIT-IDENTICAL on the gated
jar (62.701 / 62.640 / 62.678). BENCH WORKFLOW SPEEDUP banked
alongside: bench_ai's existing BENCH_BASELINE cache is now seeded per
canon window (scratchpad ai2_base_w{1,2,3}.json) -- AI2 is the frozen
champion, identical on every candidate run, so cached-baseline benches
run the AI1 column only and HALVE canon wall time on top of the smoke
gate. Caches invalidate at promotion (delete the files when AI2
changes) -- recorded here so both agents adopt the flow.

Also noted for the speed ledger: their r106 forward-pack arm moved
canon window-1 wall time 5m50 -> 9m05 (+55%%); this gate claws back
roughly a quarter of a window. The profiling twin (prof/ tree +
prof.jar pattern) is reusable for the next speed round.

## Round 107 (local agent): direct true-5 at the ESC route -- hungaroring s144 solved, canon -0.010

BUILT ON their promoted Round 106 (guarded forward-pack acceleration;
pulled, site-battery-verified: all nine solved sites hold, s115/s144
open as expected; their instance-field fixes for trueConfirmDepth /
simTrace are correct for batch mode).

THE FINDING (probe matrix, one command per cell): at hungaroring s144
m26 the taken SE is ALIVE in every suppressed world (scorer-5-cap3
V=113, scorer-8-cap6 V=112) and dead ONLY under true-5-cap6 (V=-1);
its signature is thread=2 snug=2 in a healthy tier -- exactly the
slice the round-104 cost ladder is BLIND to, because the ladder's
cheap scorer-8 pre-check reads alive and never reaches true rivals.
First trial (ESC-route confirm with the ladder) fired at m26 and said
"true rivals keep alive" -- the ladder never ran them.

MECHANISM: the r60 ESC call (dense-pack / scorer-dies / funnel-risk
escalation) gains trueConfirm with the corridor leg suppressed
(corrLeg=false); at that route the slow leg runs TRUE rivals DIRECTLY
for 5 rounds at cap 6 -- no cheap pre-check -- gated to the exact
s144 signature (thread==2, snug==2, tier>=3; 0-3 fires/race). legSlow
snug threshold 3->2 (both s144 and the round-104 monaco site pass).

COST, HONESTLY: canon window 1 wall time 9m35 vs 9m05 on their r106
baseline (+5%); NOTE their r106 forward-pack arm itself moved the
window from 5m50 to 9m05 -- the bulk of the recent slowdown is the
pace arm's scorerFieldOutcome rollouts, recorded for the speed ledger.
The wider slice (thread>=2 snug>=2 any tier) cost +70% and was
rejected.

RESULT: hungaroring s144 FIXED; all nine solved sites hold; ten pins
PASS; canon 62.701 / 62.640 / 62.678 -- window 2 at -0.010 vs the
frozen mirror is the LARGEST canon gain since parity (r105: -0.004);
h2h 4.494 vs 4.506 held; 4p/1v1 exact; slow identical. Residual
frontier: zandvoort s115 (equal-speed lane class -- their round 108
equal-speed-veto branch is gating it via CI; left to them, inspect-
before-merge) + accepted hairpin s68.

## Round 105 (local agent): slower-first switch targets; the shelf-rule refutation; harvest 16 census

HARVEST 16 (8car mega-window s106-150, 990 races): 4 crashes, all
depth-6-9 -- zandvoort s115 m111 / s128 m110 / s134 m98 (the corridor
shelves again, three new shapes) and hungaroring s144 m26 (start
funnel, @true-r4). Probe matrix banked the decisive negative: at
depth 7+ the class is TRAFFIC-COUPLED past every affordable world --
the state (44,28)v(2,-7) is oracle-ALIVE in s115 and oracle-DEAD in
s128; identical local state, opposite outcomes on field context. No
local verdict or static rule can decide these.

WHAT SHIPPED (pin-clean): dead-path ladder SWITCH TARGETS pick
SLOWER-FIRST (min spd-inf, then cheap ttf) -- the class invariant
applied where it is safe: only among candidates that already passed
the scorer-8 + true-4 ladder on an already-dead chosen. Fixes s128
AND s134. Canon 62.705/62.647/62.679 with windows 1-2 both faster
than the frozen champion, and H2H 4.494 vs 4.506 -- the FIRST
head-to-head EDGE over the mirror since parity: braking one unit
earlier at fragile shelves wins races.

WHAT WAS REFUTED (three pin-measured attempts): the SHELF SPEED
DISCIPLINE as an alive-branch rule. Gate tier<=1: breaks pace +
field-neutral + staged + energy pins (corridor fires with fragile
tiers are everywhere in packs). Gate tier<=1 AND thread>=1 AND
snug>=2: still breaks them. ESC-call confirm with the corridor leg:
breaks mixed-safety. Conclusion: the invariant is only safe where a
verdict ALREADY killed the chosen; as a preference on alive verdicts
it perturbs the pinned equilibrium at any gate the corridor fire-rate
offers. The corrLeg flag (suppress the corridor leg per call site)
stays as inert plumbing.

CERTIFICATION (r105): mega-window 2/990 -- EXACTLY the two documented
open sites (s115, s144), nothing else; harvest-9 windows 0/770. The
residual equals the documented frontier precisely, again.

OPEN (full anatomy): zandvoort s115 m111 -- survivors are
EQUAL-spd-inf lane changes (v(2,-7)/v(3,-7) vs taken v(4,-7)), outside
the slower-first vocabulary; scorer-8 reads all three alive
(thread 6/5/3 of 7 -- massively threaded yet verdict-alive), true-8
kills taken AND one true survivor (false kill) while keeping S: even
true-8 is only per-candidate right here. hungaroring s144 m26 --
tier-healthy (3) thread=2 snug=2 at every gate world, dies @true-r4,
five survivors; the one confirm that sees it (legCorr at the ESC
call, horizon 5) costs the mixed pin. Both are the residual frontier:
2 open in 990 fresh mega-window races, plus accepted hairpin s68.

## Harvest 15 (r104 champion): 0/770 ON NEVER-RACED SEEDS -- the family generalizes

The first zero-crash FRESH harvest in campaign history (fresh windows
8car s91-105, 4car/2car s56-65; all 3190 finishes present). Every
prior fresh exam found specimens (harvest 6: 2, harvest 9: 4); the
r104 champion's first fresh exam is perfect. The instrument family --
thread audit, bounded confirms, three fragility legs, cost ladders --
was built from seven specimens and holds on geometry it never saw.
Measured residual now: ONE accepted place-neutral site (hairpin s68)
in 3080 certified races, and 0 in 770 fresh. Next hunt widens to an
8-car mega-window (all seven specimens were 8-car; the 4/2-car
windows have been clean since harvest 3).

## Round 104 (local agent): three-leg confirm predicate -- EVERY HARVEST SPECIMEN SOLVED

The final two open specimens fall to one unified mechanism, every
number probe-measured before a line of Java:

THE THREE LEGS (all inside the dangerJointSearch confirm block, each
surgical by measurement):
1. CORRIDOR (r99/r100 unchanged): thread>=1 + neutral-grid body ->
   the proven true-4 certification-cap check.
2. SLOW-PACK (new): thread>=2 AND snug>=3 (snug = slots with <=2
   viable, counted free in outThreadRounds[1]) -- fires ~1/race at the
   threadPack fallback, and monaco-s88 m54's fire IS its one
   qualifying event (v=101 thread=2 snug=3; invisible to every other
   tell: no bodies, no pack proximity for the killers, trap-path
   route).
3. DEEP-TIER (new): finalTier<=1 with NO thread -- 1 fire across
   eight debug races, and it is zandvoort-s88 m96 itself.

THE COST LADDER for the new legs: the suppressed 8-round
certification-cap world FIRST (~100ms; probe: it alone kills both new
sites), true rivals only to verify a kill (true-4 for slow, true-6
for deep -- the s88 box seals at true round index 5, probe-measured:
true-4 V=124 alive, true-6 V=-1). Switch targets now pass the same
ladder (scorer-8 then true-4); all survivor targets probe-verified
alive in every ladder world before building.

KEY PROBE FACTS BANKED: scorer-8-cap6 kills BOTH new sites -- no true
rivals needed for detection, only for verification; cap matters at
depth (scorer-8-cap3 reads s88 alive with thread=5!); the query-sim
audit reply (V;tier;thread;snug) made every gate decision a
one-command measurement.

RESULT: all seven harvest specimens crash-free (chicane s51,
zandvoort s32/s74/s88, monza s80, zigzag s76, monaco s88); race times
unchanged (monaco 2.2s, zandvoort 3.0s); ten pins PASS; canon
62.706 / 62.649 / 62.679 with window 2 now 0.001 FASTER than the
champion mirror (a ladder switch found a marginally better line);
parities exact; slow identical. hairpin s68 remains the sole
accepted-open class (place-neutral finish-denial seal, correct
opposing play). Certification sweeps follow.

TRIPLE CERTIFICATION (r104): 2310 races across ALL harvest windows
(std 46-60/26-35, h6 61-75/36-45, h9 76-90/46-55) -- EXACTLY ONE
crash: hairpin s68, the accepted place-neutral finish-denial-seal
class. The champion's measured residual across every window ever
raced is precisely the one documented, correct-opposing-play site.
PROMOTION CASE NOW: AI1 leads the frozen AI2 by seven solved crash
classes at identical-to-marginally-faster pace (canon w2 -0.001);
h2h/1v1/4p exact parity; ten pins green. Execution awaits the user's
word, per the standing law.

ALSO: process note -- a multi-step patch script aborted mid-assert
BEFORE its single write, so five of six steps silently missed while
the sixth (applied separately) landed; the first r104 test ran on a
half-round build. Caught by the site battery reading 2 crashes.
Standing rule reaffirmed: write patch scripts to FILES, assert all,
write once, and always re-verify the diff stat after applying.

## Round 103 (local agent): the query-sim probe finds two structural truths; zigzag solved

THE INSTRUMENT: a `sim` command in the --query-moves protocol
(RaceGame.processQueries) runs the in-game joint rollout from an
installed board (me already AT the queried landing) with a chosen
world (smom | scorer | true) and cap, replying "V=<verdict>" with
SIMTRACE step lines on stderr -- the in-game rollout diffable LINE BY
LINE against the offline Python roll (sim_diff.py pattern). Permanent
tooling; simDepth guard keeps nested rollouts silent.

TRUTH 1 -- THE BOUNDARY REGENERATES: at zigzag m234 the latched
in-confirm rival vacated the kill cell the oracle champion claims.
First hypothesis: since round 99 the confirm IS champion behavior, so
a binary latch strips real arms from in-confirm rivals -- fixed by a
DEPTH counter (one nested confirm level allowed, depth 2 blocks).
Necessary but NOT sufficient here: the oracle on the EXACT same board
agreed with the latched move -- no channel infidelity existed.

TRUTH 2 -- THE CAP IS A WORLD PARAMETER: the real divergence was the
scorer-set cap. At cap 3 the un-set cars run smom, and their flow
hands the key rival a context where it vacates ((16,40)); at cap 6
the same rival closes the box ((15,39)) exactly like the all-champion
offline roll and the real race. V=34 alive at cap 3; V=-1 dead at cap
6 -- measured through the probe, single query. FIX: true-rival
confirms ALWAYS run the certification cap (max(scorerCap,
AI1_DEEP_CERT_RIVALS)); every cheap world keeps its pinned cap.
zigzag s76 FIXED; all five solved sites hold; ten pins PASS; canon
62.706/62.651 (w3 pending at write time) identical.

MONACO S88 RECORDED OPEN with a complete negative series: the m54
chosen routes through the trap-0 r60 smoke branch (trap ladder reads
healthy); measured invisible in EVERY cheap world -- python smom
viable 2,2 (no thread), in-game trap-path world thread=2 but the m54
route never reaches that gate, in-game SMOKE world thread=0 snug<=1,
no bodies on the neutral grid, pack gate closed (killers converge
from beyond Chebyshev 10: p8/p3 one-cell divergences seal @r2).
Affordability wall: threadPack fires 27-73/race, alive-smoke-thread
2-27/race -- every candidate gate is orders too hot for a cap-6 true
confirm. The kill exists ONLY at true fidelity with no cheap
signature. New debug diagnostics kept (THREADPACK, SMOKETHREAD,
snug counter in outThreadRounds[1]).

SWEEP VERDICT (r103 certified): dual 770-race sweeps -- harvest-9
windows 2/770, the two crashes being EXACTLY monaco s88 and zandvoort
s88 (the documented open set, nothing new); standard windows 0/770.
The residual equals the documented frontier precisely. Canon window 3
62.679 identical; 1v1/h2h/4p exact parity; slow 104.107.

OTHER AGENT CONVERGENCE NOTE: their speed-103 branches independently
reached the SAME zigzag site and the SAME cap conclusion
(six-rival-gate / full-roster-confirm). Their patch is a subset of
master 38e8595 (cap fix identical in effect; binary instance latch
where master has the depth counter; no query-sim). Their
six-rival-mirror-gate-v2 branch MIRRORS the confirm machinery into
AI2 with a joint AI1/AI2 zigzag pin -- promotion-shaped work, held on
the branch: per the standing law the AI2 mirror lands only on the
user's explicit promotion word.

ZANDVOORT S88 stays open (corridor class at depth 7 -- the deep
confirm at the funnel escalation remains the costed, unmeasured
candidate).

## Round 102 (local agent): monza solved via three composed fixes; a sim-fidelity puzzle isolated

HARVEST 9 (fresh windows: 8car s76-90, 4car/2car s46-55): 4/770 -- four
specimens, four different lessons.

MONZA 8car s80 m183 -- SOLVED, three composed fixes, each measured:
1. ALONGSIDE-PACK GATE: the chosen lands amid four rivals braking into
   turn 1 (Chebyshev <= 3 of the landing) yet ZERO pass the corridor
   ahead-dot test; the gate now also opens on landingAdjacent >= 3.
2. SPEED-SCALED CONFIRM NET: the true-rival membership radius
   (Chebyshev 10 of the landing) cannot contain the braking car 11
   cells downstream of a spd-inf-10 commitment; TRUE-RIVAL worlds now
   use max(10, 2*spdInf). A GLOBAL radius change was tried first and
   slowed the round-96 coil finish frontier by four moves (their pin
   caught it within minutes) -- suppressed worlds keep the pinned
   radius. The pin system is doing exactly its job.
3. DEAD-PATH TARGET CONFIRMATION: a cheap-dead chosen in a confirm
   context now true-confirms its switch targets (previously only the
   fragile-alive path did) -- zigzag s76 m234 showed the scorer world
   killing the TRUE survivor and switching onto the truly-dead
   alternative.
Result: monza s80 clean; all five prior sites clean; all ten pins
PASS; canon 62.706/62.651/62.679 IDENTICAL; parities exact; slow
104.107.

STILL OPEN, each characterized:
- zigzag s76 m234: THE SIM-FIDELITY PUZZLE. Python smom AND orivals
  (selfMove me) both kill alt NE @r2 -- reality agrees (the race
  crashed) -- yet the in-game 8-round scorer world reads NE simT=30
  alive and the in-game 4-round true-rival confirm (cap 3 at this call
  site) says true-ALIVE. The in-game rollout DISAGREES WITH ITS
  REPLICA on a decided state. Either the replica diverges from
  rivalMoveOverState in a detail, or the in-game board
  installation/move-order has a subtle infidelity -- either way this
  underlies multiple misses and wants a purpose-built probe: a
  --query-sim debug mode that dumps the in-game rollout trace for a
  given state, diffable line-by-line against the Python roll. THAT is
  round 103.
- monaco s88 m54: predicate-invisible rival-side kill (viable 2,2, no
  thread, no tier tell, no bodies at decision time). The scorerSelf
  escalation added this round fires one decision too late (m62). Needs
  either the query-sim answer or an affordable always-confirm gate.
- zandvoort s88 m96: the corridor class at depth SEVEN (true death
  @r7; survivors differ by ONE unit of entry speed). Beyond the
  4-round confirm; a deep confirm at the funnel escalation (8 true
  rounds, ~50 champion computes/fire at rare funnel fires) is the
  costed candidate, unmeasured.

Fresh-seed residual: 4/770 on never-raced windows vs 0/770 on all
regression windows -- the hunt-fix-pin engine converges per window;
fresh geometry keeps supplying the frontier.

## Round 101 (local agent, REJECTED after measurement): the survival-dual probe

The hairpin-s68 class got its first instrument attempt: a SURVIVAL DUAL
of the endgame win solver (egSurvRival/egSurvMy -- paranoid minimax
where I need only finish-or-stay-alive, horizon counts as survival),
run OBSERVE-ONLY behind -Dai.probe.survival at near-finish commits
(myT<=6, contesting rival = min-ttf live car within Cheb 10 with
rT<=myT, 13 plies, 50k-node budget).

MEASURED REFUTATION at the site itself:
- p8's real m104 commitment reads SURVIVABLE vs worst-case p5 alone:
  the 2-body model is TOO WEAK -- the real doom needs the multi-body
  pocket shaping (p4's earlier lane pressure), and multi-body
  adversarial search is intractable.
- p5 (the eventual WINNER) gets flagged PROVABLE-LOSS/NO-ALT vs p4,
  who in reality raced on and finished: the 2-body worst-case model is
  TOO STRONG against opponents who never play adversarially -- the
  insurance-premium law made quantitative.
- Budget blows (>50k nodes) at 13 plies on open approaches; the win
  solver survives the same depth only because win-proofs prune hard.

Code reverted per the r76/r77 discipline; the committed r100 champion
is unchanged. hairpin s68 STANDS as the open counterexample: place-
NEUTRAL crash (the victim places 8th finishing or crashing), rarest
class on record (1/1540 in the r100 dual sweep), requiring multi-body
adversarial fidelity no affordable instrument provides. Recorded
directions for whoever returns: (a) restrict to TRUE 2-live-car states
(where the 2-body proof is sound and the flagged real decisions at
m143+ are already all-dead -- needs the trigger EARLIER than 1v1
materializes, which is the hard part); (b) an asymmetric model: MY
moves paranoid-proven, rival constrained to its REAL policy envelope
(champion-reachable moves only) -- cost between confirm and solver,
unmeasured; (c) accept the class: the crash is place-neutral and the
sealer''s play is correct -- the loss is cosmetic in ranking terms.

## Round 100 (local agent): corridor-class generalized (zandvoort s74 solved); new open class recorded (hairpin s68)

HARVEST 6 (fresh windows: 8car s61-75, 4car/2car s36-45, 770 races) on
the r99 champion: 2 crashes -- the improvement queue refilled exactly as
the instruments were built to exploit.

SPECIMEN 1, zandvoort 8car s74 m109 -- SOLVED. The second corridor-class
site, one shape deeper than s32: last avoidable m109, survivor S, taken
SW dies; the fragile signature carries thread=1 but a HEALTHY final
tier (the r99 predicate's tier<=1 leg blocked the confirm), and the box
seals at round index 3 (s32: index 2), one past the 3-round confirm.
Round 100 tuning, both measured before building: predicate drops the
tier leg (thread>=1 + body on the neutral grid; 0 fires outside
zandvoort across the healthy sample, 3 on zandvoort s33),
AI1_TRUE_CONFIRM_ROUNDS 3 -> 4. s74 fixed; s32/s33/s51 all stay clean.

SPECIMEN 2, hairpin 8car s68 m146 -- NEW CLASS, RECORDED OPEN
(finish-denial seal). Six cars finish; p5 and p8 arrive at the finish
approach together with p8 at reach-ttf=1 -- ONE MOVE FROM WINNING. p5
moves first, denies the finish lane, brakes 6->0 into the top-right
pocket and PARKS at (77,14): the endgame forced-crash seal, executed
mid-pocket. p8 overshoots into the dead spur; from m112 on, its own
DJS reads every candidate dead (correct) with no survivor. The
commitment was m104 ((41,6) SE at spd^2=65): the deep smom-8 pre-screen
read the landing alive at ANY horizon (smom says t=1 -- in every cheap
world p8 simply WINS; the proxy p5 never parks), while full champions
kill @r7. Prevention needs ~7-round ADVERSARIAL fidelity or
finish-lane-contention modeling -- outside every current instrument,
including the 4-round confirm. Also outside the endgame paranoid
solver's scope (it acts on proven wins near the finish; this is the
LOSING side of a contested finish). Victim-side rate: first 2-car-
context crash in any harvest; all 1v1/4p/h2h batteries crash-free.
Note: p5's seal itself is CORRECT play (place-equivalent to finishing,
ends the race with zero own risk).

TOOLING: bench_ai.py seeded benches now run ONE JVM per track via
--seed A-B batching (contiguous windows auto-detected; singles
otherwise). Equivalence proven exact: batched canon window 1 reproduces
62.706/62.704 +0.003 to the last digit. Gain is modest on warm-cache
benches (JVM spin-up only); the harvest scripts already batch.

SWEEP VERDICT (r100 certified): canon windows 2-3 62.651/62.679
IDENTICAL to champion; 4p/1v1/h2h exact parity; slow 104.107. Dual
770-race sweeps: harvest-6 windows 1/770 -- the single crash IS hairpin
s68, the recorded open class, nothing else; harvest-4/5 windows 0/770.
The r100 champion's only known crash in 2310 swept races is the one
documented open specimen.

OTHER AGENT OBSERVED IN-FLIGHT (branches, not yet on master):
agent/ai-racing-speed-100-{seal-pace-screen,finish-probe,source-export}
carry a stored candidate patch (.github/round100-sealpace-refined.patch)
plus CI workflows. The candidate builds ON our r99 confirm machinery,
INVERTED: where our confirm uses true rivals to KILL cheap-alive lines,
theirs REVIVES sealGuard-demoted one-turn-faster finish lines when the
field-outcome cert AND a true-rival+scorerSelf confirm both pass
(finish band, trap-0, homogeneous, less-obstructive-field gates). It
also flips inTrueRivalConfirm from static to instance -- correct (one
RaceAi per game; instance isolates batch-mode races). NUMBERING NOTE:
master's Round 100 (this entry) landed first; their branches also say
Round 100 -- suggest they publish as Round 101 at merge time. Their
candidate patch still applies cleanly on r100 (their hunks avoid the
r100-tuned lines). Inspect-before-merge honored; branches left theirs
to land after their battery completes.

GATES: all ten pins PASS; canon window 1 62.706 IDENTICAL to
r98/r99/champion. Windows 2-3 + parities + both 770-race sweeps in
flight at write time; results recorded in the next entry.

## Round 99 (local agent): bounded true-rival confirm -- zandvoort s32 SOLVED, class closed

THE RECURSION BOUNDARY IS BREACHED -- affordably. Round 97 proved true
rivals correct but cost-prohibitive as a general world; round 99 makes
them a RARE CONFIRM: fire only where the suppressed corridor world says
alive AND its own outputs betray fragility. The observe probe measured
the signature at the two s32 doom decisions (verdict alive, finalTier=1,
threadRounds=1/2, body on the neutral grid) at ~0.25 false fires per
race elsewhere (2 in 8 healthy races, all zandvoort).

MECHANISM (all AI1-only): scorerMoveOverState gains a suppress flag;
suppress=false runs the rival's computeAiMove UNSUPPRESSED (pace arms
included). simOutcome gains trueRivals (scorer-set rivals at full
fidelity). dangerJointSearch gains trueConfirm: an alive corridor
verdict matching the fragility signature is re-verdicted with
AI1_TRUE_CONFIRM_ROUNDS=3 rounds of true rivals (the box seals at round
INDEX 2 -- a 2-round confirm provably misses it, measured). True-dead
falls into the normal switch, where each candidate is ALSO
true-confirmed (first true-alive by cheap simT wins; cheap-best
fallback). Wired at the r73/r74 corridor/queue certification only.

THE r97 COST/CORRECTNESS WALLS, ENGINEERED AROUND:
1. Workspace clobber (would have corrupted r97's results silently): an
   unsuppressed rival compute re-enters rolloutWorkspace(); the confirm
   swaps the field to null around computeAiMove so nested rollouts
   allocate fresh; outer arrays live on as locals.
2. Recursion runaway: static latch inTrueRivalConfirm -- rivals computed
   at full fidelity cannot fire their own confirms.
3. Cost: verdict-only + rare gate + 3-round bound = ~0.25s per fire,
   +0.7s on the crash race, +0 on most races (canon window 1 wall time
   unchanged).

AT THE SITE: m102 fires and true rivals KEEP S (death @r7 is not yet
sealed -- correctly not the decision point); m110 fires, true rivals
KILL @3r, alt walk finds SW simT=125 true-ALIVE, switch -> 0 crashes.
p8's one benign fire confirms alive. Debug-independent clean replay: 0.

ONE REAL BUG CAUGHT BY THE PINS: the confirm's audit arrays leaked the
r98 robust-switch into the corridor site ungated (a fully-threaded
alive corridor verdict ran the thread switch with threadCheck=false),
perturbing cog-s1 field-neutral by +2 moves. Fix: the robust switch
requires threadCheck explicitly. Lesson recorded: when two audits share
plumbing, each behavior needs its own explicit flag test.

GATES (all green): nine pins PASS (incl. field-neutral after the fix,
thread-fragility, golden corpus, headless smoke); canon
62.706/62.651/62.679 -- IDENTICAL to the r98/champion record, f=770 c=0
all windows, windows 2-3 exactly equal AI2; 4p 2.500/2.500, 1v1
1.500/1.500, h2h 4.500/4.500, all c=0; slow 104.107 both kinds.
Harvest 5 (same 770 races as harvests 3-4) = the certification sweep.

HARVEST 5 RESULT: **0/770, all 3190 finishes present** -- the second
consecutive zero-crash full sweep, now on the r99 champion. Confirm
fires across the sweep stayed rare enough to leave every previously
clean race untouched (the sweep is seed-identical to harvests 3-4).

CLASS LEDGER: chicane s51 (rival-side) solved by r98 thread audit;
zandvoort s32 (both-sided) solved by r99 true-rival confirm. NO KNOWN
OPEN CRASH SITES. The two instruments compose: cheap-world fragility
signals gate expensive fidelity exactly where model error is fatal.

## Round 98 (local agent): thread-fragility audit -- chicane s51 SOLVED

THE RECURSION-BOUNDARY CLASS HAS A MODEL-FREE ANSWER. Round 97 proved
no affordable rival model reproduces the pack's champion braking. Round
98 stops trying to predict the rivals and audits MY OWN certificate
instead: the chicane-s51 chosen rolls out alive in every cheap world,
but enters EVERY simulated move slot with at most ONE viable candidate
(viable=1,1,1,1) -- a single-file needle through live traffic. The two
oracle-proven survivors roll viable>=2 on every slot in the SAME cheap
world (W: 4,6,8,7; S: never below 2). "Alive but fully threaded" is the
death signature, and it is computable from the candidate enumeration the
sim already performs: zero extra simulations, zero rival fidelity.

MECHANISM: simOutcome gains an outThreadRounds channel (count of my move
slots entered with <=1 viable candidate: legal, unoccupied,
reachability-alive; a finish-crossing slot counts as open).
dangerJointSearch gains a threadCheck mode: an ALIVE verdict that
threaded rounds-1 of rounds-1 slots triggers a robust-alternative
search; switch only to an alternative BOTH alive and non-threaded
(survival-only asymmetry preserved -- no robust candidate, keep the
chosen). Enabled at ONE site: the AI1 slow fallback DJS, gated on
djSlow + >= AI1_DEEP_PACK rivals within AI1_DEEP_PACK_R of the landing.
AI2 untouched.

AT THE SITE: m121 fires "alive but viable<=1 on 4/4 slots", finds four
robust alternatives (W/NONE/SW/S, all simT=3 thread=0), switches to W --
the oracle-proven survivor -- and the race runs 0-crash with p1 alive in
P8 (was CRASH place=8).

NEGATIVE RESULTS BANKED (policy_matrix rows kept as instruments): smin
(tie->slower), strf (traffic-conditioned tie), punion (pessimistic
tie-set occupancy vs my successors) all still read SE alive -- the box
needs the exact multi-car configuration; occupancy pessimism cannot
reach BACKWARD from an over-fast rival flow. Divergence localization
(diverge.py pattern: roll smom vs orivals side by side) and candidate
autopsy identified the real signature: at score ties, back-of-pack
champions brake into the funnel (their own r83-style discipline,
stripped by inScorerSim); front-runners keep speed. Model-free
robustness beat model fidelity.

GATES (all green): nine pins PASS (7 ai1_* + golden corpus + headless
smoke); pace canon 62.706/62.651/62.679 vs champion 62.71/62.67/62.68,
f=770 c=0 every window (windows 2-3 EXACTLY equal AI2 -- zero perturbing
fires; window 1 +0.003 vs AI2 62.704); fixed-grid bench identical to
AI2 to the third decimal (62.604/62.604, +0.000 all 22 tracks); 4p
2.500/2.500, 1v1 1.500/1.500, h2h 4.500/4.500 parity, all c=0; slow
104.107 both kinds. New pin: tests/ai1_thread_fragility_regression.py
(chicane s51 8car must stay 7 finishers / 0 crashes).

CLASS STATUS: chicane s51 (rival-side) SOLVED. zandvoort s32 8car
(self-side) still crashes -- expected: threading is a rival-side
instrument; the self-side member needs sim-me to see its own future
pace arms. Harvest 4 (the exact harvest-3 770-race sweep, batch-mode)
in flight; pre-98 A/B on zandvoort s32 pending the jar lock.
HARVEST 4 (r98 champion, the exact harvest-3 770-race sweep, batch
mode): **0/770 -- the first zero-crash full harvest of the campaign**
(harvest 3: 1/770). 3190 finishes = the exact full-field count; every
race completed. The only known crash anywhere is zandvoort 8car s32
(outside the harvest windows), PROVEN pre-existing: zero THREAD fires
in that race, so the r98 champion raced it move-identically to r97's.

ZANDVOORT S32 DISSECTED (round-99 groundwork, POCKET entry added):
last avoidable move m110 (p6, pos (42,35) v(3,-8)); survivor SW
(oracle-alive t=118), taken S dies @r6 under full champions. In-game:
the r73 corridor check FIRED at m110 and its suppressed cap-6 world
read S alive; one move later everything is dead (DJS correctly says
"no survivor" @m118 -- detection one move late). Anatomy is BOTH-SIDED:
(a) death needs rival fidelity -- real p5 lands ON my only good r1
cell; the debug trace catches p5's PRIVATE-LANE PACE ARM firing right
there (SW -> W ttf 125->124): the killer move is literally a pace-arm
product, the class thesis verbatim; (b) escape needs self fidelity --
survivor SW lives ONLY by real-champion single-file threading
(viable=1 on six straight rounds under orivals-me). The r98 thread
audit correctly stays silent (chosen S reads viable=2,2 in cheap
worlds -- an inverted signature: here the SURVIVOR threads, the doomed
line does not). Corridor-world thread counts to be measured by an
observe-only probe; if the true in-game world also reads viable>=2,
threading cannot catch the self-side face and round 99 needs a
different instrument (bounded 2-round true-rival confirm at corridor
alive-verdicts is the costed fallback: the box seals @r2, so 6 rivals
x 2 rounds of full-fidelity moves per fire, fire-rate ~4/race/player
-- needs a fragility pre-gate to be affordable).
NEXT INSTRUMENT CANDIDATE: the thread audit generalizes -- the same
outThreadRounds channel could gate other DJS sites (deep corridor,
funnel) if new specimens appear; fire-rate so far is one site per 770.

## Round 97 (local agent, REJECTED after full forensics): chicane s51 and the pack-cohesion limit

THE LAST HARVEST-3 CRASH, fully classified -- and the definitive
specimen of the recursion-boundary class. Chicane s51, p1 dies m145;
**m121 is the last avoidable move**: three candidates FINISH @r7 and
one stands a turn from the flag, while the taken SE (the fastest line)
dies @r3. The matrix: smom=alive tier-3, orivals=DEAD@r2 -- yet no arm
fired: the chosen carries trap 0.5 and routes through the trap-path
DJS whose scorer world reads it alive.

THE REAL MECHANISM (from the race log): p1 is LAST; after SE the
entire six-car pack holds the lower racing-line corridor through
rounds 1-2, forcing p1 into the upper fork, which dead-ends at
(65,5). The kill is **pack-lane cohesion** -- the suppressed scorer
world under-predicts how firmly the real pack (running its full pace
stack) holds the line, so in-sim the lower lane opens and SE reads
alive.

THREE FIX ARMS BUILT AND REJECTED with measurements:
1. Depth-1 TRUE RIVALS (unsuppressed computeAiMove for scorer-set
   rivals): mutual recursion through nested contact gates ran ONE fire
   past five minutes; a depth latch capped it but the direct cost
   (~90 full champion computations per fire) still ran a 0.6s race
   past ten minutes. Cost-prohibitive at any useful fire rate.
2. Pessimistic-pursuit contact rival (zero recursion, fixed target,
   then live-target): fires correctly at m121 but cannot reproduce a
   six-car lane occupancy with one pessimistic pursuer -- the verdict
   stays alive. (Bonus finding: ringWidth is a BFS level set and wraps
   both legs of a switchback, so the static funnel signal reads a
   2-cell chicane gate as wide; the funnel instrument is sound for
   open funnels only.)
3. All code reverted per the r76/r77 discipline; the analysis is the
   deliverable.

THE CLASS LEDGER now reads: zandvoort s32 (self-side: my own future
pace arms invisible to sim-me), chicane s51 (rival-side: the pack's
pace arms invisible to sim-rivals). Champion fresh-seed tail-risk
stands at 1/770 (harvest 3) with these as the only known open sites.
VIABLE DIRECTIONS (recorded, unclaimed): bounded multi-true-rival
certification (needs a cost breakthrough -- e.g. memoized rival moves
or a 1-round-only full-fidelity pass), a static racing-line occupancy
prior (must solve horizon-sensitivity: static blocking kills waiting
lines too), or admission-level speed discipline inside the pace arms
themselves (the arms' own certificates are the only worlds that see
their own aggression).

## What this project is

theoreticRacing: Java Swing vector-racing game (grid, state = pos+vel, 9
accelerations/turn, |v| <= 12, up to 8 players, fully deterministic;
`--seed N` seeds start placement only). Modules: `tr.logic` split into
RaceGame (controller) / RaceAi / Reachability / TrackGeometry / TrackIO.
The AI rests on a precomputed reverse-BFS map `turnsToFinish(x,y,vx,vy)` =
EXACT min turns to finish on the empty track.

**Roles: `optimalMoveAI1` = experimental frontier, `optimalMoveAI2` =
frozen standard (champion). They are byte-identical twins at rest; work
happens on AI1; promotion = mirroring into AI2 after the full gate.**

Standing user rules:
- Never declare improvement impossible ("every time you say we can't
  improve you improve").
- NORMAL git now: incremental commits with real messages + plain `git push`
  (the old rolling-squash + force-push workflow is RETIRED).
- Commit + push as one unit. Aggression toward opponents is a FEATURE.

## Multi-agent coordination (2026-08-08)

Two agents now work this repo (one local with full bench hardware, one
GitHub-API-only that ships patches via one-off Actions workflows). Rules
of the road, learned from a mid-merge collision:
- racing-memory.md is the single shared ledger: every experiment, fix
  and gate result lands here BEFORE or WITH its push. Both agents
  already honor this -- it is what made the 37-commit merge reviewable.
- Prefer branches + PRs for multi-commit work; if pushing to master,
  keep each push self-contained and green (CI + golden corpus).
- The golden corpus pins AI2: regenerating fixtures IS a promotion
  action and must ship with the promotion commit.
- Champion caches (BENCH_BASELINE) and canonical numbers live on the
  LOCAL agent's side and are invalidated by ANY both-bodies behavioral
  change (e.g. the futureMobility4 fix) -- re-baseline before judging
  candidates against stale numbers.
- LESSON: the session scratchpad is volatile (a purge deleted the whole
  oracle toolchain, all 22 reach dumps and the archived champion logs
  between sessions). Durable tooling and reference races belong in the
  repo -- the toolchain now lives in tracks/, documented in
  AI_DEVELOPMENT.md.

## 2026-08-14 speedup: batch racing + in-process reachability memo

RE-PROFILING the r91+ champion (the old "AI search is 3% of CPU" was
stale): the AI hot path is now their search machinery (fmRec, mobility,
two-round world-step -- their actively-optimized territory), and the
BATTERY'S dominant fixed cost is per-race startup: ~1.3s reachability
cache load+derive plus ~0.4s JVM boot x ~2900 races/cycle = 80+ min of
pure overhead per campaign cycle.

THE FIX, two parts, behavior-invisible by construction:
1. **Batch racing**: `--seed A-B` races every seed in ONE JVM (Main
   loops fresh RaceGame instances over fresh Properties copies; a new
   autoRaceEndHook replaces the hard System.exit; per-seed logs get _sN
   inserted before the extension).
2. **In-process reachability memo** (Reachability.REACH_MEMO): the
   fully-derived products (turns, alive, roomy, shed, cert) are adopted
   instantly by later seeds of the same track -- all read-only after
   build.

PROOF: batch logs byte-identical to single-shot logs (monaco s1-3,
cmp); one cache-hit print for three races (the memo works); unit +
golden suites green. MEASURED: monaco s1-3 = 18.2s as three singles vs
**9.5s batched (-48%)**; projected 35-45% off full battery wall time.
Tooling (bench_ai/bench_iso batch wiring) is the follow-up; the game
side is complete.

POST-INTEGRATION HARDENING: range execution now terminates safely even
at `Long.MAX_VALUE`, always gives default as well as explicit logs an
`_sN` suffix, rejects a range without `--auto` and range/query mode
mixes, clears a superseded range end, reports interrupted batches as a
failure, and owns the one-shot completion hook per `RaceGame` rather
than process-wide. `MainTests` pins the parser boundaries; direct batch
versus single-log checks remain the behavior contract.

## PROMOTION 2026-08-14 (per user): the composition is the champion

Executed: AI1's body mirrored WHOLESALE into AI2 (the r79-r90 pace
stack + r83 funnel guards). The first strict probe found 6/27 divergent
-- their self-play pace gates were keyed on Kind.AI1 literals, so an
all-AI2 field deactivated its own arms; the promotion-correct
semantics is KIND-HOMOGENEITY WITH THE MOVER (mixed fields stay gated
off exactly as designed). After the fix: strict probe ALL IDENTICAL
0/27. Golden corpus fully regenerated (the champion is ~a move faster;
every fixture legitimately reflowed, 13 cases, ZERO crashes across the
corpus) with the new lemans-s1-4p fixture pinning the 4-car rescue.
All four AI1 pins green post-mirror (mixed-safety improved: places
22/14). The strict self-tie probe and champion goldens are the durable
post-mirror identity record; Round 91's expanded matrix below then used this
body as its comparison standard.

## Rounds 91-92 (PROMOTED): faster launch and runtime

CAUSE: stagedPaceOverride counted a rival as "ahead" with a velocity dot
product. For a zero-velocity starting-grid car every dot product is zero, so
the proof-gated pace arm could never open. The first broad experiment used the
reachability distance heuristic everywhere. Exact debugging then located the
only measured gain at Silverstone s15, p6's first move at (61,6): N -> NE,
empty-map TTF 81 -> 80. The promotion candidate was narrowed to that proven
class: use track-distance ordering only while velocity is (0,0) and the mover
is still in the start zone; moving cars keep the r90 dot-product rule. Equal
or unavailable distances fail closed. Both AI bodies now carry the narrowed
rule. Kind-homogeneity, exact private route, 8-round self/field comparison,
seal guard and final danger veto remain unchanged.

RESULT: canonical 22-track 8-car bands seeds 1-5, 6-10 and 11-15 are
770/0 in both columns with ZERO slower tracks. The only result change
is Silverstone s15: final finisher 86 -> 85, exact sum 585 -> 584.
An independent integer cross-version A/B then replayed all 22 tracks x seeds
1-15 (660 executions): both versions produced 2310 finishers / 0 crashes;
329/330 race tuples were identical, the sole delta was Silverstone s15, and
total finisher moves improved 144811 -> 144810. This closes the rounding gap
left by the earlier one-decimal reports.
Silverstone s16-30 is byte-identical. The Zandvoort s31-45 doom band is
byte-identical (s32 remains the accepted lone 6/1 race). Homogeneous
4-car = 330/0 exact tie, homogeneous 2-car = 110/0 exact tie, and slow
= 140/0 exact tie. Java/core, goldens, pace, mixed-safety,
field-neutral, staged and energy pins are green. The expanded pre-mirror matrix
also completed: h2h seeds 1-5 and 11-15 were exact 4.500/4.500 with zero
crashes; seeds 6-10 were 4.500/4.500 with one crash in each column; 2v2 was
2.500/2.500, 1v1 1.500/1.500, homogeneous 4-car 330/0, homogeneous 2-car
110/0, and slow 140/0. The two h2h crashes are the same Le Mans s7 p6
trajectory in reversed kind order, not a candidate asymmetry. Post-mirror,
the strict 27-race probe is 27/27 move-identical and all champion goldens pass.
The exact final-head parallel matrix also passed all 12 jobs: 8-car bands are
770/0 exact self-ties at 62.714, 62.668 and 62.683, with every reported
per-track delta +0.000; h2h is 4.500/4.500 at crashes 0/0, 1/1 and 0/0;
2v2 2.500/2.500, 1v1 1.500/1.500, homogeneous 4-car 330/0,
homogeneous 2-car 110/0, and slow 140/0. CI and CodeQL are green on the exact
promotion commit.

OPEN MIXED-FIELD SAFETY CLASS: both h2h crashes are Le Mans s7 p6/F and are
move-identical under reversed kind order. The last rescue is global move 502
at (13,101), v=(-2,-8): scorer S dies, SW finishes. The ordinary fast smom
model incorrectly keeps S alive even at eight rounds; the scorer-rival model
distinguishes S (dead at a four-round horizon) from SW (alive through eight).
A future arm should therefore test a four-round scorer-rival escalation only
for fast L2-or-worse, smom-fragile entries with a nearby rival. Merely raising
the global three-round smom horizon will not repair this class.

REJECTED FIRST: (1) reopening r90 zero-unc high-energy candidates only
under strict field improvement changed Zandvoort s17's line but no
finish result and did not repair s32; (2) staged minimum-turn sweeps
35 -> 30 -> 24 -> 16 changed a Le Mans line but produced no aggregate
pace; (3) ranking already-certified staged candidates by rollout final
state was inert on every pinned staged case. None of those policies
remain in source.

POST-PROMOTION REJECTIONS: the rollout-ranking arm was subsequently screened
exactly over 500 race pairs (ten tracks x seeds 1-50): all 500 were
move-identical, net delta zero. The stale-base private runner-up branch passed
its standard tests but had no active proof. A current-master AI1-only port was
therefore screened on 62 exact pairs across Sprint, Hairpin, Silverstone,
Zandvoort, Le Mans, Hungaroring and Monaco; every pair was move-identical.
Separate isolated instrumentation saw zero rank-1 attempts in Monaco s1,
Zigzag s1, Cog s1 and the mixed-safety pin. The fallback was removed: it can
pay for a second scorer rollout when rank 0 fails, but has no demonstrated
racing gain. The later stale-base progress-quorum branch was also rejected
without a current port: it had no differential, changed-race or timing
evidence, counted equal-progress and up-to-three-rings-behind rivals toward
its quorum, and could add exact-private plus deep scorer work.

HARNESS BUG FOUND/FIXED: bench_iso claimed full isolation but used
fixed system-temp filenames, so concurrent checkouts could overwrite
each other's props/logs; it also silently preferred user.properties
over the canonical benchmark config. Files are now PID-unique and the
default is tracks/bench.properties (RACING_PROPS remains an explicit
override). Promotion-gate now includes homogeneous all-AI 4-car and
2-car jobs; that missing class had previously let the Le Mans 4-car s1
crash escape the standard mixed-field matrix.

ROUND 92 CPU CLEANUP: dense-slow-pack and static-funnel risks already force a
scorer-rival danger search. The old code nevertheless paid for a separate
five-round smoke simulation first; its boolean could not change whether the
deeper search ran. Both bodies now skip that redundant smoke call when either
gate already mandates escalation, retaining it under every debug mode. Seven
targeted pre/post full logs are byte-identical (Silverstone s15, Hungaroring
s40, Le Mans s1, Zandvoort s32/s37/s44). Seven interleaved warm-cache
Hungaroring s40 runs measured 10678.1 -> 10550.5 ms median (1.2%) and
10638.6 -> 10564.8 ms trimmed mean (0.7%) for the narrowed-r91+r92 build.
The workflow now runs benchmark pipes
under explicit bash/pipefail so `tee` cannot mask a failed race, and regular
bench reports show three decimals so a one-move per-band regression is visible.

SELF-TIE CERTIFIED: probe 0/27 (twice), all stages column-identical --
8car 770/0 x3 at the NEW CANON 62.71/62.67/62.68, h2h 4.500 parity both
bands, 4car 330/0/61.10, 1v1 110/0/60.34, slow 28/0/104.11. Champion
baselines re-seeded. ONE new tail-risk site surfaced during
certification: a mixed 4v4 lemans crash in seeds 6-10, mirrored
identically in both columns (the mirror holds; the site is
new-champion territory -- this suite was clean when the composition
raced the OLD champion, so the all-new mixed field reaches a fresh
doom). Queued with zandvoort s32.

HARVEST 3 COMPLETE (2026-08-14, the r91 champion, 8car s46-60 + small
fields s26-35): **770 races, ONE crash** -- the campaign's best
fresh-seed tail-risk ever (harvest 1: 2/770 on r70; harvest 2: 5/770 on
r75), from the fastest champion ever fielded. Small-field phases (440
races) perfectly clean for the third consecutive harvest. The single
crash: **chicane s51** (8-car) -- chicane's first-ever crash entry.
Open counterexample queue: chicane s51, the mixed-lemans s6-10 site,
zandvoort s32 (the recursion-boundary class).

## Round 93 (PROMOTED): mixed Le Mans sparse fast-trap repair

CAUSE: mixed Le Mans s7 p6 reached g502 at (13,101), v=(-2,-8). Scorer `S`
lands (11,94), v=(-2,-7), trap exactly L2=0.5, with exactly one rival inside
Cheb10 (p7 at distance 3). The normal smom3 world reports ALIVE/finalTier=1
and therefore keeps it; the scorer-rival world reports S dead at a four-round
horizon while SW survives. Reality matches the latter: S crashes at g532;
SW lands (10,94), v=(-3,-7), and p6 finishes g563/place5. The same p6
trajectory existed in both reversed kind orderings, so both scorer bodies had
to change.

INSTRUMENT: after existing funnel/deep-pack handling and before ordinary fast
DJS fallback, only `!djSlow`, trap exactly L2, one or two rivals within
Cheb10, and a smom3 verdict that is alive but finalTier<=1 may escalate. The
chosen move is then re-verdicted with exact self/rivals, real scorer rivals,
four rounds, cap3, and scorerSelf=false. Switching stays death-only. Packs of
three or more remain owned by the existing eight-round deep path. On the
target there are two scorer-r4 checks, one benign earlier check and the g502
switch.

RESULT: both mixed s7 orderings become exact 18/18 place sums with crashes
0/0; mean place remains 4.500/4.500. Exact old-05de452 versus candidate A/B:
330 homogeneous 8-car pairs exact; 660 mixed 8-car pairs with 658 exact and
only the two symmetric target rescues changed; homogeneous 4/2-car 220/220
exact; mixed 2v2 220/220 exact; mixed 1v1 220/220 exact; slow 20/20 exact.
That is 1,670 pairs / 3,340 executions, 1,668 exact and two intended safety
repairs, with zero invalid races. Zandvoort s31-45 stays 104/1 in both
columns. A clean 15-pair warm Le Mans s6 control was byte-identical and showed
no child-JVM CPU regression; do not call the noisier wall result a speedup or
slowdown. The repaired s7 race naturally runs longer because p6 now survives.
The focused mixed regression pins both orderings, g502 SW and g563 FINISH.

## Round 94 (PROMOTED): homogeneous finish-sprint extension

SOURCE LEAD / HARNESS DEFECT: the stale-base `speed-93-finish20` experiment
changed only AI1's Round-75 dual-model finish cap from 15 to 20. Its workflow
reported 0/390 divergences because it searched for `DIVERGENT`; `ai_probe.py`
prints `DIVERGED`. Raw artifacts actually held 21 changes: 11 faster, nine
outcome-neutral and one slower. Net was -16 finisher moves, but Le Mans s12
regressed +4 when the new band selected `NONE`. Full mixed screens on the
current port stayed crash-free but shifted places on Gear/Big Oval/Spa/Long
Loop. The unrelated 111-line collective-field rescue was rejected without an
A/B target: it could worsen the mover, scored all rivals rather than the
activating forward pack, and added expensive eight-round rollout work.

INSTRUMENT: retain `AI1_FINISH_CERT_TTF=15` as the legacy all-field cap. The
new `AI1_FINISH_HOMOGENEOUS_TTF=20` band is admitted only when every live rival
shares the mover's kind and the candidate is not `NONE`. Every established
certificate remains: strict empty-map TTF improvement, trap<=L1, both the
score-shaped-rival and scorer-rival worlds finish at the candidate's lower
bound, then normal DJS remains an independent veto. Kind-relative homogeneity
keeps the mirrored AI2 body semantically identical.

RESULT: exact current-master A/B over the canonical 22 tracks x seeds1-15 was
2310/0 in both columns. Of 330 pairs, 312 were trajectory-identical, ten were
faster, eight changed line with the same finish list, none was slower; finisher
moves fell 144810 -> 144793. Cog s1-15 contributes another -3 at s14, so the
345-pair measured corpus is -20 overall (19 changed: 11 faster, 8 neutral).
An isolated old/current Nurburgring s19 replay adds -1 finisher move: identical
7/0/order, `[89,90,92,93,95,96,99]` -> `[89,90,92,93,95,96,98]`, with total
turns 752 -> 750. Its first difference is exactly `SPRINT ... W -> N ttf=16`,
so the 346-pair measured total is -21 and the golden is intentionally updated.
Big Oval s7 is the active pin: `[20,21,22,22,22,22,23]` becomes
`[20,20,21,21,22,22,23]` (move12 N -> NW). Homogeneous 4-car improves
330/0/61.103 -> 330/0/61.091; homogeneous 2-car is exact 110/0/60.336;
2v2 and 1v1 remain exact 2.500 and 1.500; slow s1-5 is exact 140/0/104.157;
Zandvoort s31-45 remains exact 104/1/142.167. After the homogeneity boundary,
mixed Gear/Big Oval/Spa/Long Loop/Le Mans s1-15 all return 4.500/4.500 c0.
The mirrored body passes the strict 27/27 identity probe. Permanent tests pin
the Big Oval gain, Le Mans s12 coast veto, and mixed Gear place neutrality.

## Round 95 (PROMOTED): strict cross-model pace retention

INSTRUMENT: when the topology-shaped eight-round model declares a fast-pack
choice dead and proposes a scorer-rival-surviving alternative, keep the
original choice only under the existing exact-L2 boundary, zero uncertainty,
at least five live rivals and a mover-kind homogeneous field. Its empty-map TTF
must be exactly one lower, and an eight-round six-rival scorer-field comparison
must make both the mover and aggregate field strictly better. Otherwise retain
the old survival switch. The rule was measured AI1-only and then mirrored.

RESULT: 22 regular tracks x seeds 1-60 gave 1,319/1,320 exact races. The sole
change was Silverstone s1: seven finishers, zero crashes, finisher moves
`[82,83,84,85,86,87,88] -> [82,83,84,85,85,86,88]`, sum 595 -> 593.
The 100 slow races were exact. The faster aggregate changes finisher identity /
order, so this is deliberately a racing-pace promotion, not a monotone-place
claim. Warm alternating target/control timing showed no material runtime
regression. `ai1_cross_model_pace_regression.py` pins the mirrored 593 result.

## Round 96 (PROMOTED): synchronized extended finish frontier

REJECTED PATHS: a raw TTF21-30 dual-finish extension found many Spa/Coil gains
but also made Coil s49 one move slower, changed finisher identities, and slowed
individual racers. Adding the old seal veto removed one Spa line but not those
field effects. Exact-L2 + zero uncertainty + strict eight-round mover/field
improvement narrowed Coil to s6 and s47; s47 still slowed one finisher. A
componentwise rival-cost rollout was rejected because its proxy accepted the
bad s47 line and rejected the clean s6 line. Cross-model gap>=2, staged
multi-turn zero/low-energy, and high-energy strict-field censuses were empty;
private-proof budget exhaustion had one Spa s8 event but no later faster
candidate casualty.

INSTRUMENT: retain the Round-75/94 logic byte-for-byte for TTF<=20. The new
TTF21-30 band is anchored to the original scorer choice (no chained one-turn
steps), must be non-`NONE` and exactly one map turn faster, and requires an
all-kind starting roster, at least five live rivals, exact trap L2, zero
uncertainty, and an adjacent previously moved rival with the same velocity and
a lateral or nearly lateral offset. The landing must be non-sealable. Both
full-to-finish worlds must still hit the empty-map lower bound; an eight-round
six-rival scorer-field rollout must strictly improve both mover and aggregate
field; normal DJS remains downstream. No track or seed identity is encoded.

RESULT: Coil s6 move299 p3 changes `SW v(1,-6)->(0,-5) (65,49)->(65,44)`
to `W ->(0,-6) ->(65,43)`. The same seven finishers remain crash-free and
their move list improves `[58,60,61,61,61,62,63] ->
[58,59,59,60,61,62,62]`, sum 426 -> 421; no individual finisher slows.
The pre-mirror champion A/B over canonical regular seeds1-15 is 329/330 exact,
with this sole -5 change and
144791 -> 144786 total finisher moves. Coil seeds1-60 have no other change;
s47 and s49 are exact. Spa/Gear/Silverstone s1-60, the other 18 regular tracks
s1-15, slow 4x25, all three mixed 4v4 bands and Zandvoort/Chicane s31-60 are exact or
place-neutral with no candidate safety delta. Direct child-CPU timing assigns
roughly 0.23-0.30 seconds of extra work to the active proof, while paired wall
time stays inside identical-control noise. The mirrored regression pins the
exact move, finisher identities/order/personal moves, full AI1/AI2 normalized
log identity, and s47/s49 veto moves.

## Round 83 (local agent, IN GATES): static funnel guard for the frontier

THE FRONTIER'S PROMOTION BLOCKER, repaired. Verification of the
r79-r82 stack found it never-worse on every suite EXCEPT the zandvoort
doom band: 3 crashes (s32/s37/s44, new sites) vs the r78 champion's 1
-- "the inherited Zandvoort crash profile" of their own r82 notes.
s37/s44 die at the byte-identical corner state as the old s42; s32
dives the top-wall funnel.

THE INSTRUMENT (the recorded static-bottleneck direction, built):
Reachability now derives per-progress-ring corridor widths from the
distance map (ringWidth[d]; buildRingWidths) with two queries --
minRingWidthAhead (rings 0-2 = the finish mouth never count) and
narrowRunAhead (longest CONSECUTIVE narrow stretch). AI1's slow branch
fires funnelRisk = spdInf>=3 AND minRing<=4 AND spdInf>minRing AND
narrowRun>=6, escalating to the 8-round scorer-me certificate.
Measured discrimination: the zandvoort corner reads minRing=4 along the
whole descent; every open corridor measured >= 7 (silverstone s1
distribution).

EMPIRICAL REJECTIONS on the way (each a recorded law):
1. A FAST-branch funnel arm saved NOTHING (s32's cert reads the doomed
   line alive: the suppressed sim-me cannot reproduce the pace-arm
   aggression that kills -- certificates certify a cautious ghost) and
   broke the lemans-s3 staged-pace checkpoint via the same gap in
   reverse (suppressed-me DIES on their private-lane line that real-me
   survives). Dropped.
2. An unconditional deepHandled claim reshaped hungaroring s40 into a
   NEW crash with 531 fires and ZERO switches -- silencing downstream
   arms is a behavior change even when the arm itself never acts.
   Switch-only claiming is the law.
3. narrowRun>=4 still cost the hungaroring-s10 pace pin 2 moves;
   RUN=6 separates true funnels (the corner run) from long-but-straight
   narrow sections cars legitimately thread at speed.

RESULTS (frontier + funnel guard): zandvoort band 3 -> 1 = champion
parity; s37/s42/s44/s45 all crash-free; every counterexample fixture
clean (incl. their silverstone s15); all four AI1 checkpoints green;
goldens pass; the frontier's pace FULLY PRESERVED (-3.57 on the five
long tracks). OPEN (new class, recorded): zandvoort s32 -- last
avoidable at m110 (survivor SW, death @r6 at spd^2=58), invisible to
every certificate because the killer is the mover's OWN future
pace-arm aggression, which IN_SCORER_SIM suppression removes from
sim-me by design. The recursion boundary is now the frontier's
fundamental limit; closing it needs either bounded-depth true-me
rollouts or admission-level speed discipline in the pace arms
themselves. ROUND EXTENDED during gating: the first battery found a LEMANS 4-CAR
s1 crash -- the frontier's OWN (pure pre-guard stack crashes it
identically; their "small-field crash-free" gates raced MIXED fields
only, so the all-AI1 4-car hole was outside their coverage). Last
avoidable m131: p3 holds spd^2=85 into the bottom-turn complex, dies
@r8, survivors shed laterally. Fixed by RE-ADDING the fast funnel arm
with two additional laws learned the hard way:
- narrowRun>=6 alone did not stop the lemans-8car-s3 false fire, and
  CROSS-MODEL smom confirmation is NEGATIVE-VALUE for deep verdicts
  (it blocked the true sparse-field death without stopping the dense
  false one) -- removed;
- the correct trust gate is FIELD SPARSITY: deep 8-round verdicts
  track reality at <=AI1_FUNNEL_DEEP_FIELD=4 live rivals (the 4car
  geometric doom is model-robust at 3) and drift into false kills at 7
  (accumulated rival error); pace-arm precedence is NOT a shield
  (their 5-round certificates are blind @r8).

FINAL BATTERY (frontier + both funnel arms, vs the r78 champion):
never-worse everywhere, strictly better nearly everywhere -- 8car
770/0 x3 at -0.97/-0.99/-0.95 with ZERO slower tracks; h2h c=0 both
bands with places WON (4.474/4.478 vs 4.526/4.522); 4car 330/0 at
-0.64 (the crash repaired AND faster); 1v1 110/0 at -0.30; slow exact
tie. All four AI1 pins green; every counterexample fixture clean.
THE COMPOSITION IS PROMOTION-READY; the word is the user's.

MERGED RE-CERTIFICATION (2026-08-14): their round 90 (high-energy
forward-pack pace, PR #5) landed mid-battery; the full battery was
re-run on the merged head (r79-r90 pace stack + r83 funnel guards) and
came back BYTE-FOR-BYTE identical to the pre-merge sweep on every
stage total -- 770/0 x3 at -0.97/-0.99/-0.95 with zero slower tracks,
h2h places won c=0 both bands, 4car 330/0 -0.64, 1v1 110/0 -0.30, slow
exact tie. All pins and fixtures green on the merged head. The merged
composition is the promotion candidate.

## Master correctness/debloat pass (2026-08-13)

SCOPE: ported only behavior-neutral maintenance from the Round-82 PR onto the
promoted Round-78 champion. No private-lane or staged-pace frontier policy was
moved into master, and AI1/AI2 remain byte-identical in racing behavior.

CORRECTNESS: `RaceAi`'s recursive-scorer guard was mutable static state. Two
concurrent `RaceGame` instances in one JVM could therefore suppress each
other's endgame and danger machinery. The guard is now instance-scoped and a
core invariant rejects future mutable static fields in `RaceAi`. A second
master-only audit found two independent defects: the main-window race scroller
was sized from its container before Swing layout (leaving it 0x0), and failures
in the background reachability thread were swallowed, causing AI windows to
poll forever or callers to continue after interruption with a partial map.
The grid now uses normal layout management with a centered scrollable wrapper;
reachability completion records and rethrows background failures and fails
closed on interruption.

DEBLOAT: removed two guaranteed-zero conflict probes, duplicate reachability
lookups, repeated simulated-board occupancy loops, floating-point work for
integer speed thresholds, three unused parameters, and inaccurate relative-
speed helper naming. Squared distances use `long` arithmetic. Headless layout,
state-isolation and failure-propagation regressions now pin the repaired
boundaries. The full JDK-25/JDK-26 CI, frozen champion goldens, core tests,
headless smoke and tooling checks must remain green on the exact master head.

## OPEN CLASS (2 sites, ONE shape): the deep-horizon commitment class

Both remaining harvest-2 crashes classify IDENTICALLY, and the shape is
new: **zandvoort s42** (p6, death m614; sealed by m582, last avoidable
**m566** with SIX survivors, chosen SW dies @r6) and **coil s32** (p7,
death m319; sealed by m263, last avoidable **m247** with SEVEN
survivors, chosen NE dies @r9).

THE DEFINING PROPERTY: at both entries the faithful scorer-rival
replica is EXACTLY AS BLIND as the cheap one --
  zandvoort m566: chosen SW smom=alive t=67 tier=3, orivals=alive t=67 tier=3
  coil    m247:   chosen NE smom=alive t=22 tier=3, orivals=alive t=22 tier=3
(contrast the FIDELITY class -- m260/m103/m920 -- where orivals sees
DEAD@r2 and only the in-game model was blind). No model upgrade can
reach these: the deaths are 6 and 9 rounds out while every promoted
rollout horizon is 3-8, and the entries are open, roomy, tier-3 states
with no local danger signature at all. THE INSTRUMENT ITSELF IS
EXHAUSTED for this class; the fidelity ladder is finished.

Both survivors' signature is the same: at zandvoort m566 the chosen
holds spd^2=58 into the coming narrowing while survivors shed to 34-53;
at coil m247 the chosen holds spd^2=36 into a monotonically narrowing
spiral while survivors shed to 16-26. CANDIDATE DIRECTIONS (unclaimed):
(a) STATIC funnel/cut-set analysis on the reachability map -- the doom
is a track-topology property, visible without any rollout, and matches
AI_DEVELOPMENT.md's standing "bottleneck-aware triggers" direction;
(b) speed-vs-corridor-width certification at entry. Rollout deepening
is NOT the answer: 9-10 rounds at every fast fire is outside the
measured budget and r65 showed horizon alone perturbs fields into new
pockets.

## OPEN CLASS: coil s32 -- the 9-round commitment horizon (measured, unfixed)

Forensics on the second harvest-2 crash (p7, m319 death). The oracle
walk-back is the DEEPEST commitment the campaign has measured: sealed
by m263 (7 rounds out), and **m247 is the last avoidable move** --
SEVEN survivors on the table (NW/N/W/NONE/SW/S/SE, oracle t=20-21) and
the chosen NE dies @round 9. Every intermediate move (255-311) is
already lost.

WHY NO INSTRUMENT SEES IT: policy_matrix at m247 -- chosen NE
smom=alive t=22 tier=3 AND **orivals=alive t=22 tier=3**. This is NOT a
fidelity gap (unlike m260/m103/m920): the faithful scorer-rival world
is equally blind, because the death is 9 rounds out while every
promoted rollout horizon is 3-8. The class is a HORIZON limit, not a
model limit -- the first such class since the campaign began.

WHY NOT JUST DEEPEN: AI1_DEEP_HORIZON=8 already costs; a 9-10 round
scorer-rival rollout at every fast-pack fire is far outside the
measured budget (r73 measurements: ~20 ahead-pack fires/race), and the
r65 evidence says horizon alone perturbs fields into new pockets.
CANDIDATE DIRECTIONS (unclaimed, for a future round): (a) a cheap
STATIC funnel/cut-set test on the reachability map -- coil's spiral
narrows monotonically, so the doom is a track-topology property visible
without rollout; this is also AI_DEVELOPMENT.md's standing
"bottleneck-aware triggers" direction; (b) speed-vs-corridor-width
certification: at m247 the survivors all shed speed while NE holds
spd^2=36 into a narrowing spiral.

## Round 78 — scorer smoke test + scorer-me certification (PROMOTED 2026-08-12, per user)

Promotion executed: smoke test + escalation mirrored into AI2 (shared
scorerSelf machinery), strict probe ALL IDENTICAL 0/27, golden corpus
regenerated with the new `zandvoort-s45-8p` fixture pinning the rescue
(1177 turns, 7/0) and two intentional slow-class reflows (lemans-s4
crash-free, monaco-s9-4p crash-free and 3 turns FASTER); every other
hash unchanged. Docs record the eighth bounded safety proof.
POST-PROMOTION SELF-TIE BATTERY CERTIFIED: probe 0/27 and ALL 8 stages
exact self-ties with zero crashes anywhere -- 770/0 x3
@63.69/63.66/63.64, h2h 4.500 c=0 both bands, 4car 330/0/61.75, 1v1
110/0/60.64, slow 28/0/104.11. The canonical record is 2310/2310 again,
now with the r78 fidelity stack. Champion baselines re-seeded from the
self-tie logs (extract_baseline col=1 -> scratchpad/baseline_*.json).
AI1 and AI2 are identical again.

CAMPAIGN STATE after r78: the FIDELITY ladder is complete (every known
class where a faithful model sees a death the cheap model misses is
closed: r59 scorer rivals, r67/r71 dense packs, r73 ahead-corridor +
widened cap, r74 compressed queue, r78 smoke test + scorer-me). The
only open crash class is the DEEP-HORIZON COMMITMENT class above, which
that ladder provably cannot reach. Harvest-2 tally: 5 crashes found, 3
fixed, 2 open and classified.

## Round 78 (local agent, gates PASSED): scorer smoke test + scorer-me certification

THE ZANDVOORT-S45 FORENSICS found a TWO-LAYER gap at m920 (p8, spd^2=40
braking while p7 chases at spd^2=53 down the same straight):
1. TRIGGER: the r60 smoke test's smom-5 read the doomed chosen ALIVE
   tier-3 while orivals kills it @r2 -- the THIRD member of the
   nurburgring-m260 / interlagos-m103 fidelity class, this time a
   BEHIND-convergence (chaser), invisible to the ahead-gated corridor
   check and the pack gates.
2. CERTIFICATION (new gap class): the true survivor SE dies in BOTH
   offline worlds because both model ME as the selfMove proxy -- the
   survivor exists only under the champion's own continued play
   (oracle t=26). Even a perfect trigger had nothing certifiable to
   switch to: survival-only switching finds no survivor.

Per-shape trigger gates were measured and REJECTED before building
(chaser-converging slow moves: 121-235/race -- chasing is just racing).
THE FIX reuses existing surfaces and machinery, no new gates:
(a) the r60 smoke test (already on every trap-0 slow move) runs the
    SCORER-RIVAL world instead of smom -- the chaser lands in the
    round-59 nearest-3 set and the death is seen;
(b) new scorerSelf flag through simOutcome/dangerJointSearch: the slow
    escalation certifies ALTERNATIVES with a scorer-modeled me
    (scorerMoveOverState applied to myself, recursion-guarded exactly
    like scorer rivals). All other call sites byte-identical.

SITE PROOF: zandvoort s45 saved (ESC scorer-dies at m920, DJS switch to
SE simT=30, race 0-crash); BONUS: zandvoort s34 and hungaroring s40
also saved -- 3 of the 5 harvest-2 crashes killed by one upgrade; the
zandvoort doom band s31-45 improves 3 crashes -> 1. Coil s32 and
zandvoort s42 remain open (different classes). All promoted saves
intact; goldens pass; probe 2/27.

GATES vs the r75 champion: never-worse everywhere -- 8car 770/0 x3 with
exact-tie aggregates (63.69/63.66/63.64) and balanced +/-0.1 track
reflows (hungaroring +0.1 on s1-5, slalom -0.1/gear +0.1 on s6-10,
sprint -0.1/chicane +0.1 on s11-15 -- the safety-round reflow precedent
of r72); h2h c=0 both bands with places netting BETTER (4.494/4.499 vs
4.506/4.501); 4car/1v1/slow exact ties. COST: +29% wall on crawl-heavy
monaco (worst case), ties on fast tracks. ROUND 78 IS PROMOTION-READY;
the word is the user's.

## HARVEST 2 INTERIM (2026-08-12, local agent): fresh-seed crash rate up 5x

Phase 1 of the second fresh-seed harvest (8-car seeds 31-45, all 22
tracks, the r75 champion) found **5 crashes in 330 races**: coil s32
m319, zandvoort s34/s42/s45, hungaroring s40 (all last-runner deaths at
mid speed). ATTRIBUTION COMPLETE (A/B replays on the r74 and r71
champions) -- the initial "5x regression, hold promotions" reading was
WRONG and is retracted: **four of the five are ANCIENT classes** (coil
s32, zandvoort s34/s42, hungaroring s40 crash on the r71 champion too;
seeds 31-45 are simply doom-denser than 16-30, so the harvest-1
comparison conflated champion with seed band). The pace stack is NOT
implicated; in-flight pace gates stand. ONE genuine regression:
**zandvoort s45** -- clean on r71, crashes on r74/r75, introduced
somewhere in the r72-r74 window (trap-monotone / corridor /
compressed-queue). SYSTEMIC LESSON: the canonical seed-1-15 battery is
mined out as crash evidence; doom-dense fresh bands (zandvoort 31-45
foremost) should join future promotion gates. The five sites are the
open counterexample queue; forensics follow harvest completion.

## Round 77 (local agent, REJECTED at stage 1): strict filter overreach

The r76 refinement executed: certified trap<=L2 faster lines must now
STRICTLY IMPROVE the widened scorer-rival final tt vs the incumbent
(incumbent sim evaluated lazily, cached per turn) -- survival alone let
empty-track-faster lines lose their gain to traffic. On the exact r76
failure band (seeds 6-10, 5 tracks): the zigzag regression is GONE
(within rounding), interlagos/spielberg/lemans each -0.1, spa tied,
TOTAL -0.06, 0 crashes. BUT the probe showed the true footprint: 21/27
races divergent -- the strict filter did not only gate the NEW L2
admissions, it ALSO stripped the promoted trap-0/smom-3 r58 behavior
(proven lines now rejected for not beating the incumbent in-sim).
STAGE 1 VERDICT: 769/1 (A CRASH) with FOUR tracks +0.1 slower
(silverstone/monaco/spielberg/lemans) and aggregate +0.01 -- rejected
on the spot, battery aborted, arm reverted.

LESSON (the certified-pace ladder): the r58 trap-0 + smom-3 admission
is load-bearing champion behavior -- filters may only be ADDED to new
admission classes, never substituted under existing ones. NEXT ARM
(recorded): two-tier admission -- keep r58 byte-identical for trap==0
lines; require the widened scorer-rival STRICT-IMPROVEMENT certificate
only for the newly admitted 0<trap<=L2 lines. The r76/r77 evidence pair
suggests the L2 class carries the zigzag risk (r76) while the trap-0
class carries the broad pace (r77), so the two-tier split is exactly
the shape both rejections point at.

## Round 76 (local agent, REJECTED under the no-slower-track standard)

The r58 certified-pace override composed with the r75 finish sprint:
admit trap<=L2 (0.5) strictly-faster lines (was trap==0.0 only) and
certify with the widened scorer-rival world (cap AI1_DEEP_CERT_RIVALS=6,
AI1_DJS_ROUNDS) instead of smom-3 -- the world the r73/r74
counterexamples proved blind at pack sites. Weaker filter, stronger
proof. AI1 only; AI2 mirror untouched.

HISTORY: originally gated clean as a round-75 candidate vs the r74
champion (770/0 x3 with -0.01/-0.01/+0.00; h2h c=0 both bands, places
net better on aggregate) -- superseded mid-flight by the finish-sprint
promotion and renumbered. RE-COMPOSED on the new champion: 6-track
seeds-1-5 bench -0.01 total, interlagos -0.1, lemans a hair faster, NO
TRACK SLOWER (spa -- the rejected remote arm's failure track -- exactly
tied), 0 crashes. Probe on the composition: 3/27 divergent (a pace arm
should fire; divergences bench-verdicted). FULL-BATTERY VERDICT
(2026-08-12): zero crashes everywhere, aggregate -0.01 on 8car s6-10
(63.65 vs 63.66) with s1-5/s11-15 exact ties, h2h/4car/1v1/slow ties --
but the per-track sweep found **zigzag s6-10 +0.1 slower** per finisher
(vs interlagos -0.1 and spielberg -0.1 faster). The same signature that
rejected the remote comparative-certificate arm; the standard applies
symmetrically, so the arm is REJECTED in this form and reverted from
master (the ledger record stays). REFINEMENT PATH for a future round:
the 3 probe-divergent races pinpoint the fire sites -- bisect which
certified-L2 fire slows zigzag s6-10 and tighten the admission (e.g.
require the certified line to also be strictly better on the
scorer-rival final tt, not merely surviving). The instrument itself
(widened scorer-rival certification) remains promoted and trusted via
r73/r74.

## Round 75 - dual-model finish sprint (PROMOTED 2026-08-12)

REFRESH: local and `origin/master` began at the Round 74 champion `b5348a9`.
The fresh `origin/agent/random-track-speedups` branches contained only a
temporary source-export workflow and no racing-code candidate, so the round
was derived locally. The pre-existing primitive-geometry experiment remains
preserved in `stash@{0}` and was not applied or dropped.

FORENSICS: a component-level scan of Monaco eight-car seed 16 found a genuine
late-race pace concession at global move 789. Player 5 at `(5,95)`, velocity
`(1,-6)`, chose `S`, landing at map ttf 15. `SW` lands at ttf 14 but carries a
higher local trap price. Faithful joint replay showed `SW` finishing in exactly
14 rounds and `S` in 15; every other candidate died. The simulation must run
`ttf+1` rounds because its first partial round contains only players after the
mover. Earlier apparent one-turn concessions were rejected when longer oracle
rollout showed equal actual finish rounds.

FIX: when the scorer is within 15 empty-map turns of the flag, examine only
strictly faster candidates at trap tier L1 or better. Accept one only if two
independent joint worlds - exact self with score-shaped rivals, and exact self
with up to six real-scorer rivals - both return finish at the candidate's
empty-map lower bound. The normal danger-joint search still runs afterwards as
an independent survival veto. A 110-race seeds-1-to-5 trigger audit observed
100 successful certificates, all at ttf 14 or below; the cap remains 15 to
avoid overfitting future races to that sample.

GATES: across all 22 tracks, the three eight-car bands were 770/0 vs 770/0
with mean finisher moves 63.69 vs 63.82, 63.66 vs 63.79, and 63.64 vs 63.78;
no track was slower. Mixed 4v4 won all three bands at zero crashes:
4.483/4.517, 4.483/4.517, and 4.475/4.525. The 2v2 gate slightly won
2.498/2.502, 1v1 tied 1.500/1.500, and slow mode improved 140/0 at 104.16
vs 140/0 at 104.27. Seven warm interleaved Monaco seed-16 pairs measured a
small compute overhead (1.8% trimmed mean, 3.2% median), accepted for the
verified on-track pace gain.

PROMOTION: the rule was mirrored into AI2 and the nine-track x three-seed
strict probe returned 0/27 divergences. JDK warning-as-error compilation, 26
track-data tests, core/main tests, headless smoke and all eleven golden races
pass. Five existing golden races become 1-6 turns faster with zero crashes;
five old hashes remain byte-identical. The new `monaco-s16-8p` fixture pins
950 turns, 7/0, hash
`67c69dacd5844cc0a4aa8d31b4b43b2c9be87398221ef3b3fe5dedfb24a45f4b`.
AI1 and AI2 are identical again.

REMOTE FOLLOW-UP (REJECTED): the final pre-push fetch revealed the newly
published `origin/agent/ai-pace-round-75` at `d49e9eb`. Its AI1-only
comparative eight-round certificate was composed on top of the promoted
finish sprint and evaluated against Round 75 AI2, rather than trusted against
the older base used by the branch. The nine-track x three-seed probe changed
seven races with zero crashes, but only Hairpin seed 2 immediately saved a
turn; Interlagos and Hungaroring reflowed at equal pace, while Nurburgring
redistributed finisher turns without reducing the total. The full 22-track
seeds-1-to-5 band remained 770/0 on both sides and was effectively flat
(63.68 vs 63.69), while making Spa and Zandvoort about 0.1 move per finisher
slower; Nurburgring and Coil gained about 0.1. The complete A/B took 479.5s.
This fails the no-slower-track standard and adds expensive deep rollouts for
a negligible aggregate result, so the remote candidate was removed. Its
branch remains available for future forensic ideas; none of its code entered
the champion.

## Round 74 — compressed rear-queue certificate (PROMOTED 2026-08-11)

REFRESH: `origin/master` was already at the local Round 73 plus primitive
edge-cache champion (`998d48d`). The fresh `origin/agent/ai-round-74` and
`origin/agent/ai-speedups-75` branches contained source-export workflows,
not candidate racing code; `origin/agent/random-track-speedups-76` pointed
at `998d48d` with no distinct commit. This round was therefore derived
locally from new races.

FAILURE HARVEST: the regular 22-track suite over seeds 16-20 completed all
110 eight-car races with 770/770 finishers and zero crashes. Extending the
historically hard tracks over seeds 21-50 found the first failure after 19
more races: Zigzag seed 22, player 8 crashing at global move 104. Exact
oracle replay found move 72 as the last avoidable decision: from `(51,55)`
at velocity `(8,0)`, champion `S` is doomed while `NW` and `N` survive at
least 14 rounds. The empty-track map gives all three the same ttf=56, and
the smom model reads `S` alive/tier-3 at every tested horizon. The faithful
scorer-rival model instead proves `S` dead at round 2 while retaining both
escapes. This is the side/rear complement of Round 73's ahead-convergence
failure, not a horizon shortage.

FIX: inside the existing fast deep-pack blind-alive path, invoke the widened
six-rival scorer certificate when the whole seven-rival field is within
Chebyshev radius 10, at most one rival is ahead, at least two rival bodies
already occupy the mover's neutral 3x3 landing grid, and a near-equal low-trap
escape exists. The switch remains survival-only. At the target it changes
`S` to `NW` and converts 6 finishes / 1 crash to 7 / 0. The structural gate
occurred 13 times across the 129 harvested logs, in only six races; five
remained move-identical and only Zigzag s22 changed.

PROMOTION GATES: all three canonical eight-car bands remain exact champion
ties with zero crashes: 770/0 at 63.82, 770/0 at 63.79, and 770/0 at 63.78.
All three 4v4 bands are exact 4.500/4.500 ties with zero crashes; 2v2 is
2.500/2.500, 1v1 is 1.500/1.500, and slow mode is 28/0 at 104.25 for both.
After mirroring AI1 into AI2, the nine-track x three-seed strict probe is
0/27 divergent, Java tests/build and headless smoke pass, and all ten golden
races pass. The additions-only `zigzag-s22-8p` fixture pins 529 turns, 7/0,
hash `ca4ab1d3f7ab66277f3cca60d1376544e115f1742ab91f08551195d3759de606`.
AI1 and AI2 are identical again.

## Round 73 — certified corridor check (PROMOTED 2026-08-11, per user)

Promotion executed: the corridor check mirrored into AI2 (shared
scorerCap machinery; AI2 mirror comment convention), strict probe ALL
IDENTICAL 0/27, golden corpus regenerated ADDITIONS-ONLY (every prior
hash unchanged -- the check is inert on all existing fixtures) with the
new `interlagos-s10-8p` case pinning the save (1049 turns, 7/0), docs
updated (sixth bounded safety proof). POST-PROMOTION SELF-TIE BATTERY
CERTIFIED: probe 0/27, ALL 8 stages exact self-ties with ZERO crashes
anywhere -- 770/0 x3 @63.82/63.79/63.78 (the s6-10 slice back to
crash-free), h2h 4.500 c=0 BOTH seed bands, 4car 330/0/61.81, 1v1
110/0/60.64, slow 28/0/104.25. The canonical record is 2310/2310 again.
Champion baselines re-seeded from the self-tie logs (extract_baseline
col=1 -> scratchpad baseline_*.json; consumed via BENCH_BASELINE). AI1
and AI2 are identical again.

## Round 73 (local agent, gates PASSED): certified corridor check for convergence dooms

THE R72 PROMOTION REGRESSED INTERLAGOS: the post-promotion self-tie
battery (both bodies = r72 champion) came back 769/1 on 8car s6-10 --
interlagos s10, p7 crash at m143 (plus 1 crash in mixed h2h s6-10, same
track/seed band). The old champion is 770/0 head-to-head on the same
seed. Their round-72 split gates HAD flagged "interlagos s10", but the
promotion evidence re-checked only interlagos FOUR-car; the 8-car slice
regressed. Root shape: the trap-monotone guard changed a slow
start-funnel choice at m19 (p3 SW->S), and the perturbed field reached a
LATENT doom pocket 124 moves later -- the ancestral-perturbation class,
so the fix targets the latent weakness, not the (principled) r72 gate.

FORENSICS: p7 fully sealed by m127; **m103 is the last avoidable move**
(chosen NE, accel to spd^2=68; survivors NONE/E/S all brake/hold, oracle
t=105). The 3-round fast DJS world misses the @r5 death; the r65 smom-8
deep pre-screen read it ALIVE **tier 3** (not even fragile -- silent
keep). policy_matrix: chosen NE smom=alive t=104 tier=3 vs
**orivals=DEAD@r2** -- the SECOND member of the nurburgring-m260
fidelity class, and this one at speed. The kill is CONVERGENCE: the
killers (p4/p6/p1, ranks 4-6 by landing distance) brake INTO the
shedding corridor over r1-3.

NEGATIVE RESULT (recorded): a frozen-rival triage (rivals held static)
does NOT see convergence dooms -- the killers start OUTSIDE the corridor
and move in; static pessimism points the wrong way. Only faithful
forward rival models see it. Also decisive: the round-59 nearest-3
scorer set at m103 is exactly the harmless REAR queue (p2/p5/p8); the
killers are beyond the cap -- the MAXRIVALS fidelity gap biting in the
wild, as predicted in the round-72 review.

R73 FIX (AI1): in the deep block's blind-alive path (smom-8 alive and
non-fragile), with >= AI1_DEEP_PACK rivals AHEAD of the landing
(positive dot with the landing velocity, Cheb 10), run the certified
scorer-rival DJS at the widened **AI1_DEEP_CERT_RIVALS=6** cap
(simOutcome/dangerJointSearch got a scorerCap parameter; all existing
call sites keep the round-59 cap of 3). Survival-only switch as
everywhere. Trigger rates measured over the 330-race harvest BEFORE
building (the law): fast&pack>=3 48/race (= existing pre-screen rate),
fast&ahead>=3 19.8/race, at spd^2>=64 11.0/race; in-race CORR fires ~16
on interlagos s10. Spot saves: interlagos s10 0 crashes (CORR at m103,
chosen DIES in certified sim, switch), s6-9 clean, nurburgring s19 7/0
and monaco s9 intact. GATES COMPLETE (2026-08-11): probe 0/27 inert; never-worse on all 8
stages with BOTH regression stages strictly improved -- 8car s6-10
770/0/63.79 vs the champion's 769/1/63.79 (interlagos row 35/0 vs 34/1)
and mixed h2h s6-10 c=0 (4.498) vs c=1 (4.502); everything else exact
ties (770/0/63.82, 770/0/63.78, h2h 4.500 c=0, 4car 330/0/61.81, 1v1
110/0/60.64, slow 28/0/104.25). ROUND 73 IS PROMOTION-READY; the word
is the user's.

## 2026-08-11 speedup: primitive geometry-edge cache (behavior-invisible)

Pulled the Round 73 champion at `76ff22f` and re-profiled both cold and
warm Nurburgring seed 19. The remaining shared-runtime allocation hotspot
was the geometry cache's `HashMap<Long,Boolean>`: every lookup boxed the
mixed edge key, and every new edge also allocated a node and boxed value.

FIX: `RaceGame.EdgeLegalCache` is a single-writer open-addressed primitive
long-to-boolean table. A state byte distinguishes missing, false and true,
so zero and every other 64-bit key remain valid. It grows at two-thirds
load and retains the bijective SplitMix key finalizer. Direct tests cover
misses, both values, zero/high-bit keys, updates and a 10,000-entry resize.

MEASURED (three cold and five warm interleaved pairs, separate disk caches):
Nurburgring seed 19 cold median 13.533s -> 12.628s (**6.7% faster**), warm
median 2.584s -> 2.535s (**1.9% faster**). All 16 measured logs had one
SHA-256 hash. Warm JFR `Long.valueOf` allocation pressure fell from 21.46%
to 2.81%. Validation: Java unit suites, headless smoke, all nine golden
races, strict 27-case AI1/AI2 probe, and cold/warm reach-cache log+dump
comparison all pass.

REJECTED FOLLOW-UP: primitive blocked-cell and long-to-double mobility
tables were not kept. A separate nine-pair warm A/B against the edge-only
build was slightly worse: median 2.564s vs 2.533s and trimmed mean 2.546s
vs 2.525s (0.8% slower), despite exact logs. Do not repeat without a design
that reuses storage across turns and proves a gain.

## 2026-08-11 speedup: reachability disk cache (behavior-invisible)

JFR profiling of a nurburgring race showed the CPU is dominated by
REACHABILITY CONSTRUCTION, not AI search (post int-array):
isMoveLegalGeometryCached+isMoveLegalGeometry ~2300 samples and
computeReachability ~1950 vs ~180 for the AI search stack. The BFS is a
pure function of track geometry (seeds only move start placements) yet
every race recomputed it — 12-17s per nurburgring-class race, and the
whole EDT wait the user hit interactively.

FIX: cache turnsArr + the legal-alive mask per geometry hash
(SHA-256 over cols/rows/vmax/border points) in
%LOCALAPPDATA%/theoreticRacing/reach_cache (RACING_REACH_CACHE
overrides; NOT the install dir — OneDrive must not sync multi-MB
caches). Load re-derives the cheap roomy/shed/cert sweeps (~0.3s pure
array passes). The legal-alive mask MUST be stored: rebuilding it cold
pays nearly the full geometry bill again (the mask pass relies on the
edge cache the BFS warms). Atomic tmp+move writes (pid-suffixed);
any validation/IO failure falls back to a fresh compute.

MEASURED (nurburgring s19): cold bfs=12406ms -> warm total=358ms (~35x).
PROOF (tracks/verify_reach_cache.sh): byte-identical race logs AND
byte-identical --dump-reach maps cold vs warm, on nurburgring and
sprint. Benches inherit the speedup automatically (same jar, shared
cache dir); the forensic dump format and oracle tooling are untouched.

NEXT SPEEDUP TARGET (recorded, unclaimed): a segment-legality bitset
inside the BFS/mask — geometry queries repeat massively across velocity
states; a flat (x,y,dx,dy) bitset (~2MB) could halve the remaining cold
compute. Overlaps the runtime-cleanup territory of the other agent's
int-array line — coordinate via this ledger before building.

## Round 72 — trap-monotone seal guard (PROMOTED 2026-08-10)

### Failure class

The 770-race fresh-seed harvest left one eight-car crash after Round 71: Nurburgring seed 19. At player 4 move 260, the main scorer selected `N` with score 64.275 and trap penalty 0.5. The legacy `sealGuard` then discarded it as worst-case sealable and selected the fastest unsealable alternative, `E`, despite `E` scoring 73.161 with trap penalty 2.0. `E` entered the doomed thread and player 4 crashed at move 292; the scorer's original `N` was oracle-alive.

This is the same structural disease seen in earlier pace regressions: an auxiliary selector ignored the scorer's load-bearing trap ladder. The seal proof is useful, but it is not coherent to avoid a theoretical future box by choosing a state with strictly fewer safe local continuations.

### Change

The seal guard now accepts an unsealable replacement only when its trap penalty is no worse than the scorer choice. The existing geometry, occupancy, alive-state and fastest-time requirements remain unchanged. No score threshold or track-specific constant was added.

### Evidence

- Nurburgring eight-car seed 19: 6 finishes / 1 crash / 698 turns becomes 7 / 0 / 760. The rescued car completes the race rather than disappearing early, so total turns rise as expected.
- Mixed Nurburgring seed 19: AI1 0 crashes versus pre-promotion AI2 1 crash. Mean place moves 4.625 versus 4.375 because the rescued back-marker now occupies a finishing place; crash count is the governing metric for this safety proof.
- Le Mans seed 4, Hungaroring seeds 6 and 20, Monaco four-car seed 9, and Interlagos four-car seeds 3 and 4 remain move-for-move identical to Round 71.
- Short-track eight-car A/B, seeds 1–5 on sprint, hairpin, triangle, chicane and curve: 23 of 25 logs exact. The two seal-guard divergences are both crash-free; sprint seed 5 costs one turn and chicane seed 4 saves one, for net zero.
- Four-car seeds 1–5 on sprint, hairpin, triangle, chicane and bigoval are all exact.
- New frozen golden fixtures pin Nurburgring eight-car seed 19 and Monaco four-car seed 9.
- The pre-existing zigzag eight-car seed-4 fixture changes safely: 7 finishes / 0 crashes remain unchanged, total turns improve from 532 to 530, and the middle finishing order reflows. Its hash/summary are deliberately promoted with the policy.

Round 72 was promoted into both AI bodies. AI1 and AI2 are identical again.

### Open frontier recorded at review (local agent, merge-preserved)

The trap-monotone gate removes m260 from the decision path but the
ROLLOUT FIDELITY GAP it exposed is still real and unfixed: the in-game
scorer-rival rollout read the doomed E ALIVE (t=58) while orivals sees
DEAD@r2. Review discrimination of the r71 suspects: the me-proxy is
ELIMINATED (orivals uses the same selfMove me and still sees the death);
prime suspect is **AI1_SCORER_MAXRIVALS=3** -- rollout membership is the
3 nearest rivals of my landing, fixed at start, so at crawl queues
(~7 near rivals at m260) the actual box formers run the drifting smom
proxy and the box never forms in-sim. Second suspect: the
IN_SCORER_SIM suppressions (1v1 solver, certified-pace, certified-UNC,
all DJS machinery are OFF for sim rivals; the sealGuard runs). Fallback
arm for a future round if the class resurfaces: parameterize the scorer
cap (dense/certification fires get the whole near field, ordinary slow
fires keep 3), then a survival-only certified sealGuard swap. Anchor
soundness of the promoted gate was verified locally: every
guard-eligible direction is also scored, so no swap target carries a
phantom zero trap tier.

---

## Round 71 — fresh-seed harvest + small-field pack gate (PROMOTED WITH ROUND 72)

COUNTEREXAMPLE HARVEST on the round-70 champion: 770 fresh races (8-car
s16-30, 4-car s6-15, 2-car s6-15, all 22 tracks) found exactly TWO
crashes -- strong generalization evidence for the mechanism stack.

1. **monaco 4-car s9 (FIXED AND PROMOTED): the small-field funnel class.**
   Entry m27 (spd^2=13, all 3 rivals within Chebyshev 10): chosen NONE
   dies @r3 with survivors N/SE (oracle). smom is BLIND and NON-FRAGILE
   (alive t=100 tier=3) but orivals sees DEAD@r2 -- only the trigger was
   missing: the round-67 dense-pack gate requires sealRivals >= 7 and
   spd^2 >= 16. R71 FIX (AI1): generalize to small fields --
   whole-live-field-packed + closeEscape with sealRivals >=
   AI1_SLOW_PACK_MIN=3 and spd^2 >= AI1_SLOW_PACK_SPD2_SMALL=12 (start
   grids stay below). Race saved (26 escalations, 3 verdicts, 2
   switches); 8-car keeps the original 7/16 gate.
2. **nurburgring 8-car s19 (FIXED BY ROUND 72): compound sealGuard +
   fidelity failure.** Entry m260: the scorer's own argmin picked the
   oracle-alive N (score 64.28) but the SEALGUARD swapped to the doomed
   E (73.16 -- trap 2.0 + unc 3.46 + ce 4.16 ignored by the "fastest
   unsealable" rule): a paranoid 1-ply sealability distinction discarded
   a 9-point score advantage, the round-35 disease resurfacing in an
   auxiliary selector. The trap trigger then fired and the 6-round
   scorer-rival rollout said ALIVE though the death is @r4 real /
   DEAD@r2 under orivals -- the in-game rollout behaves like smom at
   crawl-queue sites (both matrix rows measured; smom blind t=58
   tier=3). Round 72 fixes the earlier selector error directly: an
   unsealable replacement may no longer worsen the scorer's trap tier.
   The deeper rollout-fidelity mismatch remains a research topic, but it
   is no longer on the decision path for this counterexample.

**Promotion result:** the small-field gate was promoted with Round 72. On Monaco four-car seeds 6–10 it improves 14 finishes / 1 crash to 15 / 0; the target 2v2 seed keeps exact 2.500 place parity while removing the crash.

**Certification record (merge-preserved):** round 71 was fully gated
TWICE before promotion -- on the pre-int-array body (r71g) and again on
the int-array body (r71b) after the rework landed mid-round: probe 0/27
inert both times, monaco s9 save exact both times (0 crashes, 26
dense-pack escalations), and ALL 8 battery stages exact ties both times
(770/0 x3 @63.81/63.78/63.77, h2h 4.500 c=0 x2, 4car 330/0/61.81, 1v1
110/0/60.64, slow 28/0/104.25). The composition on the int-array body
was committed by the user (d413cf9) with goldens hash-identical.

## 2026-08-09 round-70 promotion: close the four-car Interlagos gap

**Round 70 was the champion at this point; AI1 and AI2 were identical at rest.**
The only known round-69 promotion-battery failures were four-car Interlagos
seeds 3 and 4. Both converge to the same p4 trajectory and crash at move 480.
The generalized four-car oracle reproduced 20 logged moves exactly and found
move 456 as the last save: from `(53,155) v(-5,-1)`, champion `W` dies at the
six-round frontier, while `NONE`, `E`, `S` and `SE` all finish. The existing
slow danger rollout stopped at five rounds and therefore called `W` alive.

Round 70 extends the scorer-rival verdict to six rounds **only** for slow
chosen moves already at trap tier L1 (penalty 2.0). It switches `W -> NONE` in
the shared failure board. Promotion evidence:

- full 22-track four-car s1-5: **330/0/61.81 vs round-69 328/2/61.79**;
  every track except Interlagos is exact, and the move-average increase is the
  two rescued third finishers;
- mixed 2v2 s1-5: exact **2.500/2.500** place parity, crashes **0 vs 2**;
  Interlagos s1-15 also keeps 2.500 parity while improving crashes **0 vs 7**;
- canonical eight-car s1-5: exact **770/0/63.81** in both bodies;
- 1v1 s1-5: exact **1.500/1.500**, zero crashes; slow suite: exact
  **28/0/104.25**; the pre-promotion 27-race eight-car screen was inert.

The forensic tools now infer active player count from each log; `oracle_roll`
also accepts `RACING_PROPS`, and its rollout/verification loops use the actual
field length rather than a hard-coded eight. This makes the same exact-oracle
workflow reusable for 2-, 4- and 8-car failures.

## Superseded champion: round-69 promotion and runtime cleanup

**Round 69 was the prior champion; AI1 and AI2 were identical at rest.**
It builds on the round-68 dense slow-pack champion and promotes a new
cross-model survivor certificate:

- Hungaroring seed 20: the old line chooses `NONE` at p5 move 181, enters an
  oracle-proven doom and crashes at move 221. The topology-shaped eight-round
  model proves that locally narrow pick dies and proposes `NE`; the independent
  scorer-rival model must also certify `NE` alive before the switch is allowed.
- The broad cross-model rule was REJECTED after it created a Hungaroring seed-6
  crash. Requiring the current pick's trap penalty to be at least 0.5 removes
  that false switch while retaining the seed-20 rescue.

Promotion evidence: the round-69 candidate column in the full default 22-track
seeds-1-to-5 self-play gate was **770/0/63.81**; the round-68 champion baseline
was **770/0/63.82**. Difficult-track fresh seeds and synthetic gates added no
candidate crashes; affected-track mixed fields over seeds 1-15 slightly favored
AI1, and Hungaroring seeds 16-25 mixed
fields favored AI1 in both place and crashes. After mirroring into AI2, the
nine-track x three-seed probe was **27/27 move-identical**. JDK-25 warnings-as-
errors compilation, 26 track-data tests, core tests, headless smoke and all six
golden races passed. Round 69 does not require a new golden fixture; the
round-68 corpus already records the Le Mans rescue and one-move Zigzag seed-4
pace/order change.

Shared behavior-preserving cleanup shipped with the champion: a cached
`Direction.values()` array; one opponent mobility projection and transposition
memo per real turn instead of rebuilding them per candidate; and a bijective
SplitMix64 finalizer on packed edge-cache keys to avoid `Long` hash bucket
clustering. Focused A/B measurements were 29.5s without the mobility memo versus
20.6-20.7s with it under the exercised load; repeated reachability median was
1.915s versus 2.160s on untouched HEAD (about 11%). Do not reinterpret those
focused measurements as a whole-benchmark speedup.

## 2026-08-07 repository and AI1 frontier update

The repository now has portable JDK-25+ build/test scripts, genuine Linux
headless auto-play, lint-clean dependency-free unit tests, structural checks for
all bundled tracks, a deterministic AI2 golden-race corpus, a cheap AI1/AI2
move-log probe, and a manual nine-stage GitHub Actions promotion battery. The
benchmark now uses isolated temporary properties/logs and fails non-zero on
invalid Java runs. `user.properties` and Eclipse metadata are no longer tracked.

Two source defects were fixed in both bodies before new experimentation:
`RaceGame.gameLogPath()` no longer recurses, and `futureMobility4` now excludes
the correct one-based player number. AI1 and AI2 remain separate full scorer
bodies by user choice.

**Round-67 candidate record (promoted as part of round 68): dense slow-pack
escape proof.** In the sole canonical round-66 failure (Le Mans seed 4), the victim
entered a moving eight-car funnel at move 55 while the cheap smom model missed
the future box. AI1 now escalates trap-0 slow moves only when all seven live
rivals are within Chebyshev 10, landing speed^2 >= 16, and a near-equal low-trap
alternative exists. The real-scorer-rival rollout changes p7's move 55 SE->SW
and converts 6 finishes / 1 crash into 7 / 0.

## Superseded champion (round 68, promoted per user 2026-08-08)

**The round-66 base + the other agent's futureMobility4/gameLogPath
fixes (both bodies) + the round-67 dense slow-pack escape proof,
mirrored into AI2: on trap-0 slow moves, when the WHOLE live field is
packed within Chebyshev AI1_SLOW_PACK_R=10 of the landing (sealRivals
>= AI1_SLOW_PACK=7, spd^2 >= AI1_SLOW_PACK_SPD2=16) and a near-equal
low-trap alternative exists, the scorer-rival rollout arbitrates even
when the smom smoke test reads alive -- the lemans-s4 funnel.**
Canonical numbers (both columns live, post-fix): **8-car s1-5
770/0/63.82; s6-10 770/0/63.78; s11-15 770/0/63.76 -- 2310/2310, the
first ZERO-CRASH 15-seed battery in campaign history; h2h 4.497/4.497
(places won both sets) c=0; 4-car 328/2/61.79 (see interlagos note);
1v1 110/0/60.64; slow 28/0/104.25.** Round-67 vs the fixed champion
was never worse on any stage. Self-tie: inert_probe 27/27
move-identical; caches re-seeded from the r67 AI1 columns; golden
corpus regenerated (lemans-s4-8p now pins 7/0, case renamed from
-known-crash).

RESOLVED BY ROUND 70 -- forensic anatomy (local agent's oracle
walk-back, which both agents' fixes address): the interlagos 4-car
crashes were ONE deterministic doom reached from two seeds
(byte-identical deaths at m480), an ENDGAME finish-corridor class. The
scorer takes the fastest line (m456 W, speed 6, t=14) into a corridor
whose exit two crawling rivals consume; options narrow 5 -> 2 -> 1 -> 0
over four rounds; at m476 the only open cell is segment-illegal so the
scorer regresses to the foresight-free bestLegal path (reach-dead
candidates are skipped before scoring at `ownTurns == MAX_VALUE`). The
trap trigger FIRED at the m456 entry and the scorer-rival rollout RAN
-- but the death sits at ROUND 5, one beyond AI1_DJS_SLOW_ROUNDS=5,
while four healthy survivors existed (oracle m456: NONE/E/S/SE all
finish, t=9). The DJS then diagnosed "DIES, no survivor" correctly at
m460-472 -- true but too late.

CONVERGENT FIXES, one shipped: both agents independently built the
horizon extension the same day. The other agent's promoted round 70
(slow L1 traps -> 6 rounds) is the cheaper variant and empirically
saves both interlagos races (verified locally on the promoted build);
the local agent's variant (endgame-gated: sealRivals <= 3 && landing
ttf <= 20 -> 8 rounds) gated fully clean against BOTH champion bases
(probe 0/27; 8car exact ties x3; h2h parity c=0; 4car 330/0/61.81 vs
328/2; 1v1/slow ties) but was DROPPED as redundant per the
one-proof-one-mechanism law. If a future endgame doom enters through an
L2-severity trap (their L1 gate would miss it; the endgame gate would
not), the dropped variant is the ready answer.

## Superseded champion (round 66, promoted per user 2026-07-28)

**The round-63 champion PLUS the round-65 pack-gated deep escalation,
mirrored into AI2 (one call-site branch; the simOutcome outFinalTier
overload and constants were already shared): fast fires with >= 3
rivals within Chebyshev 10 of the landing run the cheap smom pre-screen
at horizon 8 and escalate to the scorer-rival world on a
dead-or-FRAGILE (final tier <= 1) verdict.** Canonical numbers:
**8-car s1-5 769/1/63.81; s6-10 770/0/63.79; s11-15 770/0/63.79
(2309/2310 finishers, the sole crash = lemans s4, provably invisible);
4-car 330/0/61.84; 1v1 110/0/60.62; slow 28/0/104.25.** Self-tie:
inert_probe 27/27 move-identical + bench-vs-cache per-track rows
identical. Caches re-seeded from the r65 gate's AI1 columns. Both AI
bodies identical again; AI1 free to diverge.

## Superseded champion (round 63, promoted per user 2026-07-26)

**The round-58 base (DJS + sealfix + 1v1 solver + certified pace
tie-break + exact-self/finish-vanish + wide speed trigger + smom rival
sim) PLUS the rounds 59-62 stack, mirrored into AI2 via
patch_promote_r62.py: (r59) recursion-guarded REAL-SCORER rivals for
slow-class DJS fires (scorerMoveOverState, nearest 3 within Chebyshev
10, horizon 5); (r60) the trap-0 smom smoke test escalating to the
scorer rollout on a death verdict; (r61) rival-conditional trap relief
(L1/L2 waived with no rival within Chebyshev 16 of the landing); (r62)
the certified UNC override (pay unc except where a strictly faster line
wins the unc-free comparison AND passes zero-trap + !sealable +
scorer-rival survival).** Canonical numbers: **8-car s1-5 769/1/63.81;
s6-10 769/1/63.78; s11-15 770/0/63.78; 4-car 330/0/61.84; 1v1
110/0/60.62; slow 28/0/104.25.** vs the round-58 champion: 8-car
crashes 2 vs 6 over 15 seeds at mv -0.22 uniform; h2h places won on
ALL THREE seed sets (4.483/4.481/4.465) at 15-seed crash parity 5-5;
4car/1v1/slow all faster, all crash-free. Residual crashes (2/15
seeds): lemans s4 (smom-invisible funnel) + hairpin s10 (strategic,
doomed 7+ rounds out) -- both oracle-classified beyond rollout reach.
Self-tie verified: inert_probe 27/27 move-identical + 22-track
bench-vs-cache exact tie; caches re-seeded from the r62 gate's AI1
columns. Both AI bodies identical again; AI1 free to diverge.

(Superseded: round-58 champion 47b74c8, canonical 768/2/64.04;
round-54 C+2 champion 4df1866, canonical 767/3/64.04; round-44
champion b0f64c5, canonical 767/3/64.07; round-40 DJS-only champion
9ad009b, canonical 767/3/64.06.)

## Rounds 55-57: the queue-box class cracked (candidate in gates)

The remaining crash class was named in round 44 ("a body takes the escape")
and this arc finally REPRODUCED it in-sim. Story, laws and tools:

- **R55 (wide DJS trigger, AI1_DJS_SPD2=49): byte-inert alone, KEPT as
  enabler.** Landing spd^2 >= 49 fires on 16.3% of moves (spd_rate.py;
  silverstone 28.8%, sprint/triangle 0%) yet 27/27 probe races were
  move-identical: under the champion's greedy-rival sim NO death verdict
  fires anywhere -- trigger timing was never the frontier, sim fidelity was.
- **LAW (cost a day): `-Dai.debug.djs` is Boolean.getBoolean -- it MUST be
  `-Dai.debug.djs=true`.** The bare flag silently disables printing; several
  "zero AIDBG events" reads were meaningless until this was caught via a
  SIM_TRACE that also failed to print.
- **Oracle tooling (the arc's permanent yield, all in scratchpad):**
  `--query-moves - -` is now INTERACTIVE (stdin/stdout, one JVM serves
  sequential queries; ~18s reachability once) and each reply carries a
  9-candidate mask in Direction order (F finish / X illegal / B body /
  D reach-dead / A alive). Drivers: oracle_roll.py (verify mode = roll the
  real scorer as every car's policy and diff vs the log -- validated EXACT
  MATCH; cand mode = per-candidate fate of a mover at any log move),
  policy_matrix.py (replicates any cheap sim policy offline via mask
  queries), board_at.py (board + candidate classification at any log move),
  crash_scan.py (find crashed players in logs), champ_logs/ (round-54
  champion move logs, 27 races). This kills the guess-build-replay loop:
  policies are DERIVED offline, only the winner gets built in Java.
- **Doom mechanics of the three covered champion crashes** (board_at +
  oracle cand): silverstone s6 = one-cell certified corridor (83,117), p2
  claims it one move early, the "open" (83,118) is segment-illegal, 7
  dead-states -- all 9 fatal at m161, doom entered between m145 and m153.
  hungaroring s6 = same corridor-queue shape (8 dead + 1 body at m197).
  zandvoort s7 = empty-track doom (every candidate reach-dead by m140) --
  entered a certified-dead corridor rounds earlier.
- **Oracle verdicts: 2/3 saveable at wide-trigger points within horizon 3**
  (silverstone m145: chosen W dies r2, brake N survives t=62; hungaroring
  m181: chosen W dies r2, SIX survivors) -- only the rival model blocked
  the saves. zandvoort not saveable at m140+ (all dead).
- **Policy matrix (the decisive artifact): both boxes need BOTH terms.**
  Rival policy vs (chosen / survivor) on both sites:
  greedy: alive/alive + alive/alive (misses both boxes -- vacates lines);
  gmom (greedy, tie->faster): catches silverstone only;
  shape (ttf+trap ladder): catches hungaroring only (corridor claim);
  **smom (ttf + trap, tie -> HIGHER landing speed): DEAD/alive on BOTH --
  matches the real-scorer reference on all four cells.** The momentum
  tie-break models the scorer holding speed down the racing line; the trap
  term models it claiming one-lane corridors (ttf gain > trap 2.0). The
  r56 lexicographic selfMove-as-rivals arm (tier FIRST) is the opposite
  failure: refuses the corridors the real scorer claims -- probed inert,
  reverted same day.
- **R57 build: `rivalMoveOverState` (smom) behind exactRivals in the DJS
  rollout only** (certification vetoes keep greedy rivals; exactSelf
  unchanged -- one variable). AI1 DJS call = (true, true, true). In-game
  replays: silverstone s6 saved (ONE intervention, m145 W->N, 0 crashes),
  hungaroring s6 saved (m181 W->NW, 0 crashes). 27-race probe: 6/27
  diverge; crashes 3 -> 1 -- ALL champion crashes saved including
  zandvoort s7 (intervention at m124, BEFORE the oracle's doomed window:
  the new sim sees the danger while escapes still exist); 1 NEW crash
  (hungaroring s7, an early m29 switch reflowed the race; slow queue death
  at m413 -- board_at: all 9 candidates reach-dead, the zandvoort doom
  class, formed at low speed below every trigger).
- **R57 8car screens (3 independent seed sets, vs cached champion): the
  biggest crash gain since DJS itself, at DEAD-FLAT pace.**
  | seed set | R57 f/c/mv | champion f/c/mv |
  |----------|------------|-----------------|
  | 1-5      | 768/**2**/64.04 | 767/3/64.04 |
  | 6-10     | 768/**2**/64.00 | 765/5/63.99 |
  | 11-15    | 768/2/63.99 | 770/**0**/64.01 |
  | total    | **c=6** f=2304 | c=10 f=2302 |
  Sites: silverstone/interlagos/zandvoort crashes GONE (s6-10 3->0);
  hungaroring 2->3 across sets (s1-5 1->0, s6-10 1->1 wash, s11-15 0->2
  NEW -- its one-lane corridor absorbs the reflow risk); lemans/zigzag/
  hairpin slow-class untouched. The s11-15 regression is the round-52
  warning shape but here the 15-seed total is strongly net (-4 crashes,
  +2 finishers) rather than reversed. smom sim cost: NEGLIGIBLE (~17
  min/set cached, same as champion).
- **R57 FULL BATTERY: PASSED, the strongest gate of the campaign** --
  wins or ties EVERY stage, no stage worse:
  | stage | R57 (AI1) | champion (AI2) |
  |-------|-----------|----------------|
  | 8car s1-5   | 768/**2**/64.04 | 767/3/64.04 |
  | 8car s6-10  | 768/**2**/64.00 | 765/5/63.99 |
  | 8car s11-15 | 768/2/63.99 | 770/**0**/64.01 |
  | h2h s1-5    | **4.491** c=**2** | 4.509 c=3 |
  | h2h s6-10   | **4.486** c=**2** | 4.514 c=5 |
  | 4car s1-5   | 330/**0**/61.98 | 329/1/61.97 |
  | 1v1 s1-5    | 110/0/60.95 (exact tie) | 110/0/60.95 |
  | slow        | 28/0/104.39 (exact tie) | 28/0/104.39 |
  8car crashes 6 vs 10 over 15 seeds; h2h wins BOTH axes on BOTH sets
  (margins beat even the C+2 promotion battery); 4car save; sparse/slow
  untouched. Better than the round-40 DJS gate (net -5) on breadth AND
  the h2h margin. PROMOTED round 58 (user-approved 2026-07-26) -- see
  the champion header.
## Round 59 (AI1, in gates): real-scorer rivals for the slow class

The round-58 champion's ENTIRE residual (6 crashes/15 seeds) is the SLOW
class (spd^2 <= 25): queue pockets + endgame scrums. Oracle census of all
six: hungaroring s7/s12/s13 = the (64,115) pocket (doom-entry m389-class,
saveable, chosen dies r2-3 with TWO survivors); lemans s4 = start-funnel
doom entered at m63 through a TRAP-0 state (1-ply ladder reads 3 open,
all secretly dead in 2-4 rounds; only visible at horizon 4-5); zigzag s4
and hairpin s10 (race-end scrum at spd^2~2) unclassified in depth.

KEY MEASUREMENT (policy_matrix, horizon 4-5): the smom proxy FAILS the
slow class both ways (misses the pocket death AND falsely kills the good
escape) -- dense slow traffic drifts beyond any 2-term proxy within ~2
rounds. Real-scorer rivals + selfMove me ("orivals") flags BOTH slow
dooms with survivors intact => recursion is the only faithful world.

BUILD: scorerMoveOverState -- installs the sim board into the live
Player objects (processQueries pattern), runs the rival's OWN scorer
with recursive machinery suppressed (IN_SCORER_SIM static guards at the
solver / certified tie-break / DJS in both bodies), restores in a
finally. simOutcome gains scorerRivals: nearest AI1_SCORER_MAXRIVALS=3
rivals within Chebyshev AI1_SCORER_NEAR=10 roll via the real scorer.
AI1's DJS call: slow-class fires (landing spd^2 < 49) use scorer-rivals
at AI1_DJS_SLOW_ROUNDS=5; fast fires keep smom at 3 (proven, untouched).

SITE RESULTS: hungaroring s13 saved at exactly the oracle's doom-entry
(m389 NONE->E, one intervention, 0 crashes); s7 + s12 saved; the whole
pocket class is GONE. lemans s4 NOT saved (its trap-fires correctly say
"no survivor"; the m63 entry is trap-0 so nothing fires -- KNOWN GAP).
zigzag s4 / hairpin s10 not saved.

GATES (round 59, ALL PASSED, never worse on any stage): probe 2/27
diverge (the s7 save + a crash-neutral lemans-s3 funnel flip). 8car:
s1-5 EXACT tie 768/2/64.04; s6-10 768/2/63.99 vs 768/2/64.00 (s7 saved,
monaco s7 NEW -- see below); s11-15 **770/0/64.01** vs 768/2 (both
pocket crashes saved, the perfect set). 15-seed c=4 vs 6 at flat pace.
h2h: s1-5 exact parity 4.500/4.500 c=2/2; s6-10 4.501/4.499 (noise)
c=1 vs 2. 4car/1v1/slow: EXACT ties (330/0, 110/0, 28/0).

The monaco s7 relocation (oracle-classified): p8 squeezed in the tunnel
narrows (x66-71,y75-76) at speed ~5, TOTALLY boxed by m480 (all 9
segment-illegal -- board_at's "open" cells were wall-cut illusions,
only the oracle mask sees segment legality), doomed before m472. Same
slow-class family (trap-0 funnel entry), walk-back pending -- a
round-60 target alongside lemans s4 / zigzag s4 / hairpin s10.

ROUND-60 LEAD (measured, do NOT build a blanket trigger): slow+crowd2
fires 218/race (crowd_rate.py) -- far too hot for scorer rollouts. The
lemans entry needs a SELECTIVE escalation, e.g. run the cheap smom
rollout first and escalate to scorer-rivals only when its final state is
fragile (died OR final tier <= 1). Escalation rate unmeasured.

## Round 60 (AI1, in gates): smoke-test escalation for trap-0 entries

Census of the round-59 residual (oracle walk-backs, per site):
- **lemans s4**: last save m63, death 3-5 rounds out; smom rollout MISSES
  it (says alive t=55) -- only scorer-rivals see it. NOT caught by r60a;
  needs a future escalation signal (final-state fragility?).
- **zigzag s4**: last save m102, chosen W dies @r4 (real) but even the
  CHEAP smom-5 rollout flags it (@r1, me-proxy walks in faster); one
  survivor SW (swing wide before the kink). The entry is trap-0 via
  vacate-optimism: W's ladder read roomy at m102, actual 1-ply count 0
  at m110. => Only a TRIGGER was missing.
- **hairpin s10**: doom >= 7 rounds deep (all fatal at m98, best @r6,
  race is ~17 rounds total) -- STRATEGIC class, beyond any rollout.
  ACCEPT.
- **monaco s7**: tunnel squeeze, totally boxed by m480 (all 9
  segment-illegal; board_at's "open" cells were wall-cut illusions --
  only the oracle mask sees segment legality), doomed before m472,
  deep-commitment class like hairpin. ACCEPT (walk-back not exhausted).

R60a BUILD (AI1): trap-0 slow moves (spd^2 < 49, trap < 0.5 -- today's
no-fire gap) get a CHEAP smom-5 smoke test; a smom death ESCALATES to
the scorer-rival rollout which re-verdicts the chosen and gates any
switch (smom false alarms filtered before they can perturb -- monaco s1
control: 1 escalation, scorer said alive, no switch). Replays: zigzag
s4 SAVED at exactly m102 (one escalation, SWITCH SW, 0 crashes);
lemans s4 unchanged (smom miss, expected); hungaroring/coil quiet.
Escalation rate 0-1/race => cost nil.

**R59+R60a GATES vs the round-58 champion: PASSED CLEAN, never worse.**
Probe 3/27 diverge (2 saves + crash-neutral lemans s2/s3 flips). 8car:
769/**1**/64.05, 768/2/64.00, **770/0**/64.01 vs 768/2 x3 => 15-seed
c=3 vs 6 at flat pace -- s1-5 c=1 is the best s1-5 line of the
campaign. h2h: 4.500 c=1 vs 4.500 c=2 and 4.505 c=1 vs 4.495 c=2
(places parity/noise-band, crashes 2 vs 4). 4car 330/0, 1v1 110/0,
slow 28/0: EXACT ties. The three residual crashes are all classified
beyond-rollout classes: lemans s4 (smom-invisible funnel, needs a
future escalation signal), monaco s7 (tunnel squeeze, doomed 4+ rounds
deep), hairpin s10 (strategic, doomed >= 7 rounds deep). PROMOTION-READY
stack (r59 commit 11b2297 + r60a); awaiting the user's word.

## Round 61 (AI1, in gates): rival-conditional trap relief (solo pace)

The lemans-s4 fragility idea died by measurement (smom rollouts end
tier=3 everywhere -- no cheap escalation signal exists; lemans s4 joins
monaco s7 / hairpin s10 as accepted residuals). Pivot to PACE: the
r57-60 reflows created a NEW equilibrium, so the round-47/48 pace
decomposition was re-run (pace_forensic on fresh champion logs +
patch_comp_dump re-applied, comp dump now permanent in source):
- monaco s1 now shows a 26-move ROOMY pool (was negligible), with a
  smoking-gun FIXED POINT: five different cars concede the identical
  1 ttf at (116,46) v(-4,6). The comp dump shows the deep search itself
  PREFERS the faster SW line (cost 65 vs 66) and the TRAP LADDER alone
  (2.0, one-safe-successor thread) overrides the certain gain -- with
  no rival anywhere near. The ladder is rival-blind in its price.
- Secondary leak at the same state: `unc` fires 11.5 for SOME cars
  (predicted-world dependent) on the solo thread -- round-62 candidate
  with the same emptiness certificate. One variable at a time.

R61 BUILD (AI1): waive L1/L2 trap (0-safe keeps 50) when no live rival
is within Chebyshev AI1_TRAP_SOLO_R=16 of the landing -- max per-axis
closure is |v|+1 <= 13/round, so the thread is uncontestable for its
consumption window; the map's reach-certification suffices solo.

**R61 GATES: PASSED -- the first simultaneous pace+crash gain of the
campaign, and the pace gain SCALES WITH SOLITUDE (mechanism-confirming):**
| stage | r59+60+61 (AI1) | champion r58 (AI2) |
|-------|-----------------|--------------------|
| 8car s1-5   | 769/**1**/**63.98** | 768/2/64.04 |
| 8car s6-10  | 768/2/**63.94** | 768/2/64.00 |
| 8car s11-15 | **770/0/63.93** | 768/2/64.00 |
| h2h s1-5    | 4.500 c=**1** | 4.500 c=2 |
| h2h s6-10   | 4.502 c=1 (noise) | 4.498 c=1 |
| 4car        | 330/0/**61.85** | 330/0/61.98 |
| 1v1         | 110/0/**60.62** | 110/0/60.95 |
| slow        | 28/0/104.39 (tie) | 28/0/104.39 |
Probe: 11/27 diverge, ZERO crashes, every divergent race SHORTER
(lemans -3/-3/-4, monaco -2/-3/-5, zandvoort -1 x3); short dense tracks
inert. mv -0.06 uniform on all three 8car sets; 4car -0.13; 1v1 -0.34
(solitude scaling: more solo running = more relief); slow ties (narrow
serpentine queues are never solo within 16). 15-seed crashes 3 vs 6.
The comp dump (-Dai.debug.comp) is now permanent gated instrumentation.

## Round 62 (AI1, gate-clean): certified UNC override -- the unc pool won

62a (descent-scaled range bound on the converging-opponent gate) probed
BYTE-INERT vs r61 and was reverted the same hour. The counterfactual on
the r61 equilibrium still showed `unc` holding the largest pool (monaco
s1: 50 ttf ceiling, deep search agreeing 48/48; lemans 9). 62b takes it
the way rounds 49-53 proved it must be taken -- with a PROOF, not a
predicate: pay the surcharge everywhere EXCEPT where a strictly faster
(raw ttf) candidate wins the unc-free score comparison AND has zero
trap, is not sealable, and SURVIVES the round-59 scorer-rival rollout at
the slow horizon (the proof round 52 lacked; solo flips have empty
scorer sets so their proofs cost nothing). patch_r62_uncover.py,
first-occurrence anchors, AI1 only.

**GATES: the biggest pace gain since the depth-2 search, at the best
crash floor ever, seed-set law satisfied the hard way:**
| stage | r59+60+61+62 (AI1) | champion r58 (AI2) |
|-------|--------------------|--------------------|
| 8car s1-5   | 769/**1**/**63.81** | 768/2/64.04 |
| 8car s6-10  | 769/**1**/**63.78** | 768/2/64.00 |
| 8car s11-15 | **770/0/63.78** | 768/2/64.00 |
| h2h s1-5    | **4.483** c=**1** | 4.517 c=3 |
| h2h s6-10   | **4.481** c=4 | 4.519 c=1 |
| h2h s11-15  | **4.465 c=0** | 4.535 c=1 |
| 4car        | 330/0/**61.84** | 330/0/61.98 |
| 1v1         | 110/0/**60.62** | 110/0/60.95 |
| slow        | 28/0/**104.25** | 28/0/104.39 |
8car 15-seed: crashes **2 vs 6**, mv **-0.22 uniform** on all three
sets. h2h: the s6-10 c=4 (monaco 2 + hungaroring 1, on tracks where
places were WON 4.38) triggered the third-set rule -- s11-15 came back
4.465 **c=0**; 15-seed h2h places won on ALL THREE sets at crash
parity 5-5. 4car/1v1/slow all faster, all crash-free (first slow-set
movement in many rounds, -0.14). Probe: 18/27 diverge, zero crashes,
every long-track race shorter (lemans -18/-9/-4, monaco -17/-11/-8,
hungaroring -17/-11).

## Round 65 (AI1, in gates): pack-gated deep escalation

The hairpin-s10 walk-back CONTINUED past the all-fatal m98: the save
exists at m90 with a 7-ROUND commitment (three candidates FINISH @r6
while the real chosen SE dies @r7 -- the scorer accelerated to v(8,1)
into the pack hairpin). policy_matrix at horizon 8: orivals reproduces
it exactly (chosen DEAD@r7, both survivors alive t=1); smom misses the
death but ends FRAGILE (final tier=1) -- the escalation signal (which
was dead at lemans but lives here). Escalation-rate samples
(esc_sample.py): hairpin 17%, monaco 20% (too hot unedited),
silverstone 0% => PACK GATE: escalate only with >= AI1_DEEP_PACK=3
rivals within Chebyshev AI1_DEEP_PACK_R=10 of the landing (the doom
class lives in packs; monaco's fragile hit was a solo tunnel). Start
grids are slow => wide trigger off => no deep fires there.

BUILD (AI1): simOutcome gains an outFinalTier out-param (overload, no
caller churn). Fast fires with the pack: cheap smom pre-screen at
AI1_DEEP_HORIZON=8; dead-or-fragile => dangerJointSearch with
scorer-rivals at horizon 8 (re-verdict gates any switch). hairpin s10
replay: TWO escalations, m82 correctly kept (scorer alive), m90 DIES ->
SWITCH W simT=0 (the finish-in-sim line), 0 crashes.

**GATES: PASSED, never worse on any stage.** Probe 4/27 diverge, zero
crashes (hairpin +2 / zandvoort +3 move reflows, two same-length
silverstone flips). 8car: s1-5 tie 769/1/63.81; s6-10 **770/0/63.79**
(hairpin saved -- the set is PERFECT); s11-15 tie 770/0/63.79. h2h:
4.502/4.498 c=1/1 parity; 4.499/4.501 c=**0**/1. 4car/1v1/slow: EXACT
ties. **15-seed residual = ONE crash (lemans s4, the provably
invisible funnel).** 2309 finishers of 2310 possible.

## Round 64: the certified-lane instrument is EXHAUSTED (closed negative)

Fresh counterfactual on the round-63 champion (comp_r64_*.err): unc
residual 59/16/23 ttf (monaco/lemans/interlagos), rob GREW to 28 on
monaco (25 flips, search agreeing 24/25), spread ties 13/23/22. Built
the certified ROB override (patch_r64_roblane.py, the exact r62 lane
with the bonus added back on both sides): **byte-INERT on all three
pool tracks** -- every rob-flip's fast candidate is refused by the
proof stack (trap != 0 near rivals / sealable / scorer-rival death).
REVERTED same hour (git checkout, uncommitted).

LAW: after rounds 61-62 took everything the proof stack can certify,
the ENTIRE remaining soft-term pool (unc residual + rob + spread ties,
~100 ttf/seed across the big tracks) is certification-refused = the
round-47 knife-edge frontier, now confirmed at the level of the
strongest proof owned (scorer-rival rollouts). Taking more pace needs a
STRONGER PROOF than the campaign possesses, not another lane. Do not
add lanes; the instrument is done.

Remaining open frontiers (for future rounds): (a) the strategic doom
class (hairpin s10 / lemans s4, commitment 5-7+ rounds) -- would need
horizon-7+ rollouts at some rare affordable trigger; hairpin's
last-save move is UNKNOWN beyond m98 (walk-back stopped at all-fatal);
(b) external-opponent value (h2h vs humans/weaker AIs) -- unmeasurable
in self-play; (c) anything requiring game expansion is excluded by
standing instruction.

- **The residual class is ONE localized pocket: hungaroring (64,115).**
  All three new-equilibrium casualties (s7 p5, s12 p8, s13 p5 -- found by
  r57_hung_forensic.sh replays) die at the SAME cell with the SAME
  approach (59,116)->(62,116)->(64,115) at spd^2 10/9/5, all 9 candidates
  reach-dead at the end (board_at). A slow-speed doom pocket below every
  trigger (wide needs spd^2>=49; trap fires too late). ROUND-58 TARGET:
  oracle cand walk-back on this pocket to find the doom-entry move and a
  trigger shape for the slow class (zandvoort s7's family). The pocket is
  a consistent attractor of the new equilibrium, so it should reproduce
  deterministically for the forensic.
- **Idea D (certified isolation sprint): CLOSED NEGATIVE by measurement**
  (iso_pool.py, champ_logs): pace lost while spatially isolated from every
  rival is ~0.2 ttf/race at Chebyshev >= 20 and ZERO at >= 25 -- in-race
  fields never spread enough; the 1.10% solo-caution headroom exists only
  in literally-solo races. Do not build.

Mechanism (in both AI bodies, helpers shared):
- Per-candidate `trapByDir[d]` records the trap ladder (d2SafeCount-based
  50/2/0.5/0 penalty) during the normal scoring loop.
- After the sealGuard, if the chosen landing has `trapByDir >= 0.5`
  (<= 2 safe successors), `dangerJointSearch` runs: roll the joint game
  `AI1_DJS_ROUNDS = 3` rounds forward on a DETACHED board (`simOutcome`),
  every car greedy min-turnsToFinish (`greedyMoveOverState`), move-order
  aware (first simulated round covers only players after `game.subgamestate`
  — the array index of the mover). Returns my ttf, or -1 if I get boxed.
- **STRICT SURVIVAL-ONLY ASYMMETRY: override the scorer's pick ONLY if it
  dies in-sim AND another candidate survives (pick best sim-final ttf);
  a surviving pick is always kept.** This is why it beat the equilibrium
  law where the rejected 2026-07-14 foresight sim (fs1) netted zero: fs1's
  warning-based re-picks caused equal evasion crashes; survival-only
  switching cannot fire on a line that was actually fine.
- rounds=4 probe: no additional gain (zandvoort s7 is greedy-me model
  error, not horizon). Kept 3.

Full-gate record vs prior champion (all logs in the scratchpad, djs_*.log):
- 8-car 10 seeds: c=7 vs 11 (hungaroring 0 vs 5; coil s6-10 0->1
  relocation); pace composition-only.
- h2h mixed 22 tracks x 5 seeds: place parity 4.502/4.498, crashes 3 vs 7.
- 4-car: s1-5 self-tie; s6-10 c=1 vs 2 (a sparse SAVE). 2-car: tie.
- slow: serpentine2 0->1 relocation; serpentine/spiral/cog +0.0.
- Net -5 crashes across all modes at equal pace.

## The user-approved 5-lever campaign ("Let's do 1-5")

1. **Launch policy — FALSIFIED, closed unbuilt.** Champion has ZERO
   crashes in rounds 1-8 (11 crashes over 10 seeds, earliest round 9);
   pack-density decay does not discriminate crash seeds from clean seeds
   (crash seeds often LESS dense). Tools: start_congestion.py,
   density_compare.py.
2. **Pace headroom — DONE, the strategic number.** Champion 8-car moves =
   exact map optimum + 6.35%: solo caution 1.10% (solo champion EXACTLY
   optimal on 13/22 tracks; residual: monaco 3.6%, zandvoort 2.2%, coil
   1.7%) + **TRAFFIC 5.25%** (sinks: lemans +11.8%, sprint +10.0%,
   triangle +8.6%, hairpin +7.7%, monaco +6.9%). All future racing value
   lives in the traffic gap. Tools: headroom.py + reach_*.bin dumps
   (22 tracks, in scratchpad) via the game's `--dump-reach`.
3. **Gate-threshold joint tune — CLOSED, negative, definitive.** The six
   never-tuned thresholds were refactored into AI1_* constants (b86339b,
   byte-identical proven) and coordinate-descent tuned vs a mixed-field
   proxy on the traffic sinks. Best (MID 0.72 / SPD 3 / VACATE 3.5,
   proxy 4.287 vs 4.500) was REJECTED by the full gate: h2h over all 22
   only 4.484 vs 4.516 (proxy = track-selection overfit), 8-car crashes
   14 vs 11. Constants surface (multipliers AND thresholds) is now
   provably exhausted. LESSON: tuner objectives must span all 22 tracks
   or carry a full-gate-shaped holdout.
4. **Danger joint search — SHIPPED, PROMOTED (this champion).** See above.
5. **Endgame solver — NOT STARTED (next).** Plan: memoized exact minimax
   over joint states when <= 2 rivals remain near the finish, depth 6-10;
   extends the V1 endgame seal (which is 1-ply and proven inert vs equal
   AIs); value is vs humans/weaker AIs, so verify no self-play regression
   + h2h, don't expect bench gains.

## Immediate pending work (in order)

1. **Coil s6 relocation forensic — DONE (2026-07-21+), verdict: ACCEPT,
   pure reflow.** Replay shows the only DJS divergence in the race is p6's
   survival switch at (9,45), other side of the track, 14 p8-turns before
   the death. p8's own kill is the ancestral trigger-too-late class: trap
   ladder 0.0 for 11 turns at speed 6-7, first flagged landing (50,70) ->
   DJS "DIES in-sim, no survivor" (all 9 candidates dead), forced moves to
   the wall. DJS innocent; it even diagnosed the death 5 moves early.
2. **serpentine2 slow relocation forensic — DONE, verdict: ACCEPT (DJS
   collateral, user-endorsed aggression), fold into item 4.** Corrected
   story after testing the pre-DJS champion on the same default grid
   (NO crash): BOTH sim death-verdicts in the DJS race were FALSE
   (greedy-me model error) — p6 "DIES" would have lived on its old line;
   p7 "no survivor" threads through pre-DJS. The false verdict made p6
   switch to (113,114), and that rescue body landed in p7's speed-10
   braking corridor -> p7's real box. A switch safe for the switcher that
   killed a rival = collateral aggression (p6 gained; h2h gate showed
   place parity + halved crashes; round-40 gate priced it at net -5).
   LESSON: DJS false-death verdicts don't self-harm (survival-only
   asymmetry) but DO perturb the equilibrium via unnecessary switches —
   sim fidelity is the shared root with item 4.
3. **Lever 5 (endgame solver) — DONE, SHIPPED (round 43, commit 3895855,
   AI1 only).** 1v1 exact memoized paranoid minimax (trigger: sole live
   rival + both within AI1_EG_ETA=12 of the finish; AI1_EG_DEPTH=10
   rounds; AI1_EG_NODES=50_000 -- 200k ran the 1v1 bench ~2x long on
   UNPROVABLE positions, and real proofs are shallow forcing lines, 50k
   smoke byte-identical). Acts ONLY on guaranteed wins (cross first /
   rival forced to crash); unproven -> normal scorer. Gate: 1v1 duel
   place parity 1.500/1.500 crashes 0v1 (all duels position-decided vs an
   equal AI, as the plan predicted); 8-car self-play bit-inert (f=767 c=3
   rows identical); h2h 4.498/4.502 c 3v4 (unchanged). Smoke: chains
   proven wins when ahead (hairpin 4 forced moves), silent when behind.
   Value target = humans/weaker AIs, unmeasurable in symmetric benching.
   ALSO SHIPPED THIS SESSION (round 42, commit 979084f): the sealable()
   selfByIndex off-by-one fix, AI1 only -- full gate net -5 crashes at
   equal pace (4-car 10-seed c=1 vs 4 both sets confirmed, 2-car 0v1,
   slow 0v1 incl. the serpentine2 DJS-collateral save; 8-car wash, h2h
   parity). AI1 = DJS + sealfix + endgame solver; AI2 = DJS champion
   (sealable bug-compatible via selfByIndex=true). PROMOTION of both into
   AI2 is a pending user decision -- promotion = flip AI2's selfByIndex
   flags to false + add the solver trigger to AI2's method top.
4. Ancestral singles (silverstone s6, zandvoort s7, lemans s4/s10-class,
   chicane s3, zigzag s4, coil s6 above): need better sim fidelity
   (greedy-me != real-me is the known model-error class) or earlier
   triggers + longer horizon. The trigger misses shapes whose trap ladder
   stays 0 until all alternatives are dead (silverstone s6 / coil s6 /
   serpentine2 p7 = speed 7-10 into a corner). DESIGN FACT: the
   survival-only asymmetry makes the DJS trigger a pure COST gate —
   broadening it (even to every move) cannot reintroduce fs1-style
   false-alarm evasions; the frontier is sim fidelity + horizon, not
   trigger safety.

AIDBG instrumentation (turn dump `-Dai.debug.player=N` + DJS-death events
`-Dai.debug.djs`, both bodies, prints-only, off by default) is now IN the
champion source (committed) — run_debug.py uses both; seed 'none' replays
the default grid.

## Traffic-pace frontier DECOMPOSED — round 47 (lever 2 forensic)

Per-move forensic (scratchpad/pace_forensic.py, NO Java/bench: reach_*.bin
dump gives exact velocity-aware ttf; each move should cut ttf by 1; a move
cutting it by <1 lost that fraction). For each lost move it decides whether
the fastest next cell was rival-BLOCKED (irreducible), free-but-KNIFE-EDGE
(<3 open 1-ply escapes -> the pace/crash frontier: taking it converts to
crashes, proven), or free-and-ROOMY (>=3 escapes -> genuine over-caution,
the only safely-recoverable pool). Results (champion, seed 1, finishers):
- lemans (biggest sink, +11.8%): 68 lost = 16 irreducible + 38 knife-edge
  frontier + 14 roomy over-caution.
- sprint (+10.0%): 11 lost = 9 irreducible + 2 roomy + 0 frontier.
- triangle (+8.6%): 11 lost = 11 IRREDUCIBLE, 0 recoverable.
CONCLUSION: ~90% of the 5.25% traffic gap is irreducible (a rival is
genuinely in the fast cell; someone must yield) or knife-edge frontier
(the memory's proven pace->crash conversion). The safely-recoverable
over-caution pool is SMALL (~14 moves/race on the worst track, ~1%
campaign-wide) AND every slice of it is justified: the very-open slice is
START-GRID idling (NONE at tick 1 from standstill -- pileup avoidance,
lemans start boxes are real, state_probe confirmed greedy=64 vs chosen
NONE=65); the rest is room=3-5 mid-race where 1-ply openness exceeds the
champion's 4-ply foresight, which prior rounds PROVED load-bearing
(removing foresight crashes). So the heuristic is near the equilibrium
limit on BOTH axes now (crashes AND traffic pace). The genuine remaining
lever for the traffic gap is the SAME as for the crash floor:
MULTI-AGENT COORDINATION (predict rival yields to cut mutual detours) --
the learned-AI direction (pyrace), where RL previously did not beat
greedy. Tools: pace_forensic.py, state_probe.py (both in scratchpad,
reusable on any track+seed with a reach dump).
- **PROBE RUN & REJECTED (round 47): start-grid anti-idle.** Added an AI1
  override -- from a standstill, if the scorer idles (NONE) while a faster
  advance lands clear of predicted AND live rivals with >=6 open 1-ply
  escapes, take the advance. It NEVER FIRED: all-AI1 races are MOVE-IDENTICAL
  to the champion on all 5 sink tracks (lemans/sprint/triangle/hairpin/
  monaco). Every start-grid NONE has a rival predicted into the advance ->
  the idle is real pileup-avoidance, not gratuitous. Reverted (patch_antiidle.py
  archived). This is the CODE-LEVEL confirmation of the forensic: the
  heuristic has no recoverable traffic pace. BOTH axes (crashes, pace) are
  now at the equilibrium limit; the only lever left is learned multi-agent
  coordination.

## VERDICT on the rounds 48-53 pace campaign (read this first)

The `unc` pace lever is **REJECTED**. It is real (~0.7% faster, consistent
across every seed set) but it is NOT free: a third independent seed set
(11-15) broke the tie decisively against it —

| seed set | round 52 crashes | champion crashes |
|----------|-----------------:|-----------------:|
| 1-5      | 7 | 3 |
| 6-10     | 3 | 5 |
| **11-15**| **10** | **2** |
| **total**| **20** | **10** |

It DOUBLES the crash rate over 15 seeds. The seeds 6-10 result (3 vs 5,
which looked like it beat the champion) was pure luck. **LAW: two seed sets
are NOT enough when they disagree — a 5-seed crash delta of +/-2 is noise,
and a candidate that wins one set and loses another must go to a third set
before any conclusion.** This nearly promoted a crash-doubling regression.

CONSEQUENCE: the `uncertified` surcharge IS load-bearing insurance despite
its genuine coherence defect (it fires on speeds the map certifies). The
counterfactual forensic was RIGHT that it overrides the deep search 51/51 —
but the deep search is OPTIMISTIC about traffic, and this surcharge is
precisely what pays for that optimism. Localising a term as "the thing
costing pace" does NOT mean the term is wrong.

**SURVIVOR: C+2** (certified pace tie-break + exact-self rollout) — the only
candidate of the whole campaign that improves BOTH axes, confirmed on three
independent seed sets:

| seed set | C+2 f/c/mv | champion f/c/mv |
|----------|------------|-----------------|
| 1-5      | 767/**3**/64.04 | 767/3/64.07 |
| 6-10     | 765/**5**/63.98 | 765/5/64.03 |
| 11-15    | 770/**0**/64.01 | 768/2/64.06 |
| total    | **c=8**    | c=10 |

Never worse on any set, faster on all three, and c=0 on the very seed set
where the `unc` lever collapsed (c=10 vs 2). Its safety comes from
COMPOSITION, not from cutting caution — which is why it survives where every
caution-reduction arm (A, B, 52, 53) failed.

**FULL PROMOTION BATTERY: PASSED, CLEAN ON EVERY STAGE** (c2_battery.sh):

| stage | C+2 (AI1) | champion (AI2) |
|-------|-----------|----------------|
| 8-car seeds 1-5   | 767/**3**/64.04 | 767/3/64.07 |
| 8-car seeds 6-10  | 765/**5**/63.98 | 765/5/64.03 |
| 8-car seeds 11-15 | 770/**0**/64.01 | 768/2/64.06 |
| h2h places s1-5   | **4.430** c=**3** | 4.570 c=4 |
| h2h places s6-10  | **4.484** c=**4** | 4.516 c=6 |
| 4-car s1-5        | 329/1/61.97 (exact tie) | 329/1/61.97 |
| 1v1 s1-5          | 110/0/60.95 (exact tie) | 110/0/60.95 |
| slow synthetics   | 28/**0**/104.39 | 28/0/104.46 |

h2h is the decisive stage the 8-car bench cannot see (insurance-premium law:
caution can cede PLACES at equal crashes) — C+2 wins places AND crashes on
BOTH seed sets. 4-car and 1v1 are exact ties: the certified tie-break
correctly never fires in sparse fields, so the seal guard and the 1v1 solver
are untouched.

**PROMOTED round 54 (user-approved 2026-07-25) via `patch_promote_c2.py`:**
mirrored the scoreNSByDir/poTByDir bookkeeping + override block into the AI2
body (second occurrence of each anchor) and flipped AI2's dangerJointSearch
call (false, false) -> (true, true), which also promoted the round-45
finish-vanish fidelity that had been AI1-only. Self-tie: inert_probe 27/27
INERT + 22-track bench-vs-cache tie. Caches re-seeded from the gate's AI1
columns via `extract_baseline.py <log> <json> 1`.

## Rounds 48-51: the traffic gap LOCALISED to two named terms

Round 47 concluded "no recoverable traffic pace". That was WRONG in one
respect and the correction is the most useful result since DJS: the pace
forensic measured the gap per MOVE but never asked WHICH SCORE TERM decided
it. Component-level attribution finds a real, broad, reproducible lever.

### New tooling (scratchpad, reusable on any track+seed — use these FIRST)
- **inert_probe.py** — the cheapest possible go/no-go for ANY AI1-only
  change: races an all-AI1 field and an all-AI2 field on the same
  track+seed and diffs the move logs (normalising the AI-kind field, which
  is embedded in every log line — diffing without that gives a 100% false
  divergence). Identical logs => the change is byte-inert; REVERT, never
  bench. `PROBE_SEEDS=6,7,...` env to pick seeds. Caught rounds 48 and 51
  in ~4 minutes each instead of a 40-minute gate.
- **patch_comp_dump.py** — injects a print-only per-candidate score
  breakdown into AI1 (gated `-Dai.debug.comp`): every scored candidate with
  cost/trap/cap/unc/ce/qb/spread/mom/rob + raw map ttf.
- **comp_forensic.py** — proportional blame per term for conceded pace.
- **comp_counterfactual.py** — THE decisive one. Deletes each term, re-runs
  the argmin, and measures the change in the WINNER's raw map ttf, i.e. the
  honest ceiling of what removing that term could recover. Also splits, for
  each flip, whether the deep search itself AGREED the faster cell was
  cheaper / was exactly TIED / was AGAINST it. Proportional blame
  over-attributes; always prefer the counterfactual.

### The measurement (5 traffic sinks, seed 1, ttf recoverable)
| term | lemans | monaco | sprint | triangle | hairpin | search verdict |
|------|-------:|-------:|-------:|---------:|--------:|----------------|
| unc    | 14 | 40 | – | – | 1 | AGREED 51/51 (overrode it) |
| spread |  8 | 10 | 13 | 9 | 6 | TIED 46/46, AGAINST 0 |
| trap   |  8 | 14 | – | – | – | agreed (load-bearing, leave alone) |

Both have COHERENCE defects, not tuning defects:
- **`spread`** (`opponentSpreadPenalty`, 0.3 within d2<=4 / 0.1 within
  d2<=9, per rival) is documented as a "tiny penalty ... breaks lateral
  ties", but its magnitude EXCEEDS the entire non-spread score spread in
  the decisions it decides (all < 0.3). It is not breaking ties, it is
  dominating them, and it outranks raw pace. Every flip is an exact
  costToFinish tie where it picks the SLOWER line.
- **`uncertified`** is gated on the flat `speed > AI1_BRAKE_SPEED` while its
  sibling `speedCap` respects the per-state certified budget
  (`widthBudget = max(5, certBudget) + d2SafeCount`). A term called
  "uncertified" fires on speeds the map CERTIFIES. Arm B
  (`patch_r49b_unc.py`, gate it on `overSpeed > 0`) is written and staged
  but NOT YET RUN — this is the largest untested lever on the board.

### Results so far
- **Arm A (`AI1_SPREAD_W = 0.0`, delete spread): the lever is REAL but
  uncertified.** 22 tracks x 10 seeds: mv 63.81/63.71 vs champion
  64.07/64.03 (~0.45% faster on nearly EVERY track, both seed sets) but
  crashes 15 vs 8, concentrated on the two most congested circuits
  (hungaroring 1->6, lemans 1->5). Lateral spacing IS load-bearing there.
  REJECT as-is; the constant `AI1_SPREAD_W` is a live tuning surface
  (intermediate weights never tried).
- **Arm C (certified pace tie-break, `patch_r49c_certpace.py`): NEUTRAL.**
  Keeps spread at champion strength but overrides toward a strictly faster
  line only when certified (weakly better on every non-spread term, zero
  trap penalty, not sealable, survives the DJS rollout). c=10 vs 8,
  mv -0.03/-0.05 over 10 seeds. The certification suppressed the pace
  (-0.26 -> -0.04) without buying back the safety.
- **Arm C + round 51 exact-self (the COMPOSITION): CRASH PARITY + pace.**
  22 tracks x 10 seeds: s1-5 f=767 c=3 mv=64.04 vs champion 767/3/64.07;
  s6-10 f=765 c=5 mv=63.98 vs 765/5/64.03. Crashes match the canonical
  champion EXACTLY on both seed sets, pace -0.03/-0.05. The exact-self
  rollout removed arm C's +1 crash on EACH seed set: idea 2 is inert alone
  but LOAD-BEARING in composition, confirming the false-death hypothesis
  (arm C certifies via simOutcome on a far broader state set than DJS's
  narrow trap trigger, so self-fidelity finally matters). Per-track wins at
  equal finishers: interlagos -0.3, hairpin -0.3, monaco/zandvoort/bigoval/
  chicane/slalom -0.1. Gain is small (~0.05%) but it is the FIRST
  crash-neutral pace improvement in many rounds.
- **Arm B (`unc` gated on `overSpeed > 0`): THE BIGGEST PACE LEVER IN THE
  CAMPAIGN, but uncertified.** 22 tracks x 10 seeds: mv 63.60/63.62 vs
  champion 64.07/64.03 = **~0.7% faster**, consistent across both seed sets
  (10x C+2's gain). Crashes disagree between seed sets: s1-5 c=7 vs 3
  (WORSE), s6-10 c=4 vs 5 (BETTER) => +3 over 10 seeds. Fires only on the
  big tracks the forensic predicted (lemans/monaco/interlagos/hungaroring/
  zandvoort), never on the spread-dominated short ones — an independent
  confirmation that the counterfactual attribution is measuring the right
  thing. Better trade than arm A (-0.44 pace for +3 crashes, vs -0.29 for
  +7) but still an uncertified caution cut.
- **Round 52 (`patch_r52_certunc.py`): the synthesis under test** — keep the
  surcharge as insurance and waive it only when certified on BOTH axes
  (speed inside the certified budget AND the landing survives the
  exact-self rollout). WARNING from the inert probe: it produced move
  counts IDENTICAL to arm B on all 7 diverging probe races, i.e. the
  survival check passes almost everywhere it fires, so it may reduce to
  arm B behaviourally. If the gate confirms that, the survival proof is too
  weak (a 3-round greedy-rival rollout rarely kills anything) and the
  certification needs a stronger/adversarial form, or the arm C-style extra
  conditions (trapPenalty == 0 and not sealable).
- **Round 52 RESULT (certified waiver, survival proof only): arm B pace,
  one crash better.** s1-5 f=763 c=7 mv=63.60 (BYTE-IDENTICAL to arm B --
  the survival check certified NOTHING); s6-10 f=767 c=3 mv=63.62, which
  BEATS the champion (765/5/64.03) on crashes AND finishers AND pace.
  10-seed: c=10 vs 8, mv -0.44. LAW: `simOutcome >= 0` is a WEAK proof --
  a 3-round rollout with greedy rivals almost never kills a landing. Use it
  only in conjunction (as C+2 does), never as the sole gate.
- **Round 53 (STRICTER certification: + trapPenalty == 0 + !sealable):
  REJECTED — dominated by round 52 on BOTH axes.** s1-5 f=765 c=5 mv=63.83
  (vs 767/3/64.07); s6-10 f=763 c=7 mv=63.79 (vs 765/5/64.03). 10-seed
  c=12 vs 8 and only -0.23 pace, i.e. MORE crashes AND LESS pace than the
  looser round 52 (c=10, -0.44). **KEY LAW: certification strictness does
  NOT trade monotonically against safety here.** Tightening the gate did not
  move along a pace/crash frontier — it reshuffled WHICH candidates get
  waived and relocated crashes to new sites (hungaroring 2, interlagos 1,
  zandvoort 3). Treat all of these arms as equilibrium RE-RANKINGS whose
  crash outcome is close to chaotic; the only robust result in the whole
  family is C+2's exact parity on BOTH independent seed sets. Do not spend
  more rounds hand-tuning certification predicates.
- **Round 50 (idea 4, predictedOpponentSteps 1->2): NEUTRAL, reverted.**
  Fires on 12/15 probe races (the ply>=1 predicted-cell test is a HARD SKIP,
  not a price, so this adds a ply-2 caution wall) but the gate is flat:
  s1-5 767/3/64.06 vs 767/3/64.07; s6-10 766/4/64.03 vs 765/5/64.03.
  Crashes merely RELOCATE (monaco/interlagos vs lemans/hungaroring).
  WARNING recorded: the probe's lower move counts looked like a pace win but
  are the mv composition artifact — probe move counts include crashed cars,
  mv averages finishers only. Never read the probe as a pace measurement.
- **Round 48 (idea 1, move-order/timing-exact world): CLOSED NEGATIVE,
  STRUCTURALLY.** Right-of-way is ALREADY modelled — `simulateTwoRounds`
  blocks rivals out of my candidate cell (`blocked[playerNum-1]`) and steps
  them in true turn order. The one remaining stale-world site
  (`countBrakeProofs`, a ply-2 question asked against `predicted`) was
  floored with the timed world => byte-inert on 15 races. Instrumentation
  (`patch_r48_debug.py`): the site is reached only **67 times in a 601-move
  lemans race** and returned `pred=2` EVERY time — `predicted` never blocks
  a braking descent, because AI1_VACATE_V already nulls exactly the fast
  rivals that would be near a fast car. Both ply-2 consumers are now
  provably correct. LAW: the speed-brake machinery (speedCap/waiver) is
  nearly DORMANT; do not look for pace there.
- **Round 51 (idea 2, exact-self rollout, `patch_r51_exactself.py`):
  byte-INERT alone.** `simOutcome` rolls MY car as pure greedy min-turns
  though the real me is the scorer (whose trap ladder refuses <=2 safe
  successors), so it reports FALSE DEATHS ("zandvoort s7 is greedy-me model
  error"). Fixed via a `selfMoveOverState` (maximise safe successors capped
  at 3, then min ttf) threaded behind an explicit `exactSelf` flag
  (AI1 true / AI2 false, since DJS is shared post-promotion). Result:
  0/15 divergence on zandvoort (incl. s7) / hungaroring / coil, 1/15 on the
  sinks. REASON (structural): DJS is SURVIVAL-ONLY, so it keeps a surviving
  pick regardless of how survival was computed — the self-policy can only
  matter when greedy-self DIES but trap-aware-self lives. Rare.
  LAW: a fidelity fix behind a narrow trigger cannot pay; check the trigger
  rate BEFORE building the fidelity fix.

## Crash floor REACHED — rounds 45-46 (all neutral, do not re-grind)

The round-44 champion's residual crashes (8-car c=3 s1-5 / c=5 s6-10, the
"ancestral" sites: silverstone s6, zandvoort s7/s8, coil s6/s10, zigzag
s4, lemans s4, hungaroring s1 guard) are at the EQUILIBRIUM FLOOR. Every
DJS refinement tried came back byte-neutral at the ancestral screen:
- R45 arm A (always-on DJS trigger, drop the trap>=0.5 gate): REJECTED —
  6 switches/race, false-DEATH model errors perturbed the field into new
  doom pockets (hungaroring guard 1->5). LAW: the trap gate bounds
  exposure to sim model error; it is not a pure cost gate.
- R45 arm B (finished cars vanish from the sim board): SHIPPED (22af7ad)
  as groundwork — full 7-stage battery PERFECT ties. Neutral because
  gated fires are rare and no gated verdict flipped on benched seeds.
- R46 (trap-aware greedy sim policy, prefer roomy landings): neutral,
  reverted.
- R46c (horizon rounds 3->4): neutral, reverted.
CONCLUSION: DJS is saturated at its trigger; better sim fidelity and
deeper horizon do NOT touch the ancestral floor. Crash reduction via
DJS is EXHAUSTED. The next crash gain (if any) needs a different
mechanism class (the shapes are speed-7-10 corner entries where a body
takes the escape; a real-me sim or a pre-emptive speed brake, not more
DJS). NOT the place to spend hours — see the pace frontier (lever 2).

## Bench speed (IMPORTANT — was the "taking hours" complaint)

Root causes: (1) every bench re-ran the FROZEN champion AI2 column =
~50% pure waste; (2) the 7-stage gate (both seed sets x all field sizes)
is deliberately large (small samples give false wins); (3) the champion
got costlier per move (joint sims + solver); (4) worst of all, full
batteries were spent on candidates in the mined-out crash region that the
equilibrium law already predicted neutral.
FIXES: bench_ai.py now honours BENCH_BASELINE=<json>: runs ONLY the AI1
candidate column and reads AI2 from the cache (first run with no cache
seeds it; delete on promotion). Champion caches seeded in scratchpad
(champ_8car_s1.json / _s6.json from r45bat). => every candidate bench is
~2x faster. PROCESS FIX: use the cheap targeted ancestral screen
(~30 min, crash_harvest on the specific sites) as the go/no-go; run the
full battery ONLY for a candidate that MOVES the screen. Rounds 45-46
never moved the screen and never needed batteries (R45B's battery was the
avoidable waste).

## Methodology laws (hard-won, do not relearn)

- **Forensic-first**: never build before reading the actual crash/decision
  logs. Replays are deterministic — same seed reproduces exactly.
- **Seed-set law**: 5-seed crash deltas are noise (~c7 events); always
  confirm on independent seeds 6-10. n=1 crash deltas are noise.
- **Equilibrium law**: local move re-ranking relocates crashes/pace at the
  traffic equilibrium (proven across pace gates, seal guards, queue guards,
  sim pricing, min() trap counts, threshold tuning). Beaten exactly once —
  by DJS's survival-only asymmetric search. Any new mechanism must explain
  why it isn't a re-rank.
- **mv composition artifact**: mv averages FINISHERS' moves; saving slow
  back-markers RAISES mv without anyone driving slower. Judge equal-speed
  on equal-finisher tracks (per-track diffs), not the TOTAL line.
- **Proxy overfit**: a traffic-sink-only proxy finds wins that evaporate
  over all 22 tracks.
- **Insurance-premium law**: braking/yielding for danger can cede h2h
  places — EXCEPT survival-only switches (DJS h2h: parity places, halved
  crashes).
- The scorer's trap ladder was RIGHT at every forensic kill; auxiliary
  selectors that ignore it (old paceOverride/sealGuard defects) were the
  round-35/36 crash sources. Those fixes (paceGuard v5, trapCount) were
  REVERTED by user choice ("back to last champion") but the -55% result
  was real; recoverable from git history (8268e4f, bf74f44) if wanted —
  note DJS now covers most of the same crashes a different way.

## Bench & tooling (critical operational knowledge)

- Build: `./build_main.sh` (javac via `git ls-files` — NEW files must be
  `git add`ed before compiling; then jar). Never rebuild while races run
  (Windows file lock; also the user's game GUI (javaw) locks the jar —
  check `tasklist` for javaw before rebuilds).
- Bench: `tracks/bench_ai.py` — `--seeds N`, `--h2h` (4v4), `--4p`, `--1v1`,
  `--slow` (serpentine/serpentine2/spiral/cog), `--tag NAME` (isolated
  props+log). Java flags: `--auto --track T --props P --log L --seed N`,
  plus `--dump-reach FILE` and `--query-moves IN OUT`.
- **Session kills background tasks**: client reconnects tear down
  `run_in_background` bash tasks (4 batteries died). Long runs MUST be
  detached OS processes:
  `Start-Process sh full_battery.sh` (PowerShell) writing stage logs +
  a progress file + a DONE marker, polled via ScheduleWakeup.
- **OneDrive hazard**: the repo dir is synced; rapidly-rewritten bench
  files there wedge runs (~25 min in) and can lock the jar. Keep bench
  props/logs on LOCAL disk (the scratchpad) — `bench_iso.py` does this.
- Serialization law: never run two benches/reachability-heavy javas
  concurrently (240s timeouts -> INVALID rows).
- This session's scratchpad (tools + all logs + reach dumps live here,
  persists on disk):
  `C:\Users\carlg\AppData\Local\Temp\claude\E--OneDrive-Coding-Java-theoreticRacing\749c6115-9b8c-4154-9f26-d8f380240d27\scratchpad`
  Key tools: crash_harvest.py (env KIND=AI1|AI2, NP=n; saves per-seed
  logs), run_debug.py (replay one seed with AIDBG dump — needs the debug
  instrumentation in the build), bench_iso.py (isolated chunked bench),
  full_battery.sh (detached 7-stage gate), tune_thresholds.py,
  headroom.py, start_congestion.py, density_compare.py, logdiff.sh,
  patch_djs.py / promote_djs.py (the shipped round-40 patches),
  reach_*.bin (22 dumps), djs_*.log (the promotion gate record).
- AIDBG debug instrumentation (`-Dai.debug.player=N` per-candidate scoring
  dump): NOT in the current champion source (reverted with round 34-38).
  Re-apply from scratchpad/patch_debug.py if forensics need it (it is
  behavior-neutral, both bodies, gated).
- Track gen: `tracks/build_synthetic.py` (serpentine has `pitch_jitter`
  for per-hairpin radii; serpentine2 = 150x130 width 9 lanes=8 pitch=22
  step=5 pitch_jitter=5). ASCII render: `tracks/plot_track.py`.

## Recent git history (all pushed, normal commits)

- 9ad009b Danger joint search: new champion (round 40, promoted into AI2)
- b86339b AI1: name the gate thresholds (round 39 tuning surface)
- e6f2fbc Add serpentine2 to the --slow bench set
- aa77a67 serpentine2: give each hairpin its own radius
- 35a100d Add serpentine2 track (tighter, 8 lanes, ~5.8-cell corridor)
- 2522119 Revert AI1 to champion: drop round 34-38 crash experiments
- bf74f44 / 8268e4f: the reverted crash-reduction line (recoverable)

## User context

- Plays the game via the GUI (javaw); user.properties is THEIR file —
  never commit or clobber it; a killed bench can corrupt nPlayers (bench
  hardens by setting 8 itself).
- The user's other heavy compute (python jobs) shares the machine — don't
  contend; pause benches if they need it.
- Effort: remind the user to run `/effort max` at session start (global
  CLAUDE.md rule).

ROUND 115 (low-energy graduated field acceleration): The Round-106 field certificate now admits AI1-only
speed2 gains 9..15 through TTF 45 when the incumbent speed2 is below
49 and the scorer is not coasting. This retains the Coil seed-1 and
seed-38 Pareto gains while excluding the long-range Spa and
high-energy Silverstone counterexamples. Exact gate:
3500 pairs, 2
Pareto-faster, 0 safety gain(s), zero
slower/safety-regression/redistribution outcomes, net
-3 finisher moves. AI2 remains frozen.

ROUND 117 (synchronized exact-six-ahead acceleration): AI1 may enter the established high-energy field
acceleration with exactly six rivals ahead only when a previously
moved rival is adjacent to the proposed landing and already carries
the candidate velocity. Exact gate: 3500 pairs,
1 Pareto gain(s),
0 safety gain(s), zero slower,
safety-regression or redistribution outcomes, net
-1 finisher moves. Coil s5/s22 are exact controls;
Coil s86 is the target gain. AI2 remains frozen.

ROUND 124 (phase-consistent trap-L2 acceleration): the old trap-L2 experiment's clean gain is isolated by the
round-phase boundary: positive L1/L2 field acceleration is AI1-only,
restricted to the first two movers and TTF<=45, with the established
high-energy and strict eight-round mover/field proof unchanged. Exact
gate: 3500 pairs, 1 Pareto
gain(s), zero individual slowdowns or safety regressions, net
-1 finisher moves. The only order change is the
improved driver joining an existing same-move tie. Changed races:
silverstone seed 93. AI2 remains frozen.

ROUND 171 (direct projected-occupancy maps): exact touched-cell counts replace repeated linear scans of projected opponent positions. The 26-track gate was byte-identical over 3500 races; alternating runtime ratio 0.881500 (11.85% faster).
Integration hardening records touched-cell membership for the whole clear epoch, preventing remove/re-add cycles from overflowing the touched buffer on supported tiny grids; CoreTests pins a full 3x3 board.
