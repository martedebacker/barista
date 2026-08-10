package com.example.baristajob.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public record InputShiftDTO(
        @NotNull Long vestigingId,
        @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate datum,
        @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate herhaalTotDatum,
        @Valid @NotEmpty List<RolRijDTO> rollen
) {
}
