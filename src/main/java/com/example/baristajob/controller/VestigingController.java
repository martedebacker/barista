package com.example.baristajob.controller;

import com.example.baristajob.dto.request.InputOpleidingDTO;
import com.example.baristajob.dto.request.InputVestigingDTO;
import com.example.baristajob.service.OpleidingService;
import com.example.baristajob.service.VestigingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class VestigingController {

    private final VestigingService vestigingService;

    @GetMapping("/vestiging")
    public String listVestiging(Model model) {
        model.addAttribute("vestigingen", vestigingService.getAllVestigingen());
        return "vestigingList";
    }

    @GetMapping("/vestiging/{id}")
    public String detailVestiging(@PathVariable Long id, Model model) {
        model.addAttribute("naam", vestigingService.getVestiginNaam(id));
        return "vestigingDetail";
    }

    @GetMapping("/vestiging/nieuw")
    public String nieuweVestigingForm(Model model){
        if (!model.containsAttribute("vestiging")){
            model.addAttribute("vestiging", new InputVestigingDTO(null, null, 0, 0));
        }
        model.addAttribute("alleVestigingen", vestigingService.getAllVestigingen());
        return "vestigingAddForm";
    }

    @PostMapping("/vestiging")
    public String nieuweVestigingOpslaan(@Valid @ModelAttribute("vestiging") InputVestigingDTO vestiging,
                                         BindingResult bindingResult,
                                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alleVestigingen", vestigingService.getAllVestigingen());
            return "vestigingAddForm";
        }
        Long id = vestigingService.addVestiging(vestiging);
        return "redirect:/vestiging/" + id;
    }
}
