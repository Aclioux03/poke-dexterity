package co.edu.unbosque.pokedexterity.model;

/**
 * Opción de un catálogo (región, tipo, género o ataque) para filtros y formularios.
 *
 * @param id     clave primaria en la base
 * @param nombre texto que ve el usuario
 * @param slug   identificador estable en minúsculas (null en catálogos que no lo tienen)
 */
public record ItemCatalogo(int id, String nombre, String slug) {
}
