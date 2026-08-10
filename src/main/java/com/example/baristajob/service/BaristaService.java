package com.example.baristajob.service;

import com.example.baristajob.dto.request.AdminEditBaristaDTO;
import com.example.baristajob.dto.request.EditBaristaDTO;
import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.dto.response.BaristaDetailDTO;
import com.example.baristajob.dto.response.BaristaOverzichtDetailDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.exceptions.BaristaNotFoundException;
import com.example.baristajob.exceptions.DuplicateBaristaException;
import com.example.baristajob.model.Barista;
import com.example.baristajob.model.Rol;
import com.example.baristajob.model.Vestiging;
import com.example.baristajob.repository.BaristaRepository;
import com.example.baristajob.repository.ShiftRepository;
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
    private final ShiftRepository shiftRepository;
    private final PasswordEncoder passwordEncoder;

    public List<BaristaSummaryDTO> getBaristas(String stad, Boolean actief, Long opleidingId, String sort) {
        Specification<Barista> spec = Specification.allOf(
                BaristaSpecifications.hasStad(stad),
                BaristaSpecifications.isActief(actief),
                BaristaSpecifications.heeftOpleiding(opleidingId)
        );

        List<BaristaSummaryDTO> baristas = repository.findAll(spec).stream()
                .map(this::toSummary)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        baristas.sort(comparatorFor(sort));
        return baristas;
    }

    public BaristaOverzichtDetailDTO getBaristaOverzichtDetail(Long id) {
        Barista barista = getBarista(id);

        return new BaristaOverzichtDetailDTO(
                barista.getId(),
                barista.getVoornaam(),
                barista.getAchternaam(),
                barista.getVestiging() != null ? barista.getVestiging().getNaam() : null,
                barista.getVestiging() != null ? barista.getVestiging().getStad() : null,
                barista.getGeboortedatum(),
                barista.getEmail(),
                barista.getStudentennummer(),
                barista.isActief(),
                shiftRepository.countByBarista_Id(id),
                barista.getOpleidingen().stream().map(o -> o.getTitel()).toList(),
                barista.isAdministratiefGeblokkeerd(),
                barista.getCreatedDateTime()
        );
    }

    public List<BaristaSummaryDTO> getBaristasByOpleiding(Long opleidingId) {
        return repository.findByOpleidingen_Id(opleidingId).stream()
                .map(this::toSummary)
                .sorted(comparatorFor("naam"))
                .toList();
    }

    public Barista getBarista(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BaristaNotFoundException(id));
    }

    public AdminEditBaristaDTO toAdminEditDto(Barista barista) {
        return new AdminEditBaristaDTO(
                barista.getVoornaam(),
                barista.getAchternaam(),
                barista.getVestiging() != null ? barista.getVestiging().getId() : null,
                barista.getGeboortedatum(),
                barista.getEmail(),
                barista.getStudentennummer(),
                barista.isActief(),
                barista.getGebruikersnaam(),
                null,
                barista.getRol(),
                barista.isAdministratiefGeblokkeerd()
        );
    }

    public void updateBarista(Long id, AdminEditBaristaDTO dto) {
        Barista barista = getBarista(id);

        Vestiging vestiging = vestigingRepository.findById(dto.vestigingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        repository.findByGebruikersnaam(dto.gebruikersnaam())
                .filter(andere -> !andere.getId().equals(id))
                .ifPresent(andere -> {
                    throw new DuplicateBaristaException("Gebruikersnaam is al in gebruik");
                });
        checkUniciteit(dto.email(), dto.studentennummer(), id);
        checkMaxActieveBaristasPerStad(vestiging, dto.actief(), id);

        barista.setVoornaam(dto.voornaam());
        barista.setAchternaam(dto.achternaam());
        barista.setVestiging(vestiging);
        barista.setGeboortedatum(dto.geboortedatum());
        barista.setEmail(dto.email());
        barista.setStudentennummer(dto.studentennummer());
        barista.setActief(dto.actief());
        barista.setGebruikersnaam(dto.gebruikersnaam());
        barista.setRol(dto.rol() != null ? dto.rol() : barista.getRol());
        barista.setAdministratiefGeblokkeerd(dto.administratiefGeblokkeerd());
        if (dto.wachtwoord() != null && !dto.wachtwoord().isBlank()) {
            barista.setWachtwoord(passwordEncoder.encode(dto.wachtwoord()));
        }

        repository.save(barista);
    }

    public Long addBarista(InputBaristaDTO dto) {
        Vestiging vestiging = vestigingRepository.findById(dto.vestigingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vestiging niet gevonden"));

        if (repository.findByGebruikersnaam(dto.gebruikersnaam()).isPresent()) {
            throw new DuplicateBaristaException("Gebruikersnaam is al in gebruik");
        }
        checkUniciteit(dto.email(), dto.studentennummer(), null);
        checkMaxActieveBaristasPerStad(vestiging, dto.actief(), null);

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

        checkUniciteit(dto.email(), dto.studentennummer(), barista.getId());
        checkMaxActieveBaristasPerStad(vestiging, dto.actief(), barista.getId());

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

    private void checkUniciteit(String email, String studentennummer, Long excludeId) {
        if (email != null && !email.isBlank()) {
            repository.findByEmail(email)
                    .filter(andere -> excludeId == null || !andere.getId().equals(excludeId))
                    .ifPresent(andere -> {
                        throw new DuplicateBaristaException("Email is al in gebruik");
                    });
        }
        if (studentennummer != null && !studentennummer.isBlank()) {
            repository.findByStudentennummer(studentennummer)
                    .filter(andere -> excludeId == null || !andere.getId().equals(excludeId))
                    .ifPresent(andere -> {
                        throw new DuplicateBaristaException("Studentennummer is al in gebruik");
                    });
        }
    }

    private void checkMaxActieveBaristasPerStad(Vestiging vestiging, boolean actief, Long excludeId) {
        if (!actief || vestiging == null) {
            return;
        }

        int huidigeActieven = repository.countByVestiging_StadAndActiefTrue(vestiging.getStad());

        boolean excludeWasAlActiefInDezeStad = false;
        if (excludeId != null) {
            Barista bestaande = repository.findById(excludeId).orElse(null);
            excludeWasAlActiefInDezeStad = bestaande != null && bestaande.isActief()
                    && bestaande.getVestiging() != null
                    && bestaande.getVestiging().getStad().equals(vestiging.getStad());
        }

        int effectief = excludeWasAlActiefInDezeStad ? huidigeActieven - 1 : huidigeActieven;
        if (effectief >= 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max 50 actieve baristas per stad bereikt");
        }
    }

    private BaristaSummaryDTO toSummary(Barista barista) {
        return new BaristaSummaryDTO(
                barista.getId(),
                barista.getVoornaam(),
                barista.getAchternaam(),
                barista.getVestiging() != null ? barista.getVestiging().getStad() : null,
                barista.getGeboortedatum(),
                barista.isActief(),
                shiftRepository.countByBarista_Id(barista.getId())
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
                shiftRepository.countByBarista_Id(barista.getId()),
                barista.getGebruikersnaam(),
                barista.getRol().name(),
                barista.isAdministratiefGeblokkeerd()
        );
    }
}
