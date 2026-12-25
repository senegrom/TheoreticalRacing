package tr.logic;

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
 * <p>Every move costs one turn and every seed costs one turn, so this is a
 * plain breadth-first search backward from the finish rather than a weighted
 * one. It obeys the referee: a non-final gate passage must be an ordinarily
 * legal move, only the post-line part of a race-ending crossing is exempt. Rivals are not
 * modelled at all, which is exactly why the policy that uses it must first
 * check that none is near.
 */
final class OptimalPotential {

	/** Gate order within a lap: CP1, CP2, then the S/F crossing that scores it. */
	private static final int[] ORDER = {1, 2, 0 };
	/** Unreachable; distances are stored as moves + 1 so zero means "no value". */
	private static final short NONE = 0;

	private static final int VMAX = RoadMoves.VMAX, SPAN = RoadMoves.SPAN;

	/** Round 359: the map counts the states of the course's places (RoadMoves), each once per gate event owed. */
	private final RoadMoves road;
	private final int stages;
	private final short[] dist;

	private OptimalPotential(final RoadMoves road, final int stages) {
		this.road = road;
		this.stages = stages;
		dist = new short[road.count * RoadMoves.STATES * stages];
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
		final short d = dist[road.state(x, y, vx, vy) * stages + remaining - 1];
		return d == NONE ? Integer.MAX_VALUE : Short.toUnsignedInt(d) - 1;
	}

	/** What the map would take if it held every board cell, as it did until round 359. The distance budget is still
	 *  measured so: with its places alone the Nordschleife would fit at three laps too, and its cars would drive
	 *  differently. That is a round of its own. (The heap is asked for what the map really takes, so on a heap below
	 *  2 GB, the browser's for one, more courses get a map than before.) MAX where not even an int could count the
	 *  states. */
	static long boardBytes(final RaceGame game, final int totalLaps) {
		if (game.lapGates == null || totalLaps <= 0) return 0;
		final long entries = (game.gameCols + 1L) * (game.gameRows + 1L) * RoadMoves.STATES * 3 * totalLaps;
		return entries > Integer.MAX_VALUE ? Long.MAX_VALUE : entries * Short.BYTES;
	}

	/** What the map takes. */
	static long distanceBytes(final RaceGame game, final int totalLaps) {
		return (long) game.reach.roadMoves().count * RoadMoves.STATES * 3 * totalLaps * Short.BYTES;
	}

	/**
	 * Build the potential, or return null when the board is too large for the
	 * distance budget (the Nordschleife at three laps; boardBytes) or the total
	 * budget has no room for the map and its pending FIFO.
	 */
	static OptimalPotential build(final RaceGame game, final int totalLaps,
			final long distanceBudgetBytes, final long totalBudgetBytes) {
		if (game.lapGates == null || boardBytes(game, totalLaps) > distanceBudgetBytes)
			return null;
		// The total budget also covers the live frontier. The circular queue
		// retains only pending states and refuses to grow past this allowance.
		final long queueBytes = totalBudgetBytes - distanceBytes(game, totalLaps);
		if (queueBytes < 1024L * Integer.BYTES)
			return null;
		final OptimalPotential map = new OptimalPotential(game.reach.roadMoves(), 3 * totalLaps);
		try {
			map.fill(game, new IntQueue((int) Math.min(Integer.MAX_VALUE, queueBytes / Integer.BYTES)));
		} catch (final FrontierBudgetExceeded ignored) {
			return null;
		}
		return map;
	}

	private void fill(final RaceGame game, final IntQueue frontier) {
		final int[] seen = new int[road.legal.length * stages];
		// Seed every terminal predecessor, including a move that collects
		// CP2 (or CP1 and CP2) before the finish and lands beyond the grid.
		for (int row = SPAN; row < road.finishing.length; row++)
			for (int left = road.finishing[row]; left != 0; left &= left - 1) {
				final int bit = Integer.numberOfTrailingZeros(left), move = row * SPAN + bit;
				final int x = road.xs[row / SPAN], y = road.ys[row / SPAN];
				if (!Reachability.cellNearSegment(game.lapGates[0], x, y, 2 * VMAX + 5))
					continue;
				final int nx = x + row % SPAN - VMAX, ny = y + bit - VMAX;
				for (int remaining = 1; remaining <= 3; remaining++) {
					final int pending = ORDER[(stages - remaining) % 3];
					if (game.gateEventsOnMove(pending, x, y, nx, ny) != remaining)
						continue;
					// Round 291: past CP1 a finish must not touch the pocket.
					if (remaining < stages && game.touchesPocket(x, y, nx, ny, true))
						continue;
					arrive(move, remaining, 2, seen, frontier); // one move, stored as moves + 1
				}
			}
		// The places from which no move meets a gate or the pocket: nearly all.
		final boolean[] plain = new boolean[road.count];
		for (int place = 1; place < road.count; place++) {
			if ((place & 0xFF) == 0)
				game.checkPreparation();
			plain[place] = game.meetsNoGate(road.xs[place], road.ys[place]) && !road.touchesPocketFrom(place);
		}
		// Backward breadth-first search: every edge and every seed costs one
		// move, so FIFO order keeps the values exact.
		game.checkPreparation();
		int polls = 0;
		while (!frontier.isEmpty()) {
			if ((++polls & RaceGame.PREPARATION_POLL_MASK) == 0)
				game.checkPreparation();
			final int cur = frontier.remove();
			final int next = Short.toUnsignedInt(dist[cur]) + 1;
			final int state = cur / stages, rNow = cur % stages + 1;
			final int from = road.cameFrom(state), move = from * RoadMoves.STATES + state % RoadMoves.STATES;
			if (from == 0 || !RoadMoves.has(road.legal, move))
				continue;
			if (plain[from]) {
				arrive(move, rNow, next, seen, frontier);
				continue;
			}
			final int x = road.xs[from], y = road.ys[from];
			final int nx = road.xs[state / RoadMoves.STATES], ny = road.ys[state / RoadMoves.STATES];
			// Round 291, the owner's grid rule: a car owing every event (the first
			// stage) may use the grid; at every later stage it has left it.
			final boolean touches = game.touchesPocket(x, y, nx, ny, false);
			for (int extra = 0; extra <= 3 && rNow + extra <= stages; extra++) {
				final int rPred = rNow + extra;
				if (touches && rPred < stages)
					continue;
				final int pending = ORDER[(stages - rPred) % 3];
				if (game.gateEventsOnMove(pending, x, y, nx, ny) == extra)
					arrive(move, rPred, next, seen, frontier);
			}
		}
	}

	/** The states that can make this move next, owing {@code remaining} events, reach the finish in {@code value} - 1. */
	private void arrive(final int move, final int remaining, final int value, final int[] seen, final IntQueue frontier) {
		if (value > 0xffff)
			throw new IllegalStateException("optimal potential distance exceeds storage range");
		final int row = move / SPAN, vx = row % SPAN, bits = 7 << move % SPAN >>> 1 & RoadMoves.ROW;
		for (int r = vx == 0 ? row : row - 1; r <= (vx == SPAN - 1 ? row : row + 1); r++) {
			final int k = r * stages + remaining - 1;
			int fresh = bits & ~seen[k];
			seen[k] |= fresh;
			for (; fresh != 0; fresh &= fresh - 1) {
				final int key = (r * SPAN + Integer.numberOfTrailingZeros(fresh)) * stages + remaining - 1;
				dist[key] = (short) value;
				frontier.add(key);
			}
		}
	}

	/**
	 * The move a car alone on the track should make: the successor with the
	 * lowest distance-to-finish. Ties go to the first direction in enum order,
	 * so the choice is reproducible. Returns null when no successor has a
	 * value, which leaves the caller on its ordinary policy.
	 */
	Direction bestMove(final RaceGame game, final int x, final int y, final int vx, final int vy,
			final int remaining) {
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
			if (value < bestValue) {
				bestValue = value;
				best = d;
			}
		}
		return best;
	}

	long retainedBytes() { return (long) dist.length * Short.BYTES; }

	private static final class FrontierBudgetExceeded extends RuntimeException {
		private static final long serialVersionUID = 1L;
	}

	/** Circular FIFO: processed states are released immediately. The capacity
	 * is bounded by the caller's construction-memory budget. */
	private static final class IntQueue {
		private int[] data;
		private int head, size;
		private final int maxCapacity;

		IntQueue(final int maxCapacity) {
			this.maxCapacity = Math.max(1024, maxCapacity);
			data = new int[Math.min(1 << 16, this.maxCapacity)];
		}

		boolean isEmpty() { return size == 0; }

		void add(final int value) {
			if (size == data.length) grow();
			int tail = head + size;
			if (tail >= data.length) tail -= data.length;
			data[tail] = value; size++;
		}

		int remove() {
			final int value = data[head];
			if (++head == data.length) head = 0;
			size--; return value;
		}

		private void grow() {
			if (data.length >= maxCapacity)
				throw new FrontierBudgetExceeded();
			final int next = data.length <= maxCapacity / 2 ? data.length << 1 : maxCapacity;
			final int[] larger = new int[next];
			final int first = Math.min(size, data.length - head);
			System.arraycopy(data, head, larger, 0, first);
			System.arraycopy(data, 0, larger, first, size - first);
			data = larger; head = 0;
		}
	}
}
