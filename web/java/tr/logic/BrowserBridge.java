package tr.logic;

import java.awt.geom.PathIterator;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import tr.browser.Json;
import tr.browser.JOptionPane;
import tr.browser.SwingUtilities;
import tr.gui.GameUI;
import tr.gui.RaceUI;

/**
 * Transport/presentation adapter only. All actions enter RaceGame's existing
 * public UI methods; all move previews use its side-effect-free live referee.
 * No physics, turn ordering, placement RNG or AI policy is implemented here.
 */
public final class BrowserBridge {
    private RaceGame game;
    private GameUI ui;
    private RaceUI scene;
    private int selected = -1;
    private java.awt.geom.Area shownArea;
    private List<double[]> shownShape = List.of();
    private java.awt.geom.Area startCellsArea;
    private final List<int[]> startCells = new ArrayList<>();
    private final Map<Integer, String> outcomes = new LinkedHashMap<>();
    private int scannedLogLength;
    // Lossless worker transport state. Public snapshot() remains a complete
    // resynchronization; normal actions send revisions and history deltas.
    private int transportRevision;
    private Object transportGeometryToken;
    private int transportLeftSize = -1, transportRightSize = -1;
    private String[] transportPlayerSignatures = new String[0];
    private final List<List<int[]>> transportHistories = new ArrayList<>();
    private void readOutcomes() {
        final StringBuilder log = (StringBuilder) field("gameLog");
        if (log.length() < scannedLogLength) { outcomes.clear(); scannedLogLength = 0; }
        // Records are append-only between undo operations. Names are never parsed.
        if (log.length() != scannedLogLength) {
            for (final String line : log.substring(scannedLogLength).split("\n")) {
                final String[] words = line.split(" ");
                if (words.length > 3 && words[0].matches("[0-9]+") && words[1].matches("p[1-9]")) {
                    for (final String outcome : new String[]{"CRASH", "FINISH", "TIMEOUT"}) {
                        if (line.contains(" " + outcome + " place="))
                            outcomes.put(Integer.parseInt(words[1].substring(1)), outcome);
                    }
                }
            }
            scannedLogLength = log.length();
        }
    }
    private static final Map<String, Field> FIELDS = new LinkedHashMap<>();

    private Object field(final String name) {
        try {
            Field f = FIELDS.get(name);
            if (f == null) {
                f = RaceGame.class.getDeclaredField(name);
                f.setAccessible(true);
                FIELDS.put(name, f);
            }
            return f.get(game);
        } catch (final ReflectiveOperationException ex) {
            throw new IllegalStateException("Engine API changed: " + name, ex);
        }
    }

    public String create(final String track, final String configuration, final String seed) throws IOException {
        // One JVM/worker per session. Refuse to orphan a live reachability worker.
        if (game != null) throw new IllegalStateException("Create a fresh engine for a new race");
        if (configuration.length() > 100_000) throw new IllegalArgumentException("Configuration is too large");
        final Properties props = new Properties();
        props.load(new StringReader(configuration));
        props.setProperty("maxPlayers", "9");
        if (!track.isEmpty()) {
            if (!TrackIO.loadTrack(props, track)) throw new IllegalArgumentException("Cannot load track: " + track);
        } else {
            props.setProperty("useLastTrack", "false");
            props.setProperty("lapClosable", "false");
            props.remove("lastTrackLeft");
            props.remove("lastTrackRight");
        }
        SwingUtilities.clear();
        JOptionPane.drain();
        game = new RaceGame(props);
        if (!seed.isBlank()) game.setStartSeed(Long.parseLong(seed));
        final Path home = Path.of(System.getProperty("user.home"), "theoretical-racing");
        game.setGameLogPath(home.resolve("last_game.log").toString());
        game.setPropertiesPath(home.resolve("user.properties").toString());
        game.keepsMoveTable = keepsMoveTable;
        final String tables = System.getProperty("tr.tables");
        if (tables != null)
            RaceGame.DenseEdgeLegalCache.shippedTables = name -> shippedTable(Path.of(tables, name + ".gz"));
        moveTableSaved = false;
        game.start();
        // Only the browser runtime sets this: the desktop tests drive this bridge
        // too, and must never prune a desktop's own cache.
        if (Boolean.getBoolean("tr.pruneReachCache")) {
            String currentKey = null; // a drawing has no maps yet
            try { currentKey = game.reach.geometryCacheKey(); } catch (final RuntimeException noGeometry) { }
            pruneReachCache(TrackIO.reachCacheDir(), currentKey, CACHE_BUDGET_BYTES, System.currentTimeMillis());
        }
        ui = (GameUI) field("gameFrame");
        scene = (RaceUI) field("rui");
        return transportSnapshot();
    }

    /** A course's table of checked moves as the site ships it, or null: a drawn
     *  course has none, and the race then computes its own. */
    private static byte[] shippedTable(final Path file) {
        try (java.io.InputStream in = new java.util.zip.GZIPInputStream(Files.newInputStream(file))) {
            return in.readAllBytes();
        } catch (final IOException | RuntimeException none) {
            return null;
        }
    }

    /** Build step: the table of each course as a first race with computed starts
     *  fills it. A course too large for this JVM's heap has none. Run it in a JVM
     *  and with a map cache of its own: maps that are already there would leave the
     *  table nearly empty, so it refuses them. It deletes the maps it makes. */
    private static void shipTables(final Path out, final List<String> tracks) throws Exception {
        Files.createDirectories(out);
        final java.util.Set<String> foundMaps = new java.util.HashSet<>();
        if (Files.isDirectory(TrackIO.reachCacheDir()))
            try (java.util.stream.Stream<Path> files = Files.list(TrackIO.reachCacheDir())) {
                files.forEach(file -> foundMaps.add(file.getFileName().toString()));
            }
        for (final String track : tracks) {
            final BrowserBridge bridge = new BrowserBridge();
            bridge.keepsMoveTable = true;
            bridge.create(track, "aiStartPlacement=informed\nnPlayers=2\nlaps=1\nplayer1Kind=AI2\nplayer1Name=A\nplayer2Kind=AI2\nplayer2Name=B\n", "1");
            final Path maps = Path.of(bridge.game.reach.geometryCacheKey());
            if (foundMaps.contains(maps.getFileName().toString()))
                throw new IllegalStateException("The map cache already holds " + track + ": give the table step an empty one (RACING_REACH_CACHE)");
            try { bridge.awaitReady(); }
            catch (final RuntimeException tooLarge) { System.err.println("no table for " + track + ": " + tooLarge.getMessage()); continue; }
            while (bridge.game.subgamestate < bridge.game.players.length)
                if (!SwingUtilities.tick()) throw new IllegalStateException("No placement callback queued");
            try (java.io.OutputStream gz = new java.util.zip.GZIPOutputStream(Files.newOutputStream(out.resolve(maps.getFileName() + ".edges.gz")))) {
                gz.write(bridge.game.moveTable().bytes());
            }
            for (final String end : new String[]{"", ".derived2", ".edges"}) Files.deleteIfExists(Path.of(maps + end));
        }
    }

    /** Map caches live in IndexedDB here (/files), where nothing else ever
     *  deletes them: 9-722 MB per course (review, 2026-09-28). */
    static final long CACHE_BUDGET_BYTES = 1L << 30;

    /** Keep this race's maps and the most recently written others within the
     *  budget; drop temporary files older than an hour (a tab closed mid-write)
     *  and the retired generations' files beside the live directory. Best
     *  effort: a failure only leaves files behind. */
    static void pruneReachCache(final Path live, final String currentKey, final long budget, final long nowMillis) {
        try {
            final Path root = live.getParent();
            if (root != null && Files.isDirectory(root))
                try (java.util.stream.Stream<Path> entries = Files.list(root)) {
                    for (final Path retired : entries.filter(Files::isRegularFile).toList())
                        Files.deleteIfExists(retired);
                }
            if (!Files.isDirectory(live)) return;
            TrackIO.deleteAbandonedTemporaries(live, nowMillis);
            // One course's maps are one group, kept or dropped whole: the .bin and
            // the siblings named after it (.derived2, .edges). A group ranks by its
            // newest file; the pre-2026-09-28 .derived files no browser build reads
            // go (review, 2026-09-29).
            final Map<String, List<Path>> groups = new HashMap<>();
            final Map<String, Long> newest = new HashMap<>(), sizes = new HashMap<>();
            try (java.util.stream.Stream<Path> entries = Files.list(live)) {
                for (final Path file : entries.filter(Files::isRegularFile).toList()) {
                    final String name = file.getFileName().toString();
                    if (name.startsWith(".")) continue; // a write still in progress
                    if (name.endsWith(".bin.derived")) { Files.deleteIfExists(file); continue; }
                    final int bin = name.indexOf(".bin");
                    final String key = bin < 0 ? name : name.substring(0, bin + 4);
                    groups.computeIfAbsent(key, k -> new ArrayList<>()).add(file);
                    newest.merge(key, Files.getLastModifiedTime(file).toMillis(), Math::max);
                    sizes.merge(key, Files.size(file), Long::sum);
                }
            }
            final String current = currentKey == null ? null : Path.of(currentKey).getFileName().toString();
            long used = 0;
            if (groups.containsKey(current)) {
                used = sizes.get(current);
                // A cache hit writes nothing: mark this race's maps as used, or a
                // course raced every day would rank by the day its maps were built.
                for (final Path file : groups.get(current))
                    try { Files.setLastModifiedTime(file, java.nio.file.attribute.FileTime.fromMillis(nowMillis)); }
                    catch (final IOException | RuntimeException unsupported) { /* ranks as before */ }
            }
            final List<String> others = new ArrayList<>(groups.keySet());
            others.remove(current);
            others.sort((a, b) -> newest.get(a).equals(newest.get(b)) ? a.compareTo(b)
                    : Long.compare(newest.get(b), newest.get(a)));
            for (final String key : others) {
                if (used + sizes.get(key) <= budget) used += sizes.get(key);
                else for (final Path file : groups.get(key)) Files.deleteIfExists(file);
            }
        } catch (final IOException | RuntimeException bestEffort) {
            // A cache the browser could not prune is only larger than it needs to be.
        }
    }

    private GameState phase() { return (GameState) field("gamestate"); }
    private boolean moveTableSaved;
    private boolean keepsMoveTable = Boolean.getBoolean("tr.pruneReachCache"); // the browser, or the build step below
    /** Readiness polling must not rescan starts, geometry or histories. */
    public String readiness() {
        requireGame();
        final boolean ready = game.trackA == null || game.reach.isReady();
        if (ready && game.trackA != null && !moveTableSaved) {
            moveTableSaved = true;
            game.saveMoveTable();
        }
        final Map<String, Object> result = new LinkedHashMap<>();
        result.put("ready", ready);
        if (game.trackA != null && ready) {
            try { game.reach.ensureReachabilityReady(); }
            catch (final RuntimeException | Error error) { result.put("failure", error.toString()); }
        }
        return Json.encode(result);
    }
    public String tick() {
        requireGame();
        // The real Java background worker does the work, unchanged. Never block
        // the browser transport by joining it, and never substitute a weaker AI.
        if (game.trackA == null || game.reach.isReady()) {
            final int turn = game.turnCount();
            // During play, administrative callbacks (such as viewport centering)
            // must not consume a Step. Stop after one move and leave its AI reply
            // queued. Bound the drain to callbacks already pending, so a polling
            // callback cannot keep the transport busy by rescheduling itself.
            int remaining = phase() == GameState.PLAY ? SwingUtilities.pendingCount() : 1;
            while (remaining-- > 0 && SwingUtilities.tick()) {
                if (game.turnCount() != turn || phase() == GameState.FINISHED) break;
            }
        }
        return transportSnapshot();
    }
    public String click(final int x, final int y) {
        requireGame();
        if (x < 0 || y < 0 || x > game.gameCols || y > game.gameRows)
            throw new IllegalArgumentException("Click is outside the grid");
        game.clickedGrid(x, y);
        return transportSnapshot();
    }
    public String ok() {
        requireGame();
        game.clickedOK();
        return transportSnapshot();
    }
    public String undo() {
        requireGame();
        // Match the enabled desktop control; a queued AI reply must not race Undo.
        if (phase() == GameState.DRAWTRACK || ui.undoEnabled) {
            game.clickedUndo();
            selected = -1;
        }
        return transportSnapshot();
    }
    public String preview(final int index) {
        requireHumanTurn();
        if (index < 0 || index >= 9) throw new IllegalArgumentException("Invalid direction");
        // A repeated UI preview must not commit the engine's double-click action.
        if ((Integer) field("isShowingPrePath") != index) game.clickedDirection(Direction.fromIndex(index));
        selected = index;
        return transportSnapshot();
    }
    public String move(final int index, final boolean crashConfirmed) {
        requireHumanTurn();
        if (index < 0 || index >= 9) throw new IllegalArgumentException("Invalid direction");
        if ((Integer) field("isShowingPrePath") != index) game.clickedDirection(Direction.fromIndex(index));
        final int before = game.turnCount();
        JOptionPane.confirmCrash(crashConfirmed);
        try { game.clickedDirection(Direction.fromIndex(index)); }
        finally { JOptionPane.confirmCrash(false); }
        if (game.turnCount() != before) selected = -1;
        return transportSnapshot();
    }
    public String log() { requireGame(); return field("gameLog").toString(); }

    /** The engine build this jar was made from (web/scripts/engine_identity.py);
     *  the worker compares it with its own before the first race. */
    public String build() {
        try (java.io.InputStream in = BrowserBridge.class.getResourceAsStream("/tr/browser/engine-build.txt")) {
            return in == null ? "" : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.US_ASCII).trim();
        } catch (final IOException unreadable) {
            return "";
        }
    }
    public void awaitReady() { requireGame(); game.reach.ensureReachabilityReady(); }
    private void requireGame() {
        if (game == null) throw new IllegalStateException("No race has been created");
    }
    private void requireHumanTurn() {
        requireGame();
        if (phase() != GameState.PLAY || game.players[game.subgamestate].isAi())
            throw new IllegalStateException("It is not a human turn");
    }
    private Map<String, Object> fullSnapshotMap() {
        requireGame();
        final GameState phase = phase();
        final Map<String, Object> out = new LinkedHashMap<>();
        out.put("phase", phase.name());
        out.put("status", ui.status);
        // A blocked start can be recovered through placement Undo. Reserve
        // failure for engine/preparation errors that require a new session.
        out.put("placementFailure", field("placementFailure"));
        out.put("cols", game.gameCols); out.put("rows", game.gameRows);
        out.put("current", game.subgamestate); out.put("turn", game.turnCount());
        out.put("laps", game.totalLaps); out.put("selected", selected);
        out.put("ok", ui.okEnabled); out.put("undo", ui.undoEnabled);
        out.put("ready", game.trackA == null || game.reach.isReady());
        if (game.track != null && game.reach.isReady()) {
            try { game.reach.ensureReachabilityReady(); }
            catch (final RuntimeException | Error error) { out.put("failure", error.toString()); }
        }
        out.put("messages", JOptionPane.drain());
        out.put("left", game.track == null ? List.of() : game.track.getLeft());
        out.put("right", game.track == null ? List.of() : game.track.getRight());
        out.put("startZone", scene.startZone); out.put("checkpoints", scene.checkpoints);
        out.put("closures", scene.closures);
        out.put("finish", scene.finishLine == null ? null : new double[][]{
                {scene.finishLine.getX1(), scene.finishLine.getY1()},
                {scene.finishLine.getX2(), scene.finishLine.getY2()}});
        out.put("prePath", scene.prePath);
        // Export the actual Java Area once per geometry, including tolerance and
        // multi-lap closures. Canvas is only a renderer, never a geometry oracle.
        if (game.trackA != null && shownArea != game.trackA) {
            final List<double[]> shape = new ArrayList<>();
            final PathIterator it = game.trackA.getPathIterator(null, 0.1);
            final double[] coords = new double[6];
            while (!it.isDone()) {
                final int kind = it.currentSegment(coords);
                shape.add(kind == PathIterator.SEG_CLOSE ? new double[]{kind}
                        : new double[]{kind, coords[0], coords[1]});
                it.next();
            }
            shownArea = game.trackA;
            shownShape = shape;
        }
        out.put("shape", shownShape);
        readOutcomes();
        final List<Object> players = new ArrayList<>();
        for (final Player p : game.players) {
            final Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", p.getName()); item.put("number", p.getNumber());
            item.put("kind", p.getKind().name()); item.put("position", p.getPosition());
            item.put("velocity", p.getVelocity()); item.put("place", p.getFinishedPlace());
            item.put("outcome", outcomes.getOrDefault(p.getNumber(), ""));
            item.put("lap", p.getLap()); item.put("nextGate", p.getNextGate());
            item.put("traceStart", p.getTraceStart()); item.put("history", p.getHistory());
            item.put("color", String.format("#%02x%02x%02x", p.getColor().getRed(), p.getColor().getGreen(), p.getColor().getBlue()));
            players.add(item);
        }
        out.put("players", players);
        final List<Object> moves = new ArrayList<>();
        if (phase == GameState.PLAY) {
            final Player player = game.players[game.subgamestate];
            if (!player.isAi()) {
                for (final Direction d : Direction.values()) {
                    final int[] pos = player.getPosition(), vel = player.getVelocity();
                    final int[] nextVel = {vel[0] + d.dx, vel[1] + d.dy};
                    final int[] end = {pos[0] + nextVel[0], pos[1] + nextVel[1]};
                    final RaceGame.MoveResult result = game.evaluateMove(player, pos, end);
                    moves.add(ordered("index", d.ordinal(), "position", end, "velocity", nextVel,
                            "legal", result.legal(), "finishes", result.finishes(),
                            "lap", result.lapCross(), "timeout", game.raceTurnLimitReached()));
                }
            }
        }
        out.put("moves", moves);
        final List<int[]> starts = new ArrayList<>();
        if (phase == GameState.PLACEPLAYERS && game.subgamestate < game.players.length
                && !game.players[game.subgamestate].isAi()) {
            if (startCellsArea != game.startZoneA) {
                startCells.clear();
                final var bounds = game.startZoneA.getBounds2D();
                // Same x-then-y enumeration as the full-grid scan, without testing
                // the entire circuit again for each placement/snapshot.
                final int maxX = Math.min(game.gameCols, (int) Math.ceil(bounds.getMaxX()));
                final int maxY = Math.min(game.gameRows, (int) Math.ceil(bounds.getMaxY()));
                for (int x = Math.max(0, (int) Math.floor(bounds.getMinX())); x <= maxX; x++) {
                    for (int y = Math.max(0, (int) Math.floor(bounds.getMinY())); y <= maxY; y++) {
                        if (game.startZoneA.contains(x, y)) startCells.add(new int[]{x, y});
                    }
                }
                startCellsArea = game.startZoneA;
            }
            for (final int[] cell : startCells) {
                if (!game.isCrashingPlayer(cell[0], cell[1], game.players[game.subgamestate].getNumber())) starts.add(cell);
            }
        }
        out.put("starts", starts);
        return out;
    }

    /** Explicit complete state for resynchronization and native diagnostics. */
    public String snapshot() {
        final Map<String, Object> out = fullSnapshotMap();
        updateTransportTrackers(out);
        out.put("_snapshot", "full");
        out.put("_revision", ++transportRevision);
        return Json.encode(out);
    }

    private String transportSnapshot() {
        if (transportRevision == 0) return snapshot();
        final int base = transportRevision;
        final Map<String, Object> full = fullSnapshotMap();
        final Map<String, Object> delta = new LinkedHashMap<>();
        delta.put("_snapshot", "delta");
        delta.put("_base", base);
        delta.put("_revision", ++transportRevision);

        final Map<String, Object> set = new LinkedHashMap<>();
        for (final String key : new String[]{"phase", "status", "cols", "rows", "current", "turn",
                "laps", "selected", "ok", "undo", "ready", "messages", "prePath", "moves", "starts", "startZone", "placementFailure"})
            set.put(key, full.get(key));
        set.put("failure", full.getOrDefault("failure", null));
        delta.put("set", set);

        final int leftSize = game.track == null ? 0 : game.track.getLeft().size();
        final int rightSize = game.track == null ? 0 : game.track.getRight().size();
        final Object geometryToken = game.trackA != null ? game.trackA : game.track;
        if (geometryToken != transportGeometryToken || leftSize != transportLeftSize || rightSize != transportRightSize) {
            final Map<String, Object> geometry = new LinkedHashMap<>();
            for (final String key : new String[]{"left", "right", "checkpoints", "closures", "finish", "shape"})
                geometry.put(key, full.get(key));
            delta.put("geometry", geometry);
            transportGeometryToken = geometryToken; transportLeftSize = leftSize; transportRightSize = rightSize;
        }

        @SuppressWarnings("unchecked")
        final List<Map<String, Object>> players = (List<Map<String, Object>>) (List<?>) full.get("players");
        ensureTransportPlayers(players.size());
        final List<Object> patches = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            final Map<String, Object> player = players.get(i);
            final Map<String, Object> fields = new LinkedHashMap<>(player);
            fields.remove("history");
            final String signature = Json.encode(fields);
            @SuppressWarnings("unchecked")
            final List<int[]> history = (List<int[]>) player.get("history");
            final List<int[]> previous = transportHistories.get(i);
            final boolean prefix = isHistoryPrefix(previous, history);
            final Map<String, Object> patch = new LinkedHashMap<>();
            patch.put("index", i);
            if (!signature.equals(transportPlayerSignatures[i])) { patch.put("set", fields); transportPlayerSignatures[i] = signature; }
            if (!prefix) patch.put("history", history);
            else if (history.size() > previous.size()) patch.put("historyAppend", history.subList(previous.size(), history.size()));
            if (patch.size() > 1) patches.add(patch);
            transportHistories.set(i, copyHistory(history));
        }
        if (!patches.isEmpty()) delta.put("players", patches);
        return Json.encode(delta);
    }

    @SuppressWarnings("unchecked")
    private void updateTransportTrackers(final Map<String, Object> full) {
        transportGeometryToken = game.trackA != null ? game.trackA : game.track;
        transportLeftSize = game.track == null ? 0 : game.track.getLeft().size();
        transportRightSize = game.track == null ? 0 : game.track.getRight().size();
        final List<Map<String, Object>> players = (List<Map<String, Object>>) (List<?>) full.get("players");
        ensureTransportPlayers(players.size());
        for (int i = 0; i < players.size(); i++) {
            final Map<String, Object> fields = new LinkedHashMap<>(players.get(i));
            @SuppressWarnings("unchecked") final List<int[]> history = (List<int[]>) fields.remove("history");
            transportPlayerSignatures[i] = Json.encode(fields);
            transportHistories.set(i, copyHistory(history));
        }
    }

    private void ensureTransportPlayers(final int count) {
        if (transportPlayerSignatures.length != count) transportPlayerSignatures = new String[count];
        while (transportHistories.size() < count) transportHistories.add(new ArrayList<>());
        while (transportHistories.size() > count) transportHistories.remove(transportHistories.size() - 1);
    }

    private static List<int[]> copyHistory(final List<int[]> history) {
        final List<int[]> copy = new ArrayList<>(history.size());
        for (final int[] point : history) copy.add(point.clone());
        return copy;
    }

    private static boolean isHistoryPrefix(final List<int[]> prefix, final List<int[]> history) {
        if (prefix.size() > history.size()) return false;
        for (int i = 0; i < prefix.size(); i++) if (!java.util.Arrays.equals(prefix.get(i), history.get(i))) return false;
        return true;
    }

    /** Java-side catalogue uses the original parser, never a second .track parser. */
    public static String catalogue() {
        final List<Object> tracks = new ArrayList<>();
        for (final String id : TrackIO.listTracks()) {
            final TrackIO.TrackData t = TrackIO.loadTrackData(id);
            if (t == null) throw new IllegalStateException("Invalid bundled track " + id);
            tracks.add(ordered("id", id, "name", t.name(), "cols", t.gameX(), "rows", t.gameY(),
                    "left", t.left(), "right", t.right(), "lapClosable", TrackIO.trackDeclaresClosable(id)));
        }
        return Json.encode(tracks);
    }

    /** Map.of iterates in an order salted per JVM: every build published
     *  tracks.json with its keys shuffled, so no two builds of one commit
     *  matched (review, 2026-09-28). */
    private static Map<String, Object> ordered(final Object... keysAndValues) {
        final Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2)
            map.put((String) keysAndValues[i], keysAndValues[i + 1]);
        return map;
    }

    /** Dependency-free development harness and differential-test transport. */
    public static void main(final String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("catalogue")) { System.out.println(catalogue()); return; }
        if (args.length >= 2 && args[0].equals("tables")) {
            shipTables(Path.of(args[1]), args.length > 2 ? List.of(args).subList(2, args.length) : TrackIO.listTracks());
            return;
        }
        if (args.length < 5) throw new IllegalArgumentException("track players laps seed output-log [kind]");
        final int count = Integer.parseInt(args[1]);
        final String kind = args.length > 5 ? args[5] : "AI2";
        final String policy = args.length > 6 ? args[6] : "legacy";
        final StringBuilder config = new StringBuilder("aiStartPlacement=" + policy + "\nnPlayers=" + count + "\nlaps=" + args[2] + "\n");
        for (int i = 1; i <= count; i++) config.append("player").append(i).append("Kind=").append(kind.split(",")[(i - 1) % kind.split(",").length])
                .append("\nplayer").append(i).append("Name=").append((char) ('A' + i - 1)).append('\n');
        final BrowserBridge bridge = new BrowserBridge();
        bridge.create(args[0], config.toString(), args[3]);
        bridge.awaitReady();
        while (bridge.game.subgamestate < bridge.game.players.length) {
            if (!SwingUtilities.tick()) throw new IllegalStateException("No placement callback queued");
        }
        bridge.ok();
        int steps = 0;
        while (bridge.phase() != GameState.FINISHED) {
            SwingUtilities.tick();
            if (++steps > 100_000) throw new IllegalStateException("Race did not terminate");
        }
        java.nio.file.Files.writeString(Path.of(args[4]), bridge.log());
    }
}
