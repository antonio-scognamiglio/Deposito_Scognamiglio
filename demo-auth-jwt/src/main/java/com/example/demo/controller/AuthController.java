package com.example.demo.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final long TOKEN_LIFETIME_SECONDS = 900; // 15 minuti

    @Value("${app.jwt.demo.username}")
    private String demoUsername;
    @Value("${app.jwt.demo.password}")
    private String demoPassword;
    @Value("${app.jwt.admin.username}")
    private String adminUsername;
    @Value("${app.jwt.admin.password}")
    private String adminPassword;

    private final JwtEncoder jwtEncoder;

    public AuthController(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    @PostMapping(value = "/token", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> token(@RequestBody LoginRequest login) {
        if (!demoUsername.equals(login.username()) || !demoPassword.equals(login.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenziali non valide"));
        }
        return tokenResponse(login.username(), null);
    }

    @PostMapping(value = "/token/admin", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> adminToken(@RequestBody LoginRequest login) {
        if (!adminUsername.equals(login.username()) || !adminPassword.equals(login.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenziali non valide"));
        }
        return tokenResponse(login.username(), "admin");
    }

    private ResponseEntity<Map<String, Object>> tokenResponse(String subject, String scope) {
        Instant now = Instant.now();
        var claimsBuilder = JwtClaimsSet.builder()
                .subject(subject)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(TOKEN_LIFETIME_SECONDS));
        if (scope != null) {
            claimsBuilder.claim("scope", scope);
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String accessToken = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claimsBuilder.build())).getTokenValue();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "access_token", accessToken,
                        "token_type", "Bearer",
                        "expires_in", TOKEN_LIFETIME_SECONDS));
    }

    public record LoginRequest(String username, String password) {}
}
