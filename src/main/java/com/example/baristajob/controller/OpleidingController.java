package com.example.baristajob.controller;

import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.dto.response.OpleidingDetailDTO;
import com.example.baristajob.dto.response.OpleidingOverzichtDTO;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class OpleidingController {

    private final OpleidingService opleidingService;
    private final BaristaService baristaService;

    @GetMapping("/opleiding")
    public String listOpleiding(@RequestParam(required = false) Long vestigingId,
                                 @RequestParam(required = false) String titel,
                                 @RequestParam(required = false) String status,
                                 Model model, Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);
        Long eigenId = isIngelogd(authentication) ? baristaService.getCurrentBarista(authentication).getId() : null;

        model.addAttribute("opleidingen",
                opleidingService.getOpleidingenOverzicht(vestigingId, titel, parseVolFilter(status), eigenId, isAdmin));
        model.addAttribute("alleVestigingen", opleidingService.getVestigingen());
        model.addAttribute("vestigingId", vestigingId);
        model.addAttribute("titel", titel);
        model.addAttribute("status", status);
        return "opleidingList";
    }

    @GetMapping("/opleiding/{id}")
    public String detailOpleiding(@PathVariable Long id, Model model, Authentication authentication) {
        model.addAttribute("id", id);
        model.addAttribute("titel", opleidingService.getOpleidingTitel(id));

        boolean ingelogd = isIngelogd(authentication);
        boolean magDeelnemerslijstZien = false;
        if (ingelogd) {
            Long eigenId = baristaService.getCurrentBarista(authentication).getId();
            model.addAttribute("alIngeschreven", opleidingService.isIngeschreven(id, eigenId));
            model.addAttribute("vol", opleidingService.isVol(id));

            magDeelnemerslijstZien = isAdmin(authentication) || opleidingService.isCoordinator(id, eigenId);
            if (magDeelnemerslijstZien) {
                model.addAttribute("baristas", opleidingService.getIngeschrevenBaristas(id));
            }
        }
        model.addAttribute("magDeelnemerslijstZien", magDeelnemerslijstZien);
        return "opleidingDetail";
    }

    @PostMapping("/opleiding/{id}/inschrijven")
    public String inschrijven(@PathVariable Long id, Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        opleidingService.enrollBaristaInOpleiding(id, eigenId);
        return "redirect:/opleiding/" + id;
    }

    @GetMapping("/admin/opleiding/nieuw")
    public String nieuweOpleidingForm(Model model){
        if (!model.containsAttribute("opleiding")){
            model.addAttribute("opleiding", new InputOpleidingDTO(null, null, null, null, null, null, null));
        }
        model.addAttribute("alleVestigingen", opleidingService.getVestigingen());
        model.addAttribute("alleBaristas", opleidingService.getBaristas());
        return "opleidingAddForm";
    }

    @PostMapping("/admin/opleiding")
    public String nieuweOpleidingOpslaan(@Valid @ModelAttribute("opleiding") InputOpleidingDTO opleiding,
                                          BindingResult bindingResult,
                                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alleVestigingen", opleidingService.getVestigingen());
            model.addAttribute("alleBaristas", opleidingService.getBaristas());
            return "opleidingAddForm";
        }
        Long id = opleidingService.addOpleiding(opleiding);
        return "redirect:/opleiding/" + id;
    }

    // --- REST API ---

    @GetMapping("/api/opleidingen")
    @ResponseBody
    public List<OpleidingOverzichtDTO> apiLijst(@RequestParam(required = false) Long vestigingId,
                                                 @RequestParam(required = false) String titel,
                                                 @RequestParam(required = false) String status,
                                                 Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);
        Long eigenId = isIngelogd(authentication) ? baristaService.getCurrentBarista(authentication).getId() : null;

        return opleidingService.getOpleidingenOverzicht(vestigingId, titel, parseVolFilter(status), eigenId, isAdmin);
    }

    @GetMapping("/api/opleidingen/{id}")
    @ResponseBody
    public OpleidingDetailDTO apiDetail(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);
        Long eigenId = isIngelogd(authentication) ? baristaService.getCurrentBarista(authentication).getId() : null;
        return opleidingService.getOpleidingDetail(id, eigenId, isAdmin);
    }

    @PostMapping("/api/opleidingen/{id}/inschrijven")
    @ResponseBody
    public ResponseEntity<Void> apiInschrijven(@PathVariable Long id, Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        opleidingService.enrollBaristaInOpleiding(id, eigenId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/admin/opleidingen")
    @ResponseBody
    public ResponseEntity<OpleidingDetailDTO> apiAanmaken(@Valid @RequestBody InputOpleidingDTO dto,
                                                            Authentication authentication) {
        Long id = opleidingService.addOpleiding(dto);
        Long eigenId = isIngelogd(authentication) ? baristaService.getCurrentBarista(authentication).getId() : null;
        return ResponseEntity.created(URI.create("/api/opleidingen/" + id))
                .body(opleidingService.getOpleidingDetail(id, eigenId, true));
    }

    private Boolean parseVolFilter(String status) {
        return switch (status == null ? "" : status) {
            case "beschikbaar" -> false;
            case "volgeboekt" -> true;
            default -> null;
        };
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
