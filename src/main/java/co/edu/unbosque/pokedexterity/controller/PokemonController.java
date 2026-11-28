package co.edu.unbosque.pokedexterity.controller;

import co.edu.unbosque.pokedexterity.dto.FiltroPokemon;
import co.edu.unbosque.pokedexterity.dto.PokemonForm;
import co.edu.unbosque.pokedexterity.service.CatalogoService;
import co.edu.unbosque.pokedexterity.service.PokemonService;
import co.edu.unbosque.pokedexterity.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pantallas de la Pokédex. Los controladores solo reciben parámetros, llaman
 * al servicio y devuelven vistas; después de guardar redirigen (patrón
 * POST-redirect-GET) para que recargar la página no repita la operación.
 */
@Controller
@RequestMapping("/pokemon")
public class PokemonController {

    private final PokemonService pokemonService;
    private final CatalogoService catalogoService;

    public PokemonController(PokemonService pokemonService, CatalogoService catalogoService) {
        this.pokemonService = pokemonService;
        this.catalogoService = catalogoService;
    }

    // ------------------------------------------------------------------
    // Listado
    // ------------------------------------------------------------------

    @GetMapping
    public String listado(@ModelAttribute("filtro") FiltroPokemon filtro, Model model) {
        model.addAttribute("pagina", pokemonService.buscar(filtro));
        model.addAttribute("tema", filtro.tema());
        model.addAttribute("regionTema", "general".equals(filtro.tema()) ? null : filtro.tema());
        agregarCatalogosFiltro(model);
        return "pokemon/listado";
    }

    /** Pokémon presentes en las dos regiones a la vez (INTERSECT). */
    @GetMapping("/coincidencias")
    public String coincidencias(@RequestParam(required = false) String region1,
                                @RequestParam(required = false) String region2, Model model) {
        model.addAttribute("regiones", catalogoService.regiones());
        model.addAttribute("region1", region1);
        model.addAttribute("region2", region2);
        model.addAttribute("tema", "general");
        if (region1 != null && !region1.isBlank() && region2 != null && !region2.isBlank()) {
            model.addAttribute("resultados", pokemonService.coincidencias(region1, region2));
        }
        return "pokemon/coincidencias";
    }

    // ------------------------------------------------------------------
    // Detalle
    // ------------------------------------------------------------------

    @GetMapping("/{id}")
    public String detalle(@PathVariable int id, @RequestParam(required = false) String region, Model model) {
        model.addAttribute("pokemon", pokemonService.detalle(id));
        String tema = pokemonService.temaDetalle(id, region);
        model.addAttribute("tema", tema);
        model.addAttribute("regionTema", "general".equals(tema) ? null : tema);
        return "pokemon/detalle";
    }

    // ------------------------------------------------------------------
    // Crear
    // ------------------------------------------------------------------

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new PokemonForm());
        return prepararFormulario(model, null);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") PokemonForm form, BindingResult errores,
                        Model model, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return prepararFormulario(model, null);
        }
        try {
            int id = pokemonService.crear(form);
            redireccion.addFlashAttribute("mensaje", "Se creó " + form.getNombre().trim() + ".");
            return "redirect:/pokemon/" + id;
        } catch (ReglaNegocioException | DataAccessException | TransactionException e) {
            registrarError(e, errores);
            return prepararFormulario(model, null);
        }
    }

    // ------------------------------------------------------------------
    // Editar
    // ------------------------------------------------------------------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable int id, Model model) {
        model.addAttribute("form", pokemonService.formulario(id));
        return prepararFormulario(model, id);
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable int id, @Valid @ModelAttribute("form") PokemonForm form,
                             BindingResult errores, Model model, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return prepararFormulario(model, id);
        }
        try {
            pokemonService.actualizar(id, form);
            redireccion.addFlashAttribute("mensaje", "Se guardaron los cambios de " + form.getNombre().trim() + ".");
            return "redirect:/pokemon/" + id;
        } catch (ReglaNegocioException | DataAccessException | TransactionException e) {
            registrarError(e, errores);
            return prepararFormulario(model, id);
        }
    }

    // ------------------------------------------------------------------
    // Borrar (confirmación + POST)
    // ------------------------------------------------------------------

    @GetMapping("/{id}/eliminar")
    public String confirmarEliminar(@PathVariable int id, Model model) {
        model.addAttribute("pokemon", pokemonService.detalle(id));
        model.addAttribute("tema", "general");
        return "pokemon/eliminar";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable int id, @RequestParam(required = false) String usuario,
                           Model model, RedirectAttributes redireccion) {
        if (usuario == null || usuario.isBlank()) {
            model.addAttribute("pokemon", pokemonService.detalle(id));
            model.addAttribute("tema", "general");
            model.addAttribute("errorUsuario", "Escriba su nombre: queda registrado en la auditoría");
            return "pokemon/eliminar";
        }
        String nombre = pokemonService.nombre(id);
        pokemonService.eliminar(id, usuario);
        redireccion.addFlashAttribute("mensaje",
                "Se eliminó " + nombre + ". El borrado quedó registrado en la auditoría.");
        return "redirect:/pokemon";
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------

    private void agregarCatalogosFiltro(Model model) {
        model.addAttribute("regiones", catalogoService.regiones());
        model.addAttribute("tipos", catalogoService.tipos());
        model.addAttribute("generos", catalogoService.generos());
        model.addAttribute("ataques", catalogoService.ataques());
    }

    private String prepararFormulario(Model model, Integer id) {
        model.addAttribute("idPokemon", id);
        model.addAttribute("regiones", catalogoService.regiones());
        model.addAttribute("tipos", catalogoService.tipos());
        model.addAttribute("generos", catalogoService.generos());
        model.addAttribute("tema", "general");
        return "pokemon/formulario";
    }

    /**
     * Convierte el error en un mensaje junto al campo cuando se puede
     * identificar (nombre o número repetido, regla de tipos), o en un mensaje
     * general. En todos los casos la transacción ya se revirtió.
     */
    private void registrarError(RuntimeException e, BindingResult errores) {
        if (e instanceof ReglaNegocioException regla) {
            errores.rejectValue(regla.getCampo(), "regla", regla.getMessage());
            return;
        }
        String detalle = String.valueOf(e.getMessage());
        if (e instanceof DuplicateKeyException && detalle.contains("uq_pokemon_nombre")) {
            errores.rejectValue("nombre", "duplicado", "Ya existe un Pokémon con ese nombre");
        } else if (e instanceof DuplicateKeyException && detalle.contains("uq_pokemon_numero_nacional")) {
            errores.rejectValue("numeroNacional", "duplicado", "Ya existe un Pokémon con ese número");
        } else {
            Throwable causa = e instanceof DataAccessException dae ? dae.getMostSpecificCause() : e;
            errores.reject("bd", "La base de datos rechazó la operación y no se guardó nada: "
                    + causa.getMessage());
        }
    }
}
