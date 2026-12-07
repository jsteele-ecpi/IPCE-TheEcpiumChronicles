package engine.world;

public abstract class Coordinate {
    
    protected final World world;

    protected Coordinate(World world) {
        this.world = world;
    }

    // subclasses MUST implement these
    public abstract double distanceTo(Coordinate target);
    public abstract Coordinate offset(double dx, double dy);

    // Concrete Method shared by all subclasses
    public World getWorld() {
        return world;
    }

}
