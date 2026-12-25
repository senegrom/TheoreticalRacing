package tr.logic;

import java.awt.geom.Area;
import java.util.List;

/**
 * Round 359: where a car may be, by arithmetic on the course's corner points: inside the corridor or on the starting
 * grid, each widened by the tolerance of the referee's shapes. The answers are those of {@code Area.contains} on
 * TrackGeometry.getToleranceExpandedShape (RoadTests holds the two against each other); the shapes themselves
 * are only drawn. A test that gives a game shapes of its own gets a corridor that asks them.
 */
final class Corridor {
	/** The shapes are widened by a round pen of 0.01f: this far, squared, a point off an edge still counts. */
	private static final double NEAR = (double) (0.01f / 2) * (0.01f / 2);
	/** How far past an edge's own rows it is looked up; more than the tolerance. */
	private static final double ROW_MARGIN = 0.01;

	static final int OUTSIDE = 0, ON_EDGE = 1, INSIDE = 2;

	/** The shapes this corridor stands for: RaceGame.corridor() drops it when the game holds others. */
	final Area track, zone;
	/** The corridor's outline and the grid's, as segments of four doubles; null for hand-made shapes. */
	private final double[][] outline, grid;
	/** The grid's bounding box. */
	private final java.awt.geom.Rectangle2D gridBounds;
	/** The outline segments that can matter to a point of a row, from {@code firstRow} on: the corner that closes a loop
	 *  may lie beyond the board. */
	private final double[][][] byRow;
	private final int firstRow;
	/** Two rings of a lap course are filled even-odd, the single ring of a point-to-point course non-zero. */
	private final boolean evenOdd;

	/** @param rings the closed rings of the corridor (each closes back to its first point)
	 *  @param corners the starting grid's corners, {xs, ys} */
	Corridor(final List<List<int[]>> rings, final float[][] corners, final Area track, final Area zone) {
		this.track = track;
		this.zone = zone;
		gridBounds = zone.getBounds2D();
		evenOdd = rings.size() > 1;
		final List<double[]> edges = new java.util.ArrayList<>();
		for (final List<int[]> ring : rings) {
			int[] from = ring.get(ring.size() - 1);
			for (final int[] to : ring) {
				if (from[0] != to[0] || from[1] != to[1])
					edges.add(new double[]{from[0], from[1], to[0], to[1] });
				from = to;
			}
		}
		outline = edges.toArray(new double[0][]);
		grid = new double[corners[0].length][];
		for (int i = 0; i < grid.length; i++) {
			final int j = (i + 1) % grid.length;
			grid[i] = new double[]{corners[0][i], corners[1][i], corners[0][j], corners[1][j] };
		}
		double top = Double.POSITIVE_INFINITY, bottom = Double.NEGATIVE_INFINITY;
		for (final double[] e : edges) {
			top = Math.min(top, Math.min(e[1], e[3]));
			bottom = Math.max(bottom, Math.max(e[1], e[3]));
		}
		firstRow = (int) Math.floor(top - ROW_MARGIN);
		byRow = new double[(int) Math.floor(bottom + ROW_MARGIN) - firstRow + 1][][];
		for (int i = 0; i < byRow.length; i++) {
			final double from = firstRow + i - ROW_MARGIN, to = firstRow + i + 1 + ROW_MARGIN;
			byRow[i] = edges.stream().filter(e -> Math.max(e[1], e[3]) >= from && Math.min(e[1], e[3]) <= to)
					.toArray(double[][]::new);
		}
	}

	/** Shapes made by hand, in tests: whether a point is on an edge or inside is not known, and no edge is. */
	Corridor(final Area track, final Area zone) {
		this.track = track;
		this.zone = zone;
		gridBounds = zone == null ? new java.awt.geom.Rectangle2D.Double() : zone.getBounds2D();
		outline = grid = null;
		byRow = null;
		firstRow = 0;
		evenOdd = false;
	}

	/** Inside the corridor or on the grid. */
	boolean contains(final double x, final double y) {
		return corridor(x, y) != OUTSIDE || onGrid(x, y);
	}

	/** On the starting grid. */
	boolean onGrid(final double x, final double y) {
		if (grid == null)
			return zone.contains(x, y);
		boolean inside = false;
		for (final double[] e : grid) {
			if (distanceSquared(e, x, y) <= NEAR)
				return true;
			if (crossesRay(e, x, y))
				inside = !inside;
		}
		return inside;
	}

	/** The corridor alone: OUTSIDE, ON_EDGE (within the tolerance of its outline) or INSIDE. */
	int corridor(final double x, final double y) {
		if (outline == null)
			return track.contains(x, y) ? ON_EDGE : OUTSIDE;
		final int row = (int) Math.floor(y) - firstRow;
		if (row < 0 || row >= byRow.length)
			return OUTSIDE;
		int winding = 0;
		for (final double[] e : byRow[row]) {
			if (distanceSquared(e, x, y) <= NEAR)
				return ON_EDGE;
			if (crossesRay(e, x, y))
				winding += e[1] < e[3] ? 1 : -1;
		}
		return (evenOdd ? (winding & 1) != 0 : winding != 0) ? INSIDE : OUTSIDE;
	}

	/** The outline's edges that are none of these segments: they close the corridor without being walls. */
	int[][] closing(final List<int[]> walls) {
		if (outline == null)
			return new int[0][];
		return java.util.Arrays.stream(outline).filter(e -> walls.stream().noneMatch(w ->
				w[0] == e[0] && w[1] == e[1] && w[2] == e[2] && w[3] == e[3]
						|| w[0] == e[2] && w[1] == e[3] && w[2] == e[0] && w[3] == e[1]))
				.map(e -> new int[]{(int) e[0], (int) e[1], (int) e[2], (int) e[3] }).toArray(int[][]::new);
	}

	/** On the part of the grid that lies beside the corridor. */
	boolean pocket(final double x, final double y) {
		return onGrid(x, y) && corridor(x, y) == OUTSIDE;
	}

	/** Can a move between these cells meet the grid at all? */
	boolean passesGrid(final int x1, final int y1, final int x2, final int y2) {
		return Math.max(x1, x2) >= gridBounds.getMinX() - 1 && Math.min(x1, x2) <= gridBounds.getMaxX() + 1
				&& Math.max(y1, y2) >= gridBounds.getMinY() - 1 && Math.min(y1, y2) <= gridBounds.getMaxY() + 1;
	}

	/** Within one cell of the grid's outline; of hand-made shapes that is not known. */
	boolean nearGrid(final double x, final double y) {
		if (grid == null)
			return true;
		for (final double[] e : grid)
			if (distanceSquared(e, x, y) < 1)
				return true;
		return false;
	}

	/** Does the segment cross the ray that runs from the point towards larger x? Its upper end counts, its lower not. */
	private static boolean crossesRay(final double[] e, final double x, final double y) {
		return e[1] > y != e[3] > y && x < e[0] + (y - e[1]) * (e[2] - e[0]) / (e[3] - e[1]);
	}

	static double distanceSquared(final double[] e, final double x, final double y) {
		final double dx = e[2] - e[0], dy = e[3] - e[1];
		final double along = Math.max(0, Math.min(1, ((x - e[0]) * dx + (y - e[1]) * dy) / (dx * dx + dy * dy)));
		final double offX = e[0] + along * dx - x, offY = e[1] + along * dy - y;
		return offX * offX + offY * offY;
	}
}
