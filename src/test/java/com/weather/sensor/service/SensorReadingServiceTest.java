package com.weather.sensor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.weather.sensor.model.MetricType;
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
    void testGetAverageForAllSensors() {
        // given
        when(sensorReadingRepository.averageForAllSensors(METRIC_TYPE, FROM, TO)).thenReturn(30.0);

        // when
        Double average = sensorReadingService.getAverageForAllSensors(METRIC_TYPE, FROM, TO);

        // then
        assertEquals(30.0, average);
    }

    @Test
    void testGetAverageForSensor() {
        // given
        when(sensorReadingRepository.averageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO)).thenReturn(25.0);

        // when
        Double average = sensorReadingService.getAverageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO);

        // then
        assertEquals(25.0, average);
    }

    @Test
    void testGetAverageForSensorWithNoReadings() {
        // given
        when(sensorReadingRepository.averageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO)).thenReturn(null);

        // when
        Double average = sensorReadingService.getAverageForSensor(SENSOR_ID, METRIC_TYPE, FROM, TO);

        // then
        assertNull(average);
    }
}
