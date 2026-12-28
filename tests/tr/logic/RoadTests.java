package tr.logic;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import tr.gui.RaceUI;

/**
 * Round 359 gave the road one definition, by arithmetic (Corridor), listed every move of an AI car (RoadMoves) and let the
 * maps count by place. The definition it replaced is written out here once more, on the referee's shapes, and holds the
 * new one: on shipped courses, on drawn ones made up here, and in the maps, whose hashes were taken from the engine
 * before the round.   args, for a longer run by hand: the number of made-up courses and the first one's seed
 */
public final class RoadTests {
    private RoadTests() {}

    public static void main(final String[] args) throws Exception {
        final int drawn = args.length > 0 ? Integer.parseInt(args[0]) : 16, first = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        testPoints(course("hairpin")); // point to point
        testPoints(course("gear"));
        testMoves(course("hairpin"), "hairpin");
        testMoves(course("chicane"), "chicane");
        testMoves(course("triangle"), "triangle");
        // The grid lies two cells behind the line and may leave the board, and so may the corner that closes a loop: a
        // person's move there is legal. A cell a hundredth beside a long wall leads onto it.
        for (final RaceGame g : new RaceGame[]{
                drawn(40, 19, "1,5;5,11;13,12;14,11;18,10;27,12;28,10;36,9", "0,9;4,16;13,19;14,14;19,12;26,19;29,14;35,11"),
                drawn(34, 32, "18,30;22,22;24,20;29,16;27,12;25,8;21,5;16,4;11,6;7,11;7,16;8,19;12,22;12,27",
                        "17,23;20,20;22,19;24,16;24,13;21,12;20,9;17,11;14,11;12,13;13,16;11,18;14,19;15,21"),
                drawn(34, 32, "18,2;22,10;24,12;29,16;27,20;25,24;21,27;16,28;11,26;7,21;7,16;8,13;12,10;12,5",
                        "17,9;20,12;22,13;24,16;24,19;21,20;20,23;17,21;14,21;12,19;13,16;11,14;14,13;15,11"), // upside down
                drawn(10, 336, "0,336;2,168;1,0", "4,336;5,159;9,0")}) {
            testPoints(g);
            testMoves(g, "the drawn course of " + g.gameCols + " by " + g.gameRows);
        }
        int laps = 0;
        long moves = 0;
        for (int seed = first; seed < first + drawn; seed++) {
            final RaceGame g = madeUp(seed);
            if (g.lapGates != null) laps++;
            testPoints(g);
            moves += testMoves(g, "made-up course " + seed);
        }
        check(laps > 0 && laps < drawn, "the made-up courses are all of one kind");
        // Hairpin has a road and no laps; triangle has cells its distance map does not reach; hybrid12 has a pocket that
        // the exact race map must keep out of; on cog a passage counts only if the next checkpoint can be reached from it.
        testMaps("hairpin", "19237f0fc11798b0", "9722ad419c5a5bc3", "c30e92f1837def81", "51064fc52552ada9");
        testMaps("triangle",
            "ba0346cbf0f584a3", "733af2a9c4d3aeb4", "d33691cc92b45661", "133778670945b71");
        testMaps("gear",
            "e4b076ba2272770c", "c2e8761297a47e4a", "321a951aa09511a", "62aeb5a285dfc616",
            "304431a8bf36aa6b", "21ec372e8a2dc980", "978c3c89dbc6c57",
            "6bc5d8cba7cad0c0", "3a343dc0df1364f0", "bf17470378646ecb",
            "91bda90bda272cb");
        testMaps("cog",
            "c7a21c9150a00372", "a173c35db611020a", "7466592fb714ba52", "96c840e006cd31ed",
            "2aa5970df39bdd67", "70a7cad80e7513ae", "a52ae32c41b7c62c",
            "332284c7f7d46c0", "da8a1ec0ebfbe6ff", "cd61a310deea3875",
            "b8a4fa4ab8df7bf7");
        testMaps("hybrid12",
            "8d1bd07f142e6acd", "37012d378a22a26e", "cd0b347277c07670", "d572d1d35689586",
            "fa123ef7d07c31e", "fee825cfda6e58be", "5c0aae654d1e1462",
            "58924a3640a541dc", "aafde53e7e44f66", "853f30f247b536fa",
            "df057f5fda0170cb");
        testGateWithOneWayOn();
        testRaceMaps();
        System.out.println("RoadTests: the arithmetic road, every move of an AI car on " + drawn + " made-up courses (" + laps
                + " with laps, " + moves + " legal moves) and the maps of five courses are those of the referee's shapes OK");
    }

    private static void check(final boolean condition, final String message) {
        if (!condition) throw new AssertionError(message);
    }

    /** Points on and between the cells: the corridor, the grid and the two together against the shapes. */
    private static void testPoints(final RaceGame g) {
        final Corridor road = g.corridor();
        check(road.track == g.trackA && road.closing(List.of()).length > 0, "the course's corridor asks its shapes");
        for (int i = 0; i <= 4 * g.gameCols; i++)
            for (int j = 0; j <= 4 * g.gameRows; j++) {
                final double x = i / 4.0, y = j / 4.0;
                final boolean track = g.trackA.contains(x, y), zone = g.startZoneA.contains(x, y);
                if (road.corridor(x, y) != Corridor.OUTSIDE != track || road.onGrid(x, y) != zone || road.contains(x, y) != (track || zone))
                    throw new AssertionError("the road disagrees with its shapes at " + x + "," + y);
            }
        // Just inside and just outside the tolerance of 0.005 along every wall.
        for (final List<int[]> border : List.<List<int[]>>of(g.track.getLeft(), g.track.getRight())) {
            int[] from = null;
            for (final int[] to : border) {
                if (from != null && !java.util.Arrays.equals(from, to)) {
                    final double length = Math.hypot(to[0] - from[0], to[1] - from[1]);
                    for (final double t : new double[]{0.25, 0.5, 0.8})
                        for (final double off : new double[]{-0.0065, -0.0035, 0.0035, 0.0065}) {
                            final double x = from[0] + t * (to[0] - from[0]) - off * (to[1] - from[1]) / length;
                            final double y = from[1] + t * (to[1] - from[1]) + off * (to[0] - from[0]) / length;
                            check(road.corridor(x, y) != Corridor.OUTSIDE == g.trackA.contains(x, y),
                                    "the road disagrees with its shapes beside a wall at " + x + "," + y);
                        }
                }
                from = to;
            }
        }
    }

    /** Every move of an AI car from every cell: legal, over the line with a legal run-up, over the pocket. */
    private static long testMoves(final RaceGame g, final String name) {
        final RoadMoves road = g.reach.roadMoves();
        final int w = g.gameCols + 1, h = g.gameRows + 1, max = RaceGame.AI_MAX_SPEED;
        final boolean[] open = new boolean[w * h];
        for (int x = 0; x < w; x++)
            for (int y = 0; y < h; y++)
                open[x * h + y] = onShapes(g, x, y);
        long legal = 0;
        for (int x = 0; x < w; x++)
            for (int y = 0; y < h; y++) {
                boolean any = false;
                for (int dx = -max; dx <= max; dx++)
                    for (int dy = -max; dy <= max; dy++) {
                        final int nx = x + dx, ny = y + dy;
                        final boolean on = nx >= 0 && ny >= 0 && nx < w && ny < h;
                        final boolean ok = (on ? open[nx * h + ny] : onShapes(g, nx, ny)) && legalOnShapes(g, x, y, nx, ny);
                        final String move = name + ": the move from " + x + "," + y + " to " + nx + "," + ny;
                        final int listed = road.verdict(x, y, nx, ny);
                        check(listed == (on ? ok ? 1 : 0 : -1), move + (ok ? " is legal and listed as " : " is not legal and listed as ") + listed);
                        check(g.isMoveLegalGeometry(x, y, nx, ny) == ok && g.isMoveLegalGeometryExact(x, y, nx, ny) == ok,
                                move + " is judged otherwise by the referee");
                        final int state = road.state(x, y, dx, dy);
                        final boolean over = g.crossesFinish(x, y, nx, ny), finishes = over && runUpOnShapes(g, x, y, nx, ny);
                        check(!over || g.finishRunUpLegal(x, y, nx, ny) == finishes, move + " has the wrong run-up");
                        check(RoadMoves.has(road.finishing, state) == finishes, move + " has the wrong finish");
                        if (ok) check(g.touchesPocket(x, y, nx, ny, false) == overPocketOnShapes(g, x, y, nx, ny), move + " has the wrong pocket");
                        if (!ok || !on) continue;
                        any = true;
                        legal++;
                        final int place = road.placeOf[x * h + y];
                        check(road.landing(place, dx + max, dy + max) == road.state(nx, ny, dx, dy)
                                && road.cameFrom(road.state(nx, ny, dx, dy)) == place, move + " does not lead there and back");
                    }
                check(!any && !open[x * h + y] || road.placeOf[x * h + y] > 0, name + ": the cell " + x + "," + y + " is no place");
            }
        check(road.verdict(-1, 0, 0, 0) == -1 && road.verdict(0, 0, max + 1, 0) == -1 && road.verdict(0, 0, 0, -1) == -1,
                "a move that is not in the table was judged by it");
        return legal;
    }

    private static boolean onShapes(final RaceGame g, final double x, final double y) {
        return g.trackA.contains(x, y) || g.startZoneA.contains(x, y);
    }

    /** The rule as it was before round 359: the landing and about two points a cell on the shapes, and no wall crossed. */
    private static boolean legalOnShapes(final RaceGame g, final int x1, final int y1, final int x2, final int y2) {
        final int n = Math.max(2, (int) Math.ceil(Math.hypot(x2 - x1, y2 - y1) * 2));
        final double dx = (double) (x2 - x1) / n, dy = (double) (y2 - y1) / n;
        for (int j = 1; j < n; j++)
            if (!onShapes(g, x1 + j * dx, y1 + j * dy)) return false;
        for (final List<int[]> border : List.<List<int[]>>of(g.track.getLeft(), g.track.getRight())) {
            int[] from = null;
            for (final int[] to : border) {
                if (from != null && TrackGeometry.checkIntersect(from, to, new int[]{x1, y1}, new int[]{x2, y2}, (byte) 3)) return false;
                from = to;
            }
        }
        return true;
    }

    /** Is a finishing move's way up to the line on the shapes, and does it cross no wall? */
    private static boolean runUpOnShapes(final RaceGame g, final int x1, final int y1, final int x2, final int y2) {
        final var line = g.crossingLine();
        final double rx = line.getX2() - line.getX1(), ry = line.getY2() - line.getY1();
        final double sx = (double) x2 - x1, sy = (double) y2 - y1, cross = rx * sy - ry * sx;
        final double at = cross == 0 ? 1 : ((x1 - line.getX1()) * ry - (y1 - line.getY1()) * rx) / cross;
        if (!(at >= 0 && at < 1)) return onShapes(g, x2, y2) && legalOnShapes(g, x1, y1, x2, y2);
        if (!onShapes(g, x1, y1) || TrackGeometry.segmentCrossesPathBefore(x1, y1, x2, y2, at, List.copyOf(g.track.getLeft()))
                || TrackGeometry.segmentCrossesPathBefore(x1, y1, x2, y2, at, List.copyOf(g.track.getRight()))) return false;
        final double ex = x1 + at * sx, ey = y1 + at * sy;
        final int n = Math.max(2, (int) Math.ceil(Math.hypot(ex - x1, ey - y1) * 2));
        for (int j = 1; j < n; j++) {
            final double c = (double) j / n;
            if (!onShapes(g, x1 + c * at * sx, y1 + c * at * sy)) return false;
        }
        return true;
    }

    /** Does a move touch the grid beside the corridor: at its ends or at one of the points between? */
    private static boolean overPocketOnShapes(final RaceGame g, final int x1, final int y1, final int x2, final int y2) {
        final int n = Math.max(2, (int) Math.ceil(Math.hypot(x2 - x1, y2 - y1) * 2));
        for (int j = 0; j <= n; j++) {
            final double c = (double) j / n, x = x1 + c * (x2 - x1), y = y1 + c * (y2 - y1);
            if (g.startZoneA.contains(x, y) && !g.trackA.contains(x, y)) return true;
        }
        return false;
    }

    /** Round 208: where no crossing of the line lands with two ways on, those with one count, or the course had no laps. */
    private static void testGateWithOneWayOn() throws Exception {
        final Reachability r = new Reachability(new RaceGame(new Properties()));
        r.road = RoadMoves.blank(4, 1);
        final int start = r.road.state(0, 0, 1, 0), on = r.road.state(1, 0, 1, 0), further = r.road.state(1, 0, 2, 0);
        for (final int move : new int[]{start, on}) r.road.legal[move / RoadMoves.SPAN] |= 1 << move % RoadMoves.SPAN;
        r.openMoves = r.road.legal.clone();
        r.gateTurns = new short[3][];
        final java.util.function.BiConsumer<String, Object> set = (name, value) -> {
            try {
                final var f = Reachability.class.getDeclaredField(name);
                f.setAccessible(true);
                f.set(r, value);
            } catch (final ReflectiveOperationException e) { throw new AssertionError(e); }
        };
        set.accept("gatePassages", new int[][]{{start}, {}, {}});
        final Method build = Reachability.class.getDeclaredMethod("computeGateMap", int.class, short[].class);
        build.setAccessible(true);
        for (final boolean two : new boolean[]{false, true}) {
            if (two) r.openMoves[further / RoadMoves.SPAN] |= 1 << further % RoadMoves.SPAN;
            r.robustSeedFallback = false;
            set.accept("admittedPassages", new int[3][]);
            set.accept("gateStates", new int[3][]);
            final short[] turns = (short[]) build.invoke(r, 0, null);
            check(turns[start] == 1 && r.robustSeedFallback != two, "a crossing that lands with " + (two ? "two ways" : "one way")
                    + " on counts " + turns[start] + ", fallback " + r.robustSeedFallback);
        }
    }

    /** Round 361: every lap race has its exact race map, and a long race takes hardly more room for it than a short one. */
    private static void testRaceMaps() throws Exception {
        final RaceGame large = course("nordschleife");
        check(tables(large, 99) <= tables(large, 3), "99 laps of the Nordschleife take more tables than three");
        // Where the best average lap is no whole number of moves the laps repeat every few laps only.
        for (final int seed : new int[]{14, 880, 924})
            check(tables(madeUp(seed), 99) <= 24, "99 laps on made-up course " + seed + " take " + tables(madeUp(seed), 99) + " tables");
        final Method shift = OptimalPotential.class.getDeclaredMethod("shift", long[].class, long[].class);
        shift.setAccessible(true);
        final long one = 1L << 32;
        final long[] moves = {3 * one | 7, 5 * one | 9, 4 * one | 12 };
        check((int) shift.invoke(null, moves, new long[]{20 * one | 7, 22 * one | 9, 21 * one | 12 }) == 17, "a lap 17 moves longer is not seen");
        for (final long[] other : new long[][]{{20 * one | 7, 22 * one | 9, 22 * one | 12 }, {20 * one | 7, 22 * one | 9, 21 * one | 13 }, {20 * one | 7, 22 * one | 9 },
                {20 * one | 7, 22 * one | 9, 21 * one | 12, 23 * one | 14 }})
            check((int) shift.invoke(null, moves, other) < 0, "other moves pass for the same");
        check((int) shift.invoke(null, new long[0], new long[0]) == 0, "two stages that nothing can reach are not the same");
        // What the heap leaves: a fixed share, and room for the other maps of a very large course.
        check(RaceGame.exactMapRoom(1L << 30, 10L << 20) == 512L << 20 && RaceGame.exactMapRoom(8L << 30, 10L << 20) == 6L << 30
                && RaceGame.exactMapRoom(1L << 30, 100L << 20) == 224L << 20 && RaceGame.exactMapRoom(512L << 20, 1L << 20) == 0, "the heap's share has changed");
        final RaceGame six = course("gear");
        six.totalLaps = 6;
        check(course("gear").optimalPotential() != six.optimalPotential(), "a race of six laps has the map of one lap");
        testDistances(six, "gear", 3, 11);
        for (final String name : new String[]{"hybrid12", "hybrid6" }) { // a pocket under legal moves, and one that finishes cross
            final RaceGame g = course(name);
            g.totalLaps = 3;
            testDistances(g, name, 3, 11);
        }
        // Here only finishes that land beside the road cross the pocket, so no legal move tells of it.
        final RaceGame ring = drawn(27, 27, "18,17;18,13;18,9;14,9;9,9;9,13;9,18;14,17;18,18", "25,22;25,12;24,3;14,3;3,3;3,13;3,24;14,24;22,25");
        ring.totalLaps = 2;
        testDistances(ring, "the ring", 1, 3);
        // Its laps repeat, however many there are.
        final int[] races = new int[3];
        for (int k = 0; k < 3; k++)
            races[k] = fromTheGrid(ring, new int[]{40, 52, 6040 }[k]);
        check(races[2] > 0xffff && races[2] == races[0] + 500 * (races[1] - races[0]), "6,040 laps of the ring take " + races[2] + " moves, 40 "
                + races[0] + " and 52 " + races[1]);
        // A table begun more moves from the finish than a short can count: its numbers start at the nearest entry.
        final RaceGame far = course("hybrid12");
        check(tables(far, 1500) <= 24 && fromTheGrid(far, 1500) > 0xffff, "1,500 laps of Hybrid12 take " + fromTheGrid(far, 1500) + " moves and "
                + tables(far, 1500) + " tables");
    }

    /** The fewest moves for so many laps from rest on the course's best cell. */
    private static int fromTheGrid(final RaceGame g, final int laps) {
        final OptimalPotential map = OptimalPotential.build(g, laps, 128L << 20);
        int least = Integer.MAX_VALUE;
        for (int x = 0; x <= g.gameCols; x++)
            for (int y = 0; y <= g.gameRows; y++)
                least = Math.min(least, map.movesToFinish(3 * laps, x, y, 0, 0));
        return least;
    }

    private static int tables(final RaceGame g, final int laps) throws Exception {
        final OptimalPotential map = OptimalPotential.build(g, laps, 128L << 20);
        check(map != null, laps + " laps have no exact race map in 128 MiB");
        return (int) (map.retainedBytes() / OptimalPotential.tableBytes(g.reach.roadMoves()));
    }

    /** Every distance asked is one more than the least that the referee's nine moves leave. With 3 and 11 it asks every third
     *  column of the board and every eleventh velocity, with 1 and 1 all of them. */
    static void testDistances(final RaceGame g, final String name, final int columns, final int velocities) {
        final OptimalPotential race = OptimalPotential.build(g, g.totalLaps, 128L << 20);
        int live = 0;
        for (int x = 0; x <= g.gameCols; x += columns)
            for (int y = 0; y <= g.gameRows; y++)
                for (int v = x % velocities; v < RoadMoves.STATES; v += velocities)
                    for (int owed = 1; owed <= 3 * g.totalLaps; owed++) {
                        final int vx = v / RoadMoves.SPAN - RoadMoves.VMAX, vy = v % RoadMoves.SPAN - RoadMoves.VMAX;
                        final int lap = g.totalLaps - 1 - (owed - 1) / 3, gate = (3 - (owed - 1) % 3) % 3;
                        int least = Integer.MAX_VALUE;
                        for (final Direction d : Direction.values()) {
                            final int nvx = vx + d.dx, nvy = vy + d.dy;
                            if (Math.abs(nvx) > RoadMoves.VMAX || Math.abs(nvy) > RoadMoves.VMAX)
                                continue;
                            final RaceGame.MoveResult move = g.evaluateMove(lap, gate, owed == 3 * g.totalLaps, x, y, x + nvx, y + nvy, false);
                            if (move.legal())
                                least = Math.min(least, move.finishes() ? 0 : race.movesToFinish(OptimalPotential.remainingEvents(
                                        move.gateAfter(), move.lapAfter(), g.totalLaps), x + nvx, y + nvy, nvx, nvy));
                        }
                        final int told = race.movesToFinish(owed, x, y, vx, vy);
                        check(told == (least == Integer.MAX_VALUE ? least : least + 1), name + ": " + told + " moves from (" + x + "," + y
                                + ") v(" + vx + "," + vy + ") owing " + owed + ", but the best move leaves " + least);
                        if (told != Integer.MAX_VALUE)
                            live++;
                    }
        check(live > 1_000, name + ": only " + live + " live states asked");
    }

    private static void testMaps(final String name, final String... expected) throws Exception {
        final RaceGame g = course(name);
        final Reachability r = g.reach;
        r.computeDistMap();
        r.computeReachability();
        final int gates = g.lapGates == null ? 0 : 3, laps = 3;
        g.totalLaps = laps;
        if (gates > 0) r.computeGateMaps(g.lapGates);
        final OptimalPotential race = gates > 0 ? g.optimalPotential() : null;
        final long[] h = new long[gates > 0 ? 11 : 4];
        for (int x = 0; x <= g.gameCols; x++)
            for (int y = 0; y <= g.gameRows; y++)
                for (int vx = -RoadMoves.VMAX; vx <= RoadMoves.VMAX; vx++)
                    for (int vy = -RoadMoves.VMAX; vy <= RoadMoves.VMAX; vy++) {
                        final boolean alive = r.isAlive(x, y, vx, vy);
                        final int state = r.aliveIdx(x, y, vx, vy);
                        h[0] = mix(h[0], r.turnsToFinish(x, y, vx, vy));
                        h[1] = mix(h[1], alive ? 1 : 0);
                        h[2] = mix(h[2], alive ? r.minShed2[state] : 0);
                        h[3] = mix(h[3], alive && RoadMoves.has(r.roomy0, state) ? 1 : 0);
                        for (int gate = 0; gate < gates; gate++) {
                            h[4 + gate] = mix(h[4 + gate], r.turnsToGate(gate, x, y, vx, vy));
                            h[7 + gate] = mix(h[7 + gate], r.isRobust(gate, x, y, vx, vy) ? 1 : 0);
                        }
                        for (int events = 1; race != null && events <= 3 * laps; events++)
                            h[10] = mix(h[10], race.movesToFinish(events, x, y, vx, vy));
                    }
        check(expected.length == h.length, name + ": hashes missing");
        for (int i = 0; i < h.length; i++)
            check(Long.toHexString(h[i]).equals(expected[i]), name + ": map " + i + " is not the one of round 358: " + Long.toHexString(h[i]));
    }

    private static long mix(long h, final long v) {
        h = (h ^ v) * 0x9E3779B97F4A7C15L;
        return h ^ h >>> 29;
    }

    private static RaceGame course(final String name) throws Exception {
        final Properties p = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("tracks/" + name + ".track"))) { p.load(in); }
        p.setProperty("lastTrackLeft", p.getProperty("trackLeft"));
        p.setProperty("lastTrackRight", p.getProperty("trackRight"));
        final TrackIO.TrackData data = TrackIO.loadLastTrackData(p);
        check(data != null, "invalid fixture: " + name);
        return built(p, data.gameX(), data.gameY(), data.left(), data.right());
    }

    private static RaceGame built(final Properties p, final int cols, final int rows, final List<int[]> left, final List<int[]> right)
            throws Exception {
        final RaceGame g = new RaceGame(p);
        g.totalLaps = 1;
        g.gameCols = cols;
        g.gameRows = rows;
        g.track = new Track();
        for (final int[] xy : left) g.track.addLeft(xy[0], xy[1]);
        for (final int[] xy : right) g.track.addRight(xy[0], xy[1]);
        final var ui = RaceGame.class.getDeclaredField("rui");
        ui.setAccessible(true);
        ui.set(g, new RaceUI(rows, cols));
        g.players = new Player[0];
        final Method build = RaceGame.class.getDeclaredMethod("buildTrackGeometry");
        build.setAccessible(true);
        build.invoke(g);
        g.reach.ensureReachabilityReady();
        return g;
    }

    private static RaceGame drawn(final int cols, final int rows, final String left, final String right) throws Exception {
        final Properties p = new Properties();
        p.setProperty("lapClosable", "false");
        return built(p, cols, rows, TrackIO.parsePointList(left), TrackIO.parsePointList(right));
    }

    /** A loop round a centre or a road from left to right, corners and widths by the seed. */
    private static RaceGame madeUp(final int seed) throws Exception {
        final Random random = new Random(seed);
        final List<int[]> left = new java.util.ArrayList<>(), right = new java.util.ArrayList<>();
        final int cols = 34 + random.nextInt(14), rows = 30 + random.nextInt(10);
        if (seed % 2 == 0) {
            final int corners = 9 + random.nextInt(8);
            final double start = random.nextDouble() * 2 * Math.PI, turn = random.nextBoolean() ? 1 : -1;
            for (int i = 0; i < corners; i++) {
                final double angle = start + turn * 2 * Math.PI * (i + (i == 0 || i == corners - 1 ? 0 : 0.3 * random.nextDouble())) / (corners - 0.4);
                final double inner = 5 + 4 * random.nextDouble(), outer = Math.min(inner + 3 + 4 * random.nextDouble(), rows / 2.0 - 1);
                for (final boolean isLeft : new boolean[]{true, false}) {
                    final double radius = isLeft == turn > 0 ? inner : outer;
                    final int[] corner = {(int) Math.round(cols / 2.0 + radius * Math.cos(angle)), (int) Math.round(rows / 2.0 + radius * Math.sin(angle))};
                    final List<int[]> border = isLeft ? left : right;
                    if (border.isEmpty() || !java.util.Arrays.equals(border.get(border.size() - 1), corner)) border.add(corner);
                }
            }
        } else
            for (int x = 3; x <= cols - 3; x += 2 + random.nextInt(6)) {
                final int top = 4 + random.nextInt(rows - 14);
                left.add(new int[]{x, top});
                right.add(new int[]{x, top + 3 + random.nextInt(6)});
            }
        final Properties p = new Properties();
        p.setProperty("lapClosable", "false");
        return built(p, cols, rows, left, right);
    }
}
