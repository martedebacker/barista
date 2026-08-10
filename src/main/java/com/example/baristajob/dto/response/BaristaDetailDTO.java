package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.util.List;

public record BaristaDetailDTO(
        Long id,
        String voornaam,
        String achternaam,
        String stad,
        LocalDate geboortedatum,
        String email,
        String studentennummer,
        boolean actief,
        List<String> opleidingen,
        int aantalShifts,
        String gebruikersnaam,
        String rol,
        boolean administratiefGeblokkeerd
) {
}