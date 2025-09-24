# Ticket Booking System

A comprehensive microservices-based ticket booking system built with Spring Boot, featuring event management, booking services, and an API gateway with security integration.

## 🏗️ System Architecture & Design

### High-Level Architecture

```
┌─────────────────┐    ┌──────────────────────────────────────────┐
│                 │    │                                          │
│   Web Client    │────┤              API Gateway                 │
│                 │    │         (Port 9091)                      │
└─────────────────┘    │  • Authentication (OAuth2/JWT)          │
                       │  • Rate Limiting                         │
                       │  • Circuit Breaker                       │
                       │  • Request Routing                       │
                       └─────────────┬────────────────────────────┘
                                     │
                    ┌────────────────┴────────────────┐
                    │                                 │
                    ▼                                 ▼
    ┌───────────────────────────┐           ┌─────────────────────────┐
    │    Inventory Service      │           │     Booking Service     │
    │      (Port 8080)          │           │      (Port 9090)        │
    │                           │           │                         │
    │  • Event Management       │◄──────────┤  • Booking Processing   │
    │  • Venue Management       │    HTTP   │  • Inventory Validation │
    │  • Capacity Management    │           │  • Event Publishing     │
    │  • Swagger Documentation  │           │  • Customer Validation  │
    └─────────────┬─────────────┘           └────────────┬────────────┘
                  │                                      │
                  │                                      │
                  ▼                                      ▼
    ┌─────────────────────────────┐           ┌─────────────────────────┐
    │      PostgreSQL             │           │       Apache Kafka      │
    │                             │           │                         │
    │  • venues                   │           │  Topics:                │
    │  • events                   │           │  • booking              │
    │  • customers                │           │                         │
    │  • orders                   │           │  Event-Driven          │
    │                             │           │  Communication          │
    └─────────────────────────────┘           └─────────────────────────┘
```

### Service Communication Patterns

#### 1. Synchronous Communication (HTTP/REST)
```
Booking Service ──HTTP GET──► Inventory Service
      │                            │
      │         Inventory           │
      │◄────── Response ────────────┘
      │
      ▼
   Validation
```

#### 2. Asynchronous Communication (Kafka Events)
```
Booking Service ──Publish──► Kafka Topic ──Consume──► Order Processing Service
                                                      (Future Implementation)
```

### Microservices Design

This system consists of three main microservices:

- **Inventory Service (ticketbooking)** - Manages venues, events, and ticket inventory
- **Booking Service** - Handles ticket bookings and publishes events to Kafka  
- **API Gateway** - Routes requests, handles authentication, and provides circuit breaker functionality

### Design Patterns Implemented

#### 1. **API Gateway Pattern**
- **Purpose**: Single entry point for all client requests
- **Benefits**: 
  - Centralized authentication and authorization
  - Request routing and load balancing
  - Cross-cutting concerns (logging, monitoring)
  - Protocol translation

#### 2. **Circuit Breaker Pattern**
```
Client Request ──► Circuit Breaker ──► Target Service
                        │
                        ▼
               ┌─── CLOSED (Normal)
Circuit State ─┼─── OPEN (Failing)
               └─── HALF-OPEN (Testing)
```

#### 3. **Database Per Service Pattern**
```
┌──────────────────┐    ┌──────────────────┐
│ Inventory Service│    │ Booking Service  │
│                  │    │                  │
│ ┌──────────────┐ │    │ ┌──────────────┐ │
│ │ PostgreSQL   │ │    │ │ PostgreSQL   │ │
│ │ - venues     │ │    │ │ - customers  │ │
│ │ - events     │ │    │ │ - orders     │ │
│ └──────────────┘ │    │ └──────────────┘ │
└──────────────────┘    └──────────────────┘
```

#### 4. **Event-Driven Architecture**
```
Booking Created ──► Kafka Event ──► Multiple Consumers
                                   ├── Order Processing
                                   ├── Notification Service
                                   └── Analytics Service
```

#### 5. **Repository Pattern**
- **CustomerRepository**: Abstracts customer data access
- **EventRepository**: Manages event data operations
- **VenueRepository**: Handles venue data persistence

### Data Flow Architecture

#### Booking Process Flow
```
1. Client Request
   ↓
2. API Gateway (Authentication & Routing)
   ↓
3. Booking Service
   ├── Validate Customer (Database Query)
   ├── Check Inventory (HTTP Call to Inventory Service)
   ├── Create Booking Event (Kafka Publish)
   └── Return Booking Response
   ↓
4. Inventory Service (Capacity Update)
   ↓
5. Database Update
```

#### Event Processing Flow
```
Booking Request ──► Booking Service ──► Inventory Check ──► Event Creation
       │                                                         │
       │                                                         ▼
       └─────────── Booking Response ◄─────── Kafka Event ◄─────┘
```

### Security Architecture

#### Authentication & Authorization Flow
```
┌────────────┐    1. Login Request    ┌─────────────┐
│   Client   │──────────────────────►│  Keycloak   │
└────────────┘                       │(Auth Server)│
       │                             └─────────────┘
       │ 2. JWT Token                        │
       │◄────────────────────────────────────┘
       │
       │ 3. API Request + JWT
       ▼
┌─────────────────┐    4. Validate JWT    ┌──────────────────┐
│   API Gateway   │◄─────────────────────│    Services      │
│                 │                      │                  │
│ • JWT Validation│    5. Forward Request │ • Business Logic │
│ • Route Request │─────────────────────►│ • Data Access    │
└─────────────────┘                      └──────────────────┘
```

### Scalability Design

#### Horizontal Scaling Strategy
```
Load Balancer
     │
     ├── API Gateway Instance 1
     ├── API Gateway Instance 2
     └── API Gateway Instance N
             │
             ├── Booking Service Instance 1
             ├── Booking Service Instance 2
             └── Booking Service Instance N
                     │
                     ├── Inventory Service Instance 1
                     ├── Inventory Service Instance 2
                     └── Inventory Service Instance N
```

#### Database Scaling
- **Read Replicas**: For inventory queries
- **Connection Pooling**: Optimized database connections
- **Caching Layer**: Redis for frequently accessed data (future enhancement)

### Fault Tolerance & Resilience

#### Circuit Breaker Configuration
```yaml
Resilience4j Settings:
├── Sliding Window: 8 requests
├── Failure Rate Threshold: 50%
├── Wait Duration: 5 seconds
├── Timeout: 3 seconds
└── Half-Open State: 2 test requests
```

#### Failure Scenarios Handled
1. **Service Unavailable**: Circuit breaker opens, fallback response
2. **Database Connection**: Connection pooling with retry logic
3. **Kafka Unavailable**: Graceful degradation with logging
4. **Network Timeouts**: Configurable timeout settings

### Technology Stack Rationale

| Component | Technology | Rationale |
|-----------|------------|-----------|
| **Framework** | Spring Boot | Rapid development, excellent ecosystem |
| **Database** | PostgreSQL | ACID compliance, complex queries support |
| **Message Broker** | Apache Kafka | High throughput, fault tolerance |
| **API Gateway** | Spring Cloud Gateway | Spring ecosystem integration |
| **Security** | OAuth2/JWT + Keycloak | Industry standard, scalable |
| **Documentation** | OpenAPI 3/Swagger | Auto-generated, interactive docs |
| **Migration** | Flyway | Version control for database |
| **Monitoring** | Spring Actuator | Built-in health checks |

### Future Enhancements

#### 1. **Caching Layer**
```
Client ──► API Gateway ──► Redis Cache ──► Service
                               │              │
                               └─── Cache Miss ─┘
```

#### 2. **Service Discovery**
```
Service Registry (Eureka)
├── Inventory Service Instances
├── Booking Service Instances  
└── Gateway Service Instances
```

#### 3. **Event Sourcing**
```
Command ──► Event Store ──► Event Stream ──► Read Models
```

#### 4. **CQRS Pattern**
```
Write Side (Commands)     Read Side (Queries)
├── Booking Service  ──►  ├── Query Service
├── Event Store           ├── Read Database
└── Write Database        └── Materialized Views
```

## 🚀 Features

- **Event & Venue Management**: Create and manage venues and events with capacity tracking
- **Ticket Booking**: Book tickets with real-time inventory validation
- **Microservices Architecture**: Scalable, distributed system design
- **API Gateway**: Centralized routing with security and circuit breaker patterns
- **Asynchronous Processing**: Kafka integration for event-driven communication
- **Database Migration**: Flyway for database version control
- **Security**: OAuth2/JWT integration with Keycloak
- **API Documentation**: Swagger/OpenAPI 3 integration
- **Monitoring**: Spring Boot Actuator with health checks
- **Circuit Breaker**: Resilience4j for fault tolerance

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL
- **Message Broker**: Apache Kafka
- **Security**: OAuth2, JWT, Keycloak
- **API Gateway**: Spring Cloud Gateway MVC
- **Circuit Breaker**: Resilience4j
- **Database Migration**: Flyway
- **Documentation**: SpringDoc OpenAPI 3
- **Containerization**: Docker & Docker Compose
- **Build Tool**: Maven

## 📋 Prerequisites

- Java 17 or higher
- Docker and Docker Compose
- Maven 3.6+

## 🚦 Quick Start

### 1. Start Infrastructure Services

```bash
cd ticketbooking
docker-compose up -d
```

This will start:
- PostgreSQL database
- Apache Kafka with Zookeeper
- Kafka UI
- Keycloak (Identity Provider)

### 2. Run the Services

#### Start Inventory Service (Port 8080)
```bash
cd ticketbooking
./mvnw spring-boot:run
```

#### Start Booking Service (Port 9090)
```bash
cd booking
./mvnw spring-boot:run
```

#### Start API Gateway (Port 9091)
```bash
cd gateway
./mvnw spring-boot:run
```

### 3. Access the Application

- **API Gateway Swagger UI**: http://localhost:9091/swagger-ui.html
- **Inventory Service Swagger**: http://localhost:8080/swagger-ui.html
- **Booking Service Swagger**: http://localhost:9090/swagger-ui.html
- **Kafka UI**: http://localhost:8090
- **Keycloak Admin Console**: http://localhost:8991 (admin/admin)

## 📖 API Documentation

### Inventory Service Endpoints (Port 8080)

#### Get All Events
```http
GET /api/v1/ticket/events
```

**Response:**
```json
[
  {
    "eventId": null,
    "events": "Rock Concert 2024",
    "capacity": 15000,
    "venue": {
      "id": 1,
      "name": "Madison Square Garden",
      "address": "4 Pennsylvania Plaza, New York, NY",
      "totalCapacity": 20000
    },
    "ticketprice": null
  }
]
```

#### Get Event Details
```http
GET /api/v1/ticket/events/{eventId}
```

**Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/ticket/events/1" \
     -H "accept: application/json"
```

**Response:**
```json
{
  "eventId": 1,
  "events": "Rock Concert 2024",
  "capacity": 15000,
  "venue": {
    "id": 1,
    "name": "Madison Square Garden",
    "address": "4 Pennsylvania Plaza, New York, NY",
    "totalCapacity": 20000
  },
  "ticketprice": 75.00
}
```

#### Get Venue Information
```http
GET /api/v1/ticket/venue/{venueId}
```

**Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/ticket/venue/1" \
     -H "accept: application/json"
```

**Response:**
```json
{
  "venueId": 1,
  "venueName": "Madison Square Garden",
  "totalCapacity": 20000
}
```

#### Update Event Capacity
```http
PUT /api/v1/ticket/events/{eventId}/capacity/{capacity}
```

**Example:**
```bash
curl -X PUT "http://localhost:8080/api/v1/ticket/events/1/capacity/5" \
     -H "accept: */*"
```

This reduces the available capacity by the specified number of tickets.

### Booking Service Endpoints (Port 9090)

#### Create Booking
```http
POST /api/v1/booking
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": 1,
  "eventId": 1,
  "ticketCount": 2,
  "ticketPrice": "75.00"
}
```

**Example:**
```bash
curl -X POST "http://localhost:9090/api/v1/booking" \
     -H "accept: application/json" \
     -H "Content-Type: application/json" \
     -d '{
       "userId": 1,
       "eventId": 1,
       "ticketCount": 2,
       "ticketPrice": "75.00"
     }'
```

**Response:**
```json
{
  "userId": 1,
  "eventId": 1,
  "ticketCount": 2,
  "totalPrice": 150.00
}
```

**Note:** This endpoint validates:
- User exists in the system
- Event has sufficient capacity
- Publishes booking event to Kafka topic

### API Gateway Endpoints (Port 9091)

The API Gateway routes all requests and provides the same endpoints with additional security and circuit breaker functionality.

#### Through Gateway - Get Event Details
```bash
curl -X GET "http://localhost:9091/api/v1/ticket/events/1" \
     -H "accept: application/json" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Through Gateway - Create Booking
```bash
curl -X POST "http://localhost:9091/api/v1/booking" \
     -H "accept: application/json" \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN" \
     -d '{
       "userId": 1,
       "eventId": 1,
       "ticketCount": 2,
       "ticketPrice": "75.00"
     }'
```

### Error Responses

#### Common Error Formats

**User Not Found (400 Bad Request):**
```json
{
  "error": "User Not found"
}
```

**Insufficient Tickets (400 Bad Request):**
```json
{
  "error": "Not enough tickets"
}
```

**Service Unavailable (503):**
```json
{
  "error": "Booking service is down, please try again later."
}
```

### Kafka Events

When a booking is created, the following event is published to the `booking` topic:

```json
{
  "userId": 1,
  "eventId": 1,
  "ticketCount": 2,
  "totalPrice": 150.00
}
```

## 🗄️ Database Schema

The system uses PostgreSQL with the following tables managed by Flyway migrations:

### Tables Structure

#### `venue` Table
```sql
CREATE TABLE venue (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    total_capacity INT NOT NULL
);
```

#### `event` Table
```sql
CREATE TABLE event (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    venue_id BIGINT NOT NULL REFERENCES venue(id),
    total_capacity INT NOT NULL,
    left_capacity INT NOT NULL,
    ticket_price NUMERIC(10,2) NOT NULL DEFAULT 10.00
);
```

#### `customer` Table
```sql
CREATE TABLE customer (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL
);
```

#### `orders` Table
```sql
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    total NUMERIC(10,2) NOT NULL,
    quantity BIGINT NOT NULL,
    placed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    customer_id BIGINT,
    event_id BIGINT,
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE SET NULL,
    CONSTRAINT fk_order_event FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE SET NULL
);
```

### Sample Data

You can insert sample data to test the system:

```sql
-- Insert sample venues
INSERT INTO venue (name, address, total_capacity) VALUES 
('Madison Square Garden', '4 Pennsylvania Plaza, New York, NY', 20000),
('Wembley Stadium', 'Wembley, London HA9 0WS, UK', 90000);

-- Insert sample events
INSERT INTO event (name, venue_id, total_capacity, left_capacity, ticket_price) VALUES 
('Rock Concert 2024', 1, 15000, 15000, 75.00),
('Football Championship', 2, 80000, 80000, 120.00);

-- Insert sample customers
INSERT INTO customer (name, email, address) VALUES 
('John Doe', 'john.doe@example.com', '123 Main St, New York, NY'),
('Jane Smith', 'jane.smith@example.com', '456 Oak Ave, London, UK');
```

Database migrations are managed by Flyway and located in `src/main/resources/db/migration/`.

## 🧪 Testing the System

### Step-by-Step Testing Guide

#### 1. Prepare Sample Data

First, connect to your PostgreSQL database and insert sample data:

```sql
-- Connect to the database
psql -h localhost -p 5432 -U postgres -d ticketing

-- Insert sample venues
INSERT INTO venue (name, address, total_capacity) VALUES 
('Madison Square Garden', '4 Pennsylvania Plaza, New York, NY', 20000),
('Wembley Stadium', 'Wembley, London HA9 0WS, UK', 90000);

-- Insert sample events
INSERT INTO event (name, venue_id, total_capacity, left_capacity, ticket_price) VALUES 
('Rock Concert 2024', 1, 15000, 15000, 75.00),
('Football Championship', 2, 80000, 80000, 120.00);

-- Insert sample customers
INSERT INTO customer (name, email, address) VALUES 
('John Doe', 'john.doe@example.com', '123 Main St, New York, NY'),
('Jane Smith', 'jane.smith@example.com', '456 Oak Ave, London, UK');
```

#### 2. Test Inventory Service

```bash
# Get all events
curl -X GET "http://localhost:8080/api/v1/ticket/events"

# Get specific event details
curl -X GET "http://localhost:8080/api/v1/ticket/events/1"

# Get venue information
curl -X GET "http://localhost:8080/api/v1/ticket/venue/1"
```

#### 3. Test Booking Service

```bash
# Create a booking
curl -X POST "http://localhost:9090/api/v1/booking" \
     -H "Content-Type: application/json" \
     -d '{
       "userId": 1,
       "eventId": 1,
       "ticketCount": 5,
       "ticketPrice": "75.00"
     }'
```

#### 4. Verify Kafka Message

Check Kafka UI at http://localhost:8090 to see the booking event in the `booking` topic.

#### 5. Test Through API Gateway

```bash
# Test circuit breaker by stopping booking service first
curl -X POST "http://localhost:9091/api/v1/booking" \
     -H "Content-Type: application/json" \
     -d '{
       "userId": 1,
       "eventId": 1,
       "ticketCount": 2,
       "ticketPrice": "75.00"
     }'
```

### Postman Collection

You can import this Postman collection for easier testing:

```json
{
  "info": {
    "name": "Ticket Booking System",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Get All Events",
      "request": {
        "method": "GET",
        "header": [],
        "url": {
          "raw": "http://localhost:8080/api/v1/ticket/events",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "v1", "ticket", "events"]
        }
      }
    },
    {
      "name": "Create Booking",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"userId\": 1,\n  \"eventId\": 1,\n  \"ticketCount\": 2,\n  \"ticketPrice\": \"75.00\"\n}"
        },
        "url": {
          "raw": "http://localhost:9090/api/v1/booking",
          "host": ["localhost"],
          "port": "9090",
          "path": ["api", "v1", "booking"]
        }
      }
    }
  ]
}
```

### Environment Variables

| Service | Property | Default | Description |
|---------|----------|---------|-------------|
| All | `spring.datasource.url` | `jdbc:postgresql://localhost:5432/ticketing` | Database URL |
| All | `spring.datasource.username` | `postgres` | Database username |
| All | `spring.datasource.password` | `Shubham123` | Database password |
| Booking | `inventory.service.url` | `http://localhost:8080/api/v1/ticket` | Inventory service URL |
| Gateway | `keycloak.auth.jwt-set-uri` | `http://localhost:8991/realms/ticketing-security-realm/protocol/openid-connect/certs` | Keycloak JWT endpoint |

### Kafka Configuration

- **Bootstrap Servers**: `localhost:9092`
- **Topic**: `booking`
- **Serialization**: JSON

## 🔒 Security

The system uses OAuth2/JWT for authentication:

1. **Keycloak** serves as the identity provider
2. **API Gateway** validates JWT tokens
3. Excluded URLs for public endpoints (Swagger, health checks)

### Keycloak Setup

1. Access Keycloak admin console: http://localhost:8991
2. Login with admin/admin
3. Configure the `ticketing-security-realm` realm
4. Create clients and users as needed

## 🏗️ Development

### Project Structure

```
.
├── ticketbooking/          # Inventory Service
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── docker-compose.yml
├── booking/                # Booking Service
│   └── src/main/java/
├── gateway/                # API Gateway
│   └── src/main/java/
└── README.md
```

### Building the Services

```bash
# Build all services
for dir in ticketbooking booking gateway; do
  cd $dir && ./mvnw clean package && cd ..
done
```

### Running Tests

```bash
# Run tests for all services
for dir in ticketbooking booking gateway; do
  cd $dir && ./mvnw test && cd ..
done
```

## 📊 Monitoring & Health Checks

### Actuator Endpoints

- Health: `GET /actuator/health`
- Metrics: `GET /actuator/metrics`
- Circuit Breakers: `GET /actuator/health/circuitbreakers`

### Circuit Breaker Configuration

The API Gateway includes circuit breaker patterns for resilience:

- **Sliding Window Size**: 8 requests
- **Failure Rate Threshold**: 50%
- **Wait Duration**: 5 seconds
- **Timeout**: 3 seconds

## 🚀 Deployment

### Docker Deployment

1. Build Docker images for each service
2. Update docker-compose.yml with service configurations
3. Deploy using Docker Compose

### Production Considerations

- Configure external databases
- Set up proper logging and monitoring
- Implement service discovery (e.g., Eureka)
- Configure load balancers
- Set up SSL/TLS certificates

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Issues**
   - Ensure PostgreSQL is running
   - Verify connection credentials
   - Check if database exists

2. **Kafka Connection Problems**
   - Verify Kafka and Zookeeper are running
   - Check bootstrap server configuration

3. **Service Communication Issues**
   - Ensure all services are running on correct ports
   - Verify service URLs in configuration

4. **Authentication Issues**
   - Check Keycloak configuration
   - Verify JWT token validity
   - Ensure security endpoints are properly configured

### Logs

Check application logs for detailed error information:

```bash
# View logs for each service
docker-compose logs -f [service-name]
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check the troubleshooting section
- Review the API documentation

---

**Note**: This system is designed for educational and development purposes. For production use, additional security hardening, monitoring, and scalability considerations should be implemented.
