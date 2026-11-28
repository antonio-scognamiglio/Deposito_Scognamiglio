package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nome;

    @NotBlank
    private String cognome;

    @NotNull
    @Min(0)
    private Integer eta;

    // nome di login: usato da findByUsername nel flusso di login / nei controlli
    @NotBlank
    private String username;

    // hash della password (BCrypt) — MAI in chiaro
    @NotBlank
    private String password;

    // ruolo semplice: "USER" default, "ADMIN" per admin
    @NotBlank
    private String ruolo = "USER";

    @OneToMany(mappedBy = "utente", fetch = jakarta.persistence.FetchType.LAZY)
    private List<Computer> computerList;
}
