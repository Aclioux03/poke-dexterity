package co.edu.unbosque.pokedexterity.controller;

import co.edu.unbosque.pokedexterity.service.AuditoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Historial de borrados registrado por el trigger de auditoría. */
@Controller
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/auditoria")
    public String auditoria(Model model) {
        model.addAttribute("registros", auditoriaService.ultimos());
        model.addAttribute("tema", "general");
        return "auditoria";
    }
}
