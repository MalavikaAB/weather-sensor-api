package com.weather.sensor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.weather.sensor.dto.AverageResponse;
import com.weather.sensor.dto.SensorReadingRequest;
import com.weather.sensor.model.MetricType;
import com.weather.sensor.model.SensorReading;
import com.weather.sensor.repository.SensorReadingRepository;

@ExtendWith(MockitoExtension.class)
class SensorReadingServiceTest {

    private static final String SENSOR_ID = "sensor1";
    private static final MetricType METRIC_TYPE = MetricType.TEMPERATURE;
    private static final Instant FROM = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-01-02T00:00:00Z");

    @Mock
    private SensorReadingRepository sensorReadingRepository;

    @InjectMocks
    private SensorReadingService sensorReadingService;

    @Test
    void testSaveReading() {
        // given
        Instant timestamp = Instant.parse("2026-01-01T10:00:00Z");
        Map<MetricType, Double> metrics = Map.of(MetricType.TEMPERATURE, 22.5, MetricType.HUMIDITY, 60.0);
        SensorReadingRequest request = new SensorReadingRequest(SENSOR_ID, timestamp, metrics);

        // when
        sensorReadingService.saveReading(request);

        // then
        ArgumentCaptor<List<SensorReading>> captor = ArgumentCaptor.captor();
        verify(sensorReadingRepository).saveAll(captor.capture());
        List<SensorReading> saved = captor.getValue();
        assertEquals(2, saved.size());
        assertTrue(saved.stream().allMatch(r -> r.getSensorId().equals(SENSOR_ID) && r.getTimestamp().equals(timestamp)));
        assertEquals(metrics, saved.stream().collect(Collectors.toMap(SensorReading::getMetricType, SensorReading::getValue)));
    }

    @Test
    void testGetAverageForAllSensors() {
        // given
        when(sensorReadingRepository.averageForAllSensors(METRIC_TYPE, FROM, TO)).thenReturn(30.0);

        // when
        AverageResponse response = sensorReadingService.getAverage(METRIC_TYPE, null, FROM, TO);

        // then
        assertEquals(new AverageResponse(METRIC_TYPE, null, FROM, TO, 30.0, "°C"), response);
    }

    @Test
    void testGetAverageForSensor() {
        // given
        when(sensorReadingRepository.averageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO)).thenReturn(25.0);

        // when
        AverageResponse response = sensorReadingService.getAverage(METRIC_TYPE, SENSOR_ID, FROM, TO);

        // then
        assertEquals(new AverageResponse(METRIC_TYPE, SENSOR_ID, FROM, TO, 25.0, "°C"), response);
    }

    @Test
    void testGetAverageForSensorWithNoReadings() {
        // given
        when(sensorReadingRepository.averageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO)).thenReturn(null);

        // when
        AverageResponse response = sensorReadingService.getAverage(METRIC_TYPE, SENSOR_ID, FROM, TO);

        // then
        assertEquals(new AverageResponse(METRIC_TYPE, SENSOR_ID, FROM, TO, null, "°C"), response);
    }
}
