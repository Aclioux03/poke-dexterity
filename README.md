# PokeDexterity

Pokédex Regional web. Proyecto final de **Bases de Datos I** · Universidad El Bosque.
Reunimos todas las regiones hasta la última generación.

**Equipo:** Jose Alejandro Prieto Colina (BD, back) · Juan Nicolás Moncada Avendaño (BD, front) · Sebastián Camilo Sánchez Rubio (documento, BD).

## Tecnologías

| Capa | Tecnología | Versión |
|---|---|---|
| Base de datos | PostgreSQL + pgAdmin | 18 |
| Backend | Java · Spring Boot (Spring MVC + Spring JDBC) | Java 21 · Spring Boot 4.1.2 |
| Acceso a datos | Driver JDBC de PostgreSQL · `NamedParameterJdbcTemplate` | gestionado por Spring Boot |
| Frontend | Thymeleaf · CSS propio · JavaScript nativo | — |
| Construcción | Maven (Maven Wrapper) | — |

Arquitectura: monolito web por capas.
`Navegador → controller → service → repository (JDBC) → PostgreSQL`, y el controlador devuelve una vista Thymeleaf.

## Estructura del proyecto

```
poke-dexterity/
├── pom.xml                      dependencias y versión de Spring Boot
├── mvnw · mvnw.cmd · .mvn/      Maven Wrapper (compila sin instalar Maven)
├── .env.example                 plantilla de credenciales; el .env real no se sube
├── sql/                         scripts de la base, se ejecutan en orden (ver abajo)
├── tools/
│   ├── generar_datos.py         genera sql/04_datos.sql desde el dataset de PokéAPI
│   ├── generar_descripciones.py genera sql/09_descripciones.sql desde la traducción del equipo
│   └── diccionario.sql          genera docs/diccionario_datos.md desde el catálogo
├── docs/                        modelo, diccionario, decisiones y guía del backend
│                                y descripciones_traducidas.csv (899 a 1025)
├── musica/                      pistas por región (solo local, está en .gitignore)
└── src/main/
    ├── java/co/edu/unbosque/pokedexterity/
    │   ├── PokeDexterityApplication.java   punto de entrada
    │   ├── config/        MusicaConfig: sirve la carpeta musica/ en /musica/**
    │   ├── controller/    PokemonController (listado, detalle, crear, editar, borrar, coincidencias),
    │   │                  AuditoriaController, InicioController, ManejadorErrores
    │   ├── service/       PokemonService (@Transactional), CatalogoService, AuditoriaService,
    │   │                  SistemaService, MusicaService y excepciones del caso de uso
    │   ├── repository/    SQL explícito con NamedParameterJdbcTemplate: Pokemon, Catalogo,
    │   │                  Auditoria y Sistema
    │   ├── model/         registros de lectura: PokemonResumen, PokemonDetalle, Pagina,
    │   │                  ItemCatalogo, RegistroAuditoria, EstadoConexion
    │   └── dto/           FiltroPokemon (filtros GET) y PokemonForm (formulario con validación)
    └── resources/
        ├── application.properties          conexión (lee el .env) y carpeta de música
        ├── templates/
        │   ├── fragments/   layout (encabezado, pie, música) y pokemon (tarjeta, tipo, imagen)
        │   ├── pokemon/     listado, detalle, formulario, eliminar, coincidencias
        │   └── auditoria, estado, error-pagina
        └── static/
            ├── css/app.css            estilo cuaderno y temas por región
            ├── js/app.js              botón de música y ayuda del formulario
            ├── fonts/                 fuente Pokemon Gen 4
            └── img/sin-imagen.svg     imagen de respaldo (64×64)
```

## Base de datos

Ejecutar los scripts de `sql/` en orden desde pgAdmin (Query Tool), con el usuario `postgres`:

| Orden | Script | Conectado a | Qué hace |
|---|---|---|---|
| 1 | `00_rol_aplicacion.sql` | `postgres` | Crea la cuenta `pokedex_app` (cambiar la clave localmente) |
| 2 | `01_crear_base.sql` | `postgres` | Crea la base `pokedex` (ejecutarlo solo) |
| 3 | `02_esquema.sql` | `pokedex` | 14 tablas, restricciones, índices y permisos |
| 4 | `03_logica.sql` | `pokedex` | Funciones y triggers |
| 5 | `04_datos.sql` | `pokedex` | **Inserción de todos los datos** (1.025 Pokémon, una transacción) |
| 6 | `05_vistas_funciones.sql` | `pokedex` | 3 vistas, función recursiva y 2 procedimientos |
| 7 | `09_descripciones.sql` | `pokedex` | Descripciones en español de los Pokémon 899 a 1025 (traducción del equipo) |
| — | `06_consultas.sql` | `pokedex` | Las 12 consultas del enunciado (solo lectura) |
| — | `07_demostraciones.sql` | `pokedex` | Demostraciones de la sección 8, bloque por bloque |
| — | `08_verificacion.sql` | `pokedex` | Controles de la carga (después del `09`): todo debe salir OK |

Para empezar de cero: `DROP DATABASE pokedex;` y `DROP ROLE pokedex_app;` (conectado a `postgres`) y repetir.

`04_datos.sql` se genera con `tools/generar_datos.py` desde el dataset oficial de [PokéAPI](https://github.com/PokeAPI/pokeapi) (`data/v2/csv`).

| Documento | Contenido |
|---|---|
| `docs/guia_backend.md` | **Para backend y front:** qué SQL usar en cada pantalla |
| `docs/modelo.md` | Diagrama, relaciones, integridad, índices y normalización |
| `docs/diccionario_datos.md` | Diccionario de datos |
| `docs/decisiones.md` | Decisiones de diseño |
| `docs/reporte_datos.md` | Conteos y juego de referencia de los ataques |

## Ejecutar la aplicación

1. Base de datos creada y cargada (scripts `00` a `05` y `09`, ver arriba).
2. Archivo `.env` en la raíz (copia de `.env.example` con la clave de `pokedex_app`).
3. En VS Code: abrir `PokeDexterityApplication.java` → **Run**. O en la terminal: `.\mvnw.cmd spring-boot:run`.
4. Abrir <http://localhost:8080>.

| Ruta | Pantalla |
|---|---|
| `/pokemon` | Listado con búsqueda por nombre y filtros combinables (región, tipo, género, ataque), paginado |
| `/pokemon?region=kanto&region=johto` | Filtro multirregión: Pokémon de cualquiera de las regiones, una tarjeta por Pokémon |
| `/pokemon?origen=johto` | Solo los Pokémon originarios (introducidos) en Johto |
| `/pokemon/{id}?region=kanto` | Detalle: datos, género, regiones con n.º regional, habilidades, evoluciones y todos los ataques |
| `/pokemon/nuevo` · `/pokemon/{id}/editar` | Formularios con validación del lado del servidor y mensajes junto a los campos |
| `/pokemon/{id}/eliminar` | Confirmación con el nombre del Pokémon; el borrado se envía por POST |
| `/pokemon/coincidencias?region1=kanto&region2=johto` | Pokémon presentes en las dos regiones (`INTERSECT`) |
| `/auditoria` | Registros del trigger de auditoría |
| `/estado` | Estado de la conexión a PostgreSQL |

**Música (opcional):** copiar la carpeta `musica/` en la raíz del proyecto, al lado de `pom.xml`, con archivos `kanto.mp3`, `johto.mp3`, …, `paldea.mp3` y, si se quiere, `general.mp3` (también sirve `.ogg`). La carpeta está en `.gitignore`: los archivos tienen derechos de autor y **no se suben** al repositorio. Si falta la pista de un tema, esa página no muestra el botón. La música nunca empieza sola: el usuario la activa con el botón "♪ Música" y la preferencia se recuerda entre páginas.

**Diseño:** estilo "cuaderno de investigación" (hoja rayada con margen y espiral, fichas con cinta, filtros como nota adhesiva). Tema por defecto: libreta antigua color café. Paletas: Kanto rojo y verde, Johto azul y blanco, Hoenn rojo/azul/verde, Sinnoh Dialga, Unova blanco y gris carbón, Kalos negro y verde claro, Alola Lunala, Galar Calyrex, Paldea Terapagos.

**Temas:** con una sola región elegida, la página toma su paleta (`data-region` + variables CSS en `static/css/app.css`). Con varias o ninguna, se usa el tema general y cada tarjeta muestra sus regiones. El detalle conserva el tema de la región desde la que se abrió solo si el Pokémon pertenece a ella.

### Guion de demostración de la app

| Qué mostrar | Cómo |
|---|---|
| Filtro multirregión sin duplicados | Marcar Kanto y Johto → 258 Pokémon (un JOIN directo daría 409 filas) |
| Validación | "Nuevo Pokémon" → Guardar vacío; o tipo secundario igual al principal; o nombre "Pikachu" |
| Rollback (`@Transactional`) | En "Nuevo Pokémon", completar el formulario y, con las herramientas del navegador (F12), cambiar el `value` de una casilla de región por `999`. Al guardar: el Pokémon y sus tipos ya se habían insertado, la región falla por FK y **no queda nada** (mensaje en pantalla; verificar en pgAdmin) |
| Borrado con auditoría | Detalle → Eliminar → escribir quién elimina → confirmar → ver `/auditoria` |
| Región con dependencias | Desde pgAdmin: bloque 5 de `sql/07_demostraciones.sql` |

## Fases

| Fase | Contenido | Estado |
|---|---|---|
| 0 | Esqueleto del proyecto: Spring Boot, Maven Wrapper, conexión a PostgreSQL con credenciales en `.env`, README | Hecho |
| 1 | Base de datos: 14 tablas en 3FN con restricciones e índices, 3 triggers, carga de los 1.025 Pokémon, 3 vistas, función recursiva, 2 procedimientos, 12 consultas, demostraciones y verificación | Hecho |
| 2 | Backend: listado con filtros combinables (nombre, regiones, originarios, tipo, género, ataque), multirregión sin duplicados, detalle, coincidencias, crear y editar con `@Transactional` y validación, borrado auditado | Hecho |
| 3 | Frontend: estilo cuaderno, paletas por región, fuente Pokemon Gen 4, imágenes de 64×64 con respaldo, música opcional, diseño adaptable a móvil y uso por teclado | Hecho |

## Descripciones de los Pokémon

- **#1 a #898:** entrada oficial de la Pokédex en español, tomada del dataset de PokéAPI (`04_datos.sql`).
- **#899 a #1025** (Hisui y Paldea): el dataset solo las trae en inglés. El equipo las tradujo en `docs/descripciones_traducidas.csv` (texto oficial en inglés + traducción) y se cargan con `sql/09_descripciones.sql`, generado por `tools/generar_descripciones.py`. El archivo CSV es la fuente de esas descripciones: el script actualiza las que estén vacías o hayan cambiado, y se puede ejecutar más de una vez.

## Créditos de recursos externos

| Recurso | Autor / fuente | Uso |
|---|---|---|
| Imágenes de los Pokémon | [PokéAPI sprites](https://github.com/PokeAPI/sprites) | Se cargan por URL (`pokemon.url_imagen`), no se guardan en el repo |
| Fuente "Pokemon Gen 4 Regular" | parallaxish, [FontStruct](https://fontstruct.com/fontstructions/show/1297903/pokemon-gen-4-regular) (FontStruct License) | Títulos, nombres y botones (`static/fonts/`) |
