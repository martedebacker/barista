package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.dto.request.InputVestigingDTO;
import com.example.baristajob.dto.response.BaristaDetailDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.dto.response.VestigingSummaryDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Opleiding;
import com.example.baristajob.model.Vestiging;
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

    public String getVestiginNaam(Long id) {
        return findVestiging(id).getNaam();
    }

    public List<VestigingSummaryDTO> getAllVestigingen() {
        return repository.findAll().stream()
                .map(o -> new VestigingSummaryDTO(o.getId(), o.getNaam()))
                .toList();
    }

    public Long addVestiging(InputVestigingDTO dto) {
        Vestiging vestiging = new Vestiging(
                dto.naam(),
                dto.stad(),
                dto.aantalZitplaatsen(),
                dto.aantalActieveBaristas()

        );

        return repository.save(vestiging).getId();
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
