package tr.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Round 359: the places of a course and the moves an AI car has on each. A place is a board cell a legal move can start
 * from: a cell of the corridor or of the starting grid, or one of the few cells beyond a closing edge from which a move
 * leads back in. There are 3 to 40 times fewer places than cells, and the maps count their states by place.
 *
 * <p>A place's moves are 25 rows of 25 bits: row dx + 12, bit dy + 12. The legal ones are exactly those of the referee
 * (RaceGame.isMoveLegalGeometryExact), found with far fewer questions. The walls are asked first, in whole numbers. A
 * move that is left and touches no closing edge either meets the corridor's outline nowhere between its ends, so it lies
 * inside from end to end or not at all: inside where it starts inside, and else where its middle is. Only the other
 * moves, those over a closing edge and those from the grid beside the corridor, have their points tested one by one.
 * Immutable.
 */
final class RoadMoves {
	static final int VMAX = RaceGame.AI_MAX_SPEED, SPAN = 2 * VMAX + 1;
	/** Velocities, and so states, of a place. */
	static final int STATES = SPAN * SPAN;
	/** Every bit of a row. */
	static final int ROW = (1 << SPAN) - 1;

	final int width, height;
	/** The number of places, counting place 0, which stands for every cell that is none: no move starts there. */
	final int count;
	/** Per cell, x * height + y, its place. */
	final int[] placeOf;
	/** Per place its cell; place 0 lies off the board. */
	private final int[] cells;
	final int[] xs, ys;
	/** Rows of moves, SPAN a place: the legal ones, and those that cross the finish line forwards with a legal run-up,
	 *  wherever they land. */
	final int[] legal, finishing;
	/** The legal moves over the pocket, the part of the grid beside the corridor; null where none is: most courses. */
	private final int[] pocket;

	/** What the table was made from: a corridor, the walls and the finish line with its direction. */
	private final Corridor corridor;
	private final Track track;
	private final double[] crossing;

	private RoadMoves(final RaceGame game, final int width, final int height, final int[] placeOf, final int[] cells,
			final int[] legal, final int[] finishing, final int[] pocket) {
		corridor = game == null ? null : game.corridor();
		track = game == null ? null : game.track;
		crossing = game == null ? null : game.crossingIdentity();
		this.pocket = pocket;
		this.width = width;
		this.height = height;
		this.placeOf = placeOf;
		this.cells = cells;
		this.legal = legal;
		this.finishing = finishing;
		count = cells.length;
		xs = new int[count];
		ys = new int[count];
		xs[0] = ys[0] = Integer.MIN_VALUE / 2;
		for (int place = 1; place < count; place++) {
			xs[place] = cells[place] / height;
			ys[place] = cells[place] % height;
		}
	}

	/** A board without walls or finish on which every cell is a place: for tests that fill the maps by hand. */
	static RoadMoves blank(final int width, final int height) {
		final int[] placeOf = new int[width * height], cells = new int[width * height + 1];
		for (int cell = 0; cell < placeOf.length; cell++)
			cells[placeOf[cell] = cell + 1] = cell;
		return new RoadMoves(null, width, height, placeOf, cells, new int[cells.length * SPAN], new int[cells.length * SPAN], null);
	}

	/** Is this still the game's course? A test may move its finish line after the maps were built; the places are the
	 *  same then, the finishing moves are not. */
	boolean describes(final RaceGame game) {
		return corridor == game.corridor() && track == game.track && Arrays.equals(crossing, game.crossingIdentity());
	}

	/** The same table for another game on this course (Reachability's memo). */
	RoadMoves in(final RaceGame game) {
		return new RoadMoves(game, width, height, placeOf, cells, legal, finishing, pocket);
	}

	static RoadMoves of(final RaceGame game) {
		return new Builder(game).build();
	}

	/** Is the move legal? 1 yes, 0 no, -1 not in the table: it starts or lands off the board, where part of the starting
	 *  grid may lie, or is faster than an AI car. */
	int verdict(final int x1, final int y1, final int x2, final int y2) {
		final int dx = x2 - x1 + VMAX, dy = y2 - y1 + VMAX;
		if (x1 < 0 || y1 < 0 || x1 >= width || y1 >= height || x2 < 0 || y2 < 0 || x2 >= width || y2 >= height
				|| dx < 0 || dy < 0 || dx >= SPAN || dy >= SPAN)
			return -1;
		return legal[placeOf[x1 * height + y1] * SPAN + dx] >>> dy & 1;
	}

	/** Does this legal move of an AI car touch the pocket? */
	boolean overPocket(final int x1, final int y1, final int x2, final int y2) {
		return pocket != null && (pocket[placeOf[x1 * height + y1] * SPAN + x2 - x1 + VMAX] >>> y2 - y1 + VMAX & 1) != 0;
	}

	/** Does any of this place's moves? */
	boolean touchesPocketFrom(final int place) {
		if (pocket != null)
			for (int row = place * SPAN; row < (place + 1) * SPAN; row++)
				if (pocket[row] != 0)
					return true;
		return false;
	}

	/** The state index of a car at (x,y), which must be on the board, with a velocity in the AI's range. */
	int state(final int x, final int y, final int vx, final int vy) {
		return (placeOf[x * height + y] * SPAN + vx + VMAX) * SPAN + vy + VMAX;
	}

	/** The place the car of this state came from: its cell less its velocity. 0 where no move starts. */
	int cameFrom(final int state) {
		final int place = state / STATES;
		final int x = xs[place] - state % STATES / SPAN + VMAX, y = ys[place] - state % SPAN + VMAX;
		return x < 0 || y < 0 || x >= width || y >= height ? 0 : placeOf[x * height + y];
	}

	/** The state a legal move of this place leads to; the row and the bit of the move are its new velocity. */
	int landing(final int place, final int row, final int bit) {
		return (placeOf[(xs[place] + row - VMAX) * height + ys[place] + bit - VMAX] * SPAN + row) * SPAN + bit;
	}

	/** Is this state in a set kept as rows? */
	static boolean has(final int[] rows, final int state) {
		return (rows[state / SPAN] >>> state % SPAN & 1) != 0;
	}

	static int size(final int[] rows) {
		int n = 0;
		for (final int row : rows)
			n += Integer.bitCount(row);
		return n;
	}

	private static final class Builder {
		private final RaceGame game;
		private final Corridor corridor;
		private final int width, height;
		private final boolean[] open;
		/** The walls, those longer than LONG, and the edges that close the corridor without being walls: segments of four ints. */
		private final int[][] walls, longWalls, closing;

		Builder(final RaceGame game) {
			this.game = game;
			corridor = game.corridor();
			width = game.gameCols + 1;
			height = game.gameRows + 1;
			open = new boolean[width * height];
			final List<int[]> found = new ArrayList<>();
			for (final List<int[]> border : List.of(game.track.getLeft(), game.track.getRight())) {
				int[] from = null;
				for (final int[] to : border) {
					if (from != null)
						found.add(new int[]{from[0], from[1], to[0], to[1] });
					from = to;
				}
			}
			walls = found.toArray(new int[0][]);
			longWalls = found.stream().filter(w -> Math.hypot(w[2] - w[0], w[3] - w[1]) > LONG).toArray(int[][]::new);
			closing = corridor.closing(found);
		}

		RoadMoves build() {
			for (int x = 0; x < width; x++) {
				game.checkPreparation();
				for (int y = 0; y < height; y++)
					open[x * height + y] = corridor.contains(x, y);
			}
			final int[] placeOf = new int[width * height];
			int[] cells = new int[1024], legal = new int[1024 * SPAN];
			int count = 1;
			final int[] rows = new int[SPAN];
			for (int x = 0; x < width; x++) {
				game.checkPreparation();
				final int column = x;
				final int[][] near = Arrays.stream(walls)
						.filter(w -> Math.min(w[0], w[2]) <= column + VMAX && Math.max(w[0], w[2]) >= column - VMAX)
						.toArray(int[][]::new);
				for (int y = 0; y < height; y++) {
					final int cell = x * height + y;
					if (!open[cell] && !beyondAnOpenEdge(x, y))
						continue;
					int any = 0;
					movesFrom(x, y, near, rows);
					for (final int row : rows)
						any |= row;
					if (any == 0 && !open[cell])
						continue;
					if (count == cells.length) {
						cells = Arrays.copyOf(cells, 2 * count);
						legal = Arrays.copyOf(legal, 2 * count * SPAN);
					}
					System.arraycopy(rows, 0, legal, count * SPAN, SPAN);
					cells[count] = cell;
					placeOf[cell] = count++;
				}
			}
			return new RoadMoves(game, width, height, placeOf, Arrays.copyOf(cells, count), Arrays.copyOf(legal, count * SPAN),
					finishing(cells, count), overPocket(cells, legal, count));
		}

		/** Only a longer wall has cells closer to it than LEAN that do not lie on it. */
		private static final double LONG = 100, LEAN = 1 / LONG;

		/** Can a move lead in from this cell outside? Over an edge that is no wall, a step away; and onto a wall the cell
		 *  leans on: the first point tested on the way, half a cell on or more, is then within the tolerance of 0.005. */
		private boolean beyondAnOpenEdge(final int x, final int y) {
			return within(closing, x, y, 1) || within(longWalls, x, y, LEAN) || corridor.nearGrid(x, y);
		}

		private static boolean within(final int[][] segments, final int x, final int y, final double distance) {
			for (final int[] e : segments)
				if (Corridor.distanceSquared(new double[]{e[0], e[1], e[2], e[3] }, x, y) <= distance * distance)
					return true;
			return false;
		}

		private void movesFrom(final int x, final int y, final int[][] near, final int[] rows) {
			for (int row = 0; row < SPAN; row++) {
				final int nx = x + row - VMAX;
				int bits = 0;
				if (nx >= 0 && nx < width)
					for (int ny = Math.max(0, y - VMAX); ny <= Math.min(height - 1, y + VMAX); ny++)
						if (open[nx * height + ny])
							bits |= 1 << ny - y + VMAX;
				rows[row] = bits;
			}
			for (final int[] wall : near)
				strike(wall, x, y, false, rows);
			final int start = corridor.corridor(x, y);
			final int[] free = new int[SPAN]; // the moves that meet no outline between their ends
			if (start != Corridor.OUTSIDE) {
				System.arraycopy(rows, 0, free, 0, SPAN);
				for (final int[] edge : closing)
					strike(edge, x, y, true, free);
			}
			for (int row = 0; row < SPAN; row++)
				for (int left = start == Corridor.INSIDE ? rows[row] & ~free[row] : rows[row]; left != 0; left &= left - 1) {
					final int bit = Integer.numberOfTrailingZeros(left);
					final int dx = row - VMAX, dy = bit - VMAX;
					if ((free[row] >>> bit & 1) != 0 && corridor.corridor(x + dx / 2.0, y + dy / 2.0) == Corridor.INSIDE)
						continue;
					if (!game.pointsInside(x, y, x + dx, y + dy))
						rows[row] &= ~(1 << bit);
				}
		}

		/** Takes out of the rows every move from (x,y) that meets the segment. Meeting a wall is the referee's
		 *  TrackGeometry.checkIntersect: not with the first or last point of the move alone, and along the wall only
		 *  over some length. With {@code touching} any common point counts. All numbers are whole, so no rounding. */
		private static void strike(final int[] segment, final int x, final int y, final boolean touching, final int[] rows) {
			final int ax = segment[0] - x, ay = segment[1] - y, bx = segment[2] - x, by = segment[3] - y;
			final int west = Math.min(ax, bx), east = Math.max(ax, bx), north = Math.min(ay, by), south = Math.max(ay, by);
			if (west > VMAX || east < -VMAX || north > VMAX || south < -VMAX)
				return;
			final int ex = bx - ax, ey = by - ay, along = ax * ey - ay * ex;
			// A move can only meet it by going at least as far as its near side.
			final int dx0 = west > 0 ? west : -VMAX, dx1 = east < 0 ? east : VMAX;
			final int dy0 = north > 0 ? north : -VMAX, dy1 = south < 0 ? south : VMAX;
			for (int dx = dx0; dx <= dx1; dx++) {
				int row = rows[dx + VMAX];
				for (int dy = dy0; dy <= dy1; dy++) {
					final int bit = 1 << dy + VMAX;
					if ((row & bit) == 0)
						continue;
					final int cross = dx * ey - dy * ex;
					final boolean met;
					if (cross != 0) {
						// Where they meet: move * at = segment * on, both as fractions of |cross|.
						final int size = Math.abs(cross);
						final int at = cross < 0 ? -along : along;
						final int on = cross < 0 ? ay * dx - ax * dy : ax * dy - ay * dx;
						met = on >= 0 && on <= size && (touching ? at >= 0 && at <= size : at > 0 && at < size);
					} else if (along == 0) {
						final int size = ex * ex + ey * ey;
						final int first = -ax * ex - ay * ey, last = (dx - ax) * ex + (dy - ay) * ey;
						final int from = Math.max(0, Math.min(first, last)), to = Math.min(size, Math.max(first, last));
						met = touching ? from <= to : from < to;
					} else
						met = false;
					if (met)
						row &= ~bit;
				}
				rows[dx + VMAX] = row;
			}
		}

		private int[] overPocket(final int[] cells, final int[] legal, final int count) {
			int[] rows = null;
			for (int i = SPAN; i < count * SPAN; i++) {
				final int x = cells[i / SPAN] / height, y = cells[i / SPAN] % height, dx = i % SPAN - VMAX;
				if (!corridor.passesGrid(x, y - VMAX, x + dx, y + VMAX))
					continue;
				for (int left = legal[i]; left != 0; left &= left - 1) {
					final int bit = Integer.numberOfTrailingZeros(left);
					if (!game.touchesPocketExact(x, y, x + dx, y + bit - VMAX, false))
						continue;
					if (rows == null)
						rows = new int[count * SPAN];
					rows[i] |= 1 << bit;
				}
			}
			return rows;
		}

		private int[] finishing(final int[] cells, final int count) {
			final int[] rows = new int[count * SPAN];
			for (int place = 1; place < count; place++) {
				final int x = cells[place] / height, y = cells[place] % height;
				if (game.meetsNoFinish(x, y))
					continue;
				for (int dx = -VMAX; dx <= VMAX; dx++)
					for (int dy = -VMAX; dy <= VMAX; dy++)
						if (game.crossesFinish(x, y, x + dx, y + dy) && game.finishRunUpLegal(x, y, x + dx, y + dy))
							rows[place * SPAN + dx + VMAX] |= 1 << dy + VMAX;
			}
			return rows;
		}
	}
}
