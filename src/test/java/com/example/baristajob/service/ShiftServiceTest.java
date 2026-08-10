package com.example.baristajob.service;

import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.model.Shift;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.ShiftRepository;
import com.example.baristajob.repository.VestigingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    private ShiftRepository repository;

    @Mock
    private VestigingRepository vestigingRepository;

    @Mock
    private BaristaRepository baristaRepository;

    private ShiftService service() {
        return new ShiftService(repository, vestigingRepository, baristaRepository);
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

    private Vestiging vestiging(Long id) {
        Vestiging v = new Vestiging("Centrum", "Gent", 10);
        setId(v, id);
        return v;
    }

    private Barista barista(Long id, Vestiging vestiging, boolean geblokkeerd) {
        Barista b = new Barista("Voornaam", "Achternaam", vestiging, LocalDate.now().minusYears(20),
                "v@example.com", null, true, "gebruiker", "hash", Rol.BARISTA);
        setId(b, id);
        b.setAdministratiefGeblokkeerd(geblokkeerd);
        return b;
    }

    private Shift shift(Long id, Vestiging vestiging, LocalDate datum, LocalTime start, LocalTime eind) {
        Shift s = new Shift(vestiging, datum, start, eind, "Bar");
        setId(s, id);
        return s;
    }

    private void stubGeenBestaandeShiften(Long baristaId) {
        lenient().when(repository.findByBarista_IdAndDatum(eq(baristaId), any())).thenReturn(List.of());
        lenient().when(repository.findByBarista_IdAndDatumBetween(eq(baristaId), any(), any())).thenReturn(List.of());
    }

    @Test
    void administratiefGeblokkeerdeBaristaWordtGeweigerd() {
        Vestiging v = vestiging(1L);
        Barista barista = barista(1L, v, true);
        Shift shift = shift(1L, v, LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(13, 0));

        when(repository.findById(1L)).thenReturn(Optional.of(shift));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));

        assertThatThrownBy(() -> service().assignBaristaToShift(1L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("geblokkeerd");
    }

    @Test
    void overlappendeShiftWordtGeweigerd() {
        Vestiging v = vestiging(1L);
        Barista barista = barista(1L, v, false);
        LocalDate datum = LocalDate.now().plusDays(1);
        Shift nieuweShift = shift(2L, v, datum, LocalTime.of(10, 0), LocalTime.of(14, 0));
        Shift bestaandeShift = shift(1L, v, datum, LocalTime.of(9, 0), LocalTime.of(11, 0));

        when(repository.findById(2L)).thenReturn(Optional.of(nieuweShift));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));
        when(repository.findByBarista_IdAndDatum(1L, datum)).thenReturn(List.of(bestaandeShift));

        assertThatThrownBy(() -> service().assignBaristaToShift(2L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("overlappende");
    }

    @Test
    void zesdeShiftDezeWeekWordtGeweigerd() {
        Vestiging v = vestiging(1L);
        Barista barista = barista(1L, v, false);
        LocalDate maandag = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Shift nieuweShift = shift(10L, v, maandag.plusDays(5), LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Shift> vijfShiften = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            vijfShiften.add(shift((long) (i + 1), v, maandag.plusDays(i), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        }

        when(repository.findById(10L)).thenReturn(Optional.of(nieuweShift));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));
        when(repository.findByBarista_IdAndDatum(eq(1L), any())).thenReturn(List.of());
        when(repository.findByBarista_IdAndDatumBetween(eq(1L), any(), any())).thenReturn(vijfShiften);

        assertThatThrownBy(() -> service().assignBaristaToShift(10L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("5 shiften");
    }

    @Test
    void meerDan30UurDezeWeekWordtGeweigerd() {
        Vestiging v = vestiging(1L);
        Barista barista = barista(1L, v, false);
        LocalDate maandag = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        List<Shift> bestaande = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            bestaande.add(shift((long) (i + 1), v, maandag.plusDays(i), LocalTime.of(8, 0), LocalTime.of(16, 0)));
        }
        Shift nieuweShift = shift(10L, v, maandag.plusDays(4), LocalTime.of(8, 0), LocalTime.of(16, 0));

        when(repository.findById(10L)).thenReturn(Optional.of(nieuweShift));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));
        when(repository.findByBarista_IdAndDatum(eq(1L), any())).thenReturn(List.of());
        when(repository.findByBarista_IdAndDatumBetween(eq(1L), any(), any())).thenReturn(bestaande);

        assertThatThrownBy(() -> service().assignBaristaToShift(10L, 1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("30 uur");
    }

    @Test
    void geldigeToewijzingSlaagt() {
        Vestiging v = vestiging(1L);
        Barista barista = barista(1L, v, false);
        Shift shift = shift(1L, v, LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(13, 0));

        when(repository.findById(1L)).thenReturn(Optional.of(shift));
        when(baristaRepository.findById(1L)).thenReturn(Optional.of(barista));
        stubGeenBestaandeShiften(1L);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service().assignBaristaToShift(1L, 1L);

        assertThat(shift.getBarista()).isEqualTo(barista);
    }
}