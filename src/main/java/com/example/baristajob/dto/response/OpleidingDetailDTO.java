package com.example.baristajob.dto.response;

import java.time.LocalDate;
import java.util.List;

public record OpleidingDetailDTO(
        Long id,
        String titel,
        String beschrijving,
        List<LocalDate> datums,
        int duur,
        int maxAantalDeelnemers,
        List<String> vestigingen,
        boolean vol,
        Boolean alIngeschreven,
        boolean magDeelnemerslijstZien,
        List<BaristaSummaryDTO> deelnemers
) {
}
