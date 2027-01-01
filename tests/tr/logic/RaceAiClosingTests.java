package tr.logic;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Properties;
import java.util.Random;
import tr.gui.RaceUI;

/** Round 362: no landing that the one live rival can close. */
final class RaceAiClosingTests {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int OPEN = RaceAiClosing.OPEN;

    private RaceAiClosingTests() {}

    public static void main(final String[] args) throws Exception {
        testDecisions();
        testHomeWithoutTheMap();
        testAgainstPlainSearch();
        System.out.println("RaceAiClosingTests OK");
    }

    /** The closing times of nine landings as the AI itself asks for them, and what it plays. */
    private static void testDecisions() throws Exception {
        // The second car crashed four moves later here, in its twentieth: the leader's own line took its last landing with a way home, at (97,90).
        decision("silverstone", 25, new int[]{98, 75, 1, 7, 0, 1}, new int[]{97, 60, 1, 9, 0, 1}, new int[]{OPEN, OPEN, 0, 3, 3, 0, 0, 0, 0}, Direction.NW);
        // The same AI on another board, where NONE is right: nothing of the last one may be left.
        decision("silverstone", 25, new int[]{98, 66, 0, 9, 0, 1}, new int[]{97, 60, 1, 9, 0, 1}, new int[]{OPEN, OPEN, 0, OPEN, OPEN, 0, 0, 0, 0}, Direction.NONE);
        // To find that SW closes here takes nearly all the positions that a search may visit.
        decision("silverstone", 25, new int[]{95, 39, 0, 9, 1, 1}, new int[]{94, 27, 1, 10, 1, 1}, new int[]{OPEN, OPEN, 0, OPEN, OPEN, OPEN, 8, 2, 8}, Direction.NONE);
        // Here it crashed where the leader slowed: S and SW are as fast, and S closes in six moves.
        decision("hybrid15", 10, new int[]{84, 122, 5, 1, 2, 0}, new int[]{73, 120, 7, 1, 2, 0}, new int[]{OPEN, 0, 0, OPEN, 6, 0, OPEN, 6, 0}, Direction.SW);
        // The longest closing that is looked at.
        decision("spielberg", 3, new int[]{44, 61, -5, -9, 1, 1}, new int[]{49, 69, -6, -10, 1, 1}, new int[]{0, 0, 0, 8, 8, 8, OPEN, OPEN, OPEN}, Direction.S);
        // The same in the last lap: a car that is behind has nothing to lose there.
        decision("spielberg", 2, new int[]{44, 61, -5, -9, 1, 1}, new int[]{49, 69, -6, -10, 1, 1}, new int[]{0, 0, 0, 8, 8, 8, OPEN, OPEN, OPEN}, Direction.NONE);
        // Level with the rival, a car that moves first is ahead: it has the race to lose, in the last lap too.
        decision("hybrid1", 1, new int[]{117, 31, -5, -1, 0, 1}, new int[]{124, 34, -5, 0, 0, 1}, new int[]{5, OPEN, OPEN, 5, OPEN, OPEN, 4, OPEN, OPEN}, Direction.N);
        // But it takes no landing after which the rival holds a proven win.
        decision("lemans", 1, new int[]{95, 107, 4, 8, 0, 2}, new int[]{91, 101, 4, 9, 0, 2}, new int[]{OPEN, 4, 0, 0, 0, 0, 0, 0, 0}, Direction.NW);
        // On a course without laps.
        decision("zigzag", 1, new int[]{65, 56, 7, 0, 0, 1}, new int[]{55, 55, 7, -1, 0, 1}, new int[]{0, 0, 0, OPEN, OPEN, 7, OPEN, OPEN, 6}, Direction.SE);
        // Every landing finishes the race with the next move. Nobody could go round again from the fast ones, and nobody has to.
        decision("circle", 1, new int[]{43, 7, 7, -4, 0, 0}, new int[]{38, 10, 7, -4, 0, 0}, new int[]{0, 0, 0, 0, OPEN, OPEN, OPEN, OPEN, OPEN}, Direction.E);
        // Nothing is open. SW closes a move later than S, but by a proven win, which the rival plays at once.
        decision("monza", 3, new int[]{64, 25, 6, -5, 1, 0}, new int[]{58, 30, 5, -6, 1, 0}, new int[]{0, 0, 0, 0, 0, 0, 3, 2, 0}, Direction.S);
        // Nothing is open, for the leader finishes in its fourth move: the car keeps its line.
        decision("spa", 1, new int[]{45, 43, 0, -7, 0, 0}, new int[]{46, 58, -1, -8, 0, 0}, new int[]{0, 2, 0, 0, 4, 0, 0, 4, 0}, Direction.N);
        // Nothing is open either, and after the pick, NW, the rival holds a proven win: the car decides again and plays N.
        decision("loop", 3, new int[]{19, 36, 4, 3, 0, 2}, new int[]{18, 32, 4, 5, 0, 2}, new int[]{4, 4, 0, 0, 0, 0, 0, 0, 0}, Direction.N);
        // The leader is two moves from the finish and moves next, but E stands in its way: the car plays it, and wins the race.
        decision("loop", 1, new int[]{20, 10, 4, 3, 0, 0}, new int[]{20, 11, 2, 3, 0, 0}, new int[]{2, 2, 2, 2, 2, OPEN, 0, 0, 0}, Direction.E);
        // The rival is in its last lap, the car not yet: it has something to lose.
        decision("loop", 2, new int[]{35, 35, 1, -6, 1, 0}, new int[]{28, 38, 3, -8, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0, 4, OPEN}, Direction.SE);
        // Before the last lap a way to the finish alone is no way home: the rival can close SE in eight moves, and the car plays S.
        decision("loop", 2, new int[]{39, 23, -4, -5, 0, 0}, new int[]{37, 33, -3, -8, 0, 0}, new int[]{0, 0, 0, 0, 0, 0, 0, OPEN, 8}, Direction.S);
        // More than twenty cells from its rival the car drives its solo descent, but it takes no landing there either that the rival can
        // close: on Spa S, with the slow car 32 cells away and two laps behind, on Hybrid6 W, on the loop S.
        decision("spa", 10, new int[]{98, 109, 2, 4, 5, 1}, new int[]{88, 77, 5, 11, 7, 1}, new int[]{OPEN, 0, 0, OPEN, 0, 0, 4, 3, 0}, Direction.NW);
        decision("hybrid6", 10, new int[]{9, 87, -2, 3, 6, 2}, new int[]{24, 65, -4, 9, 8, 2}, new int[]{0, OPEN, OPEN, 4, 0, 0, 0, 0, 0}, Direction.N);
        decision("loop", 3, new int[]{33, 9, -6, 0, 0, 0}, new int[]{18, 38, -4, -7, 1, 1}, new int[]{0, 0, 0, 0, 0, OPEN, 0, 4, OPEN}, Direction.SE);
        // Only a real decision asks for that: a car of a forecast drives its plain solo move.
        check(inForecast(new int[]{18, 38}, new int[]{-4, -7}) == Direction.S, "in a forecast the car moves " + inForecast(new int[]{18, 38}, new int[]{-4, -7}));
        // On a course without laps the car that is behind leaves out only what hands the rival, four moves from home, a proven win.
        decision("zigzag", 1, new int[]{43, 6, -6, 2, 0, 1}, new int[]{14, 24, 1, -2, 0, 1}, new int[]{0, 0, 0, 4, 4, 4, OPEN, OPEN, OPEN}, Direction.S);
        // A car that is behind in its last lap has nothing to lose there either: it goes on with its solo landing.
        decision("loop", 2, new int[]{14, 16, 5, -3, 1, 0}, new int[]{33, 39, 0, -8, 1, 0}, new int[]{0, 0, 0, 0, 0, 3, 0, OPEN, OPEN}, Direction.E);
        // But not after W, its solo landing here, for then the rival holds a proven win.
        decision("loop", 2, new int[]{22, 8, -1, 2, 1, 0}, new int[]{22, 41, -2, -7, 1, 0}, new int[]{3, 0, 0, 3, 3, 0, 3, 3, 0}, Direction.NW);
        // NONE is the solo landing and E the next fastest; the rival can close both.
        decision("loop", 3, new int[]{31, 8, -4, 1, 1, 1}, new int[]{20, 42, -2, -8, 1, 0}, new int[]{0, 0, 0, 4, 3, 3, OPEN, OPEN, OPEN}, Direction.S);
        // Shortly before the turn limit nothing is asked.
        game.setQueryTurnCounter(4473);
        decision("loop", 3, new int[]{19, 12, 4, 0, 2, 0}, new int[]{16, 9, 5, 2, 2, 0}, new int[]{OPEN, OPEN, OPEN, OPEN, OPEN, OPEN, OPEN, OPEN, OPEN}, Direction.W);
        game.setQueryTurnCounter(0);
        // Beside the grid, which is closed to a car that has left it, no move leads on from W.
        decision("bigoval", 1, new int[]{15, 41, 2, 0, 0, 1}, new int[]{14, 39, 2, 3, 0, 1}, new int[]{0, 1, 0, 0, 0, 0, 0, 0, 0}, Direction.N);
        // From NW only an acceleration beyond the speed limit would finish, so it is closed like the others.
        decision("hybrid20", 2, new int[]{112, 50, 2, -11, 1, 0}, new int[]{109, 62, 3, -11, 1, 0}, new int[]{1, 0, 2, 2, 2, 2, 2, 2, 2}, Direction.NW);
    }

    /** Where the heap has no room for the exact map, the moves to the next gate are all that is known: a car that owes fewer gates is
     *  ahead, however far its next one is. */
    private static void testHomeWithoutTheMap() throws Exception {
        final String cap = System.getProperty("tr.optimalBuildBytes");
        System.setProperty("tr.optimalBuildBytes", "0");
        RaceGame.clearOptimalMemoForTests();
        try {
            final RaceGame g = course("circle");
            g.totalLaps = 2;
            g.players = new Player[]{car(1, new int[]{47, 10, 5, -2, 0, 1}), car(2, new int[]{80, 65, -2, 4, 0, 1})};
            g.subgamestate = 1;
            g.ai.computeAiMove();
            int last = -1;
            for (final int[] owed : new int[][]{{1, 0}, {1, 2}, {1, 1}, {0, 0}, {0, 2}, {0, 1}}) {
                final int moves = g.ai.movesHome(owed[0], owed[1], 80, 65, -2, 4);
                check(moves > last, "without the exact map a car in lap " + owed[0] + " before gate " + owed[1] + " is " + moves + " from home, not further than the one with a gate less, " + last);
                last = moves;
            }
        } finally {
            if (cap == null) System.clearProperty("tr.optimalBuildBytes");
            else System.setProperty("tr.optimalBuildBytes", cap);
            RaceGame.clearOptimalMemoForTests();
        }
    }

    private static String at = "";
    private static RaceGame game;

    /** {x, y, vx, vy, lap, gate} of the rival, which has the first seat, and of the car that decides. */
    private static void decision(final String course, final int laps, final int[] rival, final int[] me, final int[] times, final Direction move) throws Exception {
        if (!course.equals(at)) game = course(at = course);
        final RaceGame g = game;
        g.totalLaps = laps;
        g.players = new Player[]{car(1, rival), car(2, me)};
        g.subgamestate = 1;
        final Direction chosen = g.ai.computeAiMove(); // it sets the grid world that the times are asked in
        final int[] found = new int[9];
        for (final Direction d : DIRECTIONS) found[d.ordinal()] = g.ai.closing().closesIn(2, d);
        check(Arrays.equals(found, times), course + ": the landings close in " + Arrays.toString(found) + ", expected " + Arrays.toString(times) + "; the AI moves " + chosen);
        check(chosen == move, course + ": the AI moves " + chosen + ", expected " + move);
    }

    /** The second car's move on this board when it is one of a forecast's cars. */
    private static Direction inForecast(final int[] at, final int[] speed) throws Exception {
        final var depth = RaceAi.class.getDeclaredField("simDepth");
        final Method policy = RaceAi.class.getDeclaredMethod("optimalMoveAI1", int[].class, int[].class, int.class);
        depth.setAccessible(true);
        policy.setAccessible(true);
        depth.setInt(game.ai, 1);
        try {
            return (Direction) policy.invoke(game.ai, at, speed, 2);
        } finally {
            depth.setInt(game.ai, 0);
        }
    }

    /** What the search finds with its shortcuts and its budget, a plain one finds without, which looks three moves of the rival ahead: on
     *  a first lap, and on the last, where the finish counts. */
    private static void testAgainstPlainSearch() throws Exception {
        final Random random = new Random(20261228);
        final int[] found = new int[5];
        int boards = 0, finishing = 0;
        for (final String course : new String[]{"hybrid15", "silverstone", "monaco", "loop"}) {
            final RaceGame g = course(course);
            g.totalLaps = 3;
            g.aiGridLegal = false;
            final RaceAiClosing closing = new RaceAiClosing(g, landings(g), home(g), RaceAiClosing.MOVES);
            for (int left = 300; left > 0;) {
                final int x = random.nextInt(g.gameCols), y = random.nextInt(g.gameRows), vx = random.nextInt(19) - 9, vy = random.nextInt(19) - 9;
                final int lap = left % 2 * 2, gate = lap == 0 ? 1 : 0;
                if (!onItsWay(g, lap, gate, x, y, vx, vy)) continue;
                final int rx = x + vx + random.nextInt(9) - 4, ry = y + vy + random.nextInt(9) - 4, rvx = vx + random.nextInt(7) - 3, rvy = vy + random.nextInt(7) - 3;
                if (rx == x && ry == y || !onItsWay(g, lap, gate, rx, ry, rvx, rvy)) continue;
                left--;
                boards++;
                final int[] rival = {rx, ry, rvx, rvy, lap, gate}, me = {x, y, vx, vy, lap, gate};
                g.players = new Player[]{car(1, rival), car(2, me)};
                for (final Direction d : DIRECTIONS) {
                    lost = false;
                    final int time = closing.closesIn(2, d), plain = plain(g, me, rival, d);
                    if (lost) continue;
                    check(time == plain || plain == OPEN && time > 3 && time <= RaceAiClosing.MOVES, course + " lap " + lap + " (" + x + "," + y + ") v(" + vx + "," + vy + ") behind (" + rx + "," + ry + ") v(" + rvx + "," + rvy + "), "
                            + d + ": closes in " + time + ", by the plain search in " + plain);
                    found[time == OPEN ? 4 : Math.min(time, 3)]++;
                    if (time == OPEN && finishes(g, after(g, me, rival, d))) finishing++;
                }
            }
        }
        check(found[1] > 0 && found[2] > 0 && found[3] > 0 && found[4] > 0 && finishing > 0, "the boards show too little: " + Arrays.toString(found) + ", " + finishing);
        System.out.println("Closing checks: " + boards + " boards; landings without a way home " + found[0] + ", closed in one, two, three moves "
                + found[1] + "/" + found[2] + "/" + found[3] + ", open " + found[4] + ", " + finishing + " of them a move before the finish");
    }

    private static int plain(final RaceGame g, final int[] me, final int[] rival, final Direction d) {
        final int[] landed = after(g, me, rival, d);
        if (landed == null) return 0;
        if (finishes(g, landed)) return OPEN;
        if (!goesOn(g, landed)) return 0;
        final int leg = RaceAiDuelSearch.closedAfter(g, 2, d), soonest = leg > 0 ? leg : OPEN;
        for (int own = 1; own <= Math.min(3, soonest - 1); own++) if (closes(g, rival, landed, own)) return own;
        return soonest;
    }

    private static boolean closes(final RaceGame g, final int[] rival, final int[] car, final int moves) {
        for (final Direction d : DIRECTIONS) {
            final int[] on = after(g, rival, car, d);
            if (on != null && stuck(g, on, car, moves - 1)) return true;
        }
        return false;
    }

    /** Has the plain search met a car without a way on though no rival was near? The maps count the starting grid as road: beside it,
     *  once it is closed, there are such places. */
    private static boolean lost;

    private static boolean goesOn(final RaceGame g, final int[] car) {
        for (final Direction d : DIRECTIONS) if (after(g, car, new int[]{-99, -99}, d) != null) return true;
        return false;
    }

    private static boolean stuck(final RaceGame g, final int[] rival, final int[] car, final int moves) {
        if (finishes(g, car)) return false;
        lost |= !goesOn(g, car);
        for (final Direction d : DIRECTIONS) {
            final int[] on = after(g, car, rival, d);
            if (on != null && (moves == 0 || !closes(g, rival, on, moves))) return false;
        }
        return true;
    }

    private static boolean finishes(final RaceGame g, final int[] c) {
        for (final Direction d : DIRECTIONS)
            if (!RaceGame.aiVelocityOutOfRange(c[2] + d.dx, c[3] + d.dy)
                    && g.evaluateMove(c[4], c[5], c[0], c[1], c[0] + c[2] + d.dx, c[1] + c[3] + d.dy, false).finishes()) return true;
        return false;
    }

    /** The state after a move to a free legal landing with a way home; null for any other move, and for one that finishes. */
    private static int[] after(final RaceGame g, final int[] c, final int[] other, final Direction d) {
        final int vx = c[2] + d.dx, vy = c[3] + d.dy, x = c[0] + vx, y = c[1] + vy;
        if (RaceGame.aiVelocityOutOfRange(vx, vy) || x == other[0] && y == other[1]) return null;
        final RaceGame.MoveResult r = g.evaluateMove(c[4], c[5], c[0], c[1], x, y, false);
        if (!r.legal() || r.finishes() || !(c[4] + 1 < g.totalLaps ? g.reach.isAlive(x, y, vx, vy) : onItsWay(g, r.lapAfter(), r.gateAfter(), x, y, vx, vy))) return null;
        return new int[]{x, y, vx, vy, r.lapAfter(), r.gateAfter()};
    }

    private static boolean onItsWay(final RaceGame g, final int lap, final int gate, final int x, final int y, final int vx, final int vy) {
        return (lap + 1 == g.totalLaps || g.reach.isAlive(x, y, vx, vy)) && home(g).turns(lap, gate, x, y, vx, vy) != Integer.MAX_VALUE;
    }

    private static RaceAiClosing.Home home(final RaceGame g) {
        return (lap, gate, x, y, vx, vy) -> g.optimalPotential().movesToFinish(OptimalPotential.remainingEvents(gate, lap, g.totalLaps), x, y, vx, vy);
    }

    private static RaceAiClosing.Landings landings(final RaceGame g) {
        return (x, y, vx, vy) -> {
            int mask = 0;
            for (final Direction d : DIRECTIONS) {
                final int nvx = vx + d.dx, nvy = vy + d.dy;
                if (!RaceGame.aiVelocityOutOfRange(nvx, nvy) && g.aiMoveLegal(x, y, x + nvx, y + nvy) && g.reach.isAlive(x + nvx, y + nvy, nvx, nvy))
                    mask |= 1 << d.ordinal();
            }
            return mask;
        };
    }

    /** The loop of blood/closing_tests.blood. */
    private static final String LOOP = "gameX=50\ngameY=50\ntrackLeft=24,5;11,11;5,25;11,39;25,45;39,39;45,25;39,11;26,5\ntrackRight=24,17;19,19;17,25;19,31;25,33;31,31;33,25;31,19;26,17\n";
    /** A straight course without laps. */
    private static final String ROAD = "gameX=40\ngameY=15\ntrackLeft=3,2;36,2\ntrackRight=3,12;36,12\n";

    /** A course of the game, or the loop. */
    static RaceGame course(final String name) throws Exception {
        final Properties p = new Properties();
        if (name.equals("loop") || name.equals("road")) p.load(new java.io.StringReader(name.equals("loop") ? LOOP : ROAD));
        else try (InputStream in = Files.newInputStream(Path.of("tracks/" + name + ".track"))) { p.load(in); }
        p.setProperty("lastTrackLeft", p.getProperty("trackLeft"));
        p.setProperty("lastTrackRight", p.getProperty("trackRight"));
        final TrackIO.TrackData data = TrackIO.loadLastTrackData(p);
        final RaceGame g = new RaceGame(p);
        g.gameCols = data.gameX();
        g.gameRows = data.gameY();
        g.track = new Track();
        for (final int[] xy : data.left()) g.track.addLeft(xy[0], xy[1]);
        for (final int[] xy : data.right()) g.track.addRight(xy[0], xy[1]);
        final var ui = RaceGame.class.getDeclaredField("rui");
        ui.setAccessible(true);
        ui.set(g, new RaceUI(g.gameRows, g.gameCols));
        g.players = new Player[0];
        final Method build = RaceGame.class.getDeclaredMethod("buildTrackGeometry");
        build.setAccessible(true);
        build.invoke(g);
        g.reach.ensureReachabilityReady();
        return g;
    }

    private static Player car(final int number, final int[] c) {
        final Player p = new Player("P" + number, number, java.awt.Color.BLUE, Player.Kind.AI1);
        p.setPosition(new int[]{c[0], c[1]});
        p.setVelocity(new int[]{c[2], c[3]});
        p.restoreLapState(new int[]{c[4], c[5], 0, 0, 0, 0, 1});
        return p;
    }

    private static void check(final boolean ok, final String what) {
        if (!ok) throw new AssertionError(what);
    }
}
