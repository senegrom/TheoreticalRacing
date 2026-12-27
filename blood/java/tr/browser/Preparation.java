package tr.browser;

import java.util.concurrent.Semaphore;

/** Holds the thread that works out a course's maps until the probe lets it go: what a page sees meanwhile would otherwise depend on the machine. */
public final class Preparation {
    private static final Semaphore GATE = new Semaphore(0);
    private Preparation() {}
    public static void hold() { GATE.drainPermits(); }
    public static void release() { GATE.release(); }
    /** The thread itself stops here (blood/java/record.py puts the call at its beginning). */
    public static void pass() { GATE.acquireUninterruptibly(); }
}
