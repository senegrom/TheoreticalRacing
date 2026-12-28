#!/usr/bin/env python3
"""Headless auto-play, batch memory recovery, and result-write failures."""

from pathlib import Path
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
JAR = ROOT / "theoreticRacing.jar"


def run_solo(work: Path, seed: str, log: str, *, heap: str = "256m", memo: bool = False,
             track: str = "chicane", props: str = "solo.properties") -> subprocess.CompletedProcess:
    return subprocess.run(
        ["java", f"-Xms{heap}", f"-Xmx{heap}", "-XX:+UseSerialGC",
         "-XX:ActiveProcessorCount=1", *([] if memo else ["-Dtr.reachMemoBytes=0"]),
         "-jar", str(JAR), "--auto", "--track", track,
         "--props", props, "--seed", seed, "--log", log],
        cwd=work, capture_output=True, text=True, timeout=180,
    )


def check_batch_memory(work: Path) -> None:
    # With a disabled memo, each seed must allocate maps again. Before the fix,
    # discarded earlier races made the 64 MiB guard reject later seeds without a GC.
    batch = run_solo(work, "1-12", "batch.log", heap="64m")
    if batch.returncode != 0:
        raise SystemExit(f"low-memory batch failed\n{batch.stdout}\n{batch.stderr}")
    if batch.stdout.count("[reachability]") != 12:
        raise SystemExit("the batch did not build its maps for every seed")
    for seed in range(1, 13):
        single = run_solo(work, str(seed), "single.log", heap="64m")
        if single.returncode != 0:
            raise SystemExit(f"fresh seed {seed} failed\n{single.stdout}\n{single.stderr}")
        expected = (work / "single.log").read_bytes()
        actual = (work / f"batch_s{seed}.log").read_bytes()
        if b"# results" not in actual or b" FINISH " not in actual or actual != expected:
            raise SystemExit(f"batch seed {seed} differs from the complete fresh-JVM race")

    # With the memo the later seeds race on the first one's maps: the same races.
    reused = run_solo(work, "1-3", "reused.log", memo=True)
    if reused.returncode != 0 or reused.stdout.count("[reachability]") != 1:
        raise SystemExit(f"a batch with the memo did not reuse its maps\n{reused.stdout}\n{reused.stderr}")
    for seed in range(1, 4):
        if (work / f"reused_s{seed}.log").read_bytes() != (work / f"batch_s{seed}.log").read_bytes():
            raise SystemExit(f"seed {seed} raced differently on reused maps")

    # The largest shipped course needs several times this heap for its maps.
    insufficient = run_solo(work, "1", "insufficient.log", heap="64m", track="nordschleife")
    if insufficient.returncode == 0 or "Reachability needs roughly" not in insufficient.stderr:
        raise SystemExit(f"insufficient heap was not rejected clearly\n{insufficient.stdout}\n{insufficient.stderr}")
    if (work / "insufficient.log").exists():
        raise SystemExit("insufficient-memory run wrote a successful result")

    # The course with the most road cells, three laps: of 600 MB the reserve leaves too little for the exact race map, of 1 GB enough.
    (work / "long.properties").write_text("nPlayers=1\nplayer1Kind=AI2\nlaps=3\n", encoding="utf-8")
    for heap, says in (("600m", "[optimal] potential SKIPPED (heap too small)"), ("1g", "[optimal] potential built")):
        run = run_solo(work, "1", "long.log", heap=heap, track="dspiral2", props="long.properties")
        if run.returncode != 0 or says not in run.stdout:
            raise SystemExit(f"{heap} for dspiral2: expected {says}\n{run.stdout}\n{run.stderr}")


def check_log_failures(work: Path) -> None:
    # A regular file as the parent fails consistently, even when CI runs as root.
    (work / "blocked").write_text("not a directory", encoding="utf-8")
    for seed in ("1", "1-2"):
        failed = run_solo(work, seed, "blocked/race.log")
        if failed.returncode != 3 or failed.stdout.count("Could not write log") != 1:
            raise SystemExit(f"log failure was not propagated once for {seed}\n{failed.stdout}\n{failed.stderr}")
    if (work / "blocked/race.log").exists():
        raise SystemExit("failed log-write fixture unexpectedly created a result")


def main() -> int:
    if not JAR.is_file():
        raise SystemExit("theoreticRacing.jar not found; run build_main.sh first")
    with tempfile.TemporaryDirectory(prefix="theoretical-racing-headless-") as directory:
        work = Path(directory)
        (work / "solo.properties").write_text(
            "nPlayers=1\nplayer1Kind=AI2\nlaps=1\naiStartPlacement=legacy\n",
            encoding="utf-8",
        )
        shutil.copyfile(ROOT / "tracks" / "bench.properties", work / "bench.properties")
        result = subprocess.run(
            [
                "java",
                "-jar",
                str(JAR),
                "--auto",
                "--track",
                "chicane",
                "--props",
                "bench.properties",
                "--log",
                "race.log",
                "--seed",
                "1",
            ],
            cwd=work,
            capture_output=True,
            text=True,
            timeout=180,
        )
        if result.returncode != 0:
            raise SystemExit(f"headless race failed ({result.returncode})\n{result.stdout}\n{result.stderr}")
        log = (work / "race.log").read_text(encoding="utf-8")
        # Round 316: re-frozen from measurement (the chooser ranks its forecasts by
        # projected place, then time); seven cars finish crash-free again -- H (p8),
        # which round 310 crashed on its 13th move (turn 104, (46,12)->(51,12)),
        # finishes sixth -- and D (p4) is the car still running at the end.
        # Round 345: measured again (random starts: each car's own draw from the
        # seed's SplitMix64 stream); a new grid and so a new race, and the contract
        # holds: seven cars finish crash-free -- C, D and G (p3, p4, p7) in 19 own
        # moves, E (p5) in 20, A, F and H (p1, p6, p8) in 21 -- and B (p2) is the
        # car still running at the end, after 21 own moves.
        crashed = [line.split()[1] for line in log.splitlines() if " CRASH " in line]
        if "# results" not in log or log.count(" FINISH ") != 7 or crashed != []:
            raise SystemExit("headless race did not produce the expected complete chicane result")

        invalid_props = work / "human.properties"
        invalid_props.write_text(
            (work / "bench.properties").read_text(encoding="utf-8").replace(
                "player1Kind=AI1", "player1Kind=HUMAN", 1
            ),
            encoding="utf-8",
        )
        invalid = subprocess.run(
            [
                "java",
                "-jar",
                str(JAR),
                "--auto",
                "--track",
                "chicane",
                "--props",
                invalid_props.name,
                "--log",
                "invalid.log",
                "--seed",
                "1",
            ],
            cwd=work,
            capture_output=True,
            text=True,
            timeout=30,
        )
        if invalid.returncode == 0:
            raise SystemExit("invalid human auto-race configuration unexpectedly succeeded")
        if "--auto requires every configured player to be AI" not in invalid.stderr:
            raise SystemExit(
                f"invalid auto-race failed unclearly:\n{invalid.stdout}\n{invalid.stderr}"
            )

        narrow_text = (work / "bench.properties").read_text(encoding="utf-8")
        replacements = {
            "gameX=86": "gameX=20",
            "gameY=48": "gameY=25",
            "useLastTrack=false": "useLastTrack=true",
        }
        for old, new in replacements.items():
            narrow_text = narrow_text.replace(old, new, 1)
        narrow_text += "lastTrackLeft=5,20;5,3\nlastTrackRight=6,20;6,3\n"
        narrow_props = work / "narrow.properties"
        narrow_props.write_text(narrow_text, encoding="utf-8")
        narrow = subprocess.run(
            [
                "java",
                "-jar",
                str(JAR),
                "--auto",
                "--props",
                narrow_props.name,
                "--log",
                "narrow.log",
                "--seed",
                "1",
            ],
            cwd=work,
            capture_output=True,
            text=True,
            timeout=30,
        )
        if narrow.returncode == 0:
            raise SystemExit("insufficient-start-grid auto race unexpectedly succeeded")
        if "couldn't find a start position" not in narrow.stderr:
            raise SystemExit(
                f"insufficient-start-grid auto race failed unclearly:\n{narrow.stdout}\n{narrow.stderr}"
            )
        check_log_failures(work)
        check_batch_memory(work)
    print("HeadlessSmoke: OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
