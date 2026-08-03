package com.example.baristajob.controller;

import com.example.baristajob.dto.request.InputShiftDTO;
import com.example.baristajob.dto.response.VestigingWeekDTO;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Controller
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;
    private final BaristaService baristaService;

    @GetMapping("/shift")
    public String overzicht(@RequestParam(required = false) String mode,
                             @RequestParam(required = false) Long vestigingId,
                             @RequestParam(required = false) Long baristaId,
                             @RequestParam(required = false) LocalDate week,
                             Model model, Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);
        String effectiefMode = mode != null ? mode : (isAdmin ? "vestiging" : "barista");
        if ("vestiging".equals(effectiefMode) && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Enkel admins kunnen shiften per vestiging beheren");
        }

        LocalDate weekStart = (week != null ? week : LocalDate.now())
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        var alleVestigingen = shiftService.getVestigingen();

        model.addAttribute("mode", effectiefMode);
        model.addAttribute("week", weekStart);
        model.addAttribute("alleVestigingen", alleVestigingen);

        if ("barista".equals(effectiefMode)) {
            Long geselecteerdeBaristaId;
            if (isAdmin) {
                var alleBaristas = baristaService.getBaristas(null, null, "naam");
                model.addAttribute("alleBaristas", alleBaristas);
                geselecteerdeBaristaId = baristaId != null ? baristaId
                        : alleBaristas.isEmpty() ? null : alleBaristas.get(0).id();
            } else {
                geselecteerdeBaristaId = baristaService.getCurrentBarista(authentication).getId();
            }
            model.addAttribute("baristaId", geselecteerdeBaristaId);
            if (geselecteerdeBaristaId != null) {
                model.addAttribute("weekOverzicht", shiftService.getBaristaWeekOverzicht(geselecteerdeBaristaId, weekStart));
            }
        } else {
            Long geselecteerdeVestigingId = vestigingId != null ? vestigingId
                    : alleVestigingen.isEmpty() ? null : alleVestigingen.get(0).getId();
            model.addAttribute("vestigingId", geselecteerdeVestigingId);
            if (geselecteerdeVestigingId != null) {
                VestigingWeekDTO data = shiftService.getVestigingWeekData(geselecteerdeVestigingId, weekStart);
                model.addAttribute("weekOverzicht", data.overzicht());
                model.addAttribute("panelen", data.panelen());
            }
        }

        return "shiftList";
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    @GetMapping("/shift/{id}")
    public String detailShift(@PathVariable Long id, Model model) {
        model.addAttribute("datum", shiftService.getShiftDatum(id));
        return "shiftDetail";
    }

    @GetMapping("/shift/nieuw")
    public String nieuweShiftForm(Model model) {
        if (!model.containsAttribute("shift")) {
            model.addAttribute("shift", new InputShiftDTO(null, null, null, null, null, 0, null));
        }
        model.addAttribute("vestigingen", shiftService.getVestigingen());
        return "shiftAddForm";
    }

    @PostMapping("/shift")
    public String nieuweShiftOpslaan(@Valid @ModelAttribute("shift") InputShiftDTO shift,
                                      BindingResult bindingResult,
                                      Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("vestigingen", shiftService.getVestigingen());
            return "shiftAddForm";
        }
        Long id = shiftService.addShift(shift);
        return "redirect:/shift/" + id;
    }

    @PostMapping("/shift/{id}/baristas")
    public String toewijzen(@PathVariable Long id,
                             @RequestParam Long baristaId,
                             @RequestParam String mode,
                             @RequestParam(required = false) Long vestigingId,
                             @RequestParam LocalDate week,
                             Authentication authentication) {
        Long effectieveBaristaId = isAdmin(authentication) ? baristaId
                : baristaService.getCurrentBarista(authentication).getId();
        shiftService.assignBaristaToShift(id, effectieveBaristaId);
        return redirectNaarOverzicht(mode, vestigingId, effectieveBaristaId, week, id);
    }

    @PostMapping("/shift/{id}/baristas/{baristaId}/verwijderen")
    public String verwijderen(@PathVariable Long id,
                               @PathVariable Long baristaId,
                               @RequestParam String mode,
                               @RequestParam(required = false) Long vestigingId,
                               @RequestParam LocalDate week,
                               Authentication authentication) {
        if (!isAdmin(authentication)) {
            Long eigenId = baristaService.getCurrentBarista(authentication).getId();
            if (!eigenId.equals(baristaId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Je kan enkel je eigen shift-inschrijving verwijderen");
            }
        }
        shiftService.unassignBaristaFromShift(id, baristaId);
        return redirectNaarOverzicht(mode, vestigingId, baristaId, week, id);
    }

    private String redirectNaarOverzicht(String mode, Long vestigingId, Long baristaId, LocalDate week, Long shiftId) {
        if ("barista".equals(mode)) {
            return "redirect:/shift?mode=barista&baristaId=" + baristaId + "&week=" + week;
        }
        return "redirect:/shift?mode=vestiging&vestigingId=" + vestigingId + "&week=" + week + "#shift-" + shiftId;
    }
}
