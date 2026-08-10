package com.example.baristajob.dto.response;

import com.example.baristajob.model.Barista;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ShiftPaneelDTO(
        Long id,
        LocalDate datum,
        LocalTime startUur,
        LocalTime eindUur,
        String rol,
        String vestigingNaam,
        Barista toegewezenBarista,
        List<Barista> beschikbareBaristas
) {
}