package co.edu.unbosque.pokedexterity.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Filtros del listado. Llegan por GET, así quedan en la URL:
 * /pokemon?q=pi&region=kanto&region=johto&origen=kanto&tipo=13&genero=3&ataque=120&pagina=2
 *
 * region: regiones en cuya Pokédex aparece (cualquiera de ellas).
 * origen: región donde se introdujo la especie (Pokémon originarios o propios de esa región).
 */
public class FiltroPokemon {

    private String q;
    private List<String> region = new ArrayList<>();
    private String origen;
    private Integer tipo;
    private Integer genero;
    private Integer ataque;
    private int pagina = 1;

    /** Texto de búsqueda limpio, o null si está vacío. */
    public String textoBusqueda() {
        return (q == null || q.isBlank()) ? null : q.trim();
    }

    /** Slugs de región sin vacíos ni repetidos. */
    public List<String> regionesSeleccionadas() {
        return region == null ? List.of()
                : region.stream().filter(r -> r != null && !r.isBlank()).distinct().toList();
    }

    /** Slug de la región de origen, o null si no se filtra por origen. */
    public String origenSeleccionado() {
        return (origen == null || origen.isBlank()) ? null : origen.trim();
    }

    /**
     * Tema visual: el de la región si hay exactamente una; si no se marcó
     * ninguna región pero sí un origen, el del origen; en otro caso el general.
     */
    public String tema() {
        List<String> regiones = regionesSeleccionadas();
        if (regiones.size() == 1) {
            return regiones.get(0);
        }
        if (regiones.isEmpty() && origenSeleccionado() != null) {
            return origenSeleccionado();
        }
        return "general";
    }

    public boolean hayFiltros() {
        return textoBusqueda() != null || !regionesSeleccionadas().isEmpty()
                || origenSeleccionado() != null || tipo != null || genero != null || ataque != null;
    }

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public List<String> getRegion() { return region; }
    public void setRegion(List<String> region) { this.region = region; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public Integer getTipo() { return tipo; }
    public void setTipo(Integer tipo) { this.tipo = tipo; }
    public Integer getGenero() { return genero; }
    public void setGenero(Integer genero) { this.genero = genero; }
    public Integer getAtaque() { return ataque; }
    public void setAtaque(Integer ataque) { this.ataque = ataque; }
    public int getPagina() { return pagina; }
    public void setPagina(int pagina) { this.pagina = Math.max(1, pagina); }
}
