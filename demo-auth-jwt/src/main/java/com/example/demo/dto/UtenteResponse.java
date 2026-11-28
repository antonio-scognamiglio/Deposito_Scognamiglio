package com.example.demo.dto;

// DTO di risposta: MAI la password (hash o chiaro)
public record UtenteResponse(
        Long id,
        String nome,
        String cognome,
        Integer eta,
        String username,
        String ruolo) {
}
