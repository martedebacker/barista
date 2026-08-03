package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.util.List;

public record WeekOverzichtDTO(
        List<LocalDate> dagen,
        List<WeekRijDTO> rijen
) {
}