package com.weather.sensor;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.weather.sensor.dto.SensorReadingRequest;
import com.weather.sensor.model.MetricType;
import com.weather.sensor.repository.SensorReadingRepository;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:e2edb"
)
@AutoConfigureRestTestClient
class SensorReadingEndToEndTest {

    private static final String FROM = "2026-01-01T00:00:00Z";
    private static final String TO = "2026-01-02T00:00:00Z";

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private SensorReadingRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void testSaveReading() {
        saveReading("sensor1", "2026-01-01T10:00:00Z", 25.0);
    }

    @Test
    void testGetAverage() {
        saveReading("sensor1", "2026-01-01T10:00:00Z", 20.0);
        saveReading("sensor1", "2026-01-01T12:00:00Z", 30.0);
        saveReading("sensor2", "2026-01-01T11:00:00Z", 40.0);
        saveReading("sensor1", "2026-01-03T10:00:00Z", 100.0);

        // average for one sensor: (20 + 30) / 2
        restTestClient.get().uri(uriBuilder -> uriBuilder
                        .path("/api/readings/average")
                        .queryParam("metricType", MetricType.TEMPERATURE)
                        .queryParam("sensorId", "sensor1")
                        .queryParam("from", FROM)
                        .queryParam("to", TO)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.sensorId").isEqualTo("sensor1")
                .jsonPath("$.average").isEqualTo(25.0);

        // average for all sensors: (20 + 30 + 40) / 3
        restTestClient.get().uri(uriBuilder -> uriBuilder
                        .path("/api/readings/average")
                        .queryParam("metricType", MetricType.TEMPERATURE)
                        .queryParam("from", FROM)
                        .queryParam("to", TO)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.sensorId").doesNotExist()
                .jsonPath("$.average").isEqualTo(30.0);
    }

    private void saveReading(String sensorId, String timestamp, double temperature) {
        restTestClient.post().uri("/api/readings")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new SensorReadingRequest(sensorId,
                        Instant.parse(timestamp),
                        Map.of(MetricType.TEMPERATURE, temperature)))
                .exchange()
                .expectStatus().isCreated();
    }
}
