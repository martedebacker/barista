package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record ShiftSummaryDTO(
        Long id,
        LocalDate datum,
        LocalTime startUur,
        LocalTime eindUur,
        String vestigingNaam
) {
}
