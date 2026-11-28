package com.example.demo.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.model.Utente;
import com.example.demo.repository.UtenteRepository;

@Service
public class UtenteUserDetailsService implements UserDetailsService {

    private final UtenteRepository utenteRepository;

    UtenteUserDetailsService(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utente utente = utenteRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato: " + username));

        String ruolo = (utente.getRuolo() == null || utente.getRuolo().isBlank()) ? "USER" : utente.getRuolo();

        return User.builder()
                .username(utente.getUsername())
                .password(utente.getPassword()) // hash BCrypt dal DB
                .authorities("ROLE_" + ruolo.toUpperCase())
                .build();
    }
}
