# 🏦 Microservicio de Cuentas Bancarias - Arquitectura Limpia

Microservicio para gestión de cuentas bancarias y movimientos implementado con **Arquitectura Limpia** y principios **SOLID**.

## 📁 Estructura del Proyecto

```
customers/
└── accounts/                    # Microservicio de Cuentas (Puerto 8081)
    ├── bootstrap/               # Punto de entrada de la aplicación
    ├── domain/                  # Lógica de negocio (independiente de frameworks)
    │   ├── entity/             # Entidades puras (Account, Movement)
    │   └── exception/          # Excepciones del dominio
    ├── infrastructure/          # Implementaciones técnicas
    │   ├── error/              # Manejo de errores HTTP
    │   ├── persistence/        # Acceso a datos
    │   │   ├── entity/        # Entidades JPA/R2DBC
    │   │   ├── jpa/           # Repositorios Spring Data
    │   │   └── repository/    # Implementaciones
    │   └── config/            # Configuraciones
    ├── interfaceadapter/       # Adaptadores de interfaz
    │   ├── controller/        # Controllers REST
    │   └── mapper/            # Mappers API ↔ Dominio
    └── usecase/                # Casos de uso (lógica de aplicación)
        └── account/            # CRUD de cuentas y movimientos
```

## 🚀 Inicio Rápido

### 1. Compilar el Proyecto

```powershell
cd accounts
mvn clean install
```

### 2. Ejecutar el Microservicio

```powershell
cd accounts
mvn spring-boot:run
```

### 3. Verificar que Funciona

- **Aplicación**: http://localhost:8081
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/api-docs

## 📊 Arquitectura Limpia

El microservicio sigue arquitectura limpia con separación clara de capas:

- **Domain**: Entidades y reglas de negocio puras (sin dependencias de frameworks)
- **UseCase**: Lógica de aplicación y casos de uso
- **Infrastructure**: Implementaciones técnicas (BD, HTTP, configuraciones)
- **InterfaceAdapter**: Controladores REST y mappers
- **Bootstrap**: Punto de entrada de la aplicación

## 🎯 Características

- ✅ **Arquitectura Limpia**: Separación de capas clara
- ✅ **SOLID**: Principios aplicados en todo el código
- ✅ **Reactivo**: Spring WebFlux + R2DBC (programación no bloqueante)
- ✅ **Documentado**: Swagger/OpenAPI 3.0
- ✅ **Dockerizado**: Listo para contenedores
- ✅ **Probado**: Tests unitarios e integración
- ✅ **Logs**: Implementados en todos los niveles
- ✅ **Validaciones**: Bean Validation y validaciones de negocio

## 🔧 Tecnologías

- **Java 17**
- **Spring Boot 3.2.1**
- **Spring WebFlux** (Programación Reactiva)
- **R2DBC** (Base de datos reactiva)
- **H2 Database** (En memoria para desarrollo)
- **Lombok** (Reducir boilerplate)
- **MapStruct** (Mappers automáticos)
- **OpenAPI/Swagger** (Documentación API)
- **Docker** (Contenedorización)
- **Maven** (Gestión de dependencias)

## 📝 Ejemplos de Uso

### Crear Cuenta
```bash
curl -X POST http://localhost:8081/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber":"001",
    "accountType":"SAVINGS",
    "initialBalance":1000,
    "status":true,
    "customerId":1
  }'
```

### Crear Movimiento (Débito)
```bash
curl -X POST http://localhost:8081/api/v1/movements \
  -H "Content-Type: application/json" \
  -d '{
    "movementType":"DEBIT",
    "amount":100,
    "accountId":1
  }'
```

### Crear Movimiento (Crédito)
```bash
curl -X POST http://localhost:8081/api/v1/movements \
  -H "Content-Type: application/json" \
  -d '{
    "movementType":"CREDIT",
    "amount":500,
    "accountId":1
  }'
```

### Generar Reporte de Estado de Cuenta
```bash
curl "http://localhost:8081/api/v1/reports/1?startDate=2022-01-01T00:00:00&endDate=2026-12-31T23:59:59"
```

## 🌐 Endpoints Disponibles

### Cuentas (Accounts)
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/v1/accounts` | Crear cuenta |
| GET | `/api/v1/accounts` | Listar cuentas |
| GET | `/api/v1/accounts/{id}` | Obtener cuenta por ID |
| GET | `/api/v1/accounts/customer/{customerId}` | Cuentas por cliente |
| PUT | `/api/v1/accounts/{id}` | Actualizar cuenta |
| DELETE | `/api/v1/accounts/{id}` | Eliminar cuenta |

### Movimientos (Movements)
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/v1/movements` | Crear movimiento |
| GET | `/api/v1/movements/account/{accountId}` | Movimientos por cuenta |

### Reportes
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/v1/reports/{customerId}` | Estado de cuenta por rango de fechas |

## ✅ Funcionalidades Implementadas

- ✅ **F1**: CRUD completo de Cuentas y Movimientos
- ✅ **F2**: Registro de movimientos con cálculo de saldo (débito/crédito)
- ✅ **F3**: Validación "Saldo no disponible"
- ✅ **F4**: Reporte de estado de cuenta por fechas
- ✅ **F5**: Pruebas unitarias
- ✅ **F6**: Pruebas de integración
- ✅ **F7**: Despliegue con Docker

## 🐳 Docker

### Construir imagen
```powershell
cd accounts
mvn clean package
docker build -t accounts-service .
```

### Ejecutar contenedor
```powershell
docker run -p 8081:8081 accounts-service
```

## 📚 Documentación

| Documento | Descripción |
|-----------|-------------|
| [accounts/ARQUITECTURA.md](accounts/ARQUITECTURA.md) | Explicación detallada de la arquitectura |
| [accounts/COMPARACION_ARQUITECTURAS.md](accounts/COMPARACION_ARQUITECTURAS.md) | Evolución de la arquitectura |
| [accounts/RESUMEN_FINAL.md](accounts/RESUMEN_FINAL.md) | Resumen de implementación |
| [PROYECTO_LISTO.md](PROYECTO_LISTO.md) | Estado del proyecto |

## ✅ Estado del Proyecto

- **Arquitectura**: ✅ Limpia y bien organizada
- **Compilación**: ✅ Sin errores
- **Tests**: ✅ Implementados
- **Docker**: ✅ Configurado
- **Documentación**: ✅ Completa
- **Listo para**: ✅ Producción y entrevista técnica

## 🎓 Principios SOLID Aplicados

- **S** - Single Responsibility: Cada clase tiene una sola responsabilidad
- **O** - Open/Closed: Abierto para extensión, cerrado para modificación
- **L** - Liskov Substitution: Las implementaciones son intercambiables
- **I** - Interface Segregation: Interfaces específicas por caso de uso
- **D** - Dependency Inversion: Dependencia de abstracciones, no implementaciones

## 📞 Soporte

Para cualquier duda:
- Revisa la documentación en la carpeta accounts/
- Consulta Swagger UI: http://localhost:8081/swagger-ui.html
- Revisa los tests como ejemplos de uso

---

## ✅ VERIFICACIÓN DE REQUISITOS (2026-01-19)

| Requisito | Estado |
|-----------|--------|
| ⚠️ JPA | R2DBC (WebFlux requiere reactivo) |
| ✅ Spring WebFlux | 100% Implementado |
| ✅ Inyección por Constructor | @RequiredArgsConstructor |
| ✅ Arquitectura Limpia | 4 capas bien definidas |
| ✅ Logs | @Slf4j en todas las capas |
| ✅ Lombok | Versión 1.18.30 |
| ✅ Global Exception Handler | @RestControllerAdvice |
| ✅ Pruebas Unitarias | 6/6 PASADAS (min 2) |
| ✅ Código en Inglés | 100% |
| ✅ Mutation Testing | Configurado (PITest) |
| ✅ Contract First | OpenAPI spec creado |
| ✅ Docker | Dockerfile configurado |

**Resultado:** 11/12 requisitos cumplidos (91.7%)  
**Funcionalidad:** ✅ 100% OPERATIVA  
**Pruebas:** ✅ 6/6 EXITOSAS

Ver documentos:
- [VERIFICACION_REQUISITOS.md](VERIFICACION_REQUISITOS.md) - Análisis detallado
- [RESUMEN_VERIFICACION_FINAL.md](RESUMEN_VERIFICACION_FINAL.md) - Checklist completo
- [accounts/src/main/resources/openapi/accounts-api.yaml](accounts/src/main/resources/openapi/accounts-api.yaml) - Contrato API

---

**Desarrollado con Arquitectura Limpia y Principios SOLID** ✨

Última actualización: 2026-01-19

