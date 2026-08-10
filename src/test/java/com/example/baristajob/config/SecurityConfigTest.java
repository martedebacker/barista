package com.example.baristajob.config;

import com.example.baristajob.controller.IndexController;
import com.example.baristajob.security.BaristaUserDetailsService;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
import com.example.baristajob.service.VestigingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = IndexController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private BaristaUserDetailsService baristaUserDetailsService;

    @MockitoBean
    private BaristaService baristaService;

    @MockitoBean
    private VestigingService vestigingService;

    @MockitoBean
    private OpleidingService opleidingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void loginGet() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void anoniemKanOverzichtspaginaZien() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @WithMockUser(roles = "ADMIN")
    @Test
    void adminKanOverzichtspaginaZien() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaKanOverzichtspaginaZien() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    void verkeerdWachtwoordWordtGeweigerd() throws Exception {
        when(baristaUserDetailsService.loadUserByUsername("sandra")).thenReturn(
                User.withUsername("sandra").password(passwordEncoder.encode("sandra123")).roles("BARISTA").build());

        mockMvc.perform(formLogin("/login")
                        .user("username", "sandra")
                        .password("password", "verkeerd"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void juistWachtwoordLogtIn() throws Exception {
        when(baristaUserDetailsService.loadUserByUsername("sandra")).thenReturn(
                User.withUsername("sandra").password(passwordEncoder.encode("sandra123")).roles("BARISTA").build());

        mockMvc.perform(formLogin("/login")
                        .user("username", "sandra")
                        .password("password", "sandra123"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/"));
    }

    // --- Toegang blokkeren/permitteren per rol, over de admin- en zelfbedieningsroutes heen ---
    //
    // De AuthorizationFilter blokkeert een aanvraag al vóórdat Spring MVC een handler zoekt,
    // dus deze negatieve gevallen werken ook al is de eigenlijke controller (bv. BaristaController)
    // niet geladen in deze @WebMvcTest-slice die enkel IndexController bevat. De positieve
    // (toegestane) gevallen per rol staan in de controller-specifieke testklassen, waar de
    // echte handler wél geladen is en een concreet resultaat (view/JSON) geverifieerd kan worden.

    @Test
    void anoniemWordtNaarLoginGestuurdVoorAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin/barista"))
                .andExpect(status().is3xxRedirection());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenVoorAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin/barista"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anoniemKrijgtUnauthorizedVoorApiAdminRoutes() throws Exception {
        mockMvc.perform(get("/api/admin/baristas"))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenVoorApiAdminRoutes() throws Exception {
        mockMvc.perform(get("/api/admin/baristas"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anoniemWordtNaarLoginGestuurdVoorZelfbedieningsroutes() throws Exception {
        mockMvc.perform(get("/barista/me"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void anoniemKrijgtUnauthorizedVoorApiZelfbedieningsroutes() throws Exception {
        mockMvc.perform(get("/api/baristas/me"))
                .andExpect(status().isUnauthorized());
    }
}
