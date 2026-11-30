package com.weather.sensor.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.weather.sensor.dto.AverageResponse;
import com.weather.sensor.dto.SensorReadingRequest;
import com.weather.sensor.model.MetricType;
import com.weather.sensor.service.SensorReadingService;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/readings")
public class SensorReadingController {

    private final SensorReadingService sensorReadingService;

    public SensorReadingController(SensorReadingService sensorReadingService) {
        this.sensorReadingService = sensorReadingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void saveReading(@Valid @RequestBody SensorReadingRequest request) {
        sensorReadingService.saveReading(request);
    }

    @GetMapping("/average")
    public AverageResponse getAverage(
            @RequestParam MetricType metricType,
            @RequestParam(required = false) String sensorId,
            @Parameter(example = "2026-11-01T00:00:00") @RequestParam LocalDateTime from,
            @Parameter(example = "2026-12-01T00:00:00") @RequestParam LocalDateTime to) {
        return sensorReadingService.getAverage(metricType, sensorId, from, to);
    }
}
