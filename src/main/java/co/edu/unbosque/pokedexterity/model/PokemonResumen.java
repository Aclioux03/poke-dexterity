package co.edu.unbosque.pokedexterity.model;

import java.util.Arrays;
import java.util.List;

/**
 * Una fila de la vista v_pokemon_resumen: lo que muestra una tarjeta del listado.
 */
public record PokemonResumen(
        int idPokemon,
        int numeroNacional,
        String nombre,
        String urlImagen,
        String genero,
        String tipos,
        String tiposSlug,
        String regiones,
        String regionesSlug,
        boolean esLegendario,
        boolean esMitico) {

    /** Slugs de los tipos en orden de slot, p. ej. ["grass", "poison"]. */
    public List<String> listaTiposSlug() {
        return separar(tiposSlug, " ");
    }

    /** Nombres de los tipos en orden de slot, p. ej. ["Planta", "Veneno"]. */
    public List<String> listaTipos() {
        return separar(tipos, " / ");
    }

    /** Nombres de las regiones donde aparece. */
    public List<String> listaRegiones() {
        return separar(regiones, ", ");
    }

    private static List<String> separar(String texto, String separador) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return Arrays.asList(texto.split(java.util.regex.Pattern.quote(separador)));
    }
}
