# Gemini Project Analysis: EV Warranty Management System

This document provides a comprehensive overview of the EV Warranty Management System project, intended to be used as a context for interacting with the Gemini CLI.

## Project Overview

"OEM EV Warranty Management System
Electric vehicle warranty management software from the manufacturer"

Actors:
"SC Staff
SC Technican
EVM Staff
Admin"
"1. Functions for Service Center (SC Staff, SC Technican)
a. Manage vehicle & customer records
+ Register vehicle by VIN.
+ Attach serial number of spare parts installed on vehicle.
+ Save service & warranty history.
b. Process warranty requests
+ Create warranty claim to send to manufacturer.
+ Attach inspection report, images, diagnostic information.
+ Track request status (sent – ​​pending – accepted – processed).
c. Perform warranty
+ Receive spare parts from manufacturer.
+ Manage repair/replacement progress.
+ Update warranty results and handover vehicle.
d. Implement campaigns from manufacturer (Recall/Service Campaigns)
+ Receive list of vehicles subject to recall/Service Campaigns.
+ Send notifications to customers when the vehicle is in the campaign → Manage appointments → Perform processing → Report results to the manufacturer.
e. Internal management
+ Assign technicians to handle each warranty case.
+ Track processing time & efficiency.
+ Store warranty records for inspection and reporting."
"2. Functions for Vehicle Manufacturers (EVM Staff, Admin)
a. Product & spare parts management
+ EV parts database (battery, motor, BMS, inverter, charger, spare parts...).
+ Attach spare parts serial number to vehicle (VIN).
+ Manage warranty policy (term, scope, conditions).
b. Warranty claim management
+ Receive & approve requests from service center.
+ Track claim status: receive → verify → process → complete.
+ Manage warranty costs (paid by the manufacturer).
+ Create & manage recall/service campaign.
c. Warranty spare parts supply chain
+ Manage spare parts inventory for warranty.
+ Allocate spare parts to service center.
+ Spare parts shortage warning.
d. Report & analysis
+ Statistics on quantity and failure rate by model/spare parts/region area.
+ AI analyzes common fault causes and predicts future warranty costs."


This is a microservices-based system for managing electric vehicle warranties. The project is built with Java and Spring Boot and utilizes a "database per service" pattern with PostgreSQL. Asynchronous communication between services is handled by RabbitMQ. The system is designed to be run in Docker containers, with orchestration provided by Docker Compose.

The project is structured as a multi-module Maven project with two main services:

*   **Vehicle Service:** Manages vehicle information.
*   **Warranty Claim Service:** Manages warranty claims for vehicles.

The `README.md` file indicates that other services, such as a Parts Inventory Service and a Notification Service, are planned for future development.

## Building and Running

The project can be built and run using Maven and Docker Compose.

### Building the Services

To build a specific service, navigate to its directory and run the following command:

```bash
mvn clean package
```

For example, to build the vehicle service:

```bash
cd services/vehicle-service
mvn clean package
```

### Running the System

The entire system can be started using Docker Compose:

```bash
docker-compose up -d
```

This will start the following containers:

*   `vehicle-db`: PostgreSQL database for the Vehicle Service.
*   `warranty-claim-db`: PostgreSQL database for the Warranty Claim Service.
*   `rabbitmq`: RabbitMQ message broker.
*   `vehicle-service`: The Vehicle Service application.
*   `warranty-claim-service`: The Warranty Claim Service application.

### Testing

To run all tests for a service, navigate to its directory and run:

```bash
mvn test
```

## Development Conventions

*   **Coding Style:** The codebase follows standard Java and Spring Boot conventions.
*   **Database Migrations:** Database schema changes are managed using Flyway. Migration scripts are located in the `src/main/resources/db/migration` directory of each service.
*   **API Documentation:** The Warranty Claim Service uses SpringDoc to generate OpenAPI documentation. The documentation is available at `http://localhost:8082/swagger-ui.html` when the service is running.
*   **Communication:** Services communicate with each other both synchronously via REST APIs (using OpenFeign) and asynchronously via RabbitMQ.
*   **Resiliency:** The Warranty Claim Service uses Resilience4j for circuit breaking to handle failures when communicating with the Vehicle Service.
