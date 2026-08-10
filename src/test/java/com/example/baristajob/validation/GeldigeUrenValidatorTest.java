package com.example.baristajob.validation;

import com.example.baristajob.dto.request.RolRijDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class GeldigeUrenValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void eindUurNaStartUurIsGeldig() {
        RolRijDTO rij = new RolRijDTO("Bar", LocalTime.of(9, 0), LocalTime.of(13, 0), 1);
        assertThat(validator.validate(rij)).isEmpty();
    }

    @Test
    void eindUurVoorStartUurIsOngeldig() {
        RolRijDTO rij = new RolRijDTO("Bar", LocalTime.of(13, 0), LocalTime.of(9, 0), 1);
        assertThat(validator.validate(rij)).isNotEmpty();
    }

    @Test
    void gelijkeUrenZijnOngeldig() {
        RolRijDTO rij = new RolRijDTO("Bar", LocalTime.of(9, 0), LocalTime.of(9, 0), 1);
        assertThat(validator.validate(rij)).isNotEmpty();
    }

    @Test
    void ontbrekendeUrenWordenNietDoorDezeConstraintGeblokkeerd() {
        RolRijDTO rij = new RolRijDTO("Bar", null, null, 1);
        boolean heeftGeldigeUrenFout = validator.validate(rij).stream()
                .anyMatch(v -> v.getConstraintDescriptor().getAnnotation() instanceof GeldigeUren);
        assertThat(heeftGeldigeUrenFout).isFalse();
    }
}
