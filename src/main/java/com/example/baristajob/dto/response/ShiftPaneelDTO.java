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
        int maxAantalBaristas,
        String vestigingNaam,
        boolean vol,
        List<Barista> toegewezenBaristas,
        List<Barista> beschikbareBaristas
) {
}