package com.example.customers.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressDto(
        Long id,
        @NotBlank(message = "Street is required") String street,
        @NotBlank(message = "City is required") String city,
        String state,
        @NotBlank(message = "ZipCode is required") String zipCode,
        String country
) {
}