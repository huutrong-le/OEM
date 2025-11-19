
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

Microservice for managing EV warranty claims in the OEM EV Warranty Management System.
# Warranty Claim Service
## 📋 Prerequisites

- Java 21
- Maven 3.8+
- Docker & Docker Compose
- PostgreSQL 15 (via Docker)
- RabbitMQ 3.12 (via Docker)

## 🚀 Quick Start

### 1. Clone and Setup
```bash
git clone <repository-url>
cd warranty-claim-service
chmod +x start.sh stop.sh
```

### 2. Start the Service
```bash
./start.sh
```

Or using Makefile:
```bash
make run
```

### 3. Verify Service is Running
```bash
# Health check
curl http://localhost:8082/actuator/health

# API documentation
open http://localhost:8082/swagger-ui.html
```

## 🏗️ Architecture
```
warranty-claim-service/
├── Controller Layer      (REST APIs)
├── Service Layer         (Business Logic)
├── Repository Layer      (Data Access)
├── Event Layer           (RabbitMQ Integration)
├── Client Layer          (Feign Clients)
└── Configuration         (App Configuration)
```

## 📚 API Endpoints

### Claim Management
```http
# Create claim
POST /api/warranty-claims

# Get claim by ID
GET /api/warranty-claims/{id}

# Get claim details
GET /api/warranty-claims/{id}/details

# Update claim
PUT /api/warranty-claims/{id}

# Delete claim
DELETE /api/warranty-claims/{id}
```

### Workflow Operations
```http
# Submit claim
POST /api/warranty-claims/{id}/submit

# Approve claim
POST /api/warranty-claims/{id}/approve

# Reject claim
POST /api/warranty-claims/{id}/reject

# Complete claim
POST /api/warranty-claims/{id}/complete
```

### Query Operations
```http
# Get by vehicle
GET /api/warranty-claims/vehicle/{vehicleId}

# Get by service center
GET /api/warranty-claims/service-center/{serviceCenterId}

# Get by status
GET /api/warranty-claims/status/{status}

# Search claims
GET /api/warranty-claims/search?keyword={keyword}
```

## 🧪 Testing

### Run Unit Tests
```bash
./mvnw test
```

### Run Integration Tests
```bash
./mvnw verify -Pintegration-tests
```

### Run All Tests
```bash
make test
```

## 🐳 Docker Commands
```bash
# Build Docker image
docker build -t warranty-claim-service:latest .

# Run with Docker Compose
docker-compose up -d

# View logs
docker-compose logs -f warranty-claim-service

# Stop service
docker-compose down

# Clean everything
docker-compose down -v
```

## 📊 Monitoring

### Health Check
```bash
curl http://localhost:8082/actuator/health
```

### Metrics
```bash
curl http://localhost:8082/actuator/metrics
```

### Prometheus Metrics
```bash
curl http://localhost:8082/actuator/prometheus
```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active profile | `dev` |
| `DB_HOST` | Database host | `localhost` |
| `DB_PORT` | Database port | `5433` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `RABBITMQ_HOST` | RabbitMQ host | `localhost` |
| `RABBITMQ_PORT` | RabbitMQ port | `5672` |
| `VEHICLE_SERVICE_URL` | Vehicle service URL | `http://localhost:8081` |

### Profiles

- **dev**: Development environment
- **prod**: Production environment

## 🔐 Security

Security features will be implemented in Phase 3:
- OAuth 2.0 with Keycloak
- JWT token validation
- Role-based access control

## 📝 Database Migrations

### Run Migrations
```bash
make db-migrate
```

### Create New Migration

1. Create new file: `src/main/resources/db/migration/V{version}__description.sql`
2. Run migrations: `make db-migrate`

## 🐛 Troubleshooting

### Service won't start
```bash
# Check logs
docker-compose logs warranty-claim-service

# Restart service
docker-compose restart warranty-claim-service
```

### Database connection issues
```bash
# Check database is running
docker ps | grep warranty-claim-db

# Check database logs
docker-compose logs warranty-claim-db
```

### RabbitMQ connection issues
```bash
# Check RabbitMQ is running
docker ps | grep rabbitmq

# Access RabbitMQ management UI
open http://localhost:15672
```

## 📞 Support

For issues and questions:
- Email: support@evwarranty.com
- Documentation: [Link to docs]

## 📄 License

Copyright © 2024 EV Warranty Team
```

---

## 🎯 **TỔNG KẾT**

### **✅ Đã hoàn thành:**

1. ✅ **Database Design** - Flyway migrations với 4 bảng chính
2. ✅ **Domain Models** - Entities với relationships
3. ✅ **DTOs** - Request/Response objects với validation
4. ✅ **Repositories** - JPA repositories với custom queries
5. ✅ **Service Layer** - Complete business logic
6. ✅ **Exception Handling** - Global exception handler
7. ✅ **Controllers** - RESTful APIs với OpenAPI docs
8. ✅ **RabbitMQ Integration** - Event publishing/consuming
9. ✅ **Feign Client** - Inter-service communication với Circuit Breaker
10. ✅ **Testing** - Unit & Integration tests với Testcontainers
11. ✅ **Docker** - Dockerfile & docker-compose
12. ✅ **Configuration** - Complete application.yml
13. ✅ **Scripts** - Makefile, start.sh, stop.sh
14. ✅ **Documentation** - Comprehensive README

### **📂 Final Project Structure:**
```
warranty-claim-service/
├── src/
│   ├── main/
│   │   ├── java/com/evwarranty/warrantyclaim/
│   │   │   ├── WarrantyClaimServiceApplication.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── model/
│   │   │   ├── client/
│   │   │   ├── event/
│   │   │   ├── exception/
│   │   │   └── validation/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/
│   └── test/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── Makefile
├── start.sh
├── stop.sh
└── README.md