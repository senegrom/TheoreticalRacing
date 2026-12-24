package tr.logic;

import java.awt.Color;
import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Properties;
import java.util.Scanner;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import tr.gui.GameUI;
import tr.gui.RaceUI;
import tr.gui.StartDialog;

/**
 * Main game logic component of TheoreticRacing.
 *
 * @version 0.3.0
 * @author CGH
 */
public final class RaceGame {
	private static final Direction[] DIRECTIONS = Direction.values();
	final static int			defCols				= 86;
	private final static Color[]		defPlayerColors		= new Color[]{Color.BLUE, Color.RED, Color.GREEN, Color.YELLOW, Color.CYAN,
			Color.ORANGE, Color.GRAY, Color.MAGENTA, Color.BLACK };
	final static int			defRows				= 48;
	private final static int			defWindowX			= 1500;
	private final static int			defWindowY			= 800;
	public final static String			NAME				= "Theoretical Racing";
	public final static String			VERSION				= "0.3.0";

	private int					finishedLast	= 0, finishedFirst = 0;
	/** Multi-lap mode: S/F crossings required to finish (laps property). */
	int							totalLaps		= 1;
	/** Multi-lap gates: [0] short real S/F line, [1] CP1, [2] CP2. */
	Line2D[]					lapGates;
	/** Multi-lap forward: the departure heading of the FIRST boundary
	 *  segments -- the legacy finishFwd uses the tail heading, which can
	 *  disagree at gate 0 when a drawing's end curls (monaco, hungaroring:
	 *  inverted forward seeded backward crossings into a dead pocket). */
	private double				lapFwdX, lapFwdY;
	/** Multi-lap: blue closing boundary across the two S/F side gaps --
	 *  per side a short polyline following the wall's natural extension. */
	private Line2D[][]			lapClosures;
	/** Gate-0 segment shrunk at both ends: the span a crossing must actually
	 *  intersect. An endpoint-only touch is not a crossing -- otherwise the
	 *  maps route arrivals from the exit side onto a one-cell endpoint tap
	 *  (arrive, stop, creep across), which in traffic is a death queue. */
	private Line2D				lapCrossGate;
	private final static double	LAP_CLOSURE_MAX	= 8.0;
	/** Points each border needs for the automatic checkpoints (computeLapGates). */
	private final static int	LAP_MIN_BORDER_POINTS	= 8;
	private boolean				startZoneGone;
	Line2D				finishLine;
	/** Unit vector of the racing direction at the finish line. A move only
	 *  counts as crossing the finish if it travels with this heading (positive
	 *  dot) — blocks the "cross the adjacent finish backward from the start"
	 *  exploit on closed-loop tracks with a small S/F gap. */
	private double				finishFwdX, finishFwdY;
	private final GameUI		gameFrame;
	private volatile GameState	gamestate		= GameState.PRESTART;
	private int					isShowingPrePath	= -1;
	private final int			maxPlayers;
	private final ArrayDeque<MoveSnapshot>	moveHistory	= new ArrayDeque<>();
	Player[]			players;
	private final Properties	prop;
	private RaceUI				rui;
	private float[][]			startZone;
	Area				startZoneA;
	int					subgamestate	= 0;
	Track				track;
	Area				trackA;
	int					gameCols, gameRows;
	private final StringBuilder	gameLog		= new StringBuilder();
	private int					turnCounter	= 0;
	boolean				autoMode	= false;
	/** Batch mode: a finished auto race calls this instead of exiting the
	 *  JVM, letting one process race many seeds (Main.runBatch). */
	private Runnable autoRaceEndHook = null;

	public void setAutoRaceEndHook(final Runnable r) {
		autoRaceEndHook = r;
	}

	/** Complete pre-move state used to undo a human move and every AI reply
	 *  that followed it. Auto-play does not allocate snapshots. */
	private static final class MoveSnapshot {
		final int		finishedFirst;
		final int		finishedLast;
		final int[]	finishedPlaces;
		final int		gameLogLength;
		final int[]	historySizes;
		final int[][]	lapStates;
		final int[][]	positions;
		final boolean	startZoneGone;
		final int		subgamestate;
		final int		turnCounter;
		final int[][]	velocities;

		MoveSnapshot(final RaceGame game) {
			subgamestate = game.subgamestate;
			startZoneGone = game.startZoneGone;
			finishedFirst = game.finishedFirst;
			finishedLast = game.finishedLast;
			turnCounter = game.turnCounter;
			gameLogLength = game.gameLog.length();
			positions = new int[game.players.length][];
			velocities = new int[game.players.length][];
			finishedPlaces = new int[game.players.length];
			historySizes = new int[game.players.length];
			lapStates = new int[game.players.length][];
			for (int i = 0; i < game.players.length; i++) {
				final Player player = game.players[i];
				positions[i] = player.getPosition().clone();
				velocities[i] = player.getVelocity().clone();
				finishedPlaces[i] = player.getFinishedPlace();
				historySizes[i] = player.getHistory().size();
				lapStates[i] = player.lapState();
			}
		}

		void restore(final RaceGame game) {
			game.subgamestate = subgamestate;
			game.finishedFirst = finishedFirst;
			game.finishedLast = finishedLast;
			game.turnCounter = turnCounter;
			game.gameLog.setLength(gameLogLength);
			game.startZoneGone = startZoneGone;
			if (!startZoneGone)
				game.rui.setStartZone(game.startZone);
			for (int i = 0; i < game.players.length; i++) {
				final Player player = game.players[i];
				player.setPosition(positions[i].clone());
				player.setVelocity(velocities[i].clone());
				player.setFinishedPlace(finishedPlaces[i]);
				player.restoreLapState(lapStates[i]);
				while (player.getHistory().size() > historySizes[i])
					player.getHistory().removeLast();
			}
		}
	}

	/** Create new RaceGame. Call {@link #start()} afterwards. */
	public RaceGame(final Properties prop) {
		this.prop = prop;
		maxPlayers = sanitizeIntProp("maxPlayers", defPlayerColors.length, 1, defPlayerColors.length);
		sanitizeIntProp("nPlayers", 2, 1, maxPlayers);
		sanitizeIntProp("windowX", defWindowX, 200, 10000);
		sanitizeIntProp("windowY", defWindowY, 200, 10000);
		sanitizeIntProp("gameX", defCols, 2, 500);
		sanitizeIntProp("gameY", defRows, 2, 500);
		totalLaps = sanitizeIntProp("laps", 1, 1, 99);

		for (int i = 0; i < maxPlayers; i++) {
			final String prefix = "player" + (i + 1);
			final String name = prop.getProperty(prefix + "Name");
			prop.put(prefix + "Name", name == null ? "Player " + (i + 1) : name);
			final Color c = parseColor(prefix + "Color", i);
			prop.put(prefix + "Color", c.getRed() + " " + c.getGreen() + " " + c.getBlue());
			prop.put(prefix + "Kind", Player.Kind.parse(prop.getProperty(prefix + "Kind")).name());
		}

		candidateSlots = parseCandidateSlots(prop.getProperty("candidateSlots"), maxPlayers);
		gameFrame = new GameUI(NAME + " " + VERSION, maxPlayers);
	}

	/** Round 226: roster slots (1-based) that run the CANDIDATE branch of the
	 *  scorer in a mixed field; every other car runs the champion. Unset means
	 *  no candidate anywhere. The head-to-head instrument races each seed twice
	 *  with the assignment mirrored, so grid advantage cancels. */
	private final boolean[] candidateSlots;

	static boolean[] parseCandidateSlots(final String spec, final int maxPlayers) {
		final boolean[] slots = new boolean[maxPlayers + 1];
		if (spec == null || spec.trim().isEmpty())
			return slots;
		for (final String part : spec.split(",")) {
			final String s = part.trim();
			if (s.isEmpty())
				continue;
			final int n;
			try {
				n = Integer.parseInt(s);
			} catch (final NumberFormatException e) {
				throw new IllegalArgumentException("candidateSlots must list player numbers: " + spec);
			}
			if (n < 1 || n > maxPlayers)
				throw new IllegalArgumentException("candidateSlots entry out of range: " + n);
			slots[n] = true;
		}
		return slots;
	}

	/** Does this player run the candidate branch? Pure read; false everywhere
	 *  unless candidateSlots is set. */
	boolean candidatePolicy(final int playerNum) {
		return playerNum > 0 && playerNum < candidateSlots.length && candidateSlots[playerNum];
	}

	private String candidateSlotList() {
		final StringBuilder sb = new StringBuilder();
		for (int n = 1; n < candidateSlots.length; n++)
			if (candidateSlots[n])
				sb.append(sb.length() == 0 ? "" : ",").append(n);
		return sb.toString();
	}

	private int sanitizeIntProp(final String key, final int def, final int min, final int max) {
		int v;
		try {
			v = Integer.parseInt(prop.getProperty(key));
		} catch (final Exception e) {
			v = def;
		}
		v = Math.max(min, Math.min(v, max));
		prop.put(key, String.valueOf(v));
		return v;
	}

	private Color parseColor(final String key, final int defIdx) {
		try (Scanner sc = new Scanner(prop.getProperty(key))) {
			return new Color(sc.nextInt(), sc.nextInt(), sc.nextInt());
		} catch (final Exception e) {
			return defPlayerColors[defIdx];
		}
	}

	/** Enable headless auto-play (skip dialogs, exit on finish). */
	public void setAutoMode(final boolean b) {
		this.autoMode = b;
	}

	/** When set, build geometry + reachability headlessly, dump the
	 *  turnsToFinish map to this path, and exit (no game is played). */
	private String dumpReachPath = null;

	public void setDumpReachPath(final String p) {
		dumpReachPath = p;
	}

	/** A reach dump exits once the maps are written: nothing only a race
	 *  needs (the exact potential, the informed start maps) is built for it. */
	boolean dumpsReachOnly() {
		return dumpReachPath != null;
	}

	/** Override the game-log output path (default: next to the JAR). Lets
	 *  concurrent --auto runs write distinct logs (pair with Main's --props). */
	private Path gameLogOverride = null;
	private Path propertiesOverride = null;

	/** Where saveProperties writes. Set from --props, so a session started on a
	 *  bench profile never writes that profile over the user's own settings. */
	public void setPropertiesPath(final String p) {
		propertiesOverride = Path.of(p);
	}

	public void setGameLogPath(final String p) {
		gameLogOverride = Path.of(p);
	}

	private Path gameLogPath() {
		return gameLogOverride != null ? gameLogOverride : TrackIO.gameLogPath();
	}

	/** When set, answer AI-move queries from a file (for DAgger data): each input
	 *  line "mover;x,y,vx,vy,fin;..." (one group per player) sets the board and
	 *  the reply is the champion AI's move "dx,dy". Headless; exits when done. */
	private String queryInPath = null, queryOutPath = null;
	/** "x,y" start cell for the exact shortest-solo-race search (--optimal-laps). */
	private String optimalStart = null;

	public void setOptimalStart(final String cell) {
		this.optimalStart = cell;
	}

	public void setQueryPaths(final String in, final String out) {
		this.queryInPath = in;
		this.queryOutPath = out;
	}

	private boolean isAutoRace() {
		return autoMode && dumpReachPath == null && queryInPath == null && optimalStart == null;
	}

	private void abortAutoRace(final String message) {
		System.err.println(message);
		System.exit(2);
	}

	/** An unknown aiStartPlacement used to throw from whichever preparation
	 *  step read it first -- in a desktop race the daemon, so the race never
	 *  started. Headless runs refuse it (a mistyped mode must not measure
	 *  another); the desktop drops it, so computed starts apply and the start
	 *  dialog shows and saves them (review, 2026-09-28). */
	private void sanitizeStartPlacement() {
		try {
			startPlacementMode();
		} catch (final IllegalArgumentException invalid) {
			final String problem = invalid.getMessage() + ", not \"" + prop.getProperty("aiStartPlacement") + "\"";
			if (autoMode) {
				abortAutoRace(problem);
				return;
			}
			System.err.println(problem + "; using computed starts");
			prop.remove("aiStartPlacement");
		}
	}

	/** Show the start dialog and, on confirmation, build the play window. */
	public void start() {
		sanitizeStartPlacement();
		if (autoMode) {
			setupGameUI();
			return;
		}
		final StartDialog startDial = new StartDialog(NAME + " " + VERSION, prop);
		startDial.setOnSave(this::saveProperties);
		startDial.setOnConfirm(() -> setupGameUI());
		startDial.setOnCancel(() -> {
			saveProperties();
			System.exit(0);
		});
		startDial.setupUI();
	}

	private void setupGameUI() {
		gameCols = sanitizeIntProp("gameX", defCols, 2, 500);
		gameRows = sanitizeIntProp("gameY", defRows, 2, 500);
		final int wx = sanitizeIntProp("windowX", defWindowX, 200, 10000);
		final int wy = sanitizeIntProp("windowY", defWindowY, 200, 10000);

		rui = new RaceUI(gameRows, gameCols);
		gameFrame.setStatus("Game setup...");
		players = getPlayers();
		rui.setPlayers(players);
		if (isAutoRace()) {
			for (final Player player : players) {
				if (!player.isAi()) {
					abortAutoRace("--auto requires every configured player to be AI: " + player.getName());
					return;
				}
			}
		}
		final boolean useLast = Boolean.parseBoolean(prop.getProperty("useLastTrack", "false")) || autoMode;
		final boolean trackLoaded = useLast && TrackIO.hasLastTrack(prop) && loadLastTrack();
		if (!autoMode)
			gameFrame.setupUI(rui.getGrid(), this, wx, wy, players);

		if (trackLoaded) {
			gamestate = GameState.PLACEPLAYERS;
			subgamestate = 0;
			gameFrame.setOkEnabled(false);
			autoPlaceAiPlayers();
			updatePlaceStatus();
			gameFrame.repaint();
			if (!autoMode)
				SwingUtilities.invokeLater(this::centerTrackStart);
			if (autoMode && subgamestate == players.length)
				SwingUtilities.invokeLater(this::clickedOK);
			return;
		}
		if (autoMode) {
			System.err.println("Headless mode requires a valid saved track. Aborting.");
			System.exit(2);
		}
		gameFrame.setStatus("Click OK to start.");
		gamestate = GameState.START;
	}

	private boolean checkFinished() {
		if (finishedLast + finishedFirst >= players.length - (players.length == 1 ? 0 : 1)) {
			gamestate = GameState.FINISHED;
			clearPointContainmentCacheForCurrentThread();
			rui.setVelVector(null, -1);
			rui.setPrePath(null);

			final String[] place = new String[players.length + 1];
			for (final Player p : players) {
				if (p.getFinishedPlace() == 0)
					p.setFinishedPlace(finishedFirst + 1);
				place[p.getFinishedPlace()] = p.getName();
			}
			final StringBuilder sb = new StringBuilder("The game has finished.\n");
			for (int i = 1; i <= players.length; i++)
				sb.append("\n").append(i).append(".   ").append(place[i]);
			gameFrame.setStatus("The game has finished");
			gameFrame.repaint();
			gameLog.append("# results\n");
			for (int i = 1; i <= players.length; i++)
				gameLog.append(i).append(". ").append(place[i]).append("\n");
			final boolean logWritten = writeGameLog();
			dispMessage(sb.toString() + (logWritten
					? "\n\nLog written to " + gameLogPath()
					: "\n\nCould not write log to " + gameLogPath()));
			gameFrame.setUndoEnabled(false);
			gameFrame.setDirectionsEnabled(false);
			gameFrame.repaint();
			if (denseEdgeLegalCache != null)
				denseEdgeLegalCache.saveIfDirty();
			if (autoMode) {
				final Runnable hook = autoRaceEndHook;
				autoRaceEndHook = null;
				// A missing result is a failed headless run, including in a batch.
				// Never release the next seed through the success hook on failure.
				if (!logWritten)
					SwingUtilities.invokeLater(() -> System.exit(3));
				else
					SwingUtilities.invokeLater(hook != null ? hook : () -> System.exit(0));
			}
			return true;
		}
		return false;
	}

	/** Round 111: conservative legality raster over unit cells. Bit 0 = the
	 *  cell's (margin-padded) closed square is provably fully inside trackA
	 *  or startZoneA (exact Area.contains(rect)); bit 1 = the cell lies in
	 *  the one-cell dilation of a boundary polyline's sampled cover. See
	 *  {@link #fastLegal} for the soundness argument. */
	private byte[] legalRaster;
	private int rasterH;

	/** Immutable exact raster pairs shared only by auto games carrying the same
	 * geometry key. One entry is one byte, so the access-ordered pool is capped
	 * at 64 MiB plus small object overhead. */
	private static final long RASTER_MEMO_MAX_BYTES = 64L << 20;
	private static final java.util.LinkedHashMap<String, RasterMaps> RASTER_MEMO =
			new java.util.LinkedHashMap<>(16, 0.75f, true);
	private static long rasterMemoBytes;

	static final class RasterMaps {
		final byte[] unit;
		final byte[] sub;
		final int unitW;
		final int unitH;
		final int subW;
		final int subH;
		final long byteCount;

		RasterMaps(final byte[] unit, final int unitW, final int unitH,
				final byte[] sub, final int subW, final int subH) {
			if (unit == null || sub == null || unitW <= 0 || unitH <= 0
					|| subW != unitW * SUB_RES || subH != unitH * SUB_RES
					|| (long) unitW * unitH != unit.length
					|| (long) subW * subH != sub.length)
				throw new IllegalArgumentException("invalid legality rasters");
			this.unit = unit;
			this.sub = sub;
			this.unitW = unitW;
			this.unitH = unitH;
			this.subW = subW;
			this.subH = subH;
			byteCount = (long) unit.length + sub.length;
		}
	}

	static synchronized RasterMaps findRasterMaps(final String key,
			final int unitW, final int unitH) {
		if (key == null)
			return null;
		final RasterMaps maps = RASTER_MEMO.get(key);
		return maps != null && maps.unitW == unitW && maps.unitH == unitH
				? maps : null;
	}

	static synchronized RasterMaps publishRasterMaps(final String key,
			final byte[] unit, final int unitW, final int unitH,
			final byte[] sub, final int subW, final int subH,
			final long maxBytes) {
		final RasterMaps created = new RasterMaps(unit, unitW, unitH,
				sub, subW, subH);
		if (key == null || maxBytes < 1 || created.byteCount > maxBytes)
			return created;
		final RasterMaps existing = RASTER_MEMO.get(key);
		if (existing != null && existing.unitW == unitW && existing.unitH == unitH)
			return existing;
		if (existing != null) {
			RASTER_MEMO.remove(key);
			rasterMemoBytes -= existing.byteCount;
		}
		while (!RASTER_MEMO.isEmpty()
				&& rasterMemoBytes + created.byteCount > maxBytes) {
			final java.util.Iterator<java.util.Map.Entry<String, RasterMaps>> it =
					RASTER_MEMO.entrySet().iterator();
			final RasterMaps evicted = it.next().getValue();
			it.remove();
			rasterMemoBytes -= evicted.byteCount;
		}
		RASTER_MEMO.put(key, created);
		rasterMemoBytes += created.byteCount;
		return created;
	}

	static synchronized void clearRasterMemoForTests() {
		RASTER_MEMO.clear();
		rasterMemoBytes = 0;
	}

	private void buildLegalRaster() {
		clearPointContainmentCacheForCurrentThread();
		final int w = gameCols + 2;
		final int h = gameRows + 2;
		final String memoKey = autoMode ? reach.geometryCacheKey() : null;
		final RasterMaps cached = findRasterMaps(memoKey, w, h);
		if (cached != null) {
			legalRaster = cached.unit;
			rasterH = cached.unitH;
			subRaster = cached.sub;
			subW = cached.subW;
			subH = cached.subH;
			return;
		}
		rasterH = h;
		final byte[] r = new byte[w * rasterH];
		for (int cx = 0; cx < w; cx++)
			for (int cy = 0; cy < rasterH; cy++) {
				final double x = cx - 0.001, y = cy - 0.001, s = 1.002;
				if (trackA.contains(x, y, s, s) || startZoneA.contains(x, y, s, s))
					r[cx * rasterH + cy] = 1;
			}
		markPath(r, w, track.getLeft());
		markPath(r, w, track.getRight());
		legalRaster = r;
		buildSubRaster(r, w);
		if (memoKey != null) {
			final RasterMaps shared = publishRasterMaps(memoKey, legalRaster,
					w, rasterH, subRaster, subW, subH, RASTER_MEMO_MAX_BYTES);
			legalRaster = shared.unit;
			rasterH = shared.unitH;
			subRaster = shared.sub;
			subW = shared.subW;
			subH = shared.subH;
		}
	}

	/** Round 112: RES=4 sub-raster refined only where the unit raster cannot
	 *  already prove an edge (boundary band); interior unit cells propagate
	 *  to all 16 subcells wholesale, so the exact Area work scales with the
	 *  track perimeter. Consulted only after the unit-cell walk fails. */
	private static final int SUB_RES = 4;
	private byte[] subRaster;
	private int subW;
	private int subH;
	private final ThreadLocal<PointContainmentCache> pointContainmentCaches =
			ThreadLocal.withInitial(() -> new PointContainmentCache(1 << 18));

	void clearPointContainmentCacheForCurrentThread() {
		pointContainmentCaches.remove();
		final PocketCells cells = pocketCells; // perf_pocket: the corridor memo too
		if (cells != null)
			cells.clearMemoForCurrentThread();
	}

	private void buildSubRaster(final byte[] unit, final int unitW) {
		final int w = unitW * SUB_RES;
		subW = w;
		subH = rasterH * SUB_RES;
		final byte[] r = new byte[w * subH];
		final double sub = 1.0 / SUB_RES;
		for (int cx = 0; cx < unitW; cx++)
			for (int cy = 0; cy < rasterH; cy++) {
				final byte u = unit[cx * rasterH + cy];
				final boolean interiorClean = u == 1;
				// Refine only the true boundary band: non-clean cells with a
				// clean-interior neighbour. Deep-outside and deep-wall cells
				// stay 0 (the sub-walk correctly fails there), which keeps
				// the exact Area work proportional to the track perimeter.
				boolean refine = false;
				if (!interiorClean)
					for (int nx = cx - 1; nx <= cx + 1 && !refine; nx++)
						for (int ny = cy - 1; ny <= cy + 1; ny++)
							if (nx >= 0 && ny >= 0 && nx < unitW && ny < rasterH
									&& unit[nx * rasterH + ny] == 1) {
								refine = true;
								break;
							}
				if (!interiorClean && !refine)
					continue;
				for (int ox = 0; ox < SUB_RES; ox++)
					for (int oy = 0; oy < SUB_RES; oy++) {
						final int sx = cx * SUB_RES + ox, sy = cy * SUB_RES + oy;
						if (interiorClean) {
							r[sx * subH + sy] = 1;
							continue;
						}
						final double x = (cx + ox * sub) - 0.001, y = (cy + oy * sub) - 0.001;
						if (trackA.contains(x, y, sub + 0.002, sub + 0.002)
								|| startZoneA.contains(x, y, sub + 0.002, sub + 0.002))
							r[sx * subH + sy] = 1;
					}
			}
		markSubPath(r, w, track.getLeft());
		markSubPath(r, w, track.getRight());
		subRaster = r;
	}

	/**
	 * Reuse the conservative sub-raster for the exact legality scan's point
	 * probes. A subcell whose interior bit is set was built from an
	 * Area.contains(rect) proof (with a boundary-covering margin), so every
	 * point in it is inside the track or start zone. Unproven cells retain the
	 * exact Area.contains fallback; this helper can therefore only skip work,
	 * never change a geometry verdict.
	 */
	private boolean containsTrackOrStart(final double x, final double y) {
		final byte[] r = subRaster;
		if (r != null) {
			final int sx = (int) Math.floor(x * SUB_RES);
			final int sy = (int) Math.floor(y * SUB_RES);
			if (sx >= 0 && sy >= 0 && sx < subW && sy < subH
					&& (r[sx * subH + sy] & 1) != 0)
				return true;
		}
		final long xBits = Double.doubleToRawLongBits(x);
		final long yBits = Double.doubleToRawLongBits(y);
		final PointContainmentCache pointCache = pointContainmentCaches.get();
		final byte cached = pointCache.get(xBits, yBits);
		if (cached != 0)
			return cached == PointContainmentCache.TRUE;
		final boolean inside = trackA.contains(x, y) || startZoneA.contains(x, y);
		pointCache.put(xBits, yBits, inside);
		return inside;
	}

	private void markSubPath(final byte[] r, final int w, final java.util.List<int[]> path) {
		for (int i = 1; i < path.size(); i++) {
			final int[] a = path.get(i - 1);
			final int[] b = path.get(i);
			final int steps = 2 * SUB_RES * Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])) + 1;
			final double dx = (double) (b[0] - a[0]) / steps, dy = (double) (b[1] - a[1]) / steps;
			for (int j = 0; j <= steps; j++) {
				final int cx = (int) Math.floor((a[0] + j * dx) * SUB_RES);
				final int cy = (int) Math.floor((a[1] + j * dy) * SUB_RES);
				for (int ox = -1; ox <= 1; ox++)
					for (int oy = -1; oy <= 1; oy++) {
						final int qx = cx + ox, qy = cy + oy;
						if (qx >= 0 && qy >= 0 && qx < w && qy < subH && r[qx * subH + qy] == 1)
							r[qx * subH + qy] = 3;
					}
			}
		}
	}

	/** RES=4 band walk, same proof as the unit walk at subcell scale. */
	private boolean fastLegalSub(final int x1, final int y1, final int x2, final int y2) {
		final byte[] r = subRaster;
		if (r == null)
			return false;
		final int w = r.length / subH;
		final int steps = 2 * SUB_RES * Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)) + 1;
		final double dx = (double) (x2 - x1) * SUB_RES / steps;
		final double dy = (double) (y2 - y1) * SUB_RES / steps;
		final double sx0 = x1 * (double) SUB_RES, sy0 = y1 * (double) SUB_RES;
		int lastCx = Integer.MIN_VALUE, lastCy = Integer.MIN_VALUE;
		for (int j = 0; j <= steps; j++) {
			final double px = sx0 + j * dx, py = sy0 + j * dy;
			final int cx = (int) Math.floor(px - 0.5), cy = (int) Math.floor(py - 0.5);
			if (cx == lastCx && cy == lastCy)
				continue;
			if (cx < 0 || cy < 0 || cx + 1 >= w || cy + 1 >= subH)
				return false;
			if (r[cx * subH + cy] != 1 || r[cx * subH + cy + 1] != 1
					|| r[(cx + 1) * subH + cy] != 1 || r[(cx + 1) * subH + cy + 1] != 1)
				return false;
			lastCx = cx;
			lastCy = cy;
		}
		return true;
	}

	private void markPath(final byte[] r, final int w, final java.util.List<int[]> path) {
		for (int i = 1; i < path.size(); i++) {
			final int[] a = path.get(i - 1);
			final int[] b = path.get(i);
			final int steps = 2 * Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])) + 1;
			final double dx = (double) (b[0] - a[0]) / steps, dy = (double) (b[1] - a[1]) / steps;
			for (int j = 0; j <= steps; j++) {
				final int cx = (int) Math.floor(a[0] + j * dx), cy = (int) Math.floor(a[1] + j * dy);
				for (int ox = -1; ox <= 1; ox++)
					for (int oy = -1; oy <= 1; oy++) {
						final int qx = cx + ox, qy = cy + oy;
						if (qx >= 0 && qy >= 0 && qx < w && qy < rasterH)
							r[qx * rasterH + qy] |= 2;
					}
			}
		}
	}

	/** Fast path: LEGAL iff the 3x3 dilation of every sampled cell along the
	 *  segment is provably interior and away from both boundary polylines.
	 *  Axis-step is <= 0.5, so every point of the segment falls inside the
	 *  dilation of some sample's cell; interior cells cover all exact-check
	 *  sample points, and the path bitmap's own dilated cover means a
	 *  polyline intersection would need a cell both interior-clean and
	 *  path-marked -- excluded. Returns false to mean "unproven", never
	 *  "illegal". */
	private boolean fastLegal(final int x1, final int y1, final int x2, final int y2) {
		final byte[] r = legalRaster;
		if (r == null)
			return false;
		final int w = r.length / rasterH;
		final int steps = 2 * Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)) + 1;
		final double dx = (double) (x2 - x1) / steps, dy = (double) (y2 - y1) / steps;
		int lastCx = Integer.MIN_VALUE, lastCy = Integer.MIN_VALUE;
		for (int j = 0; j <= steps; j++) {
			final double px = x1 + j * dx, py = y1 + j * dy;
			// Any segment point lies within 0.5 per axis of some sample, so
			// its cell is one of the 2x2 block at floor(p - 0.5): a 2-wide
			// tube, half the former 3x3 dilation, still a provable cover.
			final int cx = (int) Math.floor(px - 0.5), cy = (int) Math.floor(py - 0.5);
			if (cx == lastCx && cy == lastCy)
				continue;
			if (cx < 0 || cy < 0 || cx + 1 >= w || cy + 1 >= rasterH)
				return false;
			if (r[cx * rasterH + cy] != 1 || r[cx * rasterH + cy + 1] != 1
					|| r[(cx + 1) * rasterH + cy] != 1 || r[(cx + 1) * rasterH + cy + 1] != 1)
				return false;
			lastCx = cx;
			lastCy = cy;
		}
		return true;
	}

	/**
	 * Round 215: is the run-up to a finishing crossing legal? The move may
	 * leave the track only at or after the point where it crosses the line, so
	 * everything strictly before that point must satisfy ordinary containment.
	 * A move that does not reach the line is judged in full.
	 */
	boolean finishRunUpLegal(final int x1, final int y1, final int x2, final int y2) {
		// Perf: a pure function of the built geometry, memoized per in-range edge
		// while that geometry is still the game's.
		final CrossingCells c = crossingCells;
		final int cell = c == null ? -1 : c.cell(x1, y1, x2, y2);
		if (cell < 0 || c.gates != lapGates || c.cross != (lapGates != null ? lapCrossGate : finishLine)
				|| c.track != track || c.trackA != trackA || c.startZoneA != startZoneA)
			return finishRunUpLegalUncached(x1, y1, x2, y2);
		final int edge = (cell * CrossingCells.SPAN + x2 - x1 + AI_MAX_SPEED) * CrossingCells.SPAN
				+ y2 - y1 + AI_MAX_SPEED;
		final int slot = CrossingCells.runUpSlot(edge);
		final int entry = c.runUp[slot];
		if (entry != 0 && entry >>> 2 == edge)
			return (entry & 3) == 2;
		final boolean legal = finishRunUpLegalUncached(x1, y1, x2, y2);
		c.runUp[slot] = edge << 2 | (legal ? 2 : 1);
		return legal;
	}

	/** The run-up rule itself (finishRunUpLegal memoizes it). */
	private boolean finishRunUpLegalUncached(final int x1, final int y1, final int x2, final int y2) {
		final double u = finishCrossingFraction(x1, y1, x2, y2);
		if (u >= 1.0)
			return isMoveLegalGeometry(x1, y1, x2, y2);
		// Sampling alone misses arbitrarily thin notches between two probes.
		// Test the actual walls, strictly before the finish, without rounding.
		if (TrackGeometry.segmentCrossesPathBefore(x1, y1, x2, y2, u, track.getLeft())
				|| TrackGeometry.segmentCrossesPathBefore(x1, y1, x2, y2, u, track.getRight()))
			return false;
		if (!containsTrackOrStart(x1, y1))
			return false;
		final double sx = (double) x2 - x1, sy = (double) y2 - y1;
		final double ex = x1 + u * sx, ey = y1 + u * sy;
		final int n = Math.max(2, (int) Math.ceil(Math.hypot(ex - x1, ey - y1) * 2));
		for (int j = 1; j < n; j++) {
			final double c = (double) j / n;
			if (!containsTrackOrStart(x1 + c * u * sx, y1 + c * u * sy))
				return false;
		}
		return true;
	}

	/** Where along a move (0..1) it crosses the finish line, or 1.0 when it does
	 *  not: the run-up rule and the pocket test judge the move only up to there. */
	private double finishCrossingFraction(final int x1, final int y1, final int x2, final int y2) {
		final Line2D line = lapGates != null ? lapCrossGate : finishLine;
		final double px = line.getX1(), py = line.getY1();
		final double rx = line.getX2() - px, ry = line.getY2() - py;
		final double sx = (double) x2 - x1, sy = (double) y2 - y1;
		final double denom = rx * sy - ry * sx;
		if (denom != 0.0) {
			final double along = ((x1 - px) * ry - (y1 - py) * rx) / denom;
			if (along >= 0.0 && along <= 1.0)
				return along;
		}
		return 1.0;
	}

	/**
	 * Geometry-only legality (no player crash check). The interval scan is
	 * scaled by move length: ~2 samples per unit of euclidean distance. This
	 * keeps cost low for short moves while still catching cases where the line
	 * dips outside the polygon between two border vertices (e.g. tangent moves
	 * across an inside corner of the corridor).
	 */
	boolean isMoveLegalGeometry(final int x1, final int y1, final int x2, final int y2) {
		// perf_legality: the rollouts' referee (evaluateMove) asks the same edges
		// again and again; the predicate is pure, so this game keeps its verdicts.
		final GeometryMemo memo = geometryMemo;
		final int cell = memo == null ? -1 : memo.cell(this, x1, y1, x2, y2);
		if (cell < 0)
			return isMoveLegalGeometryExact(x1, y1, x2, y2);
		final int edge = GeometryMemo.edge(x2 - x1, y2 - y1);
		final int known = memo.get(cell, edge);
		if (known != GeometryMemo.UNKNOWN)
			return known == GeometryMemo.LEGAL;
		final boolean legal = isMoveLegalGeometryExact(x1, y1, x2, y2);
		memo.put(cell, edge, legal);
		return legal;
	}

	/** The exact predicate {@link #isMoveLegalGeometry} memoizes. */
	private boolean isMoveLegalGeometryExact(final int x1, final int y1, final int x2, final int y2) {
		if (fastLegal(x1, y1, x2, y2) || fastLegalSub(x1, y1, x2, y2))
			return true;
		if (!containsTrackOrStart(x2, y2))
			return false;
		final long dxi = (long) x2 - x1, dyi = (long) y2 - y1;
		final int n = Math.max(2, (int) Math.min(Integer.MAX_VALUE, Math.ceil(Math.hypot(dxi, dyi) * 2)));
		final double dx = (double) dxi / n;
		final double dy = (double) dyi / n;
		for (int j = 1; j < n; j++) {
			final double cx = x1 + j * dx;
			final double cy = y1 + j * dy;
			if (!containsTrackOrStart(cx, cy))
				return false;
		}
		final int[] from = {x1, y1 };
		final int[] to = {x2, y2 };
		// Multi-lap: the blue closing segments are VISUAL -- the containment
		// polygon already seals the boundary gaps physically (its closing edge
		// spans them, and interior sampling catches any excursion), and a
		// physical closure check strangles narrow S/F corridors: approach
		// edges in a 3-wide gate clip the flanking stubs, emptying the maps
		// and blocking real cars alike (monaco alive=1390 of 400k).
		return !TrackGeometry.segmentCrossesPath(from, to, track.getLeft()) && !TrackGeometry.segmentCrossesPath(from, to, track.getRight());
	}

	/** perf_legality: this game's verdicts of the exact predicate, from the
	 *  geometry build on; null before it (a hand-built game always computes). */
	private GeometryMemo geometryMemo;

	/** perf_legality: two bits per edge from an in-board cell with at most
	 *  AI_MAX_SPEED per axis, one page per origin cell, allocated on first use.
	 *  Never persisted and never shared between games: every verdict in it is
	 *  one this game's predicate returned, and it answers only while the inputs
	 *  the predicate reads are the very objects it was built for -- the areas,
	 *  both rasters, the track and the sizes of its borders. Concurrent writers
	 *  can only erase a verdict, never invent one: a word is rewritten from a
	 *  read of itself, whose fields are all unknown or exact. */
	static final class GeometryMemo {
		static final int UNKNOWN = 0;
		static final int ILLEGAL = 1;
		static final int LEGAL = 2;
		private static final int SPAN = 2 * AI_MAX_SPEED + 1;
		private static final int PAGE_WORDS = (SPAN * SPAN + 15) >>> 4;
		private final Area trackA, startZoneA;
		private final Track track;
		private final byte[] unit, sub;
		private final int leftSize, rightSize, width, height;
		private final int[][] pages;

		GeometryMemo(final RaceGame game) {
			trackA = game.trackA;
			startZoneA = game.startZoneA;
			track = game.track;
			unit = game.legalRaster;
			sub = game.subRaster;
			leftSize = track.getLeft().size();
			rightSize = track.getRight().size();
			width = game.gameCols + 1;
			height = game.gameRows + 1;
			pages = new int[width * height][];
		}

		/** The page of this edge, or -1: outside the memo, or the game's
		 *  geometry is no longer the one memoized. */
		int cell(final RaceGame game, final int x1, final int y1, final int x2, final int y2) {
			final int dx = x2 - x1, dy = y2 - y1;
			if (x1 < 0 || y1 < 0 || x1 >= width || y1 >= height
					|| dx < -AI_MAX_SPEED || dx > AI_MAX_SPEED || dy < -AI_MAX_SPEED || dy > AI_MAX_SPEED
					|| game.trackA != trackA || game.startZoneA != startZoneA || game.track != track
					|| game.legalRaster != unit || game.subRaster != sub
					|| track.getLeft().size() != leftSize || track.getRight().size() != rightSize)
				return -1;
			return x1 * height + y1;
		}

		static int edge(final int dx, final int dy) {
			return (dx + AI_MAX_SPEED) * SPAN + dy + AI_MAX_SPEED;
		}

		int get(final int cell, final int edge) {
			final int[] page = pages[cell];
			return page == null ? UNKNOWN : page[edge >>> 4] >>> ((edge & 15) << 1) & 3;
		}

		void put(final int cell, final int edge, final boolean legal) {
			int[] page = pages[cell];
			if (page == null) {
				synchronized (this) {
					page = pages[cell];
					if (page == null) {
						page = new int[PAGE_WORDS];
						pages[cell] = page;
					}
				}
			}
			final int shift = (edge & 15) << 1;
			final int word = edge >>> 4;
			page[word] = page[word] & ~(3 << shift) | (legal ? LEGAL : ILLEGAL) << shift;
		}
	}

	/** Every board the size sanitiser admits (500 x 500 cells, speed 12): 157M
	 *  edges at two bits, 37 MiB a plane and 75 MiB with the finish verdicts.
	 *  The old 64M cap sent the Nordschleife (126M)
	 *  to the synchronised, unbounded fallback map, which every preparation
	 *  thread then shared through one lock (review, 2026-09-28). Same verdicts. */
	static final long DENSE_EDGE_MAX_ENTRIES = 501L * 501 * (2 * RaceGame.AI_MAX_SPEED + 1) * (2 * RaceGame.AI_MAX_SPEED + 1);

	/** The browser starts a new JVM for every race: there the table of checked moves is
	 *  loaded and saved in an interactive race too (BrowserBridge sets this). */
	boolean keepsMoveTable;

	DenseEdgeLegalCache moveTable() {
		return denseEdgeLegalCache;
	}

	void saveMoveTable() {
		final DenseEdgeLegalCache table = denseEdgeLegalCache;
		if (table != null)
			table.saveIfDirty();
	}

	/** Primitive cache for geometry edges. Reachability is the dominant writer,
	 *  but auto-mode games with identical geometry share the table, so its
	 *  representation must also tolerate unsynchronised concurrent writers. */
	private DenseEdgeLegalCache denseEdgeLegalCache;
	private EdgeLegalCache edgeLegalCache;

	/** Both preparation workers may initialize this fallback. Publish it under
	 * the same monitor; the cache itself serializes table reads and resizing. */
	private synchronized EdgeLegalCache fallbackEdgeLegalCache() {
		EdgeLegalCache cache = edgeLegalCache;
		if (cache == null) {
			cache = new EdgeLegalCache(1 << 16);
			edgeLegalCache = cache;
		}
		return cache;
	}

	/** Round 276: the world the AI models -- true while the deciding car has not
	 *  passed its first checkpoint (every car on the track with the grid), false
	 *  after (every car on the track without it). Set by RaceAi at the top of
	 *  each decision; the referee never reads it. */
	volatile boolean aiGridLegal = true;
	private volatile boolean pocketReady;
	private java.awt.geom.Rectangle2D pocketBounds;

	/** Is the grid legal ground for this car: it has never left it and stands in it. */
	boolean gridLegalFor(final Player player) {
		final int[] p = player.getPosition();
		return !player.hasLeftGrid() && startZoneA != null && startZoneA.contains(p[0], p[1]);
	}

	/** The start zone outside the corridor, as a bounding box; null when the
	 *  grid lies inside the track (most courses). */
	private java.awt.geom.Rectangle2D pocketBounds() {
		if (!pocketReady) {
			synchronized (this) {
				if (!pocketReady) {
					java.awt.geom.Rectangle2D bounds = null;
					if (startZoneA != null && trackA != null) {
						final Area pocket = new Area(startZoneA);
						pocket.subtract(trackA);
						if (!pocket.isEmpty())
							bounds = pocket.getBounds2D();
					}
					pocketBounds = bounds;
					pocketReady = true;
				}
			}
		}
		return pocketBounds;
	}

	/** perf_pocket: exact subcell verdicts for {@link #inPocket}, for the
	 *  (startZoneA, trackA) pair they were built from; built on the first
	 *  pocket probe and again whenever either field holds another Area. */
	private volatile PocketCells pocketCells;
	private final Object pocketCellsLock = new Object();

	private PocketCells pocketCells(final Area zone, final Area corridor) {
		PocketCells cells = pocketCells;
		if (cells != null && cells.zone == zone && cells.track == corridor)
			return cells;
		synchronized (pocketCellsLock) {
			cells = pocketCells;
			if (cells == null || cells.zone != zone || cells.track != corridor) {
				cells = PocketCells.build(zone, corridor);
				pocketCells = cells;
			}
			return cells;
		}
	}

	/** startZoneA.contains(x, y) && !trackA.contains(x, y), the same verdict for
	 *  every point (perf_pocket): proven subcells answer from the table, the
	 *  rest run the exact tests, the corridor's memoised per thread. */
	private boolean inPocket(final double x, final double y) {
		final Area zone = startZoneA, corridor = trackA;
		if (zone == null || corridor == null)
			return zone.contains(x, y) && !corridor.contains(x, y);
		final PocketCells cells = pocketCells(zone, corridor);
		switch (cells.state(x, y)) {
			case PocketCells.OUT:
				return false;
			case PocketCells.IN:
				return true;
			case PocketCells.ZONE_IN:
				return !cells.trackContains(x, y);
			case PocketCells.TRACK_OUT:
				return zone.contains(x, y);
			default:
				return zone.contains(x, y) && !cells.trackContains(x, y);
		}
	}

	/** Does this move's path touch the pocket? The legality scan's probes: both
	 *  ends and ~2 samples per unit of length; a finishing move only up to its
	 *  crossing, where the finish exemption begins. */
	boolean touchesPocket(final int x1, final int y1, final int x2, final int y2, final boolean finishing) {
		final java.awt.geom.Rectangle2D b = pocketBounds();
		if (b == null || Math.max(x1, x2) < b.getMinX() - 1 || Math.min(x1, x2) > b.getMaxX() + 1
				|| Math.max(y1, y2) < b.getMinY() - 1 || Math.min(y1, y2) > b.getMaxY() + 1)
			return false;
		final double u = finishing ? finishCrossingFraction(x1, y1, x2, y2) : 1.0;
		if (inPocket(x1, y1) || u >= 1.0 && inPocket(x2, y2))
			return true;
		final long dxi = (long) x2 - x1, dyi = (long) y2 - y1;
		final int n = Math.max(2, (int) Math.min(Integer.MAX_VALUE, Math.ceil(Math.hypot(dxi, dyi) * 2)));
		for (int j = 1; j < n; j++) {
			final double c = (double) j / n;
			if (c >= u)
				break;
			if (inPocket(x1 + c * dxi, y1 + c * dyi))
				return true;
		}
		return false;
	}

	/** Legality in the world the AI models (aiGridLegal): the grid-legal cached
	 *  geometry, plus the pocket test once the deciding car is past CP1. */
	boolean aiMoveLegal(final int x1, final int y1, final int x2, final int y2) {
		return isMoveLegalGeometryCached(x1, y1, x2, y2)
				&& (aiGridLegal || !touchesPocket(x1, y1, x2, y2, false));
	}

	boolean isMoveLegalGeometryCached(final int x1, final int y1, final int x2, final int y2) {
		final DenseEdgeLegalCache dense = denseEdgeLegalCache;
		final int denseIndex = dense == null ? -1 : dense.index(x1, y1, x2, y2);
		if (denseIndex >= 0) {
			final int cached = dense.get(denseIndex);
			if (cached == DenseEdgeLegalCache.LEGAL)
				return true;
			if (cached == DenseEdgeLegalCache.ILLEGAL)
				return false;
			final boolean legal = isMoveLegalGeometryExact(x1, y1, x2, y2);
			dense.put(denseIndex, legal);
			return legal;
		}
		final long packed = ((long) x1 & 0xFFFF) << 48 | ((long) y1 & 0xFFFF) << 32
				| ((long) x2 & 0xFFFF) << 16 | (long) y2 & 0xFFFF;
		final long key = mixEdgeKey(packed);
		final EdgeLegalCache fallback = fallbackEdgeLegalCache();
		final byte cached = fallback.get(key);
		if (cached != 0)
			return cached == EdgeLegalCache.TRUE;
		final boolean legal = isMoveLegalGeometryExact(x1, y1, x2, y2);
		fallback.put(key, legal);
		return legal;
	}

	/** Direct cache for in-grid, bounded-delta edges. Round 182: packed as
	 *  two-bit verdict states instead of one byte per
	 *  edge -- the 14MB byte table made nearly every sim lookup a DRAM miss
	 *  (33.7%% of all samples); at 3.6MB the table is L3-resident. Same
	 *  predicate and fill order. Plain int array-element loads and stores are
	 *  tear-free; a stale concurrent update can only erase a verdict to UNKNOWN,
	 *  causing benign recomputation instead of manufacturing a false result.
 *  Round 189: geometry-keyed tables persist beside the reach cache, so
 *  later processes load verdicts instead of re-running AWT geometry. */
	static final class DenseEdgeLegalCache {
		static final int UNKNOWN = 0;
		static final int ILLEGAL = 1;
		static final int LEGAL = 2;
		private static final int DELTA_SPAN = 2 * AI_MAX_SPEED + 1;
		private static final int DELTAS = DELTA_SPAN * DELTA_SPAN;
		private static final java.util.LinkedHashMap<String, DenseEdgeLegalCache> SHARED =
				new java.util.LinkedHashMap<>(16, 0.75f, true);
		private static long sharedEntries;

		final int width;
		final int height;
		final int entries;
		final int[] states;
		/** Finish-crossing verdicts are separate from legality so the hot legality
		 * table stays at two bits/edge and remains cache-friendly. Allocated lazily
		 * because point-to-point and setup-only games may never ask for them. */
		private volatile int[] finishStates;
		private java.nio.file.Path persistPath;
		private boolean dirty;
		/** Where a table may come from when none is saved here, by its file's name:
		 *  the browser page ships its courses' tables (BrowserBridge). */
		static volatile java.util.function.Function<String, byte[]> shippedTables;

		private DenseEdgeLegalCache(final int width, final int height,
				final int entries) {
			this.width = width;
			this.height = height;
			this.entries = entries;
			states = new int[(entries + 15) >>> 4];
		}

		/** Pool weight: the legality plane and the finish plane. */
		private long poolCells() {
			return 2L * entries;
		}

		int get(final int index) {
			final int shift = (index & 15) << 1;
			return states[index >>> 4] >>> shift & 3;
		}

		void put(final int index, final boolean legal) {
			final int shift = (index & 15) << 1;
			final int mask = 3 << shift;
			final int word = index >>> 4;
			states[word] = states[word] & ~mask | (legal ? LEGAL : ILLEGAL) << shift;
			dirty = true;
		}

		int getFinish(final int index) {
			final int[] table = finishStates;
			if (table == null) return UNKNOWN;
			final int shift = (index & 15) << 1;
			return table[index >>> 4] >>> shift & 3;
		}

		void putFinish(final int index, final boolean finishes) {
			int[] table = finishStates;
			if (table == null) {
				synchronized (this) {
					table = finishStates;
					if (table == null) {
						table = new int[states.length];
						finishStates = table;
					}
				}
			}
			final int shift = (index & 15) << 1;
			final int mask = 3 << shift;
			final int word = index >>> 4;
			// As with legality, a stale concurrent write can at worst erase another
			// cached verdict and force a recomputation; it cannot invent one.
			table[word] = table[word] & ~mask | (finishes ? LEGAL : ILLEGAL) << shift;
		}

		static DenseEdgeLegalCache create(final int width, final int height,
				final long maxEntries) {
			final long entries = (long) width * height * DELTAS;
			if (width <= 0 || height <= 0 || entries <= 0 || entries > maxEntries
					|| entries > Integer.MAX_VALUE)
				return null;
			return new DenseEdgeLegalCache(width, height, (int) entries);
		}

		/** Reuse an exact table for the same immutable track geometry. The pool
		 * is access-ordered and measured in 2-bit cells over BOTH planes: the
		 * legality entries and the finish verdicts every race fills, which the
		 * count used to leave out, retaining twice the cap (review, 2026-09-27).
		 * A table larger than the pool cap remains private. */
		static synchronized DenseEdgeLegalCache shared(final String key,
				final int width, final int height, final long maxEntries,
				final long maxPoolEntries) {
			if (key == null)
				return create(width, height, maxEntries);
			final DenseEdgeLegalCache existing = SHARED.get(key);
			if (existing != null && existing.width == width && existing.height == height)
				return existing;
			if (existing != null) {
				SHARED.remove(key);
				sharedEntries -= existing.poolCells();
			}
			final DenseEdgeLegalCache created = create(width, height, maxEntries);
			if (created == null)
				return null;
			created.persistPath = java.nio.file.Path.of(key + ".edges");
			created.tryLoadPersisted();
			if (created.poolCells() > maxPoolEntries)
				return created;
			while (!SHARED.isEmpty()
					&& sharedEntries + created.poolCells() > maxPoolEntries) {
				final java.util.Iterator<java.util.Map.Entry<String, DenseEdgeLegalCache>> it =
						SHARED.entrySet().iterator();
				final DenseEdgeLegalCache evicted = it.next().getValue();
				it.remove();
				sharedEntries -= evicted.poolCells();
			}
			SHARED.put(key, created);
			sharedEntries += created.poolCells();
			return created;
		}

		/** Round 189: load the persisted verdict table (<geometry-key>.edges).
		 *  Verdicts are identical whether computed or loaded; any size, header
		 *  or CRC mismatch silently leaves the table empty. */
		private void tryLoadPersisted() {
			if (persistPath == null)
				return;
			byte[] saved = null;
			try {
				saved = java.nio.file.Files.readAllBytes(persistPath);
			} catch (final IOException e) {
				// best effort: an unreadable file only costs the re-fill
			}
			final java.util.function.Function<String, byte[]> shipped = shippedTables;
			if (!adopt(saved) && shipped != null && adopt(shipped.apply(persistPath.getFileName().toString()))) {
				dirty = true; // to be saved here, whatever the race adds to it
				// A refused table costs time, never a race, so nothing else would tell: browser_e2e.py waits for this line.
				System.out.println("[edges] took the shipped table " + persistPath.getFileName());
			}
		}

		/** Take a table's bytes if they are whole and made for these dimensions. */
		private boolean adopt(final byte[] raw) {
			if (raw == null || raw.length != 16 + 4 * states.length + 4)
				return false;
			final java.nio.ByteBuffer buf = java.nio.ByteBuffer.wrap(raw);
			if (buf.getInt() != 0x45443139 || buf.getInt() != width
					|| buf.getInt() != height || buf.getInt() != entries)
				return false;
			final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
			crc.update(raw, 16, 4 * states.length);
			if ((int) crc.getValue()
					!= java.nio.ByteBuffer.wrap(raw, raw.length - 4, 4).getInt())
				return false;
			buf.asIntBuffer().get(states, 0, states.length);
			return true;
		}

		/** Best-effort atomic save; a failure only costs the next process its
		 *  re-fill. Concurrent savers publish whole tables via rename, and all
		 *  writers hold identical verdicts, so last-writer-wins is benign. */
		void saveIfDirty() {
			if (persistPath == null || !dirty)
				return;
			dirty = false;
			final byte[] raw = bytes();
			try {
				TrackIO.writeAtomically(persistPath, out -> out.write(raw));
			} catch (final IOException | RuntimeException e) { // best effort, like every cache write
				System.err.println("[edges] cache write failed: " + e);
			}
		}

		/** The table as its file holds it: a header, two bits a move, a checksum. */
		byte[] bytes() {
			final byte[] raw = new byte[16 + 4 * states.length + 4];
			final java.nio.ByteBuffer buf = java.nio.ByteBuffer.wrap(raw);
			buf.putInt(0x45443139).putInt(width).putInt(height).putInt(entries);
			buf.asIntBuffer().put(states, 0, states.length);
			final java.util.zip.CRC32 crc = new java.util.zip.CRC32();
			crc.update(raw, 16, 4 * states.length);
			java.nio.ByteBuffer.wrap(raw, raw.length - 4, 4).putInt((int) crc.getValue());
			return raw;
		}

		int index(final int x1, final int y1, final int x2, final int y2) {
			final int dx = x2 - x1, dy = y2 - y1;
			if (x1 < 0 || y1 < 0 || x1 >= width || y1 >= height
					|| dx < -AI_MAX_SPEED || dx > AI_MAX_SPEED
					|| dy < -AI_MAX_SPEED || dy > AI_MAX_SPEED)
				return -1;
			return ((x1 * height + y1) * DELTA_SPAN + dx + AI_MAX_SPEED)
					* DELTA_SPAN + dy + AI_MAX_SPEED;
		}
	}

	/** Open-addressed long-to-boolean map. A separate state byte means every
	 *  64-bit key, including zero, is representable. Keys arrive already mixed,
	 *  so their low bits can select the initial slot directly. */
	// Keys, states, mask and size form one mutable table. Lock reads as well
	// as writes: publishing a resized array alone cannot protect a probe that
	// is in flight. Duplicate misses may compute the same immutable verdict
	// outside the lock, but a reader must never observe a partial insertion.
	static final class EdgeLegalCache {
		static final byte FALSE = 1;
		static final byte TRUE = 2;

		private long[] keys;
		private int mask;
		private int resizeAt;
		private int size;
		private byte[] states;

		EdgeLegalCache(final int initialCapacity) {
			if (initialCapacity < 1 || initialCapacity > 1 << 30)
				throw new IllegalArgumentException("invalid cache capacity");
			int capacity = 4;
			while (capacity < initialCapacity)
				capacity <<= 1;
			allocate(capacity);
		}

		synchronized byte get(final long key) {
			int slot = (int) key & mask;
			while (states[slot] != 0) {
				if (keys[slot] == key)
					return states[slot];
				slot = slot + 1 & mask;
			}
			return 0;
		}

		synchronized void put(final long key, final boolean value) {
			if (size >= resizeAt)
				grow();
			int slot = (int) key & mask;
			while (states[slot] != 0) {
				if (keys[slot] == key) {
					states[slot] = value ? TRUE : FALSE;
					return;
				}
				slot = slot + 1 & mask;
			}
			keys[slot] = key;
			states[slot] = value ? TRUE : FALSE;
			size++;
		}

		private void allocate(final int capacity) {
			final long[] newKeys = new long[capacity];
			final byte[] newStates = new byte[capacity];
			keys = newKeys;
			states = newStates;
			mask = capacity - 1;
			resizeAt = capacity - capacity / 3;
		}

		private void grow() {
			if (keys.length == 1 << 30)
				throw new IllegalStateException("geometry cache is too large");
			final long[] oldKeys = keys;
			final byte[] oldStates = states;
			allocate(keys.length << 1);
			size = 0;
			for (int i = 0; i < oldStates.length; i++) {
				if (oldStates[i] == 0)
					continue;
				int slot = (int) oldKeys[i] & mask;
				while (states[slot] != 0)
					slot = slot + 1 & mask;
				keys[slot] = oldKeys[i];
				states[slot] = oldStates[i];
				size++;
			}
		}
	}

	/** Primitive exact-double-pair to boolean cache for the residual legality
	 * scan. Different edges repeatedly probe the same rational points; keeping
	 * both coordinate bit patterns avoids the collision risk of compressing a
	 * 128-bit identity into one key while retaining allocation-free lookup. */
	static final class PointContainmentCache {
		static final byte FALSE = 1;
		static final byte TRUE = 2;

		private long[] xKeys;
		private long[] yKeys;
		private int mask;
		private int resizeAt;
		private int size;
		private byte[] states;

		PointContainmentCache(final int initialCapacity) {
			if (initialCapacity < 1 || initialCapacity > 1 << 30)
				throw new IllegalArgumentException("invalid cache capacity");
			int capacity = 4;
			while (capacity < initialCapacity)
				capacity <<= 1;
			allocate(capacity);
		}

		byte get(final long xKey, final long yKey) {
			int slot = (int) pointHash(xKey, yKey) & mask;
			while (states[slot] != 0) {
				if (xKeys[slot] == xKey && yKeys[slot] == yKey)
					return states[slot];
				slot = slot + 1 & mask;
			}
			return 0;
		}

		void put(final long xKey, final long yKey, final boolean value) {
			if (size >= resizeAt)
				grow();
			int slot = (int) pointHash(xKey, yKey) & mask;
			while (states[slot] != 0) {
				if (xKeys[slot] == xKey && yKeys[slot] == yKey) {
					states[slot] = value ? TRUE : FALSE;
					return;
				}
				slot = slot + 1 & mask;
			}
			xKeys[slot] = xKey;
			yKeys[slot] = yKey;
			states[slot] = value ? TRUE : FALSE;
			size++;
		}

		private void allocate(final int capacity) {
			xKeys = new long[capacity];
			yKeys = new long[capacity];
			states = new byte[capacity];
			mask = capacity - 1;
			resizeAt = capacity - capacity / 3;
		}

		private void grow() {
			if (xKeys.length == 1 << 30)
				throw new IllegalStateException("point cache is too large");
			final long[] oldX = xKeys;
			final long[] oldY = yKeys;
			final byte[] oldStates = states;
			allocate(xKeys.length << 1);
			size = 0;
			for (int i = 0; i < oldStates.length; i++) {
				if (oldStates[i] == 0)
					continue;
				int slot = (int) pointHash(oldX[i], oldY[i]) & mask;
				while (states[slot] != 0)
					slot = slot + 1 & mask;
				xKeys[slot] = oldX[i];
			yKeys[slot] = oldY[i];
				states[slot] = oldStates[i];
				size++;
			}
		}
	}

	private static long pointHash(final long xKey, final long yKey) {
		return mixEdgeKey(xKey ^ Long.rotateLeft(yKey, 29));
	}

	/** Bijective SplitMix64 finalizer. Packed nearby endpoints have strongly
	 *  structured low bits, which would create long probe clusters in the
	 *  primitive table. One-to-one mixing spreads them without changing cache
	 *  identity or introducing collisions. */
	private static long mixEdgeKey(long key) {
		key = (key ^ (key >>> 30)) * 0xbf58476d1ce4e5b9L;
		key = (key ^ (key >>> 27)) * 0x94d049bb133111ebL;
		return key ^ (key >>> 31);
	}


	/** Round 214: exact distance-to-finish for a car with the track to itself.
	 *  Built once per (geometry, laps) and shared by every race in this JVM;
	 *  null when the board is too large for the budget. */
	private static final long OPTIMAL_MEMO_MAX_BYTES = 768L << 20;
	private static final int OPTIMAL_MEMO_MAX_ENTRIES = 16;
	private static final java.util.LinkedHashMap<String, OptimalPotential> OPTIMAL_MEMO =
			new java.util.LinkedHashMap<>(16, 0.75f, true);
	private static long optimalMemoBytes;
	/** The historical upper bound remains, but construction now also respects
	 *  current free heap and includes its pending-state FIFO in the budget. */
	private static final long OPTIMAL_BUDGET_BYTES = 1536L << 20;
	private OptimalPotential optimalPotential;
	private final Object optimalPotentialLock = new Object();
	private boolean optimalPotentialStarted;
	private boolean optimalPotentialReady;
	private Throwable optimalPotentialFailure;
	private volatile Thread optimalWorker;
	/** Restart cancels this game's map preparation (owner, 2026-09-27): the
	 *  long builds call {@link #checkPreparation} every
	 *  PREPARATION_POLL_MASK + 1 steps and abandon the work. Nothing partial is
	 *  published: every memo and cache write follows a completed build. */
	private volatile boolean preparationCancelled;
	static final int PREPARATION_POLL_MASK = 0xFFFF;

	boolean isPreparationCancelled() {
		return preparationCancelled;
	}

	/** Throws once this game's preparation has been cancelled. */
	void checkPreparation() {
		if (preparationCancelled)
			throw new java.util.concurrent.CancellationException("track preparation cancelled");
	}

	/** Cancel this game's map preparation and wait up to {@code millis} for its
	 *  threads to stop, so a replacement game does not prepare beside them. */
	void cancelPreparation(final long millis) {
		preparationCancelled = true;
		// The caller's own point memo (the event thread's, for a restart) is this
		// game's too, and nothing else would drop it (review, 2026-09-29).
		clearPointContainmentCacheForCurrentThread();
		final long deadline = System.nanoTime() + millis * 1_000_000L;
		for (final Thread thread : new Thread[]{reach.preparationThread(), optimalWorker}) {
			final long left = (deadline - System.nanoTime()) / 1_000_000L;
			if (thread == null || left <= 0)
				continue;
			try {
				thread.join(left);
			} catch (final InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}
		releasePreparedMaps();
	}

	/** Drop the maps too: a finished game object can outlive its race (its
	 *  disposed window, a pending callback), and at a small heap its partial
	 *  maps starve the replacement game. Shared memo copies stay. A thread that
	 *  outlived the cancel's join runs this again when it ends: it may have
	 *  attached maps after the first release (review, 2026-09-28). */
	void releasePreparedMaps() {
		reach.releaseMaps();
		denseEdgeLegalCache = null;
		crossingCells = null;
		synchronized (this) {
			edgeLegalCache = null;
		}
		startPotential = null;
		synchronized (optimalPotentialLock) {
			optimalPotential = null;
		}
	}

	private static long optimalMemoLimit() {
		final long adaptive = Math.min(OPTIMAL_MEMO_MAX_BYTES, Math.max(32L << 20, Runtime.getRuntime().maxMemory() / 4));
		final long configured = Long.getLong("tr.optimalMemoBytes", adaptive);
		return Math.max(0, Math.min(OPTIMAL_MEMO_MAX_BYTES, configured));
	}

	private static void cacheOptimal(final String key, final OptimalPotential map) {
		if (key == null || map == null || map.retainedBytes() > optimalMemoLimit()) return;
		synchronized (OPTIMAL_MEMO) {
			final OptimalPotential old = OPTIMAL_MEMO.remove(key);
			if (old != null) optimalMemoBytes -= old.retainedBytes();
			while (!OPTIMAL_MEMO.isEmpty() && (OPTIMAL_MEMO.size() >= OPTIMAL_MEMO_MAX_ENTRIES
					|| optimalMemoBytes + map.retainedBytes() > optimalMemoLimit())) {
				final java.util.Iterator<java.util.Map.Entry<String, OptimalPotential>> it = OPTIMAL_MEMO.entrySet().iterator();
				final OptimalPotential evicted = it.next().getValue(); it.remove(); optimalMemoBytes -= evicted.retainedBytes();
			}
			OPTIMAL_MEMO.put(key, map); optimalMemoBytes += map.retainedBytes();
		}
	}

	static void clearOptimalMemoForTests() { synchronized (OPTIMAL_MEMO) { OPTIMAL_MEMO.clear(); optimalMemoBytes = 0; } }
	static long optimalMemoBytesForTests() { synchronized (OPTIMAL_MEMO) { return optimalMemoBytes; } }

	private static final long OPTIMAL_FRONTIER_BUDGET_BYTES = 64L << 20;

	/** Deterministic per heap size: GC timing must never decide whether an exact
	 * map exists, because that would change AI choices between identical races.
	 * Keep the historical 1.5-GiB retained-map limit and reserve separate room
	 * for the bounded FIFO plus the rest of the game. */
	private static long optimalDistanceBudget() {
		return Math.max(0, Math.min(OPTIMAL_BUDGET_BYTES,
				Long.getLong("tr.optimalBuildBytes", OPTIMAL_BUDGET_BYTES)));
	}

	private static long optimalTotalBuildBudget(final long distanceBytes) {
		if (distanceBytes < 0 || distanceBytes == Long.MAX_VALUE
				|| distanceBytes > Long.MAX_VALUE - OPTIMAL_FRONTIER_BUDGET_BYTES) return 0;
		final long heap = Runtime.getRuntime().maxMemory();
		final long reserve = Math.max(512L << 20, heap / 4);
		final long usable = Math.max(0, heap - reserve);
		return Math.min(usable, distanceBytes + OPTIMAL_FRONTIER_BUDGET_BYTES);
	}

	private OptimalPotential computeOptimalPotentialNow() {
		if (lapGates == null) return null;
		final String key = reach.geometryCacheKey() + "-laps" + totalLaps + "-gates" + lapIdentity();
		OptimalPotential prepared;
		synchronized (OPTIMAL_MEMO) { prepared = OPTIMAL_MEMO.get(key); }
		if (prepared != null) return prepared;
		final long t0 = System.nanoTime();
		final long distanceBudget = optimalDistanceBudget();
		final long distanceBytes = OptimalPotential.estimatedDistanceBytes(this, totalLaps);
		final long totalBudget = optimalTotalBuildBudget(distanceBytes);
		// Over the distance cap the potential is never built, at any heap (the
		// Nordschleife); short of heap the champion races demoted, which the fleet
		// runner refuses -- so the log says which (review, 2026-09-27).
		final boolean capped = distanceBudget <= 0 || distanceBytes > distanceBudget;
		// build refuses a frontier under 1024 ints. Past that, a null is the
		// frontier running out: of its own 64 MiB -- which more heap does not
		// cure -- or of less, when the heap cut the total budget short of the
		// distance map plus that frontier (review, 2026-09-29).
		final boolean shortOfHeap = totalBudget < distanceBytes + 1024L * Integer.BYTES;
		prepared = capped || shortOfHeap
				? null : OptimalPotential.build(this, totalLaps, distanceBudget, totalBudget);
		final boolean heapCutFrontier = totalBudget < distanceBytes + OPTIMAL_FRONTIER_BUDGET_BYTES;
		cacheOptimal(key, prepared);
		if (autoMode)
			System.out.printf("[optimal] potential %s in %.1fs (distance %.0f MiB, total %.0f MiB)%n",
					prepared != null ? "built" : capped ? "SKIPPED (over the distance cap)"
							: shortOfHeap || heapCutFrontier ? "SKIPPED (heap too small)" : "SKIPPED (frontier budget)",
					(System.nanoTime() - t0) / 1e9, distanceBudget / (double) (1 << 20),
					totalBudget / (double) (1 << 20));
		return prepared;
	}

	private void completeOptimalPotential(final OptimalPotential prepared, final Throwable failure) {
		synchronized (optimalPotentialLock) {
			// A build that outlived a cancel's join must not attach its map again.
			optimalPotential = preparationCancelled ? null : prepared;
			optimalPotentialFailure = failure;
			optimalPotentialReady = true;
			optimalPotentialLock.notifyAll();
		}
	}

	private static void rethrowOptimalFailure(final Throwable failure) {
		if (failure instanceof RuntimeException runtimeFailure) throw runtimeFailure;
		if (failure instanceof Error errorFailure) throw errorFailure;
		if (failure != null) throw new IllegalStateException("Exact potential preparation failed", failure);
	}

	/** Exact-potential and reachability construction are independent after track
	 * geometry is frozen. Run them beside each other only when a conservative,
	 * deterministic max-heap estimate leaves the same fixed reserve used by the
	 * exact builder; current GC occupancy never influences this decision. */
	static boolean parallelPreparationFits(final long heap, final long optimalBytes, final long reachBytes) {
		if (heap <= 0 || optimalBytes < 0 || reachBytes < 0 || optimalBytes == Long.MAX_VALUE
				|| reachBytes == Long.MAX_VALUE || optimalBytes > Long.MAX_VALUE - reachBytes) return false;
		final long reserve = Math.max(512L << 20, heap / 4);
		final long usable = Math.max(0, heap - reserve);
		return optimalBytes + reachBytes <= usable;
	}

	private boolean canPrepareOptimalInParallel() {
		if (lapGates == null || !needsInformedStartMaps()) return false;
		final long distanceBytes = OptimalPotential.estimatedDistanceBytes(this, totalLaps);
		final long distanceBudget = optimalDistanceBudget();
		if (distanceBytes <= 0 || distanceBytes == Long.MAX_VALUE || distanceBytes > distanceBudget) return false;
		final long optimalBytes = distanceBytes > Long.MAX_VALUE - OPTIMAL_FRONTIER_BUDGET_BYTES
				? Long.MAX_VALUE : distanceBytes + OPTIMAL_FRONTIER_BUDGET_BYTES;
		return parallelPreparationFits(Runtime.getRuntime().maxMemory(), optimalBytes,
				reach.estimatedConcurrentPreparationBytes());
	}

	void startOptimalPotentialCompute() {
		if (dumpsReachOnly() || !canPrepareOptimalInParallel()) return;
		final Thread worker;
		synchronized (optimalPotentialLock) {
			if (optimalPotentialStarted) return;
			optimalPotentialStarted = true;
			worker = new Thread(() -> {
				OptimalPotential prepared = null;
				Throwable failure = null;
				try { prepared = computeOptimalPotentialNow(); }
				catch (final RuntimeException | Error problem) { failure = problem; }
				finally {
					clearPointContainmentCacheForCurrentThread();
					completeOptimalPotential(prepared, failure);
					// Like the reachability daemon: a worker that outlived the cancel's
					// join may have filled the fallback edge cache since its release
					// (review, 2026-09-29).
					if (isPreparationCancelled())
						releasePreparedMaps();
				}
			}, "optimal-potential-compute");
			worker.setDaemon(true);
			optimalWorker = worker;
		}
		worker.start();
	}

	OptimalPotential optimalPotential() {
		boolean buildHere = false;
		synchronized (optimalPotentialLock) {
			if (!optimalPotentialStarted) {
				optimalPotentialStarted = true;
				buildHere = true;
			}
			while (!buildHere && !optimalPotentialReady) {
				try { optimalPotentialLock.wait(); }
				catch (final InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("Interrupted while computing exact potential", e);
				}
			}
			if (!buildHere) {
				rethrowOptimalFailure(optimalPotentialFailure);
				return optimalPotential;
			}
		}
		OptimalPotential prepared = null;
		Throwable failure = null;
		try { prepared = computeOptimalPotentialNow(); }
		catch (final RuntimeException | Error problem) { failure = problem; }
		finally { completeOptimalPotential(prepared, failure); }
		rethrowOptimalFailure(failure);
		return prepared;
	}

	final Reachability reach = new Reachability(this);

	/** Perf (exact): can a crossing test answer true for ANY move from a cell?
	 *  One byte per board cell and test: UNKNOWN, CLEAR -- the test's own
	 *  predicate is false for every one of the (2 * AI_MAX_SPEED + 1)^2 moves
	 *  from that cell -- or ANY. A byte is filled by evaluating the predicate on
	 *  all of those moves with the very int arguments a query passes, so CLEAR
	 *  proves the negative of every such query: no bounding box and no rounding
	 *  argument (a nearly collinear move far beyond a non-integer gate can touch
	 *  it in floating point, and must keep doing so). Most cells have no gate
	 *  within one move, so most crossing queries cost one L1-resident byte
	 *  instead of a finish-plane cache miss or the Line2D arithmetic; the rest
	 *  run exactly as before. An instance describes the geometry objects it
	 *  records and is consulted only while they are still the game's (tests
	 *  assign gates and lines directly). Bytes and the packed run-up ints are
	 *  written racily, but every writer stores the same verdict, neither tears,
	 *  and a reader that sees UNKNOWN (or another edge) recomputes. */
	static final class CrossingCells {
		static final byte UNKNOWN = 0;
		static final byte CLEAR = 1;
		static final byte ANY = 2;
		static final int SPAN = 2 * AI_MAX_SPEED + 1;
		private static final int RUN_UP_BITS = 16;
		final int w;
		final int h;
		/** What the summaries describe: lapGates (null point to point) and its
		 *  elements, the crossing line with its forward direction, the walls. */
		final Line2D[] gates;
		final Line2D[] gateLines;
		final Line2D cross;
		final double fwdX;
		final double fwdY;
		final Track track;
		final Area trackA;
		final Area startZoneA;
		/** crossesFinishUncached, per start cell. */
		final byte[] finish;
		/** Per lap gate: Line2D.linesIntersect (touchesGate), and
		 *  gateTouchAfter from after = 0 (gateEventsOnMove). */
		final byte[][] touch;
		final byte[][] after;
		/** finishRunUpLegal per edge: edge << 2 | (legal ? 2 : 1), 0 empty. */
		final int[] runUp = new int[1 << RUN_UP_BITS];

		private CrossingCells(final RaceGame g, final int w, final int h) {
			this.w = w;
			this.h = h;
			gates = g.lapGates;
			gateLines = gates == null ? null : gates.clone();
			cross = gates != null ? g.lapCrossGate : g.finishLine;
			fwdX = gates != null ? g.lapFwdX : g.finishFwdX;
			fwdY = gates != null ? g.lapFwdY : g.finishFwdY;
			track = g.track;
			trackA = g.trackA;
			startZoneA = g.startZoneA;
			finish = new byte[w * h];
			touch = gates == null ? null : new byte[gates.length][w * h];
			after = gates == null ? null : new byte[gates.length][w * h];
		}

		/** Null for a board whose edges do not fit an int index: every test
		 *  then runs as before. */
		static CrossingCells create(final RaceGame g) {
			final long w = g.gameCols + 1L, h = g.gameRows + 1L;
			if (w <= 0 || h <= 0 || w * h * SPAN * SPAN >= 1L << 28)
				return null;
			return new CrossingCells(g, (int) w, (int) h);
		}

		/** The start cell of a move inside the summarised speed range, or -1.
		 *  With 0 <= x1 < w an int difference in range is the true one. */
		int cell(final int x1, final int y1, final int x2, final int y2) {
			final int dx = x2 - x1, dy = y2 - y1;
			if (x1 < 0 || y1 < 0 || x1 >= w || y1 >= h || dx < -AI_MAX_SPEED || dx > AI_MAX_SPEED
					|| dy < -AI_MAX_SPEED || dy > AI_MAX_SPEED)
				return -1;
			return x1 * h + y1;
		}

		static int runUpSlot(final int edge) {
			return (int) (edge * 0x9E3779B97F4A7C15L >>> 64 - RUN_UP_BITS);
		}
	}

	/** This game's crossing summaries (buildTrackGeometry), or null. */
	private CrossingCells crossingCells;

	/** Is crossesFinishUncached false for every summarised move from (x1,y1)?
	 *  Only while the summary describes the live line and direction. */
	private boolean finishCellClear(final int x1, final int y1, final int x2, final int y2) {
		final CrossingCells c = crossingCells;
		if (c == null)
			return false;
		final int cell = c.cell(x1, y1, x2, y2);
		if (cell < 0 || (lapGates != null
				? c.gates == null || c.cross != lapCrossGate || c.fwdX != lapFwdX || c.fwdY != lapFwdY
				: c.gates != null || c.cross != finishLine || c.fwdX != finishFwdX || c.fwdY != finishFwdY))
			return false;
		byte state = c.finish[cell];
		if (state == CrossingCells.UNKNOWN) {
			state = scanFinishCell(x1, y1);
			c.finish[cell] = state;
		}
		return state == CrossingCells.CLEAR;
	}

	private byte scanFinishCell(final int x1, final int y1) {
		for (int dx = -AI_MAX_SPEED; dx <= AI_MAX_SPEED; dx++)
			for (int dy = -AI_MAX_SPEED; dy <= AI_MAX_SPEED; dy++)
				if (crossesFinishUncached(x1, y1, x1 + dx, y1 + dy))
					return CrossingCells.ANY;
		return CrossingCells.CLEAR;
	}

	/** Does every summarised move from (x1,y1) miss lap gate {@code gate} --
	 *  under Line2D.linesIntersect (touch) or under gateTouchAfter from
	 *  after = 0, hence from every after >= 0 (otherwise)? Only while the
	 *  summary describes the live gate; any other call runs the old code. */
	private boolean gateCellClear(final boolean touch, final int gate, final int x1, final int y1,
			final int x2, final int y2) {
		final CrossingCells c = crossingCells;
		final Line2D[] live = lapGates;
		if (c == null || c.gateLines == null || live == null || gate < 0 || gate >= live.length
				|| gate >= c.gateLines.length)
			return false;
		final Line2D line = live[gate];
		final int cell = c.cell(x1, y1, x2, y2);
		if (line == null || line != c.gateLines[gate] || cell < 0)
			return false;
		final byte[] states = touch ? c.touch[gate] : c.after[gate];
		byte state = states[cell];
		if (state == CrossingCells.UNKNOWN) {
			state = touch ? scanTouchCell(line, x1, y1) : scanAfterCell(line, x1, y1);
			states[cell] = state;
		}
		return state == CrossingCells.CLEAR;
	}

	private static byte scanTouchCell(final Line2D line, final int x1, final int y1) {
		for (int dx = -AI_MAX_SPEED; dx <= AI_MAX_SPEED; dx++)
			for (int dy = -AI_MAX_SPEED; dy <= AI_MAX_SPEED; dy++)
				if (Line2D.linesIntersect(line.getX1(), line.getY1(), line.getX2(), line.getY2(),
						x1, y1, x1 + dx, y1 + dy))
					return CrossingCells.ANY;
		return CrossingCells.CLEAR;
	}

	private static byte scanAfterCell(final Line2D line, final int x1, final int y1) {
		for (int dx = -AI_MAX_SPEED; dx <= AI_MAX_SPEED; dx++)
			for (int dy = -AI_MAX_SPEED; dy <= AI_MAX_SPEED; dy++)
				if (!Double.isNaN(TrackGeometry.gateTouchAfter(line, x1, y1, x1 + dx, y1 + dy, 0)))
					return CrossingCells.ANY;
		return CrossingCells.CLEAR;
	}

	/** Hot integer edge path used by every solver. Finish intersection is a pure
	 * geometry predicate for a loaded course, so memoize it by the same dense
	 * edge index as legality. This removes repeated Line2D intersection work in
	 * AI rollouts without changing which crossings count. */
	boolean crossesFinish(final int x1, final int y1, final int x2, final int y2) {
		if (finishCellClear(x1, y1, x2, y2))
			return false; // perf: crossesFinishUncached is false for this move
		final DenseEdgeLegalCache dense = denseEdgeLegalCache;
		final int index = dense == null ? -1 : dense.index(x1, y1, x2, y2);
		if (index >= 0) {
			final int cached = dense.getFinish(index);
			if (cached == DenseEdgeLegalCache.LEGAL) return true;
			if (cached == DenseEdgeLegalCache.ILLEGAL) return false;
			final boolean finishes = crossesFinishUncached(x1, y1, x2, y2);
			dense.putFinish(index, finishes);
			return finishes;
		}
		return crossesFinishUncached(x1, y1, x2, y2);
	}

	/** The line the reachability BFS runs to, and the direction that counts as
	 *  forward across it, as {x1, y1, x2, y2, fwdX, fwdY}. The map is a BFS to
	 *  this line, so its disk-cache identity must cover it: two games can share
	 *  a boundary, a grid and a speed cap and still owe different maps. */
	double[] crossingIdentity() {
		final Line2D line = lapGates != null ? lapCrossGate : finishLine;
		if (line == null)
			return new double[6];
		return new double[]{line.getX1(), line.getY1(), line.getX2(), line.getY2(),
				lapGates != null ? lapFwdX : finishFwdX, lapGates != null ? lapFwdY : finishFwdY};
	}

	/** What the lap products (the gate maps and the exact potential) depend on
	 *  beyond the reachability key: every lap gate, checkpoints included, and
	 *  the crossing gate with its forward direction. It keys the in-memory
	 *  memos only (review, 2026-09-26). Production derives the gates from the
	 *  boundary, so there it never tells two games apart, but hand-built games
	 *  -- the test suites -- can share a boundary and a finish line and still
	 *  place their checkpoints differently. No disk cache holds a gate product. */
	String lapIdentity() {
		if (lapGates == null)
			return "";
		final StringBuilder s = new StringBuilder();
		for (final Line2D g : lapGates)
			s.append(g == null ? "-" : g.getX1() + "," + g.getY1() + "," + g.getX2() + "," + g.getY2()).append(';');
		if (lapCrossGate != null)
			s.append(lapCrossGate.getX1()).append(',').append(lapCrossGate.getY1()).append(',')
					.append(lapCrossGate.getX2()).append(',').append(lapCrossGate.getY2());
		return s.append(';').append(lapFwdX).append(',').append(lapFwdY).toString();
	}

	private boolean crossesFinishUncached(final double x1, final double y1, final double x2, final double y2) {
		// Multi-lap: the real line is the short boundary-gap gate -- the raw
		// endpoint segment can slice diagonally through the infield and
		// produce phantom re-crossings. laps=1 keeps exact legacy semantics.
		final Line2D line = lapGates != null ? lapCrossGate : finishLine;
		if (!Line2D.linesIntersect(line.getX1(), line.getY1(), line.getX2(), line.getY2(), x1, y1, x2, y2))
			return false;
		// Only a forward crossing counts (move heads in the racing direction).
		// A zero-length or backward move across the line is not a finish.
		if (lapGates != null)
			return (x2 - x1) * lapFwdX + (y2 - y1) * lapFwdY > 0;
		return (x2 - x1) * finishFwdX + (y2 - y1) * finishFwdY > 0;
	}

	/** The owner's rule for drawn tracks (2026-09-27): a closed loop needs
	 *  LAP_MIN_BORDER_POINTS points on each border for its checkpoints. With
	 *  fewer, computeLapGates disables laps and the race runs point to point to
	 *  the start/finish line, so a car on the grid can finish with its first
	 *  move. A border is closed when its ends lie within LAP_CLOSURE_MAX of
	 *  each other after it has run at least twice that far -- it went out and
	 *  came back; a short open border's ends are its whole length apart. */
	static boolean closedCoarseBorder(final java.util.List<int[]> border) {
		return border.size() < LAP_MIN_BORDER_POINTS && closedBorder(border);
	}

	/** Does this drawn border close on itself (see closedCoarseBorder)? */
	static boolean closedBorder(final java.util.List<int[]> border) {
		if (border.size() < 3)
			return false;
		double length = 0;
		for (int i = 1; i < border.size(); i++)
			length += Math.hypot(border.get(i)[0] - border.get(i - 1)[0], border.get(i)[1] - border.get(i - 1)[1]);
		final int[] first = border.get(0), last = border.get(border.size() - 1);
		return length >= 2 * LAP_CLOSURE_MAX
				&& Math.hypot(last[0] - first[0], last[1] - first[1]) <= LAP_CLOSURE_MAX;
	}

	/** A drawing is a loop once either border closes on itself; laps then need
	 *  both borders to end within LAP_CLOSURE_MAX of their starts, or
	 *  computeLapGates disables them and the race runs point to point to a line
	 *  beside the grid -- one move from the start (review, 2026-09-27). So they
	 *  do without LAP_MIN_BORDER_POINTS points on each border (a small inner
	 *  loop too short to close by length passed refuseCoarseLoop), and two loops
	 *  side by side have no corridor to lap (review, 2026-09-28). Returns the
	 *  refusal, or null for an acceptable drawing. */
	static String openLoopProblem(final java.util.List<int[]> left, final java.util.List<int[]> right) {
		if (!closedBorder(left) && !closedBorder(right))
			return null;
		if (left.size() < LAP_MIN_BORDER_POINTS || right.size() < LAP_MIN_BORDER_POINTS)
			return "A closed loop needs at least " + LAP_MIN_BORDER_POINTS
					+ " points on each border for its checkpoints (the " + (left.size() < right.size() ? "left" : "right")
					+ " border has " + Math.min(left.size(), right.size()) + ").";
		final double gapL = endGap(left), gapR = endGap(right);
		if (gapL > LAP_CLOSURE_MAX || gapR > LAP_CLOSURE_MAX)
			return "A closed loop needs both borders to end within " + (int) LAP_CLOSURE_MAX
					+ " cells of where they started (the " + (gapL > gapR ? "left" : "right") + " border ends "
					+ Math.round(Math.max(gapL, gapR)) + " cells away).";
		// The rings must not touch anywhere, closing walls included: one point
		// on the other ring's edge counted as inside when that edge was a left
		// or top one (Path2D's rule), so a hairpin whose closing walls met at
		// its mouth -- a course with no lap -- passed opening west or north and
		// failed opening east or south (review, 2026-09-29). Rings that do not
		// touch are nested or apart, which one point then decides.
		final java.util.List<Line2D> ringL = closedRing(left), ringR = closedRing(right);
		for (final Line2D a : ringL)
			for (final Line2D b : ringR)
				if (a.intersectsLine(b))
					return "A closed loop's borders must not touch, their closing walls included.";
		if (!ringContains(ringL, right.get(0)) && !ringContains(ringR, left.get(0)))
			return "A closed loop needs one border inside the other.";
		return null;
	}

	/** The border and the closing walls computeLapGates gives it, as segments. */
	private static java.util.List<Line2D> closedRing(final java.util.List<int[]> border) {
		final java.util.List<Line2D> ring = new java.util.ArrayList<>();
		for (int i = 1; i < border.size(); i++)
			ring.add(new Line2D.Double(border.get(i - 1)[0], border.get(i - 1)[1], border.get(i)[0], border.get(i)[1]));
		ring.addAll(java.util.Arrays.asList(extendClosure(border)));
		return ring;
	}

	/** Is p inside the polygon of a closed ring's segments? */
	private static boolean ringContains(final java.util.List<Line2D> ring, final int[] p) {
		final java.awt.geom.Path2D.Double polygon = new java.awt.geom.Path2D.Double();
		polygon.moveTo(ring.get(0).getX1(), ring.get(0).getY1());
		for (final Line2D segment : ring)
			polygon.lineTo(segment.getX2(), segment.getY2());
		polygon.closePath();
		return polygon.contains(p[0], p[1]);
	}

	private static double endGap(final java.util.List<int[]> border) {
		final int[] first = border.get(0), last = border.get(border.size() - 1);
		return Math.hypot(last[0] - first[0], last[1] - first[1]);
	}

	private boolean refuseCoarseLoop(final java.util.List<int[]> border) {
		if (!closedCoarseBorder(border))
			return false;
		dispMessage("A closed loop needs at least " + LAP_MIN_BORDER_POINTS
				+ " points on each border for its checkpoints (this border has " + border.size() + ").");
		return true;
	}

	/** Multi-lap: three short cross-track gates -- [0] the real S/F line at
	 *  the boundary gap, [1]/[2] auto checkpoints at 1/3 and 2/3 of the left
	 *  boundary (of its index space for a track file, of its length for a
	 *  drawing), each pairing a left point with its nearest right point.
	 *  Degenerate tracks disable laps instead of racing broken gates. */
	private void computeLapGates() {
		lapGates = null;
		lapCrossGate = null;
		final java.util.List<int[]> lefts = track.getLeft();
		final java.util.List<int[]> rights = track.getRight();
		if (lefts.size() < LAP_MIN_BORDER_POINTS || rights.size() < LAP_MIN_BORDER_POINTS) {
			totalLaps = 1;
			System.out.println("[laps] track boundary too coarse for gates -- laps disabled");
			return;
		}
		// A loop that cannot be closed cannot be lapped: both boundary side
		// gaps must be small enough to bridge with a closing segment.
		final int[] lLast = lefts.get(lefts.size() - 1), lFirst = lefts.get(0);
		final int[] rLast = rights.get(rights.size() - 1), rFirst = rights.get(0);
		final double gapL = Math.hypot(lLast[0] - lFirst[0], lLast[1] - lFirst[1]);
		final double gapR = Math.hypot(rLast[0] - rFirst[0], rLast[1] - rFirst[1]);
		// Real-world circuits may declare lapClosable=true in their track
		// file: their S/F straight closes the loop beyond the auto clamp.
		final boolean declared = Boolean.parseBoolean(prop.getProperty("lapClosable", "false"));
		if (!declared && (gapL > LAP_CLOSURE_MAX || gapR > LAP_CLOSURE_MAX)) {
			totalLaps = 1;
			System.out.println("[laps] boundary gap too wide to close ("
					+ Math.round(Math.max(gapL, gapR)) + " cells) -- laps disabled");
			return;
		}
		lapClosures = new Line2D[][]{extendClosure(lefts), extendClosure(rights) };
		double hx = 0, hy = 0;
		if (lefts.size() >= 2) {
			hx += lefts.get(1)[0] - lFirst[0];
			hy += lefts.get(1)[1] - lFirst[1];
		}
		if (rights.size() >= 2) {
			hx += rights.get(1)[0] - rFirst[0];
			hy += rights.get(1)[1] - rFirst[1];
		}
		final double hlen = Math.hypot(hx, hy);
		lapFwdX = hlen == 0 ? 0 : hx / hlen;
		lapFwdY = hlen == 0 ? 0 : hy / hlen;
		lapGates = new Line2D[3];
		final double[] fractions = {0.0, 1.0 / 3, 2.0 / 3 };
		// A drawing places its checkpoints by LENGTH: by index, sparse early points
		// put both on the last side, and a short run backwards and back counted as
		// a lap (the owner's choice, 2026-09-27). Track files keep their index
		// placement, so no fleet race moves.
		final boolean drawn = Boolean.parseBoolean(prop.getProperty("lastTrackDrawn", "false"));
		for (int k = 0; k < 3; k++) {
			if (drawn && k > 0) {
				final double[] lp = TrackGeometry.pointAlong(lefts, fractions[k]);
				final double[] rp = TrackGeometry.nearestOn(rights, lp[0], lp[1]);
				lapGates[k] = new Line2D.Double(lp[0], lp[1], rp[0], rp[1]);
				continue;
			}
			final int[] lp = lefts.get((int) Math.round(fractions[k] * (lefts.size() - 1)));
			int[] best = null;
			long bestD2 = Long.MAX_VALUE;
			for (final int[] rp : rights) {
				final long dx = rp[0] - lp[0], dy = rp[1] - lp[1];
				final long d2 = dx * dx + dy * dy;
				if (d2 < bestD2) {
					bestD2 = d2;
					best = rp;
				}
			}
			lapGates[k] = new Line2D.Double(lp[0], lp[1], best[0], best[1]);
		}
		final double gx1 = lapGates[0].getX1(), gy1 = lapGates[0].getY1();
		final double gx2 = lapGates[0].getX2(), gy2 = lapGates[0].getY2();
		final double glen = Math.hypot(gx2 - gx1, gy2 - gy1);
		final double shrink = glen == 0 ? 0 : Math.min(0.3 / glen, 0.45);
		lapCrossGate = new Line2D.Double(
				gx1 + (gx2 - gx1) * shrink, gy1 + (gy2 - gy1) * shrink,
				gx2 - (gx2 - gx1) * shrink, gy2 - (gy2 - gy1) * shrink);
		if (autoMode)
			System.out.println("[laps] gate geometry: S/F " + roundedText(lapGates[0])
					+ " CP1 " + roundedText(lapGates[1]) + " CP2 " + roundedText(lapGates[2]));
	}

	private static String roundedText(final Line2D gate) {
		return java.util.Arrays.toString(new int[]{(int) Math.round(gate.getX1()), (int) Math.round(gate.getY1()),
				(int) Math.round(gate.getX2()), (int) Math.round(gate.getY2()) });
	}

	/** Natural continuation closure for one boundary side: extend the final
	 *  segment's direction and the first segment's reverse direction to
	 *  their intersection, closing along the wall's own curve instead of
	 *  chord-cutting the corridor; straight fallback when degenerate. */
	private static Line2D[] extendClosure(final java.util.List<int[]> side) {
		final int[] last = side.get(side.size() - 1);
		final int[] first = side.get(0);
		if (last[0] == first[0] && last[1] == first[1])
			return new Line2D[0];
		final double gap = Math.hypot(last[0] - first[0], last[1] - first[1]);
		final int[] prevLast = side.get(side.size() - 2);
		final int[] nextFirst = side.get(1);
		final double d1x = last[0] - prevLast[0], d1y = last[1] - prevLast[1];
		final double d2x = first[0] - nextFirst[0], d2y = first[1] - nextFirst[1];
		final double det = d2x * d1y - d1x * d2y;
		if (Math.abs(det) > 1e-9) {
			final double fx = first[0] - last[0], fy = first[1] - last[1];
			final double t = (d2x * fy - d2y * fx) / det;
			final double s = (d1x * fy - d1y * fx) / det;
			final double reach = 3 * gap + 4;
			if (t > 0 && s > 0
					&& t * Math.hypot(d1x, d1y) < reach && s * Math.hypot(d2x, d2y) < reach) {
				final double mx = last[0] + t * d1x, my = last[1] + t * d1y;
				return new Line2D[]{new Line2D.Double(last[0], last[1], mx, my),
						new Line2D.Double(mx, my, first[0], first[1]) };
			}
		}
		return new Line2D[]{new Line2D.Double(last[0], last[1], first[0], first[1]) };
	}

	/**
	 * Compute the racing-direction unit vector at the finish, as the average of
	 * the last left and right border segments (which point from the track
	 * interior outward through the finish line, i.e. the way a lapping car
	 * travels). Falls back to the finish-line normal if those segments are
	 * degenerate.
	 */
	private void computeFinishForward() {
		final LinkedList<int[]> left = track.getLeft();
		final LinkedList<int[]> right = track.getRight();
		final int[] fL = left.getLast(), fR = right.getLast();
		double hx = 0, hy = 0;
		if (left.size() >= 2) {
			final int[] p = left.get(left.size() - 2);
			hx += fL[0] - p[0];
			hy += fL[1] - p[1];
		}
		if (right.size() >= 2) {
			final int[] p = right.get(right.size() - 2);
			hx += fR[0] - p[0];
			hy += fR[1] - p[1];
		}
		if (hx == 0 && hy == 0) {
			hx = -(fR[1] - fL[1]);
			hy = fR[0] - fL[0];
		}
		final double len = Math.hypot(hx, hy);
		finishFwdX = len == 0 ? 0 : hx / len;
		finishFwdY = len == 0 ? 0 : hy / len;
	}

	/** Activated when a direction button is clicked. */
	public void clickedDirection(final Direction direction) {
		if (gamestate != GameState.PLAY || players[subgamestate].isAi())
			return;
		if (isShowingPrePath != direction.ordinal()) {
			final int[] vel = players[subgamestate].getVelocity();
			isShowingPrePath = direction.ordinal();
			showPreview(players[subgamestate].getPosition(), new int[]{vel[0] + direction.dx, vel[1] + direction.dy });
			gameFrame.repaint();
			return;
		}
		executeMove(direction);
	}

	private void executeMove(final Direction d) {
		final int[] pos = players[subgamestate].getPosition();
		final int[] vel = players[subgamestate].getVelocity();
		final int[] newVel = {vel[0] + d.dx, vel[1] + d.dy };
		final int[] newPos = {pos[0] + newVel[0], pos[1] + newVel[1] };
		commitMove(pos, newVel, newPos);
		gameFrame.repaint();
		maybeAiTurn();
	}

	private void showPreview(final int[] pos, final int[] vel) {
		int vx = vel[0], vy = vel[1];
		int px = pos[0], py = pos[1];
		if (vx == 0 && vy == 0) {
			rui.setPrePath(null);
			return;
		}
		final LinkedList<int[]> prePath = new LinkedList<>();
		while (vx != 0 || vy != 0) {
			px += vx;
			py += vy;
			prePath.add(new int[]{px, py });
			if (vx > 0)
				vx--;
			else if (vx < 0)
				vx++;
			if (vy > 0)
				vy--;
			else if (vy < 0)
				vy++;
		}
		rui.setPrePath(prePath);
	}

	/** Side-effect-free referee result, shared by live play and the move oracle.
	 * Only a legal move earns checkpoint, lap or finish credit. The portion
	 * AFTER the race-ending finish remains exempt from landing/body checks. */
	static record MoveResult(boolean legal, boolean geometryLegal, boolean finishes,
			boolean lapCross, boolean passCp1, boolean passCp2, int lapAfter, int gateAfter) {}

	/** Number of ordered gate events on this segment. Shared by the referee,
	 * detached rollouts and both exact solvers. Geometric events alone do not
	 * grant credit: callers must still check continuing/terminal legality. */
	int gateEventsOnMove(final int nextGate, final int x, final int y,
			final int nx, final int ny) {
		if (lapGates == null)
			return crossesFinish(x, y, nx, ny) ? 1 : 0;
		int pending = nextGate;
		int events = 0;
		double after = 0;
		if (pending == 1) {
			if (gateCellClear(false, 1, x, y, nx, ny))
				return events; // perf: gateTouchAfter is NaN for this move
			after = TrackGeometry.gateTouchAfter(lapGates[1], x, y, nx, ny, after);
			if (Double.isNaN(after)) return events;
			pending = 2;
			events++;
		}
		if (pending == 2) {
			if (gateCellClear(false, 2, x, y, nx, ny))
				return events; // perf: NaN from after = 0, so from this after >= 0 too
			after = TrackGeometry.gateTouchAfter(lapGates[2], x, y, nx, ny, after);
			if (Double.isNaN(after)) return events;
			pending = 0;
			events++;
		}
		if (pending == 0 && crossesFinish(x, y, nx, ny)
				&& (events == 0 || !Double.isNaN(TrackGeometry.gateTouchAfter(lapCrossGate, x, y, nx, ny, after))))
			events++;
		return events;
	}

	MoveResult evaluateMove(final Player player, final int[] pos, final int[] newpos) {
		return evaluateMove(player.getLap(), player.getNextGate(), gridLegalFor(player), pos[0], pos[1],
				newpos[0], newpos[1], isCrashingPlayer(newpos[0], newpos[1], player.getNumber()));
	}

	/** The same transition on a detached board. Occupancy is supplied by that
	 * board, not read from the live players while a rollout is in progress. */
	MoveResult evaluateMove(final int lap, final int nextGate, final int x, final int y,
			final int nx, final int ny, final boolean occupied) {
		return evaluateMove(lap, nextGate, aiGridLegal, x, y, nx, ny, occupied);
	}

	/** Round 276: the same transition with the grid's legality explicit --
	 *  gridLegal false forbids any move that touches the pocket. */
	MoveResult evaluateMove(final int lap, final int nextGate, final boolean gridLegal,
			final int x, final int y, final int nx, final int ny, final boolean occupied) {
		final int pending = lapGates == null ? 0 : nextGate;
		final int events = gateEventsOnMove(pending, x, y, nx, ny);
		final int toLine = pending == 1 ? 3 : pending == 2 ? 2 : 1;
		final boolean crossing = events == toLine;
		final boolean finishing = crossing && lap + 1 >= totalLaps;
		final boolean geometryLegal = (finishing
				? finishRunUpLegal(x, y, nx, ny) : isMoveLegalGeometry(x, y, nx, ny))
				&& (gridLegal || !touchesPocket(x, y, nx, ny, finishing));
		final boolean legal = geometryLegal && (finishing || !occupied);
		if (!legal)
			return new MoveResult(false, geometryLegal, false, false, false, false, lap, nextGate);
		final boolean cp1 = lapGates != null && pending == 1 && events >= 1;
		final boolean cp2 = lapGates != null && (pending == 1 && events >= 2 || pending == 2 && events >= 1);
		final int gateAfter = finishing ? 0 : crossing ? 1 : (pending + events) % 3;
		return new MoveResult(true, true, finishing, crossing, cp1, cp2,
				lap + (crossing && !finishing ? 1 : 0), lapGates == null ? nextGate : gateAfter);
	}

	/** AI terminal shortcuts must obey the same pre-finish wall rule. */
	boolean crossesFinishLegally(final int x1, final int y1, final int x2, final int y2) {
		return crossesFinish(x1, y1, x2, y2) && aiFinishRunUpLegal(x1, y1, x2, y2);
	}

	/** Round 291 (round 286): the run-up rule in the world the AI models. Past
	 *  CP1 the referee also refuses a finish whose run-up touches the pocket;
	 *  a lone car used to crash on its winning move on fractal1 and hybrid6. */
	boolean aiFinishRunUpLegal(final int x1, final int y1, final int x2, final int y2) {
		return finishRunUpLegal(x1, y1, x2, y2) && (aiGridLegal || !touchesPocket(x1, y1, x2, y2, true));
	}

	boolean raceTurnLimitReached() {
		return lapGates != null && turnCounter > (long) totalLaps * 750 * players.length;
	}

	int turnCount() {
		return turnCounter;
	}

	void setQueryTurnCounter(final int turns) {
		if (turns < 0)
			throw new IllegalArgumentException("Query turn count must be non-negative");
		turnCounter = turns;
	}

	private void commitMove(final int[] pos, final int[] vel, final int[] newpos) {
		final Player player = players[subgamestate];
		final int[] velBefore = player.getVelocity().clone();
		final Direction d = directionOf(velBefore, vel);
		// Multi-lap runaway safety: a broken race must not grow the log to the
		// VM limit. The cap scales with the field (it counts TOTAL moves), and
		// a capped car logs TIMEOUT, not CRASH -- benchmark metrics must not
		// confuse slow traffic with wrecks.
		if (raceTurnLimitReached()) {
			retireAtTurnLimit(); // ends the race: nothing is left to undo
			return;
		}
		final MoveResult result = evaluateMove(player, pos, newpos);
		final boolean legal = result.legal();
		final boolean finishes = result.finishes();
		final boolean lapCross = result.lapCross();
		final boolean passCp1 = result.passCp1(), passCp2 = result.passCp2();
		final String cpMark = (passCp1 ? " cp1" : "") + (passCp2 ? " cp2" : "");

		if (!legal && !player.isAi()) {
			final int answer = JOptionPane.showConfirmDialog(gameFrame.getDialogParent(),
					"Going there will crash you. Do you really want to?", NAME, JOptionPane.YES_NO_OPTION);
			if (answer != JOptionPane.YES_OPTION)
				return;
		}
		if (!autoMode)
			moveHistory.push(new MoveSnapshot(this));
		// The gate credit belongs to a move that actually happens: the confirm
		// above can still abandon this one, and the snapshot has to record the
		// pre-move gate ledger so Undo can put it back.
		if (passCp1) {
			player.setNextGate(2);
			player.passGate(1);
		}
		if (passCp2) {
			player.setNextGate(0);
			player.passGate(2);
		}

		if (finishes) {
			finishedFirst++;
			dispMessage(player.getName() + " finishes on place " + finishedFirst + ".");
			logMove(player, d, velBefore, pos, vel, newpos, "FINISH place=" + finishedFirst);
			finishPlayer(player, newpos, finishedFirst);
			if (checkFinished())
				return;
		} else if (lapCross && legal) {
			final int lap = player.incrementLap();
			player.setNextGate(1);
			logMove(player, d, velBefore, pos, vel, newpos, "LAP " + lap + "/" + totalLaps);
			player.setVelocity(vel);
			player.setPosition(newpos);
			player.logPosition(newpos);
			player.passGate(0);
			redoPlayerLabels();
		} else if (!legal) {
			dispMessage(player.getName() + " crashes.");
			logMove(player, d, velBefore, pos, vel, newpos, "CRASH place=" + (players.length - finishedLast));
			finishPlayer(player, newpos, players.length - finishedLast);
			finishedLast++;
			if (checkFinished())
				return;
		} else {
			logMove(player, d, velBefore, pos, vel, newpos, "ok" + cpMark);
			player.setVelocity(vel);
			player.setPosition(newpos);
			player.logPosition(newpos);
			redoPlayerLabels();
		}
		// Round 276: the first landing outside the grid ends its legality for this car.
		if (legal && !finishes && startZoneA != null && !startZoneA.contains(newpos[0], newpos[1]))
			player.leaveGrid();
		maybeHideStartZone();
		advanceToNextPlayer();
	}

	/** A car still racing at the turn limit, and its progress: the gate events
	 *  it still owes, the turns to the next of them on the reachability maps
	 *  (unknown sorts last), and how soon it would move from this turn. */
	record Standing(Player player, int owed, int toGate, int order) {}

	/** Most progress first: fewer events owed (laps, then checkpoints), then
	 *  nearer the next one, then the car that would move sooner. */
	static final java.util.Comparator<Standing> BY_PROGRESS = java.util.Comparator
			.comparingInt(Standing::owed).thenComparingInt(Standing::toGate).thenComparingInt(Standing::order);

	/** The race turn limit ends the race for every car still racing at once,
	 *  classified by progress (the owner, 2026-09-29). They used to retire in
	 *  turn order, the first to move taking the worst place, so a car a lap
	 *  ahead could be classified behind. The retirements are logged worst
	 *  first, each taking the worst place still open as every retirement does;
	 *  the car with the most progress is the survivor, classified right after
	 *  the finishers. */
	private void retireAtTurnLimit() {
		final java.util.List<Standing> standing = new java.util.ArrayList<>();
		for (int k = 0; k < players.length; k++) {
			final Player p = players[(subgamestate + k) % players.length];
			if (p.isFinished())
				continue;
			standing.add(new Standing(p, OptimalPotential.remainingEvents(p.getNextGate(), p.getLap(), totalLaps),
					turnsToGateOrUnknown(p), k));
		}
		standing.sort(BY_PROGRESS);
		final StringBuilder ranked = new StringBuilder();
		for (final Standing s : standing)
			ranked.append(ranked.length() == 0 ? "" : ", ").append(s.player().getName());
		dispMessage("Race turn limit: the cars still racing are classified by progress (" + ranked + ").");
		final int survivors = players.length == 1 ? 0 : 1;
		for (int k = standing.size() - 1; k >= survivors; k--) {
			final Player p = standing.get(k).player();
			final int[] pos = p.getPosition().clone(), vel = p.getVelocity().clone();
			final int place = players.length - finishedLast;
			logMove(p, Direction.NONE, vel, pos, vel, pos, "TIMEOUT place=" + place);
			finishPlayer(p, pos, place);
			finishedLast++;
		}
		checkFinished();
	}

	/** Turns to the car's next gate on the reachability maps, or unknown. */
	private int turnsToGateOrUnknown(final Player p) {
		if (!reach.isReady())
			return Integer.MAX_VALUE;
		final int[] pos = p.getPosition(), vel = p.getVelocity();
		try {
			return reach.turnsToGate(p.getNextGate(), pos[0], pos[1], vel[0], vel[1]);
		} catch (final RuntimeException noMaps) { // a failed preparation: the order decides
			return Integer.MAX_VALUE;
		}
	}

	private static Direction directionOf(final int[] velBefore, final int[] velAfter) {
		final int dx = velAfter[0] - velBefore[0];
		final int dy = velAfter[1] - velBefore[1];
		for (final Direction d : DIRECTIONS)
			if (d.dx == dx && d.dy == dy)
				return d;
		return Direction.NONE;
	}

	/** Direction-free touch test against one lap gate segment. */
	boolean touchesGate(final int gate, final int x1, final int y1,
			final int x2, final int y2) {
		return lapGates != null && !gateCellClear(true, gate, x1, y1, x2, y2) // perf
				&& Line2D.linesIntersect(lapGates[gate].getX1(), lapGates[gate].getY1(),
						lapGates[gate].getX2(), lapGates[gate].getY2(), x1, y1, x2, y2);
	}

	/** The player's next required gate (0=S/F, 1=CP1, 2=CP2). */
	int nextGateOf(final int playerNum) {
		if (lapGates == null)
			return 0;
		for (final Player p : players)
			if (p.getNumber() == playerNum)
				return p.getNextGate();
		return 0;
	}

	/** The closing walls as the corridor has them: lapClosedSide joins each
	 *  side's ends through the ROUNDED midpoints and corners of its closure, so
	 *  walls drawn from the closure's rounded endpoints ran up to half a cell
	 *  off the wall a car meets (reviews, 2026-09-29). */
	private int[][] closureWalls() {
		final java.util.List<int[]> walls = new java.util.ArrayList<>();
		final java.util.List<java.util.LinkedList<int[]>> sides = java.util.List.of(track.getLeft(), track.getRight());
		for (int s = 0; s < 2; s++) {
			final java.util.LinkedList<int[]> side = sides.get(s);
			final java.util.LinkedList<int[]> ring = lapClosedSide(side, lapClosures == null ? null : lapClosures[s]);
			int[] from = side.getLast();
			for (int i = side.size(); i <= ring.size(); i++) {
				final int[] to = i < ring.size() ? ring.get(i) : side.getFirst();
				if (!java.util.Arrays.equals(from, to))
					walls.add(new int[]{from[0], from[1], to[0], to[1] });
				from = to;
			}
		}
		return walls.toArray(int[][]::new);
	}

	/** Multi-lap: the containment polygon must cover the S/F gap band, so
	 *  each boundary closes through its blue closure polyline -- the legacy
	 *  polygon's closing edge slices the corridor at the lasts and walls off
	 *  the band (monaco x1.5's 6-8 cell band was an impassable ring cut:
	 *  alive=1438 of 400k, every lap dead at the gate).*/
	private java.util.LinkedList<int[]> lapClosedSide(final java.util.LinkedList<int[]> side,
			final Line2D[] closure) {
		if (lapGates == null || closure == null || closure.length == 0)
			return side;
		final java.util.LinkedList<int[]> out = new java.util.LinkedList<>(side);
		for (final Line2D seg : closure) {
			// midpoint first: a straight single-segment closure's endpoint IS
			// the list head, and appending nothing leaves the legacy band cut
			final int[] mid = {(int) Math.round((seg.getX1() + seg.getX2()) / 2),
					(int) Math.round((seg.getY1() + seg.getY2()) / 2) };
			if (!java.util.Arrays.equals(mid, out.getLast())
					&& !java.util.Arrays.equals(mid, out.getFirst()))
				out.add(mid);
			final int[] q = {(int) Math.round(seg.getX2()), (int) Math.round(seg.getY2()) };
			if (!java.util.Arrays.equals(q, out.getLast())
					&& !java.util.Arrays.equals(q, out.getFirst()))
				out.add(q);
		}
		return out;
	}

	/** True when this player's NEXT S/F crossing ends their race. */
	boolean onFinalLap(final int playerNum) {
		for (final Player p : players)
			if (p.getNumber() == playerNum)
				return p.getLap() + 1 >= totalLaps;
		return true;
	}

	/** The starting grid is special only while someone is still on it. */
	private void maybeHideStartZone() {
		if (startZoneGone || startZoneA == null)
			return;
		for (final Player p : players) {
			final int[] pp = p.getPosition();
			if (pp[0] != Player.INIT_POS && startZoneA.contains(pp[0], pp[1]))
				return;
		}
		startZoneGone = true;
		rui.hideStartZone();
	}

	private void finishPlayer(final Player p, final int[] lastPos, final int place) {
		p.logPosition(lastPos);
		p.setVelocity(new int[]{0, 0 });
		p.setPosition(new int[]{Player.INIT_POS, Player.INIT_POS });
		p.setFinishedPlace(place);
		redoPlayerLabels();
	}

	private void advanceToNextPlayer() {
		do {
			subgamestate++;
			if (subgamestate == players.length)
				subgamestate = 0;
		} while (players[subgamestate].isFinished());
		showTurnStart();
	}

	/** The mover's turn on screen: status, controls and velocity arrow -- a
	 *  scattered start already moves (review, 2026-09-28). */
	private void showTurnStart() {
		final Player mover = players[subgamestate];
		final int[] pos = mover.getPosition(), vel = mover.getVelocity();
		gameFrame.setStatus(mover.getName() + "'s turn...");
		gameFrame.setDirectionsEnabled(!mover.isAi());
		rui.setVelVector(new int[]{pos[0] + vel[0], pos[1] + vel[1] }, subgamestate);
		rui.setPrePath(null);
		isShowingPrePath = -1;
		gameFrame.setUndoEnabled(!mover.isAi() && hasUndoableHumanMove());
	}

	private boolean hasUndoableHumanMove() {
		for (final MoveSnapshot snapshot : moveHistory)
			if (!players[snapshot.subgamestate].isAi())
				return true;
		return false;
	}

	private void maybeAiTurn() {
		if (gamestate != GameState.PLAY)
			return;
		if (!players[subgamestate].isAi())
			return;
		SwingUtilities.invokeLater(this::doAiTurn);
	}

	private void doAiTurn() {
		if (gamestate != GameState.PLAY || !players[subgamestate].isAi())
			return;
		if (!autoMode && !reach.isReady()) {
			// computeAiMove joins the background reachability BFS; polling keeps
			// the EDT painting instead of freezing the window until it finishes.
			gameFrame.setStatus("Computing track reachability...");
			final Timer poll = new Timer(150, e -> doAiTurn());
			poll.setRepeats(false);
			poll.start();
			return;
		}
		if (!autoMode) {
			// The daemon reports ready even when it failed (the pre-allocation
			// guard, an OOM); in GUI mode nothing handles an exception on the
			// EDT, so without this the AI would never move and the status
			// would say "Computing track reachability..." forever.
			try {
				reach.ensureReachabilityReady();
			} catch (final RuntimeException | Error failure) {
				stopFailedRace("Track preparation failed: " + failure);
				return;
			}
		}
		final String mover = players[subgamestate].getName();
		try {
			executeMove(ai.computeAiMove());
		} catch (final RuntimeException | Error failure) {
			// A desktop window sat in PLAY with the AI to move and nothing
			// scheduled, controls off and no word (review, 2026-09-29). Headless
			// runs exit through the uncaught-exception handler, and the browser's
			// transport reports the exception, as before.
			if (gameFrame.getDialogParent() == null)
				throw failure;
			stopFailedRace(mover + " (AI) failed: " + failure);
			return;
		}
		gameFrame.closeQueuedInput();
	}

	/** Stop a race that cannot go on: callbacks and controls first -- even an
	 *  allocation failure in the dialog must not leave it marked PLAY -- then
	 *  the reason. The status also survives without a native window. */
	private void stopFailedRace(final String message) {
		gamestate = GameState.FINISHED;
		isShowingPrePath = -1;
		gameFrame.setDirectionsEnabled(false);
		gameFrame.setUndoEnabled(false);
		gameFrame.setOkEnabled(false);
		if (rui != null) {
			rui.setVelVector(null, -1);
			rui.setPrePath(null);
		}
		clearPointContainmentCacheForCurrentThread();
		gameFrame.setStatus(message);
		gameFrame.repaint();
		if (gameFrame.getDialogParent() != null) dispMessage(message);
	}

	final static int		AI_MAX_SPEED	= 12;

	/** Direct comparisons avoid Math.abs(Integer.MIN_VALUE) wrapping negative. */
	static boolean aiVelocityOutOfRange(final int vx, final int vy) {
		return vx < -AI_MAX_SPEED || vx > AI_MAX_SPEED || vy < -AI_MAX_SPEED || vy > AI_MAX_SPEED;
	}

	final RaceAi ai = new RaceAi(this);

	private boolean placementPollPending;
	private String placementFailure;
	private OptimalPotential startPotential;
	private StartPlacement.Analysis startPlacementAnalysis;
	/** Set by the preparation daemon when the exact full-race map is over budget:
	 *  computed starts then read the next best map, the exact distance to the
	 *  first checkpoint (the owner, 2026-10-02), and the log header says so.
	 *  Published through reachability readiness. */
	private volatile boolean startPlacementFallback;

	/** Interactive games compute their starts. Headless benchmarks keep the seeded
	 * random sampling by default -- racecraft is measured from varied starts and the
	 * pinned corpus is frozen on them -- and ask for computed starts explicitly with
	 * aiStartPlacement=informed when the placement itself is what is measured. */
	boolean informedStartPlacement() {
		return "informed".equals(startPlacementMode());
	}

	/** Round 225: informed | legacy | scatter. Scatter is a benchmark mode: every AI
	 *  starts at a seeded random alive, robust state anywhere on the course, at
	 *  speed, owing the gate ahead of it -- racecraft measured from mid-race
	 *  configurations instead of the grid. */
	String startPlacementMode() {
		final String mode = prop.getProperty("aiStartPlacement", autoMode ? "legacy" : "informed")
				.trim().toLowerCase(java.util.Locale.ROOT);
		if ("informed".equals(mode) || "legacy".equals(mode) || "scatter".equals(mode))
			return mode;
		throw new IllegalArgumentException("aiStartPlacement must be informed, legacy or scatter");
	}

	boolean scatterStartPlacement() {
		return "scatter".equals(startPlacementMode());
	}

	boolean needsInformedStartMaps() {
		return informedStartPlacement() && hasAiPlayer();
	}

	boolean hasAiPlayer() {
		if (players == null) return false;
		for (final Player player : players) if (player.isAi()) return true;
		return false;
	}

	/** Runs once in the existing preparation daemon, before ready is published.
	 * A board too large for the exact full-race map scores its starts on the next
	 * best map, the exact distance to the first checkpoint, and says so in the log. */
	void prepareOptimalStartMap() {
		checkPreparation();
		if (lapGates != null) {
			startPotential = optimalPotential();
			if (startPotential == null) {
				startPlacementFallback = true;
				if (autoMode)
					System.out.println("[start] exact full-race map over budget; starts by the first-checkpoint map");
			}
		}
		if (startPlacementAnalysis == null) startPlacementAnalysis = StartPlacement.prepare(this);
	}

	OptimalPotential preparedStartPotential() { return startPotential; }
	StartPlacement.Analysis preparedStartAnalysis() { return startPlacementAnalysis; }

	private void autoPlaceAiPlayers() {
		if (gamestate != GameState.PLACEPLAYERS || placementFailure != null
				|| subgamestate >= players.length || !players[subgamestate].isAi()) return;
		if (informedStartPlacement() || scatterStartPlacement()) {
			if (!reach.isReady()) {
				if (!placementPollPending) {
					placementPollPending = true;
					final Timer poll = new Timer(150, event -> {
						placementPollPending = false;
						if (gamestate != GameState.PLACEPLAYERS) return;
						autoPlaceAiPlayers();
						updatePlaceStatus();
						gameFrame.repaint();
						if (autoMode && subgamestate == players.length) clickedOK();
					});
					poll.setRepeats(false);
					poll.start();
				}
				return;
			}
			try { reach.ensureReachabilityReady(); }
			catch (final RuntimeException | Error failure) {
				placementFailure = "Track preparation failed: " + failure.getMessage();
				if (autoMode) abortAutoRace(placementFailure);
				else dispMessage(placementFailure);
				return;
			}
		}
		while (subgamestate < players.length && players[subgamestate].isAi()) {
			// Score immediately before committing this car, against the live positions
			// of every earlier placement. Never preselect the entire field.
			final int[] pos = scatterStartPlacement() ? scatterStart(players[subgamestate])
					: informedStartPlacement() ? StartPlacement.choose(this, players[subgamestate], startSeed)
					: findStartPosition();
			if (pos == null) {
				final String message = players[subgamestate].getName() + " (AI) couldn't find a start position.";
				if (isAutoRace()) {
					abortAutoRace(message);
					return;
				}
				placementFailure = message;
				dispMessage(message);
				return;
			}
			players[subgamestate].setPosition(pos);
			subgamestate++;
		}
		gameFrame.closeQueuedInput();
	}

	/** Round 225 benchmark mode: a seeded random alive, robust state anywhere on
	 *  the course, at speed, owing the gate ahead. Needles (fewer than two legal
	 *  alive continuations) are rejected so no car is doomed at the flag. Sets the
	 *  player's velocity and next gate; returns the cell, or null after too many
	 *  rejected draws. */
	private static final int SCATTER_SPEED_CAP = 6;
	private static final int SCATTER_TRIES = 4000;

	private int[] scatterStart(final Player player) {
		final java.util.Random rng = startRng != null ? startRng
				: new java.util.Random(7L * player.getNumber());
		final int number = player.getNumber();
		for (int attempt = 0; attempt < SCATTER_TRIES; attempt++) {
			final int x = rng.nextInt(gameCols + 1), y = rng.nextInt(gameRows + 1);
			if (!containsTrackOrStart(x, y) || isCrashingPlayer(x, y, number))
				continue;
			final int vx = rng.nextInt(2 * SCATTER_SPEED_CAP + 1) - SCATTER_SPEED_CAP;
			final int vy = rng.nextInt(2 * SCATTER_SPEED_CAP + 1) - SCATTER_SPEED_CAP;
			if (!reach.isAlive(x, y, vx, vy))
				continue;
			int gate = 0;
			if (lapGates != null) {
				int best = Integer.MAX_VALUE;
				for (final int g : new int[]{1, 2, 0 }) {
					final int t = reach.turnsToGate(g, x, y, vx, vy);
					if (t < best) {
						best = t;
						gate = g;
					}
				}
				if (best == Integer.MAX_VALUE || !reach.isRobust(gate, x, y, vx, vy))
					continue;
			}
			int continuations = 0;
			for (final Direction d : Direction.values()) {
				final int nvx = vx + d.dx, nvy = vy + d.dy;
				if (aiVelocityOutOfRange(nvx, nvy))
					continue;
				final int nx = x + nvx, ny = y + nvy;
				if (isMoveLegalGeometry(x, y, nx, ny) && !isCrashingPlayer(nx, ny, number)
						&& reach.isAlive(nx, ny, nvx, nvy))
					continuations++;
			}
			if (continuations < 2)
				continue;
			player.setVelocity(new int[]{vx, vy });
			player.setNextGate(gate);
			// Round 291: a car placed off the grid never stood on it, so the grid is
			// no legal ground for it (the owner's rule; review, 2026-09-27).
			// Set both ways: an undone placement redrawn onto the grid keeps no old flag.
			final int[] lapState = player.lapState();
			lapState[6] = startZoneA != null && startZoneA.contains(x, y) ? 0 : 1;
			player.restoreLapState(lapState);
			return new int[]{x, y };
		}
		return null;
	}

	/** Random starts (aiStartPlacement=legacy, the headless default): the AI takes the
	 *  first free start cell in x-then-y order, or with a seed the seed's draw among the
	 *  free cells. Round 345 (the owner, 2026-11-06: "fix"; 2026-11-08: "re freeze
	 *  everything"): the draw is the car's own output of the seed's SplitMix64 stream
	 *  (StartPlacement.draw, round 344), a pure function of the seed, the car's number
	 *  and the cells the cars before it left free. The cars read one new Random(seed) in
	 *  turn before, whose first output keeps the top bits of one LCG step: in every seed
	 *  1-255 car 1 took the same cell of each 8- and 16-cell grid (8 fleet tracks). Its
	 *  second output moves on a lattice in the seed: over seeds 1-30 car 2 reached only
	 *  3 to 8 of its free list's 10 or more positions on 46 tracks. */
	private int[] findStartPosition() {
		if (startZone == null)
			return null;
		float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
		float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
		for (int i = 0; i < 4; i++) {
			minX = Math.min(minX, startZone[0][i]);
			maxX = Math.max(maxX, startZone[0][i]);
			minY = Math.min(minY, startZone[1][i]);
			maxY = Math.max(maxY, startZone[1][i]);
		}
		final int xMin = (int) Math.floor(minX), xMax = (int) Math.ceil(maxX);
		final int yMin = (int) Math.floor(minY), yMax = (int) Math.ceil(maxY);
		final int playerNum = players[subgamestate].getNumber();
		final java.util.List<int[]> free = new java.util.ArrayList<>();
		for (int x = Math.max(0, xMin); x <= Math.min(gameCols, xMax); x++)
			for (int y = Math.max(0, yMin); y <= Math.min(gameRows, yMax); y++) {
				if (!startZoneA.contains(x, y))
					continue;
				if (isCrashingPlayer(x, y, playerNum))
					continue;
				if (startSeed == null)
					return new int[]{x, y }; // legacy: first free cell
				free.add(new int[]{x, y });
			}
		if (free.isEmpty())
			return null;
		return free.get(StartPlacement.draw(startSeed, playerNum, free.size()));
	}

	/** Seeded start placement (statistical benching). With a seed, an AI on random
	 *  starts takes the seed's draw among the free start cells instead of the first
	 *  free one (findStartPosition, round 345), computed starts break their ties with
	 *  the same draw (StartPlacement), and scattered starts read startRng, a stream
	 *  seeded with it. Deterministic per seed; null (default) = legacy behavior. */
	private java.util.Random startRng = null;
	private Long startSeed;

	public void setStartSeed(final long seed) {
		this.startRng = new java.util.Random(seed);
		this.startSeed = seed;
	}

	private void updatePlaceStatus() {
		final boolean allPlaced = subgamestate >= players.length;
		boolean canUndo = false;
		for (int i = 0; i < subgamestate; i++)
			if (!players[i].isAi()) canUndo = true;
		gameFrame.setUndoEnabled(canUndo);
		gameFrame.setOkEnabled(allPlaced && placementFailure == null);
		gameFrame.setStatus(placementFailure != null ? placementFailure : allPlaced ? "Click OK to confirm."
				: players[subgamestate].isAi() ? players[subgamestate].getName()
						+ " (AI): waiting for complete maps before choosing a start."
				: "Place player " + players[subgamestate].getName());
	}

	private boolean isTrackSelfIntersecting() {
		final LinkedList<int[]> closed = new LinkedList<>();
		for (final int[] p : track.getLeft())
			closed.add(p);
		final Iterator<int[]> it = track.getRight().descendingIterator();
		while (it.hasNext())
			closed.add(it.next());
		closed.add(track.getLeft().getFirst());
		return TrackGeometry.checkIntersect(closed, closed);
	}

	private void initGameLog() {
		gameLog.setLength(0);
		turnCounter = 0;
		gameLog.append("# Theoretical Racing ").append(VERSION).append(" — game log\n");
		if (!candidateSlotList().isEmpty())
			gameLog.append("# candidate-slots ").append(candidateSlotList()).append("\n");
		if (scatterStartPlacement())
			gameLog.append("# start-placement scatter\n");
		if (informedStartPlacement())
			gameLog.append(startPlacementFallback
					? "# start-placement informed (first-checkpoint map: the exact full-race map is over budget)\n"
					: "# start-placement informed\n");
		gameLog.append("# Grid ").append(gameCols).append("x").append(gameRows).append("\n");
		// Lap count alone does not identify checkpoint-based one-lap races.
		gameLog.append("# checkpoints ").append(lapGates == null ? "disabled" : "enabled").append("\n");
		if (totalLaps > 1)
			gameLog.append("# laps ").append(totalLaps).append("\n");
		gameLog.append("trackLeft=").append(TrackIO.pointListToString(track.getLeft())).append("\n");
		gameLog.append("trackRight=").append(TrackIO.pointListToString(track.getRight())).append("\n");
		for (final Player pl : players) {
			gameLog.append("player").append(pl.getNumber()).append(" name=").append(pl.getName()).append(" kind=")
					.append(pl.getKind().name()).append(" start=").append(pl.getPosition()[0]).append(",").append(pl.getPosition()[1]);
			if (scatterStartPlacement())
				gameLog.append(" vel=").append(pl.getVelocity()[0]).append(",")
						.append(pl.getVelocity()[1]).append(" gate=").append(pl.getNextGate());
			gameLog.append("\n");
		}
		gameLog.append("# turns: turn player kind dir vBefore→vAfter pos→newPos outcome\n");
	}

	private void logMove(final Player pl, final Direction d, final int[] velBefore, final int[] posBefore, final int[] velAfter,
			final int[] posAfter, final String outcome) {
		turnCounter++;
		gameLog.append(turnCounter).append(" p").append(pl.getNumber()).append(" ").append(pl.getKind().name()).append(" ").append(d.name())
				.append(" v(").append(velBefore[0]).append(",").append(velBefore[1]).append(")→(").append(velAfter[0]).append(",")
				.append(velAfter[1]).append(") (").append(posBefore[0]).append(",").append(posBefore[1]).append(")→(").append(posAfter[0])
				.append(",").append(posAfter[1]).append(") ").append(outcome).append("\n");
	}

	private boolean writeGameLog() {
		final Path path = gameLogPath();
		try {
			final byte[] contents = gameLog.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
			TrackIO.writeAtomically(path, out -> out.write(contents));
			return true;
		} catch (final IOException e) {
			e.printStackTrace();
			return false;
		}
	}

	private void buildTrackGeometry() {
		final int[] fL = track.getLeft().getLast();
		final int[] fR = track.getRight().getLast();
		finishLine = new Line2D.Double(fL[0], fL[1], fR[0], fR[1]);
		computeFinishForward();
		computeLapGates();
		rui.setFinishLine(lapGates == null ? finishLine : lapCrossGate);
		startZone = TrackGeometry.makeStartZone(track.getLeft().getFirst(), track.getRight().getFirst());
		rui.setStartZone(startZone);
		// The referee's own segments: a drawing's checkpoints sit between grid
		// points, and rounded they were drawn up to half a cell off (review, 2026-09-28).
		rui.setCheckpoints(lapGates != null ? new Line2D[]{lapGates[1], lapGates[2] } : null);
		rui.setLoopClosure(lapGates != null ? closureWalls() : null);
		final Path2D.Float p = new Path2D.Float();
		p.moveTo(startZone[0][0], startZone[1][0]);
		for (int i = 1; i < 4; i++)
			p.lineTo(startZone[0][i], startZone[1][i]);
		p.closePath();
		startZoneA = TrackGeometry.getToleranceExpandedShape(p);
		pocketReady = false;
		// Lap mode: the corridor is an ANNULUS -- each boundary closes on
		// itself through its closure waypoints and the two rings even-odd
		// fill. The legacy single-ring path closes right-first to left-first,
		// which makes the S/F gate line itself a polygon wall: no move can
		// legally cross the span, and the maps degenerate to one-cell
		// endpoint taps (the traffic death funnel). laps=1 keeps the legacy
		// path byte-for-byte.
		trackA = TrackGeometry.getToleranceExpandedShape(lapGates != null
				? TrackGeometry.newTwoRingPath(
						lapClosedSide(track.getLeft(), lapClosures == null ? null : lapClosures[0]),
						lapClosedSide(track.getRight(), lapClosures == null ? null : lapClosures[1]))
				: TrackGeometry.newPrefilledPath(track.getLeft(), track.getRight()));
		final String denseKey = autoMode || keepsMoveTable ? reach.geometryCacheKey() : null;
		denseEdgeLegalCache = denseKey == null
				? DenseEdgeLegalCache.create(gameCols + 1, gameRows + 1, DENSE_EDGE_MAX_ENTRIES)
				: DenseEdgeLegalCache.shared(denseKey, gameCols + 1, gameRows + 1,
						DENSE_EDGE_MAX_ENTRIES, 128L << 20);
		buildLegalRaster();
		crossingCells = CrossingCells.create(this); // perf: per-cell crossing summaries
		geometryMemo = new GeometryMemo(this); // perf_legality: after every input it checks
		rui.finishTrack(trackA);
		if (optimalStart != null) {
			// The exact search needs the geometry and the gates, not the AI's
			// reachability maps -- it is measured against the referee -- so it
			// runs before those maps are built rather than beside the daemon.
			final String[] cell = optimalStart.split(",", -1);
			if (cell.length != 2)
				abortAutoRace("--optimal-laps needs a start cell X,Y: " + optimalStart);
			final int sx = Integer.parseInt(cell[0].trim());
			final int sy = Integer.parseInt(cell[1].trim());
			if (sx < 0 || sy < 0 || sx > gameCols || sy > gameRows || !containsTrackOrStart(sx, sy))
				abortAutoRace("--optimal-laps start (" + sx + "," + sy + ") is not on the course");
			final long t0 = System.nanoTime();
			final int best = OptimalLap.solve(this, sx, sy, totalLaps);
			System.out.printf("[optimal] laps=%d start=(%d,%d) moves=%s in %.1fs%n",
					totalLaps, sx, sy, best < 0 ? "UNREACHABLE" : Integer.toString(best),
					(System.nanoTime() - t0) / 1e9);
			System.exit(0);
		}
		reach.computeDistMap();
		startOptimalPotentialCompute();
		reach.startReachabilityCompute();
		if (dumpReachPath != null) {
			reach.ensureReachabilityReady();
			reach.writeReachability(dumpReachPath);
			System.exit(0);
		}
		if (queryInPath != null) {
			reach.ensureReachabilityReady();
			processQueries(queryInPath, queryOutPath);
			System.exit(0);
		}
	}

	/** Answer versioned, independent move queries using the live referee. */
	private void processQueries(final String inPath, final String outPath) {
		MoveQueries.process(this, inPath, outPath);
	}

	private void saveTrackToProperties() {
		if (track == null)
			return;
		prop.put("lastTrackLeft", TrackIO.pointListToString(track.getLeft()));
		prop.put("lastTrackRight", TrackIO.pointListToString(track.getRight()));
	}

	private boolean loadLastTrack() {
		final TrackIO.TrackData data = TrackIO.loadLastTrackData(prop);
		if (data == null || data.gameX() != gameCols || data.gameY() != gameRows)
			return false;
		track = new Track();
		for (final int[] p : data.left())
			track.addLeft(p[0], p[1]);
		for (final int[] p : data.right())
			track.addRight(p[0], p[1]);
		rui.setTrack(track);
		if (isTrackSelfIntersecting()) {
			track = null;
			rui.setTrack(null);
			return false;
		}
		buildTrackGeometry();
		return true;
	}

	/** Put the selected circuit's start line and newly placed cars in view. */
	private void centerTrackStart() {
		if (track == null || track.getLeft().isEmpty() || track.getRight().isEmpty())
			return;
		final int[] left = track.getLeft().getFirst();
		final int[] right = track.getRight().getFirst();
		gameFrame.centerGridAt((left[0] + right[0]) * RaceUI.GRID_DIST / 2,
				(left[1] + right[1]) * RaceUI.GRID_DIST / 2);
	}

	/** Activated when the game grid is clicked at grid coords (x,y). */
	public void clickedGrid(final int x, final int y) {
		if (gamestate == GameState.DRAWTRACK) {
			if (track == null) {
				track = new Track();
				rui.setTrack(track);
			}
			final boolean isLeft = subgamestate == 0;
			if (isLeft)
				track.addLeft(x, y);
			else
				track.addRight(x, y);

			final LinkedList<int[]> active = isLeft ? track.getLeft() : track.getRight();
			final LinkedList<int[]> other = isLeft ? track.getRight() : track.getLeft();
			if (TrackGeometry.lastSegmentIntersects(active, other)) {
				dispMessage("Tracks intersect.");
				if (isLeft)
					track.removeLastLeft();
				else
					track.removeLastRight();
			}

		} else if (gamestate == GameState.PLACEPLAYERS) {
			if (subgamestate >= players.length) {
				dispMessage("No players left to place.");
				return;
			}
			// Human input cannot bypass an AI's pending computation/placement turn.
			if (players[subgamestate].isAi() || placementFailure != null) return;
			if (!startZoneA.contains(x, y)) {
				dispMessage("Player is not in the start zone.");
				return;
			}
			if (isCrashingPlayer(x, y, players[subgamestate].getNumber())) {
				dispMessage("Player crashes with other player.");
				return;
			}
			players[subgamestate].setPosition(new int[]{x, y });
			subgamestate++;
			autoPlaceAiPlayers();
			updatePlaceStatus();
		}
		gameFrame.repaint();
	}

	/** Activated when the OK button is clicked. */
	public void clickedOK() {
		if (gamestate == GameState.START) {
			gameFrame.setUndoEnabled(true);
			gameFrame.setStatus("Draw left track border.");
			gamestate = GameState.DRAWTRACK;
			subgamestate = 0;
		} else if (gamestate == GameState.DRAWTRACK && subgamestate == 0) {
			if (track == null || track.getLeft().size() < 2) {
				dispMessage("Track too short.");
				return;
			}
			if (refuseCoarseLoop(track.getLeft()))
				return;
			gameFrame.setStatus("Draw right track border.");
			subgamestate = 1;
		} else if (gamestate == GameState.DRAWTRACK && subgamestate == 1) {
			if (track == null || track.getRight().size() < 2) {
				dispMessage("Track too short.");
				return;
			}
			final String openLoop = openLoopProblem(track.getLeft(), track.getRight());
			if (openLoop != null) {
				dispMessage(openLoop);
				return;
			}
			if (!TrackIO.validBorders(track.getLeft(), track.getRight())) {
				dispMessage("Start and finish lines must have non-zero width, and border points must be distinct.");
				return;
			}
			if (isTrackSelfIntersecting()) {
				dispMessage("Track/start line/finish line intersect.");
				return;
			}
			gamestate = GameState.PLACEPLAYERS;
			subgamestate = 0;
			gameFrame.setOkEnabled(false);
			// lapClosable describes the LOADED track: this drawing declares
			// nothing, and inheriting a real circuit's waiver would skip the
			// loop-closure clamp on an open drawing.
			prop.put("lapClosable", "false");
			prop.put("lastTrackDrawn", "true");
			// The flags describe the stored last track, which the geometry build
			// reads them for: store the drawing's points with them, or a build that
			// throws leaves them on the previous track's points (review, 2026-09-28).
			saveTrackToProperties();
			buildTrackGeometry();
			autoPlaceAiPlayers();
			updatePlaceStatus();
		} else if (gamestate == GameState.PLACEPLAYERS && subgamestate == players.length) {
			gameFrame.setOkEnabled(false);
			gameFrame.setUndoEnabled(false);
			for (final Player player : players)
				player.logPosition(player.getPosition());
			gamestate = GameState.PLAY;
			moveHistory.clear();
			subgamestate = 0;
			showTurnStart();
			redoPlayerLabels();
			initGameLog();
			maybeAiTurn();
		}
		gameFrame.repaint();
	}

	/** Activated when the Undo button is clicked. */
	public void clickedUndo() {
		if (gamestate == GameState.DRAWTRACK) {
			if (track == null)
				return;
			if (subgamestate == 0)
				track.removeLastLeft();
			else
				track.removeLastRight();
		} else if (gamestate == GameState.PLACEPLAYERS && subgamestate > 0) {
			// Undo one human placement AND any AI placements based on it. The next
			// AI decision will read the replacement placement, not a stale candidate.
			int previous = subgamestate - 1;
			while (previous >= 0 && players[previous].isAi()) previous--;
			if (previous < 0) return;
			while (subgamestate > previous)
				players[--subgamestate].setPosition(new int[]{Player.INIT_POS, Player.INIT_POS });
			placementFailure = null;
			updatePlaceStatus();
		} else if (gamestate == GameState.PLAY) {
			MoveSnapshot target = null;
			while (!moveHistory.isEmpty()) {
				final MoveSnapshot snapshot = moveHistory.pop();
				snapshot.restore(this);
				if (!players[subgamestate].isAi()) {
					target = snapshot;
					break;
				}
			}
			if (target == null)
				return;
			showTurnStart();
			redoPlayerLabels();
		}
		gameFrame.repaint();
	}

	private void dispMessage(final String s) {
		if (autoMode) {
			System.out.println("[msg] " + s);
			return;
		}
		JOptionPane.showMessageDialog(gameFrame.getDialogParent(), s, NAME, JOptionPane.INFORMATION_MESSAGE);
	}

	/** Exit the game after a prompt. */
	public void exitMe() {
		if (confirmAndSave("Do you really want to exit?"))
			System.exit(0);
	}

	/** Restart the game after a prompt. */
	public void restartMe() {
		if (confirmAndSave("Do you really want to restart?")) {
			// Leave PLAY before anything else: a pending AI turn or the
			// reachability poll would otherwise keep this game running on
			// the EDT beside the next one.
			gamestate = GameState.FINISHED;
			// The old maps must not be built beside the new ones: at a small
			// heap the replacement game ran out of memory (review, 2026-09-26).
			cancelPreparation(5_000);
			gameFrame.dispose();
			SwingUtilities.invokeLater(() -> {
				final RaceGame next = new RaceGame(prop);
				next.propertiesOverride = propertiesOverride;
				next.gameLogOverride = gameLogOverride;
				next.startRng = startRng;
				// Computed starts break ties with the seed itself (review, 2026-09-27),
				// and since round 345 random starts draw with it too.
				next.startSeed = startSeed;
				next.start();
			});
		}
	}

	private boolean confirmAndSave(final String question) {
		if (JOptionPane.showConfirmDialog(gameFrame.getDialogParent(), question, NAME, JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
			return false;
		saveProperties();
		return true;
	}

	/** Atomic property save. */
	public void saveProperties() {
		final Path target = propertiesOverride != null
				? propertiesOverride : TrackIO.userPropertiesPath();
		try {
			TrackIO.writeDurably(target, out -> prop.store(out, null));
		} catch (final IOException | RuntimeException e) { // a store that cannot sync: settings unsaved, game on
			e.printStackTrace();
		}
	}

	private Player[] getPlayers() {
		final int n = sanitizeIntProp("nPlayers", 2, 1, maxPlayers);
		final Player[] result = new Player[n];
		for (int i = 0; i < n; i++) {
			final String prefix = "player" + (i + 1);
			final Player.Kind kind = Player.Kind.parse(prop.getProperty(prefix + "Kind"));
			result[i] = new Player(prop.getProperty(prefix + "Name"), i + 1, parseColor(prefix + "Color", i), kind);
		}
		return result;
	}

	/** True iff a player other than playerNumber is at (x,y). */
	boolean isCrashingPlayer(final int x, final int y, final int playerNumber) {
		for (final Player player : players) {
			// perf_legality: the cell first, which rules out nearly every car; the
			// same side-effect-free reads, so the same verdict.
			final int[] position = player.getPosition();
			if (position[0] == x && position[1] == y && player.getNumber() != playerNumber
					&& !player.isFinished())
				return true;
		}
		return false;
	}

	private void redoPlayerLabels() {
		for (int i = 0; i < players.length; i++)
			gameFrame.setPlayerInfo(players[i].statusLabel(), i);
	}

}
