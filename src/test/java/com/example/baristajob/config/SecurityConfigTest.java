package com.example.baristajob.config;

import com.example.baristajob.controller.IndexController;
import com.example.baristajob.security.BaristaUserDetailsService;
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
    void anoniemWordtNaarVestigingGestuurd() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/vestiging"));
    }

    @WithMockUser(roles = "ADMIN")
    @Test
    void adminWordtNaarBaristaGestuurd() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/barista"));
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaWordtNaarEigenProfielGestuurd() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/barista/me"));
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
}
