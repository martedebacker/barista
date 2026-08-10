package com.example.baristajob.controller;

import com.example.baristajob.dto.request.InputShiftDTO;
import com.example.baristajob.dto.request.RolRijDTO;
import com.example.baristajob.dto.request.ShiftEditDTO;
import com.example.baristajob.dto.response.BeschikbareShiftenDTO;
import com.example.baristajob.dto.response.ShiftDTO;
import com.example.baristajob.dto.response.VestigingWeekDTO;
import com.example.baristajob.model.Shift;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;
    private final BaristaService baristaService;

    @GetMapping("/shift")
    public String overzicht(@RequestParam(required = false) Long vestigingId,
                             @RequestParam(required = false) LocalDate week,
                             @RequestParam(required = false, defaultValue = "mijn") String tab,
                             Model model, Authentication authentication) {
        LocalDate weekStart = weekStart(week);
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();

        model.addAttribute("week", weekStart);
        model.addAttribute("tab", tab);
        model.addAttribute("weekOverzicht", shiftService.getBaristaWeekOverzicht(eigenId, weekStart));

        if (isAdmin(authentication)) {
            var alleVestigingen = shiftService.getVestigingen();
            model.addAttribute("alleVestigingen", alleVestigingen);

            Long geselecteerdeVestigingId = vestigingId != null ? vestigingId
                    : alleVestigingen.isEmpty() ? null : alleVestigingen.get(0).getId();
            model.addAttribute("vestigingId", geselecteerdeVestigingId);
            if (geselecteerdeVestigingId != null) {
                VestigingWeekDTO data = shiftService.getVestigingWeekData(geselecteerdeVestigingId, weekStart);
                model.addAttribute("beheerWeekOverzicht", data.overzicht());
                model.addAttribute("panelen", data.panelen());
            }
        }

        return "shift";
    }

    @PostMapping("/shift/{id}/inschrijven")
    public String inschrijven(@PathVariable Long id,
                               @RequestParam LocalDate week,
                               Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        shiftService.assignBaristaToShift(id, eigenId);
        return "redirect:/shift?week=" + week;
    }

    @PostMapping("/shift/{id}/uitschrijven")
    public String uitschrijven(@PathVariable Long id,
                                @RequestParam LocalDate week,
                                Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        shiftService.unassignBaristaFromShift(id, eigenId);
        return "redirect:/shift?week=" + week;
    }

    @GetMapping("/admin/shift/nieuw")
    public String nieuweShiftForm(Model model) {
        if (!model.containsAttribute("shift")) {
            List<RolRijDTO> rollen = new ArrayList<>();
            rollen.add(new RolRijDTO(null, null, null, 1));
            model.addAttribute("shift", new InputShiftDTO(null, null, null, rollen));
        }
        model.addAttribute("vestigingen", shiftService.getVestigingen());
        return "shiftAddForm";
    }

    @PostMapping("/admin/shift")
    public String nieuweShiftOpslaan(@Valid @ModelAttribute("shift") InputShiftDTO shift,
                                      BindingResult bindingResult,
                                      Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("vestigingen", shiftService.getVestigingen());
            return "shiftAddForm";
        }
        shiftService.addShift(shift);
        LocalDate weekStart = weekStart(shift.datum());
        return "redirect:/shift?tab=beheer&vestigingId=" + shift.vestigingId() + "&week=" + weekStart;
    }

    @PostMapping("/admin/shift/{id}/bewerken")
    public String bewerken(@PathVariable Long id,
                            @Valid @ModelAttribute ShiftEditDTO shiftEdit,
                            BindingResult bindingResult,
                            @RequestParam(required = false) Long vestigingId,
                            @RequestParam LocalDate week) {
        if (!bindingResult.hasErrors()) {
            shiftService.updateShift(id, shiftEdit);
        }
        return "redirect:/shift?tab=beheer&vestigingId=" + vestigingId + "&week=" + week + "#shift-" + id;
    }

    @PostMapping("/admin/shift/{id}/verwijderen")
    public String verwijderenShift(@PathVariable Long id,
                                    @RequestParam(required = false) Long vestigingId,
                                    @RequestParam LocalDate week) {
        shiftService.deleteShift(id);
        return "redirect:/shift?tab=beheer&vestigingId=" + vestigingId + "&week=" + week;
    }

    @PostMapping("/admin/shift/{id}/baristas")
    public String toewijzen(@PathVariable Long id,
                             @RequestParam Long baristaId,
                             @RequestParam(required = false) Long vestigingId,
                             @RequestParam LocalDate week) {
        shiftService.assignBaristaToShift(id, baristaId);
        return "redirect:/shift?tab=beheer&vestigingId=" + vestigingId + "&week=" + week + "#shift-" + id;
    }

    @PostMapping("/admin/shift/{id}/baristas/{baristaId}/verwijderen")
    public String verwijderen(@PathVariable Long id,
                               @PathVariable Long baristaId,
                               @RequestParam(required = false) Long vestigingId,
                               @RequestParam LocalDate week) {
        shiftService.unassignBaristaFromShift(id, baristaId);
        return "redirect:/shift?tab=beheer&vestigingId=" + vestigingId + "&week=" + week + "#shift-" + id;
    }

    // --- REST API ---

    @GetMapping("/api/admin/shiften")
    @ResponseBody
    public List<ShiftDTO> apiLijst(@RequestParam(required = false) Long vestigingId,
                                    @RequestParam(required = false) Long baristaId,
                                    @RequestParam(required = false) LocalDate van,
                                    @RequestParam(required = false) LocalDate tot) {
        return shiftService.getShiften(vestigingId, baristaId, van, tot);
    }

    @GetMapping("/api/admin/shiften/{id}")
    @ResponseBody
    public ShiftDTO apiDetail(@PathVariable Long id) {
        return shiftService.getShiftDTO(id);
    }

    @GetMapping("/api/admin/shiften/beschikbaar/{baristaId}")
    @ResponseBody
    public BeschikbareShiftenDTO apiAantalBeschikbaar(@PathVariable Long baristaId) {
        int aantal = shiftService.getBeschikbareShiftenVoorBarista(baristaId).size();
        return new BeschikbareShiftenDTO(baristaId, aantal);
    }

    @PostMapping("/api/admin/shiften")
    @ResponseBody
    public ResponseEntity<List<ShiftDTO>> apiAanmaken(@Valid @RequestBody InputShiftDTO dto) {
        List<ShiftDTO> aangemaakt = shiftService.addShift(dto).stream().map(shiftService::toDTO).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(aangemaakt);
    }

    @PutMapping("/api/admin/shiften/{id}")
    @ResponseBody
    public ShiftDTO apiBewerken(@PathVariable Long id, @Valid @RequestBody ShiftEditDTO dto) {
        Shift shift = shiftService.updateShift(id, dto);
        return shiftService.toDTO(shift);
    }

    @DeleteMapping("/api/admin/shiften/{id}")
    @ResponseBody
    public ResponseEntity<Void> apiVerwijderen(@PathVariable Long id) {
        shiftService.deleteShift(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/admin/shiften/{id}/baristas")
    @ResponseBody
    public ShiftDTO apiToewijzen(@PathVariable Long id, @RequestParam Long baristaId) {
        return shiftService.toDTO(shiftService.assignBaristaToShift(id, baristaId));
    }

    @DeleteMapping("/api/admin/shiften/{id}/baristas/{baristaId}")
    @ResponseBody
    public ResponseEntity<Void> apiVerwijderenToewijzing(@PathVariable Long id, @PathVariable Long baristaId) {
        shiftService.unassignBaristaFromShift(id, baristaId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/shiften/mijn")
    @ResponseBody
    public List<ShiftDTO> apiMijnShiften(@RequestParam(required = false) LocalDate van,
                                          @RequestParam(required = false) LocalDate tot,
                                          Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        return shiftService.getShiften(null, eigenId, van, tot);
    }

    @PostMapping("/api/shiften/{id}/inschrijven")
    @ResponseBody
    public ShiftDTO apiInschrijven(@PathVariable Long id, Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        return shiftService.toDTO(shiftService.assignBaristaToShift(id, eigenId));
    }

    @DeleteMapping("/api/shiften/{id}/inschrijven")
    @ResponseBody
    public ResponseEntity<Void> apiUitschrijven(@PathVariable Long id, Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        shiftService.unassignBaristaFromShift(id, eigenId);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    private LocalDate weekStart(LocalDate week) {
        return (week != null ? week : LocalDate.now())
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
