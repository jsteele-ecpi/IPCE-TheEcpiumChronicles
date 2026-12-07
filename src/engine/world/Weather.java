package engine.world;

public class Weather {


    private static final double TEMP = 15.0;    // temperature
    private static final double VAPR = 1.0;     // vapor amount
    private static final double PRES = 101.325; // ambient pressure
    private static final double SATB = 0.61094; // saturation base
    private static final double SATX = 17.625;  // saturation coefficient
    private static final double TMPX = 243.04;  // temperature coefficient


    private double temperature;
    private Moisture moisture;
    private Pressure pressure;

    private record Moisture(double vapor) {

        double saturation(double temperature) {
            return SATB * Math.exp((SATX *temperature) / (temperature + TMPX));
        }

        double humidity(double temperature) {
            return (vapor / saturation(temperature)) * 100;
        }
    }

    private record Pressure(
        double atmospheric,
        double seaLevel
    ) {}

    public Weather() {
        temperature = TEMP;
        moisture = new Moisture(VAPR);
        pressure = new Pressure(PRES, PRES);
    }

    public double getTemperature() { return temperature; }
    public double getVapor() { return moisture.vapor(); }
    public double getSaturation() { return moisture.saturation(temperature); }
    public double getHumidity() { return moisture.humidity(temperature); }
    public double getAtmosphericPressure() { return pressure.atmospheric(); }
    public double getSeaLevelPressure() { return pressure.seaLevel(); }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public void setVapor(double vapor) { moisture = new Moisture(vapor); }
}