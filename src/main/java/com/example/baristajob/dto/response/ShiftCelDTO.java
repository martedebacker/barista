package com.example.baristajob.dto.response;

import java.time.LocalTime;

public record ShiftCelDTO(
        Long id,
        LocalTime startUur,
        LocalTime eindUur,
        String rol,
        boolean bezet,
        boolean toegewezenAanGeselecteerdeBarista
) {
}