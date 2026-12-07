package engine.world;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import engine.Coordinate;
import engine.Coordinate.Coord3d;
import engine.thing.Thing;
import entity.Entity;

public class World {

    // static final because they're constants shared by every world
    private static final double MASS = 5.972e24;
    private static final double DENS = 5_514.0;
    private static final double DIAM = 12_742;
    private static final double VARI = 0.05;
    private static final long SEED = 42069L;

    private final Random rand = new Random(SEED);
    
    public String name;
    public String galaxy;

    private double stability;
    private double energy;
    private double integrity;

    private Weather weather;
    private Time time;

    private double mass;
    private double diameter;
    private double density;

    private Coord3d there;
    // private Coord3d target;

    private record Axis(
        double length, double angle, Rotation direction//, double curve
    ) {}

    public record GeoCoord(Coord3d position) implements Coordinate {
        public GeoCoord(double latitude, double longitude, double altitude) {
            this(new Coord3d(latitude, longitude, altitude));      
        }

        public double latitude() { return position.x(); }
        public double longitude() { return position.y(); }
        public double altitude() { return position.z(); }
    }
 
    private Map<Long, Entity> entityMap;


    private Map<GeoCoord, Landmark> landmarks;

    private enum Rotation {
        CLOCKWISE, COUNTERCLOCKWISE
    }

    public World(String name, String galaxy){

        this.name = name;
        this.galaxy = galaxy;

        // calculated at slight random
        this.diameter = vary(DIAM, VARI);
        this.density = vary(DENS, VARI);
        this.mass = density * volume() * 1_000_000_000.0;

        this.time = new Time();
        this.weather = new Weather();
        this.landmarks = new HashMap<>();
    }

    public Coordinate locateEntity(Entity target) {
        return there;
    }
    public Coordinate locateThing(Thing target) {
        return there;
    }

    public double radius() {
        return diameter / 2.0;
    }

    public double volume() {
        return (4.0 / 3.0) * Math.PI * Math.pow(radius(), 3);
    }

    private double vary(double base, double percent) {
        return base * (1 + (rand.nextDouble() * 2 - 1) * percent);
    }
}
