package com.weather.sensor.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.weather.sensor.model.MetricType;

import java.time.Instant;

public record AverageResponse(
        MetricType metricType,
        @JsonInclude(JsonInclude.Include.NON_NULL) String sensorId, // omitted from JSON for all sensors
        Instant from,
        Instant to,
        Double average,
        String unit) {}
