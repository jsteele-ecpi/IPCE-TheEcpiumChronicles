package engine;

public interface Coordinate {

    record Coord(double x, double y) implements Coordinate { }
    record Coord3d(double x, double y, double z) implements Coordinate {}
    // double distanceTo(Coordinate target);
    // Coordinate offset(double dx, double dy);

}
