#!/bin/sh
set -eu

cd "$(dirname "$0")"

rm -rf test-bin
mkdir -p test-bin
find src tests -name '*.java' -print | sort > .test-java-sources
trap 'rm -f .test-java-sources' EXIT
javac -Xlint:all -Werror -encoding UTF-8 -d test-bin @.test-java-sources
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.CoreTests
java -ea -Djava.awt.headless=true -cp test-bin tr.main.MainTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.PreparationSafetyTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.TrackImportTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.SimulationBoundaryTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.OwnerRuleTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.SimulationFollowupTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.EndgamePhysicalTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.RaceAiDuelSearchTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.RaceAiClosingTests
java -ea -Djava.awt.headless=true -cp test-bin tr.logic.RoadTests

java -ea --add-modules jdk.jdi -cp test-bin tr.logic.LapMemoPublicationTests src/tr/logic/Reachability.java
