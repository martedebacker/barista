package com.example.baristajob.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public record InputOpleidingDTO(
        @NotBlank(message = "{veld.verplicht}") String titel,
        @NotBlank(message = "{veld.verplicht}") String beschrijving,
        @DateTimeFormat(pattern = "yyyy-MM-dd") @NotEmpty(message = "{opleiding.datums.verplicht}")
        List<@NotNull(message = "{veld.verplicht}") @Future(message = "{opleiding.datum.toekomst}") LocalDate> datums,
        @NotNull(message = "{veld.verplicht}") @Positive(message = "{moet.positief.zijn}") Long duur,
        @NotNull(message = "{veld.verplicht}") @Positive(message = "{moet.positief.zijn}") Long maxAantalDeelnemers,
        @NotEmpty(message = "{opleiding.vestigingen.verplicht}") List<@NotNull(message = "{veld.verplicht}") Long> vestigingen,
        Long coordinatorId
        ) {
}
