package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record BaristaShiftDTO(
        Long id,
        LocalDate datum,
        LocalTime startUur,
        LocalTime eindUur,
        String rol,
        String vestigingNaam
) {
}
