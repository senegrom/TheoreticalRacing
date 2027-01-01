# Theoretical Racing — browser edition

**[Play on GitHub Pages](https://senegrom.github.io/TheoreticalRacing/)**

A native HTML/Canvas interface around one race engine, a WebAssembly file of half a megabyte. The engine is a port of the
desktop's Java engine to the language Blood ([blood/](../blood/README.md)) and decides move for move the same; the rules are not
written a second time in JavaScript. Everything runs in the visitor's browser. The page is one file with all that a race needs. It
needs no account, no game server and no Java, and after the first visit no network.

## Files

| | |
|---|---|
| `index.html`, `app.css`, `app.js` | the page and its controller |
| `board.js` | the canvas: a view only, all geometry and verdicts come from the engine |
| `activity.js` | the slot that says what the engine is doing |
| `engine.js` | the page's end of a worker with one race: calls, state, watchdogs |
| `runtime.js`, `race.js` | the worker, and what starts the module in it |
| `race.wasm`, `race.json` | the engine, built from `blood/`; the compiler, the build line and both checksums |
| `offline.js`, `sw.js` | use without a network, and new versions |
| `scripts/` | what builds and checks the site; `build.sh` calls it. `one_file.py` puts the page together |
| `java-page/` | what copies of the page before this one still ask for; it goes some days after the release |

## Build and play locally

Python 3.9+ and the pinned icon packages (CairoSVG uses the system's Cairo library). No compiler: the engine is checked in.

```sh
python3 -m pip install -r web/requirements-icons.txt
sh web/build.sh
python3 web/serve.py --port 8080
# Open http://localhost:8080
```

`web/dist` can lie on any static host, in a subfolder too, and its `index.html` races by itself when it is opened from a disk. A
prebuilt `browser-webapp` artifact is available from the workflow. After a change in `blood/` the module has to be built again
([blood/README.md](../blood/README.md)); `build.sh` refuses a module that does not belong to its sources. The service worker keeps
the page that you have looked at: load it twice after a build.
A host that sends a Content-Security-Policy has to allow what the page holds: its inline style and scripts, `wasm-unsafe-eval`, and a
worker from a `blob:`.

## What is the same as on the desktop

* Rules, finish approaches, checkpoints, laps, collisions, retirement, turn order, undo and the AI, to the last move: logs are
  equal byte for byte.
* The page's catalogue holds the 84 `.track` files; `scripts/catalogue.py` makes it, and the parity test holds it against the
  desktop's own reader.
* AI cars take their starting cells by the owner's computed-start rule (`README.md`, `CLAUDE.md`), in roster order, with the
  maps of the course complete; people whose turn it is can place meanwhile. Legacy starts are under Advanced setup.

## Interface

Configure 1–9 human/computer drivers, colours, names, order, track, laps and an optional seed. Draw custom tracks. Use touch,
mouse or coordinate inputs for placement/drawing, and pan, pinch, zoom, fit or focus the board. Keyboard controls are explained
in the in-app help.

Select a move to preview, then confirm it. Crashes require separate consent. Undo restores the human decision and intervening AI
replies. AI pause, step and pacing affect scheduling only. Exported logs have the desktop's format. Settings are saved locally
when storage is available; active races are not restored after reloading or leaving the page.

## The worker and what the page shows

One dedicated worker holds the engine with one race; a new race gets a new one, and stopping a race ends its worker at once. The
page sends `{id, method, args}` and gets `{id, result}` or `{id, error}`; `blood/bridge.blood` lists the methods. The state goes
out whole once, then only what has changed. The first race's engine starts while that race is being set up.

When a course is given or drawn, the worker works out its maps step by step and reports each step. For most courses that takes
about a tenth of a second, for the slowest a whole one, and an AI move a few milliseconds. The page therefore shows work only when it lasts: the
finished grid appears in one go if it is there within 0.3 s, words about a call come after 0.15 s, and the list of stages after
0.4 s. The list has three stages for people alone, five with AI cars, six on a course with laps. It says how much is done, never
how long it will take. If the maps of a very large drawn course do not fit into the memory, the page says how many laps still
work.

The activity slot, the acceleration pad and the confirm button stay mounted during the whole race, with fixed sizes, so nothing
jumps between turns. Watchdogs measure silence, not elapsed time: three minutes while loading, five during a call. They warn and
offer **Keep waiting** and **Stop race**; they never end a race.

## One file, one version

The sources are modules and files, but `scripts/one_file.py` puts style, scripts, worker, courses and engine into `index.html`. The
engine lies there as text, the base64 of its gzip; `engine.js` unpacks it once for all races. The file has 0.6 MB, half of that on
its way.

The reason is GitHub's cache. It keeps one copy of each file for up to ten minutes, each with a clock of its own, and neither a query
nor `no-cache` gets past it. So after a release a page of many files meets mixtures of two versions, whatever it asks for. A page of
one file is an old one or a new one, and both race. That a file is missing the cache remembers for up to an hour: do not ask the
public site for a new name before the release that brings it.

The service worker (`sw.js`) stores one version of the page with its icons, manifest and licence texts, each file checked against
its SHA-256. It answers for these files and lets everything else through. After one visit the page and a race on any course work
without a network, after a reload and as an installed app too.

A version has the time of its commit for a number (`scripts/site_artifact.py`). A release changes `sw.js`, and the browser installs
the new one beside the old as soon as the site has all its files. As long as a cache on the way answers with old ones, that fails
without a word, the stored version stays at work, and the browser tries again later. An older version is never installed over a
newer one.

An open page asks for a newer version when it loads, when somebody thinks of a new race and when it comes back into view
(`offline.js`). It changes over only to a version that is stored whole, when the next race starts, with the setup as it was just
filled in. So no race in progress is touched, and none waits for the network. If the browser has thrown stored files away meanwhile,
the page says that nothing is stored, and they come again. Without a service worker, which some browsers do not allow in private
windows, a page stays what it is until it is loaded again.

What the page stored before it had this engine is deleted: the files of its Java runtime.

Copies of that page can still be open, or come out of a cache for ten minutes. `java-page/` gives them what they ask for: a race
that starts there finds its course, and a copy that lacks a script says that it has to be reloaded.

## Taking the page back

A commit that undoes another one is a newer version and reaches everybody as usual. An altogether different page under this address,
such as the one with the Java engine, would not: who was here before has the service worker, and that goes on answering with the
stored page. Publish this as `sw.js` beside the other page, and leave it there:

```js
// Takes the place of the service worker of the page that was here, throws away what that one stored, and removes itself.
self.addEventListener('install', () => self.skipWaiting());
self.addEventListener('activate', event => event.waitUntil((async () => {
  for (const name of await caches.keys()) if (name.startsWith('theoretical-racing ')) await caches.delete(name);
  await self.registration.unregister();
})()));
```

Open pages go on with their race. Who comes back sees the stored page once more, and then the other one.

## Hosting and automatic updates

The site tracks `master`. Every push to `master`, including documentation-only and ledger changes, runs
`.github/workflows/ci.yml`, which calls the browser workflow at the **same commit**. A documentation successor can cancel a
pending code release, so it must build and validate its own publishable artifact rather than skip the unpublished code. Only
pull requests use browser path filtering.

Publication requires full engine CI, parity, and all browser suites. Engine CI includes JDK 25/26 builds and core tests, tooling
checks, headless smoke, query replay, lap progression, the golden corpus, every champion regression pin, and benchmark failure
propagation. A failed, skipped or cancelled dependency prevents publication. The exact tested artifact is deployed to GitHub
Pages only while its commit is still current `master`. Manually dispatch CI at current `master` to recover a cancelled
publication; a superseded run cannot publish over a newer revision.

The repository's Pages publishing source is **GitHub Actions**; there is no generated branch. The published site includes
`source.tar.gz` (corresponding AGPL source for the exact commit) and `deployment.json` (that commit and the repository). After
deployment the workflow races on the public page and saves the evidence as `live-pages-evidence` in Actions.

The publish job empties a staging folder under `RUNNER_TEMP` before downloading the tested artifact -- the one the browser suites
raced, since they download it from the parity job rather than rebuild. The build's `asset-manifest.json` binds every file to its
SHA-256 digest and source commit; missing files, altered files, symlinks and leftovers fail publication. Matching source is
archived from that exact checkout, then hashed into the manifest too. The page links current `master`, the exact corresponding
source archive, and the immutable build commit. The commit link is stamped before the artifact is hashed and tested; publication
does not rewrite the tested HTML. Local builds without revision metadata leave the commit link hidden rather than guessing.

The check after the deployment loads the public page anew, each time as somebody who was never here, until its link names the
commit `--expected-sha`; then this very page races. GitHub's cache can have the page before for ten minutes, so the check waits up
to twelve. An older functioning site cannot satisfy it. Publication jobs queue without cancelling one another, and a final guard
refuses a candidate that is no longer current `master`. No personal access token is stored in the repository: deployment uses the
run's own OIDC identity, so the workflow needs `pages: write` and `id-token: write` and no write access to repository contents.

## Verification

```sh
sh run_tests.sh
sh web/build.sh
python3 web/tests/parity.py                  # JDK 25, Node, Blood with clang 18
node --test web/tests/*.test.mjs
python3 -m unittest discover -s web/tests -p 'test_*.py'
python3 -m pip install playwright==1.57.0
python3 -m playwright install chromium webkit
for browser in chromium webkit; do for suite in worker ui browser offline; do python3 web/tests/${suite}_e2e.py --browser $browser; done; done
python3 web/tests/browser_e2e.py --browser chromium --url https://senegrom.github.io/TheoreticalRacing/ --expected-sha "$(git rev-parse HEAD)"
```

* `parity.py`: 19 whole races (the twelve golden ones with their hashes, AI1, a negative seed, several laps, computed starts) on
  the desktop, in the program built from `blood/` and on the page's module, byte for byte; the races of `blood/races.txt` in that
  program, whose logs have the checksums that Java's had; the recorded sessions, played again by Java and by that program; the
  catalogue. It fails first of all when the code of one engine was changed without the other's (`blood/engines.py`).
* `sessions.test.mjs`: the module plays the 51 recorded sessions of `blood/sessions` and gives Java's answers.
* `memory.test.mjs`: with little memory left the page names a number of laps, and a race over so many has all the memory it needs.
* `test_engine_module.py`: the module belongs to its sources. The workflow also builds it again and compares it byte for byte.
* `test_engines.py`: both engines are the ones that raced the same; and what `blood/engines.py` refuses.
* `browser_e2e.py`: golden races, placement, previews, undo, drawing and the largest courses in Chromium and in phone-sized touch
  WebKit. `--ui-only` is explicitly not a gameplay test; `--url` requires `--expected-sha` and exercises an already deployed site
  only after verifying its revision.
* `test_one_file.py`: what is in the page, and that the service worker keeps the rest that it asks for.
* `offline_e2e.py`: a host with a cache as GitHub's is switched off, updated, slow to learn of a release and broken; a browser
  without service workers; the way back to another page.
* `ui_e2e.py` uses isolated presentation fixtures, not an alternative engine: setup validation, narrow and landscape layouts, long
  names, keyboard/touch controls, stale downloads, errors, and the same element bounds through every state of a race.
* `worker_e2e.py`: a busy worker does not hold up the page.

Device-level iOS Home Screen installation cannot be automated by these desktop WebKit tests and should also be checked on an
iPhone.

## Browsers and licences

The engine uses WebAssembly SIMD and comes packed (`DecompressionStream`): Safari 16.4, Chrome 92, Firefox 114 or later. Keep the tab
visible to run computer turns.

Game and page are AGPL-3.0. The module contains parts of Blood's library (MIT and others); their texts are published as
`BLOOD-LICENSES.txt`.

## Icons and installed app

The browser/Apple icon family is generated from `branding/racing-icon.svg`; see `branding/README.md`. The Install button explains
Home Screen / Dock setup. Standalone mode includes safe-area spacing, and touch text inputs avoid Safari’s small-input zoom.

Physical icon filenames include both the Racing name and a revision, so iOS and tab icons do not depend on a query string. The app
ID and start URL remain unchanged. An existing Home Screen shortcut may need to be removed and added again from the Racing page to
refresh its saved icon.
