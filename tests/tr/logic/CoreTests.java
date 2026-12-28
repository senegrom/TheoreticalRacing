package tr.logic;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Lightweight dependency-free regression tests for pure core helpers. */
public final class CoreTests {
    private CoreTests() {}

    public static void main(final String[] args) {
        ReviewRuleTests.run();
        FollowupRuleTests.run();
        RaceAiTacticsTests.run();
        StartPlacementTests.run();
        testDirections();
        testPlayerKinds();
        testDefaultProperties();
        testPointParsing();
        testAtomicWrites();
        testTrackNames();
        testTrackListing();
        testBorderValidation();
        testSharedDistanceMaps();
        testBoundedSolverMemos();
        testEndgameMemoKey();
        testDistinctCoverMatching();
        testDirectBlockedLookup();
        testCellOccupancyReuse();
        testTrackDistanceOrdering();
        testRaceAiStateIsolation();
        // Round 310: the ridge-hold predicate tests went with the ridge check.
        testReachabilityFailurePropagation();
        testReachabilityVelocityBounds();
        testDurableWrite();
        testAutomaticStartPositionBounds();
        testSeededRandomStarts();
        testEmptyTrackUndo();
        testCoarseLoopBorders();
        testOpenLoopRefused();
        testTurnLimitByProgress();
        testPolylineHelpers();
        testAiTurnRejectsManualDirection();
        tr.gui.GameUITests.run();
        testSegmentIntersection();
        testStartZone();
        TrackDataTests.run();
        System.out.println("CoreTests: OK");
    }

    private static void testDirections() {
        final Direction[] values = Direction.values();
        check(values.length == 9, "expected nine acceleration choices");
        for (int i = 0; i < values.length; i++)
            check(Direction.fromIndex(i) == values[i], "direction index round-trip failed at " + i);
        check("-".equals(Direction.NONE.label()), "NONE label should be '-' ");
    }

    private static void testPlayerKinds() {
        check(Player.Kind.parse(null) == Player.Kind.HUMAN, "null kind should be HUMAN");
        check(Player.Kind.parse("AI2") == Player.Kind.AI2, "AI2 parsing failed");
        check(Player.Kind.parse("nonsense") == Player.Kind.HUMAN, "unknown kind should be HUMAN");

        final Player p = new Player("P", 1, Color.BLUE, Player.Kind.AI1);
        check(p.isAi(), "AI1 player should report AI");
        check("0 0".equals(p.statusLabel()), "fresh player velocity label changed");
        p.setFinishedPlace(2);
        check(p.isFinished() && "2.".equals(p.statusLabel()), "finish status label changed");
    }

    private static void testDefaultProperties() {
        final java.util.Properties props = new java.util.Properties();
        new RaceGame(props);
        check("9".equals(props.getProperty("maxPlayers")), "maxPlayers default missing");
        check("2".equals(props.getProperty("nPlayers")), "nPlayers default missing");
        check("1500".equals(props.getProperty("windowX")), "windowX default missing");
        check("800".equals(props.getProperty("windowY")), "windowY default missing");
        check("86".equals(props.getProperty("gameX")), "gameX default missing");
        check("48".equals(props.getProperty("gameY")), "gameY default missing");
        check("HUMAN".equals(props.getProperty("player1Kind")), "player kind default missing");
    }

    private static void testPointParsing() {
        final List<int[]> pts = TrackIO.parsePointList("1,2; 3,4; -7,8");
        check(pts.size() == 3, "valid point list rejected");
        checkPoint(pts.get(0), 1, 2);
        checkPoint(pts.get(1), 3, 4);
        checkPoint(pts.get(2), -7, 8);
        check("1,2;3,4;-7,8".equals(TrackIO.pointListToString(pts)), "point serialization changed");
        check(TrackIO.parsePointList("1,2;bad;3,4").isEmpty(), "malformed point list should be rejected atomically");
        check(TrackIO.parsePointList("1,2;").isEmpty(), "trailing empty point should be rejected");
    }

    private static void testAtomicWrites() {
        java.nio.file.Path directory = null;
        try {
            directory = java.nio.file.Files.createTempDirectory("theoretical-racing-atomic-");
            final java.nio.file.Path target = directory.resolve("nested").resolve("state.bin");
            final byte[] first = new byte[128 * 1024];
            final byte[] second = new byte[128 * 1024];
            java.util.Arrays.fill(first, (byte) 'A');
            java.util.Arrays.fill(second, (byte) 'B');
            byte[] actual = null;
            for (int round = 0; round < 8; round++) {
                final java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(2);
                final java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
                final java.util.concurrent.atomic.AtomicReference<Throwable> failure =
                        new java.util.concurrent.atomic.AtomicReference<>();
                final Thread one = atomicWriter(target, first, ready, release, failure);
                final Thread two = atomicWriter(target, second, ready, release, failure);
                one.start();
                two.start();
                final boolean overlapped = ready.await(5, java.util.concurrent.TimeUnit.SECONDS);
                release.countDown();
                check(overlapped, "concurrent atomic writers did not overlap");
                one.join(20_000);
                two.join(20_000);
                check(!one.isAlive() && !two.isAlive(), "concurrent atomic writer hung");
                check(failure.get() == null, "concurrent atomic write failed: " + failure.get());
                actual = java.nio.file.Files.readAllBytes(target);
                check(java.util.Arrays.equals(actual, first) || java.util.Arrays.equals(actual, second),
                        "concurrent write exposed a partial file");
            }

            final byte[] beforeFailure = actual.clone();
            try {
                TrackIO.writeAtomically(target, out -> {
                    out.write('X');
                    throw new java.io.IOException("expected test failure");
                });
                throw new AssertionError("failed atomic write unexpectedly succeeded");
            } catch (final java.io.IOException expected) {
                check("expected test failure".equals(expected.getMessage()),
                        "atomic writer changed the original failure");
            }
            check(java.util.Arrays.equals(java.nio.file.Files.readAllBytes(target), beforeFailure),
                    "failed atomic write replaced the previous complete file");
            try (java.util.stream.Stream<java.nio.file.Path> files =
                    java.nio.file.Files.list(target.getParent())) {
                check(files.noneMatch(file -> file.getFileName().toString().contains(".tmp.")),
                        "atomic writer left a temporary file behind");
            }
        } catch (final InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new AssertionError("atomic write regression test was interrupted", error);
        } catch (final java.io.IOException error) {
            throw new AssertionError("atomic write regression test failed", error);
        } finally {
            if (directory != null)
                deleteTree(directory);
        }
    }

    private static Thread atomicWriter(final java.nio.file.Path target, final byte[] payload,
            final java.util.concurrent.CountDownLatch ready,
            final java.util.concurrent.CountDownLatch release,
            final java.util.concurrent.atomic.AtomicReference<Throwable> failure) {
        final Thread thread = new Thread(() -> {
            try {
                TrackIO.writeAtomically(target, out -> {
                    ready.countDown();
                    try {
                        if (!release.await(5, java.util.concurrent.TimeUnit.SECONDS))
                            throw new java.io.IOException("timed out waiting for concurrent writer");
                    } catch (final InterruptedException error) {
                        Thread.currentThread().interrupt();
                        throw new java.io.IOException("atomic writer interrupted", error);
                    }
                    out.write(payload);
                });
            } catch (final Throwable error) {
                failure.compareAndSet(null, error);
            }
        }, "atomic-writer-test");
        thread.setDaemon(true);
        return thread;
    }

    private static void deleteTree(final java.nio.file.Path root) {
        if (!java.nio.file.Files.exists(root))
            return;
        try (java.util.stream.Stream<java.nio.file.Path> paths = java.nio.file.Files.walk(root)) {
            for (final java.nio.file.Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList())
                java.nio.file.Files.deleteIfExists(path);
        } catch (final java.io.IOException error) {
            throw new AssertionError("could not clean test directory", error);
        }
    }


    private static void testTrackNames() {
        check(TrackIO.validTrackName("sprint"), "simple track name rejected");
        check(TrackIO.validTrackName("ugly_bump"), "underscore track name rejected");
        check(!TrackIO.validTrackName("../sprint"), "parent traversal track name accepted");
        check(!TrackIO.validTrackName("..\\sprint"), "Windows traversal track name accepted");
        check(!TrackIO.validTrackName("C:sprint"), "drive-qualified track name accepted");
    }


    private static void testTrackListing() {
        final java.nio.file.Path directory = TrackIO.tracksDir();
        final boolean directoryExisted = java.nio.file.Files.exists(directory);
        final String suffix = Long.toUnsignedString(System.nanoTime());
        final String validName = "listing_test_" + suffix;
        final java.nio.file.Path valid = directory.resolve(validName + ".track");
        final java.nio.file.Path invalid = directory.resolve("bad name " + suffix + ".track");
        final java.nio.file.Path folder = directory.resolve("folder_" + suffix + ".track");
        try {
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Files.writeString(valid, "");
            java.nio.file.Files.writeString(invalid, "");
            java.nio.file.Files.createDirectory(folder);
            final java.util.List<String> tracks = TrackIO.listTracks();
            check(tracks.contains(validName), "regular valid track file was not listed");
            check(!tracks.contains("bad name " + suffix), "invalid track name was listed");
            check(!tracks.contains("folder_" + suffix), "track directory was listed as a file");
        } catch (final java.io.IOException error) {
            throw new AssertionError("could not arrange track listing test", error);
        } finally {
            try {
                java.nio.file.Files.deleteIfExists(valid);
                java.nio.file.Files.deleteIfExists(invalid);
                java.nio.file.Files.deleteIfExists(folder);
                if (!directoryExisted)
                    java.nio.file.Files.deleteIfExists(directory);
            } catch (final java.io.IOException error) {
                throw new AssertionError("could not clean track listing test", error);
            }
        }
    }

    private static void testBorderValidation() {
        final List<int[]> left = new ArrayList<>();
        final List<int[]> right = new ArrayList<>();
        left.add(p(0, 0));
        left.add(p(10, 0));
        right.add(p(0, 4));
        right.add(p(10, 4));
        check(TrackIO.validBorders(left, right), "valid border pair rejected");

        right.set(0, p(0, 0));
        check(!TrackIO.validBorders(left, right), "zero-width start line accepted");
        right.set(0, p(0, 4));
        left.add(p(10, 0));
        check(!TrackIO.validBorders(left, right), "consecutive duplicate border point accepted");
    }

    private static void testEndgameMemoKey() {
        final RaceAi.EndgameState highY = new RaceAi.EndgameState(0, 256, 0, 0, 10, 20, 1, -1, 7, false);
        final RaceAi.EndgameState nextX = new RaceAi.EndgameState(1, 0, 0, 0, 10, 20, 1, -1, 7, false);
        check(!highY.equals(nextX), "endgame memo key collides above coordinate 255");

        final RaceAi.EndgameState maxGrid = new RaceAi.EndgameState(500, 500, 12, -12, 499, 498, -12, 12, 20, true);
        final RaceAi.EndgameState adjacent = new RaceAi.EndgameState(500, 499, 12, -12, 499, 498, -12, 12, 20, true);
        check(!maxGrid.equals(adjacent), "endgame memo key loses supported 9-bit coordinates");
    }


    private static void testSharedDistanceMaps() {
        Reachability.clearDistanceMemoForTests();
        final int[][] distance = new int[][]{{0, 1}, {2, 3}};
        final int[] rings = new int[]{1, 2};
        final Reachability.DistanceMaps first = Reachability.publishDistanceMaps(
                "core-distance-a", distance, rings, 10);
        check(Reachability.findDistanceMaps("core-distance-a", 2, 2) == first,
                "shared distance map was not retained");
        check(first.distance == distance && first.ringWidth == rings,
                "shared distance map copied or replaced exact arrays");

        final Reachability.DistanceMaps duplicate = Reachability.publishDistanceMaps(
                "core-distance-a", new int[][]{{9, 9}, {9, 9}}, new int[]{9}, 10);
        check(duplicate == first, "same geometry replaced a compatible distance map");

        final Reachability.DistanceMaps second = Reachability.publishDistanceMaps(
                "core-distance-b", new int[][]{{4, 5}}, new int[]{2}, 8);
        check(second != null && Reachability.findDistanceMaps("core-distance-b", 1, 2) == second,
                "second distance map was not retained");
        check(Reachability.findDistanceMaps("core-distance-a", 2, 2) == null,
                "distance-map LRU cap did not evict the eldest entry");

        final Reachability.DistanceMaps replacement = Reachability.publishDistanceMaps(
                "core-distance-b", new int[][]{{1}, {2}, {3}}, new int[]{3}, 10);
        check(replacement != second
                        && Reachability.findDistanceMaps("core-distance-b", 3, 1) == replacement,
                "dimension change retained an incompatible distance map");

        final Reachability.DistanceMaps oversized = Reachability.publishDistanceMaps(
                "core-distance-private", new int[][]{{1, 2}, {3, 4}}, new int[]{1, 2}, 5);
        check(oversized != null, "oversized distance map lost its private fallback");
        check(Reachability.findDistanceMaps("core-distance-private", 2, 2) == null,
                "distance map larger than the cap was retained globally");
        Reachability.clearDistanceMemoForTests();
    }

    private static void testBoundedSolverMemos() {
        final String oldReach = System.getProperty("tr.reachMemoBytes");
        final String oldOptimal = System.getProperty("tr.optimalMemoBytes");
        try {
            final java.lang.reflect.Method publish = Reachability.class.getDeclaredMethod("publishMemo", String.class);
            final java.lang.reflect.Method publishLap = Reachability.class.getDeclaredMethod("publishLapMemo", String.class);
            final java.lang.reflect.Method adopt = Reachability.class.getDeclaredMethod("adoptMemo", String.class);
            final java.lang.reflect.Method adoptLap = Reachability.class.getDeclaredMethod("adoptLapMemo", String.class);
            for (final var m : new java.lang.reflect.Method[]{publish, publishLap, adopt, adoptLap}) m.setAccessible(true);

            System.setProperty("tr.reachMemoBytes", String.valueOf(1 << 20));
            Reachability.clearReachMemoForTests();
            publish.invoke(syntheticReachability(), "memo-a");
            final long entry = Reachability.reachMemoBytesForTests(), cap = entry * 3 / 2;
            check(entry > 0, "a published map took no room in the memo");
            System.setProperty("tr.reachMemoBytes", String.valueOf(cap));
            Reachability.clearReachMemoForTests();
            publish.invoke(syntheticReachability(), "memo-a");
            final Reachability published = syntheticReachability();
            publish.invoke(published, "memo-b");
            check(Reachability.reachMemoBytesForTests() == entry, "reachability memo exceeded configured byte cap");
            check(!(Boolean) adopt.invoke(syntheticReachability(), "memo-a"), "reachability memo LRU retained its eldest entry");
            final Reachability taken = syntheticReachability();
            check((Boolean) adopt.invoke(taken, "memo-b"), "reachability memo evicted its newest entry");
            // A lap race builds its gate maps on these when the memo has no room for the lap bundle.
            final java.lang.reflect.Field owner = Reachability.class.getDeclaredField("game");
            owner.setAccessible(true);
            check(taken.turnsArr == published.turnsArr && taken.aliveStates == published.aliveStates
                    && taken.openMoves == published.openMoves && taken.roomy0 == published.roomy0 && taken.minShed2 == published.minShed2
                    && taken.road.legal == published.road.legal && taken.road.describes((RaceGame) owner.get(taken)),
                    "a game on reused maps lacks some of them");

            System.setProperty("tr.reachMemoBytes", String.valueOf(1 << 20));
            Reachability.clearReachMemoForTests();
            final Reachability lap = syntheticReachability();
            publish.invoke(lap, "memo-lap");
            final int states = lap.turnsArr.length, rows = lap.aliveStates.length;
            lap.gateTurns = new short[][]{new short[states], new short[states], new short[states]};
            lap.robustReach = new int[][]{new int[rows], new int[rows], new int[rows]};
            lap.aliveStates = new int[rows]; lap.aliveStates[1] = 1;
            lap.openMoves = new int[rows];
            lap.roomy0 = new int[rows];
            lap.minShed2 = new byte[states];
            lap.robustSeedFallback = true; lap.phantomAlive = 3;
            publishLap.invoke(lap, "memo-lap");
            final Reachability adopted = syntheticReachability();
            check((Boolean) adopt.invoke(adopted, "memo-lap") && (Boolean) adoptLap.invoke(adopted, "memo-lap"),
                    "complete lap bundle was not reusable");
            check(adopted.gateTurns == lap.gateTurns && adopted.robustReach == lap.robustReach
                    && adopted.aliveStates == lap.aliveStates && adopted.openMoves == lap.openMoves
                    && adopted.road.legal == lap.road.legal && adopted.phantomAlive == 3
                    && adopted.robustSeedFallback, "lap memo did not restore the coherent bundle atomically");
            // The entry's key covers the finish line, not the checkpoints: a game
            // with other lap gates takes the base maps but builds its own bundle.
            final Reachability otherGates = syntheticReachability();
            final java.lang.reflect.Field gameField = Reachability.class.getDeclaredField("game");
            gameField.setAccessible(true);
            ((RaceGame) gameField.get(otherGates)).lapGates = new java.awt.geom.Line2D[]{
                    new java.awt.geom.Line2D.Double(0, 0, 0, 4), new java.awt.geom.Line2D.Double(2, 0, 2, 4),
                    new java.awt.geom.Line2D.Double(3, 0, 3, 4)};
            check((Boolean) adopt.invoke(otherGates, "memo-lap") && !(Boolean) adoptLap.invoke(otherGates, "memo-lap"),
                    "a lap bundle was reused for other checkpoint gates");

            final java.lang.reflect.Constructor<OptimalPotential> ctor = OptimalPotential.class
                    .getDeclaredConstructor(RoadMoves.class, int.class);
            ctor.setAccessible(true);
            final java.lang.reflect.Method cache = RaceGame.class.getDeclaredMethod("cacheOptimal", String.class, OptimalPotential.class);
            cache.setAccessible(true);
            final java.lang.reflect.Field memo = RaceGame.class.getDeclaredField("OPTIMAL_MEMO"); memo.setAccessible(true);
            RaceGame.clearOptimalMemoForTests();
            final OptimalPotential one = ctor.newInstance(RoadMoves.blank(1, 1), 1);
            final OptimalPotential two = ctor.newInstance(RoadMoves.blank(1, 1), 1);
            final java.lang.reflect.Field tables = OptimalPotential.class.getDeclaredField("distinct"); tables.setAccessible(true);
            tables.setInt(one, 1);
            tables.setInt(two, 1);
            final long optimalCap = one.retainedBytes() * 3 / 2;
            System.setProperty("tr.optimalMemoBytes", String.valueOf(optimalCap));
            cache.invoke(null, "one", one); cache.invoke(null, "two", two);
            @SuppressWarnings("unchecked") final java.util.Map<String, OptimalPotential> cached =
                    (java.util.Map<String, OptimalPotential>) memo.get(null);
            check(RaceGame.optimalMemoBytesForTests() <= optimalCap && !cached.containsKey("one") && cached.get("two") == two,
                    "optimal-potential memo did not evict by byte budget");
        } catch (final ReflectiveOperationException error) {
            throw new AssertionError("solver memo budget test failed", error);
        } finally {
            if (oldReach == null) System.clearProperty("tr.reachMemoBytes"); else System.setProperty("tr.reachMemoBytes", oldReach);
            if (oldOptimal == null) System.clearProperty("tr.optimalMemoBytes"); else System.setProperty("tr.optimalMemoBytes", oldOptimal);
            Reachability.clearReachMemoForTests(); RaceGame.clearOptimalMemoForTests();
        }
    }

    private static Reachability syntheticReachability() {
        final Reachability r = new Reachability(new RaceGame(new java.util.Properties()));
        r.road = RoadMoves.blank(1, 1);
        r.aliveW = 1; r.aliveH = 1; r.aliveVMAX = RoadMoves.VMAX; r.aliveSpan = RoadMoves.SPAN;
        r.turnsArr = new short[r.road.count * RoadMoves.STATES]; r.minShed2 = new byte[r.turnsArr.length];
        r.aliveStates = new int[r.road.legal.length]; r.openMoves = new int[r.road.legal.length];
        r.roomy0 = new int[r.road.legal.length];
        return r;
    }

    private static void testDistinctCoverMatching() {
        final int[] uniqueEight = new int[8];
        for (int i = 0; i < uniqueEight.length; i++)
            uniqueEight[i] = 1 << i;
        check(RaceAi.hasDistinctCover(uniqueEight, 8), "eight opponents should cover eight distinct escapes");
        check(!RaceAi.hasDistinctCover(uniqueEight, 7), "seven opponents cannot cover eight escapes");
        check(!RaceAi.hasDistinctCover(new int[]{1, 1}, 2), "one opponent cannot cover two escapes simultaneously");
        check(RaceAi.hasDistinctCover(new int[]{3, 1}, 2), "matching should reroute a flexible first assignment");
    }

    private static void testRaceAiStateIsolation() {
        checkAiStateIsolation(RaceAi.class);
        checkAiStateIsolation(RaceAiPrivateLane.class);
    }

    private static void checkAiStateIsolation(final Class<?> type) {
        for (final java.lang.reflect.Field field : type.getDeclaredFields()) {
            final int modifiers = field.getModifiers();
            check(!java.lang.reflect.Modifier.isStatic(modifiers)
                    || java.lang.reflect.Modifier.isFinal(modifiers),
                    type.getSimpleName() + " mutable state must be instance-scoped: " + field.getName());
        }
    }

    private static void testReachabilityVelocityBounds() {
        check(!RaceGame.aiVelocityOutOfRange(RaceGame.AI_MAX_SPEED, -RaceGame.AI_MAX_SPEED),
                "AI velocity boundary was rejected");
        check(RaceGame.aiVelocityOutOfRange(RaceGame.AI_MAX_SPEED + 1, 0),
                "AI velocity above the boundary was accepted");
        check(RaceGame.aiVelocityOutOfRange(Integer.MIN_VALUE, 0),
                "minimum integer velocity escaped the AI bound");
        check(RaceGame.aiVelocityOutOfRange(Integer.MAX_VALUE, 0),
                "maximum integer velocity escaped the AI bound");

        final Reachability reach = syntheticReachability();
        check(!reach.isAlive(0, 0, Integer.MIN_VALUE, 0),
                "minimum integer velocity escaped the reachability bound");
        check(reach.turnsToFinish(0, 0, Integer.MIN_VALUE, 0) == Integer.MAX_VALUE,
                "minimum integer velocity reached the turns array");
        check(!reach.isAlive(0, 0, Integer.MAX_VALUE, 0),
                "maximum integer velocity escaped the reachability bound");
    }

    private static void testReachabilityFailurePropagation() {
        final RaceGame game = new RaceGame(new java.util.Properties());
        final IllegalStateException expected = new IllegalStateException("expected reachability failure");
        try {
            final java.lang.reflect.Field ready = Reachability.class.getDeclaredField("reachabilityReady");
            final java.lang.reflect.Field failure = Reachability.class.getDeclaredField("reachabilityFailure");
            ready.setAccessible(true);
            failure.setAccessible(true);
            failure.set(game.reach, expected);
            ready.setBoolean(game.reach, true);
        } catch (final ReflectiveOperationException error) {
            throw new AssertionError("could not arrange reachability failure test", error);
        }
        try {
            game.reach.ensureReachabilityReady();
            throw new AssertionError("background reachability failure was swallowed");
        } catch (final IllegalStateException actual) {
            check(actual == expected, "reachability failure identity was not preserved");
        }
    }

    private static void testAutomaticStartPositionBounds() {
        final RaceGame game = new RaceGame(new java.util.Properties());
        game.gameCols = 2;
        game.gameRows = 2;
        game.players = new Player[]{new Player("AI", 1, Color.BLUE, Player.Kind.AI1) };
        game.startZoneA = new java.awt.geom.Area(new java.awt.geom.Rectangle2D.Double(-3, -3, 5, 5));
        try {
            final java.lang.reflect.Field zone = RaceGame.class.getDeclaredField("startZone");
            zone.setAccessible(true);
            zone.set(game, new float[][]{{-2, 1, 1, -2 }, {-2, -2, 1, 1 } });
            final java.lang.reflect.Method find = RaceGame.class.getDeclaredMethod("findStartPosition");
            find.setAccessible(true);
            final int[] position = (int[]) find.invoke(game);
            check(position != null, "clipped start zone lost every grid position");
            checkPoint(position, 0, 0);
        } catch (final ReflectiveOperationException error) {
            throw new AssertionError("could not arrange automatic start-position test", error);
        }
    }

    /** Round 345 (the owner, 2026-11-06: "fix"): with a seed, random starts give car k
     *  the seed's draw (StartPlacement.draw) over the start cells the cars before it left
     *  free, in x-then-y order -- a pure function of the seed, the car's number and those
     *  cells, so a second draw over the same free cells (an Undo) gives the same cell. The
     *  cars read one new Random(seed) in turn before, and car 1 took the same cell of
     *  every 8- or 16-cell zone in every seed 1-255. Without a seed every car still takes
     *  the first free cell. */
    private static void testSeededRandomStarts() {
        try {
            final java.lang.reflect.Field zone = RaceGame.class.getDeclaredField("startZone");
            zone.setAccessible(true);
            final java.lang.reflect.Method find = RaceGame.class.getDeclaredMethod("findStartPosition");
            find.setAccessible(true);
            for (final int[] size : new int[][]{{2, 4}, {4, 4}, {3, 4}, {5, 5}, {1, 2}}) {
                final int w = size[0], h = size[1], cars = Math.min(8, w * h);
                final RaceGame game = new RaceGame(new java.util.Properties());
                game.gameCols = 10;
                game.gameRows = 10;
                game.startZoneA = new java.awt.geom.Area(new java.awt.geom.Rectangle2D.Double(0.5, 0.5, w, h));
                // The polygon is one cell wider than the zone on every side, as a rotated
                // zone's bounding box is on 55 of the 84 fleet tracks: the cells it spans
                // outside the zone are no start cells.
                zone.set(game, new float[][]{{0, w + 1, w + 1, 0 }, {0, 0, h + 1, h + 1 } });
                final java.util.Set<String> firstCells = new java.util.HashSet<>();
                for (long seed = -2; seed <= 30; seed++) {
                    game.players = new Player[cars];
                    for (int k = 0; k < cars; k++)
                        game.players[k] = new Player("AI" + (k + 1), k + 1, Color.BLUE, Player.Kind.AI2);
                    game.setStartSeed(seed);
                    final List<int[]> free = new ArrayList<>();
                    for (int x = 1; x <= w; x++)
                        for (int y = 1; y <= h; y++)
                            free.add(new int[]{x, y });
                    for (int k = 0; k < cars; k++) {
                        game.subgamestate = k;
                        final int[] cell = (int[]) find.invoke(game);
                        final int[] expected = free.remove(StartPlacement.draw(seed, k + 1, free.size()));
                        check(cell != null && cell[0] == expected[0] && cell[1] == expected[1],
                                "car " + (k + 1) + " of " + cars + " on a " + w + "x" + h + " zone, seed " + seed
                                        + ": not the seed's draw over the cells left free");
                        final int[] again = (int[]) find.invoke(game);
                        check(java.util.Arrays.equals(cell, again), "car " + (k + 1) + ", seed " + seed
                                + ": a second draw over the same free cells moved the car");
                        game.players[k].setPosition(cell);
                        if (k == 0 && seed >= 1 && seed <= 10)
                            firstCells.add(cell[0] + "," + cell[1]);
                    }
                }
                check(firstCells.size() > 1, "car 1 takes one cell of a " + w * h + "-cell zone in every seed 1-10");
            }
            final RaceGame unseeded = new RaceGame(new java.util.Properties());
            unseeded.gameCols = 10;
            unseeded.gameRows = 10;
            unseeded.startZoneA = new java.awt.geom.Area(new java.awt.geom.Rectangle2D.Double(0.5, 0.5, 2, 4));
            zone.set(unseeded, new float[][]{{0, 3, 3, 0 }, {0, 0, 5, 5 } });
            unseeded.players = new Player[3];
            for (int k = 0; k < 3; k++)
                unseeded.players[k] = new Player("AI" + (k + 1), k + 1, Color.BLUE, Player.Kind.AI2);
            for (int k = 0; k < 3; k++) {
                unseeded.subgamestate = k;
                final int[] cell = (int[]) find.invoke(unseeded);
                checkPoint(cell, 1, 1 + k);
                unseeded.players[k].setPosition(cell);
            }
        } catch (final java.lang.reflect.InvocationTargetException error) {
            throw new AssertionError("findStartPosition threw", error.getCause());
        } catch (final ReflectiveOperationException error) {
            throw new AssertionError("could not arrange the seeded random-start test", error);
        }
    }

    /** The owner's drawn-track rule (2026-09-27): a closed loop needs eight
     *  points on each border for its checkpoints; open borders are free. */
    private static void testCoarseLoopBorders() {
        check(RaceGame.closedCoarseBorder(java.util.List.of(new int[]{10, 5}, new int[]{30, 5},
                new int[]{30, 25}, new int[]{5, 25}, new int[]{5, 7})),
                "a five-point border that closes on itself was not refused");
        check(!RaceGame.closedCoarseBorder(java.util.List.of(new int[]{10, 5}, new int[]{20, 5},
                new int[]{30, 5}, new int[]{30, 15}, new int[]{30, 25}, new int[]{15, 25},
                new int[]{5, 25}, new int[]{5, 7})),
                "an eight-point closed loop was refused");
        check(!RaceGame.closedCoarseBorder(java.util.List.of(new int[]{5, 5}, new int[]{30, 5},
                new int[]{30, 20})), "an open border was refused");
        check(!RaceGame.closedCoarseBorder(java.util.List.of(new int[]{7, 10}, new int[]{6, 6})),
                "the browser's tiny two-point circuit was refused");
        check(!RaceGame.closedCoarseBorder(java.util.List.of(new int[]{5, 5}, new int[]{8, 5},
                new int[]{6, 7})), "a short wiggle that never left its start was refused");
    }

    /** The owner, 2026-09-29: at the race turn limit the cars still racing are
     *  classified by progress -- fewer gate events owed, then nearer the next
     *  gate (unknown last), then the car that would move sooner. */
    private static void testTurnLimitByProgress() {
        final Player a = new Player("A", 1, Color.RED, Player.Kind.AI2), b = new Player("B", 2, Color.RED, Player.Kind.AI2),
                c = new Player("C", 3, Color.RED, Player.Kind.AI2), d = new Player("D", 4, Color.RED, Player.Kind.AI2),
                e = new Player("E", 5, Color.RED, Player.Kind.AI2);
        final List<RaceGame.Standing> standing = new ArrayList<>(List.of(
                new RaceGame.Standing(a, 3, 20, 0),                 // owes CP1, 20 turns out, moves first
                new RaceGame.Standing(b, 3, 5, 2),                  // owes CP1, 5 turns out
                new RaceGame.Standing(c, 2, 40, 4),                 // past CP1: most progress, moves last
                new RaceGame.Standing(d, 3, Integer.MAX_VALUE, 1),  // no map reading
                new RaceGame.Standing(e, 3, 20, 3)));               // A's tie, moves later
        standing.sort(RaceGame.BY_PROGRESS);
        check(standing.stream().map(s -> s.player().getName()).toList().equals(List.of("C", "B", "A", "E", "D")),
                "turn-limit standing not by progress: " + standing.stream().map(s -> s.player().getName()).toList());
    }

    /** Review, 2026-09-27: a drawing whose outer border closes but whose inner
     *  border stops more than LAP_CLOSURE_MAX short is refused -- computeLapGates
     *  would disable laps and race it point to point to a line beside the grid. */
    private static void testOpenLoopRefused() {
        final java.util.List<int[]> outer = java.util.List.of(new int[]{10, 5}, new int[]{25, 5},
                new int[]{40, 5}, new int[]{40, 20}, new int[]{40, 40}, new int[]{20, 40}, new int[]{5, 40},
                new int[]{5, 25}, new int[]{5, 12}, new int[]{6, 8});
        final java.util.List<int[]> shortInner = java.util.List.of(new int[]{14, 12}, new int[]{25, 12},
                new int[]{33, 12}, new int[]{33, 20}, new int[]{33, 33}, new int[]{20, 33}, new int[]{12, 33},
                new int[]{12, 25}, new int[]{12, 23});
        final java.util.List<int[]> closedInner = java.util.List.of(new int[]{14, 12}, new int[]{25, 12},
                new int[]{33, 12}, new int[]{33, 20}, new int[]{33, 33}, new int[]{20, 33}, new int[]{12, 33},
                new int[]{12, 25}, new int[]{12, 15});
        final String refusal = RaceGame.openLoopProblem(outer, shortInner);
        check(refusal != null && refusal.contains("right border ends 11 cells"),
                "a loop whose inner border stops 11 cells short was accepted: " + refusal);
        check(RaceGame.openLoopProblem(outer, closedInner) == null, "a closed loop was refused");
        check(RaceGame.openLoopProblem(closedInner, outer) == null, "a loop drawn inner border first was refused");
        // Review, 2026-09-28: a five-point inner loop is too short to close by
        // length, so refuseCoarseLoop passed it and laps were silently disabled.
        final java.util.List<int[]> smallInner = java.util.List.of(new int[]{20, 20}, new int[]{23, 20},
                new int[]{23, 23}, new int[]{20, 23}, new int[]{20, 21});
        final String coarse = RaceGame.openLoopProblem(outer, smallInner);
        check(coarse != null && coarse.contains("right border has 5"),
                "a loop with a five-point inner border was accepted: " + coarse);
        // Two loops side by side have no corridor between them.
        final java.util.List<int[]> besideOuter = closedInner.stream()
                .map(p -> new int[]{p[0] + 40, p[1]}).toList();
        final String apart = RaceGame.openLoopProblem(outer, besideOuter);
        check(apart != null && apart.contains("one border inside the other"),
                "two loops side by side were accepted: " + apart);
        check(RaceGame.openLoopProblem(java.util.List.of(new int[]{5, 5}, new int[]{40, 5}),
                java.util.List.of(new int[]{5, 12}, new int[]{40, 12})) == null, "a point-to-point drawing was refused");
        // Review, 2026-09-29: a hairpin whose closing walls meet at its mouth has
        // no lap. One point on the other ring's edge counted as inside when the
        // edge was a left or top one, so it passed opening west or north only.
        final int[][] inner = {{10, 14}, {15, 14}, {20, 14}, {25, 14}, {30, 14}, {37, 14},
                {37, 11}, {30, 11}, {25, 11}, {20, 11}, {15, 11}, {10, 11}};
        final int[][] outerU = {{10, 16}, {15, 16}, {20, 16}, {25, 16}, {30, 16}, {40, 16},
                {40, 9}, {30, 9}, {25, 9}, {20, 9}, {15, 9}, {10, 9}};
        final String[] openings = {"west", "east", "north", "south"};
        for (int o = 0; o < 4; o++) {
            final int orientation = o;
            final java.util.function.Function<int[][], java.util.List<int[]>> turn = points ->
                    java.util.Arrays.stream(points).map(q -> switch (orientation) {
                        case 0 -> new int[]{q[0], q[1]};
                        case 1 -> new int[]{50 - q[0], q[1]};
                        case 2 -> new int[]{q[1], q[0]};
                        default -> new int[]{q[1], 50 - q[0]};
                    }).toList();
            final String hairpin = RaceGame.openLoopProblem(turn.apply(inner), turn.apply(outerU));
            check(hairpin != null && hairpin.contains("must not touch"),
                    "a hairpin opening " + openings[o] + " was taken for a loop: " + hairpin);
        }
    }

    /** A durable write publishes like an atomic one. */
    private static void testDurableWrite() {
        try {
            final java.nio.file.Path settings = java.nio.file.Files.createTempDirectory("durable").resolve("user.properties");
            TrackIO.writeDurably(settings, out -> out.write("a=1\n".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            check(java.nio.file.Files.readString(settings).equals("a=1\n"), "a durable write did not publish");
        } catch (final java.io.IOException e) {
            throw new AssertionError(e);
        }
    }

    private static void testPolylineHelpers() {
        final java.util.List<int[]> path = java.util.List.of(new int[]{0, 0}, new int[]{0, 30}, new int[]{30, 30});
        final double[] third = TrackGeometry.pointAlong(path, 1.0 / 3);
        check(third[0] == 0 && Math.abs(third[1] - 20) < 1e-9, "a third of the length is not (0,20)");
        final double[] twoThirds = TrackGeometry.pointAlong(path, 2.0 / 3);
        check(Math.abs(twoThirds[0] - 10) < 1e-9 && twoThirds[1] == 30, "two thirds of the length is not (10,30)");
        final double[] near = TrackGeometry.nearestOn(path, 12, 20);
        check(near[0] == 12 && near[1] == 30, "the nearest point is not the foot on the second segment");
        final double[] corner = TrackGeometry.nearestOn(path, -5, 40);
        check(corner[0] == 0 && corner[1] == 30, "the nearest point is not the corner");
    }

    private static void testEmptyTrackUndo() {
        final RaceGame game = new RaceGame(new java.util.Properties());
        try {
            final java.lang.reflect.Field state = RaceGame.class.getDeclaredField("gamestate");
            state.setAccessible(true);
            state.set(game, GameState.DRAWTRACK);
        } catch (final ReflectiveOperationException error) {
            throw new AssertionError("could not arrange track undo test", error);
        }
        game.subgamestate = 0;
        game.clickedUndo();
        game.track = new Track();
        game.subgamestate = 1;
        game.clickedUndo();
        check(game.track.getLeft().isEmpty() && game.track.getRight().isEmpty(),
                "undo on an empty border changed track state");
    }

    private static void testDirectBlockedLookup() {
        final int width = 4, height = 5;
        final long inside = ((long) 2 << 32) | 3L;
        final long outside = ((long) -1 << 32) | 7L;
        final long[] cells = new long[]{inside, outside};
        final long[] direct = new long[(width * height + 63) >>> 6];
        final int index = 2 * height + 3;
        direct[index >>> 6] |= 1L << (index & 63);
        check(RaceAi.blockedContains(cells, 2, direct, width, height, 2, 3),
                "direct blocked-cell lookup missed an in-grid member");
        check(!RaceAi.blockedContains(cells, 2, direct, width, height, 1, 3),
                "direct blocked-cell lookup produced an in-grid false hit");
        check(RaceAi.blockedContains(cells, 2, direct, width, height, -1, 7),
                "blocked-cell outside-grid fallback missed a member");
        check(!RaceAi.blockedContains(cells, 2, direct, width, height, -1, 8),
                "blocked-cell outside-grid fallback produced a false hit");
    }

    private static void testCellOccupancyReuse() {
        final RaceAi.CellOccupancy occupancy = new RaceAi.CellOccupancy(3, 3);
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                occupancy.add(x, y);
        occupancy.remove(0, 0);
        check(!occupancy.contains(0, 0), "removed projected cell stayed occupied");
        occupancy.add(0, 0);
        check(occupancy.contains(0, 0), "re-added projected cell disappeared");
        occupancy.clear();
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                check(!occupancy.contains(x, y), "projected occupancy clear left stale state");

        occupancy.add(1, 1);
        occupancy.add(1, 1);
        occupancy.remove(1, 1);
        check(occupancy.contains(1, 1), "duplicate projected occupancy lost its count");
        occupancy.remove(1, 1);
        check(!occupancy.contains(1, 1), "projected occupancy count did not reach zero");
        occupancy.add(1, 1);
        occupancy.clear();
        check(!occupancy.contains(1, 1), "re-added projected cell survived the next clear");
    }

    private static void testTrackDistanceOrdering() {
        check(RaceAi.useTrackDistanceForStagedLaunch(0, 0, true),
                "a stationary start-zone car should use track-distance ordering");
        check(!RaceAi.useTrackDistanceForStagedLaunch(1, 0, true),
                "a moving start-zone car should retain velocity ordering");
        check(!RaceAi.useTrackDistanceForStagedLaunch(0, 0, false),
                "a stopped car outside the start zone should retain velocity ordering");
    }

    private static void testAiTurnRejectsManualDirection() {
        final RaceGame game = new RaceGame(new java.util.Properties());
        final Player ai = new Player("AI", 1, Color.BLUE, Player.Kind.AI1);
        ai.setPosition(p(5, 6));
        ai.setVelocity(p(1, 0));
        game.players = new Player[]{ai};
        game.subgamestate = 0;
        try {
            final java.lang.reflect.Field state = RaceGame.class.getDeclaredField("gamestate");
            state.setAccessible(true);
            state.set(game, GameState.PLAY);
        } catch (final ReflectiveOperationException error) {
            throw new AssertionError("could not arrange AI input-guard test", error);
        }
        game.clickedDirection(Direction.E);
        checkPoint(ai.getPosition(), 5, 6);
        checkPoint(ai.getVelocity(), 1, 0);
        // Input queued behind an AI move: GameUITests (the window's input gate).
    }

    private static void testSegmentIntersection() {
        check(TrackGeometry.checkIntersect(p(0, 0), p(10, 10), p(0, 10), p(10, 0), (byte) 0),
                "crossing diagonals should intersect");
        check(!TrackGeometry.checkIntersect(p(0, 0), p(10, 0), p(0, 2), p(10, 2), (byte) 0),
                "parallel separated segments should not intersect");
        check(TrackGeometry.checkIntersect(p(0, 0), p(10, 0), p(5, 0), p(15, 0), (byte) 0),
                "collinear overlap should intersect");
        check(TrackGeometry.checkIntersect(p(0, 0), p(10, 0), p(5, 0), p(5, 5), (byte) 0),
                "endpoint-to-interior T junction should intersect");
        check(TrackGeometry.checkIntersect(p(5, 0), p(5, 5), p(0, 0), p(10, 0), (byte) 0),
                "T-junction detection should be orientation independent");
        check(!TrackGeometry.checkIntersect(p(0, 0), p(10, 0), p(10, 0), p(20, 0), (byte) 2),
                "allowed adjacent endpoint should not count as self-intersection");
        check(TrackGeometry.lastSegmentIntersects(List.of(p(5, 5), p(5, 5)), List.of()),
                "duplicate first point created a zero-length left border segment");
        final List<int[]> left = List.of(p(5, 5), p(15, 5));
        check(!TrackGeometry.lastSegmentIntersects(left, List.of()), "valid first segment rejected");
        check(TrackGeometry.lastSegmentIntersects(List.of(p(5, 10), p(5, 10)), left),
                "duplicate first point created a zero-length right border segment");
        check(!TrackGeometry.lastSegmentIntersects(List.of(p(5, 10), p(15, 10)), left),
                "valid parallel border rejected");
        check(TrackGeometry.lastSegmentIntersects(List.of(p(5, 5), p(15, 5), p(15, 5)), List.of()),
                "duplicate later point accepted");
    }

    private static void testStartZone() {
        final float[][] zone = TrackGeometry.makeStartZone(p(0, 0), p(0, 10));
        check(zone.length == 2 && zone[0].length == 4 && zone[1].length == 4, "start zone shape changed");
        for (final float[] axis : zone)
            for (final float v : axis)
                check(Float.isFinite(v), "start zone produced non-finite coordinate");
    }

    private static int[] p(final int x, final int y) {
        return new int[]{x, y};
    }

    private static void checkPoint(final int[] p, final int x, final int y) {
        check(p[0] == x && p[1] == y, "unexpected point " + p[0] + "," + p[1]);
    }

    private static void check(final boolean condition, final String message) {
        if (!condition)
            throw new AssertionError(message);
    }
}
