#!/bin/sh
set -eu

cd "$(dirname "$0")"

rm -rf test-bin
mkdir -p test-bin
find src tests -name '*.java' -print | sort > .test-java-sources
trap 'rm -f .test-java-sources' EXIT
javac -Xlint:all -Werror -encoding UTF-8 -d test-bin @.test-java-sources
# A test says its name when it has come to its end. Without that it has failed, even with code 0: the end of a race may end the process.
ended() {
  tee test-bin/said.txt
  grep -q "^$1" test-bin/said.txt && [ ! -e test-bin/failed ] || { echo "$1 has failed or not come to its end" >&2; exit 1; }
}
for t in logic.CoreTests main.MainTests logic.PreparationSafetyTests logic.TrackImportTests logic.SimulationBoundaryTests logic.OwnerRuleTests \
    logic.SimulationFollowupTests logic.EndgamePhysicalTests logic.RaceAiDuelSearchTests logic.RaceAiClosingTests logic.RaceAiShownTests \
    logic.RoadTests; do
  { java -ea -Djava.awt.headless=true -cp test-bin "tr.$t" || : > test-bin/failed; } | ended "${t#*.}"
done

{ java -ea --add-modules jdk.jdi -cp test-bin tr.logic.LapMemoPublicationTests src/tr/logic/Reachability.java || : > test-bin/failed; } |
  ended LapMemoPublicationTests
