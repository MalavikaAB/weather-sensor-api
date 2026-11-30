package com.weather.sensor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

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
    private static final LocalDateTime FROM = LocalDateTime.of(2026, 1, 1, 0, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2026, 1, 2, 0, 0);

    @Mock
    private SensorReadingRepository sensorReadingRepository;

    @InjectMocks
    private SensorReadingService sensorReadingService;

    @Test
    void testSaveReading() {
        // given
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 1, 10, 0);
        SensorReadingRequest request = new SensorReadingRequest(SENSOR_ID, METRIC_TYPE, 22.5, timestamp);

        // when
        sensorReadingService.saveReading(request);

        // then
        ArgumentCaptor<SensorReading> captor = ArgumentCaptor.forClass(SensorReading.class);
        verify(sensorReadingRepository).save(captor.capture());
        SensorReading saved = captor.getValue();
        assertEquals(SENSOR_ID, saved.getSensorId());
        assertEquals(METRIC_TYPE, saved.getMetricType());
        assertEquals(22.5, saved.getValue());
        assertEquals(timestamp, saved.getTimestamp());
    }

    @Test
    void testGetAverageForAllSensors() {
        // given
        when(sensorReadingRepository.averageForAllSensors(METRIC_TYPE, FROM, TO)).thenReturn(30.0);

        // when
        AverageResponse response = sensorReadingService.getAverage(METRIC_TYPE, null, FROM, TO);

        // then
        assertEquals(new AverageResponse(METRIC_TYPE, null, FROM, TO, 30.0), response);
    }

    @Test
    void testGetAverageForSensor() {
        // given
        when(sensorReadingRepository.averageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO)).thenReturn(25.0);

        // when
        AverageResponse response = sensorReadingService.getAverage(METRIC_TYPE, SENSOR_ID, FROM, TO);

        // then
        assertEquals(new AverageResponse(METRIC_TYPE, SENSOR_ID, FROM, TO, 25.0), response);
    }

    @Test
    void testGetAverageForSensorWithNoReadings() {
        // given
        when(sensorReadingRepository.averageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO)).thenReturn(null);

        // when
        AverageResponse response = sensorReadingService.getAverage(METRIC_TYPE, SENSOR_ID, FROM, TO);

        // then
        assertEquals(new AverageResponse(METRIC_TYPE, SENSOR_ID, FROM, TO, null), response);
    }
}
