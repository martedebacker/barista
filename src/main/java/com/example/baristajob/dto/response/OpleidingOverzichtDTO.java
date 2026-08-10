package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.util.List;

public record OpleidingOverzichtDTO(
        Long id,
        String titel,
        String beschrijving,
        List<LocalDate> datums,
        int duur,
        int maxAantalDeelnemers,
        List<String> vestigingen,
        boolean vol,
        boolean magDeelnemerslijstZien
) {
}
