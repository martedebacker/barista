package com.example.baristajob.dto.response;

import java.time.LocalTime;
import java.util.List;

public record ShiftCelDTO(
        Long id,
        LocalTime startUur,
        LocalTime eindUur,
        String rol,
        int maxAantalBaristas,
        List<String> baristaNamen,
        boolean vol,
        boolean toegewezenAanGeselecteerdeBarista
) {
}