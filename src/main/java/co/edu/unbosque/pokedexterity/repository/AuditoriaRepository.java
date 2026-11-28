package co.edu.unbosque.pokedexterity.repository;

import co.edu.unbosque.pokedexterity.model.RegistroAuditoria;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Lectura de la auditoría de borrados. La app no puede modificarla:
 * pokedex_app solo tiene SELECT e INSERT sobre esa tabla.
 */
@Repository
public class AuditoriaRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AuditoriaRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<RegistroAuditoria> ultimos(int limite) {
        return jdbc.query("""
                SELECT id_auditoria, fecha, numero_nacional, nombre, tipos, regiones, usuario_app, usuario_bd
                FROM auditoria_borrado ORDER BY fecha DESC, id_auditoria DESC LIMIT :limite
                """, new MapSqlParameterSource("limite", limite), (rs, n) -> new RegistroAuditoria(
                rs.getLong("id_auditoria"), rs.getObject("fecha", OffsetDateTime.class),
                rs.getObject("numero_nacional", Integer.class), rs.getString("nombre"),
                rs.getString("tipos"), rs.getString("regiones"),
                rs.getString("usuario_app"), rs.getString("usuario_bd")));
    }
}
