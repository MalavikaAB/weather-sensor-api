package com.weather.sensor.model;

public enum MetricType {
    TEMPERATURE("°C"),
    HUMIDITY("%"),
    WIND_SPEED("km/h"),
    PRESSURE("hPa"),
    PRECIPITATION("mm");

    private final String unit;

    MetricType(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }
}
