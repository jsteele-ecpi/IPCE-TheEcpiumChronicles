package engine.seq;

import engine.seq.Sequence;
import java.util.Queue;
import java.time.Clock;
import java.util.ArrayDeque;
import engine.TimeSource;

public class Sequencer {
    
    private enum Mode { BLOCKING, NONBLOCKING, EXCLUSIVE, }
    private enum State { PAUSED, RUNNING, STANDBY, COMPLETE }
    public  enum Approach { BEFORE, DURING, AFTER }

    private final Queue<Sequence> seqs = new ArrayDeque<>();
    
    private double deltaT;
    private final Clock clock = new Clock();
    
    private State state = State.STANDBY;

    private static class Clock implements TimeSource {

        private long lastTick;
        private double delta;

        private Clock() {
            lastTick = System.nanoTime();
        }

        @Override
        public double getDelta() {
            return delta;
        }

        private void update() {
            long now = System.nanoTime();

            delta = (now - lastTick) / 1_000_000_000.0;
            lastTick = now;
        }

        private void reset() {
            lastTick = System.nanoTime();
            delta = 0;
        }
    }

    public void add(Sequence seq) {
        seqs.add(seq);
    }

    public State getState() {
        return state;
    }

    public int pending() {
        return seqs.size();
    }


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
            if (state == State.RUNNING) {
                state = State.STANDBY;
            }
        }
    }


}
