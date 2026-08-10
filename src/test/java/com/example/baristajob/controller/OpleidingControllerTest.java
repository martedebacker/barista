package com.example.baristajob.controller;

import com.example.baristajob.config.GlobalControllerAdvice;
import com.example.baristajob.config.SecurityConfig;
import com.example.baristajob.dto.response.OpleidingDetailDTO;
import com.example.baristajob.dto.response.OpleidingOverzichtDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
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

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = OpleidingController.class)
@Import({SecurityConfig.class, GlobalControllerAdvice.class})
class OpleidingControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private OpleidingService opleidingService;

    @MockitoBean
    private BaristaService baristaService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        Barista ingelogd = new Barista("Voornaam", "Achternaam", null, LocalDate.of(2000, 1, 1),
                "v@example.com", null, true, "gebruiker", "hash", Rol.BARISTA);
        when(baristaService.getCurrentBarista(any())).thenReturn(ingelogd);
    }

    // --- MVC: publieke toegang ---

    @Test
    void anoniemKanOpleidingLijstZien() throws Exception {
        when(opleidingService.getOpleidingenOverzicht(any(), any(), any(), any(), anyBoolean()))
                .thenReturn(List.of());

        mockMvc.perform(get("/opleiding"))
                .andExpect(status().isOk())
                .andExpect(view().name("opleidingList"));
    }

    @Test
    void anoniemKanOpleidingDetailZien() throws Exception {
        when(opleidingService.getOpleidingTitel(1L)).thenReturn("Barman");

        mockMvc.perform(get("/opleiding/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("opleidingDetail"));
    }

    // --- MVC: securityregels per rol ---

    @Test
    void anoniemWordtNaarLoginGestuurdBijInschrijven() throws Exception {
        mockMvc.perform(post("/opleiding/1/inschrijven").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void anoniemWordtNaarLoginGestuurdBijNieuweOpleidingForm() throws Exception {
        mockMvc.perform(get("/admin/opleiding/nieuw"))
                .andExpect(status().is3xxRedirection());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijNieuweOpleidingForm() throws Exception {
        mockMvc.perform(get("/admin/opleiding/nieuw"))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminMagNieuweOpleidingFormZien() throws Exception {
        when(opleidingService.getVestigingen()).thenReturn(List.of());
        when(opleidingService.getBaristas()).thenReturn(List.of());

        mockMvc.perform(get("/admin/opleiding/nieuw"))
                .andExpect(status().isOk())
                .andExpect(view().name("opleidingAddForm"));
    }

    // --- REST API: publieke toegang + gelaagde zichtbaarheid ---

    @Test
    void anoniemKrijgtApiOpleidingenLijstAlsJson() throws Exception {
        when(opleidingService.getOpleidingenOverzicht(any(), any(), any(), any(), anyBoolean()))
                .thenReturn(List.of(new OpleidingOverzichtDTO(1L, "Barman", "Beschrijving",
                        List.of(LocalDate.of(2026, 9, 1)), 4, 5, List.of("Centrum (Gent)"), false, false)));

        mockMvc.perform(get("/api/opleidingen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titel").value("Barman"))
                .andExpect(jsonPath("$[0].magDeelnemerslijstZien").value(false));
    }

    @Test
    void anoniemKrijgtApiOpleidingDetailZonderDeelnemers() throws Exception {
        when(opleidingService.getOpleidingDetail(any(), any(), anyBoolean()))
                .thenReturn(new OpleidingDetailDTO(1L, "Barman", "Beschrijving",
                        List.of(LocalDate.of(2026, 9, 1)), 4, 5, List.of("Centrum (Gent)"),
                        false, null, false, null));

        mockMvc.perform(get("/api/opleidingen/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titel").value("Barman"))
                .andExpect(jsonPath("$.deelnemers").value(nullValue()));
    }

    // --- REST API: securityregels per rol ---

    @Test
    void anoniemKrijgtUnauthorizedBijApiInschrijvenVoorOpleiding() throws Exception {
        mockMvc.perform(post("/api/opleidingen/1/inschrijven").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaKanZichViaApiInschrijvenVoorOpleiding() throws Exception {
        mockMvc.perform(post("/api/opleidingen/1/inschrijven").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void anoniemKrijgtUnauthorizedBijApiOpleidingAanmaken() throws Exception {
        mockMvc.perform(post("/api/admin/opleidingen").with(csrf())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijApiOpleidingAanmaken() throws Exception {
        mockMvc.perform(post("/api/admin/opleidingen").with(csrf())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }
}
