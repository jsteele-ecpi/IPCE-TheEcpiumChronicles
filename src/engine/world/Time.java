package engine.world;

import engine.time.TimeSource;

public class Time implements TimeSource {
    
    private double delta;
    private double scale = 1.0;

    @Override 
    public double getDelta() {
        return delta;
    }

    public void update(double elapsed) {
        delta = elapsed * scale;
    }

    public double getScale() {
        return this.scale;
    }

    public void setScale(double val) {
        this.scale = val;
    }

}
