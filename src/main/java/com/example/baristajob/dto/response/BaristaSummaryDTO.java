package com.example.baristajob.dto.response;

import java.time.LocalDate;

public record BaristaSummaryDTO(
        Long id,
        String voornaam,
        String achternaam,
        String stad,
        LocalDate geboortedatum,
        boolean actief,
        int aantalShifts
) {
}