# theoreticRacing — instructions for coding agents

The live authority for the racing AI campaign is `racing-memory.md` (newest
entry first). Read its top entries before changing `src/tr/logic/RaceAi*.java`
or the maps in `Reachability.java` / `OptimalPotential.java`, and add an entry
there for every change you push: what it does, and what it measured.

## Two engines, one game

The desktop runs the Java engine in `src/tr/logic`, the web page a port of it in
`blood/`, checked in as `web/race.wasm`. They decide move for move the same, and
Java is the reference: measurements, fleets and promotions stay with it. A change
in `src/tr/logic` is finished only when it is made in `blood/` too, in the same
commit (`blood/README.md` says which file is which class):

- `python3 blood/engines.py renew` races all races of `blood/races.txt` in both
  engines. If all go the same it records that, records the sessions anew and builds
  the module. Commit everything together.
- If a fleet has measured the change, `python3 blood/engines.py fleet LOGS` races all
  its logs with the port. That is the proof: the recorded races notice most small
  changes of the AI, not all.
- CI refuses a change in the code of one engine alone (`python3 blood/engines.py
  check`) and publishes nothing. A change that only makes one engine faster or
  tidier, a repair of the port, or a change in Java of what the port does not
  have (blood/README.md) needs no twin: `renew --alone "why"`.

## Racecraft evaluation rule (decided by the owner, 2026-09-07)

We care about **lexicographic performance**: every car races for its own
finishing position first and its own time second. Judge a policy by how the
cars running it finish, not by the field's summed moves.

- Every agent tries to be as fast as possible. A move by the winner that slows
  the second car is **not** to be punished.
- Forcing a rival into a crash is legitimate racecraft and is **not** to be
  punished. A car that can be forced out has itself to blame for being there:
  the burden is on every car never to enter a state a rival can close.
- **No active cooperation.** The car behind must never let the car ahead win;
  no yielding, no waiting, no team play of any kind.

Consequences for measurement. Where a change touches how cars interact, the
criterion is the head-to-head place comparison: run candidate cars and champion
cars in the SAME races, mirror the slot assignment so grid advantage cancels,
and compare their finishing places (`tracks/head_to_head.py`). A car that
crashes already scores as that car's last place, so mean place prices safety
correctly and needs no separate gate.

The fleet's summed-moves and crash counters are FIELD metrics. They never
veto a candidate. In particular a faster leading car whose pace costs the
second car a crash is an improvement, and a field made entirely of the
candidate is allowed to crash more often than the champion's field. Report
those numbers as description, never as a rejection.

## Rank-first rule (decided by the owner, 2026-09-23)

Wherever the AI compares simulated outcomes -- the chooser, the danger and
thread searches, every pace override -- it ranks the mover's **place first
and its time second**. A rollout in which a rival finishes ahead of the mover
is worse than any rollout in which fewer do, whatever the times; finishing
first and being classified behind a finisher are never the same verdict. The
rollout verdict carries it: `ahead * VERDICT_PLACE_STRIDE + time`
(`RaceAi.rankVerdict`), identical to the old verdict when nobody finishes
ahead. A forecast that leaves the mover doomed, with no finite distance at its
end, ranks below any live one, whatever the finishers ahead (owner,
2026-10-31; `RaceAi.ppDoomed`). This is mandatory, not a tuning: a candidate
that ranks outcomes by time alone does not conform, whatever it measures.

## Single-player rule (decided by the owner, 2026-09-21; literal since 2026-09-23; dead ends 2026-12-29)

With **no live rival within 20 cells** (Chebyshev), a car races the
single-player optimum: the exact solo descent (the round-214 alone path),
exactly as it drives alone. One exception (owner, 2026-12-29: "yes" to looking
for dead ends at any distance; round 363): with one live rival left, however
far away, it leaves out the landings that this rival can close within eight of
its moves, while another one is open, and descends with the fastest of the
others. Where none is open, and for a car that has nothing to lose (behind that
rival, in its last lap or on a course without laps), it leaves out only those
after which the rival holds a proven win. Lap races descend the exact potential;
point-to-point courses (laps disabled) build none, so since round 279 they
descend the reachability map, which is the exact distance to their one
crossing. The faithful joint world (the round-260 chooser) is consulted only when a rival is within that distance.
Round 261 priced the chooser gate at +0.001 places in 8-car packs (81 of 84
boards tied) and +0.004 on scattered starts, all of it one synthetic course;
round 267 priced the solo descent at 20 cells instead of 40 at -0.000 on
random and held-out starts, -0.005 scattered, +0.001 computed and +0.008 in
duels (one course, hybrid1). The owner takes that for the guarantee.
`AI1_CHOOSER_MAXDIST` in `RaceAi.java` is the rule's constant for both;
changing it is a rule change, not a tuning, and needs the owner.

## Starting-grid rule (decided by the owner, 2026-09-24)

The starting grid is a fully legal place for a car until that car first
leaves it; it may make any number of moves inside it first (rarely smart).
After its first landing outside the grid, the parts of the grid outside the
corridor are off the track for that car. The referee implements this exactly
(`Player.leftGrid`, `RaceGame.touchesPocket`). The AI approximates it
cheaply, by the owner's design: until the deciding car has passed its first
checkpoint it models every car on the track with the grid, afterwards on the
track without it; a car still on the grid by then is not worth modelling.

## Computed-start rule (decided by the owner, 2026-10-02; later placements 2026-11-01; earlier launches 2026-11-04)

With computed starts (`aiStartPlacement=informed`: the desktop and browser
default; headless runs ask for it) the cars take the grid in **roster order**,
the order they then race in. Each car takes a best cell among those the cars
before it have left free; a cell's value ignores those cars, since they move
first. Best is the single-player optimum, the fewest moves to finish from rest
on that cell: the exact full-race potential on lap races, the reachability
map on point-to-point courses, and where the heap has no room for the exact
map the next best map, the exact distance to the first checkpoint,
which the cars then race by (`StartPlacement`). The first car's advantage is
accepted.

"Cars should also consider where other cars may place" (owner, 2026-11-01;
round 339). Any free starting cell may be taken by a later car, AI or human,
and that car still stands there when this one first moves. A starting cell's
fastest first moves are the first moves that achieve its value from rest
without finishing (the referee exempts a finishing move from bodies); one is
exposed where it lands on a free starting cell. The earlier cars move first
and may then stand where their own fastest first moves land, so one is also
exposed where it lands on a landing of an earlier car's fastest first moves:
every landing of every fastest first move of every earlier car counts,
whichever that car takes (owner, 2026-11-02: "Yes, screen the variant";
2026-11-04: "yes, do it"; round 342). Among its best cells a car keeps those
with no exposed fastest first move; failing those, the ones with at least one
fastest first move that is not exposed, which neither a later placement nor
an earlier car's fastest first move can close; failing those, all of them.
The last car to place keeps all its best cells. No car predicts which cell a
later car takes or which first move an earlier car makes, and no car
simulates or replays placements or the race: a start-ties replay was rejected
as too complicated.

The cells a car keeps are equally good: they go to the seed's draw, or
without a seed to the first cell in x-then-y order. A human takes any free
cell on its turn; placement Undo takes back that cell and every AI cell after
it, which then choose again. Changing what "best" or "exposed" means, pricing
the earlier cars in any other way, or adding any lookahead, is a rule change
and needs the owner.

## Measurement discipline

- Any change that can alter a decision gets a fleet grid before it ships
  (`tracks/fleet_grid.sh`; 730 races a seed slice), on random starts
  (`aiStartPlacement=legacy`, the headless default), computed starts
  (`aiStartPlacement=informed`) and scattered starts (`aiStartPlacement=scatter`).
  A few dozen races rank candidates; they do not clear them.
- Correctness fixes that the fleet clears ship even at noise cost; pinned
  artifacts are re-frozen from measurement, with the reason beside the number.
- Before a promotion, also run the lone-candidate check
  (`docs/experiments/duel-lookahead/run_1vfield.py`): one candidate car
  against n-1 champions, rotated through every seat and paired with the
  all-champion race on the same track, seed and seat. It answers whether the
  candidate gains places on the current champion as a lone entrant, which
  the mirrored half-and-half screen does not (owner, 2026-09-23). Keep the
  all-champion race although, with every seat raced, it adds exactly (n+1)/2
  to the place reading: it is the only race where a policy meets nothing but
  its own kind, so a policy that behaves differently there (cooperating with
  copies of itself, say) shows only in it (owner, 2026-09-29).
- Build with `sh build_main.sh` (JDK 25, warnings are errors); run
  `sh run_tests.sh`, `python tests/golden_races.py` and every
  `tests/ai1_*_regression.py` before publishing, and after a change in
  `src/tr/logic` what "Two engines, one game" asks for.
- Never edit `user.properties`; never regenerate fleet tracks in place; do not
  change tooling under `tracks/` while a fleet grid is running, the runner
  binds it into the grid's manifest.
