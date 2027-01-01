package tr.logic;

import java.util.Arrays;
import java.util.List;

/** Round 363: what the rivals have shown. The cars of a forecast drive by the AI's own policy, as fast as the road allows. Of a rival that
 *  is driven more slowly, by a careful person for example, a forecast says too much, and the car waits behind it where it could pass. So
 *  a rival that has shown its top speed is forecast to drive no faster than that. It has shown it once it has given a move away rather
 *  than drive faster than ever before in this race, though a faster landing was free and no car within twenty cells in front of it on the
 *  road may have held it up, and was no faster in its next two moves either. A belief and no fact: when the rival drives faster after
 *  all, it has shown nothing until it gives a move away at its new speed, and no proof knows of it. (The page's engine:
 *  blood/shown.blood.) */
final class RaceAiShown {
    /** So many moves it must have driven on since: a driver who only errs is faster again at once. */
    private static final int WAIT = 2;
    /** A car in front within so many columns and rows may hold another one up. */
    private static final int HOLDS_UP = 20;
    private static final Direction[] DIRECTIONS = Direction.values();

    /** How many cells further on the road (rx, ry) lies than (x, y), negative behind. */
    interface Road {
        int ahead(int x, int y, int rx, int ry);
    }

    /** A state of a car on its way: the gate that comes next and the gate events that it owes, both 0 on a course without laps, and whether
     *  the starting grid is road for it, as in its own decisions. */
    private record State(int x, int y, int vx, int vy, int gate, int owed, boolean grid) {
        int speed() {
            return Math.max(Math.abs(vx), Math.abs(vy));
        }
    }

    private final RaceGame game;
    /** The exact map of the whole race; null on a course without laps, where the reachability map says the same. */
    private final OptimalPotential map;
    private final RaceAiClosing.Landings legal;
    private final Road road;

    /** legal: the legal landings of a state within the speed limit, in the grid world of game.aiGridLegal. */
    RaceAiShown(final RaceGame game, final OptimalPotential map, final RaceAiClosing.Landings legal, final Road road) {
        this.game = game;
        this.map = map;
        this.legal = legal;
        this.road = road;
    }

    /** By player index the highest speed on an axis at which the forecasts of this decision let each rival drive: the top speed it has
     *  shown, and AI_MAX_SPEED for the others and for the mover. */
    int[] limits(final int mover) {
        final int[] limits = new int[game.players.length];
        Arrays.fill(limits, RaceGame.AI_MAX_SPEED);
        for (int i = 0; i < limits.length; i++) {
            final Player p = game.players[i];
            if (p.getNumber() == mover || p.isFinished())
                continue;
            final int top = topSpeed(p);
            if (top >= RaceGame.AI_MAX_SPEED)
                continue;
            final State[] way = way(p);
            for (int k = 0; k < way.length - 1 - WAIT; k++)
                if (way[k].speed() == top && gaveAway(i, k, way[k])) {
                    limits[i] = top;
                    break;
                }
        }
        return limits;
    }

    /** The highest speed on an axis of this car in the race so far, or one of AI_MAX_SPEED or more where there is one: asked from its newest
     *  move backwards, so a car that drives at that speed is settled soon. */
    private static int topSpeed(final Player p) {
        final List<int[]> cells = p.getHistory();
        int top = Math.max(Math.abs(p.getStartVelocity()[0]), Math.abs(p.getStartVelocity()[1]));
        for (int k = cells.size() - 1; k > 0 && top < RaceGame.AI_MAX_SPEED; k--)
            top = Math.max(top, Math.max(Math.abs(cells.get(k)[0] - cells.get(k - 1)[0]), Math.abs(cells.get(k)[1] - cells.get(k - 1)[1])));
        return top;
    }

    /** Every state of this car so far, its start first. The race moves on only by whole rounds, so the same index is the same round for every
     *  car. */
    private State[] way(final Player p) {
        final List<int[]> cells = p.getHistory();
        final State[] way = new State[cells.size()];
        final boolean laps = game.lapGates != null;
        int vx = p.getStartVelocity()[0], vy = p.getStartVelocity()[1];
        int gate = laps ? p.getStartGate() : 0, owed = laps ? OptimalPotential.remainingEvents(gate, 0, game.totalLaps) : 0;
        boolean leftGrid = game.startZoneA == null;
        for (int k = 0; k < way.length; k++) {
            final int x = cells.get(k)[0], y = cells.get(k)[1];
            if (k > 0) {
                final int[] from = cells.get(k - 1);
                vx = x - from[0];
                vy = y - from[1];
                if (laps) {
                    final int events = game.gateEventsOnMove(gate, from[0], from[1], x, y);
                    gate = (gate + events) % 3;
                    owed -= events;
                }
            }
            leftGrid = leftGrid || !game.startZoneA.contains(x, y);
            way[k] = new State(x, y, vx, vy, gate, owed, laps ? owed == 3 * game.totalLaps : !leftGrid);
        }
        return way;
    }

    /** Did car i give a move away in state k of its way, s, if it drove no faster than it already did: was every one of its fastest free
     *  landings faster than that, with no car that may have held it up? */
    private boolean gaveAway(final int i, final int k, final State s) {
        int held = 0; // the landings on which another car stood, as a mask of Direction ordinals
        for (int j = 0; j < game.players.length; j++) {
            if (j == i)
                continue;
            // Those before it in the turn order had already made their move of that round.
            final List<int[]> cells = game.players[j].getHistory();
            final int m = j < i ? k + 1 : k, last = cells.size() - 1;
            if (m > last || m == last && game.players[j].isFinished())
                continue;
            final int x = cells.get(m)[0], y = cells.get(m)[1];
            if (Math.abs(x - s.x) <= HOLDS_UP && Math.abs(y - s.y) <= HOLDS_UP && road.ahead(s.x, s.y, x, y) > 0)
                return false;
            for (final Direction d : DIRECTIONS)
                if (s.x + s.vx + d.dx == x && s.y + s.vy + d.dy == y)
                    held |= 1 << d.ordinal();
        }
        final int landings = legal(s) & ~held;
        int least = Integer.MAX_VALUE, slower = Integer.MAX_VALUE;
        for (final Direction d : DIRECTIONS) {
            if ((landings >>> d.ordinal() & 1) == 0)
                continue;
            final int turns = turnsAfter(s, d);
            least = Math.min(least, turns);
            if (Math.max(Math.abs(s.vx + d.dx), Math.abs(s.vy + d.dy)) <= s.speed())
                slower = Math.min(slower, turns);
        }
        return least < slower;
    }

    private int legal(final State s) {
        final boolean world = game.aiGridLegal;
        game.aiGridLegal = s.grid;
        try {
            return legal.of(s.x, s.y, s.vx, s.vy);
        } finally {
            game.aiGridLegal = world;
        }
    }

    /** The moves home of a car alone after this move, the gates of the move paid; Integer.MAX_VALUE where it has no way there. */
    private int turnsAfter(final State s, final Direction d) {
        final int vx = s.vx + d.dx, vy = s.vy + d.dy, x = s.x + vx, y = s.y + vy;
        return map == null ? game.reach.turnsToFinish(x, y, vx, vy)
                : map.movesToFinish(s.owed - game.gateEventsOnMove(s.gate, s.x, s.y, x, y), x, y, vx, vy);
    }
}
