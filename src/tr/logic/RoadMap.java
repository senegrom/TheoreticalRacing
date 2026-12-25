package tr.logic;

import java.awt.geom.Line2D;
import java.util.ArrayDeque;
import java.util.Arrays;

/** Round 358: which way is ahead on a lap course. Reachability.distToFinish floods both ways from the finish line, so
 *  over the first half of a lap a cell further on has the larger distance. Here the lap is cut open at one gate, CP1
 *  where that works, and flooded one way from either side of it: every corridor cell holds the steps a car has driven
 *  since the cut and the steps it still has to drive to it, over steps that are legal moves. A step may go diagonally,
 *  so one of the two counts can be blind to the way along a straight: before a bend the steps to come, behind one the
 *  steps since. The cells of one count reach from wall to wall; where a count is blind they lie along the road and are
 *  many, and there the other one is asked. Immutable. */
final class RoadMap {
	/** {@link #ahead}: one of the two cells is not on the road. */
	static final int UNKNOWN = Integer.MIN_VALUE;
	private static final int NONE = Integer.MAX_VALUE;

	/** Per cell the steps since the cut and the steps to it, each 0 to lap - 1; NONE off the road. */
	private final int[][] since, left;
	private final int lap;
	/** How many cells have each count. */
	private final int[] rowSince, rowLeft;

	private RoadMap(final int[][] since, final int[][] left, final int lap) {
		this.since = since;
		this.left = left;
		this.lap = lap;
		rowSince = new int[lap];
		rowLeft = new int[lap];
		for (int x = 0; x < left.length; x++)
			for (int y = 0; y < left[x].length; y++)
				if (left[x][y] == NONE || since[x][y] == NONE)
					left[x][y] = since[x][y] = NONE;
				else { // on the outside of a bend the whole lap is some steps longer than on the inside
					left[x][y] = Math.min(left[x][y], lap - 1);
					since[x][y] = Math.min(since[x][y], lap - 1);
					rowSince[since[x][y]]++;
					rowLeft[left[x][y]]++;
				}
	}

	/** The road of a lap course. Null without laps, and where no gate cuts the lap open: a car cannot drive round from it
	 *  by the other two in single steps, or the road goes on round the gate's end. */
	static RoadMap of(final RaceGame game, final int[][] corridor) {
		if (game.lapGates == null || corridor == null)
			return null;
		for (int cut = 1; cut <= 3; cut++) // CP1, CP2, the finish line
			for (int before = -1; before <= 1; before += 2) { // the side a car comes from: from there it meets the gates in order
				final Line2D gate = game.lapGates[cut % 3];
				final int[][] left = floodFrom(game, corridor, gate, before);
				final int round = least(game, corridor, left, gate, -before);
				final int next = least(game, corridor, left, game.lapGates[(cut + 1) % 3], 0);
				final int last = least(game, corridor, left, game.lapGates[(cut + 2) % 3], 0);
				if (round != NONE && 0 < last && last < next && next < round)
					return new RoadMap(floodFrom(game, corridor, gate, -before), left, round + 1);
			}
		return null;
	}

	/** The steps once round. */
	int lap() {
		return lap;
	}

	/** How many cells further on the road (rx,ry) lies than (x,y): negative behind, half a lap at most either way; UNKNOWN
	 *  where one of them is not on it. */
	int ahead(final int x, final int y, final int rx, final int ry) {
		if (!on(x, y) || !on(rx, ry))
			return UNKNOWN;
		final int driven = shortWay(since[rx][ry] - since[x][y]), saved = shortWay(left[x][y] - left[rx][ry]);
		final boolean bySince = sinceSees(x, y);
		if (bySince == sinceSees(rx, ry))
			return bySince ? driven : saved;
		return Math.abs(driven) >= Math.abs(saved) ? driven : saved; // a bend between them: each count sees a part of the way
	}

	/** Do the steps since the cut tell the way here: do the cells of that count cross the road, not the other's? */
	private boolean sinceSees(final int x, final int y) {
		return rowSince[since[x][y]] <= rowLeft[left[x][y]];
	}

	/** A difference of steps, the short way round the lap. */
	private int shortWay(final int steps) {
		final int cells = Math.floorMod(steps, lap);
		return 2 * cells > lap ? cells - lap : cells;
	}

	private boolean on(final int x, final int y) {
		return inside(left, x, y) && left[x][y] != NONE;
	}

	/** Per corridor cell the fewest legal steps between it and the cells on one side of {@code gate}, none across it. */
	private static int[][] floodFrom(final RaceGame game, final int[][] corridor, final Line2D gate, final int of) {
		final int[][] steps = new int[corridor.length][corridor[0].length];
		final ArrayDeque<int[]> queue = new ArrayDeque<>();
		for (int x = 0; x < steps.length; x++) {
			Arrays.fill(steps[x], NONE);
			for (int y = 0; y < steps[x].length; y++)
				if (side(gate, x, y) == of && stepsAcross(game, corridor, gate, x, y)) {
					steps[x][y] = 0;
					queue.add(new int[] { x, y });
				}
		}
		while (!queue.isEmpty()) {
			final int[] cell = queue.remove();
			for (int k = 0; k < 9; k++) {
				final int nx = cell[0] + k % 3 - 1, ny = cell[1] + k / 3 - 1;
				if (inside(corridor, nx, ny) && corridor[nx][ny] != NONE && steps[nx][ny] == NONE
						&& !across(gate, cell[0], cell[1], nx, ny) && game.isMoveLegalGeometryCached(nx, ny, cell[0], cell[1])) {
					steps[nx][ny] = steps[cell[0]][cell[1]] + 1;
					queue.add(new int[] { nx, ny });
				}
			}
		}
		return steps;
	}

	/** The least count of the cells with a legal step across {@code gate}, on one side of it or on both ({@code of} 0);
	 *  NONE where the flood reaches none of them. */
	private static int least(final RaceGame game, final int[][] corridor, final int[][] steps, final Line2D gate,
			final int of) {
		int least = NONE;
		for (int x = 0; x < steps.length; x++)
			for (int y = 0; y < steps[x].length; y++)
				if (steps[x][y] < least && (of == 0 || side(gate, x, y) == of) && stepsAcross(game, corridor, gate, x, y))
					least = steps[x][y];
		return least;
	}

	private static boolean stepsAcross(final RaceGame game, final int[][] corridor, final Line2D gate, final int x,
			final int y) {
		if (corridor[x][y] == NONE || gate.ptSegDist(x, y) > 1.5)
			return false;
		for (int k = 0; k < 9; k++) {
			final int nx = x + k % 3 - 1, ny = y + k / 3 - 1;
			if (inside(corridor, nx, ny) && corridor[nx][ny] != NONE && across(gate, x, y, nx, ny)
					&& game.isMoveLegalGeometryCached(x, y, nx, ny))
				return true;
		}
		return false;
	}

	private static boolean across(final Line2D gate, final int x, final int y, final int nx, final int ny) {
		return side(gate, x, y) != side(gate, nx, ny) && gate.intersectsLine(x, y, nx, ny);
	}

	/** The side of the gate's line a cell lies on, -1 or 1; a cell on the line counts to the second. */
	private static int side(final Line2D gate, final int x, final int y) {
		final double turn = (gate.getX2() - gate.getX1()) * (y - gate.getY1())
				- (gate.getY2() - gate.getY1()) * (x - gate.getX1());
		return turn < 0 ? -1 : 1;
	}

	private static boolean inside(final int[][] map, final int x, final int y) {
		return x >= 0 && y >= 0 && x < map.length && y < map[0].length;
	}
}
