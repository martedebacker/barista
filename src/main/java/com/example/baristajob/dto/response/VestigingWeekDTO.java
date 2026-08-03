package com.example.baristajob.dto.response;

import java.util.Map;

public record VestigingWeekDTO(
        WeekOverzichtDTO overzicht,
        Map<Long, ShiftPaneelDTO> panelen
) {
}