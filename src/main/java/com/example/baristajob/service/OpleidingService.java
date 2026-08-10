package com.example.baristajob.service;

import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.dto.response.OpleidingDetailDTO;
import com.example.baristajob.dto.response.OpleidingOverzichtDTO;
import com.example.baristajob.dto.response.OpleidingSummaryDTO;
import com.example.baristajob.dto.response.VestigingSummaryDTO;
import com.example.baristajob.exceptions.BaristaNotFoundException;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Opleiding;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.OpleidingRepository;
import com.example.baristajob.repository.VestigingRepository;
import com.example.baristajob.repository.spec.OpleidingSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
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

    public List<Barista> getBaristas() {
        return baristaRepository.findAll();
    }

    public Long addOpleiding(InputOpleidingDTO dto) {
        List<Vestiging> vestigingen = vestigingRepository.findAllById(dto.vestigingen());
        if (vestigingen.size() != dto.vestigingen().size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Een of meer vestigingen niet gevonden");
        }

        Barista coordinator = null;
        if (dto.coordinatorId() != null) {
            coordinator = baristaRepository.findById(dto.coordinatorId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Coördinator niet gevonden"));
        }

        Opleiding opleiding = new Opleiding(
                dto.titel(),
                dto.beschrijving(),
                dto.duur().intValue(),
                dto.maxAantalDeelnemers().intValue(),
                vestigingen,
                dto.datums(),
                coordinator
        );

        return repository.save(opleiding).getId();
    }

    public List<OpleidingOverzichtDTO> getOpleidingenOverzicht(Long vestigingId, String titel, Boolean vol,
                                                                 Long huidigeBaristaId, boolean isAdmin) {
        Specification<Opleiding> spec = Specification.allOf(
                OpleidingSpecifications.heeftVestiging(vestigingId),
                OpleidingSpecifications.titelBevat(titel)
        );

        return repository.findAll(spec).stream()
                .map(o -> toOverzicht(o, huidigeBaristaId, isAdmin))
                .filter(dto -> vol == null || dto.vol() == vol)
                .toList();
    }

    public OpleidingDetailDTO getOpleidingDetail(Long id, Long huidigeBaristaId, boolean isAdmin) {
        Opleiding opleiding = findOpleiding(id);
        OpleidingOverzichtDTO overzicht = toOverzicht(opleiding, huidigeBaristaId, isAdmin);

        Boolean alIngeschreven = huidigeBaristaId != null ? isIngeschreven(id, huidigeBaristaId) : null;
        List<BaristaSummaryDTO> deelnemers = overzicht.magDeelnemerslijstZien()
                ? baristaService.getBaristasByOpleiding(id)
                : null;

        return new OpleidingDetailDTO(
                overzicht.id(),
                overzicht.titel(),
                overzicht.beschrijving(),
                overzicht.datums(),
                overzicht.duur(),
                overzicht.maxAantalDeelnemers(),
                overzicht.vestigingen(),
                overzicht.vol(),
                alIngeschreven,
                overzicht.magDeelnemerslijstZien(),
                deelnemers
        );
    }

    public boolean isCoordinator(Long opleidingId, Long baristaId) {
        Opleiding opleiding = findOpleiding(opleidingId);
        return opleiding.getCoordinator() != null && baristaId != null
                && opleiding.getCoordinator().getId().equals(baristaId);
    }

    private OpleidingOverzichtDTO toOverzicht(Opleiding opleiding, Long huidigeBaristaId, boolean isAdmin) {
        int aantalIngeschreven = baristaService.getBaristasByOpleiding(opleiding.getId()).size();
        boolean vol = aantalIngeschreven >= opleiding.getMaxAantalDeelnemers();
        boolean isCoordinator = opleiding.getCoordinator() != null && huidigeBaristaId != null
                && opleiding.getCoordinator().getId().equals(huidigeBaristaId);

        return new OpleidingOverzichtDTO(
                opleiding.getId(),
                opleiding.getTitel(),
                opleiding.getBeschrijving(),
                opleiding.getDatums(),
                opleiding.getDuur(),
                opleiding.getMaxAantalDeelnemers(),
                opleiding.getVestigingen().stream().map(v -> v.getNaam() + " (" + v.getStad() + ")").toList(),
                vol,
                isAdmin || isCoordinator
        );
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
                .orElseThrow(() -> new BaristaNotFoundException(baristaId));

        boolean alIngeschreven = barista.getOpleidingen().stream().anyMatch(o -> o.getId().equals(opleidingId));
        if (alIngeschreven) {
            return;
        }

        if (barista.isAdministratiefGeblokkeerd()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista is administratief geblokkeerd");
        }

        if (opleidingenVoorBarista(baristaId, false).size() >= 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barista heeft al 3 actieve opleidingen");
        }

        if (baristaService.getBaristasByOpleiding(opleidingId).size() >= opleiding.getMaxAantalDeelnemers()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Opleiding zit vol");
        }

        barista.getOpleidingen().add(opleiding);
        baristaRepository.save(barista);
    }

    public List<String> getVoltooideOpleidingen(Long baristaId) {
        return opleidingenVoorBarista(baristaId, true);
    }

    public List<String> getGeplandeOpleidingen(Long baristaId) {
        return opleidingenVoorBarista(baristaId, false);
    }

    private List<String> opleidingenVoorBarista(Long baristaId, boolean voltooid) {
        Barista barista = baristaRepository.findById(baristaId)
                .orElseThrow(() -> new BaristaNotFoundException(baristaId));
        LocalDate vandaag = LocalDate.now();

        return barista.getOpleidingen().stream()
                .filter(o -> {
                    boolean isVoltooid = !o.getDatums().isEmpty()
                            && o.getDatums().stream().allMatch(d -> d.isBefore(vandaag));
                    return voltooid == isVoltooid;
                })
                .map(Opleiding::getTitel)
                .toList();
    }

    private Opleiding findOpleiding(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opleiding niet gevonden"));
    }
}
