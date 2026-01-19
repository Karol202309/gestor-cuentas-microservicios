package com.company.customer.interfaceadapter.mapper;

import com.company.customer.domain.entity.Customer;
import com.company.customer.infrastructure.persistence.entity.CustomerEntity;

public class CustomerApiMapper {

    public static Customer toDomain(CustomerEntity entity) {
        Customer customer = new Customer();
        customer.setId(entity.getId());
        customer.setName(entity.getName());
        customer.setGender(entity.getGender());
        customer.setAge(entity.getAge());
        customer.setIdentification(entity.getIdentification());
        customer.setAddress(entity.getAddress());
        customer.setPhone(entity.getPhone());
        customer.setPassword(entity.getPassword());
        customer.setStatus(entity.getStatus());
        return customer;
    }

    public static CustomerEntity toEntity(Customer customer) {
        return CustomerEntity.builder()
                .id(customer.getId())
                .name(customer.getName())
                .gender(customer.getGender())
                .age(customer.getAge())
                .identification(customer.getIdentification())
                .address(customer.getAddress())
                .phone(customer.getPhone())
                .password(customer.getPassword())
                .status(customer.getStatus())
                .build();
    }
}

