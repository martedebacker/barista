package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record ShiftDTO(
        Long id,
        LocalDate datum,
        LocalTime startUur,
        LocalTime eindUur,
        String rol,
        Long vestigingId,
        String vestigingNaam,
        Long baristaId,
        String baristaNaam
) {
}
