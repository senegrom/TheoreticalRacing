#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p web/build
rm -rf web/build/classes web/dist
mkdir -p web/dist/tracks
python3 web/scripts/export_icons.py --output web/dist
python3 web/scripts/prepare_sources.py web/build/src
find web/build/src -name '*.java' | sort > web/build/sources.txt
mkdir -p web/build/classes
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d web/build/classes @web/build/sources.txt
python3 web/scripts/engine_identity.py record web/build/src web/build/classes
# A fixed entry date: two builds of one commit publish one jar.
jar --create --date=2026-01-01T00:00:00Z --file web/dist/racing.jar -C web/build/classes .
cp tracks/*.track web/dist/tracks/
java -Djava.awt.headless=true -cp web/dist/racing.jar tr.logic.BrowserBridge catalogue > web/dist/tracks.json
# Every course's table of checked moves, as a first race fills it: a visitor's
# first race loads it instead of computing it. One JVM a course, three at a time, up
# to 3 GB each, for some minutes (batches gave the largest courses to one JVM: 726 s
# against 434); RACING_NO_TABLES=1 leaves them out of a local build.
if [ -z "${RACING_NO_TABLES:-}" ]; then
    rm -rf web/build/tables && mkdir -p web/build/tables
    ls tracks/*.track | sed 's|.*/||; s|\.track$||' | xargs -n 1 -P 3 sh -c '
        home=$(mktemp -d); trap "rm -rf \"$home\"" EXIT
        RACING_REACH_CACHE="$home" java -Xmx3g -Dtr.reachMemoBytes=0 -Djava.awt.headless=true -cp web/dist/racing.jar tr.logic.BrowserBridge tables web/dist/tables "$@" > "web/build/tables/$1.log" 2> "web/build/tables/$1.err" || { cat "web/build/tables/$1.err" >&2; exit 1; }' tables
    # The Nordschleife is too large for this heap and for any browser; nothing else may be left out.
    without=$(cat web/build/tables/*.err | sed -n 's/^no table for \([^:]*\):.*/\1/p')
    [ "$without" = nordschleife ] || { echo "Courses without a table of checked moves: $without" >&2; exit 1; }
fi
cp web/build/engine-sources.json web/dist/
for f in index.html app.css app.js activity.js board.js engine.js runtime.js manifest.webmanifest; do
    cp "web/$f" web/dist/
done
ENGINE_ID=$(python3 web/scripts/engine_identity.py stamp web/build/classes web/dist/runtime.js)
# The page loads the jar by this build's name (runtime.js); racing.jar stays for the tools.
cp web/dist/racing.jar "web/dist/racing-$(printf '%.12s' "$ENGINE_ID").jar"
cp LICENSE web/dist/LICENSE.txt
printf '' > web/dist/.nojekyll
python3 - <<'PY'
from pathlib import Path
import hashlib, json
root = Path('web/dist')
(root / 'track-hashes.json').write_text(json.dumps({p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted(Path('tracks').glob('*.track'))}, indent=2) + '\n')
PY
python3 web/scripts/stamp_versions.py web/dist
python3 web/scripts/site_artifact.py seal web/dist
printf 'Browser build: web/dist/\n'
