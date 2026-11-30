package com.weather.sensor.service;

import com.weather.sensor.dto.AverageResponse;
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

    // Get the average reading for a given metric type, sensor ID (optional), and time range.
    public AverageResponse getAverage(MetricType metricType, String sensorId,
                                      LocalDateTime from, LocalDateTime to) {
        Double average = (sensorId == null)
                ? repository.averageForAllSensors(metricType, from, to)
                : repository.averageForSensor(sensorId, metricType, from, to);

        return new AverageResponse(metricType, sensorId, from, to, average);
    }
}
