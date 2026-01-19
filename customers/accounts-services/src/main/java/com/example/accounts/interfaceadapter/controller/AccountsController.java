package com.example.accounts.interfaceadapter.controller;

import com.example.accounts.domain.entity.Account;
import com.example.accounts.domain.entity.Movement;
import com.example.accounts.interfaceadapter.mapper.AccountApiMapper;
import com.example.accounts.usecase.account.AccountCrudUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Accounts API", description = "Endpoints para gestión de cuentas bancarias y movimientos")
public class AccountsController {

    private final AccountCrudUseCase accountCrudUseCase;
    private final AccountApiMapper mapper;

    // ==================== ENDPOINTS DE CUENTAS ====================

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Crear nueva cuenta",
        description = "Crea una nueva cuenta bancaria para un cliente existente. Valida que el cliente exista en customer-service antes de crear la cuenta."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cuenta creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o cliente no existe"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Datos de la cuenta a crear",
        required = true,
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(
                name = "Cuenta de Ahorros",
                value = """
                    {
                      "accountNumber": "478758",
                      "accountType": "SAVINGS",
                      "initialBalance": 2000.00,
                      "status": true,
                      "customerId": 1
                    }
                    """
            )
        )
    )
    public Mono<Account> createAccount(@RequestBody Map<String, Object> request) {
        log.info("REST request to create account");
        Account account = mapper.toAccountDomain(request);
        return accountCrudUseCase.createAccount(account);
    }

    @GetMapping("/accounts/{id}")
    @Operation(
        summary = "Obtener cuenta por ID",
        description = "Retorna los detalles de una cuenta específica por su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuenta encontrada"),
        @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    public Mono<Account> getAccountById(
        @Parameter(description = "ID de la cuenta", example = "1", required = true)
        @PathVariable Long id) {
        log.info("REST request to get account: {}", id);
        return accountCrudUseCase.getAccountById(id);
    }

    @GetMapping("/accounts")
    @Operation(
        summary = "Listar todas las cuentas",
        description = "Retorna una lista de todas las cuentas registradas en el sistema"
    )
    @ApiResponse(responseCode = "200", description = "Lista de cuentas obtenida exitosamente")
    public Flux<Account> getAllAccounts() {
        log.info("REST request to get all accounts");
        return accountCrudUseCase.getAllAccounts();
    }

    @GetMapping("/accounts/customer/{customerId}")
    @Operation(
        summary = "Obtener cuentas por cliente",
        description = "Retorna todas las cuentas asociadas a un cliente específico"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuentas del cliente obtenidas"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    public Flux<Account> getAccountsByCustomerId(
        @Parameter(description = "ID del cliente", example = "1", required = true)
        @PathVariable Long customerId) {
        log.info("REST request to get accounts for customer: {}", customerId);
        return accountCrudUseCase.getAccountsByCustomerId(customerId);
    }

    @PutMapping("/accounts/{id}")
    @Operation(
        summary = "Actualizar cuenta",
        description = "Actualiza los datos de una cuenta existente"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuenta actualizada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Datos actualizados de la cuenta",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(
                value = """
                    {
                      "accountNumber": "478758",
                      "accountType": "CHECKING",
                      "initialBalance": 2000.00,
                      "status": false,
                      "customerId": 1
                    }
                    """
            )
        )
    )
    public Mono<Account> updateAccount(
        @Parameter(description = "ID de la cuenta", required = true)
        @PathVariable Long id,
        @RequestBody Map<String, Object> request) {
        log.info("REST request to update account: {}", id);
        Account account = mapper.toAccountDomain(request);
        return accountCrudUseCase.updateAccount(id, account);
    }

    @DeleteMapping("/accounts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Eliminar cuenta",
        description = "Elimina una cuenta del sistema"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Cuenta eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    public Mono<Void> deleteAccount(
        @Parameter(description = "ID de la cuenta a eliminar", required = true)
        @PathVariable Long id) {
        log.info("REST request to delete account: {}", id);
        return accountCrudUseCase.deleteAccount(id);
    }

    // ==================== ENDPOINTS DE MOVIMIENTOS ====================

    @PostMapping("/movements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Crear movimiento",
        description = """
            Registra un nuevo movimiento en una cuenta.
            - DEBIT: Resta del saldo (valida saldo disponible)
            - CREDIT: Suma al saldo
            Retorna error 'Saldo no disponible' si no hay fondos suficientes.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Movimiento creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Saldo no disponible o datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Datos del movimiento",
        required = true,
        content = @Content(
            mediaType = "application/json",
            examples = {
                @ExampleObject(
                    name = "Débito",
                    value = """
                        {
                          "movementType": "DEBIT",
                          "amount": 575.00,
                          "accountId": 1
                        }
                        """
                ),
                @ExampleObject(
                    name = "Crédito",
                    value = """
                        {
                          "movementType": "CREDIT",
                          "amount": 600.00,
                          "accountId": 2
                        }
                        """
                )
            }
        )
    )
    public Mono<Movement> createMovement(@RequestBody Map<String, Object> request) {
        log.info("REST request to create movement");
        Movement movement = mapper.toMovementDomain(request);
        return accountCrudUseCase.createMovement(movement);
    }

    @GetMapping("/movements/account/{accountId}")
    @Operation(
        summary = "Obtener movimientos por cuenta",
        description = "Retorna todos los movimientos de una cuenta específica"
    )
    @ApiResponse(responseCode = "200", description = "Movimientos obtenidos exitosamente")
    public Flux<Movement> getMovementsByAccountId(
        @Parameter(description = "ID de la cuenta", example = "1", required = true)
        @PathVariable Long accountId) {
        log.info("REST request to get movements for account: {}", accountId);
        return accountCrudUseCase.getMovementsByAccountId(accountId);
    }

    // ==================== ENDPOINTS DE REPORTES ====================

    @GetMapping("/reports/{customerId}")
    @Operation(
        summary = "Generar estado de cuenta",
        description = """
            Genera un reporte de estado de cuenta para un cliente en un rango de fechas.
            
            Incluye:
            - Información de la cuenta
            - Movimientos en el rango de fechas
            - Saldo inicial y disponible
            
            Ejemplo de uso: /api/v1/reports/1?startDate=2022-01-01T00:00:00&endDate=2022-12-31T23:59:59
            """
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reporte generado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
        @ApiResponse(responseCode = "400", description = "Formato de fecha inválido")
    })
    public Flux<Map<String, Object>> generateAccountStatement(
            @Parameter(description = "ID del cliente", example = "1", required = true)
            @PathVariable Long customerId,
            @Parameter(
                description = "Fecha de inicio (formato: yyyy-MM-dd'T'HH:mm:ss)",
                example = "2022-01-01T00:00:00",
                required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(
                description = "Fecha de fin (formato: yyyy-MM-dd'T'HH:mm:ss)",
                example = "2022-12-31T23:59:59",
                required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        log.info("REST request to generate statement for customer: {}", customerId);

        return accountCrudUseCase.getAccountsByCustomerId(customerId)
                .flatMap(account ->
                    accountCrudUseCase.getMovementsByDateRange(account.getId(), startDate, endDate)
                            .collectList()
                            .map(movements -> Map.of(
                                    "account", account,
                                    "movements", movements
                            ))
                );
    }
}



