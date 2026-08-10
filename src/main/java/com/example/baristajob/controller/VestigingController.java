package com.example.baristajob.controller;

import com.example.baristajob.dto.request.InputVestigingDTO;
import com.example.baristajob.dto.response.VestigingOverzichtDTO;
import com.example.baristajob.service.VestigingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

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

    @GetMapping("/admin/vestiging/nieuw")
    public String nieuweVestigingForm(Model model){
        if (!model.containsAttribute("vestiging")){
            model.addAttribute("vestiging", new InputVestigingDTO(null, null, 0));
        }
        model.addAttribute("alleVestigingen", vestigingService.getAllVestigingen());
        return "vestigingAddForm";
    }

    @PostMapping("/admin/vestiging")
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

    // --- REST API ---

    @GetMapping("/api/vestigingen")
    @ResponseBody
    public List<VestigingOverzichtDTO> apiLijst() {
        return vestigingService.getVestigingenOverzicht();
    }

    @GetMapping("/api/vestigingen/{id}")
    @ResponseBody
    public VestigingOverzichtDTO apiDetail(@PathVariable Long id) {
        return vestigingService.getVestigingOverzicht(id);
    }

    @PostMapping("/api/admin/vestigingen")
    @ResponseBody
    public ResponseEntity<VestigingOverzichtDTO> apiAanmaken(@Valid @RequestBody InputVestigingDTO dto) {
        Long id = vestigingService.addVestiging(dto);
        return ResponseEntity.created(URI.create("/api/vestigingen/" + id))
                .body(vestigingService.getVestigingOverzicht(id));
    }

    @DeleteMapping("/api/admin/vestigingen/{id}")
    @ResponseBody
    public VestigingOverzichtDTO apiVerwijderen(@PathVariable Long id) {
        VestigingOverzichtDTO verwijderd = vestigingService.getVestigingOverzicht(id);
        vestigingService.deleteVestiging(id);
        return verwijderd;
    }
}
