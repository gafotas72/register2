package com.example.customers.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClientDto(
        Long id,
        @NotBlank(message = "Name is required") String name,
        @Email(message = "Invalid email format") String email,
        String phone,
        AddressDto address
) {
}
