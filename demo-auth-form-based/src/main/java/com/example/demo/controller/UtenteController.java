package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.example.demo.dto.UtenteDto;
import com.example.demo.dto.UtenteResponse;
import com.example.demo.service.UtenteService;

@RestController
@RequestMapping("/utenti")
public class UtenteController {

    private final UtenteService utenteService;

    UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    // pubblico: nessun login richiesto
    @GetMapping("/public/ping")
    public String ping() {
        return "pong";
    }

    @GetMapping("/me")
    public Map<String, String> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return Map.of("username", authentication.getName());
    }

    // autenticato
    @GetMapping
    public List<UtenteResponse> getAllUtenti() {
        return utenteService.getAllUtenti();
    }

    @GetMapping("/by-nome/{nome}")
    public UtenteResponse getUtentiByNome(@PathVariable String nome) {
        return utenteService.getUtenteByNome(nome);
    }

    @PostMapping("/new")
    public UtenteResponse creaUtente(@Valid @RequestBody UtenteDto utenteDto) {
        return utenteService.creaUtente(utenteDto);
    }

    // admin: richiede ROLE_ADMIN
    @GetMapping("/admin/dashboard")
    public String dashboard() {
        return "Benvenuto nella dashboard amministrativa";
    }
}
