package com.example.baristajob.validation;

import com.example.baristajob.dto.request.RolRijDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class GeldigeShiftDuurValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private boolean heeftDuurFout(LocalTime start, LocalTime eind) {
        RolRijDTO rij = new RolRijDTO("Bar", start, eind, 1);
        return validator.validate(rij).stream()
                .anyMatch(v -> v.getConstraintDescriptor().getAnnotation() instanceof GeldigeShiftDuur);
    }

    @Test
    void vierUurIsGeldig() {
        assertThat(heeftDuurFout(LocalTime.of(9, 0), LocalTime.of(13, 0))).isFalse();
    }

    @Test
    void eenUurIsTeKort() {
        assertThat(heeftDuurFout(LocalTime.of(9, 0), LocalTime.of(10, 0))).isTrue();
    }

    @Test
    void negenUurIsTeLang() {
        assertThat(heeftDuurFout(LocalTime.of(8, 0), LocalTime.of(17, 0))).isTrue();
    }

    @Test
    void tweeUurIsNogGeldig() {
        assertThat(heeftDuurFout(LocalTime.of(9, 0), LocalTime.of(11, 0))).isFalse();
    }

    @Test
    void achtUurIsNogGeldig() {
        assertThat(heeftDuurFout(LocalTime.of(8, 0), LocalTime.of(16, 0))).isFalse();
    }
}