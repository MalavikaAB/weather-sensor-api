package com.weather.sensor.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.weather.sensor.dto.AverageResponse;
import com.weather.sensor.dto.SensorReadingRequest;
import com.weather.sensor.model.MetricType;
import com.weather.sensor.service.SensorReadingService;

@WebMvcTest(SensorReadingController.class)
class SensorReadingControllerTest {

    private static final String SENSOR_ID = "sensor1";
    private static final MetricType METRIC_TYPE = MetricType.TEMPERATURE;
    private static final Instant FROM = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-01-02T00:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SensorReadingService sensorReadingService;

    @Test
    void testSaveReading_validRequest_returnsCreated() throws Exception {
        mockMvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sensorId": "sensor1", "timestamp": "2026-01-01T10:00:00Z", "metrics": {"TEMPERATURE": 22.5, "HUMIDITY": 60.0}}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        verify(sensorReadingService).saveReading(new SensorReadingRequest(SENSOR_ID,
                Instant.parse("2026-01-01T10:00:00Z"),
                Map.of(MetricType.TEMPERATURE, 22.5, MetricType.HUMIDITY, 60.0)));
    }

    @Test
    void testSaveReading_emptyMetrics_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sensorId": "sensor1", "timestamp": "2026-01-01T10:00:00Z", "metrics": {}}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.metrics").exists());

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testSaveReading_sensorIdTooLong_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sensorId": "%s", "timestamp": "2026-01-01T10:00:00Z", "metrics": {"TEMPERATURE": 22.5}}
                                """.formatted("x".repeat(256))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.sensorId").value("size must be between 0 and 255"));

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testSaveReading_invalidMetricType_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sensorId": "sensor1", "timestamp": "2026-01-01T10:00:00Z", "metrics": {"FOO": 22.5}}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testSaveReading_missingTimestamp_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sensorId": "sensor1", "metrics": {"TEMPERATURE": 22.5}}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.timestamp").value("must not be null"));

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testSaveReading_futureTimestamp_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sensorId": "sensor1", "timestamp": "2999-01-01T10:00:00Z", "metrics": {"TEMPERATURE": 22.5}}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.timestamp").value("must be a date in the past or in the present"));

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testGetAverage_forSensor_returnsResponse() throws Exception {
        when(sensorReadingService.getAverage(METRIC_TYPE, SENSOR_ID, FROM, TO))
                .thenReturn(new AverageResponse(METRIC_TYPE, SENSOR_ID, FROM, TO, 25.0, "°C"));

        mockMvc.perform(get("/api/readings/average")
                        .param("metricType", "TEMPERATURE")
                        .param("sensorId", SENSOR_ID)
                        .param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-01-02T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sensorId").value(SENSOR_ID))
                .andExpect(jsonPath("$.average").value(25.0))
                .andExpect(jsonPath("$.unit").value("°C"));
    }

    @Test
    void testGetAverage_withoutSensorId_returnsResponseForAllSensors() throws Exception {
        when(sensorReadingService.getAverage(METRIC_TYPE, null, FROM, TO))
                .thenReturn(new AverageResponse(METRIC_TYPE, null, FROM, TO, 30.0, "°C"));

        mockMvc.perform(get("/api/readings/average")
                        .param("metricType", "TEMPERATURE")
                        .param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-01-02T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sensorId").doesNotExist())
                .andExpect(jsonPath("$.average").value(30.0));
    }

    @Test
    void testGetAverage_invalidMetricType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/readings/average")
                        .param("metricType", "foo")
                        .param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-01-02T00:00:00Z"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testGetAverage_missingFromInput_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/readings/average")
                        .param("metricType", "TEMPERATURE")
                        .param("to", "2026-01-02T00:00:00Z"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sensorReadingService);
    }

    @Test
    void testGetAverage_unexpectedError_returnsInternalServerError() throws Exception {
        when(sensorReadingService.getAverage(METRIC_TYPE, SENSOR_ID, FROM, TO))
                .thenThrow(new RuntimeException("database connection lost"));

        mockMvc.perform(get("/api/readings/average")
                        .param("metricType", "TEMPERATURE")
                        .param("sensorId", SENSOR_ID)
                        .param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-01-02T00:00:00Z"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }
}
