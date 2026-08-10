package com.example.baristajob.dto.request;

import com.example.baristajob.model.Rol;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class InputBaristaDTOValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setup() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private InputBaristaDTO geldig() {
        return new InputBaristaDTO("Ann", "Bekend", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);
    }

    @Test
    void geldigeBaristaHeeftGeenSchendingen() {
        assertThat(validator.validate(geldig())).isEmpty();
    }

    @Test
    void voornaamZonderHoofdletterWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("ann", "Bekend", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("voornaam"));
    }

    @Test
    void meerwoordigeAchternaamWordtAanvaard() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "De Backer", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).isEmpty();
    }

    @Test
    void legeVoornaamWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("", "Bekend", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("voornaam"));
    }

    @Test
    void ongeldigEmailWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "Bekend", 1L, LocalDate.now().minusYears(20),
                "geen-email", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("email"));
    }

    @Test
    void studentennummerMetVerkeerdAantalCijfersWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "Bekend", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "123", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("studentennummer"));
    }

    @Test
    void legeStudentennummerIsToegelatenOmdatHetOptioneelIs() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "Bekend", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).noneMatch(v -> v.getPropertyPath().toString().equals("studentennummer"));
    }

    @Test
    void geboortedatumBuitenLeeftijdsgrensWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "Bekend", 1L, LocalDate.now().minusYears(15),
                "ann@example.com", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("geboortedatum"));
    }

    @Test
    void ontbrekendeVestigingWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "Bekend", null, LocalDate.now().minusYears(20),
                "ann@example.com", "12345678", true, "ann", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("vestigingId"));
    }

    @Test
    void ontbrekendeGebruikersnaamWordtGeweigerd() {
        InputBaristaDTO dto = new InputBaristaDTO("Ann", "Bekend", 1L, LocalDate.now().minusYears(20),
                "ann@example.com", "12345678", true, "", "wachtwoord", Rol.BARISTA);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("gebruikersnaam"));
    }
}
