package com.example.baristajob.controller;

import com.example.baristajob.config.GlobalControllerAdvice;
import com.example.baristajob.config.SecurityConfig;
import com.example.baristajob.dto.response.ShiftDTO;
import com.example.baristajob.dto.response.ShiftPaneelDTO;
import com.example.baristajob.dto.response.VestigingWeekDTO;
import com.example.baristajob.dto.response.WeekOverzichtDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.ShiftService;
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
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = ShiftController.class)
@Import({SecurityConfig.class, GlobalControllerAdvice.class})
class ShiftControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private ShiftService shiftService;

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
        when(shiftService.getBaristaWeekOverzicht(any(), any()))
                .thenReturn(new WeekOverzichtDTO(List.of(), List.of()));
    }

    // --- MVC: bestaand gedrag ---

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaKrijgtEnkelEigenTabZonderBeheerpaneel() throws Exception {
        mockMvc.perform(get("/shift"))
                .andExpect(status().isOk())
                .andExpect(view().name("shift"));
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminKrijgtBeheerpaneelMetOnbezetteePlekZonderCrash() throws Exception {
        Vestiging vestiging = new Vestiging("Centrum", "Gent", 10);
        when(shiftService.getVestigingen()).thenReturn(List.of(vestiging));

        Map<Long, ShiftPaneelDTO> panelen = new LinkedHashMap<>();
        panelen.put(1L, new ShiftPaneelDTO(1L, LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(13, 0),
                "Bar", "Centrum", null, List.of()));
        when(shiftService.getVestigingWeekData(any(), any()))
                .thenReturn(new VestigingWeekDTO(new WeekOverzichtDTO(List.of(), List.of()), panelen));

        mockMvc.perform(get("/shift").param("vestigingId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("shift"));
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void nieuweShiftMetEindUurVoorStartUurToontFormulierMetFout() throws Exception {
        when(shiftService.getVestigingen()).thenReturn(List.of());

        mockMvc.perform(post("/admin/shift").with(csrf())
                        .param("vestigingId", "1")
                        .param("datum", "2026-08-10")
                        .param("rollen[0].rol", "Bar")
                        .param("rollen[0].startUur", "13:00")
                        .param("rollen[0].eindUur", "09:00")
                        .param("rollen[0].aantal", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("shiftAddForm"));
    }

    // --- MVC: securityregels per rol ---

    @Test
    void anoniemWordtNaarLoginGestuurdBijShiftOverzicht() throws Exception {
        mockMvc.perform(get("/shift"))
                .andExpect(status().is3xxRedirection());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijNieuweShiftForm() throws Exception {
        mockMvc.perform(get("/admin/shift/nieuw"))
                .andExpect(status().isForbidden());
    }

    // --- REST API: securityregels per rol ---

    @Test
    void anoniemKrijgtUnauthorizedBijApiAdminShiftenLijst() throws Exception {
        mockMvc.perform(get("/api/admin/shiften"))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijApiAdminShiftenLijst() throws Exception {
        mockMvc.perform(get("/api/admin/shiften"))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminKrijgtApiShiftenLijstAlsJson() throws Exception {
        when(shiftService.getShiften(any(), any(), any(), any())).thenReturn(List.of(
                new ShiftDTO(1L, LocalDate.of(2026, 8, 10), LocalTime.of(9, 0), LocalTime.of(13, 0),
                        "Bar", 1L, "Centrum", null, null)
        ));

        mockMvc.perform(get("/api/admin/shiften"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rol").value("Bar"));
    }

    @Test
    void anoniemKrijgtUnauthorizedBijApiMijnShiften() throws Exception {
        mockMvc.perform(get("/api/shiften/mijn"))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaKrijgtEigenShiftenViaApi() throws Exception {
        when(shiftService.getShiften(any(), any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/shiften/mijn"))
                .andExpect(status().isOk());
    }

    @Test
    void anoniemKrijgtUnauthorizedBijApiInschrijvenVoorShift() throws Exception {
        mockMvc.perform(post("/api/shiften/1/inschrijven").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaKanZichViaApiInschrijvenVoorShift() throws Exception {
        when(shiftService.assignBaristaToShift(any(), any())).thenReturn(null);
        when(shiftService.toDTO(any())).thenReturn(
                new ShiftDTO(1L, LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(13, 0),
                        "Bar", 1L, "Centrum", 5L, "Voornaam Achternaam"));

        mockMvc.perform(post("/api/shiften/1/inschrijven").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("Bar"));
    }
}
