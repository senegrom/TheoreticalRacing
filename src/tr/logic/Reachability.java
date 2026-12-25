package tr.logic;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.IntPredicate;

/**
 * Track reachability solver extracted from {@link RaceGame}: the reverse-BFS
 * turnsToFinish map, the roomy and shed precompute, the
 * distance-to-finish map, and their async lifecycle. Reads its host's geometry
 * predicates (finish crossing, edge legality, track area) through a back-ref.
 * Since round 359 a map holds the states of the course's places only, and
 * nothing is kept on disk: building them takes no longer than loading did.
 */
final class Reachability {
	private static final Direction[] DIRECTIONS = Direction.values();
	private final RaceGame game;

	Reachability(final RaceGame game) {
		this.game = game;
	}

	/** Allocation-free FIFO for the large solver traversals. */
	private static final class IntQueue {
		private int[] data = new int[1024];
		private int head;
		private int size;

		boolean isEmpty() {
			return size == 0;
		}

		void add(final int value) {
			if (size == data.length)
				grow();
			int tail = head + size;
			if (tail >= data.length)
				tail -= data.length;
			data[tail] = value;
			size++;
		}

		int remove() {
			final int value = data[head];
			head++;
			if (head == data.length)
				head = 0;
			size--;
			return value;
		}

		private void grow() {
			final int[] larger = new int[data.length << 1];
			final int first = Math.min(size, data.length - head);
			System.arraycopy(data, head, larger, 0, first);
			System.arraycopy(data, 0, larger, first, size - first);
			data = larger;
			head = 0;
		}
	}

	private volatile Throwable reachabilityFailure;
	private volatile boolean reachabilityReady;
	private Thread reachabilityThread;
	int[][] distToFinish;

	/** Exact immutable progress-map pairs shared only by auto games carrying
	 * the same geometry cache key. The cap counts int entries (4 bytes each),
	 * so the 8M-entry pool retains at most roughly 32 MiB plus row overhead. */
	private static final long DISTANCE_MEMO_MAX_INTS = 8L << 20;
	private static final java.util.LinkedHashMap<String, DistanceMaps> DISTANCE_MEMO =
			new java.util.LinkedHashMap<>(16, 0.75f, true);
	private static long distanceMemoInts;

	static final class DistanceMaps {
		final int[][] distance;
		final int[] ringWidth;
		final int width;
		final int height;
		final long intCount;

		DistanceMaps(final int[][] distance, final int[] ringWidth) {
			if (distance == null || distance.length == 0 || distance[0] == null
					|| ringWidth == null)
				throw new IllegalArgumentException("invalid distance maps");
			width = distance.length;
			height = distance[0].length;
			if (height == 0)
				throw new IllegalArgumentException("empty distance-map row");
			for (final int[] column : distance)
				if (column == null || column.length != height)
					throw new IllegalArgumentException("ragged distance map");
			this.distance = distance;
			this.ringWidth = ringWidth;
			intCount = (long) width * height + ringWidth.length;
		}
	}

	static synchronized DistanceMaps findDistanceMaps(final String key,
			final int width, final int height) {
		if (key == null)
			return null;
		final DistanceMaps maps = DISTANCE_MEMO.get(key);
		return maps != null && maps.width == width && maps.height == height
				? maps : null;
	}

	static synchronized DistanceMaps publishDistanceMaps(final String key,
			final int[][] distance, final int[] ringWidth, final long maxInts) {
		final DistanceMaps created = new DistanceMaps(distance, ringWidth);
		if (key == null || maxInts < 1 || created.intCount > maxInts)
			return created;
		final DistanceMaps existing = DISTANCE_MEMO.get(key);
		if (existing != null && existing.width == created.width
				&& existing.height == created.height)
			return existing;
		if (existing != null) {
			DISTANCE_MEMO.remove(key);
			distanceMemoInts -= existing.intCount;
		}
		while (!DISTANCE_MEMO.isEmpty()
				&& distanceMemoInts + created.intCount > maxInts) {
			final java.util.Iterator<java.util.Map.Entry<String, DistanceMaps>> it =
					DISTANCE_MEMO.entrySet().iterator();
			final DistanceMaps evicted = it.next().getValue();
			it.remove();
			distanceMemoInts -= evicted.intCount;
		}
		DISTANCE_MEMO.put(key, created);
		distanceMemoInts += created.intCount;
		return created;
	}

	static synchronized void clearDistanceMemoForTests() {
		DISTANCE_MEMO.clear();
		distanceMemoInts = 0;
	}

	/** Round 359: the course's places and the legal moves of each. The maps below count their states by place: a state is
	 *  a place and a velocity (aliveIdx). Cells that are no place share place 0, where nothing is alive. Sets of states
	 *  are kept as rows of 25 bits like the moves: row vx + 12 of the place, bit vy + 12. */
	volatile RoadMoves road;
	private final Object roadLock = new Object();
	/** The states from which the race goes on (computeGateMaps narrows them in a lap race). */
	int[]	aliveStates;
	/** Every alive state with at least two legal alive continuations (a legal
	 *  forward crossing counts): RaceAi's isRoomy. Non-alive states stay unset. */
	int[]	roomy0;
	/** Per place, in rows like its legal moves: the legal moves whose landing is alive. */
	int[]	openMoves;
	/** The fewest turns to the finish per state; 0 where it cannot be reached. */
	short[]	turnsArr;
	/** Multi-lap: per-gate maps -- [0] to a shedable forward S/F crossing,
	 *  [1]/[2] to a direction-free alive touch of CP1/CP2 (null at laps==1); 0 where the gate cannot be reached. */
	short[][]	gateTurns;
	/** Round 210: per gate, the states with a 1-FAULT-TOLERANT path to it --
	 *  a second-arrival BFS where a state joins only once TWO distinct
	 *  successors are in (each valid gate passage counts as one). A state
	 *  outside the set is a NEEDLE: its continuation is a single thread that
	 *  one rival body turns into a wall. */
	int[][]	robustReach;
	/** Round 208 diagnostics: gate-0 seeding had to fall back to plain seeds. */
	boolean robustSeedFallback;
	/** Round 209 diagnostics: finish-closure alive states dropped as phantom. */
	int phantomAlive;
	int		aliveW, aliveH, aliveVMAX, aliveSpan;
	/** Minimum |v|^2 reachable in <= 2 braking moves (legal edges, alive
	 *  landings), unsigned bytes clamped to 255: shedableLanding in O(1). The
	 *  depth-1 roomy map, its roomy-landing shed variant and the certified-speed
	 *  map fed no decision since the old AI2 left; they went with their sweeps,
	 *  memo copies and cache bytes (review, 2026-09-28). */
	byte[]	minShed2;

	/** The course's places and moves, built at the first question: the preparation asks before anything else. */
	RoadMoves roadMoves() {
		synchronized (roadLock) {
			if (road == null || !road.describes(game))
				road = RoadMoves.of(game);
			return road;
		}
	}

	/** The index of a state on the board with a velocity in the AI's range. States of cells that are no place share
	 *  theirs. */
	int aliveIdx(final int x, final int y, final int vx, final int vy) {
		return road.state(x, y, vx, vy);
	}

	boolean velocityOutOfRange(final int vx, final int vy) {
		return vx < -aliveVMAX || vx > aliveVMAX || vy < -aliveVMAX || vy > aliveVMAX;
	}

	/** Is this a state the maps can hold: on the board, with a velocity in the AI's range? */
	private boolean mapped(final int x, final int y, final int vx, final int vy) {
		return x >= 0 && y >= 0 && x < aliveW && y < aliveH && !velocityOutOfRange(vx, vy);
	}

	/** True iff (x,y,vx,vy) can reach the finish via some legal sequence of moves. */
	boolean isAlive(final int x, final int y, final int vx, final int vy) {
		if (aliveStates == null)
			return true; // not yet computed — be permissive
		return mapped(x, y, vx, vy) && RoadMoves.has(aliveStates, aliveIdx(x, y, vx, vy));
	}

	/** Minimum number of turns from (x,y,vx,vy) to crossing the finish, or MAX_VALUE if unreachable. */
	int turnsToFinish(final int x, final int y, final int vx, final int vy) {
		return turnsArr == null || !mapped(x, y, vx, vy) ? Integer.MAX_VALUE : turns(turnsArr[aliveIdx(x, y, vx, vy)]);
	}

	private static int turns(final short held) {
		return held == 0 ? Integer.MAX_VALUE : held;
	}

	/** Cell within reach of a gate segment (seed prefilter for lap maps --
	 *  the legacy distMap has no coverage past the S/F, so lap-mode BFS
	 *  cannot use it as a wall). */
	static boolean cellNearSegment(final java.awt.geom.Line2D line, final int x,
			final int y, final double r) {
		return line.ptSegDist(x, y) <= r;
	}

	/** Multi-lap potential: turns to the mover's NEXT gate (0=S/F forward
	 *  shedable, 1/2 = checkpoint touch). Falls back to the finish map when
	 *  no gate maps exist. */
	int turnsToGate(final int gate, final int x, final int y, final int vx, final int vy) {
		if (gateTurns == null || gateTurns[gate] == null)
			return turnsToFinish(x, y, vx, vy);
		return mapped(x, y, vx, vy) ? turns(gateTurns[gate][aliveIdx(x, y, vx, vy)]) : Integer.MAX_VALUE;
	}

	/** Round 211: 1-fault-tolerant membership for the given gate -- the
	 *  landing keeps an out with one successor denied at every step. */
	boolean isRobust(final int gate, final int x, final int y, final int vx, final int vy) {
		if (robustReach == null || robustReach[gate] == null)
			return true;
		return mapped(x, y, vx, vy) && RoadMoves.has(robustReach[gate], aliveIdx(x, y, vx, vy));
	}

	/** Multi-lap: the landing beyond the line is alive and brakes to
	 *  speed <= 6 within two moves (minShed2 O(1) lookup). */
	boolean shedableLanding(final int nx, final int ny, final int nvx, final int nvy) {
		if (minShed2 == null || !mapped(nx, ny, nvx, nvy))
			return false;
		final int state = aliveIdx(nx, ny, nvx, nvy);
		return RoadMoves.has(aliveStates, state) && (minShed2[state] & 0xFF) <= SHED_SPEED2;
	}

	private static final int SHED_SPEED2 = 36;

	// --- The searches ----------------------------------------------------
	// Every map is a search backwards from the moves that end it. A move is told
	// by the place it starts from and its velocity, as the state index of the
	// two: that is also its bit among the place's moves. The state it leads to
	// has the same velocity at the landing; the states that can make it next
	// stand on its place with a velocity within one of the move's on each axis,
	// three rows of three bits.

	/** The states of a search in the order it finds them. */
	private static final class Found {
		private int[] states = new int[1 << 12];
		private int count;

		void add(final int state) {
			if (count == states.length)
				states = Arrays.copyOf(states, 2 * count);
			states[count++] = state;
		}
	}

	/** The move that led to a state, or 0: none did, or none of the {@code moves}. */
	private int moveInto(final int state, final int[] moves) {
		final int from = road.cameFrom(state);
		final int move = from * RoadMoves.STATES + state % RoadMoves.STATES;
		return from != 0 && RoadMoves.has(moves, move) ? move : 0;
	}

	private int landingOf(final int move) {
		return road.landing(move / RoadMoves.STATES, move % RoadMoves.STATES / RoadMoves.SPAN, move % RoadMoves.SPAN);
	}

	private static int firstRow(final int row) {
		return row % RoadMoves.SPAN == 0 ? row : row - 1;
	}

	private static int lastRow(final int row) {
		return row % RoadMoves.SPAN == RoadMoves.SPAN - 1 ? row : row + 1;
	}

	/** The bits within one of the given one. */
	private static int around(final int bit) {
		return 7 << bit >>> 1 & RoadMoves.ROW;
	}

	/** The fewest turns from every state to the end of one of the {@code last} moves, over {@code moves}.
	 *  @param reached gets the states that have a number
	 *  @param open null, or gets the moves whose landing has one */
	private short[] search(final int[] last, final int[] moves, final int[] reached, final int[] open) {
		final short[] turns = new short[road.count * RoadMoves.STATES];
		final Found found = new Found();
		for (final int move : last)
			arrive(move, 1, turns, reached, found);
		for (int i = 0; i < found.count; i++) {
			if ((i & RaceGame.PREPARATION_POLL_MASK) == 0)
				game.checkPreparation();
			final int state = found.states[i], move = moveInto(state, moves);
			if (move == 0)
				continue;
			if (open != null)
				open[move / RoadMoves.SPAN] |= 1 << move % RoadMoves.SPAN;
			arrive(move, turns[state] + 1, turns, reached, found);
		}
		return turns;
	}

	private static void arrive(final int move, final int count, final short[] turns, final int[] reached, final Found found) {
		if (count > Short.MAX_VALUE)
			throw new IllegalStateException("A map reaches " + count + " turns, more than it can hold");
		final int row = move / RoadMoves.SPAN, bits = around(move % RoadMoves.SPAN);
		for (int r = firstRow(row); r <= lastRow(row); r++) {
			int fresh = bits & ~reached[r];
			reached[r] |= fresh;
			for (; fresh != 0; fresh &= fresh - 1) {
				final int state = r * RoadMoves.SPAN + Integer.numberOfTrailingZeros(fresh);
				turns[state] = (short) count;
				found.add(state);
			}
		}
	}

	/** Round 210: second-arrival gate reach. A state joins when its SECOND
	 *  distinct successor is in (each valid gate passage counts as one
	 *  arrival at distance 1), so membership means the gate is reachable
	 *  with one successor denied at every step -- the racecraft law of
	 *  always keeping an out. The set needs no distances: a state is in it
	 *  when its second arrival has come.
	 *  Round 222, THE PASSAGE RULE: a gate passage is credited twice -- once
	 *  here as a seed, once more when its landing is popped as robust -- so a
	 *  state whose only continuation passes the gate into a robust landing is
	 *  robust on that one continuation. The 2026-09-04 audit read this as a
	 *  double count; the strict version (the pop skipping gate-passing edges)
	 *  was built and raced on the fleet: robust sets one per cent smaller and
	 *  the racing worse -- crashes 0 -> 1, moves +0.14%, 42 tracks slower
	 *  against 28 faster on 712 races. The rule stands, and is deliberate: the
	 *  landing's fault tolerance carries across the line, and the crossing
	 *  move itself is the one edge no rival lane closes. Do not "fix" it. */
	private int[] searchTwice(final int[] last) {
		final int[] once = new int[road.legal.length], twice = new int[road.legal.length];
		final Found found = new Found();
		for (final int move : last)
			arriveTwice(move, once, twice, found);
		for (int i = 0; i < found.count; i++) {
			if ((i & RaceGame.PREPARATION_POLL_MASK) == 0)
				game.checkPreparation();
			final int move = moveInto(found.states[i], road.legal);
			if (move != 0)
				arriveTwice(move, once, twice, found);
		}
		return twice;
	}

	private static void arriveTwice(final int move, final int[] once, final int[] twice, final Found found) {
		final int row = move / RoadMoves.SPAN, bits = around(move % RoadMoves.SPAN);
		for (int r = firstRow(row); r <= lastRow(row); r++) {
			int fresh = bits & once[r] & ~twice[r];
			once[r] |= bits;
			twice[r] |= fresh;
			for (; fresh != 0; fresh &= fresh - 1)
				found.add(r * RoadMoves.SPAN + Integer.numberOfTrailingZeros(fresh));
		}
	}

	/** Has a car that landed in this state two ways on that {@code next} admits: legal moves onto alive landings? */
	private boolean twoWaysOn(final int state, final IntPredicate next) {
		final int row = state / RoadMoves.SPAN, bits = around(state % RoadMoves.SPAN);
		int ways = 0;
		for (int r = firstRow(row); r <= lastRow(row); r++)
			for (int left = openMoves[r] & bits; left != 0; left &= left - 1)
				if (next.test(landingOf(r * RoadMoves.SPAN + Integer.numberOfTrailingZeros(left))) && ++ways == 2)
					return true;
		return false;
	}

	/** Multi-lap: one BFS per gate over the same move graph. Gate 0 seeds
	 *  at shedable forward S/F crossings; checkpoint gates seed at any-
	 *  direction touches with an alive landing (touching at speed is fine).
	 *  Requires the finish map and minShed2 to be ready. */
	void computeGateMaps(final java.awt.geom.Line2D[] gates) {
		// A memo hit brings the finish map but not these: refuse clearly rather
		// than run out of memory half-way through the fixpoint.
		refuseWithoutMemory("Lap checkpoint maps need", turnsArr.length * LAP_MAP_BYTES_PER_STATE);
		// Product coherence across the lap cycle: a gate passage only counts
		// as progress if its landing can continue to the NEXT gate -- on
		// lobe-class geometry the finish map's alive can ride a shortcut
		// crossing that skips CP1, luring cars into multi-lap dead ends.
		// Build 2 -> 1 -> 0, each seed requiring the next map finite at the
		// landing; iterate to a fixpoint to close the cycle (2 needs 0).
		// A map follows from its seeds alone, and the seeds from the passages the
		// next gate's map admits: a pass that admits what the last one did keeps
		// its map. The passages themselves do not change between the passes.
		gatePassages = new int[3][];
		for (int gate = 0; gate < 3; gate++)
			gatePassages[gate] = scanGatePassages(gate, gates[gate]);
		admittedPassages = new int[3][];
		gateStates = new int[3][];
		gateTurns = new short[3][];
		GateFixedPoint.converge(gateTurns, this::computeGateMap, Arrays::equals, 128);
		// Round 210: the robust reach sets, same product cycle, second-arrival
		// BFS. A robust seed's landing must be in the NEXT gate's robust set,
		// so the whole lap cycle is 1-fault-tolerant.
		robustReach = new int[3][];
		admittedPassages = new int[3][];
		GateFixedPoint.converge(robustReach, this::computeRobustReach, Arrays::equals, 128);
		// Round 209: coherent alive. The finish BFS seeds from every forward
		// crossing as a terminal (laps=1 semantics: the final crossing
		// finishes even into a wall). A non-final crossing must land legally
		// and continue, so states whose only continuation is such a crossing
		// are PHANTOM-alive: the run-up to an S/F placed at a corner looks
		// survivable at any speed, and the rollouts certify hot arrivals
		// that die two moves past the line (hybrid12 (143,35), rand19
		// (143,9): braking 9,8,7,6,5 into the wall behind the line). Alive
		// := finite on any product-coherent gate map (a state that can
		// reach one coherent gate reaches them all); the open moves and
		// the roomy and shed sweeps are re-derived over it. The final
		// lap's terminal crossing stays a precedence, not a map. laps=1 is
		// untouched (no gate maps there).
		final int[] coherent = new int[aliveStates.length];
		for (final int[] states : gateStates)
			for (int row = 0; row < coherent.length; row++)
				coherent[row] |= states[row];
		gatePassages = null;
		admittedPassages = null;
		gateStates = null;
		phantomAlive = RoadMoves.size(aliveStates) - RoadMoves.size(coherent);
		aliveStates = coherent;
		final int[] open = new int[openMoves.length];
		for (int row = 0; row < open.length; row++)
			for (int left = openMoves[row]; left != 0; left &= left - 1) {
				final int bit = Integer.numberOfTrailingZeros(left);
				if (RoadMoves.has(coherent, landingOf(row * RoadMoves.SPAN + bit)))
					open[row] |= 1 << bit;
			}
		openMoves = open;
		game.checkPreparation();
		derivePrecomputes();
		if (game.autoMode)
			for (int g = 0; g < 3; g++) {
				int finite = 0;
				for (final short v : gateTurns[g])
					if (v != 0)
						finite++;
				System.out.println("[laps] gate " + g + " map finite=" + finite
						+ " robust=" + RoadMoves.size(robustReach[g])
						+ (g == 0 ? (robustSeedFallback ? " seeds=plain-fallback" : " seeds=robust")
								+ " coherent alive=" + RoadMoves.size(aliveStates) + " phantom=" + phantomAlive : ""));
			}
	}

	/** While the lap maps are built: each gate's passages (the legal moves
	 *  through it onto an alive landing, in scan order), those the last pass
	 *  admitted, and the states each gate map reached. */
	private int[][] gatePassages, admittedPassages, gateStates;

	private int[] scanGatePassages(final int gate, final java.awt.geom.Line2D line) {
		final Found found = new Found();
		for (int place = 1; place < road.count; place++) {
			final int x = road.xs[place], y = road.ys[place];
			if (!cellNearSegment(line, x, y, 2 * aliveVMAX + 5))
				continue;
			for (int row = place * RoadMoves.SPAN; row < (place + 1) * RoadMoves.SPAN; row++)
				for (int left = gate == 0 ? openMoves[row] & road.finishing[row] : openMoves[row]; left != 0; left &= left - 1) {
					final int bit = Integer.numberOfTrailingZeros(left), move = row * RoadMoves.SPAN + bit;
					if (gate == 0 ? (minShed2[landingOf(move)] & 0xFF) <= SHED_SPEED2
							: java.awt.geom.Line2D.linesIntersect(line.getX1(), line.getY1(), line.getX2(), line.getY2(),
									x, y, x + row % RoadMoves.SPAN - aliveVMAX, y + bit - aliveVMAX))
						found.add(move);
				}
		}
		return Arrays.copyOf(found.states, found.count);
	}

	private int[] admit(final int gate, final IntPredicate landing) {
		return Arrays.stream(gatePassages[gate]).filter(move -> landing.test(landingOf(move))).toArray();
	}

	/** Did the last pass admit the same passages? They are this pass's from now on. */
	private boolean admittedBefore(final int gate, final int[] admitted) {
		final boolean same = Arrays.equals(admitted, admittedPassages[gate]);
		admittedPassages[gate] = admitted;
		return same;
	}

	private short[] computeGateMap(final int gate, final short[] nextMap) {
		// Round 208 robust seeds: a gate-0 crossing is certified only if its
		// landing has >= 2 legal-alive successors that continue the lap. A
		// single-thread crossing is a needle -- the whole train arrives hot
		// onto one lane, the leader's cell is the follower's only finite
		// successor, and the fallback substitutes a dead cell (rand2: every
		// death one deterministic chain from a vy=-6 crossing). Gate 0 seeds
		// robustly; if it has no robust seed at all, it falls back to
		// the plain law so no track loses its laps.
		final IntPredicate goesOn = state -> nextMap == null || nextMap[state] != 0;
		int[] admitted = admit(gate, gate != 0 ? goesOn : state -> goesOn.test(state) && twoWaysOn(state, goesOn));
		if (gate == 0 && admitted.length == 0) {
			robustSeedFallback = true;
			admitted = admit(gate, goesOn);
		}
		if (admittedBefore(gate, admitted))
			return gateTurns[gate];
		return search(admitted, road.legal, gateStates[gate] = new int[road.legal.length], null);
	}

	private int[] computeRobustReach(final int gate, final int[] nextRobust) {
		final IntPredicate goesOn = state -> nextRobust == null || RoadMoves.has(nextRobust, state);
		final int[] admitted = admit(gate, state -> goesOn.test(state) && (gate != 0 || twoWaysOn(state, goesOn)));
		return admittedBefore(gate, admitted) ? robustReach[gate] : searchTwice(admitted);
	}

	/** Bytes per state a preparation allocates: the finish map and its sweeps, and in a lap race the lap maps beside
	 *  them: generous, with the searches' lists of states. */
	private static final long FINISH_MAP_BYTES_PER_STATE = 12L, LAP_MAP_BYTES_PER_STATE = 10L;

	private static void refuseWithoutMemory(final String who, final long bytes) {
		final long available = availablePreparationMemory(bytes);
		if (bytes > available * 3 / 4)
			throw new IllegalStateException(who + " roughly " + (bytes >> 20) + " MiB but the JVM has only "
					+ (available >> 20) + " MiB available");
	}

	/** Reclaim discarded races before refusing a large preparation allocation.
	 * Ordinary builds with enough headroom do not request a collection. */
	private static long availablePreparationMemory(final long estimatedBytes) {
		final Runtime runtime = Runtime.getRuntime();
		long available = runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory());
		if (estimatedBytes > available * 3 / 4) {
			runtime.gc();
			available = runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory());
		}
		return available;
	}

	/**
	 * Reverse-BFS from finish-line-crossing states: computes both the alive set
	 * AND the exact minimum number of turns from each state to crossing the finish.
	 * Run once per track build.
	 */
	void computeReachability() {
		final long t0 = System.nanoTime();
		aliveW = game.gameCols + 1;
		aliveH = game.gameRows + 1;
		aliveVMAX = RaceGame.AI_MAX_SPEED;
		aliveSpan = 2 * aliveVMAX + 1;
		final RoadMoves moves = roadMoves();
		final long tMoves = System.nanoTime();
		refuseWithoutMemory("Reachability needs", (long) moves.count * RoadMoves.STATES
				* (game.lapGates != null ? FINISH_MAP_BYTES_PER_STATE + LAP_MAP_BYTES_PER_STATE : FINISH_MAP_BYTES_PER_STATE));
		final int[] legal = game.lapGates != null ? moves.legal : movesTowardsTheLine(moves);
		final Found last = new Found();
		for (int row = RoadMoves.SPAN; row < moves.finishing.length; row++) {
			if (moves.finishing[row] == 0)
				continue;
			final int place = row / RoadMoves.SPAN;
			if (game.lapGates != null) {
				// the legacy distMap ends at the S/F: prefilter by direct
				// distance to gate 0 instead
				if (!cellNearSegment(game.lapGates[0], moves.xs[place], moves.ys[place], 2 * aliveVMAX + 5))
					continue;
			} else if (distAt(moves.xs[place], moves.ys[place]) > 2 * aliveVMAX + 5)
				continue; // too far for a direct finish-cross, or cut off from the line
			for (int left = moves.finishing[row]; left != 0; left &= left - 1)
				last.add(row * RoadMoves.SPAN + Integer.numberOfTrailingZeros(left));
		}
		final int[] alive = new int[moves.legal.length], open = new int[moves.legal.length];
		turnsArr = search(Arrays.copyOf(last.states, last.count), legal, alive, open);
		aliveStates = alive;
		openMoves = open;
		final long tSearch = System.nanoTime();
		game.checkPreparation();
		derivePrecomputes();
		if (game.autoMode)
			System.out.printf("[reachability] places=%d moves=%.0fms search=%.0fms derive=%.0fms total=%.0fms alive=%d%n",
					moves.count - 1, (tMoves - t0) / 1e6, (tSearch - tMoves) / 1e6, (System.nanoTime() - tSearch) / 1e6,
					(System.nanoTime() - t0) / 1e6, RoadMoves.size(aliveStates));
	}

	/** laps=1 keeps the legacy wall: no move starts from a cell the distance map does not reach. */
	private int[] movesTowardsTheLine(final RoadMoves moves) {
		int[] legal = moves.legal;
		for (int place = 1; place < moves.count; place++)
			if (distAt(moves.xs[place], moves.ys[place]) == Integer.MAX_VALUE) {
				if (legal == moves.legal)
					legal = legal.clone();
				Arrays.fill(legal, place * RoadMoves.SPAN, (place + 1) * RoadMoves.SPAN, 0);
			}
		return legal;
	}

	/** Roomy and shed sweeps over the alive set. One-time sweeps turn the runtime
	 *  questions isRoomy and shedableLanding into O(1) lookups with exactly the
	 *  original semantics (see those methods). Non-alive states keep unset/255
	 *  entries: the shed map is only ever consulted behind an isAlive check. */
	private void derivePrecomputes() {
		roomy0 = roomyStates();
		minShed2 = brakeOnce(brakeOnce(speedsSquared()));
	}

	/** Every alive state with >= 2 qualifying continuations (RaceAi's isRoomy rule): a successor qualifies if it crosses
	 *  the finish or is a legal move onto an alive landing. */
	private int[] roomyStates() {
		final int[] rows = new int[aliveStates.length];
		for (int row = RoadMoves.SPAN; row < rows.length; row++) {
			if (aliveStates[row] == 0)
				continue;
			int one = 0, two = 0; // per vy: a first way on, a second
			for (int r = firstRow(row); r <= lastRow(row); r++) {
				final int ways = openMoves[r] | road.finishing[r];
				two |= one & ways >>> 1;
				one |= ways >>> 1;
				two |= one & ways;
				one |= ways;
				two |= one & ways << 1;
				one |= ways << 1;
			}
			rows[row] = two & aliveStates[row];
		}
		return rows;
	}

	/** |v|^2 (clamped to 255) for every alive state, 255 for the others. */
	private byte[] speedsSquared() {
		final byte[] speeds = new byte[turnsArr.length];
		Arrays.fill(speeds, (byte) 0xFF);
		for (int row = 0; row < aliveStates.length; row++)
			for (int left = aliveStates[row]; left != 0; left &= left - 1) {
				final int bit = Integer.numberOfTrailingZeros(left);
				speeds[row * RoadMoves.SPAN + bit] = (byte) Math.min(speedSquared(row % RoadMoves.SPAN, bit), 255);
			}
		return speeds;
	}

	private static int speedSquared(final int row, final int bit) {
		final int vx = row - RoadMoves.VMAX, vy = bit - RoadMoves.VMAX;
		return vx * vx + vy * vy;
	}

	/** One Jacobi relaxation of the min-|v|^2-reachable-by-braking map (unsigned bytes): out[s] = min(in[s], min in[succ])
	 *  over the legal moves onto alive landings in the braking cone (|v| non-increasing). */
	private byte[] brakeOnce(final byte[] in) {
		final byte[] out = new byte[in.length];
		Arrays.fill(out, (byte) 0xFF);
		for (int row = 0; row < aliveStates.length; row++) {
			if ((row & RaceGame.PREPARATION_POLL_MASK) == 0)
				game.checkPreparation();
			for (int left = aliveStates[row]; left != 0; left &= left - 1) {
				final int bit = Integer.numberOfTrailingZeros(left), state = row * RoadMoves.SPAN + bit;
				final int now = speedSquared(row % RoadMoves.SPAN, bit);
				int best = in[state] & 0xFF;
				for (int r = firstRow(row); r <= lastRow(row); r++)
					for (int on = openMoves[r] & around(bit); on != 0; on &= on - 1) {
						final int next = Integer.numberOfTrailingZeros(on);
						if (speedSquared(r % RoadMoves.SPAN, next) <= now) // braking cone only
							best = Math.min(best, in[landingOf(r * RoadMoves.SPAN + next)] & 0xFF);
					}
				out[state] = (byte) best;
			}
		}
		return out;
	}

	double scorePos(final int x, final int y, final int vx, final int vy) {
		final int dist = distAt(x, y);
		double score = dist == Integer.MAX_VALUE ? 1e6 : dist;
		final double speed = Math.sqrt(vx * vx + vy * vy);
		if (speed > 5)
			score += 2 * (speed - 5);
		return score;
	}

	int distAt(final int x, final int y) {
		if (distToFinish == null)
			return Integer.MAX_VALUE;
		if (x < 0 || y < 0 || x >= distToFinish.length || y >= distToFinish[0].length)
			return Integer.MAX_VALUE;
		return distToFinish[x][y];
	}

	/**
	 * 8-connected BFS from the finish line through track cells. Used as the AI's
	 * "distance to finish along the track" heuristic.
	 */
	void computeDistMap() {
		final int w = game.gameCols + 1;
		final int h = game.gameRows + 1;
		final String memoKey = game.autoMode ? geometryCacheKey() : null;
		final DistanceMaps cached = findDistanceMaps(memoKey, w, h);
		if (cached != null) {
			distToFinish = cached.distance;
			ringWidth = cached.ringWidth;
			return;
		}
		distToFinish = new int[w][h];
		for (final int[] col : distToFinish)
			Arrays.fill(col, Integer.MAX_VALUE);

		final IntQueue queue = new IntQueue();
		final double fx1 = game.finishLine.getX1(), fy1 = game.finishLine.getY1();
		final double fx2 = game.finishLine.getX2(), fy2 = game.finishLine.getY2();
		final int samples = (int) Math.ceil(Math.hypot(fx2 - fx1, fy2 - fy1) * 2) + 1;
		for (int i = 0; i <= samples; i++) {
			final double t = (double) i / samples;
			final int x = (int) Math.round(fx1 + t * (fx2 - fx1));
			final int y = (int) Math.round(fy1 + t * (fy2 - fy1));
			if (x < 0 || x >= w || y < 0 || y >= h)
				continue;
			if (distToFinish[x][y] != Integer.MAX_VALUE)
				continue;
			distToFinish[x][y] = 0;
			queue.add(x * h + y);
		}

		while (!queue.isEmpty()) {
			final int cell = queue.remove();
			final int cx = cell / h;
			final int cy = cell % h;
			final int d = distToFinish[cx][cy];
			for (int dx = -1; dx <= 1; dx++)
				for (int dy = -1; dy <= 1; dy++) {
					if (dx == 0 && dy == 0)
						continue;
					final int nx = cx + dx, ny = cy + dy;
					if (nx < 0 || nx >= w || ny < 0 || ny >= h)
						continue;
					if (distToFinish[nx][ny] != Integer.MAX_VALUE)
						continue;
					if (!game.corridor().contains(nx, ny))
						continue;
					distToFinish[nx][ny] = d + 1;
					queue.add(nx * h + ny);
				}
		}
		buildRingWidths(w, h);
		if (memoKey != null) {
			final DistanceMaps shared = publishDistanceMaps(memoKey, distToFinish,
					ringWidth, DISTANCE_MEMO_MAX_INTS);
			distToFinish = shared.distance;
			ringWidth = shared.ringWidth;
		}
	}

	/** Round 83: per-progress-ring corridor widths. ringWidth[d] counts the
	 *  track cells at distance-to-finish d -- a narrowing corridor is a
	 *  STATIC property of the distance map, visible without any rollout
	 *  (the deep-horizon commitment class: both members hold speed into a
	 *  monotonically narrowing ring sequence). Round 310: the funnel signal is
	 *  gone; minRingWidthAhead serves the field-acceleration override. */
	private int[] ringWidth;

	private void buildRingWidths(final int w, final int h) {
		int maxDist = 0;
		for (int x = 0; x < w; x++)
			for (int y = 0; y < h; y++) {
				final int d = distToFinish[x][y];
				if (d != Integer.MAX_VALUE && d > maxDist)
					maxDist = d;
			}
		final int[] widths = new int[maxDist + 1];
		for (int x = 0; x < w; x++)
			for (int y = 0; y < h; y++) {
				final int d = distToFinish[x][y];
				if (d != Integer.MAX_VALUE)
					widths[d]++;
			}
		ringWidth = widths;
	}

	/** Minimum ring width over the next {@code span} progress rings ahead of
	 *  (x,y); MAX_VALUE off-track. Rings 0-2 (the finish mouth) never count:
	 *  a corridor that ends at the flag is victory, not doom. */
	int minRingWidthAhead(final int x, final int y, final int span) {
		final int d = distAt(x, y);
		if (d == Integer.MAX_VALUE || ringWidth == null)
			return Integer.MAX_VALUE;
		int min = Integer.MAX_VALUE;
		for (int k = 1; k <= span; k++) {
			final int rd = d - k;
			if (rd < 3)
				break;
			if (rd < ringWidth.length && ringWidth[rd] > 0 && ringWidth[rd] < min)
				min = ringWidth[rd];
		}
		return min;
	}

	/** Dump the turnsToFinish reachability map for the loaded track: a little-
	 *  endian binary of [aliveW, aliveH, aliveVMAX] then the turns of every cell and velocity (int32 each,
	 *  Integer.MAX_VALUE = unreachable). Python decodes with the index
	 *  ((x*aliveH+y)*span + (vx+VMAX))*span + (vy+VMAX), span=2*VMAX+1. */
	void writeReachability(final String path) {
		final int perCell = aliveSpan * aliveSpan;
		try {
			TrackIO.writeAtomically(Path.of(path), out -> {
				final ByteBuffer buffer = ByteBuffer.allocate(Integer.BYTES * Math.max(3, perCell)).order(ByteOrder.LITTLE_ENDIAN);
				buffer.putInt(aliveW).putInt(aliveH).putInt(aliveVMAX);
				out.write(buffer.array(), 0, buffer.position());
				for (final int place : road.placeOf) {
					buffer.clear();
					for (int i = 0; i < perCell; i++)
						buffer.putInt(turns(turnsArr[place * perCell + i]));
					out.write(buffer.array(), 0, buffer.position());
				}
			});
		} catch (final IOException e) {
			e.printStackTrace();
			System.exit(3);
		}
		System.out.println("dumped reachability " + aliveW + "x" + aliveH + " vmax=" + aliveVMAX
				+ " (" + (long) road.placeOf.length * perCell + " states) -> " + path);
	}

	/** In-process memo of immutable reachability products. The entry keeps the
	 *  finish closure and, when it fits, the complete coherent lap bundle too.
	 *  A byte-bounded access-order map prevents desktop sessions that visit many
	 *  tracks from retaining every multi-megabyte solver product indefinitely. */
	private static final long REACH_MEMO_MAX_BYTES = 384L << 20;
	private static long reachMemoLimit() {
		final long adaptive = Math.min(REACH_MEMO_MAX_BYTES, Math.max(32L << 20, Runtime.getRuntime().maxMemory() / 6));
		final long configured = Long.getLong("tr.reachMemoBytes", adaptive);
		return Math.max(0, Math.min(REACH_MEMO_MAX_BYTES, configured));
	}
	private static final java.util.LinkedHashMap<String, ReachMemoEntry> REACH_MEMO =
			new java.util.LinkedHashMap<>(16, 0.75f, true);
	private static long reachMemoBytes;

	private static long bytes(final int[] a) { return a == null ? 0L : (long) a.length * Integer.BYTES; }
	private static long bytes(final byte[] a) { return a == null ? 0L : a.length; }
	private static long bytes(final short[] a) { return a == null ? 0L : (long) a.length * Short.BYTES; }
	private static long bytes(final short[][] a) {
		long n = 0; if (a != null) for (final short[] map : a) n += bytes(map); return n;
	}
	private static long bytes(final int[][] a) {
		long n = 0; if (a != null) for (final int[] rows : a) n += bytes(rows); return n;
	}

	private static final class ReachMemoEntry {
		final int w, h, vmax, span;
		final RoadMoves road;
		final short[] turns;
		final int[] baseAlive, baseOpen, baseRoomy0;
		final byte[] baseShed2;
		final long baseBytes;
		short[][] gateTurns; int[][] robustReach; int[] lapAlive, lapOpen, lapRoomy0;
		byte[] lapShed2;
		boolean robustSeedFallback; int phantomAlive; long lapBytes;
		/** The gates the lap bundle was built for (RaceGame.lapIdentity): the
		 *  entry's key covers the finish line but not the checkpoints. */
		String lapKey;

		ReachMemoEntry(final Reachability r) {
			w = r.aliveW; h = r.aliveH; vmax = r.aliveVMAX; span = r.aliveSpan;
			road = r.road; turns = r.turnsArr; baseAlive = r.aliveStates; baseOpen = r.openMoves; baseRoomy0 = r.roomy0;
			baseShed2 = r.minShed2;
			baseBytes = bytes(road.placeOf) + bytes(road.legal) + bytes(road.finishing) + bytes(turns) + bytes(baseAlive)
					+ bytes(baseOpen) + bytes(baseRoomy0) + bytes(baseShed2);
		}

		long totalBytes() { return baseBytes + lapBytes; }
		boolean compatible(final Reachability r) {
			return w == r.aliveW && h == r.aliveH && vmax == r.aliveVMAX && span == r.aliveSpan
					&& turns.length == r.turnsArr.length;
		}
	}

	private static void evictReachMemoTo(final long targetBytes) {
		final java.util.Iterator<java.util.Map.Entry<String, ReachMemoEntry>> it = REACH_MEMO.entrySet().iterator();
		while (reachMemoBytes > targetBytes && it.hasNext()) {
			final ReachMemoEntry entry = it.next().getValue();
			it.remove();
			reachMemoBytes -= entry.totalBytes();
		}
	}

	private boolean adoptMemo(final String key) {
		final ReachMemoEntry m;
		synchronized (REACH_MEMO) { m = key == null ? null : REACH_MEMO.get(key); }
		if (m == null) return false;
		aliveW = m.w; aliveH = m.h; aliveVMAX = m.vmax; aliveSpan = m.span; road = m.road.in(game); turnsArr = m.turns;
		aliveStates = m.baseAlive; openMoves = m.baseOpen; roomy0 = m.baseRoomy0;
		minShed2 = m.baseShed2;
		return true;
	}

	private void publishMemo(final String key) {
		if (key == null || turnsArr == null) return;
		synchronized (REACH_MEMO) {
			// releaseMaps takes this monitor after a cancellation: a cancelled game
			// may hold half-released maps and must not share them (review, 2026-09-27).
			if (cancelled() || turnsArr == null) return;
			final ReachMemoEntry created = new ReachMemoEntry(this);
			if (created.baseBytes > reachMemoLimit()) return;
			final ReachMemoEntry old = REACH_MEMO.get(key);
			if (old != null && old.compatible(this)) return;
			if (old != null) { REACH_MEMO.remove(key); reachMemoBytes -= old.totalBytes(); }
			REACH_MEMO.put(key, created); reachMemoBytes += created.baseBytes;
			evictReachMemoTo(reachMemoLimit());
		}
	}

	private boolean adoptLapMemo(final String key) {
		// Unlike the final base fields, the lap bundle extends an existing entry.
		// Keep its check and entire copy under the publisher's monitor: gateTurns
		// alone must never make a partially published bundle appear ready.
		synchronized (REACH_MEMO) {
			final ReachMemoEntry m = key == null ? null : REACH_MEMO.get(key);
			if (m == null || m.gateTurns == null) return false;
			if (!m.lapKey.equals(lapKey())) return false; // built for other checkpoints
			gateTurns = m.gateTurns; robustReach = m.robustReach; aliveStates = m.lapAlive;
			openMoves = m.lapOpen; roomy0 = m.lapRoomy0; minShed2 = m.lapShed2;
			robustSeedFallback = m.robustSeedFallback; phantomAlive = m.phantomAlive;
			return true;
		}
	}

	private void publishLapMemo(final String key) {
		if (key == null || gateTurns == null) return;
		synchronized (REACH_MEMO) {
			if (cancelled() || gateTurns == null) return; // see publishMemo
			final ReachMemoEntry m = REACH_MEMO.get(key);
			if (m == null || m.gateTurns != null) return;
			final long extra = bytes(gateTurns) + bytes(robustReach) + bytes(aliveStates)
					+ bytes(openMoves) + bytes(roomy0) + bytes(minShed2);
			if (m.baseBytes + extra > reachMemoLimit()) return;
			// Evict other entries first; never evict the entry currently being extended.
			final long needed = reachMemoBytes + extra - reachMemoLimit();
			if (needed > 0) {
				final java.util.Iterator<java.util.Map.Entry<String, ReachMemoEntry>> it = REACH_MEMO.entrySet().iterator();
				long freed = 0;
				while (it.hasNext() && freed < needed) {
					final java.util.Map.Entry<String, ReachMemoEntry> e = it.next();
					if (e.getValue() == m) continue;
					freed += e.getValue().totalBytes(); reachMemoBytes -= e.getValue().totalBytes(); it.remove();
				}
			}
			if (reachMemoBytes + extra > reachMemoLimit()) return;
			m.gateTurns = gateTurns; m.robustReach = robustReach; m.lapAlive = aliveStates;
			m.lapOpen = openMoves; m.lapRoomy0 = roomy0; m.lapShed2 = minShed2;
			m.robustSeedFallback = robustSeedFallback; m.phantomAlive = phantomAlive; m.lapBytes = extra;
			m.lapKey = lapKey();
			reachMemoBytes += extra;
		}
	}

	/** A test fixture may build a map without a game. */
	private boolean cancelled() {
		return game != null && game.isPreparationCancelled();
	}

	/** The gates this map's lap bundle belongs to (RaceGame.lapIdentity). */
	private String lapKey() {
		return game == null ? "" : game.lapIdentity();
	}

	static void clearReachMemoForTests() { synchronized (REACH_MEMO) { REACH_MEMO.clear(); reachMemoBytes = 0; } }
	static long reachMemoBytesForTests() { synchronized (REACH_MEMO) { return reachMemoBytes; } }

	/** Kick off reverse-BFS reachability on a daemon thread so it doesn't block the UI. */
	void startReachabilityCompute() {
		reachabilityFailure = null;
		final Thread t = new Thread(() -> {
			try {
				game.checkPreparation(); // a cancelled game never starts (not even from the memo)
				final String memoKey = geometryCacheKey();
				if (!adoptMemo(memoKey)) {
					computeReachability();
					publishMemo(memoKey);
				}
				// Round 209: the gate maps and the coherent alive set they
				// define are per-race products of the memoized finish closure
				// -- computed on every path, memo hits included (the memo
				// path used to race multi-lap batches with no gate maps at
				// all, silently falling back to the finish map).
				if (game.lapGates != null && !adoptLapMemo(memoKey)) {
					computeGateMaps(game.lapGates);
					publishLapMemo(memoKey);
				}
				if (!game.dumpsReachOnly()) { // a reach dump exits: no race follows
					if (game.needsInformedStartMaps()) game.prepareOptimalStartMap();
					// With legacy starts nothing built the exact potential before the
					// first AI decision, which in a GUI or browser race then built it on
					// the event thread: seconds of frozen window without a word (review,
					// 2026-09-27). Build it here, before ready is published.
					else if (game.lapGates != null && game.hasAiPlayer()) game.optimalPotential();
				}
			} catch (final RuntimeException | Error failure) {
				reachabilityFailure = failure;
			} finally {
				if (game.isPreparationCancelled())
					game.releasePreparedMaps(); // this thread may have outlived the cancel's join
				reachabilityReady = true;
			}
		}, "reachability-compute");
		t.setDaemon(true);
		reachabilityThread = t;
		reachabilityReady = false; // volatile publication of the new thread/failure state
		t.start();
	}

	/** Non-blocking completion probe (ensureReachabilityReady joins and rethrows failures). */
	boolean isReady() {
		return reachabilityReady;
	}

	/** The preparation daemon, for RaceGame.cancelPreparation to wait on. */
	Thread preparationThread() {
		return reachabilityThread;
	}

	/** A cancelled game's state-space maps, dropped so the replacement game can
	 *  use the heap (RaceGame.cancelPreparation). Memoized copies stay with the
	 *  memo; a build still running fails on the next access, as it should. */
	void releaseMaps() {
		// Under the publishers' monitor: a publication sees all maps or none.
		synchronized (REACH_MEMO) {
			road = null;
			turnsArr = null;
			aliveStates = null;
			openMoves = null;
			roomy0 = null;
			minShed2 = null;
			gateTurns = null;
			robustReach = null;
		}
	}

	/** Wait for reachability and never expose a partial map after interruption or
	 *  background failure. */
	void ensureReachabilityReady() {
		if (!reachabilityReady) {
			final Thread t = reachabilityThread;
			if (t != null) {
				try {
					t.join();
				} catch (final InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("Interrupted while computing track reachability", e);
				}
			}
		}
		final Throwable failure = reachabilityFailure;
		if (failure instanceof RuntimeException runtimeFailure)
			throw runtimeFailure;
		if (failure instanceof Error errorFailure)
			throw errorFailure;
	}

	/** The identity of a course's maps, for the in-process memos: a hash of everything they are computed from. */
	String geometryCacheKey() {
		final Track track = game.track;
		if (track == null)
			return null;
		try {
			final java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
			final java.nio.ByteBuffer header = java.nio.ByteBuffer.allocate(3 * Integer.BYTES)
					.order(java.nio.ByteOrder.LITTLE_ENDIAN);
			header.putInt(game.gameCols).putInt(game.gameRows).putInt(RaceGame.AI_MAX_SPEED);
			md.update(header.array());
			final java.nio.ByteBuffer point = java.nio.ByteBuffer.allocate(2 * Integer.BYTES)
					.order(java.nio.ByteOrder.LITTLE_ENDIAN);
			for (final java.util.List<int[]> side : java.util.List.of(track.getLeft(), track.getRight())) {
				for (final int[] p : side) {
					point.clear();
					point.putInt(p[0]).putInt(p[1]);
					md.update(point.array());
				}
				md.update((byte) ';');
			}
			// Round 260: the BFS runs TO the finish line (or the lap gate), so
			// the line and its forward direction are part of the map's identity.
			// Without them a hand-built game that shares a boundary -- a unit
			// test's fixture, say -- writes its own map under the production
			// key and silently changes every later race that loads it.
			final java.nio.ByteBuffer crossing = java.nio.ByteBuffer
					.allocate(6 * Double.BYTES).order(java.nio.ByteOrder.LITTLE_ENDIAN);
			for (final double d : game.crossingIdentity())
				crossing.putDouble(d);
			md.update(crossing.array());
			final StringBuilder hex = new StringBuilder(64);
			for (final byte b : md.digest())
				hex.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
			// Multi-lap semantics change crossesFinish (the short gate-0 line),
			// so the BFS differs from the laps=1 map: separate identity.
			return hex + (game.lapGates != null ? "-lap" : "-p2p");
		} catch (final java.security.NoSuchAlgorithmException e) {
			return null;
		}
	}

}
