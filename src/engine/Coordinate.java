package engine;

public interface Coordinate {

    double distanceTo(Coordinate target);
    Coordinate offset(double dx, double dy);

}
