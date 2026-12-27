#!/bin/sh
# What copies of the page with the Java engine still ask the site for: they can be open somewhere, or lie in a cache on the way for ten
# minutes after this page has taken their place. A race that starts there finds its course; where a script of theirs is gone, another
# says that the page has to be reloaded. Some days after the release this folder goes, and with it its line in web/build.sh, its test in
# web/tests/offline_e2e.py, and its row and the last paragraph of "One file, one version" in web/README.md.
set -eu
cp web/app.css web/java-page/runtime.js web/dist/
for name in app engine activity board; do cp web/java-page/script.js "web/dist/$name.js"; done
python3 web/scripts/catalogue.py > web/dist/tracks.json
mkdir web/dist/tracks
cp tracks/*.track web/dist/tracks/
