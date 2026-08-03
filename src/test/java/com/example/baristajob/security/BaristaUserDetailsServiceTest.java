package com.example.baristajob.security;

import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.repository.BaristaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaristaUserDetailsServiceTest {

    @Mock
    private BaristaRepository baristaRepository;

    private BaristaUserDetailsService service;

    @Test
    void baristaKrijgtEnkelRoleBarista() {
        service = new BaristaUserDetailsService(baristaRepository);
        Barista barista = new Barista("Voornaam", "Achternaam", null, LocalDate.of(2000, 1, 1),
                "voornaam@example.com", null, true, "voornaam", "hash", Rol.BARISTA);
        when(baristaRepository.findByGebruikersnaam("voornaam")).thenReturn(Optional.of(barista));

        UserDetails details = service.loadUserByUsername("voornaam");

        List<String> authorities = details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        assertThat(authorities).containsExactlyInAnyOrder("ROLE_BARISTA");
        assertThat(details.isEnabled()).isTrue();
    }

    @Test
    void adminKrijgtBeideRollen() {
        service = new BaristaUserDetailsService(baristaRepository);
        Barista admin = new Barista("Ann", "Blondeels", null, LocalDate.of(1995, 5, 5),
                "ann@example.com", null, true, "admin", "hash", Rol.ADMIN);
        when(baristaRepository.findByGebruikersnaam("admin")).thenReturn(Optional.of(admin));

        UserDetails details = service.loadUserByUsername("admin");

        List<String> authorities = details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        assertThat(authorities).containsExactlyInAnyOrder("ROLE_BARISTA", "ROLE_ADMIN");
    }

    @Test
    void inactieveBaristaIsDisabled() {
        service = new BaristaUserDetailsService(baristaRepository);
        Barista barista = new Barista("Jane", "Doe", null, LocalDate.of(2000, 1, 1),
                "jane@example.com", null, false, "jane", "hash", Rol.BARISTA);
        when(baristaRepository.findByGebruikersnaam("jane")).thenReturn(Optional.of(barista));

        UserDetails details = service.loadUserByUsername("jane");

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void onbekendeGebruikerGooitException() {
        service = new BaristaUserDetailsService(baristaRepository);
        when(baristaRepository.findByGebruikersnaam("onbekend")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("onbekend"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
