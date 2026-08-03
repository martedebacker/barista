package com.example.baristajob.controller;

import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class OpleidingController {

    private final OpleidingService opleidingService;
    private final BaristaService baristaService;

    @GetMapping("/opleiding")
    public String listOpleiding(Model model) {
        model.addAttribute("opleidingen", opleidingService.getAllOpleidingen());
        return "opleidingList";
    }

    @GetMapping("/opleiding/{id}")
    public String detailOpleiding(@PathVariable Long id, Model model, Authentication authentication) {
        model.addAttribute("id", id);
        model.addAttribute("titel", opleidingService.getOpleidingTitel(id));

        boolean ingelogd = authentication != null && !(authentication instanceof AnonymousAuthenticationToken);
        if (ingelogd) {
            model.addAttribute("baristas", opleidingService.getIngeschrevenBaristas(id));
            Long eigenId = baristaService.getCurrentBarista(authentication).getId();
            model.addAttribute("alIngeschreven", opleidingService.isIngeschreven(id, eigenId));
            model.addAttribute("vol", opleidingService.isVol(id));
        }
        return "opleidingDetail";
    }

    @PostMapping("/opleiding/{id}/inschrijven")
    public String inschrijven(@PathVariable Long id, Authentication authentication) {
        Long eigenId = baristaService.getCurrentBarista(authentication).getId();
        opleidingService.enrollBaristaInOpleiding(id, eigenId);
        return "redirect:/opleiding/" + id;
    }

    @GetMapping("/opleiding/nieuw")
    public String nieuweOpleidingForm(Model model){
        if (!model.containsAttribute("opleiding")){
            model.addAttribute("opleiding", new InputOpleidingDTO(null, null, null, null, null, null));
        }
        model.addAttribute("alleVestigingen", opleidingService.getVestigingen());
        return "opleidingAddForm";
    }

    @PostMapping("/opleiding")
    public String nieuweOpleidingOpslaan(@Valid @ModelAttribute("opleiding") InputOpleidingDTO opleiding,
                                          BindingResult bindingResult,
                                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alleVestigingen", opleidingService.getVestigingen());
            return "opleidingAddForm";
        }
        Long id = opleidingService.addOpleiding(opleiding);
        return "redirect:/opleiding/" + id;
    }
}
