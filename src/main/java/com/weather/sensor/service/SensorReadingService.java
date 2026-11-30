package com.weather.sensor.service;

import com.weather.sensor.model.MetricType;
import com.weather.sensor.repository.SensorReadingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SensorReadingService {
    private final SensorReadingRepository repository;

    public SensorReadingService(SensorReadingRepository repository) {
        this.repository = repository;
    }

    public Double getAverageForAllSensors(MetricType metricType, LocalDateTime from, LocalDateTime to) {
        return repository.averageForAllSensors(
                metricType,
                from,
                to
        );
    }

    public Double getAverageForSensor(String sensorId, MetricType metricType, LocalDateTime from, LocalDateTime to) {
        return repository.averageForSensor(
                sensorId,
                metricType,
                from,
                to
        );
    }
}
