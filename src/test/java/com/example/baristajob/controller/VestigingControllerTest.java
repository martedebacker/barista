package com.example.baristajob.controller;

import com.example.baristajob.config.GlobalControllerAdvice;
import com.example.baristajob.config.SecurityConfig;
import com.example.baristajob.dto.response.VestigingOverzichtDTO;
import com.example.baristajob.service.VestigingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = VestigingController.class)
@Import({SecurityConfig.class, GlobalControllerAdvice.class})
class VestigingControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private VestigingService vestigingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    // --- MVC: publieke toegang ---

    @Test
    void anoniemKanVestigingLijstZien() throws Exception {
        when(vestigingService.getAllVestigingen()).thenReturn(List.of());

        mockMvc.perform(get("/vestiging"))
                .andExpect(status().isOk())
                .andExpect(view().name("vestigingList"));
    }

    @Test
    void anoniemKanVestigingDetailZien() throws Exception {
        when(vestigingService.getVestiginNaam(1L)).thenReturn("Taverne Tgelag");

        mockMvc.perform(get("/vestiging/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("vestigingDetail"));
    }

    // --- MVC: securityregels per rol ---

    @Test
    void anoniemWordtNaarLoginGestuurdBijNieuweVestigingForm() throws Exception {
        mockMvc.perform(get("/admin/vestiging/nieuw"))
                .andExpect(status().is3xxRedirection());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijNieuweVestigingForm() throws Exception {
        mockMvc.perform(get("/admin/vestiging/nieuw"))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminMagNieuweVestigingFormZien() throws Exception {
        when(vestigingService.getAllVestigingen()).thenReturn(List.of());

        mockMvc.perform(get("/admin/vestiging/nieuw"))
                .andExpect(status().isOk())
                .andExpect(view().name("vestigingAddForm"));
    }

    // --- REST API: publieke toegang ---

    @Test
    void anoniemKrijgtApiVestigingenLijstAlsJson() throws Exception {
        when(vestigingService.getVestigingenOverzicht()).thenReturn(List.of(
                new VestigingOverzichtDTO(1L, "Taverne Tgelag", "Zele", 130, 5)
        ));

        mockMvc.perform(get("/api/vestigingen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].naam").value("Taverne Tgelag"));
    }

    @Test
    void anoniemKrijgtApiVestigingDetail() throws Exception {
        when(vestigingService.getVestigingOverzicht(1L))
                .thenReturn(new VestigingOverzichtDTO(1L, "Taverne Tgelag", "Zele", 130, 5));

        mockMvc.perform(get("/api/vestigingen/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stad").value("Zele"));
    }

    // --- REST API: securityregels per rol ---

    @Test
    void anoniemKrijgtUnauthorizedBijApiVestigingAanmaken() throws Exception {
        mockMvc.perform(post("/api/admin/vestigingen").with(csrf())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijApiVestigingAanmaken() throws Exception {
        mockMvc.perform(post("/api/admin/vestigingen").with(csrf())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminKanVestigingAanmakenViaApi() throws Exception {
        when(vestigingService.addVestiging(any())).thenReturn(1L);
        when(vestigingService.getVestigingOverzicht(1L))
                .thenReturn(new VestigingOverzichtDTO(1L, "Nieuwe Vestiging", "Gent", 20, 0));

        mockMvc.perform(post("/api/admin/vestigingen").with(csrf())
                        .contentType("application/json")
                        .content("{\"naam\":\"Nieuwe Vestiging\",\"stad\":\"Gent\",\"aantalZitplaatsen\":20}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.naam").value("Nieuwe Vestiging"));
    }

    @Test
    void anoniemKrijgtUnauthorizedBijApiVestigingVerwijderen() throws Exception {
        mockMvc.perform(delete("/api/admin/vestigingen/1").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijApiVestigingVerwijderen() throws Exception {
        mockMvc.perform(delete("/api/admin/vestigingen/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

}
