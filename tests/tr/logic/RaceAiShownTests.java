package tr.logic;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Round 363: what a rival has shown, read from races that are really driven: the cars make given moves, nearly always on the small loop. The page's
 *  engine holds the same races and numbers in blood/shown_tests.blood. */
final class RaceAiShownTests {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int NONE = RaceGame.AI_MAX_SPEED;

    private RaceAiShownTests() {}

    public static void main(final String[] args) throws Exception {
        testWhatIsShown();
        testDecisions();
        testForgetting();
        testMemory();
        testBeyondTheLimit();
        testAgainstPlainSearch();
        System.out.println("RaceAiShownTests OK");
    }

    /** A car that gives a move away and is no faster in the next two has shown its top speed. */
    private static void testWhatIsShown() throws Exception {
        // Never faster than 3; the other car waits on the grid, or drives too and is behind when the first one gives its move away.
        final RaceGame g = shown("-----333333333", new Player[]{car(1, 22, 9), car(2, 24, 12)}, "66718518520211", "44444444444444");
        // For its own decision a car's top speed does not count. The other one has only stood.
        final int[] own = shownIn(1);
        check(own[0] == NONE && own[1] == 0, "the first car's own decision has the limits " + Arrays.toString(own));
        shown("-----3333333333333333333", new Player[]{car(1, 23, 9), car(2, 23, 7)}, "667185085220511033366777", "668655152220100636667888");
        // From its thirteenth move on it may drive 4: as soon as it does, it has shown nothing.
        shown("-----3333333333-------------------------", new Player[]{car(1, 22, 9), car(2, 24, 12)}, "6671851852021100636668878522122000366668", "4444444444444444444444444444444444444444");
        // It stands still for five rounds, then it drives.
        shown("--000-------", new Player[]{car(1, 22, 9), car(2, 24, 12)}, "444446678822", "444444444444");
        // So does one on the grid beside the road, which is road for it.
        shown("--000", new Player[]{car(1, 23, 5), car(2, 24, 12)}, "44444", "44444");
        // Never faster than 3 again, but behind a car that is as slow: that one may hold it up.
        shown("--------------------------", new Player[]{car(1, 22, 9), car(2, 24, 12)}, "44667185185211110333667478", "66718185221054003633777885");
        // So may one that stands twenty cells away in front, but not one at twenty-one, in columns as in rows.
        shown("-----", new Player[]{car(1, 14, 36), car(2, 34, 36)}, "44444", "44444");
        shown("--000", new Player[]{car(1, 14, 36), car(2, 35, 36)}, "44444", "44444");
        shown("--------------", new Player[]{car(1, 22, 9), car(2, 10, 35)}, "66718518520211", "44444444444444");
        shown("-----333333333", new Player[]{car(1, 22, 9), car(2, 10, 36)}, "66718518520211", "44444444444444");
        // One that has crashed holds nobody up from that round on: the third car does so in its third move, over the wall and onto the road in
        // front of the second.
        second("-----1", new Player[]{car(1, 24, 6), car(2, 22, 7), car(3, 24, 15)}, "444444", "644444", "666");
        // Nor does one that has finished: in a race over one lap the second car does so in its second move, just in front of the first.
        laps = 1;
        shown("----11", new Player[]{underWay(1, 34, 12, -1, 0), underWay(2, 29, 11, -2, 0), underWay(3, 40, 20, 0, 0)}, "444444", "33", "444444");
        laps = 3;
        // The race as it was when the car made its move: the first one had made its own by then. It was level, and that holds nobody up.
        second("---111", new Player[]{car(1, 24, 7), car(2, 22, 8)}, "745770", "644444");
        // The first one stands on the second one's only landing that is both slow and among the fastest.
        second("---111111", new Player[]{car(1, 23, 9), car(2, 24, 7)}, "430778667", "617444444");
        // Scattered cars start at speed, and may owe less: its speed and its gate at the start count.
        shown("--3333333", new Player[]{underWay(1, 6, 23, 3, 0), car(2, 24, 12)}, "021387663", "444444444");
        shown("--333", new Player[]{underWay(1, 6, 23, 3, 0), car(2, 24, 12)}, "04444", "44444");
        // On a course without laps too: never faster than 2, or standing.
        course = "road";
        laps = 1;
        shown("----222", new Player[]{car(1, 4, 5), car(2, 4, 9)}, "5544444", "4444444");
        shown("--000", new Player[]{car(1, 4, 5), car(2, 4, 9)}, "44444", "44444");
        course = "loop";
        laps = 3;
        // The gates that it has passed since count as well.
        shown("-----------3", new Player[]{car(1, 22, 15), car(2, 23, 15)}, "664485522026", "44444444444");
        // Each of several slower cars has its own top speed.
        drive(null, 0, new Player[]{car(1, 24, 10), car(2, 23, 14), car(3, 24, 15)}, "444", "444", "444");
        check(Arrays.equals(shownIn(1), new int[]{NONE, 0, 0}), "two cars that stand have shown " + Arrays.toString(shownIn(1)));
        // As fast as the road allows.
        shown("----------------------------------------", new Player[]{car(1, 22, 9), car(2, 24, 12)}, "6678822201120063666887852212200036666888", "4444444444444444444444444444444444444444");
    }

    private static RaceGame shown(final String expected, final Player[] cars, final String... moves) throws Exception {
        final StringBuilder found = new StringBuilder();
        final RaceGame g = drive(found, 0, cars, moves);
        check(expected.contentEquals(found), "the first car has shown " + found + ", expected " + expected);
        return g;
    }

    private static void second(final String expected, final Player[] cars, final String... moves) throws Exception {
        final StringBuilder found = new StringBuilder();
        drive(found, 1, cars, moves);
        check(expected.contentEquals(found), "the second car has shown " + found + ", expected " + expected);
    }

    /** What a car plays that knows its rival's top speed, and what it would play without. */
    private static void testDecisions() throws Exception {
        decision(Direction.N, Direction.E, new Player[]{car(1, 23, 9), car(2, 23, 7)}, "6671850", "668655");
        decision(Direction.N, Direction.NE, new Player[]{car(1, 24, 6), car(2, 22, 14)}, "66775822", "66751852");
        decision(Direction.S, Direction.SE, new Player[]{car(1, 22, 15), car(2, 23, 16)}, "667555221314103363778", "63685552221030336377");
        // When the slower car decides in a forecast, it knows that it may drive faster: held to its limit there too, this would be E.
        decision(Direction.E, Direction.SE, new Player[]{car(1, 22, 13), car(2, 24, 13)}, "667182", "66772");
    }

    private static void decision(final Direction without, final Direction with, final Player[] cars, final String... moves) throws Exception {
        final RaceGame g = drive(null, 0, cars, moves);
        // The AI keeps nothing of the one for the other.
        for (int i = 0; i < 2; i++) {
            final Direction knows = ai.computeAiMove();
            check(knows == with, "the AI moves " + knows + " knowing its rival's top speed, expected " + with);
            final List<int[]> way = List.copyOf(g.players[1 - g.subgamestate].getHistory());
            g.players[1 - g.subgamestate].getHistory().clear();
            final Direction blind = ai.computeAiMove();
            g.players[1 - g.subgamestate].getHistory().addAll(way);
            check(blind == without, "the AI moves " + blind + " knowing nothing, expected " + without);
        }
    }

    /** A query's board has no past, and nothing that was known before stays for it. */
    private static void testForgetting() throws Exception {
        drive(null, 0, new Player[]{car(1, 23, 9), car(2, 23, 7)}, "6671850", "668655");
        ai.computeAiMove();
        check(Arrays.equals((int[]) get(ai, "limits"), new int[]{3, NONE}), "the first car's top speed is 3, and the mover has none");
        ai.querySimOutcome(1, 4, false, false, true, 0, null);
        check(get(ai, "limits") == null, "a query knows of no limits");
    }

    /** The memory of moves by the full policy holds for the limits it was filled under: the second car would play N here from an older one. */
    private static void testMemory() throws Exception {
        along = true;
        final RaceGame g = drive(null, 0, new Player[]{car(1, 22, 17), car(2, 24, 7)}, "637855221321033", "66775552211010");
        along = false;
        final Direction remembers = ai.computeAiMove(), fresh = new RaceAi(g).computeAiMove();
        check(g.subgamestate == 1 && remembers == Direction.NW && fresh == Direction.NW, "after a race the AI moves " + remembers + ", a fresh one " + fresh + ", expected NW");
    }

    /** A rival that has shown nothing is held to nothing, not even to the AI's own speed limit: in the forecasts here some of the eight cars
     *  find no landing to drive on from and take the first legal one, which is faster than that. Held back they would make the AI play W. */
    private static void testBeyondTheLimit() throws Exception {
        final RaceGame g = RaceAiClosingTests.course("monaco");
        g.players = new Player[8];
        for (int i = 0; i < 8; i++) g.players[i] = car(i + 1, 0, 0);
        final String answer = MoveQueries.answer(g, "v2,5,100,1;79,106,12,-4,0,0,0;76,106,12,-2,0,0,0;82,107,9,-5,0,0,0;76,108,12,-5,0,0,0;82,106,11,-2,0,0,0;"
                + "73,108,10,-3,0,0,0;81,107,9,-3,0,0,0;74,109,11,-2,0,0,0");
        check(answer.startsWith("v2;0,0;"), "among eight cars that have shown nothing the AI answers " + answer);
    }

    /** In a forecast a rival that would drive faster than it has shown takes, of the free landings within that speed that lead home, the
     *  first of the fastest; where there is none its move stays. */
    private static void testAgainstPlainSearch() throws Exception {
        final RaceGame g = drive(null, 0, new Player[]{car(1, 22, 9), car(2, 24, 12)}, "6", "");
        ai.computeAiMove(); // it makes the helpers and takes the map
        g.aiGridLegal = false;
        final Method asShown = RaceAi.class.getDeclaredMethod("asShown", int.class, int[].class, int[].class, int[].class, int[].class, boolean[].class, int[].class, RaceGame.MoveResult.class);
        asShown.setAccessible(true);
        final int[] gates = (int[]) get(ai, "frameGate"), owes = (int[]) get(ai, "frameRemaining");
        final OptimalPotential map = g.optimalPotential();
        final Random random = new Random(20261229);
        int other = 0, stays = 0, asked = 0;
        while (asked < 2000) {
            final int x = random.nextInt(g.gameCols), y = random.nextInt(g.gameRows), vx = random.nextInt(17) - 8, vy = random.nextInt(17) - 8, lap = random.nextInt(2), gate = random.nextInt(3);
            final int owed = OptimalPotential.remainingEvents(gate, lap, 3);
            if (!g.reach.isAlive(x, y, vx, vy) || map.movesToFinish(owed, x, y, vx, vy) == Integer.MAX_VALUE) continue;
            final Direction stands = DIRECTIONS[random.nextInt(9)], d = DIRECTIONS[random.nextInt(9)];
            if (d == stands || !g.aiMoveLegal(x, y, x + vx + d.dx, y + vy + d.dy) || RaceGame.aiVelocityOutOfRange(vx + d.dx, vy + d.dy)) continue;
            asked++;
            final int limit = Math.max(Math.max(Math.abs(vx), Math.abs(vy)), random.nextInt(8));
            set(ai, "limits", new int[]{limit, NONE});
            gates[0] = gate;
            owes[0] = owed;
            final int[] px = {x, x + vx + stands.dx}, py = {y, y + vy + stands.dy}, ax = {vx, 0}, ay = {vy, 0}, move = {x + vx + d.dx, y + vy + d.dy, vx + d.dx, vy + d.dy};
            final boolean changed = (Boolean) asShown.invoke(ai, 0, px, py, ax, ay, new boolean[]{true, true}, move,
                    g.evaluateMove(lap, gate, x, y, x + vx + d.dx, y + vy + d.dy, false));
            Direction best = d;
            if (Math.max(Math.abs(vx + d.dx), Math.abs(vy + d.dy)) > limit) {
                int least = Integer.MAX_VALUE;
                for (final Direction e : DIRECTIONS) {
                    final int nvx = vx + e.dx, nvy = vy + e.dy;
                    if (e == stands || Math.max(Math.abs(nvx), Math.abs(nvy)) > limit || !g.aiMoveLegal(x, y, x + nvx, y + nvy)) continue;
                    final int turns = map.movesToFinish(owed - g.gateEventsOnMove(gate, x, y, x + nvx, y + nvy), x + nvx, y + nvy, nvx, nvy);
                    if (turns < least) {
                        least = turns;
                        best = e;
                    }
                }
                if (best == d) stays++;
                else other++;
            }
            final int[] expected = {x + vx + best.dx, y + vy + best.dy, vx + best.dx, vy + best.dy};
            check(Arrays.equals(move, expected) && changed == (best != d), "from " + x + "," + y + " at " + vx + "," + vy + " limit " + limit + " " + d + ": " + Arrays.toString(move) + ", expected " + Arrays.toString(expected));
        }
        // A move from the line in its last lap, and never faster than 3: NW finishes at speed 4, and that it plays.
        set(ai, "limits", new int[]{3, NONE});
        gates[0] = 0;
        owes[0] = 1;
        final int[] finish = {22, 11, -4, 0};
        final RaceGame.MoveResult home = g.evaluateMove(2, 0, 26, 11, 22, 11, false);
        check(home.finishes() && !(Boolean) asShown.invoke(ai, 0, new int[]{26, 40}, new int[]{11, 25}, new int[]{-3, 0}, new int[]{1, 0}, new boolean[]{true, true}, finish, home)
                && Arrays.equals(finish, new int[]{22, 11, -4, 0}), "a finish above the shown speed is played: " + Arrays.toString(finish));
        check(other > 100 && stays > 0, "boards on which the move changes " + other + ", on which it stays for want of another " + stays);
        System.out.println("Shown top speeds: " + asked + " boards, another landing on " + other + ", none within the limit on " + stays);
    }

    // ---------------------------------------------------------------------------------------------------------------- the races

    private static final Map<String, RaceGame> GAMES = new HashMap<>();
    private static String course = "loop";
    private static int laps = 3;
    /** The AI of the running race, and whether it takes every decision of the later cars too and keeps what it keeps. */
    private static RaceAi ai;
    private static boolean along;

    private static RaceGame game() throws Exception {
        if (!GAMES.containsKey(course)) GAMES.put(course, RaceAiClosingTests.course(course));
        final RaceGame game = GAMES.get(course);
        game.totalLaps = laps;
        game.setAutoMode(true); // no dialogs
        game.setAutoRaceEndHook(() -> {}); // it holds for one race: without it the end of a race ends the process, and with it the test
        return game;
    }

    private static Player car(final int number, final int x, final int y) {
        final Player p = new Player("P" + number, number, java.awt.Color.BLUE, Player.Kind.AI1);
        p.setPosition(new int[]{x, y});
        p.setVelocity(new int[]{0, 0});
        p.begin();
        return p;
    }

    /** A car that starts at a speed along the board, with this gate next. */
    private static Player underWay(final int number, final int x, final int y, final int vx, final int gate) {
        final Player p = car(number, x, y);
        p.getHistory().clear();
        p.setVelocity(new int[]{vx, 0});
        p.setNextGate(gate);
        p.begin();
        return p;
    }

    /** A race of these cars after these moves, each a digit in Direction's order. told: what car `who` has shown the next one after every one
     *  of its own: its top speed, or - . */
    private static RaceGame drive(final StringBuilder told, final int who, final Player[] cars, final String... moves) throws Exception {
        final RaceGame g = game();
        final Method commit = RaceGame.class.getDeclaredMethod("commitMove", int[].class, int[].class, int[].class);
        commit.setAccessible(true);
        g.players = cars;
        set(g, "gamestate", GameState.PLAY);
        set(g, "finishedFirst", 0);
        set(g, "finishedLast", 0);
        g.subgamestate = 0;
        g.setQueryTurnCounter(0);
        ai = new RaceAi(g);
        while (cars[g.subgamestate].getHistory().size() <= moves[g.subgamestate].length()) {
            final int i = g.subgamestate;
            if (i > 0 && along) ai.computeAiMove();
            final Player p = cars[i];
            final Direction d = DIRECTIONS[moves[i].charAt(p.getHistory().size() - 1) - '0'];
            final int[] v = {p.getVelocity()[0] + d.dx, p.getVelocity()[1] + d.dy};
            commit.invoke(g, p.getPosition(), v, new int[]{p.getPosition()[0] + v[0], p.getPosition()[1] + v[1]});
            if (i != who || told == null) continue;
            final int top = shownIn(cars[g.subgamestate].getNumber())[who];
            told.append(top == NONE ? "-" : String.valueOf(top));
        }
        return g;
    }

    /** The limits for a decision of this car, as the AI works them out. */
    private static int[] shownIn(final int mover) throws Exception {
        final Method limits = RaceAi.class.getDeclaredMethod("shownLimits", int.class);
        limits.setAccessible(true);
        return (int[]) limits.invoke(ai, mover);
    }

    private static Object get(final Object o, final String name) throws Exception {
        final Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    private static void set(final Object o, final String name, final Object value) throws Exception {
        final Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, value);
    }

    private static void check(final boolean ok, final String what) {
        if (!ok) throw new AssertionError(what);
    }
}
