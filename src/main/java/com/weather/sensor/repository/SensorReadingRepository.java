package com.weather.sensor.repository;

import com.weather.sensor.model.SensorReading;
import com.weather.sensor.model.MetricType;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    @Query("""
            SELECT AVG(r.value) FROM SensorReading r
            WHERE r.metricType = :metricType
              AND r.timestamp >= :from
              AND r.timestamp < :to
            """)
    Double averageForAllSensors(@Param("metricType") MetricType metricType,
                                @Param("from") LocalDateTime from,
                                @Param("to") LocalDateTime to);

    @Query("""
            SELECT AVG(r.value) FROM SensorReading r
            WHERE r.sensorId = :sensorId
              AND r.metricType = :metricType
              AND r.timestamp >= :from
              AND r.timestamp < :to
            """)
    Double averageForSensor(@Param("sensorId") String sensorId,
                            @Param("metricType") MetricType metricType,
                            @Param("from") LocalDateTime from,
                            @Param("to") LocalDateTime to);
}
