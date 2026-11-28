package co.edu.unbosque.pokedexterity.service;

/**
 * Una regla del caso de uso no se cumple (p. ej. tipo secundario igual al
 * principal). El controlador la muestra junto al campo indicado.
 */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
