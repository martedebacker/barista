package com.example.baristajob.controller;

import com.example.baristajob.config.GlobalControllerAdvice;
import com.example.baristajob.config.SecurityConfig;
import com.example.baristajob.dto.response.BaristaOverzichtDetailDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.exceptions.BaristaNotFoundException;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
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
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = BaristaController.class)
@Import({SecurityConfig.class, GlobalControllerAdvice.class})
class BaristaControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private BaristaService baristaService;

    @MockitoBean
    private ShiftService shiftService;

    @MockitoBean
    private OpleidingService opleidingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    // --- MVC: bestaand gedrag ---

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void geboortedatumBlijftIsoGeformatteerdBehoudenBijValidatiefout() throws Exception {
        mockMvc.perform(post("/admin/barista").with(csrf())
                        .param("voornaam", "Ann")
                        .param("achternaam", "B")
                        .param("vestigingId", "1")
                        .param("geboortedatum", "2015-03-04")
                        .param("email", "ann@example.com")
                        .param("actief", "false")
                        .param("gebruikersnaam", "ann")
                        .param("wachtwoord", "wachtwoord"))
                .andExpect(status().isOk())
                .andExpect(view().name("baristaAddForm"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"2015-03-04\"")));
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void meerwoordigeAchternaamWordtAanvaard() throws Exception {
        mockMvc.perform(post("/admin/barista").with(csrf())
                        .param("voornaam", "Ann")
                        .param("achternaam", "De Backer")
                        .param("vestigingId", "1")
                        .param("geboortedatum", "2000-01-01")
                        .param("email", "ann@example.com")
                        .param("actief", "false")
                        .param("gebruikersnaam", "ann")
                        .param("wachtwoord", "wachtwoord"))
                .andExpect(status().is3xxRedirection());
    }

    // --- MVC: securityregels per rol ---

    @Test
    void anoniemWordtNaarLoginGestuurdBijAdminBaristaLijst() throws Exception {
        mockMvc.perform(get("/admin/barista"))
                .andExpect(status().is3xxRedirection());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijAdminBaristaLijst() throws Exception {
        mockMvc.perform(get("/admin/barista"))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminMagAdminBaristaLijstZien() throws Exception {
        when(baristaService.getBaristas(any(), any(), any(), any())).thenReturn(List.of());
        when(baristaService.getSteden()).thenReturn(List.of());

        mockMvc.perform(get("/admin/barista"))
                .andExpect(status().isOk())
                .andExpect(view().name("baristaForm"));
    }

    @Test
    void anoniemWordtNaarLoginGestuurdBijEigenProfiel() throws Exception {
        mockMvc.perform(get("/barista/me"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void anoniemKrijgtEchteFoutpaginaBijNietBestaandeBaristaIpvLoginRedirect() throws Exception {
        when(baristaService.getBaristaOverzichtDetail(999L))
                .thenThrow(new BaristaNotFoundException(999L));

        mockMvc.perform(get("/barista/999"))
                .andExpect(status().isNotFound());
    }

    // --- REST API: gelaagde zichtbaarheid ---

    @Test
    void anoniemKrijgtEnkelBeperkteApiBaristaDetail() throws Exception {
        when(baristaService.getBaristaOverzichtDetail(1L)).thenReturn(new BaristaOverzichtDetailDTO(
                1L, "Ann", "Bekend", "Centrum", "Gent", LocalDate.of(2000, 1, 1),
                "ann@example.com", null, true, 0, List.of(), false, null));

        mockMvc.perform(get("/api/baristas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.voornaam").value("Ann"))
                .andExpect(jsonPath("$.stad").value("Gent"))
                .andExpect(jsonPath("$.achternaam").value(nullValue()))
                .andExpect(jsonPath("$.email").value(nullValue()));
    }

    @WithMockUser(roles = "BARISTA", username = "ann")
    @Test
    void ingelogdeBaristaKrijgtBasisgegevensMaarGeenAdminVeldenVanAndereBarista() throws Exception {
        var ingelogd = new Barista("Ander", "Persoon", null,
                LocalDate.of(1999, 1, 1), "x@example.com", null, true, "ann", "hash",
                Rol.BARISTA);
        setId(ingelogd, 99L);
        when(baristaService.getCurrentBarista(any())).thenReturn(ingelogd);
        when(baristaService.getBaristaOverzichtDetail(1L)).thenReturn(new BaristaOverzichtDetailDTO(
                1L, "Ann", "Bekend", "Centrum", "Gent", LocalDate.of(2000, 1, 1),
                "ann@example.com", "12345678", true, 3, List.of(), false, null));

        mockMvc.perform(get("/api/baristas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.achternaam").value("Bekend"))
                .andExpect(jsonPath("$.aantalShifts").value(3))
                .andExpect(jsonPath("$.email").value(nullValue()));
    }

    // --- REST API: securityregels per rol ---

    @Test
    void anoniemKrijgtUnauthorizedBijApiAdminBaristaLijst() throws Exception {
        mockMvc.perform(get("/api/admin/baristas"))
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijApiAdminBaristaLijst() throws Exception {
        mockMvc.perform(get("/api/admin/baristas"))
                .andExpect(status().isForbidden());
    }

    @WithMockUser(roles = {"ADMIN", "BARISTA"})
    @Test
    void adminKrijgtApiBaristaLijstAlsJson() throws Exception {
        when(baristaService.getBaristas(any(), any(), any(), any())).thenReturn(List.of(
                new BaristaSummaryDTO(1L, "Ann", "Bekend", "Gent", LocalDate.of(2000, 1, 1), true, 0)
        ));

        mockMvc.perform(get("/api/admin/baristas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].voornaam").value("Ann"));
    }

    @WithMockUser(roles = "BARISTA")
    @Test
    void baristaZonderAdminKrijgtVerbodenBijApiBaristaAanmaken() throws Exception {
        mockMvc.perform(post("/api/admin/baristas").with(csrf())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    private static void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
