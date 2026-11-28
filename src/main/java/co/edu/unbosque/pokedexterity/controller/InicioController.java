package co.edu.unbosque.pokedexterity.controller;

import co.edu.unbosque.pokedexterity.service.SistemaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Página de inicio (redirige al listado) y página técnica de estado de la
 * conexión, que demuestra el flujo completo:
 * Navegador → controlador → servicio → repositorio JDBC → PostgreSQL → vista Thymeleaf.
 */
@Controller
public class InicioController {

    private final SistemaService sistemaService;

    public InicioController(SistemaService sistemaService) {
        this.sistemaService = sistemaService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/pokemon";
    }

    @GetMapping("/estado")
    public String estado(Model model) {
        model.addAttribute("estado", sistemaService.verificarConexion());
        model.addAttribute("tema", "general");
        return "estado";
    }
}
