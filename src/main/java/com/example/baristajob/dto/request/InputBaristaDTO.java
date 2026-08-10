package com.example.baristajob.dto.request;

import com.example.baristajob.model.Rol;
import com.example.baristajob.validation.LeeftijdTussen;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record InputBaristaDTO(
        @NotBlank(message = "{veld.verplicht}")
        @Pattern(regexp = "^[A-Z][a-zA-Z'-]+$", message = "{barista.naam.patroon}")
        String voornaam,
        @NotBlank(message = "{veld.verplicht}")
        @Pattern(regexp = "^[A-Z][a-zA-Z'\\- ]+$", message = "{barista.naam.patroon}")
        String achternaam,
        @NotNull(message = "{veld.verplicht}") Long vestigingId,
        @NotNull(message = "{veld.verplicht}") @LeeftijdTussen(min = 16, max = 30) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate geboortedatum,
        @Email(message = "{barista.email.ongeldig}") String email,
        @Pattern(regexp = "^(\\d{8})?$", message = "{barista.studentennummer.patroon}")
        String studentennummer,
        boolean actief,
        @NotBlank(message = "{veld.verplicht}") String gebruikersnaam,
        @NotBlank(message = "{veld.verplicht}") String wachtwoord,
        Rol rol
) {
}
