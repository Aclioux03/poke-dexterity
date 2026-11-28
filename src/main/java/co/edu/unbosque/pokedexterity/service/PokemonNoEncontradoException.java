package co.edu.unbosque.pokedexterity.service;

/** El Pokémon pedido no existe (se muestra la página 404). */
public class PokemonNoEncontradoException extends RuntimeException {

    public PokemonNoEncontradoException(int id) {
        super("No existe un Pokémon con id " + id);
    }
}
