package engine.seq;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Sequence {

    // intended to have exactly 1 abstract method; allows us to use lambdas:
    @FunctionalInterface 
    public interface Action { void run() throws Exception; }

    private enum Priority { HIGH, MID, LOW, NO }
    
    public record Cue(Action action, Duration delay, Priority priority) { }
    private final List<Cue> cues = new ArrayList<>();

    public Sequence add(
        Action action, Duration delay, Priority priority) {

            cues.add(new Cue(action, delay, priority)); return this;
    }

    public Sequence add(Action action, Duration delay) {
        return add(action, delay, Priority.NO);
    }

    public Sequence add(Action action) { return add(action, Duration.ZERO); }
    public List<Cue> getCues() { return List.copyOf(cues); }

    private class InnerSequence {
    
        
    }
    
}
