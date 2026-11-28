package co.edu.unbosque.pokedexterity.controller;

import co.edu.unbosque.pokedexterity.service.PokemonNoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Errores que no se manejan en el propio controlador. */
@ControllerAdvice
public class ManejadorErrores {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler({PokemonNoEncontradoException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(Exception e, Model model) {
        model.addAttribute("titulo", "No encontrado");
        model.addAttribute("mensaje", e instanceof PokemonNoEncontradoException
                ? e.getMessage() : "La dirección no es válida.");
        model.addAttribute("tema", "general");
        return "error-pagina";
    }

    /** No se pudo abrir la conexión (PostgreSQL apagado, .env ausente o clave incorrecta). */
    @ExceptionHandler(CannotCreateTransactionException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String sinConexion(CannotCreateTransactionException e, Model model) {
        LOG.error("No se pudo conectar a PostgreSQL", e);
        Throwable causa = e.getMostSpecificCause();
        model.addAttribute("titulo", "No se pudo conectar a la base de datos");
        model.addAttribute("mensaje", "Revise que PostgreSQL esté encendido y que el archivo .env (junto a pom.xml) "
                + "tenga DB_URL, DB_USER y DB_PASSWORD correctos. Detalle: " + causa.getMessage());
        model.addAttribute("tema", "general");
        return "error-pagina";
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String errorBaseDatos(DataAccessException e, Model model) {
        LOG.error("Error de base de datos", e);
        model.addAttribute("titulo", "Error de base de datos");
        model.addAttribute("mensaje", e.getMostSpecificCause().getMessage());
        model.addAttribute("tema", "general");
        return "error-pagina";
    }
}
