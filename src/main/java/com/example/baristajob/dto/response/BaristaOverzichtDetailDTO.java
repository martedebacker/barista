package com.example.baristajob.dto.response;

import com.example.baristajob.utils.LocalDateTimeSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BaristaOverzichtDetailDTO(
        Long id,
        String voornaam,
        String achternaam,
        String vestigingNaam,
        String stad,
        LocalDate geboortedatum,
        String email,
        String studentennummer,
        boolean actief,
        int aantalShifts,
        List<String> opleidingen,
        boolean administratiefGeblokkeerd,
        @JsonSerialize(using = LocalDateTimeSerializer.class) LocalDateTime createdDateTime
) {
}
