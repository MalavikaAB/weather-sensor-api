package com.weather.sensor.repository;

import com.weather.sensor.model.MetricType;
import com.weather.sensor.model.SensorReading;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DataJpaTest
class SensorReadingRepositoryTest {

    @Autowired
    private SensorReadingRepository sensorReadingRepository;

    @BeforeEach
    void setup() {
        sensorReadingRepository.save(new SensorReading("sensor1", MetricType.TEMPERATURE, 25.0, Instant.now().minus(Duration.ofHours(1))));
        sensorReadingRepository.save(new SensorReading("sensor2", MetricType.TEMPERATURE, 35.0, Instant.now().minus(Duration.ofMinutes(30))));
    }

    @Test
    void testAverageForAllSensors() {
        // when
        Double average = sensorReadingRepository.averageForAllSensors(MetricType.TEMPERATURE, Instant.now().minus(Duration.ofHours(2)), Instant.now());

        // then
        assertNotNull(average);
        assertEquals(30.0, average, 0.0); // avg = (25 + 35) / 2 = 30.0
    }

    @Test
    void testAverageForSensor() {
        // when
        Double average = sensorReadingRepository.averageForSensor("sensor1", MetricType.TEMPERATURE, Instant.now().minus(Duration.ofHours(2)), Instant.now());

        // then
        assertNotNull(average);
        assertEquals(25.0, average, 0.0);
    }

    @Test
    void testAverageForSensorWithNoReadings() {
        // when
        Double average = sensorReadingRepository.averageForSensor("sensor3", MetricType.TEMPERATURE, Instant.now().minus(Duration.ofHours(2)), Instant.now());

        // then
        assertNull(average); // since 0 might be a valid reading, we return null to indicate no readings were found.
    }
}

