# Weather Sensor API

A Spring Boot REST API for collecting and querying readings from weather sensors, such as temperature, humidity, wind speed, pressure and precipitation.

> Work in progress: the data model and repository are in place; REST endpoints are not yet implemented.

## Tech stack

- Java 21
- Spring Boot 4.2 (Web MVC, Data JPA)
- H2 in-memory database
- Gradle

## Getting started

### Prerequisites

- JDK 21

You don't need to install Gradle; the included wrapper (`gradlew`) downloads it.

### Run the application

```bash
./gradlew bootRun
```

On Windows:

```bash
gradlew.bat bootRun
```

The application starts on `http://localhost:8080`.

### Run the tests

```bash
./gradlew test
```

## Project structure

```
src/main/java/com/weather/sensor
├── WeatherSensorApiApplication.java   # Application entry point
├── model
│   ├── MetricType.java                # Types of metric a sensor can report
│   └── SensorReading.java             # A single value reported by a sensor
└── repository
    └── SensorReadingRepository.java   # Data access for sensor readings
```

## Data model

Each `SensorReading` stores one value from one sensor at a point in time:

| Field        | Type            | Description                              |
|--------------|-----------------|------------------------------------------|
| `id`         | `Long`          | Auto-generated primary key               |
| `sensorId`   | `String`        | Identifier of the sensor                 |
| `metricType` | `MetricType`    | What was measured (e.g. `TEMPERATURE`)   |
| `value`      | `Double`        | The measured value                       |
| `timestamp`  | `LocalDateTime` | When the reading was taken               |

Supported metric types: `TEMPERATURE`, `HUMIDITY`, `WIND_SPEED`, `PRESSURE`, `PRECIPITATION`.
