package com.example.baristajob.validation;

import com.example.baristajob.dto.request.EditBaristaDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LeeftijdTussenValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private EditBaristaDTO metGeboortedatum(LocalDate geboortedatum) {
        return new EditBaristaDTO("Voornaam", "Achternaam", 1L, geboortedatum, "v@example.com", null, true, null);
    }

    private boolean heeftLeeftijdFout(EditBaristaDTO dto) {
        Set<ConstraintViolation<EditBaristaDTO>> violations = validator.validate(dto);
        return violations.stream().anyMatch(v -> "geboortedatum".equals(v.getPropertyPath().toString()));
    }

    @Test
    void leeftijdBinnenBereikIsGeldig() {
        assertThat(heeftLeeftijdFout(metGeboortedatum(LocalDate.now().minusYears(20)))).isFalse();
    }

    @Test
    void teJongIsOngeldig() {
        assertThat(heeftLeeftijdFout(metGeboortedatum(LocalDate.now().minusYears(15)))).isTrue();
    }

    @Test
    void teOudIsOngeldig() {
        assertThat(heeftLeeftijdFout(metGeboortedatum(LocalDate.now().minusYears(31)))).isTrue();
    }

    @Test
    void ondergrensIsNogGeldig() {
        assertThat(heeftLeeftijdFout(metGeboortedatum(LocalDate.now().minusYears(16)))).isFalse();
    }

    @Test
    void bovengrensIsNogGeldig() {
        assertThat(heeftLeeftijdFout(metGeboortedatum(LocalDate.now().minusYears(30)))).isFalse();
    }
}