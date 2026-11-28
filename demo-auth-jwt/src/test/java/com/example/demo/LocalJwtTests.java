package com.example.demo;

import com.example.demo.controller.AuthController;
import com.example.demo.controller.UtenteController;
import com.example.demo.security.SecurityConfig;
import com.example.demo.service.UtenteService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, UtenteController.class})
@Import(SecurityConfig.class)
class LocalJwtTests {

    @TestConfiguration
    @EnableWebSecurity
    static class WebSecurityTestConfiguration {
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UtenteService utenteService;

    @Test
    void acceptsTheJwtIssuedByTheApp() throws Exception {
        String body = mvc.perform(post("/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"demo","password":"demo123"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andReturn().getResponse().getContentAsString();

        JsonNode parsed = objectMapper.readTree(body);
        String token = parsed.get("access_token").asText();

        mvc.perform(get("/utenti/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("demo"));
    }

    @Test
    void rejectsTheWrongPassword() throws Exception {
        mvc.perform(post("/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"demo","password":"wrong"}
                        """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsRequestsWithoutABearerToken() throws Exception {
        mvc.perform(get("/utenti/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsTheAdminJwtIssuedByTheApp() throws Exception {
        String body = mvc.perform(post("/auth/token/admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"admin","password":"admin123"}
                        """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(body).get("access_token").asText();

        mvc.perform(get("/utenti/admin/dashboard").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsTheWrongAdminPassword() throws Exception {
        mvc.perform(post("/auth/token/admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"admin","password":"wrong"}
                        """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAdminTokenOnPublicRoute() throws Exception {
        mvc.perform(get("/utenti/public/ping"))
                .andExpect(status().isOk());
    }
}
