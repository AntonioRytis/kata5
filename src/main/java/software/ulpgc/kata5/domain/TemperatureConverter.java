package software.ulpgc.kata5.domain;

public class TemperatureConverter {
    private static final double ABSOLUTE_ZERO = -273.15;
    private final boolean includesKelvin;

    public TemperatureConverter(boolean includesKelvin) {
        this.includesKelvin = includesKelvin;
    }

    public Conversion convert(double celsius) {
        if (celsius < ABSOLUTE_ZERO) throw new InvalidTemperatureException("la temperatura no puede ser menor que " + ABSOLUTE_ZERO + " ºC");
        return new Conversion(celsius, round(celsius * 9 / 5 + 32), includesKelvin ? round(celsius - ABSOLUTE_ZERO) : null);
    }

    private double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}