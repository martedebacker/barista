package com.example.baristajob.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record EditBaristaDTO(
        @NotBlank String voornaam,
        @NotBlank String achternaam,
        @NotNull Long vestigingId,
        @NotNull @Past LocalDate geboortedatum,
        @Email String email,
        String studentennummer,
        boolean actief,
        String wachtwoord
) {
}
