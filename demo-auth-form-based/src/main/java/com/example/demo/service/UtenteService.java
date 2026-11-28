package com.example.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.UtenteDto;
import com.example.demo.dto.UtenteResponse;
import com.example.demo.model.Utente;
import com.example.demo.repository.UtenteRepository;

import org.springframework.web.server.ResponseStatusException;

@Service
public class UtenteService {

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    UtenteService(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UtenteResponse toResponse(Utente utente) {
        return new UtenteResponse(
                utente.getId(), utente.getNome(), utente.getCognome(),
                utente.getEta(), utente.getUsername(), utente.getRuolo());
    }

    public UtenteResponse getUtenteByNome(String nome) {
        return utenteRepository.findByNome(nome)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato: " + nome));
    }

    public List<UtenteResponse> getAllUtenti() {
        return utenteRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UtenteResponse creaUtente(UtenteDto utenteDto) {
        if (utenteRepository.findByUsername(utenteDto.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username già in uso: " + utenteDto.username());
        }
        Utente nuovo = new Utente();
        nuovo.setNome(utenteDto.nome());
        nuovo.setCognome(utenteDto.cognome());
        nuovo.setEta(utenteDto.eta());
        nuovo.setUsername(utenteDto.username());
        nuovo.setPassword(passwordEncoder.encode(utenteDto.password()));
        return toResponse(utenteRepository.save(nuovo));
    }
}
