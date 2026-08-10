package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputShiftDTO;
import com.example.baristajob.dto.request.RolRijDTO;
import com.example.baristajob.dto.request.ShiftEditDTO;
import com.example.baristajob.dto.response.BaristaShiftDTO;
import com.example.baristajob.dto.response.ShiftCelDTO;
import com.example.baristajob.dto.response.ShiftDTO;
import com.example.baristajob.dto.response.ShiftPaneelDTO;
import com.example.baristajob.dto.response.VestigingWeekDTO;
import com.example.baristajob.dto.response.WeekOverzichtDTO;
import com.example.baristajob.dto.response.WeekRijDTO;
import com.example.baristajob.exceptions.BaristaNotFoundException;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Shift;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.ShiftRepository;
import com.example.baristajob.repository.VestigingRepository;
import com.example.baristajob.repository.spec.ShiftSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository repository;
    private final VestigingRepository vestigingRepository;
    private final BaristaRepository baristaRepository;

    public List<Vestiging> getVestigingen() {
        return vestigingRepository.findAll();
    }

    public List<Shift> addShift(InputShiftDTO dto) {
        Vestiging vestiging = vestigingRepository.findById(dto.vestigingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        List<LocalDate> data = new ArrayList<>();
        data.add(dto.datum());
        if (dto.herhaalTotDatum() != null) {
            for (LocalDate datum = dto.datum().plusWeeks(1); !datum.isAfter(dto.herhaalTotDatum()); datum = datum.plusWeeks(1)) {
                data.add(datum);
            }
        }

        List<Shift> aangemaakt = new ArrayList<>();
        for (LocalDate datum : data) {
            for (RolRijDTO rij : dto.rollen()) {
                for (int i = 0; i < rij.aantal(); i++) {
                    aangemaakt.add(repository.save(new Shift(vestiging, datum, rij.startUur(), rij.eindUur(), rij.rol())));
                }
            }
        }
        return aangemaakt;
    }

    public Shift updateShift(Long id, ShiftEditDTO dto) {
        Shift shift = findShift(id);
        shift.setRol(dto.rol());
        shift.setStartUur(dto.startUur());
        shift.setEindUur(dto.eindUur());
        return repository.save(shift);
    }

    public void deleteShift(Long id) {
        repository.deleteById(id);
    }

    public List<ShiftDTO> getShiften(Long vestigingId, Long baristaId, LocalDate van, LocalDate tot) {
        Specification<Shift> spec = Specification.allOf(
                ShiftSpecifications.heeftVestiging(vestigingId),
                ShiftSpecifications.heeftBarista(baristaId),
                ShiftSpecifications.tussenData(van, tot)
        );
        return repository.findAll(spec).stream().map(this::toDTO).toList();
    }

    public ShiftDTO getShiftDTO(Long id) {
        return toDTO(findShift(id));
    }

    public List<ShiftDTO> getBeschikbareShiftenVoorBarista(Long baristaId) {
        Barista barista = findBarista(baristaId);
        if (barista.getVestiging() == null) {
            return List.of();
        }

        Specification<Shift> spec = Specification.allOf(
                ShiftSpecifications.heeftVestiging(barista.getVestiging().getId()),
                ShiftSpecifications.onbezet(),
                ShiftSpecifications.tussenData(LocalDate.now(), null)
        );
        return repository.findAll(spec).stream().map(this::toDTO).toList();
    }

    public ShiftDTO toDTO(Shift shift) {
        Barista barista = shift.getBarista();
        return new ShiftDTO(
                shift.getId(),
                shift.getDatum(),
                shift.getStartUur(),
                shift.getEindUur(),
                shift.getRol(),
                shift.getStad().getId(),
                shift.getStad().getNaam(),
                barista != null ? barista.getId() : null,
                barista != null ? barista.getVoornaam() + " " + barista.getAchternaam() : null
        );
    }

    public VestigingWeekDTO getVestigingWeekData(Long vestigingId, LocalDate weekStart) {
        Vestiging vestiging = vestigingRepository.findById(vestigingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        List<Shift> shiften = shiftenInWeek(vestigingId, weekStart);
        WeekOverzichtDTO overzicht = buildWeekOverzicht(shiften, weekStart, null);

        List<Barista> baristasVanVestiging = baristaRepository.findByVestiging_IdOrderByAchternaamAscVoornaamAsc(vestigingId);

        Map<Long, ShiftPaneelDTO> panelen = new LinkedHashMap<>();
        for (Shift shift : shiften) {
            panelen.put(shift.getId(), new ShiftPaneelDTO(
                    shift.getId(),
                    shift.getDatum(),
                    shift.getStartUur(),
                    shift.getEindUur(),
                    shift.getRol(),
                    vestiging.getNaam(),
                    shift.getBarista(),
                    baristasVanVestiging
            ));
        }

        return new VestigingWeekDTO(overzicht, panelen);
    }

    public WeekOverzichtDTO getBaristaWeekOverzicht(Long baristaId, LocalDate weekStart) {
        Barista barista = baristaRepository.findById(baristaId)
                .orElseThrow(() -> new BaristaNotFoundException(baristaId));

        Vestiging vestiging = barista.getVestiging();
        if (vestiging == null) {
            return new WeekOverzichtDTO(weekDagen(weekStart), List.of());
        }

        List<Shift> shiften = shiftenInWeek(vestiging.getId(), weekStart);
        return buildWeekOverzicht(shiften, weekStart, baristaId);
    }

    public List<BaristaShiftDTO> getToekomstigeShiftenVoorBarista(Long baristaId) {
        return getShiftenVoorBarista(baristaId, true);
    }

    public List<BaristaShiftDTO> getAfgelopenShiftenVoorBarista(Long baristaId) {
        return getShiftenVoorBarista(baristaId, false);
    }

    private List<BaristaShiftDTO> getShiftenVoorBarista(Long baristaId, boolean toekomstig) {
        LocalDate vandaag = LocalDate.now();

        Comparator<Shift> volgorde = Comparator.comparing(Shift::getDatum).thenComparing(Shift::getStartUur);
        if (!toekomstig) {
            volgorde = volgorde.reversed();
        }

        return repository.findByBarista_IdOrderByDatumAscStartUurAsc(baristaId).stream()
                .filter(s -> toekomstig ? !s.getDatum().isBefore(vandaag) : s.getDatum().isBefore(vandaag))
                .sorted(volgorde)
                .map(s -> new BaristaShiftDTO(s.getId(), s.getDatum(), s.getStartUur(), s.getEindUur(), s.getRol(),
                        s.getStad().getNaam()))
                .toList();
    }

    public Shift assignBaristaToShift(Long shiftId, Long baristaId) {
        Shift shift = findShift(shiftId);
        Barista barista = findBarista(baristaId);

        if (shift.getBarista() != null && shift.getBarista().getId().equals(baristaId)) {
            return shift;
        }

        if (barista.isAdministratiefGeblokkeerd()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista is administratief geblokkeerd");
        }

        if (shift.getBarista() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift is al bezet");
        }

        if (barista.getVestiging() == null || !barista.getVestiging().getId().equals(shift.getStad().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista hoort niet bij de vestiging van deze shift");
        }

        boolean overlapt = repository.findByBarista_IdAndDatum(baristaId, shift.getDatum()).stream()
                .anyMatch(s -> s.getStartUur().isBefore(shift.getEindUur()) && shift.getStartUur().isBefore(s.getEindUur()));
        if (overlapt) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista heeft al een overlappende shift op dat tijdstip");
        }

        LocalDate weekStart = shift.getDatum().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<Shift> shiftenDezeWeek = repository.findByBarista_IdAndDatumBetween(baristaId, weekStart, weekStart.plusDays(6));

        if (shiftenDezeWeek.size() >= 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista heeft al 5 shiften deze week");
        }

        long huidigeMinuten = shiftenDezeWeek.stream()
                .mapToLong(s -> Duration.between(s.getStartUur(), s.getEindUur()).toMinutes())
                .sum();
        long nieuweMinuten = Duration.between(shift.getStartUur(), shift.getEindUur()).toMinutes();
        if (huidigeMinuten + nieuweMinuten > 30 * 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista zou meer dan 30 uur deze week werken");
        }

        shift.setBarista(barista);
        return repository.save(shift);
    }

    public Shift unassignBaristaFromShift(Long shiftId, Long baristaId) {
        Shift shift = findShift(shiftId);
        if (shift.getBarista() != null && shift.getBarista().getId().equals(baristaId)) {
            shift.setBarista(null);
            return repository.save(shift);
        }
        return shift;
    }

    private List<Shift> shiftenInWeek(Long vestigingId, LocalDate weekStart) {
        return repository.findByStad_IdAndDatumBetweenOrderByDatumAscStartUurAsc(vestigingId, weekStart, weekStart.plusDays(6));
    }

    private List<LocalDate> weekDagen(LocalDate weekStart) {
        List<LocalDate> dagen = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            dagen.add(weekStart.plusDays(i));
        }
        return dagen;
    }

    private record Tijdsblok(LocalTime start, LocalTime eind) {
    }

    private WeekOverzichtDTO buildWeekOverzicht(List<Shift> shiften, LocalDate weekStart, Long geselecteerdeBaristaId) {
        List<LocalDate> dagen = weekDagen(weekStart);

        Map<Tijdsblok, List<Shift>> perBlok = new TreeMap<>(
                Comparator.comparing(Tijdsblok::start).thenComparing(Tijdsblok::eind));
        for (Shift shift : shiften) {
            perBlok.computeIfAbsent(new Tijdsblok(shift.getStartUur(), shift.getEindUur()), b -> new ArrayList<>())
                    .add(shift);
        }

        List<WeekRijDTO> rijen = new ArrayList<>();
        for (Map.Entry<Tijdsblok, List<Shift>> entry : perBlok.entrySet()) {
            String label = entry.getKey().start() + " - " + entry.getKey().eind();

            Map<LocalDate, List<ShiftCelDTO>> cellen = new LinkedHashMap<>();
            for (LocalDate dag : dagen) {
                cellen.put(dag, new ArrayList<>());
            }
            for (Shift shift : entry.getValue()) {
                cellen.get(shift.getDatum()).add(toCelDTO(shift, geselecteerdeBaristaId));
            }
            rijen.add(new WeekRijDTO(label, cellen));
        }

        return new WeekOverzichtDTO(dagen, rijen);
    }

    private ShiftCelDTO toCelDTO(Shift shift, Long geselecteerdeBaristaId) {
        boolean toegewezen = geselecteerdeBaristaId != null && shift.getBarista() != null
                && shift.getBarista().getId().equals(geselecteerdeBaristaId);

        return new ShiftCelDTO(
                shift.getId(),
                shift.getStartUur(),
                shift.getEindUur(),
                shift.getRol(),
                shift.getBarista() != null,
                toegewezen
        );
    }

    private Shift findShift(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift niet gevonden"));
    }

    private Barista findBarista(Long id) {
        return baristaRepository.findById(id)
                .orElseThrow(() -> new BaristaNotFoundException(id));
    }
}
