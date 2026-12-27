# Theoretical Racing

A Java Swing implementation of the classic pen-and-paper [Racetrack](https://en.wikipedia.org/wiki/Racetrack_(game)) game, with deterministic computer players, exact empty-track reachability, benchmark tooling, and a library of real and synthetic tracks. **[Play it in the browser](https://senegrom.github.io/TheoreticalRacing/)**, without Java and, after the first visit, without a network.

Players draw or select a track, place their cars in the start zone, then take turns racing by adjusting their velocity vector. Each turn changes velocity by at most 1 in each axis; the new position is the current position plus the updated velocity. Leaving the track or landing on another live car crashes the player.

## Requirements

- JDK 25 or later
- Python 3.9+ for benchmark and track-generation tooling (CI runs 3.13); `tracks/build_track_from_geojson.py` additionally needs `shapely`
- `sh` for the convenience scripts

The Java game itself has no third-party dependencies.

## Two engines, one game

The desktop program and all measurements run the Java engine in `src/`. The web page runs a port of it to the language Blood, `blood/`, compiled to WebAssembly, which decides move for move the same. A change in `src/tr/logic` has to be made in `blood/` too, in the same commit; [blood/README.md](blood/README.md) says how. The automatic tests refuse a change of one engine alone (`blood/engines.py`), race both and compare the logs byte for byte (`web/tests/parity.py`). If they fail, nothing is published.

## Build and run

```bash
sh ./build_main.sh
java -jar theoreticRacing.jar
```

The build script compiles every Java source under `src/` and creates `theoreticRacing.jar` using the JDK on `PATH`.

Useful command-line modes include:

```bash
java -jar theoreticRacing.jar --list-tracks
java -jar theoreticRacing.jar --auto --track silverstone --props some.properties --log race.log --seed 1
```

## Tests

The repository keeps the core test layer dependency-free:

```bash
sh ./run_tests.sh
```

The tests cover direction/index invariants, player-kind parsing, point serialization, track geometry, structural validation of every bundled circuit, and other pure core helpers. Compilation uses `-Xlint:all -Werror`.

The AI also has deterministic golden-race regression tests (eight-car and four-car races whose normalized logs are hashed):

```bash
sh ./run_golden_tests.sh
```

And a set of regression pins for pace, mixed-field safety, field externality, and staged self-play pace, for example:

```bash
python3 tests/ai1_pace_regression.py
python3 tests/ai1_mixed_safety_regression.py
python3 tests/ai1_field_neutral_regression.py
python3 tests/ai1_staged_pace_regression.py
python3 tests/ai1_energy_pace_regression.py
```

The corpus spans short, long, congested, slow and endgame races, including the Le Mans seed-4, Monaco four-car seed-9, Nurburgring seed-19, Interlagos seed-10, Zandvoort seed-45, Hungaroring seed-13, and Le Mans four-car seed-1 counterexamples. GitHub Actions compiles on JDK 25 and JDK 26, runs the golden corpus plus every regression pin on JDK 25, and syntax-checks the Python and shell tooling.

## Benchmarks

AI measurement stays out of the fast CI tests because it is expensive. Build first (`sh ./build_main.sh`).

The campaign's primary instrument is the 8-car lap grid: every lap-capable track over a seed range, one JVM per track across a work queue.

```bash
sh tracks/fleet_grid.sh                 # seeds 1-10, as many jobs as memory holds
RACING_TRACKS=rand19,cog sh tracks/fleet_grid.sh 11-20 8
```

It writes one `<track> <seed> fin= crash= timeout= moves=` row per race plus a `FLEETDONE` summary line. The Python runner behind the shell entry point validates every completed log, publishes completion markers atomically, and returns nonzero on a failed JVM, missing result or timeout. Only successfully completed, validated courses without lap gates are marked `NOLOOP`.

Use a separate output directory for each experiment, for example `sh tracks/fleet_grid.sh 11-20 2 /tmp/fleet-candidate-s11-20`. Resuming the **same** command validates its manifest and log hashes; failed or incomplete tracks are retried. The manifest binds the results to the JAR, properties, track data, exact seeds, runner and Java runtime/options. A changed experiment or an old unmanifested output directory is rejected rather than silently reused. Aggregation includes only the selected tracks, and an OS lock prevents two writers from sharing an output directory.

`RACING_JAR`, `RACING_JAVA`, `RACING_PROPS` and `RACING_HEAP` select the build, JVM, race shape and heap. `RACING_TRACKS` selects a comma/space-separated subset from the tracks beside the selected JAR. `RACING_TIMEOUT` bounds each track batch in seconds (default 3600). Choose concurrency to fit available memory: the default heap is 8 GB **per JVM**, not for the entire work queue.

The maps of a course (its cells' legal moves, the turns to the finish and to each checkpoint, the exact race map) are computed at the start of every run, in 0.2 to 0.6 seconds on most courses and 3 to 4 on the two double spirals. Nothing is kept on disk since round 359; the folder of earlier versions, `%LOCALAPPDATA%/theoreticRacing/reach_cache` or `~/.theoreticRacing/reach_cache`, can be deleted.

An experiment runs behind `candidateSlots`: the named slots race the candidate
branch, every other car the champion (the AI1/AI2 labels alone select nothing --
both run the same policy since round 222). A promotion is measured by place, as
CLAUDE.md sets out:

```bash
# Mirrored screen: half the field candidate, then the complementary half,
# on the same tracks and seeds; head_to_head.py scores the pair.
python3 docs/experiments/duel-lookahead/run_screen.py --jar candidate.jar \
  --out /tmp/screen --tracks ALL --seeds 1-10 --players 8 --modes legacy
# Lone-candidate check: one candidate car rotated through every seat.
python3 docs/experiments/duel-lookahead/run_1vfield.py --jar candidate.jar \
  --out /tmp/lone --seeds 1-5 --players 8 --mode legacy
```

Run the screen on random, computed and scattered starts (`--modes legacy informed
scatter`) and on held-out seeds. The screen's mirrored difference is twice one
candidate car's shift; its per-car line is the lone-candidate check's unit.
Crashes and summed moves are descriptive field metrics, never vetoes. Use a
fresh output directory and unset `JAVA_TOOL_OPTIONS`, `JDK_JAVA_OPTIONS` and
`_JAVA_OPTIONS`; hidden JVM settings must not change the measured policy. See
[racing-memory.md](racing-memory.md) for the current campaign and
[AI_DEVELOPMENT.md](AI_DEVELOPMENT.md) for older-era notes.

## Performance and memory

Map preparation, in-process cache and browser-transport invariants are documented in [docs/performance.md](docs/performance.md). These optimizations are decision-invisible by design and are guarded by equivalence/regression tests.

## Replay and rule-contract tests

`python3 tests/query_replay_regression.py` records a two-lap race and replays every move through the versioned oracle, including standalone simulation queries and query-order isolation. It runs in CI alongside the existing goldens and champion pins. The core tests include illegal finish approaches, checkpoint transitions and convergence guards; the tooling tests inject failed JVMs, stale logs, interrupted runs and mismatched replay outcomes.

`tracks/oracle_roll.py` and `tracks/needle_audit.py` carry complete lap/gate state. Set `RACING_PROPS` to the recorded roster and lap profile before replaying. The legacy five-field protocol is retained with explicit first-lap defaults; it is not a full multi-lap snapshot. Older diagnostics using incomplete reconstruction reject multi-lap logs instead of silently dropping progress. See [docs/replay-protocol.md](docs/replay-protocol.md) for V2 and [docs/review-corrections.md](docs/review-corrections.md) for the finish-rule and golden-fixture changes.

`python3 tests/lap_progress_regression.py` checks the non-final endgame counterexample and compares internal TRUE rollout moves with independent oracle queries across a checkpoint. See [follow-up rule corrections](docs/followup-rule-corrections.md) for the shared event rules, solver differential tests and rendering/build checks.

## How to play

1. **Start dialog** — Configure 1–9 players, player names, colours, AI kinds, dimensions, and optionally choose a bundled track.
2. **Draw/select the track** — For a new track, click grid points to draw the left border, press OK, then draw the right border. The first border points define the start and the last points define the finish.
3. **Place players** — Click inside the start zone to place human cars; AI cars can be auto-placed.
4. **Race** — Pick NW/N/NE/W/-/E/SW/S/SE to adjust velocity by one unit per axis. Human moves are previewed before confirmation.
5. **Finish** — Cross the finish in the forward racing direction. Leaving the corridor or colliding eliminates the car.

## AI starting positions

Interactive Java and browser races default to **computed AI starts**, by the
owner's rule (CLAUDE.md): the cars take the grid in roster order, the order they
then race in, and each computer takes a best free cell on its placement turn,
after all shared maps and the exact full-race potential (for checkpoint courses)
are ready. Best is the fewest moves to finish from rest on that cell, alone: a
cell's value ignores the cars placed earlier, since they move first. Any cell
still free may be taken by a later player, and a car placed earlier may stand
where one of its fastest first moves lands, so among its best cells a computer
with a player after it keeps one whose fastest first moves neither a later
placement nor an earlier car's fastest first move can block, failing that one
whose launch they cannot close (the owner, 2026-11-01 and 2026-11-04); which
cell a later player takes, or which first move an earlier car makes, is never
predicted. Earlier human placements can overlap preparation.

The setup offers **Legacy benchmark starts**: random starts, each AI on a free
start cell, the first one in x-then-y order or, with a seed, the seed's draw
among them (since round 345 each car's own output of the seed's SplitMix64
stream; before, the cars read one `java.util.Random(seed)` in turn, which in
every seed 1-255 kept car 1 on one cell of every 8- or 16-cell grid). Headless
benchmarking defaults to random starts, because racecraft is measured from
varied starts and the pinned corpus is frozen on them. A properties file
selects the other two modes:

* `aiStartPlacement=informed` benchmarks computed starts (a seed breaks ties
  among equally good cells only). Where the exact full-race map is over its
  budget (the Nordschleife) the start is scored on the next best map, the
  distance to the first checkpoint, and the log header says
  `start-placement informed (first-checkpoint map: ...)`.
* `aiStartPlacement=scatter` is a racecraft instrument: every AI starts at a
  seeded random alive, robust state anywhere on the course, at speed, owing
  the gate ahead of it, so traffic is measured from mid-race configurations.
  Each start line then carries `vel=vx,vy gate=g`, which the offline board
  parser reads.

See [web/README.md](web/README.md) for the page.

## Configuration

Personal settings are stored in `user.properties` next to the running JAR and are intentionally ignored by Git. Missing personal settings are filled from code defaults. Benchmark defaults live separately in `tracks/bench.properties`.

Important properties include `windowX`, `windowY`, `gameX`, `gameY`, `nPlayers`, `maxPlayers`, `playerNName`, `playerNColor`, and `playerNKind` (`HUMAN`, `AI1`, or `AI2`).

## Project structure

```text
src/tr/main/          application entry point
src/tr/logic/         game rules, track IO/geometry, reachability, AI
src/tr/gui/           Swing UI and rendering
blood/                the same engine in Blood, for the web page
web/                  the web page, its build and its tests
tracks/               bundled circuits, generators, benchmark tooling
tests/tr/logic/       dependency-free regression tests
tests/ai1_*.py        champion AI regression pins, run by CI on every push
.github/workflows/    fast CI, the browser build and GitHub Pages publication
racing-memory.md      the AI campaign ledger: rounds, measurements, instruments, frontier
AI_DEVELOPMENT.md     older-era AI notes (rounds 168-177), kept as history
BRANCH_ARCHIVE.md     where the deleted development branches stay recoverable
```

`RaceAi` holds one promoted policy; the `AI1` and `AI2` kinds are two labels for it. An experiment gates its change on the car's roster slot (`candidateSlots`), and is judged by the places its cars finish in, not by the field's summed moves: the mirrored head-to-head screen (`tracks/head_to_head.py`) and the lone-candidate check (`docs/experiments/duel-lookahead/run_1vfield.py`), on random, computed and scattered starts. The owner's rules are in `CLAUDE.md`; every measured round is in `racing-memory.md`.

## License

GNU Affero General Public License v3.0. See [LICENSE](LICENSE).
