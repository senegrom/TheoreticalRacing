package tr.logic;

import java.util.Arrays;

/**
 * Exact distance-to-finish for a car alone on the track: for every
 * (position, velocity) and every count of gate events still owed, the fewest
 * moves in which the race can still be completed.
 *
 * <p>The gate maps answer "how far to the NEXT gate", which is not the same
 * question: the state you arrive at a gate in shapes the segment after it, so
 * descending them one at a time is not the shortest race. This potential folds
 * the gates remaining into the state, so its greedy descent is optimal by
 * construction -- and safe, because a state with a finite value always has a
 * successor one closer.
 *
 * <p>Every move costs one turn, so this is a plain breadth-first search
 * backward from the finish, one stage (count of events owed) after the other:
 * a stage starts from the moves through its next gate, whose worth the stages
 * before it know. It obeys the referee: a non-final gate passage must be an
 * ordinarily legal move, only the post-line part of a race-ending crossing is
 * exempt. Rivals are not modelled at all, which is exactly why the policy that
 * uses it must first check that none is near.
 *
 * <p>Round 361: the best way round repeats itself, from lap to lap or, where
 * the best average lap is no whole number of moves, every few laps. A stage
 * entered by the same moves as one some laps nearer the finish, each of them
 * the same number of moves farther from it, holds that stage's distances with
 * this number added, and shares its table. So the number of tables, three to
 * eight on the shipped courses, hardly depends on the number of laps.
 */
final class OptimalPotential {

	/** Gate order within a lap: CP1, CP2, then the S/F crossing that scores it. */
	private static final int[] ORDER = {1, 2, 0 };
	/** Unreachable: the distances in a table count from 1. */
	private static final short NONE = 0;

	private static final int VMAX = RoadMoves.VMAX, SPAN = RoadMoves.SPAN;

	/** Round 359: the map counts the states of the course's places (RoadMoves). */
	private final RoadMoves road;
	private final int stages;
	/** Per stage its table, by state, and what to add to the numbers in it. */
	private final short[][] tables;
	private final int[] later;
	/** The number of different tables. */
	private int distinct;

	private OptimalPotential(final RoadMoves road, final int stages) {
		this.road = road;
		this.stages = stages;
		tables = new short[stages][];
		later = new int[stages];
	}

	/** Gate events still owed by a car on {@code lapsDone} laps whose next gate
	 *  is {@code nextGate}: the rest of this lap plus three per lap after it. */
	static int remainingEvents(final int nextGate, final int lapsDone, final int totalLaps) {
		final int inLap = nextGate == 1 ? 3 : nextGate == 2 ? 2 : 1;
		return inLap + 3 * (totalLaps - lapsDone - 1);
	}

	/** @return moves to finish, or {@link Integer#MAX_VALUE} if the race cannot
	 *  be completed from here. {@code remaining == 0} means already finished. */
	int movesToFinish(final int remaining, final int x, final int y, final int vx, final int vy) {
		if (remaining <= 0)
			return 0;
		if (remaining > stages || x < 0 || y < 0 || x >= road.width || y >= road.height
				|| vx < -VMAX || vx > VMAX || vy < -VMAX || vy > VMAX)
			return Integer.MAX_VALUE;
		return movesToFinish(remaining, road.state(x, y, vx, vy));
	}

	private int movesToFinish(final int remaining, final int state) {
		final short d = tables[remaining - 1][state];
		return d == NONE ? Integer.MAX_VALUE : Short.toUnsignedInt(d) + later[remaining - 1];
	}

	static long tableBytes(final RoadMoves road) {
		return (long) road.count * RoadMoves.STATES * Short.BYTES;
	}

	/** The map for a race of so many laps, or null when its tables take more than {@code room} bytes. The rows and lists the
	 *  build works with take about one more. */
	static OptimalPotential build(final RaceGame game, final int totalLaps, final long room) {
		if (game.lapGates == null || tableBytes(game.reach.roadMoves()) > room)
			return null;
		final OptimalPotential map = new OptimalPotential(game.reach.roadMoves(), 3 * totalLaps);
		return map.fill(game, room) ? map : null;
	}

	private boolean fill(final RaceGame game, final long room) {
		final Moves[] byGate = new Moves[3];
		for (int gate = 0; gate < 3; gate++)
			byGate[gate] = new Moves(game, road, gate, false);
		// The stages with a table of their own, and the moves they are entered by.
		final int[] own = new int[stages];
		final long[][] entries = new long[stages][];
		for (int owed = 1; owed <= stages; owed++) {
			// Round 291, the owner's grid rule: a car owing every event may use
			// the grid; at every other stage it has left it.
			final int gate = ORDER[(stages - owed) % 3];
			final boolean fromGrid = owed == stages && byGate[gate].barred;
			final Moves moves = fromGrid ? new Moves(game, road, gate, true) : byGate[gate];
			final long[] now = entries(moves, owed);
			int shift = -1;
			for (int k = fromGrid ? -1 : distinct - 1; k >= 0 && shift < 0; k--)
				if ((owed - own[k]) % 3 == 0 && (shift = shift(entries[k], now)) >= 0) {
					tables[owed - 1] = tables[own[k] - 1];
					later[owed - 1] = later[own[k] - 1] + shift;
				}
			if (shift >= 0)
				continue;
			if ((distinct + 1) * tableBytes(road) > room)
				return false;
			own[distinct] = owed;
			entries[distinct++] = now;
			final long[] order = now.clone();
			Arrays.sort(order);
			later[owed - 1] = order.length == 0 ? 0 : (int) (order[0] >>> 32) - 1;
			tables[owed - 1] = flood(game, moves.free, order, later[owed - 1]);
		}
		return true;
	}

	/** The moves through the next gate from which the finish can be reached, in the lower half, each with the distance
	 *  before it in the upper. */
	private long[] entries(final Moves moves, final int owed) {
		final int[] finishing = owed <= 3 ? moves.finishing : new int[0]; // on the last lap the line is the finish
		final long[] found = new long[moves.passing.length + finishing.length];
		int n = 0;
		for (final long m : moves.passing) {
			final int events = (int) (m >>> 32), move = (int) m, row = move / SPAN;
			if (events >= owed)
				continue;
			final int rest = movesToFinish(owed - events, road.landing(row / SPAN, row % SPAN, move % SPAN));
			if (rest != Integer.MAX_VALUE)
				found[n++] = rest + 1L << 32 | move;
		}
		for (final int move : finishing)
			found[n++] = 1L << 32 | move;
		return Arrays.copyOf(found, n);
	}

	/** How much farther the second list's moves are, or -1 where they are not the same moves, all farther by one number. */
	private static int shift(final long[] before, final long[] now) {
		if (now.length != before.length)
			return -1;
		if (now.length == 0)
			return 0;
		final long shift = now[0] - before[0];
		for (int i = 0; i < now.length; i++)
			if (now[i] - before[i] != shift)
				return -1;
		return (int) shift == 0 ? (int) (shift >>> 32) : -1;
	}

	/** One stage: the distances, less {@code first}, of all states from which free moves lead to one of the entries, which come
	 *  in the order of theirs. */
	private short[] flood(final RaceGame game, final int[] free, final long[] entries, final int first) {
		final short[] table = new short[road.count * RoadMoves.STATES];
		final int[] seen = new int[road.legal.length];
		// Every move costs one, so going level by level keeps the values exact.
		Level level = new Level(seen.length), next = new Level(seen.length);
		int distance = 0;
		for (int i = 0; i < entries.length || level.size > 0;) {
			game.checkPreparation();
			distance = level.size > 0 ? distance + 1 : (int) (entries[i] >>> 32);
			if (distance - first > 0xffff)
				throw new IllegalStateException("optimal potential distance exceeds storage range");
			final short value = (short) (distance - first);
			for (int k = 0; k < level.size; k++) {
				final int row = level.rows[k];
				for (int left = level.states[row]; left != 0; left &= left - 1) {
					final int state = row * SPAN + Integer.numberOfTrailingZeros(left);
					final int move = road.cameFrom(state) * RoadMoves.STATES + state % RoadMoves.STATES;
					if (RoadMoves.has(free, move))
						arrive(move, value, table, seen, next);
				}
				level.states[row] = 0;
			}
			for (; i < entries.length && entries[i] >>> 32 == distance; i++)
				arrive((int) entries[i], value, table, seen, next);
			final Level done = level;
			level = next;
			next = done;
			next.size = 0;
		}
		return table;
	}

	/** The states that can make this move next get their distance, those that have none yet. */
	private static void arrive(final int move, final short value, final short[] table, final int[] seen, final Level next) {
		final int row = move / SPAN, vx = row % SPAN, bits = 7 << move % SPAN >>> 1 & RoadMoves.ROW;
		for (int r = vx == 0 ? row : row - 1; r <= (vx == SPAN - 1 ? row : row + 1); r++) {
			final int fresh = bits & ~seen[r];
			if (fresh == 0)
				continue;
			seen[r] |= fresh;
			next.add(r, fresh);
			for (int left = fresh; left != 0; left &= left - 1)
				table[r * SPAN + Integer.numberOfTrailingZeros(left)] = value;
		}
	}

	/**
	 * The move a car alone on the track should make: the successor with the
	 * lowest distance-to-finish. Ties go to the first direction in enum order,
	 * so the choice is reproducible. Returns null when no successor has a
	 * value, which leaves the caller on its ordinary policy. The moves of the
	 * mask {@code leftOut} (Direction ordinals) are not taken, unless they finish.
	 */
	Direction bestMove(final RaceGame game, final int x, final int y, final int vx, final int vy,
			final int remaining, final int leftOut) {
		if (remaining <= 0 || remaining > stages)
			return null;
		final int pending = ORDER[(stages - remaining) % 3];
		Direction best = null;
		int bestValue = Integer.MAX_VALUE;
		for (final Direction d : Direction.values()) {
			final int nvx = vx + d.dx, nvy = vy + d.dy;
			if (nvx < -VMAX || nvx > VMAX || nvy < -VMAX || nvy > VMAX)
				continue;
			final int nx = x + nvx, ny = y + nvy;
			final int events = game.gateEventsOnMove(pending, x, y, nx, ny);
			final int after = remaining - events;
			if (after == 0) {
				if (game.aiFinishRunUpLegal(x, y, nx, ny))
					return d;
				continue;
			}
			if (nx < 0 || ny < 0 || nx >= road.width || ny >= road.height
					|| !game.aiMoveLegal(x, y, nx, ny))
				continue;
			final int value = movesToFinish(after, nx, ny, nvx, nvy);
			if (value < bestValue && (leftOut >>> d.ordinal() & 1) == 0) {
				bestValue = value;
				best = d;
			}
		}
		return best;
	}

	long retainedBytes() { return distinct * tableBytes(road); }

	/** A course's moves while one gate is the next. */
	private static final class Moves {
		/** The legal moves that meet no gate event, as rows like RoadMoves.legal. */
		final int[] free;
		/** The other legal moves, in the lower half of a number, and their events, in the upper. */
		final long[] passing;
		/** The moves that end the last lap: over the line, and on the way through every gate still open. */
		final int[] finishing;
		/** Is a move missing because it touches the pocket, the part of the grid beside the corridor? */
		final boolean barred;

		/** All of them with {@code grid}; without it none may touch the pocket. */
		Moves(final RaceGame game, final RoadMoves road, final int gate, final boolean grid) {
			final int toLine = gate == 0 ? 1 : 4 - gate;
			free = road.legal.clone();
			long[] passes = new long[1024];
			int[] ends = new int[256];
			int passed = 0, ended = 0;
			boolean missing = false;
			for (int place = 1; place < road.count; place++) {
				if ((place & 0xFF) == 0)
					game.checkPreparation();
				final int x = road.xs[place], y = road.ys[place];
				final boolean plain = game.meetsNoGate(x, y) && (grid || !road.touchesPocketFrom(place)); // nearly all
				final boolean nearLine = Reachability.cellNearSegment(game.lapGates[0], x, y, 2 * VMAX + 5);
				for (int row = place * SPAN; row < (place + 1) * SPAN; row++) {
					final int nx = x + row % SPAN - VMAX;
					for (int left = plain ? 0 : free[row]; left != 0; left &= left - 1) {
						final int bit = Integer.numberOfTrailingZeros(left), ny = y + bit - VMAX;
						final int events = game.gateEventsOnMove(gate, x, y, nx, ny);
						final boolean touches = !grid && game.touchesPocket(x, y, nx, ny, false);
						if (events == 0 && !touches)
							continue;
						free[row] &= ~(1 << bit);
						missing |= touches;
						if (touches)
							continue;
						if (passed == passes.length)
							passes = Arrays.copyOf(passes, 2 * passed);
						passes[passed++] = (long) events << 32 | row * SPAN + bit;
					}
					for (int left = nearLine ? road.finishing[row] : 0; left != 0; left &= left - 1) {
						final int bit = Integer.numberOfTrailingZeros(left), ny = y + bit - VMAX;
						if (game.gateEventsOnMove(gate, x, y, nx, ny) != toLine)
							continue;
						// A finish may land beyond the course: then the table of moves does not know it.
						if (!grid && game.touchesPocket(x, y, nx, ny, true)) {
							missing = true;
							continue;
						}
						if (ended == ends.length)
							ends = Arrays.copyOf(ends, 2 * ended);
						ends[ended++] = row * SPAN + bit;
					}
				}
			}
			passing = Arrays.copyOf(passes, passed);
			finishing = Arrays.copyOf(ends, ended);
			barred = missing;
		}
	}

	/** The states of one distance, as rows of bits, and the rows that hold any. */
	private static final class Level {
		final int[] states, rows;
		int size;

		Level(final int count) {
			states = new int[count];
			rows = new int[count];
		}

		void add(final int row, final int found) {
			if (states[row] == 0)
				rows[size++] = row;
			states[row] |= found;
		}
	}
}
