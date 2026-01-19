# Accounts Microservice

Microservicio para gestión de cuentas y movimientos bancarios desarrollado con Spring Boot WebFlux.

## 🚀 Inicio Rápido - Swagger

Una vez que la aplicación esté corriendo, accede a:

```
http://localhost:8081/swagger-ui.html
```

**O con el script automatizado:**
```bash
./start-service.sh maven        # Maven
./start-service.sh docker       # Docker
./start-service.sh docker-compose # Docker Compose
```

Para más detalles, ver [SWAGGER_CONFIG.md](./SWAGGER_CONFIG.md)

## Características

- ✅ Arquitectura Limpia (Clean Architecture)
- ✅ Spring Boot WebFlux (Programación Reactiva)
- ✅ Spring Data R2DBC (Base de datos reactiva)
- ✅ Inyección de dependencias por constructor
- ✅ Lombok para reducir código boilerplate
- ✅ Manejo global de excepciones (@RestControllerAdvice)
- ✅ Validación de datos con Bean Validation
- ✅ OpenAPI/Swagger para documentación ✨ **CONFIGURADO PARA WEBFLUX**
- ✅ CORS habilitado
- ✅ Logs implementados
- ✅ Pruebas unitarias con JUnit 5 y Mockito
- ✅ Pruebas de integración con WebTestClient
- ✅ Soporte para PITest (Mutation Testing)
- ✅ Dockerización completa

## Tecnologías

- Java 17
- Spring Boot 3.2.1
- Spring WebFlux
- Spring Data R2DBC
- H2 Database (R2DBC)
- Lombok
- MapStruct
- OpenAPI/Swagger ✨ **v2.3.0 para WebFlux**
- JUnit 5
- Mockito
- PITest
- Docker

## Estructura del Proyecto

```
accounts/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/accounts/
│   │   │       ├── domain/                 # Capa de Dominio
│   │   │       │   ├── model/             # Entidades
│   │   │       │   ├── repository/        # Repositorios (interfaces)
│   │   │       │   └── exception/         # Excepciones del dominio
│   │   │       ├── application/           # Capa de Aplicación
│   │   │       │   ├── service/           # Servicios de negocio
│   │   │       │   ├── dto/               # DTOs
│   │   │       │   └── mapper/            # Mappers
│   │   │       └── infrastructure/        # Capa de Infraestructura
│   │   │           ├── rest/              # Controladores REST
│   │   │           │   ├── controller/
│   │   │           │   ├── client/        # Cliente REST
│   │   │           │   └── exception/     # Manejo de excepciones
│   │   │           ├── persistence/       # Implementación de repositorios
│   │   │           └── config/            # Configuraciones
│   │   └── resources/
│   │       ├── application.yml
│   │       └── schema.sql
│   └── test/
│       └── java/
│           └── com/example/accounts/
│               ├── application/service/   # Pruebas unitarias
│               └── infrastructure/rest/   # Pruebas de integración
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Endpoints API

### Cuentas (Accounts)

- `POST /api/v1/accounts` - Crear cuenta
- `GET /api/v1/accounts` - Obtener todas las cuentas
- `GET /api/v1/accounts/{id}` - Obtener cuenta por ID
- `GET /api/v1/accounts/number/{accountNumber}` - Obtener cuenta por número
- `GET /api/v1/accounts/customer/{customerId}` - Obtener cuentas por cliente
- `PUT /api/v1/accounts/{id}` - Actualizar cuenta
- `DELETE /api/v1/accounts/{id}` - Eliminar cuenta

### Movimientos (Movements)

- `POST /api/v1/movements` - Crear movimiento
- `GET /api/v1/movements` - Obtener todos los movimientos
- `GET /api/v1/movements/{id}` - Obtener movimiento por ID
- `GET /api/v1/movements/account/{accountId}` - Obtener movimientos por cuenta
- `PUT /api/v1/movements/{id}` - Actualizar movimiento
- `DELETE /api/v1/movements/{id}` - Eliminar movimiento

### Reportes (Reports)

- `GET /api/v1/reports/{customerId}?startDate={date}&endDate={date}` - Generar estado de cuenta

## Instalación y Ejecución

### Prerequisitos

- Java 17 o superior
- Maven 3.6 o superior
- Docker (opcional)

### Ejecución Local

1. Compilar el proyecto:
```bash
mvn clean install
```

2. Ejecutar la aplicación:
```bash
mvn spring-boot:run
```

3. La aplicación estará disponible en: `http://localhost:8081`

4. Swagger UI: `http://localhost:8081/swagger-ui.html`

### Ejecución con Docker

1. Construir la imagen Docker:
```bash
mvn clean package
docker build -t accounts-service .
```

2. Ejecutar el contenedor:
```bash
docker run -p 8081:8081 accounts-service
```

### Ejecución con Docker Compose

```bash
docker-compose up --build
```

## Pruebas

### Ejecutar todas las pruebas

```bash
mvn test
```

### Ejecutar pruebas de mutación (PITest)

```bash
mvn org.pitest:pitest-maven:mutationCoverage
```

El reporte se generará en: `target/pit-reports/`

## Reglas de Negocio

### Movimientos

1. **Validación de monto**: El valor de un movimiento debe ser mayor que cero
2. **Movimiento DÉBITO**: Se resta del saldo disponible
3. **Movimiento CRÉDITO**: Se suma al saldo disponible
4. **Saldo insuficiente**: Si no hay saldo disponible, se devuelve el mensaje "Saldo no disponible"
5. **Registro de transacciones**: Cada movimiento se registra con su fecha, tipo, valor y saldo resultante

## Comunicación entre Microservicios

Este microservicio se comunica con el microservicio de **customers** mediante:
- **REST API**: Para obtener información del cliente al generar reportes
- La URL del servicio se configura en `application.yml` (`customer.service.url`)

## Base de Datos

### Esquema

**Tabla accounts:**
- id (PK)
- account_number (UNIQUE)
- account_type (SAVINGS/CHECKING)
- initial_balance
- current_balance
- status
- customer_id

**Tabla movements:**
- id (PK)
- movement_date
- movement_type (CREDIT/DEBIT)
- amount
- balance
- account_id (FK)

### Datos de Prueba

El archivo `schema.sql` incluye datos de ejemplo según el caso de uso de la prueba técnica.

## Configuración

La configuración se encuentra en `src/main/resources/application.yml`:

- Puerto del servidor: `8081`
- Base de datos: H2 en memoria
- URL del servicio de customers: `http://localhost:8080`
- Logs en nivel DEBUG para desarrollo

## API Documentation

Una vez ejecutada la aplicación, la documentación OpenAPI estará disponible en:
- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/api-docs`

## Ejemplo de Uso

### Crear una cuenta

```bash
curl -X POST http://localhost:8081/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "585545",
    "accountType": "CHECKING",
    "initialBalance": 1000.00,
    "status": true,
    "customerId": 1
  }'
```

### Crear un movimiento (Débito)

```bash
curl -X POST http://localhost:8081/api/v1/movements \
  -H "Content-Type: application/json" \
  -d '{
    "movementType": "DEBIT",
    "amount": 575.00,
    "accountId": 1
  }'
```

### Generar reporte

```bash
curl -X GET "http://localhost:8081/api/v1/reports/1?startDate=2022-02-01T00:00:00&endDate=2022-02-28T23:59:59"
```

## Autor

Prueba Técnica - Microservicios con Spring Boot

