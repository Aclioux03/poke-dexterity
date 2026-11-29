package co.edu.unbosque.pokedexterity.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Indica qué pista de música corresponde al tema de la página.
 * Las pistas se llaman como el slug del tema (kanto.mp3, johto.mp3, ...,
 * general.mp3) y viven en la carpeta configurada (por defecto ./musica).
 * Si la pista no existe, la página no muestra el botón de música.
 *
 * Se usa desde Thymeleaf como bean: ${@musica.url(tema)}.
 */
@Service("musica")
public class MusicaService {

    private static final Pattern SLUG_VALIDO = Pattern.compile("^[a-z0-9-]{1,30}$");
    private static final List<String> EXTENSIONES = List.of("mp3", "ogg");

    private final Path carpeta;

    public MusicaService(@Value("${pokedex.musica.carpeta:musica}") String carpeta) {
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
    }

    /** URL de la pista del tema, o null si no hay archivo para ese tema. */
    public String url(String tema) {
        if (tema == null || !SLUG_VALIDO.matcher(tema).matches()) {
            return null;
        }
        for (String extension : EXTENSIONES) {
            String archivo = tema + "." + extension;
            if (Files.isRegularFile(carpeta.resolve(archivo))) {
                return "/musica/" + archivo;
            }
        }
        return null;
    }
}
