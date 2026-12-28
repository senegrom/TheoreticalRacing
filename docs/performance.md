# Performance and memory invariants

The optimizations in this document are intended to be decision-invisible: they
remove repeated work and bound retained/search memory without shortening an AI
search, changing a score, or changing referee rules.

## Maps by place (round 359)

A map used to hold every board cell times 625 velocities. A move can only start
from a cell of the corridor or the grid, or from one of the few cells beyond a
closing edge: 6 per cent of Monaco's cells, 3 of the Nordschleife's. `RoadMoves`
numbers these places and lists each place's moves once, as 25 rows of 25 bits
(legal; over the finish line with a legal run-up; over the pocket of the grid).
A state is a place and a velocity (`Reachability.aliveIdx`); the cells that are
no place share place 0, where nothing is alive, so a reader needs no special case.

The searches run backwards from the moves that end them. A state found tells the
move that led there; the states that could make that move are three rows of three
bits, and one mask operation a row finds the new ones. Sets of states (alive,
roomy, fault tolerant) are rows of bits too, and two ways on are counted for 25
velocities at once.

The road itself is arithmetic on the course's corner points (`Corridor`): walls
are tested in whole numbers, and of the moves they leave only those over a closing
edge or from the grid beside the corridor have their points tested one by one.
`RoadTests` holds both against the referee's shapes on shipped and made-up
courses, and the maps of five courses against hashes from the engine before.

All maps of all 84 courses take 20 s on the bench box, one after another in one
JVM, and their exact race maps at three laps another 10 s (round 361); the old engine needed
335 s cold for the maps of 80 of them. That is no more than loading them from a
file took, so no file is kept. (The web page has an engine of its own, `blood/`,
with the same maps.)

## Checkpoint map construction

Lap/checkpoint seed discovery evaluates each resulting movement segment once,
then distributes the seed to all predecessor velocities that can produce that
segment. The previous nested predecessor-velocity/acceleration loops re-ran the
same geometry and landing tests up to nine times.

A completed lap-map product (gate distances, robust sets, coherent alive set and
all derived driving certificates) is memoized as one immutable bundle. Reuse is
all-or-nothing; restoring only the finish map without its coherent lap products
is forbidden. The in-process memo is byte bounded and LRU-evicted.

`-Dtr.reachMemoBytes=N` can reduce the reach/lap memo allowance for diagnostics.
Zero disables retention. The normal limit is adaptive to the JVM maximum heap
and capped at 384 MiB.

## Exact full-race potential

The exact map is worked out stage by stage (a stage is the number of gate events
still owed), each by a breadth-first search backward from the moves through its next
gate. Since round 361 a stage entered by the same moves as one some laps nearer the
finish, all of them farther by one number, shares its table. The 73 lap courses take
three tables at one lap and four to eight at three laps and at 99, the Nordschleife
41 MiB; a loop whose best average lap is no whole number of moves repeats every few
laps and takes a few more. So the laps hardly matter for its room; only on a heap that is
nearly too small does a long race go without the map that a short one has.

Its room is what the maximum heap leaves after a fixed reserve: a quarter, 512 MB at
least, eight tables on a very large course. GC timing is never used to decide whether an exact
map exists, because that would change AI choices between identical races. Where the
tables do not fit (on the largest bundled courses below about 700 MB of heap), the race
is run without the map, and a headless run says so; the fleet runner refuses such a race. (A
drawn course too wide for the heap is refused before that, for its other maps.)

`-Dtr.optimalBuildBytes=N` lowers that room for diagnostics; 0 switches the map off.
`-Dtr.optimalMemoBytes=N` controls the byte-bounded LRU memo of completed exact
potentials; zero disables retention.

## One preparation thread

The daemon builds the table of moves, the finish map, the lap maps and the exact
race map one after another. A worker that built the exact map beside the others
(September 2026, 20 per cent of the wait on Circle) left with round 359: the whole
preparation takes less than its overlap saved.

## Browser snapshots

The first engine state and explicit resynchronizations are full snapshots.
Subsequent action replies carry a revisioned delta:

* geometry is sent only when its revision changes;
* unchanged players are omitted;
* history normally appends only new points;
* Undo or any non-prefix history change sends a replacement history;
* a base-revision mismatch fails closed so the caller can request a full state.

`Engine` (`web/engine.js`) puts a complete immutable state together for the page,
so this is only about transport. It does not move game logic into JavaScript.

## Bounded measurements

On a warmed JDK 25 run with two eight-car, three-lap seeds and a 2 GiB heap,
the combined checkpoint deduplication plus complete-lap reuse reduced elapsed
runtime from 11.44 s to 3.99 s on Circle and from 14.80 s to 10.31 s on Lobe2.
The complete logs were byte-identical in all four paired races. These are local
native measurements, not mobile-browser timing claims.

For a 978-move three-lap Circle race on the page, serialized action replies
fell from 11,639,574 bytes to 464,089 bytes (96.0% less), while the game log
remained byte-identical. This measures transport payload, not wall-clock speed.

Performance changes must continue to pass the map-hash/race-log equivalence
checks, core solver tests, golden/champion regressions and browser parity gates.
