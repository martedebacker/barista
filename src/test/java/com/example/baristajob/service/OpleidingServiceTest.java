package com.example.baristajob.service;

import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Opleiding;
import com.example.baristajob.model.Rol;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.OpleidingRepository;
import com.example.baristajob.repository.VestigingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpleidingServiceTest {

    @Mock
    private OpleidingRepository repository;

    @Mock
    private VestigingRepository vestigingRepository;

    @Mock
    private BaristaRepository baristaRepository;

    @Mock
    private BaristaService baristaService;

    private OpleidingService service() {
        return new OpleidingService(repository, vestigingRepository, baristaRepository, baristaService);
    }

    private static void setId(Object entity, Long id) {
        try {
            Field field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private Opleiding opleiding(Long id, int maxDeelnemers) {
        Opleiding o = new Opleiding("Titel", "Beschrijving", 3, maxDeelnemers, List.of(), List.of(LocalDate.now().plusDays(10)), null);
        setId(o, id);
        return o;
    }

    private Barista barista(boolean geblokkeerd) {
        Barista b = new Barista("Voornaam", "Achternaam", null, LocalDate.now().minusYears(20),
                "v@example.com", null, true, "gebruiker", "hash", Rol.BARISTA);
        b.setAdministratiefGeblokkeerd(geblokkeerd);
        return b;
    }

    @Test
    void administratiefGeblokkeerdeBaristaWordtGeweigerd() {
        Opleiding opleiding = opleiding(1L, 10);
        Barista barista = barista(true);

        when(repository.findById(1L)).thenReturn(Optional.of(opleiding));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));

        assertThatThrownBy(() -> service().enrollBaristaInOpleiding(1L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("geblokkeerd");
    }

    @Test
    void vierdeActieveOpleidingWordtGeweigerd() {
        Opleiding nieuweOpleiding = opleiding(4L, 10);
        Barista barista = barista(false);
        for (int i = 0; i < 3; i++) {
            barista.getOpleidingen().add(opleiding((long) (i + 1), 10));
        }

        when(repository.findById(4L)).thenReturn(Optional.of(nieuweOpleiding));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));

        assertThatThrownBy(() -> service().enrollBaristaInOpleiding(4L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("3 actieve opleidingen");
    }

    @Test
    void geldigeInschrijvingSlaagt() {
        Opleiding opleiding = opleiding(1L, 10);
        Barista barista = barista(false);

        when(repository.findById(1L)).thenReturn(Optional.of(opleiding));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));
        lenient().when(baristaService.getBaristasByOpleiding(1L)).thenReturn(List.of());

        service().enrollBaristaInOpleiding(1L, 1L);

        assertThat(barista.getOpleidingen()).contains(opleiding);
    }
}