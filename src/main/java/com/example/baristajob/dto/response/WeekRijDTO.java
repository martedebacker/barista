package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record WeekRijDTO(
        String label,
        Map<LocalDate, List<ShiftCelDTO>> cellen
) {
}