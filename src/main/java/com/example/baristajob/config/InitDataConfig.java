package com.example.baristajob.config;

import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.repository.BaristaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("dev")
public class InitDataConfig implements CommandLineRunner {
    private final BaristaRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedIfNieuw("Keters", "Sandra", "sandra", "sandra123", Rol.BARISTA);
        seedIfNieuw("Blondeel", "Tania", "tania", "tania123", Rol.BARISTA);
        seedIfNieuw("Blondeel", "Jurgen", "jurgen", "jurgen123", Rol.BARISTA);
        seedIfNieuw("Blondeels", "Ann", "admin", "admin123", Rol.ADMIN);
    }

    private void seedIfNieuw(String achternaam, String voornaam, String gebruikersnaam, String wachtwoord, Rol rol) {
        if (repository.findByGebruikersnaam(gebruikersnaam).isPresent()) {
            return;
        }
        repository.save(new Barista(achternaam, voornaam, null, null, null, null, true,
                gebruikersnaam, passwordEncoder.encode(wachtwoord), rol));
    }
}
