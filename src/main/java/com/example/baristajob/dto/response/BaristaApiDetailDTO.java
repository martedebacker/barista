package com.example.baristajob.dto.response;

import com.example.baristajob.utils.LocalDateTimeSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BaristaApiDetailDTO(
        Long id,
        String voornaam,
        String stad,
        String achternaam,
        String vestigingNaam,
        LocalDate geboortedatum,
        Boolean actief,
        Integer aantalShifts,
        List<String> opleidingen,
        String email,
        String studentennummer,
        Boolean administratiefGeblokkeerd,
        List<BaristaShiftDTO> shiftenToekomstig,
        List<BaristaShiftDTO> shiftenAfgelopen,
        List<String> opleidingenVoltooid,
        List<String> opleidingenGepland,
        @JsonSerialize(using = LocalDateTimeSerializer.class) LocalDateTime createdDateTime
) {
}
