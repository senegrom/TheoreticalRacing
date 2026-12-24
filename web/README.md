# Theoretical Racing — browser edition

**[Play on GitHub Pages](https://senegrom.github.io/TheoreticalRacing/)**

A native HTML/Canvas interface around the original Java engine. Like mahjong,
decisions live in one engine, not in a separate JavaScript ruleset. The engine
runs locally in the browser through the pinned CheerpJ 4.3 Java 17 runtime.
Players need no Java installation, account, game server or browser plugin.

## Hosting and automatic updates

The site tracks `master`. Every push to `master`, including documentation-only
and ledger changes, runs `.github/workflows/ci.yml`, which calls the browser
workflow at the **same commit**. A documentation successor can cancel a pending
code release, so it must build and validate its own publishable artifact rather
than skip the unpublished code. Only pull requests use browser path filtering.

Publication requires full engine CI, native parity, and both real browser suites.
Engine CI includes JDK 25/26 builds and core tests, tooling checks, headless smoke,
query replay, lap progression, the golden corpus, every champion regression pin,
and benchmark failure propagation. A failed, skipped or cancelled dependency
prevents publication; green browser parity cannot override a failed engine test.
The exact tested artifact is deployed to GitHub Pages only while its commit is
still current `master`. Manually dispatch CI at current `master` to recover a
cancelled publication; a superseded run cannot publish over a newer revision.

The repository's Pages publishing source is **GitHub Actions**. There is no
generated branch to edit: the artifact is served straight from the run that
built it, which is why deleting the old `gh-pages` branch cost the site
nothing. The published site still includes `source.tar.gz` (corresponding AGPL
source for the exact commit) and `deployment.json` (that commit and the
repository). After deployment the workflow plays a real Java race against the
public URL, and saves the evidence as `live-pages-evidence` in Actions.

The publish job empties a staging folder under `RUNNER_TEMP` before
downloading the tested artifact -- the one both browser suites raced, since they
download it from the parity job rather than rebuild. The build's
`asset-manifest.json` binds every file to its SHA-256 digest and source commit;
missing files, altered files, symlinks and leftovers fail publication. Matching
source is archived from that exact checkout, then hashed into the manifest too.
The page links current `master`, the exact corresponding source archive, and
the immutable build commit. The commit link is stamped before the artifact is
hashed and tested; publication does not rewrite the tested HTML. Local builds
without revision metadata leave the commit link hidden rather than guessing.

General CI and browser publication share one engine test definition through
`workflow_call`. The browser job depends on its own validation result instead of
polling unrelated CI runs. Changes to that definition or any track-tooling input
also trigger browser validation. The expensive manual promotion battery remains
separate; publication does not claim to have run it.

Public verification first waits for a cache-busted `deployment.json` matching
`--expected-sha` and the repository, then starts gameplay. An older functioning
site cannot satisfy the revision gate. Publication jobs queue without cancelling
one another, and a final guard refuses a candidate that is no longer current
`master`. Thus an old workflow rerun cannot roll back the site or cancel a newer
run. A skipped superseded build can be replaced by dispatching the workflow on
current `master`, including when the newer commit was only a ledger edit.

No personal access token is stored in the repository: deployment uses the
run's own OIDC identity, so the workflow needs `pages: write` and
`id-token: write` and no write access to repository contents.

## Build and play locally

The browser build needs JDK 19+ (the reproducible jar's `jar --date`), Python 3.9+ and the pinned icon-export dependencies in `web/requirements-icons.txt` (CairoSVG uses the system Cairo library). Desktop/parity tests require
the repository's supported JDK 25+.

```sh
python3 -m pip install -r web/requirements-icons.txt
sh web/build.sh            # RACING_NO_TABLES=1 sh web/build.sh: without the courses' tables
python3 web/serve.py --port 8080
# Open http://localhost:8080
```

The build also prepares every course once for its table of checked moves: three
JVMs of up to 3 GB each, for some minutes. A local site built without the tables
races the same; first races on it start later.

Serve the contents of `web/dist` over HTTP(S) with byte-range support (206 /
Content-Range). Subdirectory hosting is supported. Opening `index.html` as a
`file:` URL does not work. The standard `python -m http.server` also lacks
byte ranges; use `web/serve.py` or `npx http-server web/dist`. The app checks
host compatibility before starting Java. A prebuilt `browser-webapp` artifact
is available from the workflow for other static hosts.

## What is preserved

* Rules, finish approaches, checkpoints, laps, collisions, retirement, turn
  ordering and undo enter the original `RaceGame` methods.
* AI1 and AI2 use the original promoted `RaceAi` policy, not separate invented
  difficulty levels. The full reachability computation and search are retained.
* All 84 `.track` files are copied byte-for-byte. The original Java parser
  exports the catalogue. `track-hashes.json` and `engine-sources.json` allow
  independent audits.
* Interactive AI starts use the completed shared maps and the positions already
  placed, and, except the last to place, prefer a best cell whose launch neither
  later players nor the earlier cars' fastest first moves can block. Seeded
  randomness breaks only ties among equally good cells. Explicit legacy
  placement keeps the seeded-random/first-free starts for benchmarks.

Both hosts compile the same shared `src/`, including the computed placement
policy described below. At build time, `scripts/prepare_sources.py` adapts Swing
hosts and counted Java 21 list conveniences to Java 17, schedules distance BFS
in the preparation daemon, and adds erasable output-only map-progress hooks.
Upstream drift fails the build. Driving AI, placement scoring and move-query
sources are byte-for-byte copies; the browser does not substitute its own policy.

`java/tr/logic/BrowserBridge.java` exports snapshots, queries the existing live
referee for previews and forwards commands to the public methods used by Swing.
Canvas renders Java's actual corridor and exact finish segment; it never decides
legality. One dedicated Web Worker owns each Java runtime. Starting a new race
or stopping work terminates the old worker immediately.

## Interface

Configure 1–9 human/computer drivers, colours, names, order, track, laps and an
optional seed. Draw custom tracks through the original validator. Use touch,
mouse or coordinate inputs for placement/drawing, and pan, pinch, zoom, fit or
focus the board. Keyboard controls are explained in the in-app help.

Select a move to preview, then confirm it. Crashes require separate consent.
Undo restores the human decision and intervening AI replies. AI pause, step
and pacing affect scheduling only. Exported logs retain the original format.
Settings are saved locally when storage is available; active races are not
restored after reloading or leaving the page.

## Verification

```sh
sh run_tests.sh
sh web/build.sh
python3 web/tests/parity.py
python3 web/tests/server_test.py
node --test web/tests/engine.test.mjs
python3 -m unittest discover -s web/tests -p 'test_*.py'
python3 -m pip install playwright==1.57.0
python3 -m playwright install chromium webkit
python3 web/tests/browser_e2e.py --browser chromium
python3 web/tests/browser_e2e.py --browser webkit
python3 web/tests/browser_e2e.py --browser chromium --url https://senegrom.github.io/TheoreticalRacing/ --expected-sha "$(git rev-parse HEAD)"
```

Parity compares complete desktop/adapter logs byte-for-byte for all 12 existing
golden races plus unseeded AI1, negative-seed mixed AI1/AI2 and multi-lap races
in explicit legacy mode, and two computed-start races (17 complete pairs).
It checks original golden hashes, original finish/checkpoint/rollout/geometry
contracts, repeated previews, crash consent, undo including AI replies, drawing
and validation. Existing fixtures are not rewritten. Computed placement also
has an independent forward-search oracle and deliberately delayed preparation
tests, including a mixed human/AI roster. Track/source hashes are verified,
and the publisher has offline transport-contract tests.

Chromium and phone-sized touch WebKit run the actual CheerpJ JVM and match a
complete legacy race against its existing Java golden and a computed-start race
against a separate native-derived fixture. Both check the exact full-race map
barrier on a closed course and exercise human placement,
repeated previews, confirmation, undo, session replacement and custom drawing.
Mobile tests also check that confirmation is visible on the initial screen.
Screenshots and logs are saved on success or failure. `--ui-only` is explicitly
not a runtime/gameplay test; `--url` requires `--expected-sha` and exercises an
already deployed site only after verifying its revision.

## Runtime, resources and licensing

Large circuits retain the original exact reachability calculation and can need
substantial startup time and memory, particularly on phones. Preparation or
failure is reported rather than substituting a weaker AI. Keep the tab visible
to run computer turns.

Unlike mahjong's bundled Rust/Wasm engine, this app loads Java from
`https://cjrtnc.leaningtech.com/4.3/loader.js`. It needs network access and is not
an offline/self-contained PWA. The home-screen manifest does not install an
incomplete service-worker cache. Game decisions run locally; the runtime is
third-party code downloaded by the browser.

Every build stamps one engine identity into both `racing.jar` and the worker
(`web/scripts/engine_identity.py`). For a few minutes after a deploy a browser
cache can pair a page with a jar from the other side of it; the worker then
refuses to race and asks for a reload instead of failing midway. The map
caches the engine keeps in the browser's storage are bounded: each new race
keeps its own maps and the most recently written others within 1 GiB.

The first race's Java VM starts loading when the page opens, while that race is
being set up (not where the visitor asked the browser to save data).

The table of checked moves of every bundled course but the Nordschleife is built
with the site (`web/dist/tables`, 8 KB to 1 MB a course, 164 KB on average,
`BrowserBridge tables`), so a first race on it loads the table instead of checking
every move's geometry. A drawn course has none and computes its own.

The engine lets its maps take three quarters of the memory Java reports as
available, in the browser 768 of 1,024 MiB. The Nordschleife, Le Mans and the
Nürburgring are over that (2,648, 971 and 934 MiB by the engine's count) and cannot
be raced in the browser.

Every race starts a new Java VM. The finish and driving maps and the table of
checked moves are saved in the browser's storage, and the next race on that course
loads them (`browser_e2e.py` asserts both); the lap maps and the exact
race map are built again for every race. CheerpJ 4.3 stores nothing on
`ByteBuffer.putShort` at an even position: write shorts as two bytes in anything
the browser has to read back.

Game and adapter retain AGPL-3.0. CheerpJ has its separate
[Community License](https://cheerpj.com/docs/licensing.html), covering personal
and FOSS projects with attribution; other uses or runtime self-hosting may need
a commercial licence. Keep the app's runtime credit and game-source links.

The port started from `b9471692e748c7a6c9d509e6b5992d1f7e8d8268`. It now follows
the shared engine on `master`; its immutable build-source link identifies the
precise revision. Computed starting placement is an intentional shared policy
change, not a browser-only optimisation. Engine/track edits must rerun the
differential and real-browser checks before publication.

## UI and installed-app review

The browser/Apple icon family is generated from `branding/racing-icon.svg`;
see `branding/README.md`. The Install button explains Home Screen / Dock setup.
Standalone mode includes safe-area spacing, and touch text inputs avoid Safari’s
small-input zoom. This is still an online web app; active races are not persisted.

UI regression coverage (`python3 web/tests/ui_e2e.py`) uses isolated presentation
fixtures, not an alternative game engine. It checks setup validation, narrow and
landscape layouts, long names, keyboard/touch controls, stale downloads, setup
cancellation, errors, notification dismissal and icon declarations. Actual Java
runtime gameplay is checked separately by `browser_e2e.py` on both browser engines
and the deployed public site. Device-level iOS Home Screen installation cannot
be automated by these desktop WebKit tests and should also be checked on an iPhone.


## Responsiveness and honest progress

The Java runtime now runs in a dedicated Web Worker, not on the page's event
loop in an iframe. Each operation shows a spinner, an elapsed-time counter and a
progress bar. Track preparation reports actual phases and percentages of the
current finite scan. BFS and AI search have unknown final work sizes: they use
indeterminate bars (with explored-state counts where available), never an
invented percentage or ETA. Pause takes effect after the current AI turn; Stop
race terminates it immediately and explicitly discards that race.

The three-minute boot and five-minute operation watchdogs measure silence,
not total elapsed time. Changed runtime stages or progress counters restart
monitoring; repeated counters do not count as advancement. Silence produces a
visible warning with **Keep waiting** and **Stop race**, never an automatic
termination. Keep waiting retains pending calls and restarts monitoring; genuine
progress dismisses the warning automatically. Explicit worker failures still
terminate and reject outstanding calls. No watchdog changes the AI search or
its outcome. Deterministic clock tests cover the old five-minute race-loss bug,
late completion, duplicate telemetry, cancellation and fatal failures.

`instrument_progress.py` inserts only tagged, output-only statements in the
browser copies of Reachability, OptimalPotential, StartPlacement and geometry setup. Removing
those lines and reversing the two audited startup-scheduling edits recovers the
shared source exactly, which CI asserts. Instrumentation does not change AI
policies, traversal order, bounds, geometry, caches or tracks. The full parity corpus still
checks complete desktop/browser race logs. Progress instrumentation is not used
as an AI cutoff or a search budget. Readiness polling transfers only a small
status object instead of repeatedly rebuilding/rendering full race snapshots.

Physical icon filenames now include both the Racing name and a revision, so
iOS and tab icons do not depend solely on a query-string cache buster. The app ID
and start URL remain unchanged. This does not edit the separate PlateLoader app
or clear another app's data. An existing Home Screen shortcut may still need to
be removed and added again from the Racing page to refresh its saved icon.


## Stable race layout and preparation stages

The activity slot stays mounted during the whole race, including the delay
between computer turns. Its title, progress, elapsed time and warning/Continue
slots have fixed dimensions. The acceleration pad and confirmation button also
stay mounted on AI turns (disabled), rather than changing the control layout.
Driver names, status, telemetry, results and notifications cannot resize the
board or move the pad. Normal resizing/rotation and explicit pan/zoom still work.

Startup has two distinct indicators: the current scan/search, and a checklist
with a second progress bar for **completed prerequisite stages**, not elapsed
or remaining time. The actual Java geometry selects six stages for a single-lap
course (runtime, geometry, distance map, cache check, finish routes, driving
maps) or nine when lap maps are needed (lap routes, lap safety, lap driving).
A checkpoint course with an AI adds an Exact race map stage, ten in all;
this was formerly a lazy calculation on the first AI driving turn. Computed
starts also add a final Starting alternatives scan: seven stages on an open
single-lap course, eleven when exact checkpoint-aware race maps are needed.
When computed starts build the exact map beside the reachability maps, its
work shows as activity until those reach lap driving, so no stage is marked
complete while it still runs.
Validated cache hits can satisfy stages without recomputation. Checkpoint
convergence and the different braking/safety passes remain visible within their
stage; there is no guessed time percentage or fixed number of convergence rounds.

One RaceGame owns one Reachability and one RaceAi controller, shared by all
1–9 drivers. The map build does not depend on their chosen starting positions.
A confirmed preset starts preparation immediately; a custom drawing starts it
only after both valid borders are confirmed. Distance BFS now joins the existing
background preparation thread, so it too can overlap car placement. No additional
worker, per-driver map copy, geometry rebuild or weaker search is introduced.
Start-cell display is cached once inside the start-zone bounds, retaining the
exact original x-then-y cell order and checking occupancy on each snapshot.

Starting-cell **selection** is now computed by default in interactive Java and
browser games. Each AI waits for all shared maps (including the exact full-race
potential on checkpoint courses AND the shared start table), then scores the
cells still free: the cars already placed take their cells, and a cell's value
counts nothing else about them. Any cell still free may be taken by a later
player, and a car already placed may stand where one of its fastest first
moves lands, so among its best cells an AI with a player after it keeps the
least exposed launch (the owner, 2026-11-01 and 2026-11-04). Placement order
and driving turn order remain the roster order: an AI never predicts a later
player's placement or an earlier car's first move; it only weighs the cells
they may take. Humans
whose placement turn comes first can place while the maps are building. There
is **no humans-first phase**. For example, AI / Human / AI / Human waits for
analysis, places AI 1, waits for Human 2, places AI 3 using both earlier cells,
and then lets Human 4 choose. No future positions are assumed or preselected.

The preparation daemon values every start cell **once per race**: the cheapest
legal first move from rest plus the exact solo continuation, through the
geometry and gate transitions, and records which first moves achieve that value
without finishing (its launch). The result is an immutable table shared by all
AIs. It does not read live players, so a human placing concurrently cannot
contaminate it. Each placement only refuses the cells already taken and selects
the best remaining value and, when a car places after it, the least exposed
launch among those cells: a fastest first move is exposed where it lands on a
free starting cell or on a landing of an earlier car's fastest first moves,
which the same table records as that car's launch (the owner, 2026-11-01 and
2026-11-04). Where the earlier cars will move never changes a cell's value,
since they move first (the owner's rule, 2026-10-02). Undo changes which cells
are taken, never prunes the base table, and never launches another analysis
build.

This is an intentional starting-policy change, not just rescheduling. The driving
AI, track geometry, physics and finish rules are unchanged. The score is the
single-player optimum from the cell: the minimum finish time from rest by the
exact solo route within the engine's velocity domain. It is not a multiplayer
optimum, by the owner's design. Seeds break only ties among equally good
cells, and each AI scores afresh after earlier placements.

Legacy benchmark placement remains an explicit setup option and the default for
headless benchmark runs. The aiStartPlacement=informed property enables computed
starts in headless Java too; aiStartPlacement=legacy requests the
first-free/seeded-random policy, and aiStartPlacement=scatter (headless only in
practice) starts every AI mid-course at speed for racecraft measurement. A board
whose exact full-race map is over budget scores its starts on the next best map,
the exact distance to the first checkpoint, in every host and says so in the log. Existing golden fixtures are tested in explicit
legacy mode, unchanged, alongside new native/browser computed-start comparisons.

Startup regressions independently block distance calculation, full-race potential
and the starting-alternatives scan. An AI at the current slot prevents manual
input and later humans/AIs from bypassing any barrier. AI-first, consecutive AIs,
consecutive humans and interleaved nine-driver/two-lap rosters are covered. Every
AI's result is checked again against exactly the earlier committed positions;
Undo and replacement retain the same immutable table. There is still just one
shared geometry/distance/potential/alternatives build, not one per AI.
Browser regressions compare actual element bounds through human/AI transitions,
thinking, pauses, warnings and continuation at five viewport sizes. The real
Java browser golden race also records and checks stable bounds across AI turns.
