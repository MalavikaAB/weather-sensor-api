package com.weather.sensor.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.weather.sensor.model.MetricType;

import java.time.LocalDateTime;

public record AverageResponse(
        MetricType metricType,
        @JsonInclude(JsonInclude.Include.NON_NULL) String sensorId, // omitted from JSON for all sensors
        LocalDateTime from,
        LocalDateTime to,
        Double average) {}
