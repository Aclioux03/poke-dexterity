package co.edu.unbosque.pokedexterity.model;

import java.time.OffsetDateTime;

/**
 * Una fila de auditoria_borrado (la escribe el trigger trg_auditar_borrado_pokemon).
 */
public record RegistroAuditoria(
        long idAuditoria,
        OffsetDateTime fecha,
        Integer numeroNacional,
        String nombre,
        String tipos,
        String regiones,
        String usuarioApp,
        String usuarioBd) {
}
