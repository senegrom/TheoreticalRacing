#!/bin/sh
# The site, web/dist: the page, one file with everything in it that a race needs, and beside it the service worker, the icons and the
# licence texts. The engine is checked in (web/scripts/engine_module.py).
set -eu
cd "$(dirname "$0")/.."
python3 web/scripts/engine_module.py check
rm -rf web/dist
mkdir -p web/dist
python3 web/scripts/export_icons.py --output web/dist
python3 web/scripts/one_file.py > web/dist/index.html
cp web/sw.js web/manifest.webmanifest web/dist/
cp LICENSE web/dist/LICENSE.txt
cat blood/licenses/LICENSE blood/licenses/THIRD-PARTY-NOTICES.md blood/licenses/UNICODE-LICENSE.txt > web/dist/BLOOD-LICENSES.txt
printf '' > web/dist/.nojekyll
sh web/java-page/publish.sh # goes some days after the release
python3 web/scripts/site_artifact.py seal web/dist
printf 'Browser build: web/dist/\n'
