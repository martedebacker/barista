package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.dto.request.InputVestigingDTO;
import com.example.baristajob.dto.response.BaristaDetailDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.dto.response.VestigingOverzichtDTO;
import com.example.baristajob.dto.response.VestigingSummaryDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Opleiding;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.VestigingRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VestigingService {

    private final VestigingRepository repository;
    private final BaristaRepository baristaRepository;

    public String getVestiginNaam(Long id) {
        return findVestiging(id).getNaam();
    }

    public List<VestigingSummaryDTO> getAllVestigingen() {
        return repository.findAll().stream()
                .map(o -> new VestigingSummaryDTO(o.getId(), o.getNaam()))
                .toList();
    }

    public List<VestigingOverzichtDTO> getVestigingenOverzicht() {
        return repository.findAll().stream()
                .map(this::toOverzicht)
                .toList();
    }

    public VestigingOverzichtDTO getVestigingOverzicht(Long id) {
        return toOverzicht(findVestiging(id));
    }

    private VestigingOverzichtDTO toOverzicht(Vestiging v) {
        return new VestigingOverzichtDTO(v.getId(), v.getNaam(), v.getStad(),
                v.getAantalZitplaatsen(), baristaRepository.countByVestiging_IdAndActiefTrue(v.getId()));
    }

    public Long addVestiging(InputVestigingDTO dto) {
        if (repository.existsByNaamIgnoreCaseAndStadIgnoreCase(dto.naam(), dto.stad())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Er bestaat al een vestiging met deze naam en stad");
        }

        Vestiging vestiging = new Vestiging(
                dto.naam(),
                dto.stad(),
                dto.aantalZitplaatsen()
        );

        return repository.save(vestiging).getId();
    }

    public void deleteVestiging(Long id) {
        repository.delete(findVestiging(id));
    }

    private Comparator<BaristaSummaryDTO> comparatorFor(String sort) {
        if (sort == null) {
            sort = "naam";
        }
        return switch (sort) {
            case "geboortedatum" -> Comparator.comparing(
                    BaristaSummaryDTO::geboortedatum, Comparator.nullsLast(Comparator.naturalOrder()));
            case "shifts" -> Comparator.comparingInt(BaristaSummaryDTO::aantalShifts).reversed();
            default -> Comparator
                    .comparing(BaristaSummaryDTO::achternaam, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(BaristaSummaryDTO::voornaam, String.CASE_INSENSITIVE_ORDER);
        };

    }

    private Vestiging findVestiging(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));
    }
}
