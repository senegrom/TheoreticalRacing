package tr.logic;

import java.awt.Color;
import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import tr.gui.GameUI;
import tr.gui.RaceUI;

/** Regression contracts for fallback cache publication, resize and failed AI startup. */
public final class PreparationSafetyTests {
    private PreparationSafetyTests() {}

    public static void main(final String[] args) {
        testConcurrentGeometry();
        testParallelMaps();
        testPreparationFailures();
        testCheckpointMetadata();
        testCancelledPreparation();
        System.out.println("PreparationSafetyTests: the table of moves under four threads, serial/parallel maps, failure recovery, checkpoint metadata and cancelled preparation OK");
    }

    /** Restart cancels the old game's map preparation (owner, 2026-09-27): a
     *  cancelled build stops at its next check, the daemon reports the
     *  cancellation as its failure and publishes nothing, and a new game on
     *  the same track prepares normally. */
    private static void testCancelledPreparation() {
        Reachability.clearReachMemoForTests();
        RaceGame.clearOptimalMemoForTests();
        final RaceGame direct = corridor();
        direct.reach.computeDistMap();
        direct.cancelPreparation(0);
        try {
            direct.reach.computeReachability();
            throw new AssertionError("a cancelled reachability build completed");
        } catch (final java.util.concurrent.CancellationException expected) {
            // the build stopped at its first check
        }
        try {
            OptimalPotential.build(direct, 1, 16L << 20);
            throw new AssertionError("a cancelled exact-potential build completed");
        } catch (final java.util.concurrent.CancellationException expected) {
            // likewise
        }

        // Its table of moves is there already: the map's own work has to stop too.
        final RaceGame halfway = corridor();
        halfway.reach.roadMoves();
        set(halfway, "preparationCancelled", true);
        try {
            OptimalPotential.build(halfway, 1, 16L << 20);
            throw new AssertionError("an exact-potential build went on after the cancel");
        } catch (final java.util.concurrent.CancellationException expected) {
            // likewise
        }

        final RaceGame threaded = corridor();
        threaded.reach.computeDistMap();
        threaded.cancelPreparation(0);
        threaded.reach.startReachabilityCompute();
        try {
            threaded.reach.ensureReachabilityReady();
            throw new AssertionError("a cancelled preparation reported ready");
        } catch (final java.util.concurrent.CancellationException expected) {
            // the daemon's recorded failure
        }
        check(Reachability.reachMemoBytesForTests() == 0, "a cancelled preparation published maps");

        final RaceGame fresh = corridor();
        fresh.reach.computeDistMap();
        prepareReach(fresh);
        check(fresh.reach.isAlive(1, 1, 1, 0) && OptimalPotential.build(fresh, 1, 16L << 20) != null,
                "a game after a cancelled one did not prepare");
        Reachability.clearReachMemoForTests();
        RaceGame.clearOptimalMemoForTests();
    }

    private static void check(final boolean condition, final String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static Field field(final Object object, final String name) {
        try {
            final Field f = object.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (final ReflectiveOperationException e) { throw new AssertionError(e); }
    }
    private static void set(final Object object, final String name, final Object value) {
        try { field(object, name).set(object, value); }
        catch (final IllegalAccessException e) { throw new AssertionError(e); }
    }
    private static Object get(final Object object, final String name) {
        try { return field(object, name).get(object); }
        catch (final IllegalAccessException e) { throw new AssertionError(e); }
    }
    private static void invoke(final Object object, final String name) {
        try {
            final Method method = object.getClass().getDeclaredMethod(name);
            method.setAccessible(true);
            method.invoke(object);
        } catch (final ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    /** Bounded daemon workers make a broken probe loop fail instead of hanging CI. */
    private static void together(final Runnable... tasks) {
        final CountDownLatch ready = new CountDownLatch(tasks.length);
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final Thread[] threads = new Thread[tasks.length];
        for (int i = 0; i < tasks.length; i++) {
            final Runnable task = tasks[i];
            threads[i] = new Thread(() -> {
                ready.countDown();
                try {
                    if (!start.await(10, TimeUnit.SECONDS)) throw new AssertionError("start barrier timed out");
                    task.run();
                } catch (final Throwable error) { failure.compareAndSet(null, error); }
            }, "preparation-regression-" + i);
            threads[i].setDaemon(true);
            threads[i].start();
        }
        try {
            check(ready.await(10, TimeUnit.SECONDS), "workers did not reach start barrier");
            start.countDown();
            for (final Thread thread : threads) {
                thread.join(30_000);
                check(!thread.isAlive(), "concurrent cache/map worker hung");
            }
        } catch (final InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new AssertionError(error);
        } finally { start.countDown(); }
        if (failure.get() != null) throw new AssertionError("concurrent cache/map failure", failure.get());
    }

    private static RaceGame corridor() {
        final Properties props = new Properties();
        props.setProperty("aiStartPlacement", "informed");
        final RaceGame game = new RaceGame(props);
        game.gameCols = 12;
        game.gameRows = 4;
        game.totalLaps = 1;
        game.track = new Track();
        game.track.addLeft(0, 0); game.track.addLeft(12, 0);
        game.track.addRight(0, 4); game.track.addRight(12, 4);
        game.trackA = TrackGeometry.getToleranceExpandedShape(new Rectangle2D.Double(0, 0, 12, 4));
        game.startZoneA = new Area();
        game.finishLine = new Line2D.Double(11, 0, 11, 4);
        game.lapGates = new Line2D[]{game.finishLine, new Line2D.Double(4, 0, 4, 4), new Line2D.Double(8, 0, 8, 4)};
        set(game, "lapCrossGate", new Line2D.Double(11, .3, 11, 3.7));
        set(game, "lapFwdX", 1.0); set(game, "lapFwdY", 0.0);
        set(game, "finishFwdX", 1.0); set(game, "finishFwdY", 0.0);
        game.players = new Player[]{new Player("A", 1, Color.BLUE, Player.Kind.AI2),
                new Player("B", 2, Color.RED, Player.Kind.AI2)};
        game.players[0].setPosition(new int[]{1, 1});
        game.players[1].setPosition(new int[]{2, 2});
        return game;
    }

    /** The referee and the AI ask before the table of the places' moves is there, while it is built and after. */
    private static void testConcurrentGeometry() {
        final RaceGame game = corridor();
        final Runnable query = () -> {
            for (int x = 0; x <= game.gameCols; x++) for (int y = 0; y <= game.gameRows; y++)
                for (int dx = -13; dx <= 13; dx++) for (int dy = -4; dy <= 4; dy++)
                    check(game.isMoveLegalGeometry(x, y, x + dx, y + dy) == game.isMoveLegalGeometryExact(x, y, x + dx, y + dy),
                            "the table of moves disagrees with the referee");
        };
        check(game.reach.road == null, "the table was built before anyone asked for it");
        final AtomicReference<RoadMoves> built = new AtomicReference<>();
        final Runnable build = () -> {
            final RoadMoves moves = game.reach.roadMoves();
            if (!built.compareAndSet(null, moves))
                check(built.get() == moves, "two threads built two tables");
        };
        together(query, build, query, build);
        check(game.reach.road != null, "the table was not kept");
        query.run();
    }

    private static void prepareReach(final RaceGame game) {
        game.reach.computeReachability();
        game.reach.computeGateMaps(game.lapGates);
    }
    private static void testParallelMaps() {
        final RaceGame serial = corridor();
        serial.reach.computeDistMap();
        prepareReach(serial);
        final OptimalPotential expected = OptimalPotential.build(serial, 1, 16L << 20);
        check(expected != null, "small exact map missing");
        for (int iteration = 0; iteration < 3; iteration++) {
            final RaceGame parallel = corridor();
            parallel.reach.computeDistMap();
            final AtomicReference<OptimalPotential> actual = new AtomicReference<>();
            together(() -> prepareReach(parallel), () -> actual.set(OptimalPotential.build(parallel, 1, 16L << 20)));
            check(actual.get() != null, "parallel exact map missing");
            check(Arrays.deepEquals((short[][]) get(expected, "tables"), (short[][]) get(actual.get(), "tables"))
                    && Arrays.equals((int[]) get(expected, "later"), (int[]) get(actual.get(), "later")),
                    "parallel exact distances changed");
            for (final Field f : Reachability.class.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                final Class<?> type = f.getType();
                if (type.isArray()) {
                    check(java.util.Objects.deepEquals(get(serial.reach, f.getName()), get(parallel.reach, f.getName())),
                            "parallel reachability data changed: " + f.getName());
                }
            }
        }
    }

    private static void testPreparationFailures() {
        for (final Throwable failure : new Throwable[]{new OutOfMemoryError("injected preparation failure"),
                new IllegalStateException("injected preparation failure"), new LinkageError("injected preparation failure")}) {
            final RaceGame game = corridor();
            set(game, "gamestate", GameState.PLAY);
            set(game, "rui", new RaceUI(game.gameRows, game.gameCols));
            set(game, "isShowingPrePath", 5);
            final GameUI ui = (GameUI) get(game, "gameFrame");
            ui.setStatus("Computing track reachability...");
            ui.setUndoEnabled(true); ui.setOkEnabled(true);
            set(game.reach, "reachabilityFailure", failure);
            set(game.reach, "reachabilityReady", true);
            invoke(game, "doAiTurn");
            check(get(game, "gamestate") == GameState.FINISHED, "preparation failure left the race playing");
            check(get(ui, "status").toString().contains(failure.toString()), "failure not shown in persistent status");
            check(Boolean.FALSE.equals(get(ui, "undoEnabled")) && Boolean.FALSE.equals(get(ui, "okEnabled")),
                    "failed-race controls left enabled");
            check(Integer.valueOf(-1).equals(get(game, "isShowingPrePath")), "stale move preview retained");
            check(game.turnCount() == 0 && get(game, "gameLog").toString().isEmpty(), "failed preparation committed a move/result");
            invoke(game, "doAiTurn"); // already queued callbacks are harmless
            check(game.turnCount() == 0, "queued AI callback resumed a failed race");
        }
    }

    private static void testCheckpointMetadata() {
        final RaceGame game = corridor();
        invoke(game, "initGameLog");
        check(get(game, "gameLog").toString().contains("# checkpoints enabled\n"), "one-lap checkpoint metadata missing");
        game.lapGates = null;
        invoke(game, "initGameLog");
        check(get(game, "gameLog").toString().contains("# checkpoints disabled\n"), "ungated metadata missing");
    }
}
