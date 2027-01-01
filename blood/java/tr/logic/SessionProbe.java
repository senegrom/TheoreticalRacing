package tr.logic;

import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import tr.browser.Json;
import tr.browser.Preparation;

/**
 * Random sessions on BrowserBridge, every call and every answer written down; blood/played.blood and web/tests/sessions.test.mjs play them again.
 * args: <out folder> <kind>_<seed> ...     kinds: ai person mixed drawn sketch strange tight fast limit odd slow     (blood/java/record.py)
 * A file has "> [method, argument, ...]" for a call, "< answer" or "! refusal" after it, "= ready" where the maps are finished, "= turns N" where the count of moves is set,
 * and "= facts {...}": one number for each kind of answer the engine gives about the course (blood/facts.blood).
 * With "catalogue" alone it prints the courses as the desktop reads them.
 */
public final class SessionProbe {
    private static final int MOST_CALLS = 2500;
    private static final Direction[] D = Direction.values();
    private static final String[] NAMES = {"Ann", "Bo Li", "Zo\u00eb", "\u00c5sa=1", "#4", "!x", "C:\\D", "\"Q\"", " lead", "trail ", "tab\there", "\u6f22\u5b57", "\ud83c\udfce\ufe0f Max", "a:b", "O'Neil", "<b>", "%d", "$x ${y}", "x\\", "\u00fcber lang und noch l\u00e4nger 1234567"};
    private final Random r;
    private final PrintStream out;
    private final BrowserBridge b = new BrowserBridge();
    private final String kind;
    private RaceGame g;
    private int calls, undos;
    private final List<String> refusals = new ArrayList<>();
    /** Each driver's way of driving: 0 well, 1 without a speed limit, 2 as fast as it can still brake, 3 anyhow, 4 into the wall, 5 well, but no faster than `top` before turn `until`. */
    private int[] way;
    private int top, until;
    private double takesBack;

    private SessionProbe(final String kind, final long seed, final PrintStream out) { this.kind = kind; r = new Random(seed * 1_000_003 + kind.hashCode()); this.out = out; }

    public static void main(final String[] a) throws Exception {
        if (a[0].equals("catalogue")) { System.out.println(BrowserBridge.catalogue()); return; }
        final List<String> courses = TrackIO.listTracks();
        for (final String name : Arrays.asList(a).subList(1, a.length)) {
            final String kind = name.split("_")[0];
            final long seed = Long.parseLong(name.split("_")[1]), t = System.nanoTime();
            final String told;
            try (PrintStream out = new PrintStream(new java.io.BufferedOutputStream(Files.newOutputStream(Path.of(a[0], name + ".txt")), 1 << 16), false, StandardCharsets.UTF_8)) { told = new SessionProbe(kind, seed, out).play(courses); }
            System.out.printf("%s %s %.1f s%n", name, told, (System.nanoTime() - t) / 1e9);
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the calls

    private static Object get(final Object of, final Class<?> type, final String name) throws Exception { final Field f = type.getDeclaredField(name); f.setAccessible(true); return f.get(of); }
    private GameState phase() throws Exception { return (GameState) get(g, RaceGame.class, "gamestate"); }
    private boolean stuck() throws Exception { return get(g, RaceGame.class, "placementFailure") != null; }
    private boolean chance(final double p) { return r.nextDouble() < p; }
    private int pick(final int from, final int to) { return from + r.nextInt(to - from + 1); }

    private void call(final String method, final Object... args) throws Exception {
        calls++;
        final List<Object> request = new ArrayList<>(); request.add(method); request.addAll(Arrays.asList(args));
        out.println("> " + Json.encode(request));
        try {
            out.println("< " + switch (method) {
                case "create" -> b.create(args[0] instanceof Map<?, ?> m ? (String) m.get("id") : "", (String) args[1], (String) args[2]);
                case "tick" -> b.tick();
                case "ok" -> b.ok();
                case "undo" -> b.undo();
                case "snapshot" -> b.snapshot();
                case "readiness" -> b.readiness();
                case "log" -> Json.encode(b.log());
                case "click" -> b.click((Integer) args[0], (Integer) args[1]);
                case "preview" -> b.preview((Integer) args[0]);
                case "move" -> b.move((Integer) args[0], (Boolean) args[1]);
                default -> throw new IllegalArgumentException("Invalid engine request");
            });
        } catch (final RuntimeException refused) {
            out.println("! " + Json.encode(String.valueOf(refused.getMessage())));
            refusals.add(String.valueOf(refused.getMessage()));
        }
        if (g == null) g = (RaceGame) get(b, BrowserBridge.class, "game");
    }

    private void ready() { Preparation.release(); b.awaitReady(); out.println("= ready"); }

    /** A course as tracks.json has it. */
    private static Map<String, Object> entry(final String id) {
        final Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        final TrackIO.TrackData t = TrackIO.loadTrackData(id);
        if (t != null) { m.put("name", t.name()); m.put("cols", t.gameX()); m.put("rows", t.gameY()); m.put("left", t.left()); m.put("right", t.right()); m.put("lapClosable", TrackIO.trackDeclaresClosable(id)); }
        return m;
    }

    /** web/app.js writes values so. */
    private static String property(final String value) { return value.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t").replace(" ", "\\ "); }

    // -------------------------------------------------------------------------------------------------------------- the session

    private String play(final List<String> courses) throws Exception {
        final boolean drawn = kind.equals("drawn") || kind.equals("sketch") || kind.equals("strange") || kind.equals("tight") || kind.equals("odd") && chance(.3) || kind.equals("fast") && chance(.6);
        // One slower person among AI cars, which learn its top speed.
        final boolean slow = kind.equals("slow");
        final int most = slow ? pick(2, 3) : kind.equals("ai") || kind.equals("tight") ? pick(1, 9) : chance(.3) ? pick(5, 9) : pick(1, 4), cars = most, slower = !slow ? 0 : chance(.8) ? 1 : pick(1, cars);
        final double persons = kind.equals("ai") ? 0 : kind.equals("person") ? 1 : kind.equals("drawn") || kind.equals("sketch") ? new double[]{0, .5, 1}[r.nextInt(3)] : .5;
        final int laps = kind.equals("limit") || slow ? pick(1, 3) : chance(.5) ? 1 : pick(1, 3);
        final StringBuilder config = new StringBuilder();
        config.append("aiStartPlacement=").append(chance(.65) ? "informed" : "legacy").append("\nnPlayers=").append(cars).append("\nlaps=").append(laps);
        cols = pick(20, 110); rows = pick(20, 80);
        if (drawn && chance(.2) || kind.equals("fast")) { cols = pick(110, 500); rows = pick(20, 200); }
        if (kind.equals("tight")) { cols = pick(12, 34); rows = pick(12, 30); }
        config.append("\ngameX=").append(cols).append("\ngameY=").append(rows);
        for (int i = 1; i <= cars; i++) {
            final String name = chance(.5) ? NAMES[r.nextInt(NAMES.length)] : "Player " + i;
            config.append("\nplayer").append(i).append("Name=").append(property(name)).append("\nplayer").append(i).append("Kind=").append((slow ? i == slower : chance(persons)) ? "HUMAN" : chance(.5) ? "AI1" : "AI2")
                    .append("\nplayer").append(i).append("Color=").append(property(r.nextInt(256) + " " + r.nextInt(256) + " " + r.nextInt(256)));
        }
        String text = config.toString();
        if (kind.equals("odd")) text = odd(text);
        way = new int[9];
        for (int i = 0; i < 9; i++) way[i] = kind.equals("person") ? new int[]{0, 0, 1, 2, 3, 4}[r.nextInt(6)] : kind.equals("fast") ? pick(1, 2) : new int[]{0, 0, 0, 1, 1, 2, 3, 4}[r.nextInt(8)];
        if (slow) { way[slower - 1] = 5; top = pick(5, 10); until = chance(.8) ? Integer.MAX_VALUE : pick(40, 300); }
        takesBack = chance(.5) ? 0 : chance(.8) ? .04 : .25;
        String seed = chance(.3) ? "" : chance(.8) ? String.valueOf(pick(0, 99)) : String.valueOf(r.nextLong());
        if (kind.equals("odd") && chance(.1)) seed = new String[]{"abc", " 5", "+5", "99999999999999999999", "  ", "-"}[r.nextInt(6)];
        final String id = drawn ? "" : kind.equals("odd") && chance(.1) ? "nosuch" : courses.get(r.nextInt(courses.size()));
        Preparation.hold();
        if (kind.equals("odd") && chance(.2)) call("snapshot");
        if (g == null) call("create", drawn ? "" : entry(id), text, seed);
        if (g == null || refusals.stream().anyMatch(s -> s.startsWith("For input"))) { Preparation.release(); return "refused " + refusals; }
        // The desktop scrolls to the start line by an errand of its own, which would take a tick.
        if (phase() == GameState.PLACEPLAYERS) ((java.util.ArrayDeque<?>) get(null, tr.browser.SwingUtilities.class, "QUEUE")).pollLast();
        if (drawn) draw();
        if (g.trackA != null) {
            for (int i = pick(0, 6) - 3; i > 0; i--) placeOne();
            ready();
            out.println("= facts " + facts());
            if (place()) race();
        }
        for (int i = pick(0, 4); i > 0; i--) noise();
        call("log");
        call("snapshot");
        int human = 0; for (final Player p : g.players) if (!p.isAi()) human++;
        return (drawn ? "drawing " + (g.trackA == null ? "unfinished" : g.lapGates == null ? "road" : "loop") : id) + " cars " + cars + " persons " + human + " laps " + g.totalLaps + " calls " + calls + " undos " + undos + " turns " + g.turnCount() + " " + phase() + (stuck() ? " stuck" : "") + " refusals " + refusals.size();
    }

    // -------------------------------------------------------------------------------------------------- facts about the course

    private static long mix(final long h, final long v) { final long m = (h ^ v) * 0x9E3779B97F4A7C15L; return m ^ m >>> 29; }

    /** The same walk over places, velocities and random moves as blood/facts.blood, in the same order. */
    private String facts() {
        final Reachability m = g.reach; final OptimalPotential pot = g.optimalPotential(); final Corridor road = g.corridor(); final int laps = g.totalLaps, stages = pot == null ? 0 : 3 * laps, h = g.gameRows + 1;
        long ground = 0, steps = 0, legal = 0, ends = 0, pocket = 0, turns = 0, sets = 0, gates = 0, robust = 0, home = 0, ahead = 0, judged = 0;
        final List<int[]> cells = new ArrayList<>();
        for (int x = 0; x <= g.gameCols; x++) for (int y = 0; y <= g.gameRows; y++) {
            final boolean place = m.road.placeOf[x * h + y] != 0;
            ground = mix(ground, road.corridor(x, y) * 4L + (road.onGrid(x, y) ? 2 : 0) + (place ? 1 : 0)); steps = mix(steps, m.distAt(x, y));
            if (!place) continue;
            cells.add(new int[]{x, y});
            for (int vx = -12; vx <= 12; vx++) {
                long l = 0, e = 0, p = 0;
                for (int vy = -12; vy <= 12; vy++) {
                    final boolean ok = g.isMoveLegalGeometry(x, y, x + vx, y + vy);
                    l = l << 1 | (ok ? 1 : 0); e = e << 1 | (g.crossesFinish(x, y, x + vx, y + vy) && g.finishRunUpLegal(x, y, x + vx, y + vy) ? 1 : 0); p = p << 1 | (ok && g.touchesPocket(x, y, x + vx, y + vy, false) ? 1 : 0);
                    turns = mix(turns, m.turnsToFinish(x, y, vx, vy));
                    final boolean alive = m.isAlive(x, y, vx, vy);
                    sets = mix(sets, (alive ? 1 : 0) + (alive && m.shedableLanding(x, y, vx, vy) ? 2 : 0) + (RoadMoves.has(m.roomy0, m.aliveIdx(x, y, vx, vy)) ? 4 : 0));
                    if (g.lapGates != null) for (int k = 0; k < 3; k++) { gates = mix(gates, m.turnsToGate(k, x, y, vx, vy)); robust = mix(robust, m.isRobust(k, x, y, vx, vy) ? 1 : 0); }
                    for (int k = 1; k <= stages; k++) home = mix(home, pot.movesToFinish(k, x, y, vx, vy));
                }
                legal = mix(legal, l); ends = mix(ends, e); pocket = mix(pocket, p);
            }
        }
        final RoadMap way = RoadMap.of(g, m.distToFinish);
        long s = 42;
        for (int i = 0; i < 20_000; i++) {
            final int[] n = new int[8];
            for (int k = 0; k < 8; k++) { s = s * 6364136223846793005L + 1442695040888963407L; n[k] = (int) (s >>> 33); }
            final int[] a = cells.get(n[0] % cells.size()), b = cells.get(n[1] % cells.size());
            ahead = mix(ahead, way == null ? 0 : way.ahead(a[0], a[1], b[0], b[1]));
            final int top = i % 5 == 0 ? 40 : 12, nx = a[0] + n[2] % (2 * top + 1) - top, ny = a[1] + n[3] % (2 * top + 1) - top;
            final RaceGame.MoveResult r = g.evaluateMove(n[4] % laps, g.lapGates == null ? 1 : n[5] % 3, n[6] % 2 == 0, a[0], a[1], nx, ny, n[7] % 8 == 0);
            judged = mix(judged, (r.legal() ? 1 : 0) + (r.finishes() ? 2 : 0) + (r.lapCross() ? 4 : 0) + (r.passCp1() ? 8 : 0) + (r.passCp2() ? 16 : 0) + 32L * r.gateAfter());
        }
        final Map<String, Object> f = new LinkedHashMap<>(); final long[] all = {ground, steps, legal, ends, pocket, turns, sets, gates, robust, home, ahead, judged}; final String[] names = {"ground", "steps", "legal", "ends", "pocket", "turns", "sets", "gates", "robust", "home", "ahead", "judged"};
        for (int i = 0; i < all.length; i++) f.put(names[i], Long.toUnsignedString(all[i]));
        return Json.encode(f);
    }

    /** Settings the page would not write. */
    private String odd(final String text) {
        final List<String> lines = new ArrayList<>(Arrays.asList(text.split("\n")));
        for (int i = pick(1, 4); i > 0; i--) {
            final int at = r.nextInt(lines.size());
            switch (r.nextInt(7)) {
                case 0 -> lines.remove(at);
                case 1 -> lines.add(at, "# a word");
                case 2 -> lines.set(at, "  " + lines.get(at).replaceFirst("=", " : "));
                case 3 -> lines.add(new String[]{"laps=0", "laps=100", "laps=+2", "laps= 2", "laps=2 ", "laps=x", "nPlayers=12", "nPlayers=0", "nPlayers="}[r.nextInt(9)]);
                case 4 -> lines.add(new String[]{"aiStartPlacement=LEGACY", "aiStartPlacement=\\ informed\\ ", "aiStartPlacement=best"}[r.nextInt(3)]);
                case 5 -> lines.add("player" + pick(1, 9) + new String[]{"Kind=ai1", "Kind=\\ AI2 ", "Kind=robot", "Color=1 2", "Color=1 2 256", "Color=9  8\t7 6", "Color=", "Name=", "Name=a\\\n   b", "Name=\\u00e9\\uD83D\\uDE00"}[r.nextInt(10)]);
                default -> { lines.add("gameX=" + pick(-3, 600)); cols = -1; }
            }
            if (lines.isEmpty()) lines.add("laps=1");
        }
        return String.join(chance(.8) ? "\n" : "\r\n", lines);
    }

    /** A call that fits nowhere, or one that changes nothing. */
    private void noise() throws Exception {
        switch (r.nextInt(11)) {
            case 0 -> call("snapshot");
            case 1 -> call("readiness");
            case 2 -> call("preview", pick(-1, 9));
            case 3 -> call("click", pick(-1, g.gameCols + 1), pick(-1, g.gameRows + 1));
            case 4 -> call("ok");
            case 5 -> { if (g.players == null || phase() != GameState.PLACEPLAYERS || g.subgamestate < g.players.length || chance(.2)) call("undo"); }
            case 6 -> { if (phase() != GameState.PLAY || !g.players[g.subgamestate].isAi()) call("tick"); }
            case 7 -> call("log");
            case 8 -> { if (chance(.1)) call("create", "", "", ""); }
            case 9 -> { if (chance(.2)) call("fly", 1); }
            default -> { if (phase() != GameState.PLAY || g.players[g.subgamestate].isAi()) call("move", r.nextInt(9), chance(.5)); }
        }
    }

    // --------------------------------------------------------------------------------------------------------------- placements

    private List<int[]> cells() {
        final List<int[]> cells = new ArrayList<>();
        final var box = g.startZoneA.getBounds2D();
        for (int x = Math.max(0, (int) box.getMinX() - 1); x <= Math.min(g.gameCols, box.getMaxX() + 1); x++) for (int y = Math.max(0, (int) box.getMinY() - 1); y <= Math.min(g.gameRows, box.getMaxY() + 1); y++)
            if (g.startZoneA.contains(x, y) && !g.isCrashingPlayer(x, y, -1)) cells.add(new int[]{x, y});
        return cells;
    }

    /** One call while the cars take their places. */
    private void placeOne() throws Exception {
        final double p = r.nextDouble();
        if (p < .05) { noise(); return; }
        if (p < .09 + takesBack) { call("undo"); undos++; return; }
        if (g.subgamestate >= g.players.length) { if (chance(.1)) call("click", pick(0, g.gameCols), pick(0, g.gameRows)); else call(chance(.3) ? "undo" : "ok"); return; }
        if (g.players[g.subgamestate].isAi()) { call("tick"); return; }
        final List<int[]> free = cells();
        if (p < .15 || free.isEmpty()) { final int[] at = {pick(0, g.gameCols), pick(0, g.gameRows)}; call("click", at[0], at[1]); return; }
        if (p < .18) for (final Player q : g.players) if (q.getPosition()[0] >= 0) { call("click", q.getPosition()[0], q.getPosition()[1]); return; }
        final int[] at = free.get(chance(.2) ? 0 : r.nextInt(free.size()));
        call("click", at[0], at[1]);
    }

    private boolean place() throws Exception {
        for (int i = 0; i < 80 && phase() == GameState.PLACEPLAYERS; i++) {
            if (stuck() && Arrays.stream(g.players).allMatch(q -> q.isAi() || q.getPosition()[0] < 0)) return false;
            if (stuck()) { call("undo"); undos++; } else placeOne();
        }
        return phase() == GameState.PLAY;
    }

    // ---------------------------------------------------------------------------------------------------------------- the race

    private void race() throws Exception {
        final int limit = g.totalLaps * 750 * g.players.length, at = kind.equals("limit") && g.lapGates != null ? pick(0, 60) : -1;
        while (phase() == GameState.PLAY && calls < MOST_CALLS) {
            if (at >= 0 && g.turnCount() >= at && g.turnCount() < limit - 100 && chance(.3)) { final int turns = limit - pick(-1, 40); g.setQueryTurnCounter(turns); out.println("= turns " + turns); }
            final Player p = g.players[g.subgamestate];
            if (chance(.02)) { noise(); continue; }
            if (p.isAi()) { call("tick"); continue; }
            if (chance(takesBack)) { undos++; call("undo"); continue; }
            final int d = choose(p, way[g.subgamestate]);
            if (chance(.15)) call("preview", r.nextInt(9));
            if (chance(.4)) call("preview", d);
            final boolean legal = verdict(p, D[d]).legal();
            if (legal) call("move", d, chance(.1)); else { if (chance(.7)) call("move", d, false); if (chance(.5)) call("move", d, true); }
        }
    }

    private RaceGame.MoveResult verdict(final Player p, final Direction d) { final int[] at = p.getPosition(), v = p.getVelocity(); return g.evaluateMove(p, at, new int[]{at[0] + v[0] + d.dx, at[1] + v[1] + d.dy}); }

    private int choose(final Player p, final int way) {
        if (way == 5) { final int d = g.turnCount() < until ? choose(p, 0, top) : 9; return d < 9 ? d : choose(p, 0, 99); }
        return choose(p, way, 99);
    }

    private static boolean faster(final int now, final int was, final int top) { return Math.abs(now) > top && Math.abs(now) >= Math.abs(was); }

    /** `top`: moves that are faster are none, and where no other is left the answer is 9; 99 for none. */
    private int choose(final Player p, final int way, final int top) {
        final int[] at = p.getPosition(), v = p.getVelocity();
        if (way == 3 && chance(.4)) return r.nextInt(9);
        if (way == 4 && g.turnCount() > 8 * g.players.length && chance(.3)) for (int k = 0; k < 9; k++) { final int d = r.nextInt(9); if (!verdict(p, D[d]).legal()) return d; }
        long best = Long.MAX_VALUE; int found = top < 99 ? 9 : r.nextInt(9);
        for (int d = 0; d < 9; d++) {
            final int vx = v[0] + D[d].dx, vy = v[1] + D[d].dy;
            final RaceGame.MoveResult m = verdict(p, D[d]);
            if (m.finishes()) return d;
            if (faster(vx, v[0], top) || faster(vy, v[1], top)) continue;
            if (!m.legal() || way == 0 && RaceGame.aiVelocityOutOfRange(vx, vy)) continue;
            final long home = worth(m.lapAfter(), m.gateAfter(), at[0] + vx, at[1] + vy, vx, vy, 9);
            final long value = home == Long.MAX_VALUE ? (1L << 40) + r.nextInt(9) : way == 2 ? 100_000 - vx * vx - vy * vy : way == 3 ? r.nextInt(100) : home * 1000 - vx * vx - vy * vy;
            if (value < best) { best = value; found = d; }
        }
        return found;
    }

    /** What a state is worth to a driver whose speed nothing bounds: 1000 for every gate it owes and the moves to the next one; faster than the maps know it has to brake first. MAX where it cannot. */
    private long worth(final int lap, final int gate, final int x, final int y, final int vx, final int vy, final int deep) {
        final long owed = g.lapGates == null ? 0 : 1000L * OptimalPotential.remainingEvents(gate, lap, g.totalLaps);
        if (!RaceGame.aiVelocityOutOfRange(vx, vy)) { final int t = g.reach.turnsToGate(gate, x, y, vx, vy); return t == Integer.MAX_VALUE ? Long.MAX_VALUE : owed + t; }
        if (deep == 0) return Long.MAX_VALUE;
        long best = Long.MAX_VALUE;
        for (final Direction d : D) {
            final int nx = vx + d.dx, ny = vy + d.dy;
            if (Math.abs(vx) > 12 && Math.abs(nx) >= Math.abs(vx) || Math.abs(vy) > 12 && Math.abs(ny) >= Math.abs(vy)) continue;
            final RaceGame.MoveResult m = g.evaluateMove(lap, gate, false, x, y, x + nx, y + ny, false);
            if (m.finishes()) return 1;
            if (!m.legal()) continue;
            final long rest = worth(m.lapAfter(), m.gateAfter(), x + nx, y + ny, nx, ny, deep - 1);
            if (rest != Long.MAX_VALUE) best = Math.min(best, rest + 1);
        }
        return best;
    }

    // ----------------------------------------------------------------------------------------------------------------- drawing

    private int cols, rows;

    private int side() { return g.subgamestate; }

    private void draw() throws Exception {
        cols = g.gameCols; rows = g.gameRows;
        if (chance(.1)) noise();
        call("ok");
        int[][][] plan = null;
        for (int tries = 0; tries < 6 && phase() == GameState.DRAWTRACK; tries++) {
            // The left border cannot be drawn again once it is done: then its own right one is tried again, or another.
            if (side() == 0 || plan == null || chance(.2)) plan = kind.equals("sketch") && chance(.5) ? sketch() : kind.equals("strange") && chance(.7) ? strange() : chance(.7) ? loop() : road();
            while (side() == 0 && g.track != null && !g.track.getLeft().isEmpty() && calls < MOST_CALLS) call("undo");
            if (side() == 0) line(plan[0]);
            for (int i = 0; i < 3 && side() == 0; i++) { call("ok"); if (side() == 0 && chance(.5)) call("undo"); }
            if (side() != 1) continue;
            while (g.track != null && !g.track.getRight().isEmpty() && calls < MOST_CALLS) call("undo");
            line(plan[1]);
            for (int i = 0; i < 2 && phase() == GameState.DRAWTRACK; i++) { call("ok"); if (phase() == GameState.DRAWTRACK && chance(.4)) call("undo"); }
        }
    }

    /** Clicks the points of a border, with slips. */
    private void line(final int[][] points) throws Exception {
        for (final int[] p : points) {
            if (chance(.03)) { call("click", pick(0, cols), pick(0, rows)); if (chance(.8)) call("undo"); }
            if (chance(.02)) noise();
            if (chance(.01)) call("ok");
            call("click", p[0], p[1]);
            if (chance(.02)) call("click", p[0], p[1]);
            if (chance(.02)) { call("undo"); call("click", p[0], p[1]); }
        }
    }

    private int[] at(final double x, final double y) { return new int[]{(int) Math.max(0, Math.min(cols, Math.round(x))), (int) Math.max(0, Math.min(rows, Math.round(y)))}; }

    /** A closed course round the middle of the board: two borders of about the same form, the ends near each other. */
    private int[][][] loop() {
        final double rx = cols * (.3 + .18 * r.nextDouble()), ry = rows * (.3 + .18 * r.nextDouble()), wide = Math.min(pick(3, 14), Math.min(rx, ry) * .7), start = r.nextDouble() * 2 * Math.PI, turn = r.nextBoolean() ? 1 : -1;
        final double wave = r.nextDouble() * .25, shift = r.nextDouble() * 6; final int waves = pick(1, 4), n = chance(.12) ? pick(4, 8) : pick(8, 26), m = chance(.12) ? pick(4, 8) : pick(8, 26);
        final double gap = (chance(.85) ? .5 + 5 * r.nextDouble() : 14 * r.nextDouble()) / Math.min(rx, ry);
        final int[][] outer = new int[n][], inner = new int[m][];
        for (int i = 0; i < n; i++) { final double t = start + turn * (2 * Math.PI - gap) * i / (n - 1), f = 1 + wave * Math.sin(waves * t + shift) - wave; outer[i] = at(cols / 2.0 + rx * f * Math.cos(t), rows / 2.0 + ry * f * Math.sin(t)); }
        for (int i = 0; i < m; i++) { final double t = start + turn * (2 * Math.PI - gap) * i / (m - 1), f = 1 + wave * Math.sin(waves * t + shift) - wave; inner[i] = at(cols / 2.0 + (rx - wide) * f * Math.cos(t), rows / 2.0 + (ry - wide) * f * Math.sin(t)); }
        return r.nextBoolean() ? new int[][][]{outer, inner} : new int[][][]{inner, outer};
    }

    /** An open course from one side of the board to another. */
    private int[][][] road() {
        final int n = pick(2, 9); final double half = pick(2, kind.equals("tight") ? 5 : 14) / 2.0, bend = r.nextDouble() * rows * .35, waves = r.nextDouble() * 3, shift = r.nextDouble() * 6, tilt = (r.nextDouble() - .5) * .5 * rows; final boolean back = r.nextBoolean();
        final int[][] left = new int[n][], right = new int[n][];
        for (int i = 0; i < n; i++) {
            final double s = (back ? n - 1 - i : i) / (double) (n - 1), x = cols * (.06 + .88 * s), y = rows / 2.0 + bend * Math.sin(waves * 2 * Math.PI * s + shift) + tilt * (s - .5);
            left[i] = at(x + r.nextInt(2), y - half); right[i] = at(x - r.nextInt(2), y + half + r.nextInt(2));
        }
        return r.nextBoolean() ? new int[][][]{left, right} : new int[][][]{right, left};
    }

    /** Loops that are none: side by side, a hairpin that closes at its mouth, rings that hardly keep apart. */
    private int[][][] strange() {
        final int shape = r.nextInt(3), n = pick(8, 12); final int[][] left = new int[n][], right = new int[n][];
        final double x0 = cols * (.1 + .2 * r.nextDouble()), far = cols * (.4 + .4 * r.nextDouble()), y0 = rows * (.3 + .2 * r.nextDouble()), mouth = 1 + 7 * r.nextDouble(), wide = 1 + 6 * r.nextDouble(), gap = .1 + .5 * r.nextDouble();
        for (int i = 0; i < n; i++) {
            final double s = i / (double) (n - 1), t = gap + (2 * Math.PI - 2 * gap) * s;
            if (shape == 0) { left[i] = at(cols * .25 + cols * .2 * Math.cos(t), rows * .5 + rows * .4 * Math.sin(t)); right[i] = at(cols * .75 + cols * .2 * Math.cos(t), rows * .5 + rows * .4 * Math.sin(t)); }
            else if (shape == 1) { final double along = 1 - Math.abs(2 * s - 1), side = s < .5 ? -1 : 1; left[i] = at(x0 + far * along, y0 + side * mouth / 2); right[i] = at(x0 - (chance(.5) ? 1 : 0) + (far + wide) * along, y0 + side * (mouth / 2 + wide * Math.min(1, 6 * along))); }
            else { left[i] = at(cols * .5 + cols * .4 * Math.cos(t), rows * .5 + rows * .4 * Math.sin(t)); right[i] = at(cols * .5 + (cols * .4 - wide) * Math.cos(t + gap / 2), rows * .5 + (rows * .4 - wide) * Math.sin(t + gap / 2)); }
        }
        return r.nextBoolean() ? new int[][][]{left, right} : new int[][][]{right, left};
    }

    /** Anything, most of which is refused. */
    private int[][][] sketch() {
        final int[][][] plan = new int[2][][];
        for (int s = 0; s < 2; s++) { plan[s] = new int[pick(1, 9)][]; int x = pick(0, cols), y = pick(0, rows); for (int i = 0; i < plan[s].length; i++) { plan[s][i] = at(x, y); x += pick(-20, 20); y += pick(-20, 20); } }
        return plan;
    }
}
