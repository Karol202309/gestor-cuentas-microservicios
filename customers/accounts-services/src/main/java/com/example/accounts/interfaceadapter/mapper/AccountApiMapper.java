package com.example.accounts.interfaceadapter.mapper;

import com.example.accounts.domain.entity.Account;
import com.example.accounts.domain.entity.Movement;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AccountApiMapper {

    public Account toAccountDomain(Map<String, Object> request) {
        return Account.builder()
                .accountNumber((String) request.get("accountNumber"))
                .accountType((String) request.get("accountType"))
                .initialBalance(java.math.BigDecimal.valueOf(((Number) request.get("initialBalance")).doubleValue()))
                .status((Boolean) request.get("status"))
                .customerId(((Number) request.get("customerId")).longValue())
                .build();
    }

    public Movement toMovementDomain(Map<String, Object> request) {
        return Movement.builder()
                .movementType((String) request.get("movementType"))
                .amount(java.math.BigDecimal.valueOf(((Number) request.get("amount")).doubleValue()))
                .accountId(((Number) request.get("accountId")).longValue())
                .build();
    }
}



