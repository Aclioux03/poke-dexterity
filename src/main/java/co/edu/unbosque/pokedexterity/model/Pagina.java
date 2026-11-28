package co.edu.unbosque.pokedexterity.model;

import java.util.List;

/**
 * Resultado paginado del listado.
 *
 * @param contenido elementos de la página actual
 * @param numero    página actual (empieza en 1)
 * @param tamano    elementos por página
 * @param total     total de resultados con los filtros aplicados
 */
public record Pagina<T>(List<T> contenido, int numero, int tamano, long total) {

    public int totalPaginas() {
        return (int) Math.max(1, (total + tamano - 1) / tamano);
    }

    public boolean tieneAnterior() {
        return numero > 1;
    }

    public boolean tieneSiguiente() {
        return numero < totalPaginas();
    }
}
