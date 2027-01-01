# The race engine in Blood

This is the engine of the [web page](../web/README.md): the course's geometry, the referee, the maps, the AI and the
interactive race, written in [Blood](https://blood-lang.org) 0.0.21 and compiled to one WebAssembly file, `web/race.wasm`.
It is a port of the desktop's Java engine, `src/tr/logic`, and decides move for move the same: a race with the same settings
and seed gives the same log, byte for byte.

**The Java engine is the reference.** Rules, geometry and AI are developed, measured and promoted there. A change there has to be
made here too, in the same commit (below); the automatic tests refuse a change of one engine alone.

## Which file is which class

| Blood | Java | what it holds |
|---|---|---|
| `course.blood`, `hypot.blood` | RaceGame, TrackGeometry, Corridor, BorderPoints | the course from its two borders: walls, corridor, grid, gates, legal moves |
| `drawing.blood` | RaceGame.clickedOK, TrackGeometry | what makes a drawing a course |
| `referee.blood` | RaceGame.evaluateMove, commitMove | what a move is worth, whose turn it is, who comes where |
| `maps.blood` | Reachability, RoadMoves, GateFixedPoint | moves to the finish and to each gate, live and robust states |
| `race_map.blood` | OptimalPotential | the exact map of the whole race |
| `roadmap.blood` | RoadMap | which way is ahead |
| `ground.blood`, `outlook.blood`, `caches.blood` | the readers in Reachability and RaceAi | what the AI asks of a course, nine moves at once, and small tables of the answers |
| `think.blood`, `glance.blood`, `board.blood`, `memo.blood` | RaceAi, RaceAiTactics, RaceAiMoveMemo | the AI: decisions by the full policy and by the score, forecasts |
| `duel.blood`, `endgame.blood`, `reach.blood` | RaceAiDuelSearch, RaceAi's endgame solver | the proofs for the last two cars, and cheap reasons why there is none |
| `closing.blood` | RaceAiClosing | in a duel, which landings a car leaves out because the rival can close them |
| `shown.blood` | RaceAiShown | which rivals have shown their top speed; the forecasts let them drive no faster |
| `proof.blood` | RaceAiPrivateLane | the private-lane proof |
| `traffic.blood` | ChooserTraffic | which rival matters most |
| `start.blood` | StartPlacement, RaceGame.findStartPosition | where the cars start |
| `field.blood`, `session.blood` | Reachability's daemon, RaceGame's public methods | a course being prepared; a race as a person plays it |
| `bridge.blood`, `json.blood`, `properties.blood`, `web.blood` | `java/tr/logic/BrowserBridge.java` | the page's calls and answers |

Programs that hold it against Java: `run.blood` (whole races), `drive.blood` (every decision of finished races again), `replay.blood` (the
referee over finished races), `played.blood` with `facts.blood` (recorded sessions, and what the maps say about a course).
`*_tests.blood` and the tests inside the files run with `blood test`.

## Building

Blood 0.0.21 with clang 18.1.3 and lld 18 (Ubuntu 24.04 has both). The release and its SHA-256 are in
`.github/workflows/browser.yml`; Linux computers with these versions give the same bytes (tried on x86-64 and ARM).

```sh
cd blood
export BLOOD_QUERY_V2_COLD=1      # always: without it a second build can link old code (anomalyco/blood issue 2519)
export BLOOD_CC=clang-18 BLOOD_WASM_LD=wasm-ld-18
blood check                       # names, types, ownership
blood test --release
blood build race.run.main -o /tmp/run
cd ..
python3 web/scripts/engine_module.py build    # writes web/race.wasm and web/race.json; engines.py renew does it too
```

`web/race.wasm` is checked in, so building the site needs no compiler. `web/race.json` names the compiler, the build line and
the checksums of the sources and of the module. `engine_module.py check` compares them (every build and
`web/tests/test_engine_module.py` do), and the automatic tests build the module from its sources again and compare it byte for
byte (`engine_module.py verify`). A new function in any file here, in the programs of the tests too, can move the number of a type in
the module: then its bytes are others, though its code is the same.

## After a change of the engine

1. Make it in `src/` as always, with its measurements.
2. Make it here.
3. `python3 blood/engines.py renew` races all races of `races.txt` in both engines. If all go the same, it writes the checksums
   of the logs and of both engines' code into `races.txt`, records the sessions anew, plays them here and builds `web/race.wasm`.
   If one goes otherwise, it writes nothing and shows the first move that differs. It needs JDK 25 and the compiler and takes
   about three quarters of an hour of processor time; `--jobs` says how many races at a time, each of Java's with up to 2 GB.
4. If a fleet has measured the change: `python3 blood/engines.py fleet LOGS` races all its logs here. That is the proof; the
   recorded races are a sample (below).
5. Commit `src/`, `blood/` and `web/race.*` together.

A new or changed course in `tracks/` needs `renew` as well: races and sessions run on it, and the sessions choose their courses by
their place in the list.

After a merge of two branches that both changed the engines, take either side of `races.txt`, `web/race.*` and `sessions/` whole, add
the other side's new races with a dash for their checksums, and renew.

To find the reason for a difference, race it in both engines, or have every decision of Java's log taken again in the position Java
had, whatever came before:

```sh
sh build_main.sh
printf 'nPlayers=2\nlaps=3\naiStartPlacement=legacy\nplayer1Kind=AI1\nplayer2Kind=AI2\n' > /tmp/race.properties
java -jar theoreticRacing.jar --auto --track monza --props /tmp/race.properties --seed 1 --log /tmp/java.log
(cd blood && blood build race.run.main -o /tmp/run && blood build race.drive.main -o /tmp/drive)
/tmp/run tracks/monza.track /tmp/race.properties /tmp/blood.log 1 && cmp /tmp/java.log /tmp/blood.log
/tmp/drive tracks/monza.track /tmp/java.log
```

**A change of one engine alone** is refused. Comments, blanks and the files `*_tests.blood` do not count. If it can alter no decision,
because it only makes the code faster or tidier, or if it repairs the port where that was wrong, or changes in Java what the port
does not have (below), say so:
`python3 blood/engines.py renew --alone "why"`. That engine then has to give the recorded logs and sessions, and the reason goes into
`races.txt`. (For a repair of the port add the race that showed the fault, with a dash for its checksum.)

What notices what was forgotten:

| forgotten | noticed by |
|---|---|
| the change in the other engine | `python3 blood/engines.py check`, which needs only Python: the automatic tests begin with it |
| `renew` after a change of both | the same |
| the module, after a change here alone | `web/tests/test_engine_module.py` and `web/build.sh` |

How much the races notice: 53 small changes were planted in the engine, one at a time, a number moved a little or a rule left out. Two of
them can alter no decision. Of the other 51 the races notice 44, 41 of them also through races that had not been chosen for that change,
and the recorded sessions one more. For the last six no race of the fleet was found that notices them. So equal races are strong
evidence for a port, not a proof. And no race of AI cars has a slower one in it: what the AI makes of a rival's top speed
(`shown.blood`) only the sessions of the kind `slow` and `shown_tests.blood` hold.

## Where the two part on purpose

- A drawn course that Java refuses is raced here: one too wide for Java's heap, one with a way home of 32,768 moves or more.
- Where Java's heap has no room for the exact race map, its cars race laps by the way to the next gate alone. Here the map is always
  made, so there is nothing of that, and a change of that code in Java needs no twin: `renew --alone` says so. What does not fit into
  the four gigabytes of a WebAssembly module is not raced at all: a drawn field of 500 by 500 cells can come to that from five laps on.
- `aiStartPlacement=scatter`, a mode for measurements that the page does not offer, counts as `informed` in the interactive race.
  `run` knows it.
- Of two faults in one request the other one may be named. After a refused seed a race can still be made here.
- Numbers in settings are made of the digits 0 to 9; Java takes those of other scripts, too.

## Recorded sessions

`sessions/` holds 51 sessions of random players on the page's calls, of eleven kinds: AI cars alone, persons, both, drawn courses,
sketches that are none, loops that do not close, narrow roads, high speeds, the turn limit, odd settings, a person with a lower top
speed among AI cars. `java/` is what records them: the
desktop's engine with stand-ins for its windows, the class that answered the page's calls until the page had this engine
(`BrowserBridge`), and the players (`SessionProbe`). Each session also holds one number for every kind of answer Java's engine
gives about the course; `played.blood` compares them.

## Writing Blood here

- `@overflow(wrap)` where Java's arithmetic may run over, and where speed counts. Without it an overflow stops the program.
- A `let` of an array or a struct is a copy, never a second name: `let xs = b.x; xs[0] = 5` changes nothing in `b`.
- `Math.hypot` and `Math.round` have versions of their own here (`hypot.blood`, `course.blood`): the library's differ.
- Ties keep Java's order: accelerations 0 to 8, `<` or `<=` as there.
- Many of Java's named numbers are plain numbers here, some in several places: look for all of them. The speed cap of 12 is none that
  can be changed: tables, rows of 25 bits and state numbers are laid out for it.

Blood is young; its makers call it a pre-alpha. So its version is pinned with the checksum of its archive. The automatic tests fetch
that from GitHub and build the module anew each time. Were it gone, the page would go on working, but nothing could be published, no
text either, until those steps find a compiler again.

The compiler's licence texts are in `licenses/`; parts of its library are in the module, so the page publishes them.
