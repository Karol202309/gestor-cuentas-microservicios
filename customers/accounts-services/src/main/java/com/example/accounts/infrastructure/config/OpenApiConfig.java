package com.example.accounts.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8081}")
    private String serverPort;

    @Bean
    public OpenAPI accountsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Accounts Microservice API")
                        .description("""
                                RESTful API para gestión de cuentas bancarias y movimientos.
                                
                                **Funcionalidades:**
                                - CRUD completo de cuentas bancarias
                                - Registro de movimientos (débito/crédito)
                                - Validación de saldo disponible
                                - Reportes de estado de cuenta por fechas
                                - Integración con Customer Service
                                
                                **Arquitectura:**
                                - Clean Architecture (Hexagonal)
                                - Programación Reactiva (Spring WebFlux)
                                - Base de datos reactiva (R2DBC)
                                - Respuestas stream basadas en Reactor
                                
                                **Características Técnicas:**
                                - OpenAPI 3.0 con Swagger UI
                                - Validación automática con Bean Validation
                                - Mapeo de DTOs con MapStruct
                                - Manejo global de excepciones
                                - Logs estructurados
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Development Team")
                                .email("dev@accounts.com")
                                .url("https://github.com/tu-usuario/accounts-service"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.accounts.com")
                                .description("Production Server (Example)")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT Bearer token para autenticación")
                        )
                );
    }
}



