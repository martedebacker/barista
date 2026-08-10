package com.example.baristajob.dto.request;

import com.example.baristajob.model.Rol;
import com.example.baristajob.validation.LeeftijdTussen;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record AdminEditBaristaDTO(
        @NotBlank @Pattern(regexp = "^[A-Z][a-zA-Z'-]+$", message = "Moet met een hoofdletter beginnen en minstens 2 letters bevatten")
        String voornaam,
        @NotBlank @Pattern(regexp = "^[A-Z][a-zA-Z'\\- ]+$", message = "Moet met een hoofdletter beginnen en minstens 2 letters bevatten")
        String achternaam,
        @NotNull Long vestigingId,
        @NotNull @LeeftijdTussen(min = 16, max = 30) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate geboortedatum,
        @Email String email,
        @Pattern(regexp = "^(\\d{8})?$", message = "Moet precies 8 cijfers bevatten")
        String studentennummer,
        boolean actief,
        @NotBlank String gebruikersnaam,
        String wachtwoord,
        Rol rol,
        boolean administratiefGeblokkeerd
) {
}