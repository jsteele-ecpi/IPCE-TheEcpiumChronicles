package engine.seq;

import engine.TimeSource;

public class Time implements TimeSource {
    
    private double delta;
    
    
    @Override 
    public double getDelta() {
        return delta;
    }

    public void update(double elapsed) {
        delta = elapsed;
    }


}
