package co.edu.unbosque.pokedexterity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * Sirve los archivos de la carpeta de música (fuera del classpath y fuera del
 * repositorio: está en .gitignore) en la ruta /musica/**.
 */
@Configuration
public class MusicaConfig implements WebMvcConfigurer {

    private final Path carpeta;

    public MusicaConfig(@Value("${pokedex.musica.carpeta:musica}") String carpeta) {
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/musica/**")
                .addResourceLocations(carpeta.toUri().toString());
    }
}
