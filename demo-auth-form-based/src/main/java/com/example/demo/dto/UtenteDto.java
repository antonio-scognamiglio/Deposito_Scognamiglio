package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// DTO di ingresso: validato in controller con @Valid
public record UtenteDto(
        @NotBlank String nome,
        @NotBlank String cognome,
        @NotNull @Min(0) Integer eta,
        @NotBlank String username,
        @NotBlank String password) {
}
