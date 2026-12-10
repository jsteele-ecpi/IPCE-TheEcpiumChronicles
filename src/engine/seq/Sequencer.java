package engine.seq;

import engine.seq.Sequence;
import java.util.Queue;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.Deque;
import java.awt.Frame;

import engine.TimeSource;

public class Sequencer {
    
    private enum Mode { BLOCKING, NONBLOCKING, EXCLUSIVE, }
    private enum State { PAUSED, RUNNING, STANDBY, COMPLETE }
    public  enum Approach { BEFORE, DURING, AFTER }

    private final Queue<Sequence> seqs = new ArrayDeque<>();
    private State state = State.STANDBY;
    private double deltaT;

    private static class Context {
        private final Queue<Sequence> pending = new ArrayDeque<>();
        private final Deque<Frame> stack = new ArrayDeque<>();
    }

    private static class SeqClock implements TimeSource {

        private long lastTick;
        private double delta;

        private SeqClock() { lastTick = System.nanoTime(); }

        @Override
        public double getDelta() { return delta; }

        private void update() {
            long now = System.nanoTime(); // immune to OS system-clock adjustments or NTP syncs
            delta = (now - lastTick) / 1_000_000_000.0; // nanosecond
            lastTick = now;
        }

        private void reset() { lastTick = System.nanoTime(); delta = 0; }
    }

    public void add(Sequence seq) { seqs.add(seq); }
    public State getState() { return state; }
    public int pending() { return seqs.size(); }

    public void play(Sequence seq) throws Exception {
        state = State.RUNNING;

        try {
            for (Sequence.Cue cue : seq.getCues()) {
                long delay = cue.delay().toMillis();

                if (delay > 0) { Thread.sleep(delay); }
                cue.action().run();
            }
            state = State.COMPLETE;

        } finally {
            if (state == State.RUNNING) { state = State.STANDBY; }
        }
    } // end play()
}
