package com.example.baristajob.dto.request;

import com.example.baristajob.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record InputBaristaDTO(
        @NotBlank String voornaam,
        @NotBlank String achternaam,
        @NotNull Long vestigingId,
        @NotNull @Past LocalDate geboortedatum,
        @Email String email,
        String studentennummer,
        boolean actief,
        @NotBlank String gebruikersnaam,
        @NotBlank String wachtwoord,
        Rol rol
) {
}