# Weather Sensor API

A Spring Boot REST API that receives readings from weather sensors (temperature, humidity, wind speed, pressure, precipitation) and returns average values for a sensor or for all sensors over a date range.

## Tech stack

- Java 21
- Spring Boot 4.2 (Web MVC, Data JPA, Validation)
- H2 database (file-based, so data persists across restarts)
- springdoc-openapi (Swagger UI)
- Gradle
- JUnit 5, Mockito, MockMvc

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

### Try it in Swagger UI

Open http://localhost:8080/swagger-ui.html to see and call every endpoint from the browser. The OpenAPI specification is at http://localhost:8080/v3/api-docs.

### Run the tests

```bash
./gradlew test
```

## API

Date-times are ISO-8601 instants and must include a time zone: either `Z` for UTC (e.g. `2026-11-15T10:00:00Z`) or an offset (e.g. `2026-11-15T10:00:00+01:00`). They are stored in UTC, and responses always use UTC. A date-time without a time zone is rejected with `400 Bad Request`. In query parameters, encode `+` as `%2B` (e.g. `2026-11-15T10:00:00%2B01:00`).

### Save a reading

`POST /api/readings`

A sensor sends one or more metrics measured at the same moment:

```json
{
  "sensorId": "sensor1",
  "timestamp": "2026-11-15T10:00:00Z",
  "metrics": {
    "TEMPERATURE": 22.5,
    "HUMIDITY": 60.0,
    "WIND_SPEED": 12.3
  }
}
```

| Field       | Required | Description                                                         |
|-------------|----------|---------------------------------------------------------------------|
| `sensorId`  | Yes      | Identifier of the sensor (not blank)                                |
| `timestamp` | Yes      | When the readings were taken (e.g. `2026-11-15T10:00:00Z`)          |
| `metrics`   | Yes      | At least one metric; keys are metric types (see below), values are the measured values (not null) |

Each metric is stored as a separate reading. All metrics in a request are saved together: if one fails, none are saved.

Responses:
- `201 Created`: the readings were saved (empty body)
- `400 Bad Request`: a field is missing or invalid (see [Error responses](#error-responses))

### Get an average

`GET /api/readings/average`

| Parameter    | Required | Description                                                  |
|--------------|----------|--------------------------------------------------------------|
| `metricType` | Yes      | The metric to average, e.g. `TEMPERATURE`                    |
| `sensorId`   | No       | Average for this sensor only; omit to average all sensors    |
| `from`       | Yes      | Start of the range, **inclusive** (date-time with time zone)  |
| `to`         | Yes      | End of the range, **exclusive** (date-time with time zone)    |

The range includes `from` and excludes `to`. For example, `from=2026-11-01T00:00:00Z&to=2026-12-01T00:00:00Z` covers all of November (UTC).

Example:

```
GET /api/readings/average?metricType=TEMPERATURE&sensorId=sensor1&from=2026-11-01T00:00:00Z&to=2026-12-01T00:00:00Z
```

```json
{
  "metricType": "TEMPERATURE",
  "sensorId": "sensor1",
  "from": "2026-11-01T00:00:00Z",
  "to": "2026-12-01T00:00:00Z",
  "average": 22.5,
  "unit": "°C"
}
```

Responses:
- `200 OK`: `average` is `null` when there are no matching readings, and `sensorId` is omitted when averaging all sensors
- `400 Bad Request`: a required parameter is missing, or the metric type or a date is invalid

### Supported metric types

| Metric          | Unit   |
|-----------------|--------|
| `TEMPERATURE`   | °C     |
| `HUMIDITY`      | %      |
| `WIND_SPEED`    | km/h   |
| `PRESSURE`      | hPa    |
| `PRECIPITATION` | mm     |

Values are sent and returned in these units; the average response includes the unit.

## Error responses

Errors are returned in the standard [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457) format. Validation errors include an `errors` object naming each invalid field:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "instance": "/api/readings",
  "errors": { "timestamp": "must not be null" }
}
```

Unexpected server errors return `500` with a generic message. The details are logged on the server and never sent to the client.

## Data storage

Readings are stored in a file-based H2 database at `./data/weather-db`, so data survives application restarts. The table is created automatically on first start. The `data/` folder is excluded from git.

To start with an empty database, stop the application and delete the `data/` folder.

## Project structure

```
src/main/java/com/weather/sensor
├── WeatherSensorApiApplication.java      # Application entry point
├── controller
│   └── SensorReadingController.java      # REST endpoints
├── dto
│   ├── SensorReadingRequest.java         # POST request body, with validation
│   └── AverageResponse.java              # Average endpoint response
├── exception
│   └── GlobalExceptionHandler.java       # Turns errors into Problem Details responses
├── model
│   ├── MetricType.java                   # Supported metric types
│   └── SensorReading.java                # JPA entity: one reading from one sensor
├── repository
│   └── SensorReadingRepository.java      # Database access and average queries
└── service
    └── SensorReadingService.java         # Business logic
```

## Testing

| Test class                         | Type                           | Covers                                                    |
|------------------------------------|--------------------------------|-----------------------------------------------------------|
| `SensorReadingRepositoryTest`      | Database (`@DataJpaTest`, H2)  | Average queries, including sensor filtering and empty results |
| `SensorReadingServiceTest`         | Unit (Mockito)                 | Saving readings, choosing the right query, building the response |
| `SensorReadingControllerTest`      | Web layer (`@WebMvcTest`)      | Status codes, JSON, request validation and error responses |
| `SensorReadingEndToEndTest`        | End-to-end (`@SpringBootTest` on a random port, in-memory H2) | Real HTTP requests through every layer: saving readings, then getting averages for one sensor and for all sensors, with readings outside the date range ignored |
| `WeatherSensorApiApplicationTests` | Smoke (`@SpringBootTest`)      | The application context starts                            |

## Known limitations

- `from` is not yet checked to be before `to`; a reversed range returns `average: null`.
- No range checks on values (e.g. humidity above 100 % is accepted).
- The same reading posted twice (e.g. a client retry) is stored twice and counted twice in averages.
- Adding a new metric type requires recreating the database (delete `data/`). Hibernate creates `metric_type` as an H2 enum column and `ddl-auto=update` does not change existing columns.

## Production considerations

- **Database and schema:** PostgreSQL, with the schema managed by Liquibase and `ddl-auto=validate`. `metric_type` as `varchar` without a CHECK constraint, so a new metric only needs a new enum value.
- **Duplicates and retries:** a unique constraint on `(sensor_id, metric_type, recorded_at)`, with duplicates returning `409 Conflict` or being ignored (idempotent ingestion).
- **Security:** authentication per sensor (e.g. API keys) and rate limiting on ingestion.
- **Value validation:** allowed ranges per metric type.
