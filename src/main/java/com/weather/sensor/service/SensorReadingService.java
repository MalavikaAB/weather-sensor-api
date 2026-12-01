package com.weather.sensor.service;

import com.weather.sensor.dto.AverageResponse;
import com.weather.sensor.dto.SensorReadingRequest;
import com.weather.sensor.model.MetricType;
import com.weather.sensor.model.SensorReading;
import com.weather.sensor.repository.SensorReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SensorReadingService {
    private final SensorReadingRepository repository;

    public SensorReadingService(SensorReadingRepository repository) {
        this.repository = repository;
    }

    // Save a new sensor reading
    @Transactional
    public void saveReading(SensorReadingRequest request) {
        List<SensorReading> readings = request.metrics().entrySet().stream()
                .map(metric -> new SensorReading(
                        request.sensorId(), metric.getKey(), metric.getValue(), request.timestamp()))
                .toList();

        repository.saveAll(readings);
    }

    // Get the average reading for a given metric type, sensor ID (optional), and time range.
    public AverageResponse getAverage(MetricType metricType, String sensorId,
                                      Instant from, Instant to) {
        Double average = (sensorId == null)
                ? repository.averageForAllSensors(metricType, from, to)
                : repository.averageForSensor(sensorId, metricType, from, to);

        return new AverageResponse(metricType, sensorId, from, to, average, metricType.getUnit());
    }
}
