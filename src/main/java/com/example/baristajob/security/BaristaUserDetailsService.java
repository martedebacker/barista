package com.example.baristajob.security;

import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.repository.BaristaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BaristaUserDetailsService implements UserDetailsService {

    private final BaristaRepository baristaRepository;

    @Override
    public UserDetails loadUserByUsername(String gebruikersnaam) throws UsernameNotFoundException {
        Barista barista = baristaRepository.findByGebruikersnaam(gebruikersnaam)
                .orElseThrow(() -> new UsernameNotFoundException("Onbekende gebruiker: " + gebruikersnaam));

        User.UserBuilder builder = User.builder()
                .username(barista.getGebruikersnaam())
                .password(barista.getWachtwoord())
                .disabled(!barista.isActief())
                .roles("BARISTA");

        if (barista.getRol() == Rol.ADMIN) {
            builder.authorities("ROLE_BARISTA", "ROLE_ADMIN");
        }

        return builder.build();
    }
}
