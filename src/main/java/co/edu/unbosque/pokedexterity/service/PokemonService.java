package co.edu.unbosque.pokedexterity.service;

import co.edu.unbosque.pokedexterity.dto.FiltroPokemon;
import co.edu.unbosque.pokedexterity.dto.PokemonForm;
import co.edu.unbosque.pokedexterity.model.Pagina;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle;
import co.edu.unbosque.pokedexterity.model.PokemonResumen;
import co.edu.unbosque.pokedexterity.repository.PokemonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Casos de uso de la Pokédex. Crear, editar y borrar son @Transactional:
 * el Pokémon y sus asociaciones se guardan juntos o no se guarda nada.
 */
@Service
public class PokemonService {

    public static final int TAMANO_PAGINA = 24;

    private final PokemonRepository repositorio;

    public PokemonService(PokemonRepository repositorio) {
        this.repositorio = repositorio;
    }

    // ------------------------------------------------------------------
    // Lectura
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Pagina<PokemonResumen> buscar(FiltroPokemon filtro) {
        long total = repositorio.contar(filtro);
        int ultimaPagina = (int) Math.max(1, (total + TAMANO_PAGINA - 1) / TAMANO_PAGINA);
        int pagina = Math.min(filtro.getPagina(), ultimaPagina);
        List<PokemonResumen> contenido = repositorio.buscar(filtro, (pagina - 1) * TAMANO_PAGINA, TAMANO_PAGINA);
        return new Pagina<>(contenido, pagina, TAMANO_PAGINA, total);
    }

    @Transactional(readOnly = true)
    public PokemonDetalle detalle(int id) {
        PokemonDetalle base = repositorio.buscarDetalle(id)
                .orElseThrow(() -> new PokemonNoEncontradoException(id));
        return base.con(repositorio.tipos(id), repositorio.regiones(id), repositorio.habilidades(id),
                repositorio.ataques(id), repositorio.evoluciones(id));
    }

    /**
     * Tema del detalle: se conserva el de la región desde la que se abrió solo
     * si el Pokémon pertenece a ella; si no, el general.
     */
    @Transactional(readOnly = true)
    public String temaDetalle(int id, String regionOrigenNavegacion) {
        if (regionOrigenNavegacion == null || regionOrigenNavegacion.isBlank()) {
            return "general";
        }
        return repositorio.perteneceARegion(id, regionOrigenNavegacion) ? regionOrigenNavegacion : "general";
    }

    @Transactional(readOnly = true)
    public List<PokemonResumen> coincidencias(String region1, String region2) {
        return repositorio.coincidencias(region1, region2);
    }

    @Transactional(readOnly = true)
    public PokemonForm formulario(int id) {
        return repositorio.formulario(id).orElseThrow(() -> new PokemonNoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public String nombre(int id) {
        return repositorio.nombre(id).orElseThrow(() -> new PokemonNoEncontradoException(id));
    }

    // ------------------------------------------------------------------
    // Escritura
    // ------------------------------------------------------------------

    /** Crea el Pokémon con sus tipos y regiones en una sola transacción. */
    @Transactional
    public int crear(PokemonForm form) {
        validarReglas(form);
        int id = repositorio.insertar(form);
        repositorio.reemplazarTipos(id, form.getIdTipo1(), tipoSecundario(form));
        repositorio.sincronizarRegiones(id, regionesSinRepetir(form));
        return id;
    }

    /** Actualiza datos base y asociaciones en una sola transacción. */
    @Transactional
    public void actualizar(int id, PokemonForm form) {
        validarReglas(form);
        if (repositorio.actualizar(id, form) == 0) {
            throw new PokemonNoEncontradoException(id);
        }
        repositorio.reemplazarTipos(id, form.getIdTipo1(), tipoSecundario(form));
        repositorio.sincronizarRegiones(id, regionesSinRepetir(form));
    }

    /**
     * Borra el Pokémon. El trigger de auditoría registra quién lo hizo, por eso
     * el set_config y el DELETE deben ir en la misma transacción.
     */
    @Transactional
    public void eliminar(int id, String usuario) {
        if (repositorio.eliminar(id, usuario.trim()) == 0) {
            throw new PokemonNoEncontradoException(id);
        }
    }

    // ------------------------------------------------------------------
    // Reglas que cruzan campos
    // ------------------------------------------------------------------

    private void validarReglas(PokemonForm form) {
        if (form.getIdTipo2() != null && Objects.equals(form.getIdTipo1(), form.getIdTipo2())) {
            throw new ReglaNegocioException("idTipo2", "El tipo secundario debe ser distinto del principal");
        }
        if (form.getRegiones() == null || form.getRegiones().isEmpty()) {
            throw new ReglaNegocioException("regiones", "Seleccione al menos una región");
        }
    }

    private static Integer tipoSecundario(PokemonForm form) {
        return form.getIdTipo2();
    }

    private static List<Integer> regionesSinRepetir(PokemonForm form) {
        return form.getRegiones().stream().filter(Objects::nonNull).distinct().toList();
    }
}
