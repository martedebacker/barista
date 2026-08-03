package com.example.baristajob.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record InputOpleidingDTO(
        @NotBlank String titel,
        @NotBlank String beschrijving,
        @NotEmpty List<@NotNull @Future LocalDate> datums,
        @NotNull @Positive Long duur,
        @NotNull @Positive Long maxAantalDeelnemers,
        @NotEmpty List<@NotNull Long> vestigingen

        ) {
}