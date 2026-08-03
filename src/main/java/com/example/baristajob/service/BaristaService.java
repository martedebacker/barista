package com.example.baristajob.service;

import com.example.baristajob.dto.request.EditBaristaDTO;
import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.dto.response.BaristaDetailDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.VestigingRepository;
import com.example.baristajob.repository.spec.BaristaSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BaristaService {

    private final BaristaRepository repository;
    private final VestigingRepository vestigingRepository;
    private final PasswordEncoder passwordEncoder;

    public List<BaristaSummaryDTO> getBaristas(String stad, Boolean actief, String sort) {
        Specification<Barista> spec = Specification.allOf(
                BaristaSpecifications.hasStad(stad),
                BaristaSpecifications.isActief(actief)
        );

        List<BaristaSummaryDTO> baristas = repository.findAll(spec).stream()
                .map(this::toSummary)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        baristas.sort(comparatorFor(sort));
        return baristas;
    }

    public List<BaristaSummaryDTO> getBaristasByOpleiding(Long opleidingId) {
        return repository.findByOpleidingen_Id(opleidingId).stream()
                .map(this::toSummary)
                .sorted(comparatorFor("naam"))
                .toList();
    }

    public BaristaDetailDTO getBaristaDetail(Long id) {
        Barista barista = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barista niet gevonden"));
        return toDetail(barista);
    }

    public Long addBarista(InputBaristaDTO dto) {
        Vestiging vestiging = vestigingRepository.findById(dto.vestigingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        if (repository.findByGebruikersnaam(dto.gebruikersnaam()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Gebruikersnaam is al in gebruik");
        }

        Barista barista = new Barista(
                dto.voornaam(),
                dto.achternaam(),
                vestiging,
                dto.geboortedatum(),
                dto.email(),
                dto.studentennummer(),
                dto.actief(),
                dto.gebruikersnaam(),
                passwordEncoder.encode(dto.wachtwoord()),
                dto.rol() != null ? dto.rol() : Rol.BARISTA
        );

        return repository.save(barista).getId();
    }

    public Barista getCurrentBarista(Authentication authentication) {
        return repository.findByGebruikersnaam(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Gebruiker niet gevonden"));
    }

    public BaristaDetailDTO getOwnProfile(Authentication authentication) {
        return toDetail(getCurrentBarista(authentication));
    }

    public EditBaristaDTO toEditDto(Barista barista) {
        return new EditBaristaDTO(
                barista.getVoornaam(),
                barista.getAchternaam(),
                barista.getVestiging() != null ? barista.getVestiging().getId() : null,
                barista.getGeboortedatum(),
                barista.getEmail(),
                barista.getStudentennummer(),
                barista.isActief(),
                null
        );
    }

    public void updateOwnProfile(Authentication authentication, EditBaristaDTO dto) {
        Barista barista = getCurrentBarista(authentication);

        Vestiging vestiging = vestigingRepository.findById(dto.vestigingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        barista.setVoornaam(dto.voornaam());
        barista.setAchternaam(dto.achternaam());
        barista.setVestiging(vestiging);
        barista.setGeboortedatum(dto.geboortedatum());
        barista.setEmail(dto.email());
        barista.setStudentennummer(dto.studentennummer());
        barista.setActief(dto.actief());
        if (dto.wachtwoord() != null && !dto.wachtwoord().isBlank()) {
            barista.setWachtwoord(passwordEncoder.encode(dto.wachtwoord()));
        }

        repository.save(barista);
    }

    public List<String> getSteden() {
        return vestigingRepository.findDistinctSteden();
    }

    public List<Vestiging> getVestigingen() {
        return vestigingRepository.findAll();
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

    private BaristaSummaryDTO toSummary(Barista barista) {
        return new BaristaSummaryDTO(
                barista.getId(),
                barista.getVoornaam(),
                barista.getAchternaam(),
                barista.getVestiging() != null ? barista.getVestiging().getStad() : null,
                barista.getGeboortedatum(),
                barista.isActief(),
                barista.getShifts().size()
        );
    }

    private BaristaDetailDTO toDetail(Barista barista) {
        return new BaristaDetailDTO(
                barista.getId(),
                barista.getVoornaam(),
                barista.getAchternaam(),
                barista.getVestiging() != null ? barista.getVestiging().getStad() : null,
                barista.getGeboortedatum(),
                barista.getEmail(),
                barista.getStudentennummer(),
                barista.isActief(),
                barista.getOpleidingen().stream().map(o -> o.getTitel()).toList(),
                barista.getShifts().size(),
                barista.getGebruikersnaam(),
                barista.getRol().name()
        );
    }
}
