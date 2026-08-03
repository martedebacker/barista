package com.example.baristajob.controller;

import com.example.baristajob.dto.request.EditBaristaDTO;
import com.example.baristajob.dto.request.InputBaristaDTO;
import com.example.baristajob.service.BaristaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/barista")
public class BaristaController {

    private final BaristaService baristaService;

    @GetMapping
    public String listBarista(@RequestParam(required = false) String stad,
                              @RequestParam(required = false) String actief,
                              @RequestParam(required = false) String sort,
                              Model model) {
        Boolean actiefFilter = (actief == null || actief.isBlank()) ? null : Boolean.valueOf(actief);
        model.addAttribute("baristas", baristaService.getBaristas(stad, actiefFilter, sort));
        model.addAttribute("steden", baristaService.getSteden());
        model.addAttribute("stad", stad);
        model.addAttribute("actief", actiefFilter);
        model.addAttribute("sort", sort);
        return "baristaForm";
    }

    @GetMapping("/me")
    public String eigenProfiel(Model model, Authentication authentication) {
        if (!model.containsAttribute("profiel")) {
            model.addAttribute("profiel", baristaService.toEditDto(baristaService.getCurrentBarista(authentication)));
        }
        model.addAttribute("barista", baristaService.getOwnProfile(authentication));
        model.addAttribute("vestigingen", baristaService.getVestigingen());
        return "profielForm";
    }

    @PostMapping("/me")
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

    @GetMapping("/{id}")
    public String detailBarista(@PathVariable Long id, Model model) {
        model.addAttribute("barista", baristaService.getBaristaDetail(id));
        return "baristaDetail";
    }

    @GetMapping("/nieuw")
    public String nieuweBaristaForm(Model model) {
        if (!model.containsAttribute("barista")) {
            model.addAttribute("barista", new InputBaristaDTO(null, null, null, null, null, null, false, null, null, null));
        }
        model.addAttribute("vestigingen", baristaService.getVestigingen());
        return "baristaAddForm";
    }

    @PostMapping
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
}
