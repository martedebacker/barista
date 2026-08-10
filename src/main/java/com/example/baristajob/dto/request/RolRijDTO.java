package com.example.baristajob.dto.request;

import com.example.baristajob.validation.GeldigeShiftDuur;
import com.example.baristajob.validation.GeldigeUren;
import com.example.baristajob.validation.Tijdsblok;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalTime;

@GeldigeUren
@GeldigeShiftDuur
public record RolRijDTO(
        @NotBlank String rol,
        @NotNull @DateTimeFormat(pattern = "HH:mm") LocalTime startUur,
        @NotNull @DateTimeFormat(pattern = "HH:mm") LocalTime eindUur,
        @Positive int aantal
) implements Tijdsblok {
}
