package co.edu.unbosque.pokedexterity.repository;

import co.edu.unbosque.pokedexterity.model.ItemCatalogo;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Catálogos para los filtros del listado y los selectores de los formularios.
 */
@Repository
public class CatalogoRepository {

    private static final RowMapper<ItemCatalogo> MAPEO = (rs, n) ->
            new ItemCatalogo(rs.getInt("id"), rs.getString("nombre"), rs.getString("slug"));

    private final NamedParameterJdbcTemplate jdbc;

    public CatalogoRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<ItemCatalogo> regiones() {
        return jdbc.query("SELECT id_region AS id, nombre, slug FROM region ORDER BY generacion",
                Map.of(), MAPEO);
    }

    public List<ItemCatalogo> tipos() {
        return jdbc.query("SELECT id_tipo AS id, nombre, slug FROM tipo ORDER BY nombre",
                Map.of(), MAPEO);
    }

    public List<ItemCatalogo> generos() {
        return jdbc.query("SELECT id_genero AS id, nombre, NULL AS slug FROM genero ORDER BY id_genero",
                Map.of(), MAPEO);
    }

    public List<ItemCatalogo> ataques() {
        return jdbc.query("SELECT id_ataque AS id, nombre, NULL AS slug FROM ataque ORDER BY nombre",
                Map.of(), MAPEO);
    }
}
