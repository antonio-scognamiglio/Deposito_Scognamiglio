package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.model.Utente;
import com.example.demo.repository.UtenteRepository;

@SpringBootApplication
public class DemoApplication {

    private static final Logger log = LoggerFactory.getLogger(DemoApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    // Seed all'avvio: crea l'admin se non esiste; se esiste, garantisce ruolo ADMIN.
    @Bean
    public CommandLineRunner creaAdmin(
            UtenteRepository utenteRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.admin.username}") String adminUsername,
            @Value("${app.seed.admin.password}") String adminPassword) {
        return args -> {
            var esistente = utenteRepository.findByUsername(adminUsername);
            if (esistente.isPresent()) {
                var admin = esistente.get();
                if (!"ADMIN".equals(admin.getRuolo())) {
                    admin.setRuolo("ADMIN");
                    utenteRepository.save(admin);
                    log.info("Admin esistente: ruolo aggiornato a ADMIN");
                }
                return;
            }
            Utente admin = new Utente();
            admin.setNome("Admin");
            admin.setCognome("Sistema");
            admin.setEta(0);
            admin.setUsername(adminUsername);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRuolo("ADMIN");
            utenteRepository.save(admin);
            log.info("Admin creato: {}", adminUsername);
        };
    }
}
