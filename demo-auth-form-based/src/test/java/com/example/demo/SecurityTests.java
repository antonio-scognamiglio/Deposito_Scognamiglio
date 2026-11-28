package com.example.demo;

import com.example.demo.controller.UtenteController;
import com.example.demo.repository.UtenteRepository;
import com.example.demo.security.SecurityConfig;
import com.example.demo.security.UtenteUserDetailsService;
import com.example.demo.service.UtenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UtenteController.class)
@Import({SecurityConfig.class, UtenteUserDetailsService.class})
class SecurityTests {

    @TestConfiguration
    @EnableWebSecurity
    static class WebSecurityTestConfiguration {}

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UtenteRepository utenteRepository;

    @MockitoBean
    private UtenteService utenteService;

    @Test
    void pingIsPublic() throws Exception {
        mvc.perform(get("/utenti/public/ping"))
                .andExpect(status().isOk());
    }

    @Test
    void meRequiresAuthentication() throws Exception {
        mvc.perform(get("/utenti/me"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void adminDashboardRequiresAdmin() throws Exception {
        mvc.perform(get("/utenti/admin/dashboard"))
                .andExpect(status().is3xxRedirection());
    }
}
