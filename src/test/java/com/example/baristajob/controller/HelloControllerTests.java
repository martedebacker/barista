package com.example.baristajob.controller;

import com.example.baristajob.config.GlobalControllerAdvice;
import com.example.baristajob.config.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HelloController.class)
@Import({SecurityConfig.class, GlobalControllerAdvice.class})
public class HelloControllerTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @WithMockUser(username = "barista", roles = "BARISTA")
    @Test
    void testAccessWithUserRole() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(view().name("hello"))
                .andExpect(model().attributeExists("username"))
                .andExpect(model().attribute("username", "barista"));
    }

    @WithMockUser(username = "user", roles = { "NOT_USER" })
    @Test
    void testNoAccessWithWrongUserRole() throws Exception  {
        mockMvc.perform(get("/hello")).andExpect(status().isForbidden());
    }
}

