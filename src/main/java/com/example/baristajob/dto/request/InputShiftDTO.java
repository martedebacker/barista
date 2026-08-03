package com.example.baristajob.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public record InputShiftDTO(
        @NotNull Long vestigingId,
        @NotNull LocalDate datum,
        @NotNull LocalTime startUur,
        @NotNull LocalTime eindUur,
        String rol,
        @Positive int maxAantalBaristas,
        LocalDate herhaalTotDatum
) {
}
