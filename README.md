# ENERGY

ENERGY is a Spring Boot microservice system for tracking home energy usage, managing users and devices, aggregating
consumption, generating insights, and sending alerts when consumption crosses a threshold.

## Platform Overview

The workspace is split into independent Spring Boot services, each with its own `pom.xml`, source tree, and runtime
port. The services communicate through HTTP, Kafka, MySQL, InfluxDB, Mailpit, Keycloak, and Ollama.

```text
Client -> API Gateway -> domain services
ingestion-service -> Kafka -> usage-service -> InfluxDB
usage-service -> Kafka -> alert-service -> Mailpit/MySQL
insight-service -> usage-service -> Ollama
```

## Services

| Service             | Role                                                   | Default Port | Base Path |
|---------------------|--------------------------------------------------------|--------------|-----------|
| `api-gateway`       | JWT-secured entry point and route dispatcher           | `9000`       | n/a       |
| `user-service`      | User profile CRUD                                      | `5001`       | `/api/v1` |
| `device-service`    | Device CRUD and user-device lookup                     | `5002`       | `/api/v1` |
| `ingestion-service` | Accepts raw energy readings and publishes Kafka events | `5003`       | `/api/v1` |
| `usage-service`     | Stores and aggregates usage data from InfluxDB         | `5004`       | `/api/v1` |
| `alert-service`     | Consumes alert events and sends email notifications    | `5005`       | `/api/v1` |
| `insight-service`   | Generates AI-powered saving tips and summaries         | `5006`       | `/api/v1` |

## Request Flow

1. The client calls the `api-gateway`.
2. The gateway forwards requests to the domain services and protects non-excluded routes with JWT authentication.
3. `ingestion-service` publishes `energy-usage` events to Kafka.
4. `usage-service` consumes `energy-usage`, writes measurements to InfluxDB, and produces `energy-alerts` when a user
   exceeds their threshold.
5. `alert-service` consumes `energy-alerts` and sends email via Mailpit, then stores alert records in MySQL.
6. `insight-service` queries `usage-service` and uses a local Ollama model to generate recommendations.

## Local Prerequisites

- JDK 25
- Maven 3.9+ or the Maven Wrapper in each service directory
- Docker and Docker Compose
- MySQL 8+
- Kafka
- InfluxDB 2.7
- Mailpit
- Keycloak 24+
- Ollama with the `deepseek-coder` model available locally

## Infrastructure

The root `docker-compose.yml` provisions the shared dependencies used by the services:

- MySQL on `3306`
- Kafka on `9094`
- Kafka UI on `8070`
- InfluxDB on `8072`
- Mailpit on `8025` and `1025`
- Keycloak on `8091`

The local application defaults expect:

- MySQL database: `home_energy_tracker`
- MySQL username: `root`
- MySQL password: `password`
- InfluxDB token: `my-token`
- InfluxDB bucket: `usage-bucket`
- InfluxDB organization: `harish`

## Running Locally

1. Start the shared infrastructure from the repository root:

```powershell
docker compose up -d
```

2. Start each Spring Boot service from its own folder:

```powershell
cd user-service
mvnw.cmd spring-boot:run
```

Repeat the same pattern for `device-service`, `ingestion-service`, `usage-service`, `alert-service`, `insight-service`,
and `api-gateway`.

3. Run tests when needed:

```powershell
mvnw.cmd test
```

## API Access

### Gateway URLs

- `http://localhost:9000/api/v1/users/**`
- `http://localhost:9000/api/v1/devices/**`
- `http://localhost:9000/api/v1/ingestions/**`
- `http://localhost:9000/api/v1/insights/**`

### Direct Service URLs

- `user-service`: `http://localhost:5001/api/v1`
- `device-service`: `http://localhost:5002/api/v1`
- `ingestion-service`: `http://localhost:5003/api/v1`
- `usage-service`: `http://localhost:5004/api/v1`
- `alert-service`: `http://localhost:5005/api/v1`
- `insight-service`: `http://localhost:5006/api/v1`

## Service Endpoints

### `user-service`

- `POST /users` create a user
- `GET /users/{id}` fetch a user by id
- `PUT /users/{id}` update a user
- `DELETE /users/{id}` delete a user

### `device-service`

- `POST /devices` create a device
- `GET /devices/{id}` fetch a device by id
- `GET /devices/user/{userId}` fetch all devices for a user
- `PUT /devices/{id}` update a device
- `DELETE /devices/{id}` delete a device

### `ingestion-service`

- `POST /ingestions` accept a raw energy-usage reading and publish it to Kafka

### `usage-service`

- `GET /usages/{userId}?days=3` return per-device usage for a user over the requested period

### `insight-service`

- `GET /insights/saving-tips/{userId}` generate AI-backed saving tips
- `GET /insights/overview/{userId}` generate an AI-backed usage overview

### `alert-service`

- No public HTTP endpoints. It listens to Kafka alert events and sends email notifications.

## Data Storage

- `user-service`, `device-service`, and `alert-service` use MySQL with Flyway-managed schema changes.
- `usage-service` stores time-series usage measurements in InfluxDB.
- `ingestion-service` and `usage-service` exchange events through Kafka topics.
- `alert-service` sends email notifications through Mailpit and records alert history in MySQL.

## Security

- The API gateway acts as the protected entry point.
- JWT validation is configured against Keycloak.
- Excluded routes include actuator endpoints and documentation paths defined in the gateway config.

## Observability

- Several services include structured logging and timing aspects for controller and service execution.
- Spring Boot actuator is enabled in the gateway.
- Kafka UI is available for inspecting topics and message flow.

## Testing

- Each service contains its own test suite under `src/test/java`.
- Integration tests depend on the local infrastructure being available.
- Use the service-level Maven wrapper or Maven commands from the relevant module directory.

## Notes

- The source tree is intentionally modular, so service changes should usually stay inside the owning service directory.
- `user-service/README.md` contains a module-specific readme for the user microservice if you need that service in
  isolation.

