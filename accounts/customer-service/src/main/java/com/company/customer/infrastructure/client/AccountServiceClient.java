package com.company.customer.infrastructure.client;

import com.company.customer.interfaceadapter.dto.CreateAccountRequest;
import com.company.customer.interfaceadapter.dto.AccountResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountServiceClient {

    private final WebClient webClient;

    @Value("${account-service.url:http://localhost:8081}")
    private String accountServiceUrl;

    @Value("${account-service.endpoint:/api/v1/accounts}")
    private String accountServiceEndpoint;

    public Mono<AccountResponse> createAccount(CreateAccountRequest request) {
        log.info("Creating account for customer ID: {}", request.getCustomerId());

        return webClient
                .post()
                .uri(accountServiceUrl + accountServiceEndpoint)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AccountResponse.class)
                .doOnSuccess(account -> log.info("Account created successfully with ID: {} for customer: {}",
                        account.getId(), request.getCustomerId()))
                .doOnError(error -> log.error("Error creating account for customer ID: {}",
                        request.getCustomerId(), error));
    }
}

