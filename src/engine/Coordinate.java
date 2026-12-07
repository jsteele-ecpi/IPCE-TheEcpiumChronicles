package engine;

public interface Coordinate {

    public record Coord(double x, double y) implements Coordinate { }
    // double distanceTo(Coordinate target);
    // Coordinate offset(double dx, double dy);

}
