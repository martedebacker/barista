package com.example.baristajob.controller;

import com.example.baristajob.service.BaristaService;
import com.example.baristajob.service.OpleidingService;
import com.example.baristajob.service.VestigingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final BaristaService baristaService;
    private final VestigingService vestigingService;
    private final OpleidingService opleidingService;

    @GetMapping("/")
    public String home(@RequestParam(required = false) String stad,
                        @RequestParam(required = false) String actief,
                        @RequestParam(required = false) Long opleidingId,
                        @RequestParam(required = false) String sort,
                        Model model) {
        Boolean actiefFilter = (actief == null || actief.isBlank()) ? null : Boolean.valueOf(actief);

        model.addAttribute("vestigingen", vestigingService.getVestigingenOverzicht());
        model.addAttribute("baristas", baristaService.getBaristas(stad, actiefFilter, opleidingId, sort));
        model.addAttribute("steden", baristaService.getSteden());
        model.addAttribute("opleidingen", opleidingService.getAllOpleidingen());
        model.addAttribute("stad", stad);
        model.addAttribute("actief", actiefFilter);
        model.addAttribute("opleidingId", opleidingId);
        model.addAttribute("sort", sort);

        return "home";
    }
}
