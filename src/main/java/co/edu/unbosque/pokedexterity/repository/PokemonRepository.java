package co.edu.unbosque.pokedexterity.repository;

import co.edu.unbosque.pokedexterity.dto.FiltroPokemon;
import co.edu.unbosque.pokedexterity.dto.PokemonForm;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle.AtaquePokemon;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle.EtapaEvolucion;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle.HabilidadPokemon;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle.RegionAparicion;
import co.edu.unbosque.pokedexterity.model.PokemonDetalle.TipoAsignado;
import co.edu.unbosque.pokedexterity.model.PokemonResumen;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a los datos de Pokémon. Todo el SQL es explícito y usa parámetros
 * con nombre: ningún valor del usuario se concatena al texto de la consulta.
 */
@Repository
public class PokemonRepository {

    private static final RowMapper<PokemonResumen> MAPEO_RESUMEN = (rs, n) -> new PokemonResumen(
            rs.getInt("id_pokemon"),
            rs.getInt("numero_nacional"),
            rs.getString("nombre"),
            rs.getString("url_imagen"),
            rs.getString("genero"),
            rs.getString("tipos"),
            rs.getString("tipos_slug"),
            rs.getString("regiones"),
            rs.getString("regiones_slug"),
            rs.getBoolean("es_legendario"),
            rs.getBoolean("es_mitico"));

    private final NamedParameterJdbcTemplate jdbc;

    public PokemonRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ------------------------------------------------------------------
    // Listado con filtros
    // ------------------------------------------------------------------

    /**
     * Agrega al WHERE solo las condiciones de los filtros que tienen valor.
     * Con una lista vacía, IN (:regiones) sería SQL inválido: por eso la
     * condición de región se omite completa cuando no hay regiones.
     * EXISTS evita que un Pokémon presente en varias regiones salga repetido.
     */
    private String condiciones(FiltroPokemon f, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder(" WHERE 1 = 1");
        if (f.textoBusqueda() != null) {
            sql.append(" AND lower(p.nombre) LIKE lower(:q) || '%'");
            params.addValue("q", f.textoBusqueda());
        }
        if (!f.regionesSeleccionadas().isEmpty()) {
            sql.append(" AND EXISTS (SELECT 1 FROM pokemon_region pr"
                    + " JOIN region r ON r.id_region = pr.id_region"
                    + " WHERE pr.id_pokemon = p.id_pokemon AND r.slug IN (:regiones))");
            params.addValue("regiones", f.regionesSeleccionadas());
        }
        if (f.origenSeleccionado() != null) {
            // Originarios: introducidos en esa región (generación), no solo presentes en su Pokédex
            sql.append(" AND p.id_region_origen = (SELECT r.id_region FROM region r WHERE r.slug = :origen)");
            params.addValue("origen", f.origenSeleccionado());
        }
        if (f.getTipo() != null) {
            sql.append(" AND EXISTS (SELECT 1 FROM pokemon_tipo pt"
                    + " WHERE pt.id_pokemon = p.id_pokemon AND pt.id_tipo = :tipo)");
            params.addValue("tipo", f.getTipo());
        }
        if (f.getGenero() != null) {
            sql.append(" AND p.id_genero = :genero");
            params.addValue("genero", f.getGenero());
        }
        if (f.getAtaque() != null) {
            sql.append(" AND EXISTS (SELECT 1 FROM pokemon_ataque pa"
                    + " WHERE pa.id_pokemon = p.id_pokemon AND pa.id_ataque = :ataque)");
            params.addValue("ataque", f.getAtaque());
        }
        return sql.toString();
    }

    public List<PokemonResumen> buscar(FiltroPokemon f, int desde, int tamano) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String sql = "SELECT v.* FROM v_pokemon_resumen v JOIN pokemon p ON p.id_pokemon = v.id_pokemon"
                + condiciones(f, params)
                + " ORDER BY v.numero_nacional LIMIT :tamano OFFSET :desde";
        params.addValue("tamano", tamano).addValue("desde", desde);
        return jdbc.query(sql, params, MAPEO_RESUMEN);
    }

    public long contar(FiltroPokemon f) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String sql = "SELECT count(*) FROM pokemon p" + condiciones(f, params);
        Long total = jdbc.queryForObject(sql, params, Long.class);
        return total == null ? 0 : total;
    }

    /** Pokémon presentes en las dos regiones a la vez (INTERSECT). */
    public List<PokemonResumen> coincidencias(String region1, String region2) {
        String sql = """
                SELECT v.* FROM v_pokemon_resumen v
                WHERE v.id_pokemon IN (
                    SELECT pr.id_pokemon FROM pokemon_region pr
                    JOIN region r ON r.id_region = pr.id_region WHERE r.slug = :region1
                    INTERSECT
                    SELECT pr.id_pokemon FROM pokemon_region pr
                    JOIN region r ON r.id_region = pr.id_region WHERE r.slug = :region2)
                ORDER BY v.numero_nacional
                """;
        return jdbc.query(sql, new MapSqlParameterSource("region1", region1).addValue("region2", region2),
                MAPEO_RESUMEN);
    }

    // ------------------------------------------------------------------
    // Detalle
    // ------------------------------------------------------------------

    public Optional<PokemonDetalle> buscarDetalle(int id) {
        String sql = """
                SELECT p.id_pokemon, p.numero_nacional, p.nombre, p.altura_m, p.peso_kg,
                       p.descripcion, p.url_imagen, g.nombre AS genero,
                       g.descripcion AS genero_descripcion, ro.nombre AS region_origen,
                       p.es_legendario, p.es_mitico
                FROM pokemon p
                JOIN genero g  ON g.id_genero  = p.id_genero
                JOIN region ro ON ro.id_region = p.id_region_origen
                WHERE p.id_pokemon = :id
                """;
        List<PokemonDetalle> filas = jdbc.query(sql, new MapSqlParameterSource("id", id), (rs, n) ->
                new PokemonDetalle(rs.getInt("id_pokemon"), rs.getInt("numero_nacional"),
                        rs.getString("nombre"), rs.getBigDecimal("altura_m"), rs.getBigDecimal("peso_kg"),
                        rs.getString("descripcion"), rs.getString("url_imagen"), rs.getString("genero"),
                        rs.getString("genero_descripcion"), rs.getString("region_origen"),
                        rs.getBoolean("es_legendario"), rs.getBoolean("es_mitico"),
                        List.of(), List.of(), List.of(), List.of(), List.of()));
        return filas.stream().findFirst();
    }

    public List<TipoAsignado> tipos(int id) {
        return jdbc.query("""
                SELECT t.nombre, t.slug, pt.slot FROM pokemon_tipo pt
                JOIN tipo t ON t.id_tipo = pt.id_tipo
                WHERE pt.id_pokemon = :id ORDER BY pt.slot
                """, new MapSqlParameterSource("id", id),
                (rs, n) -> new TipoAsignado(rs.getString("nombre"), rs.getString("slug"), rs.getInt("slot")));
    }

    public List<RegionAparicion> regiones(int id) {
        return jdbc.query("""
                SELECT r.nombre, r.slug, pr.numero_regional FROM pokemon_region pr
                JOIN region r ON r.id_region = pr.id_region
                WHERE pr.id_pokemon = :id ORDER BY r.generacion
                """, new MapSqlParameterSource("id", id),
                (rs, n) -> new RegionAparicion(rs.getString("nombre"), rs.getString("slug"),
                        rs.getObject("numero_regional", Integer.class)));
    }

    public List<HabilidadPokemon> habilidades(int id) {
        return jdbc.query("""
                SELECT h.nombre, h.descripcion, ph.es_oculta FROM pokemon_habilidad ph
                JOIN habilidad h ON h.id_habilidad = ph.id_habilidad
                WHERE ph.id_pokemon = :id ORDER BY ph.es_oculta, h.nombre
                """, new MapSqlParameterSource("id", id),
                (rs, n) -> new HabilidadPokemon(rs.getString("nombre"), rs.getString("descripcion"),
                        rs.getBoolean("es_oculta")));
    }

    /** Ataques por nivel: JOIN de varias tablas (vista v_pokemon_ataques) con ORDER BY. */
    public List<AtaquePokemon> ataques(int id) {
        return jdbc.query("""
                SELECT nivel, nivel_texto, ataque, tipo, tipo_slug, categoria, poder, precision
                FROM v_pokemon_ataques WHERE id_pokemon = :id ORDER BY nivel, ataque
                """, new MapSqlParameterSource("id", id),
                (rs, n) -> new AtaquePokemon(rs.getInt("nivel"), rs.getString("nivel_texto"),
                        rs.getString("ataque"), rs.getString("tipo"), rs.getString("tipo_slug"),
                        rs.getString("categoria"), rs.getObject("poder", Integer.class),
                        rs.getObject("precision", Integer.class)));
    }

    /** Cadena evolutiva completa (función fn_cadena_evolutiva, WITH RECURSIVE). */
    public List<EtapaEvolucion> evoluciones(int id) {
        return jdbc.query("SELECT * FROM fn_cadena_evolutiva(:id)", new MapSqlParameterSource("id", id),
                (rs, n) -> new EtapaEvolucion(rs.getInt("etapa"), rs.getInt("id_pokemon"),
                        rs.getInt("numero_nacional"), rs.getString("nombre"),
                        rs.getObject("id_preevolucion", Integer.class), rs.getString("metodo"),
                        rs.getObject("nivel", Integer.class), rs.getString("detalle")));
    }

    public boolean perteneceARegion(int id, String slugRegion) {
        Boolean existe = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM pokemon_region pr JOIN region r ON r.id_region = pr.id_region
                               WHERE pr.id_pokemon = :id AND r.slug = :region)
                """, new MapSqlParameterSource("id", id).addValue("region", slugRegion), Boolean.class);
        return Boolean.TRUE.equals(existe);
    }

    public Optional<String> nombre(int id) {
        return jdbc.query("SELECT nombre FROM pokemon WHERE id_pokemon = :id",
                new MapSqlParameterSource("id", id), (rs, n) -> rs.getString(1)).stream().findFirst();
    }

    // ------------------------------------------------------------------
    // Formulario (lectura para editar)
    // ------------------------------------------------------------------

    public Optional<PokemonForm> formulario(int id) {
        List<PokemonForm> filas = jdbc.query("""
                SELECT numero_nacional, nombre, altura_m, peso_kg, descripcion, url_imagen,
                       id_genero, id_region_origen
                FROM pokemon WHERE id_pokemon = :id
                """, new MapSqlParameterSource("id", id), (rs, n) -> {
                    PokemonForm f = new PokemonForm();
                    f.setNumeroNacional(rs.getInt("numero_nacional"));
                    f.setNombre(rs.getString("nombre"));
                    f.setAlturaM(rs.getBigDecimal("altura_m"));
                    f.setPesoKg(rs.getBigDecimal("peso_kg"));
                    f.setDescripcion(rs.getString("descripcion"));
                    f.setUrlImagen(rs.getString("url_imagen"));
                    f.setIdGenero(rs.getInt("id_genero"));
                    f.setIdRegionOrigen(rs.getInt("id_region_origen"));
                    return f;
                });
        if (filas.isEmpty()) {
            return Optional.empty();
        }
        PokemonForm f = filas.get(0);
        MapSqlParameterSource p = new MapSqlParameterSource("id", id);
        List<Integer> tipos = jdbc.queryForList(
                "SELECT id_tipo FROM pokemon_tipo WHERE id_pokemon = :id ORDER BY slot", p, Integer.class);
        f.setIdTipo1(tipos.isEmpty() ? null : tipos.get(0));
        f.setIdTipo2(tipos.size() > 1 ? tipos.get(1) : null);
        f.setRegiones(jdbc.queryForList(
                "SELECT id_region FROM pokemon_region WHERE id_pokemon = :id ORDER BY id_region", p, Integer.class));
        return Optional.of(f);
    }

    // ------------------------------------------------------------------
    // Escritura (se llama desde métodos @Transactional del servicio)
    // ------------------------------------------------------------------

    private MapSqlParameterSource parametrosBase(PokemonForm f) {
        return new MapSqlParameterSource()
                .addValue("numero", f.getNumeroNacional())
                .addValue("nombre", f.getNombre().trim())
                .addValue("altura", f.getAlturaM())
                .addValue("peso", f.getPesoKg())
                .addValue("descripcion", PokemonForm.vacioANulo(f.getDescripcion()))
                .addValue("urlImagen", PokemonForm.vacioANulo(f.getUrlImagen()))
                .addValue("genero", f.getIdGenero())
                .addValue("regionOrigen", f.getIdRegionOrigen());
    }

    /** Inserta el Pokémon y devuelve su id generado (RETURNING). */
    public int insertar(PokemonForm f) {
        Integer id = jdbc.queryForObject("""
                INSERT INTO pokemon (numero_nacional, nombre, altura_m, peso_kg, descripcion,
                                     url_imagen, id_genero, id_region_origen)
                VALUES (:numero, :nombre, :altura, :peso, :descripcion, :urlImagen, :genero, :regionOrigen)
                RETURNING id_pokemon
                """, parametrosBase(f), Integer.class);
        if (id == null) {
            throw new IllegalStateException("La base no devolvió el id del Pokémon creado");
        }
        return id;
    }

    /** Actualiza los datos base. La fecha de modificación la pone el trigger. */
    public int actualizar(int id, PokemonForm f) {
        return jdbc.update("""
                UPDATE pokemon
                SET numero_nacional = :numero, nombre = :nombre, altura_m = :altura, peso_kg = :peso,
                    descripcion = :descripcion, url_imagen = :urlImagen,
                    id_genero = :genero, id_region_origen = :regionOrigen
                WHERE id_pokemon = :id
                """, parametrosBase(f).addValue("id", id));
    }

    /** Reemplaza los tipos: borra los actuales e inserta el principal y, si hay, el secundario. */
    public void reemplazarTipos(int id, int tipo1, Integer tipo2) {
        MapSqlParameterSource p = new MapSqlParameterSource("id", id);
        jdbc.update("DELETE FROM pokemon_tipo WHERE id_pokemon = :id", p);
        jdbc.update("INSERT INTO pokemon_tipo (id_pokemon, id_tipo, slot) VALUES (:id, :tipo, 1)",
                new MapSqlParameterSource("id", id).addValue("tipo", tipo1));
        if (tipo2 != null) {
            jdbc.update("INSERT INTO pokemon_tipo (id_pokemon, id_tipo, slot) VALUES (:id, :tipo, 2)",
                    new MapSqlParameterSource("id", id).addValue("tipo", tipo2));
        }
    }

    /**
     * Deja exactamente las regiones indicadas: borra las desmarcadas e inserta
     * las nuevas. Las que se mantienen conservan su número regional.
     */
    public void sincronizarRegiones(int id, List<Integer> regiones) {
        MapSqlParameterSource p = new MapSqlParameterSource("id", id).addValue("regiones", regiones);
        jdbc.update("DELETE FROM pokemon_region WHERE id_pokemon = :id AND id_region NOT IN (:regiones)", p);
        for (Integer region : regiones) {
            jdbc.update("""
                    INSERT INTO pokemon_region (id_pokemon, id_region) VALUES (:id, :region)
                    ON CONFLICT (id_pokemon, id_region) DO NOTHING
                    """, new MapSqlParameterSource("id", id).addValue("region", region));
        }
    }

    /**
     * Borra el Pokémon dejando el nombre de quien lo hace para la auditoría.
     * set_config(..., true) solo dura la transacción actual: debe ejecutarse en
     * la misma transacción que el DELETE (el servicio es @Transactional).
     */
    public int eliminar(int id, String usuario) {
        jdbc.queryForObject("SELECT set_config('app.usuario', :usuario, true)",
                new MapSqlParameterSource("usuario", usuario), String.class);
        return jdbc.update("DELETE FROM pokemon WHERE id_pokemon = :id", new MapSqlParameterSource("id", id));
    }
}
