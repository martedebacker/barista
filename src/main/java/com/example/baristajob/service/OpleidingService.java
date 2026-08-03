package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.dto.response.OpleidingSummaryDTO;
import com.example.baristajob.dto.response.VestigingSummaryDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Opleiding;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.OpleidingRepository;
import com.example.baristajob.repository.VestigingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OpleidingService {

    private final OpleidingRepository repository;
    private final VestigingRepository vestigingRepository;
    private final BaristaRepository baristaRepository;
    private final BaristaService baristaService;

    public List<OpleidingSummaryDTO> getAllOpleidingen() {
        return repository.findAll().stream()
                .map(o -> new OpleidingSummaryDTO(o.getId(), o.getTitel()))
                .toList();
    }

    public String getOpleidingTitel(Long id) {
            return findOpleiding(id).getTitel();
        }

    public List<BaristaSummaryDTO> getIngeschrevenBaristas(Long id) {
        findOpleiding(id);
        return baristaService.getBaristasByOpleiding(id);
    }

    public List<Vestiging> getVestigingen() {
        return vestigingRepository.findAll();
    }

    public Long addOpleiding(InputOpleidingDTO dto) {
        List<Vestiging> vestigingen = vestigingRepository.findAllById(dto.vestigingen());
        if (vestigingen.size() != dto.vestigingen().size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Een of meer vestigingen niet gevonden");
        }

        Opleiding opleiding = new Opleiding(
                dto.titel(),
                dto.beschrijving(),
                dto.duur().intValue(),
                dto.maxAantalDeelnemers().intValue(),
                vestigingen,
                dto.datums()
        );

        return repository.save(opleiding).getId();
    }

    public boolean isVol(Long id) {
        Opleiding opleiding = findOpleiding(id);
        return baristaService.getBaristasByOpleiding(id).size() >= opleiding.getMaxAantalDeelnemers();
    }

    public boolean isIngeschreven(Long id, Long baristaId) {
        return baristaService.getBaristasByOpleiding(id).stream().anyMatch(b -> b.id().equals(baristaId));
    }

    public void enrollBaristaInOpleiding(Long opleidingId, Long baristaId) {
        Opleiding opleiding = findOpleiding(opleidingId);
        Barista barista = baristaRepository.findById(baristaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barista niet gevonden"));

        boolean alIngeschreven = barista.getOpleidingen().stream().anyMatch(o -> o.getId().equals(opleidingId));
        if (alIngeschreven) {
            return;
        }

        if (baristaService.getBaristasByOpleiding(opleidingId).size() >= opleiding.getMaxAantalDeelnemers()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Opleiding zit vol");
        }

        barista.getOpleidingen().add(opleiding);
        baristaRepository.save(barista);
    }

    private Opleiding findOpleiding(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opleiding niet gevonden"));
    }
}
