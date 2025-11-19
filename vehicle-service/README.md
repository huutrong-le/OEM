# Vehicle Service

This service is part of the EV Warranty Management System and is responsible for managing all vehicle-related information.

## Table of Contents

- [Overview](#overview)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Building the Service](#building-the-service)
  - [Running the Service](#running-the-service)
- [API Endpoints](#api-endpoints)
- [Database](#database)
- [Events](#events)
- [Configuration](#configuration)

## Overview

The Vehicle Service provides functionalities to:

- Register new vehicles.
- Retrieve vehicle information by ID or VIN.
- Update vehicle details.
- Delete vehicles.
- Publish an event when a new vehicle is registered.

## Getting Started

### Prerequisites

- Java 21
- Maven 3.8+
- Docker (for running a PostgreSQL database)

### Building the Service

To build the service and package it into a JAR file, run the following command:

```bash
mvn clean package
```

### Running the Service

You can run the service in two ways:

1.  **As a standalone Spring Boot application:**

    ```bash
    mvn spring-boot:run
    ```

2.  **As a Docker container (recommended):**

    First, build the Docker image:

    ```bash
    docker build -t vehicle-service .
    ```

    Then, run the container:

    ```bash
    docker run -p 8081:8081 \
      -e SPRING_DATASOURCE_URL=jdbc:postgresql://<db_host>:<db_port>/<db_name> \
      -e SPRING_DATASOURCE_USERNAME=<db_user> \
      -e SPRING_DATASOURCE_PASSWORD=<db_password> \
      -e SPRING_RABBITMQ_HOST=<rabbitmq_host> \
      vehicle-service
    ```

    *Note: Replace the placeholders (`<...>`) with your actual database and RabbitMQ connection details.*

## API Endpoints

The service exposes the following RESTful endpoints under the `/api/vehicles` path:

| Method | Endpoint          | Description                  |
| :----- | :---------------- | :--------------------------- |
| `POST` | `/`               | Registers a new vehicle.     |
| `GET`  | `/{id}`           | Retrieves a vehicle by ID.   |
| `GET`  | `/vin/{vin}`      | Retrieves a vehicle by VIN.  |
| `GET`  | `/`               | Retrieves all vehicles.      |
| `PUT`  | `/{id}`           | Updates a vehicle's details. |
| `DELETE`| `/{id}`          | Deletes a vehicle.           |

## Database

The service uses a PostgreSQL database to store vehicle information. The database schema is managed by [Flyway](https://flywaydb.org/) and is defined in the `src/main/resources/db/migration` directory.

The main tables are:

-   `vehicles`: Stores information about each vehicle, including VIN, model, manufacturer, and customer details.
-   `vehicle_parts`: Stores information about the parts of a vehicle, such as the battery and motor.

## Events

When a new vehicle is registered, the service publishes a `VehicleRegisteredEvent` to a RabbitMQ exchange. This event can be consumed by other services (e.g., the Warranty Claim Service) to perform further actions.

-   **Exchange:** `vehicle.exchange`
-   **Routing Key:** `vehicle.registered`

## Configuration

The service can be configured through the `application.yml` file located in `src/main/resources`.

Key configuration properties include:

-   `spring.datasource.*`: Database connection settings.
-   `spring.rabbitmq.*`: RabbitMQ connection settings.
-   `server.port`: The port on which the service runs (default: `8081`).
