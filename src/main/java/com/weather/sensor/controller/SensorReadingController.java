package com.weather.sensor.controller;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.weather.sensor.dto.AverageResponse;
import com.weather.sensor.model.MetricType;
import com.weather.sensor.service.SensorReadingService;

@RestController
@RequestMapping("/api/readings")
public class SensorReadingController {

    private final SensorReadingService sensorReadingService;

    public SensorReadingController(SensorReadingService sensorReadingService) {
        this.sensorReadingService = sensorReadingService;
    }

    @GetMapping("/average")
    public AverageResponse getAverage(
            @RequestParam MetricType metricType,
            @RequestParam(required = false) String sensorId,
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {
        return sensorReadingService.getAverage(metricType, sensorId, from, to);
    }
}
