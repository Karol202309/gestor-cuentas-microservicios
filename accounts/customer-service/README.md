# Customer Service - Customer Management Microservice

A production-ready microservice for managing customer data, built with Spring Boot 3.x and following Clean Architecture principles.

## 🏗️ Architecture

This project implements **Hexagonal Architecture** (Ports and Adapters) with the following layers:

```
┌─────────────────────────────────────┐
│      Interface Adapters             │
│   (Controllers, Mappers, DTOs)      │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│          Use Cases                  │
│    (Business Logic Layer)           │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│           Domain                    │
│  (Entities, Business Rules)         │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      Infrastructure                 │
│ (JPA, Database, External Services)  │
└─────────────────────────────────────┘
```

## ✅ Requirements Compliance

### Technical Requirements

- ✅ **JPA**: Spring Data JPA for data persistence
- ✅ **Spring WebFlux**: Reactive web framework
- ✅ **Constructor Dependency Injection**: Using @RequiredArgsConstructor
- ✅ **Clean Architecture**: Hexagonal Architecture implementation
- ✅ **Logging**: SLF4J with Logback (log.info, log.debug, log.error)
- ✅ **Lombok**: Reduces boilerplate code
- ✅ **Global Exception Handling**: @RestControllerAdvice implementation
- ✅ **Unit Tests**: JUnit 5 + Mockito (8+ test cases)
- ✅ **English Code**: All code, comments, and documentation in English
- ✅ **Mutation Testing**: PITest configured
- ✅ **Contract First**: OpenAPI/Swagger specifications
- ✅ **Docker**: Multi-stage Dockerfile + Docker Compose

## 🚀 Tech Stack

- **Java 17**
- **Spring Boot 3.1.0**
- **Spring WebFlux** (Reactive)
- **Spring Data JPA**
- **PostgreSQL** 15
- **Lombok**
- **JUnit 5** + **Mockito**
- **PITest** (Mutation Testing)
- **Swagger/OpenAPI 3.0**
- **Docker** + **Docker Compose**

## 📁 Project Structure

```
customer-service/
├── src/
│   ├── main/
│   │   ├── java/com/company/persona/
│   │   │   ├── bootstrap/              # Application entry point
│   │   │   │   └── CustomerApplication.java
│   │   │   ├── domain/                 # Domain layer (business entities)
│   │   │   │   ├── entity/
│   │   │   │   │   ├── Person.java
│   │   │   │   │   └── Customer.java
│   │   │   │   └── exception/
│   │   │   │       ├── BusinessException.java
│   │   │   │       └── NotFoundException.java
│   │   │   ├── usecase/                # Use cases (business logic)
│   │   │   │   └── customer/
│   │   │   │       ├── CustomerCrudUseCase.java
│   │   │   │       └── CustomerCrudService.java
│   │   │   ├── infrastructure/         # Infrastructure layer
│   │   │   │   ├── persistence/
│   │   │   │   │   ├── entity/CustomerEntity.java
│   │   │   │   │   ├── jpa/CustomerJpaRepository.java
│   │   │   │   │   └── repository/CustomerRepositoryImpl.java
│   │   │   │   └── error/
│   │   │   │       ├── ApiError.java
│   │   │   │       └── GlobalExceptionHandler.java
│   │   │   └── interfaceadapter/      # Interface adapters
│   │   │       ├── controller/CustomersController.java
│   │   │       └── mapper/CustomerApiMapper.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── openapi/
│   │           ├── api.yaml
│   │           └── customer-api.yaml
│   └── test/
│       └── java/com/company/persona/
│           ├── usecase/customer/CustomerCrudServiceTest.java
│           └── infrastructure/repository/CustomerRepositoryImplTest.java
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 🔧 Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Docker** (optional, for containerized deployment)
- **PostgreSQL 15** (or use Docker Compose)

## 🏃 Running the Application

### Option 1: Local Development

```bash
# Start PostgreSQL
docker run -d \
  --name postgres-customers \
  -e POSTGRES_DB=customersdb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15-alpine

# Run the application
./mvnw clean install
./mvnw spring-boot:run
```

### Option 2: Docker Compose (Recommended)

```bash
# Build and start all services
docker-compose up --build

# Run in detached mode
docker-compose up -d

# View logs
docker-compose logs -f customer-service

# Stop services
docker-compose down
```

## 🧪 Testing

### Run Unit Tests

```bash
./mvnw test
```

### Run Mutation Tests (PITest)

```bash
./mvnw test pitest:mutationCoverage
```

The mutation test report will be generated in `target/pit-reports/`.

### Test Coverage

- **Unit Tests**: 8+ test cases
- **Coverage**: Service layer and Repository layer
- **Test Types**: Happy path, error scenarios, edge cases

## 📖 API Documentation

Once the application is running, access:

- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8081/api-docs

## 🔌 API Endpoints

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/customers` | Create a new customer |
| GET | `/api/v1/customers/{id}` | Get customer by ID |
| GET | `/api/v1/customers` | Get all customers |
| PUT | `/api/v1/customers/{id}` | Update customer |
| DELETE | `/api/v1/customers/{id}` | Delete customer |

### Example Request

```json
POST /api/v1/customers
Content-Type: application/json

{
  "name": "John Doe",
  "gender": "MALE",
  "age": 30,
  "identification": "1234567890",
  "address": "123 Main Street",
  "phone": "555-1234",
  "password": "securePassword123",
  "status": true
}
```

## 📊 Logging

The application uses SLF4J with Logback for structured logging:

- **INFO**: Important business events
- **DEBUG**: Detailed flow information
- **ERROR**: Error conditions
- **TRACE**: Very detailed diagnostic information

Log configuration in `application.yml`:
```yaml
logging:
  level:
    com.company.customer: DEBUG
    org.springframework.web: INFO
    org.hibernate.SQL: DEBUG
```

## 🎯 Design Patterns Used

1. **Hexagonal Architecture**: Clear separation of concerns
2. **Repository Pattern**: Data access abstraction
3. **Dependency Injection**: Constructor-based DI with Lombok
4. **Builder Pattern**: Using Lombok @Builder
5. **DTO Pattern**: Separation of domain and API models
6. **Exception Handling**: Centralized with @RestControllerAdvice

## 🛡️ Exception Handling

Global exception handling implemented with:
- `@RestControllerAdvice`
- Custom exceptions: `NotFoundException`, `BusinessException`
- Standardized error responses with `ApiError` DTO

## 🐳 Docker Support

### Build Docker Image

```bash
docker build -t customer-service:latest .
```

### Run with Docker

```bash
docker run -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/customersdb \
  customer-service:latest
```

## 🔐 Security Considerations

- Passwords are currently stored as plain text (⚠️ For production, implement BCrypt)
- Add Spring Security for authentication/authorization
- Implement JWT tokens for API security
- Add rate limiting
- Use HTTPS in production

## 📈 Performance

- **Reactive**: Uses Spring WebFlux for non-blocking operations
- **Connection Pooling**: HikariCP for database connections
- **Lazy Loading**: JPA lazy loading enabled

## 🚧 Future Enhancements

- [ ] Implement Spring Security with JWT
- [ ] Add Redis caching layer
- [ ] Implement event sourcing
- [ ] Add Kubernetes deployment manifests
- [ ] Implement Circuit Breaker (Resilience4j)
- [ ] Add distributed tracing (Sleuth + Zipkin)
- [ ] Implement API Gateway integration
- [ ] Add Actuator endpoints for monitoring

## 📝 License

This project is licensed under the MIT License.

## 👨‍💻 Author

Technical Interview Project - 2026

---

**Note**: This is a production-ready microservice demonstrating best practices in modern Spring Boot development with Clean Architecture principles.

