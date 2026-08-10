package com.example.baristajob.controller;

import com.example.baristajob.dto.request
        .AdminEditBaristaDTO;
import com.example.baristajob.dto.request.EditBaristaDTO;
import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.dto.response.BaristaApiDetailDTO;
import com.example.baristajob.dto.response.BaristaOverzichtDetailDTO;
import com.example.baristajob.dto.response.BaristaShiftDTO;
import com.example.baristajob.dto.response.BaristaSummaryDTO;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
import com.example.baristajob.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BaristaController {

    private final BaristaService baristaService;
    private final ShiftService shiftService;
    private final OpleidingService opleidingService;

    @GetMapping("/barista/me")
    public String eigenProfiel(Model model, Authentication authentication) {
        if (!model.containsAttribute("profiel")) {
            model.addAttribute("profiel", baristaService.toEditDto(baristaService.getCurrentBarista(authentication)));
        }
        model.addAttribute("barista", baristaService.getOwnProfile(authentication));
        model.addAttribute("vestigingen", baristaService.getVestigingen());
        return "profielForm";
    }

    @PostMapping("/barista/me")
    public String eigenProfielOpslaan(@Valid @ModelAttribute("profiel") EditBaristaDTO profiel,
                                       BindingResult bindingResult,
                                       Model model, Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("barista", baristaService.getOwnProfile(authentication));
            model.addAttribute("vestigingen", baristaService.getVestigingen());
            return "profielForm";
        }
        baristaService.updateOwnProfile(authentication, profiel);
        return "redirect:/barista/me";
    }

    @GetMapping("/admin/barista")
    public String listBarista(@RequestParam(required = false) String stad,
                              @RequestParam(required = false) String actief,
                              @RequestParam(required = false) String sort,
                              Model model) {
        Boolean actiefFilter = (actief == null || actief.isBlank()) ? null : Boolean.valueOf(actief);
        model.addAttribute("baristas", baristaService.getBaristas(stad, actiefFilter, null, sort));
        model.addAttribute("steden", baristaService.getSteden());
        model.addAttribute("stad", stad);
        model.addAttribute("actief", actiefFilter);
        model.addAttribute("sort", sort);
        return "baristaForm";
    }

    @GetMapping("/barista/{id:[0-9]+}")
    public String publiekProfiel(@PathVariable Long id, Model model, Authentication authentication) {
        model.addAttribute("barista", baristaService.getBaristaOverzichtDetail(id));

        boolean ingelogd = isIngelogd(authentication);
        boolean isAdmin = isAdmin(authentication);
        boolean isZelf = ingelogd && baristaService.getCurrentBarista(authentication).getId().equals(id);

        if (isAdmin || isZelf) {
            model.addAttribute("shiftenToekomstig", shiftService.getToekomstigeShiftenVoorBarista(id));
            model.addAttribute("shiftenAfgelopen", shiftService.getAfgelopenShiftenVoorBarista(id));
            model.addAttribute("opleidingenVoltooid", opleidingService.getVoltooideOpleidingen(id));
            model.addAttribute("opleidingenGepland", opleidingService.getGeplandeOpleidingen(id));
        }
        model.addAttribute("magShiftenBeheren", isZelf);
        model.addAttribute("magBewerken", isAdmin);

        return "baristaOverzichtDetail";
    }

    @GetMapping("/admin/barista/nieuw")
    public String nieuweBaristaForm(Model model) {
        if (!model.containsAttribute("barista")) {
            model.addAttribute("barista", new InputBaristaDTO(null, null, null, null, null, null, false, null, null, null));
        }
        model.addAttribute("vestigingen", baristaService.getVestigingen());
        return "baristaAddForm";
    }

    @PostMapping("/admin/barista")
    public String nieuweBaristaOpslaan(@Valid @ModelAttribute("barista") InputBaristaDTO barista,
                                        BindingResult bindingResult,
                                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("vestigingen", baristaService.getVestigingen());
            return "baristaAddForm";
        }
        Long id = baristaService.addBarista(barista);
        return "redirect:/barista/" + id;
    }

    @GetMapping("/admin/barista/{id}/bewerken")
    public String bewerkenForm(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("barista")) {
            model.addAttribute("barista", baristaService.toAdminEditDto(baristaService.getBarista(id)));
        }
        model.addAttribute("baristaId", id);
        model.addAttribute("vestigingen", baristaService.getVestigingen());
        return "baristaBewerkenForm";
    }

    @PostMapping("/admin/barista/{id}/bewerken")
    public String bewerkenOpslaan(@PathVariable Long id,
                                   @Valid @ModelAttribute("barista") AdminEditBaristaDTO barista,
                                   BindingResult bindingResult,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("baristaId", id);
            model.addAttribute("vestigingen", baristaService.getVestigingen());
            return "baristaBewerkenForm";
        }
        baristaService.updateBarista(id, barista);
        return "redirect:/barista/" + id;
    }

    // --- REST API ---

    @GetMapping("/api/admin/baristas")
    @ResponseBody
    public List<BaristaSummaryDTO> apiLijst(@RequestParam(required = false) String stad,
                                             @RequestParam(required = false) Boolean actief,
                                             @RequestParam(required = false) Long opleidingId,
                                             @RequestParam(required = false) String sort) {
        return baristaService.getBaristas(stad, actief, opleidingId, sort);
    }

    @GetMapping("/api/baristas/{id:[0-9]+}")
    @ResponseBody
    public BaristaApiDetailDTO apiDetail(@PathVariable Long id, Authentication authentication) {
        boolean ingelogd = isIngelogd(authentication);
        boolean isZelf = ingelogd && baristaService.getCurrentBarista(authentication).getId().equals(id);
        return samenstellen(id, ingelogd, isAdmin(authentication) || isZelf);
    }

    @GetMapping("/api/baristas/me")
    @ResponseBody
    public BaristaApiDetailDTO apiEigenProfiel(Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        return samenstellen(eigenId, true, true);
    }

    @PutMapping("/api/baristas/me")
    @ResponseBody
    public BaristaApiDetailDTO apiEigenProfielBewerken(@Valid @RequestBody EditBaristaDTO dto, Authentication authentication) {
        baristaService.updateOwnProfile(authentication, dto);
        return samenstellen(baristaService.getCurrentBarista(authentication).getId(), true, true);
    }

    @PostMapping("/api/admin/baristas")
    @ResponseBody
    public ResponseEntity<BaristaApiDetailDTO> apiAanmaken(@Valid @RequestBody InputBaristaDTO dto) {
        Long id = baristaService.addBarista(dto);
        return ResponseEntity.created(URI.create("/api/baristas/" + id)).body(samenstellen(id, true, true));
    }

    @PutMapping("/api/admin/baristas/{id}")
    @ResponseBody
    public BaristaApiDetailDTO apiBewerken(@PathVariable Long id, @Valid @RequestBody AdminEditBaristaDTO dto) {
        baristaService.updateBarista(id, dto);
        return samenstellen(id, true, true);
    }

    private BaristaApiDetailDTO samenstellen(Long id, boolean ingelogd, boolean uitgebreid) {
        BaristaOverzichtDetailDTO basis = baristaService.getBaristaOverzichtDetail(id);

        String achternaam = null;
        String vestigingNaam = null;
        LocalDate geboortedatum = null;
        Boolean actief = null;
        Integer aantalShifts = null;
        List<String> opleidingen = null;
        if (ingelogd) {
            achternaam = basis.achternaam();
            vestigingNaam = basis.vestigingNaam();
            geboortedatum = basis.geboortedatum();
            actief = basis.actief();
            aantalShifts = basis.aantalShifts();
            opleidingen = basis.opleidingen();
        }

        String email = null;
        String studentennummer = null;
        Boolean administratiefGeblokkeerd = null;
        List<BaristaShiftDTO> shiftenToekomstig = null;
        List<BaristaShiftDTO> shiftenAfgelopen = null;
        List<String> opleidingenVoltooid = null;
        List<String> opleidingenGepland = null;
        LocalDateTime createdDateTime = null;
        if (uitgebreid) {
            email = basis.email();
            studentennummer = basis.studentennummer();
            administratiefGeblokkeerd = basis.administratiefGeblokkeerd();
            shiftenToekomstig = shiftService.getToekomstigeShiftenVoorBarista(id);
            shiftenAfgelopen = shiftService.getAfgelopenShiftenVoorBarista(id);
            opleidingenVoltooid = opleidingService.getVoltooideOpleidingen(id);
            opleidingenGepland = opleidingService.getGeplandeOpleidingen(id);
            createdDateTime = basis.createdDateTime();
        }

        return new BaristaApiDetailDTO(
                basis.id(), basis.voornaam(), basis.stad(),
                achternaam, vestigingNaam, geboortedatum, actief, aantalShifts, opleidingen,
                email, studentennummer, administratiefGeblokkeerd,
                shiftenToekomstig, shiftenAfgelopen, opleidingenVoltooid, opleidingenGepland,
                createdDateTime
        );
    }

    private boolean isIngelogd(Authentication authentication) {
        return authentication != null && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean isAdmin(Authentication authentication) {
        return isIngelogd(authentication) && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}
