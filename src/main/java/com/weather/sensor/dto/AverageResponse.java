package com.weather.sensor.dto;

import com.weather.sensor.model.MetricType;

import java.time.LocalDateTime;

public record AverageResponse(
        MetricType metricType,
        String sensorId, // can be null for all sensors
        LocalDateTime from,
        LocalDateTime to,
        Double average) {}
