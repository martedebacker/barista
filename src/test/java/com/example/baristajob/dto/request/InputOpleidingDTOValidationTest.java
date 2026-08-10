package com.example.baristajob.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InputOpleidingDTOValidationTest {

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

    private InputOpleidingDTO geldig() {
        return new InputOpleidingDTO("Barman", "Opleiding tot barman",
                List.of(LocalDate.now().plusDays(10)), 4L, 5L, List.of(1L), null);
    }

    @Test
    void geldigeOpleidingHeeftGeenSchendingen() {
        assertThat(validator.validate(geldig())).isEmpty();
    }

    @Test
    void legeTitelWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("", "Opleiding tot barman",
                List.of(LocalDate.now().plusDays(10)), 4L, 5L, List.of(1L), null);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("titel"));
    }

    @Test
    void legeBeschrijvingWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("Barman", "",
                List.of(LocalDate.now().plusDays(10)), 4L, 5L, List.of(1L), null);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("beschrijving"));
    }

    @Test
    void legeDatumsLijstWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("Barman", "Opleiding tot barman",
                List.of(), 4L, 5L, List.of(1L), null);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("datums"));
    }

    @Test
    void datumInHetVerledenWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("Barman", "Opleiding tot barman",
                List.of(LocalDate.now().minusDays(1)), 4L, 5L, List.of(1L), null);

        assertThat(validator.validate(dto)).isNotEmpty();
    }

    @Test
    void negatieveDuurWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("Barman", "Opleiding tot barman",
                List.of(LocalDate.now().plusDays(10)), -1L, 5L, List.of(1L), null);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("duur"));
    }

    @Test
    void negatiefMaxAantalDeelnemersWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("Barman", "Opleiding tot barman",
                List.of(LocalDate.now().plusDays(10)), 4L, -1L, List.of(1L), null);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("maxAantalDeelnemers"));
    }

    @Test
    void legeVestigingenLijstWordtGeweigerd() {
        InputOpleidingDTO dto = new InputOpleidingDTO("Barman", "Opleiding tot barman",
                List.of(LocalDate.now().plusDays(10)), 4L, 5L, List.of(), null);

        assertThat(validator.validate(dto)).anyMatch(v -> v.getPropertyPath().toString().equals("vestigingen"));
    }
}
