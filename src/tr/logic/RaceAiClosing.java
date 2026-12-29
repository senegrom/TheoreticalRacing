package tr.logic;

import java.util.Arrays;

/** Round 362: the burden is on every car never to enter a state a rival can close. A car is closed when it has no free landing
 *  with a way home left: it may go on for a few legal moves, but only into a wall. Before its last lap a car has a way home if it
 *  can go round for ever, on the last if it can reach the finish. In a duel a real decision asks of a landing in how many of its
 *  own moves the rival can close it, whatever the car does (closesIn), and leaves some landings out (closedLandings). (The page's
 *  engine: blood/closing.blood.) */
final class RaceAiClosing {
    /** A landing that the rival cannot close within the moves that are looked at. */
    static final int OPEN = 99;
    /** So many moves of the rival a real decision looks at. */
    static final int MOVES = 8;
    /** So many positions one search visits at most. A search that runs out finds nothing. */
    private static final int BUDGET = 20_000;
    private static final Direction[] DIRECTIONS = Direction.values();

    /** The landings of a state that are legal in the decider's grid world, within the speed limit and alive (Reachability.isAlive: on a
     *  lap course a car can go round for ever from there), as a mask of Direction ordinals. */
    interface Landings {
        int of(int x, int y, int vx, int vy);
    }

    /** The moves that a car alone still needs to the finish; Integer.MAX_VALUE where it has no way there. */
    interface Home {
        int turns(int lap, int gate, int x, int y, int vx, int vy);
    }

    private record Car(int x, int y, int vx, int vy, int lap, int gate) {
        static Car of(final Player p) {
            return new Car(p.getPosition()[0], p.getPosition()[1], p.getVelocity()[0], p.getVelocity()[1], p.getLap(), p.getNextGate());
        }

        Car after(final Direction d, final RaceGame.MoveResult r) {
            return new Car(x + vx + d.dx, y + vy + d.dy, vx + d.dx, vy + d.dy, r.lapAfter(), r.gateAfter());
        }

        boolean keepsTheLimit(final Direction d) {
            return !RaceGame.aiVelocityOutOfRange(vx + d.dx, vy + d.dy);
        }

        boolean lands(final Direction d, final Car on) {
            return x + vx + d.dx == on.x && y + vy + d.dy == on.y;
        }
    }

    private final RaceGame game;
    private final Landings landings;
    private final Home home;
    /** So many moves of the rival are looked at, 15 at most. */
    private final int horizon;
    /** What is known of a state: its key, for how many moves it is steady at least, and at most. A newer one takes an older one's
     *  place. It holds for one course: a new Reachability needs a new RaceAiClosing. */
    private final long[] steadies = new long[1 << 16];
    private int left;

    RaceAiClosing(final RaceGame game, final Landings landings, final Home home, final int horizon) {
        this.game = game;
        this.landings = landings;
        this.home = home;
        this.horizon = horizon;
        Arrays.fill(steadies, -1L);
    }

    /** The landings, as a mask of Direction ordinals, that a car in a duel leaves out: those that are none, with no way home, and those
     *  that the rival can close, while another one is open. Where none is, and for a car that has nothing to lose, only those after
     *  which the rival holds a certified win (RaceAiDuelSearch.closedAfter): an AI plays that at once, while the longer lines may be
     *  found by nobody. */
    int closedLandings(final int mover) {
        int closed = 0;
        if (!nothingToLose(duel(mover))) {
            for (final Direction d : DIRECTIONS)
                if (closesIn(mover, d) != OPEN)
                    closed |= 1 << d.ordinal();
            if (closed != 0x1FF)
                return closed;
            closed = 0;
        }
        for (final Direction d : DIRECTIONS)
            if (RaceAiDuelSearch.closedAfter(game, mover, d) > 0)
                closed |= 1 << d.ordinal();
        return closed;
    }

    /** Is the mover behind its one live rival, and in its last lap or on a course without laps? A crash takes nothing from it but what the
     *  rest of the race could still bring. Before that it is much, for the rival may err. Now it is little, and a pass that is there
     *  has to be tried. */
    private boolean nothingToLose(final Duel duel) {
        return (game.lapGates == null || duel.mine.lap + 1 >= game.totalLaps) && turns(duel.mine) > turns(duel.theirs);
    }

    private record Duel(Car mine, Car theirs) {}

    /** The mover and its one live rival; null where it has none, or more than one. */
    private Duel duel(final int mover) {
        Player me = null, rival = null;
        for (final Player p : game.players) {
            if (p.isFinished())
                continue;
            if (p.getNumber() == mover)
                me = p;
            else if (rival == null)
                rival = p;
            else
                return null;
        }
        return me == null || rival == null ? null : new Duel(Car.of(me), Car.of(rival));
    }

    private int turns(final Car c) {
        return home.turns(c.lap, c.gate, c.x, c.y, c.vx, c.vy);
    }

    /** Once the mover has played d, in how many of its own moves can the one live rival, which moves next, close that landing? Its
     *  certified wins (RaceAiDuelSearch.closedAfter) count too, for in them it may give its own way home away. OPEN where it cannot;
     *  0 where d is no free legal landing with a way home. Shortly before the race's turn limit, which retires cars, nothing is
     *  asked. */
    int closesIn(final int mover, final Direction d) {
        final Duel duel = duel(mover);
        if (duel == null || game.lapGates != null && game.turnCount() + 60L > (long) game.totalLaps * 750 * game.players.length)
            return OPEN;
        final Car mine = duel.mine, theirs = duel.theirs;
        if (!mine.keepsTheLimit(d))
            return 0;
        final RaceGame.MoveResult first = ruling(mine, d);
        if (first.finishes() || mine.lands(d, theirs) || !wayHome(mine, d, first))
            return 0;
        final Car landed = mine.after(d, first);
        // A car that can finish next is not to be stopped.
        boolean goesOn = false;
        for (final Direction next : DIRECTIONS) {
            final RaceGame.MoveResult r = ruling(landed, next);
            if (r.finishes() && landed.keepsTheLimit(next))
                return OPEN;
            goesOn |= !r.finishes() && wayHome(landed, next, r);
        }
        // The maps count the starting grid as road: beside it, once it is closed, there are landings from which no move leads on.
        if (!goesOn)
            return 0;
        final boolean steady = steady(landed.x, landed.y, landed.vx, landed.vy, horizon);
        // The rival's own finish within four moves is a certified win as well.
        if (steady && horizon >= 4 && !RaceGame.aiVelocityOutOfRange(theirs.vx, theirs.vy) && turns(theirs) > 4)
            return OPEN;
        final int leg = RaceAiDuelSearch.closedAfter(game, mover, d), soonest = leg > 0 ? leg : OPEN;
        if (steady)
            return soonest;
        for (int own = 1; own <= Math.min(horizon, soonest - 1); own++) {
            left = BUDGET;
            if (closes(theirs, landed, own) && left >= 0)
                return own;
        }
        return soonest;
    }

    /** The referee's answer to a move with no car in the way. */
    private RaceGame.MoveResult ruling(final Car c, final Direction d) {
        return game.evaluateMove(c.lap, c.gate, c.x, c.y, c.x + c.vx + d.dx, c.y + c.vy + d.dy, false);
    }

    /** The rival's node: can it close the car within so many moves, this one the first? It keeps a way home itself, and its finish
     *  closes nothing. */
    private boolean closes(final Car rival, final Car car, final int moves) {
        if (!meet(rival, car, moves) || --left < 0)
            return false;
        for (final Direction d : DIRECTIONS) {
            if (rival.lands(d, car))
                continue;
            final RaceGame.MoveResult r = ruling(rival, d);
            if (!r.finishes() && wayHome(rival, d, r) && stuck(rival.after(d, r), car, moves - 1))
                return true;
        }
        return false;
    }

    /** Is this move, which finishes nothing, legal, within the speed limit, and has the car a way home after it? */
    private boolean wayHome(final Car c, final Direction d, final RaceGame.MoveResult r) {
        if (!r.legal() || !c.keepsTheLimit(d))
            return false;
        if (game.lapGates == null || c.lap + 1 < game.totalLaps)
            return (landings.of(c.x, c.y, c.vx, c.vy) >>> d.ordinal() & 1) != 0;
        return turns(c.after(d, r)) != Integer.MAX_VALUE;
    }

    /** The car's node: is every way on closed, by the rival's body now or within so many more of its moves? */
    private boolean stuck(final Car rival, final Car car, final int moves) {
        if (--left < 0)
            return false;
        final RaceGame.MoveResult[] rulings = new RaceGame.MoveResult[DIRECTIONS.length];
        int on = 0;
        for (final Direction d : DIRECTIONS) {
            final RaceGame.MoveResult r = rulings[d.ordinal()] = ruling(car, d);
            if (r.finishes() && car.keepsTheLimit(d))
                return false;
            if (!r.finishes() && !car.lands(d, rival) && wayHome(car, d, r))
                on |= 1 << d.ordinal();
        }
        if (on == 0)
            return true;
        if (moves == 0)
            return false;
        for (final Direction d : DIRECTIONS)
            if ((on >>> d.ordinal() & 1) != 0
                    && steady(car.x + car.vx + d.dx, car.y + car.vy + d.dy, car.vx + d.dx, car.vy + d.dy, moves))
                return false;
        for (final Direction d : DIRECTIONS)
            if ((on >>> d.ordinal() & 1) != 0 && !closes(rival, car.after(d, rulings[d.ordinal()]), moves))
                return false;
        return true;
    }

    /** Can no single rival close this state, from which a car can go round for ever, within so many moves, wherever it is? So it is
     *  where two landings of that kind are each steady for one move less: a rival stands on one of them at most. (Beside the closed
     *  starting grid a few states are called steady that are not.) */
    private boolean steady(final int x, final int y, final int vx, final int vy, final int moves) {
        if (moves == 0)
            return true;
        final int max = RaceGame.AI_MAX_SPEED, span = 2 * max + 1;
        final long key = (((long) x * (game.gameRows + 1) + y) * span * span + (vx + max) * span + vy + max) * 2 + (game.aiGridLegal ? 1 : 0);
        final int slot = (int) (key * 0x9E3779B97F4A7C15L >>> 48);
        int least = 0, most = horizon;
        if (steadies[slot] >> 8 == key) {
            least = (int) (steadies[slot] >> 4 & 15);
            most = (int) (steadies[slot] & 15);
        }
        if (moves <= least)
            return true;
        if (moves > most)
            return false;
        final int on = landings.of(x, y, vx, vy);
        int ways = 0;
        for (final Direction d : DIRECTIONS)
            if (ways < 2 && (on >>> d.ordinal() & 1) != 0 && steady(x + vx + d.dx, y + vy + d.dy, vx + d.dx, vy + d.dy, moves - 1))
                ways++;
        if (ways == 2)
            least = moves;
        else
            most = moves - 1;
        steadies[slot] = key << 8 | least << 4 | most;
        return ways == 2;
    }

    /** Could the two stand on one cell after the same number of moves, up to so many? */
    private static boolean meet(final Car a, final Car b, final int moves) {
        for (int n = 1; n <= moves; n++) {
            final int shift = n * (n + 1);
            if (Math.abs(a.x - b.x + n * (a.vx - b.vx)) <= shift && Math.abs(a.y - b.y + n * (a.vy - b.vy)) <= shift)
                return true;
        }
        return false;
    }
}
