package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.ShiftRepository;
import com.example.baristajob.repository.VestigingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.baristajob.exceptions.DuplicateBaristaException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaristaServiceTest {

    @Mock
    private BaristaRepository repository;

    @Mock
    private VestigingRepository vestigingRepository;

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private BaristaService service() {
        return new BaristaService(repository, vestigingRepository, shiftRepository, passwordEncoder);
    }

    private Vestiging vestiging() {
        return new Vestiging("Centrum", "Gent", 10);
    }

    private InputBaristaDTO dto(String email, String studentennummer, boolean actief) {
        return new InputBaristaDTO("Voornaam", "Achternaam", 1L, LocalDate.now().minusYears(20),
                email, studentennummer, actief, "gebruiker", "wachtwoord", Rol.BARISTA);
    }

    private void mockBasisSetup() {
        lenient().when(vestigingRepository.findById(1L)).thenReturn(Optional.of(vestiging()));
        lenient().when(repository.findByGebruikersnaam(any())).thenReturn(Optional.empty());
        lenient().when(repository.findByEmail(any())).thenReturn(Optional.empty());
        lenient().when(repository.findByStudentennummer(any())).thenReturn(Optional.empty());
        lenient().when(repository.countByVestiging_StadAndActiefTrue(any())).thenReturn(0);
        lenient().when(passwordEncoder.encode(any())).thenReturn("hash");
        lenient().when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void nieuweBaristaMetUniekGegevensWordtAangemaakt() {
        mockBasisSetup();
        assertThat(service().addBarista(dto("v@example.com", "12345678", true))).isNull();
        // getId() geeft null terug op een niet-gepersisteerde test-entiteit; het punt is dat er geen exception valt.
    }

    @Test
    void dubbelEmailWordtGeweigerd() {
        mockBasisSetup();
        when(repository.findByEmail("v@example.com"))
                .thenReturn(Optional.of(new Barista("Ann", "Bekend", vestiging(), LocalDate.now().minusYears(20),
                        "v@example.com", null, true, "ann", "hash", Rol.BARISTA)));

        assertThatThrownBy(() -> service().addBarista(dto("v@example.com", null, true)))
                .isInstanceOf(DuplicateBaristaException.class)
                .hasMessageContaining("Email");
    }

    @Test
    void dubbelStudentennummerWordtGeweigerd() {
        mockBasisSetup();
        when(repository.findByStudentennummer("12345678"))
                .thenReturn(Optional.of(new Barista("Ann", "Bekend", vestiging(), LocalDate.now().minusYears(20),
                        "ann@example.com", "12345678", true, "ann", "hash", Rol.BARISTA)));

        assertThatThrownBy(() -> service().addBarista(dto("nieuw@example.com", "12345678", true)))
                .isInstanceOf(DuplicateBaristaException.class)
                .hasMessageContaining("Studentennummer");
    }

    @Test
    void vijftigsteActieveBaristaInStadWordtGeweigerd() {
        mockBasisSetup();
        when(repository.countByVestiging_StadAndActiefTrue("Gent")).thenReturn(50);

        assertThatThrownBy(() -> service().addBarista(dto("nieuw@example.com", null, true)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("50");
    }

    @Test
    void inactieveBaristaSlaatStadLimietCheckOver() {
        mockBasisSetup();

        assertThat(service().addBarista(dto("nieuw@example.com", null, false))).isNull();

        verify(repository, never()).countByVestiging_StadAndActiefTrue(any());
    }
}