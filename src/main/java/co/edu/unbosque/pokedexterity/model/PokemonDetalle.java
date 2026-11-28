package co.edu.unbosque.pokedexterity.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Todo lo que muestra la página de detalle de un Pokémon.
 */
public record PokemonDetalle(
        int idPokemon,
        int numeroNacional,
        String nombre,
        BigDecimal alturaM,
        BigDecimal pesoKg,
        String descripcion,
        String urlImagen,
        String genero,
        String generoDescripcion,
        String regionOrigen,
        boolean esLegendario,
        boolean esMitico,
        List<TipoAsignado> tipos,
        List<RegionAparicion> regiones,
        List<HabilidadPokemon> habilidades,
        List<AtaquePokemon> ataques,
        List<EtapaEvolucion> evoluciones) {

    /** Copia con las listas relacionadas cargadas. */
    public PokemonDetalle con(List<TipoAsignado> tipos, List<RegionAparicion> regiones,
                              List<HabilidadPokemon> habilidades, List<AtaquePokemon> ataques,
                              List<EtapaEvolucion> evoluciones) {
        return new PokemonDetalle(idPokemon, numeroNacional, nombre, alturaM, pesoKg, descripcion,
                urlImagen, genero, generoDescripcion, regionOrigen, esLegendario, esMitico,
                tipos, regiones, habilidades, ataques, evoluciones);
    }

    public record TipoAsignado(String nombre, String slug, int slot) {
    }

    public record RegionAparicion(String nombre, String slug, Integer numeroRegional) {
    }

    public record HabilidadPokemon(String nombre, String descripcion, boolean oculta) {
    }

    public record AtaquePokemon(int nivel, String nivelTexto, String ataque, String tipo,
                                String tipoSlug, String categoria, Integer poder, Integer precision) {
    }

    public record EtapaEvolucion(int etapa, int idPokemon, int numeroNacional, String nombre,
                                 Integer idPreevolucion, String metodo, Integer nivel, String detalle) {
    }
}
