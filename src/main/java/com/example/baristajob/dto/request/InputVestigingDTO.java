package com.example.baristajob.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record InputVestigingDTO(
        @NotBlank String naam,
        @NotBlank String stad,
        @NotNull @Positive int aantalZitplaatsen,
        @NotNull @Positive int aantalActieveBaristas
) {
}
