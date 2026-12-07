package engine.world;

public class Weather {

    private double temperature;
    private Moisture moisture;
    private Pressure pressure;

    private record Moisture(
        double vapor,
        double saturation
    ) {
        double humidity() {
            return saturation > 0
                ? (vapor / saturation) * 100
                : 0;
        }
    }

    private record Pressure(
        double atmospheric,
        double seaLevel
    ) {}

    public Weather() {
        temperature = 15.0;
        moisture = new Moisture(1.0, 2.0);
        pressure = new Pressure(101.325, 101.325);
    }

    public double humidity() {
        return moisture.humidity();
    }

    public double getTemperature() {
        return temperature;
    }
}