package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputShiftDTO;
import com.example.baristajob.dto.response.ShiftCelDTO;
import com.example.baristajob.dto.response.ShiftPaneelDTO;
import com.example.baristajob.dto.response.ShiftSummaryDTO;
import com.example.baristajob.dto.response.VestigingWeekDTO;
import com.example.baristajob.dto.response.WeekOverzichtDTO;
import com.example.baristajob.dto.response.WeekRijDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Shift;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.ShiftRepository;
import com.example.baristajob.repository.VestigingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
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

    public String getShiftDatum(Long id) {
        return findShift(id).getDatum().toString();
    }

    public List<ShiftSummaryDTO> getAllShiften() {
        return repository.findAll().stream()
                .map(o -> new ShiftSummaryDTO(o.getId(), o.getDatum(), o.getStartUur(), o.getEindUur(), o.getStad().getNaam()))
                .toList();
    }

    public List<Vestiging> getVestigingen() {
        return vestigingRepository.findAll();
    }

    public Long addShift(InputShiftDTO dto) {
        Vestiging vestiging = vestigingRepository.findById(dto.vestigingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        Shift eersteShift = new Shift(
                vestiging,
                dto.datum(),
                dto.startUur(),
                dto.eindUur(),
                dto.rol(),
                dto.maxAantalBaristas()
        );
        Long id = repository.save(eersteShift).getId();

        if (dto.herhaalTotDatum() != null) {
            for (LocalDate datum = dto.datum().plusWeeks(1); !datum.isAfter(dto.herhaalTotDatum()); datum = datum.plusWeeks(1)) {
                repository.save(new Shift(
                        vestiging,
                        datum,
                        dto.startUur(),
                        dto.eindUur(),
                        dto.rol(),
                        dto.maxAantalBaristas()
                ));
            }
        }

        return id;
    }

    public VestigingWeekDTO getVestigingWeekData(Long vestigingId, LocalDate weekStart) {
        Vestiging vestiging = vestigingRepository.findById(vestigingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        List<Shift> shiften = shiftenInWeek(vestigingId, weekStart);
        WeekOverzichtDTO overzicht = buildWeekOverzicht(shiften, weekStart, null);

        List<Barista> baristasVanVestiging = baristaRepository.findByVestiging_IdOrderByAchternaamAscVoornaamAsc(vestigingId);

        Map<Long, ShiftPaneelDTO> panelen = new LinkedHashMap<>();
        for (Shift shift : shiften) {
            List<Barista> toegewezen = shift.getBaristas();
            List<Barista> beschikbaar = baristasVanVestiging.stream()
                    .filter(b -> toegewezen.stream().noneMatch(t -> t.getId().equals(b.getId())))
                    .toList();

            panelen.put(shift.getId(), new ShiftPaneelDTO(
                    shift.getId(),
                    shift.getDatum(),
                    shift.getStartUur(),
                    shift.getEindUur(),
                    shift.getRol(),
                    shift.getMaxAantalBaristas(),
                    vestiging.getNaam(),
                    toegewezen.size() >= shift.getMaxAantalBaristas(),
                    toegewezen,
                    beschikbaar
            ));
        }

        return new VestigingWeekDTO(overzicht, panelen);
    }

    public WeekOverzichtDTO getBaristaWeekOverzicht(Long baristaId, LocalDate weekStart) {
        Barista barista = baristaRepository.findById(baristaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barista niet gevonden"));

        Vestiging vestiging = barista.getVestiging();
        if (vestiging == null) {
            return new WeekOverzichtDTO(weekDagen(weekStart), List.of());
        }

        List<Shift> shiften = shiftenInWeek(vestiging.getId(), weekStart);
        return buildWeekOverzicht(shiften, weekStart, baristaId);
    }

    public void assignBaristaToShift(Long shiftId, Long baristaId) {
        Shift shift = findShift(shiftId);
        Barista barista = findBarista(baristaId);

        boolean alReedsToegewezen = barista.getShifts().stream().anyMatch(s -> s.getId().equals(shiftId));
        if (alReedsToegewezen) {
            return;
        }

        if (barista.getVestiging() == null || !barista.getVestiging().getId().equals(shift.getStad().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista hoort niet bij de vestiging van deze shift");
        }

        if (shift.getBaristas().size() >= shift.getMaxAantalBaristas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift zit vol");
        }

        barista.getShifts().add(shift);
        baristaRepository.save(barista);
    }

    public void unassignBaristaFromShift(Long shiftId, Long baristaId) {
        Barista barista = findBarista(baristaId);
        barista.getShifts().removeIf(s -> s.getId().equals(shiftId));
        baristaRepository.save(barista);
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
        boolean toegewezen = geselecteerdeBaristaId != null && shift.getBaristas().stream()
                .anyMatch(b -> b.getId().equals(geselecteerdeBaristaId));

        return new ShiftCelDTO(
                shift.getId(),
                shift.getStartUur(),
                shift.getEindUur(),
                shift.getRol(),
                shift.getMaxAantalBaristas(),
                shift.getBaristas().stream().map(b -> b.getVoornaam() + " " + b.getAchternaam()).toList(),
                shift.getBaristas().size() >= shift.getMaxAantalBaristas(),
                toegewezen
        );
    }

    private Shift findShift(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift niet gevonden"));
    }

    private Barista findBarista(Long id) {
        return baristaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barista niet gevonden"));
    }
}
