package co.edu.unbosque.pokedexterity.service;

import co.edu.unbosque.pokedexterity.model.ItemCatalogo;
import co.edu.unbosque.pokedexterity.repository.CatalogoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final CatalogoRepository repositorio;

    public CatalogoService(CatalogoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<ItemCatalogo> regiones() {
        return repositorio.regiones();
    }

    public List<ItemCatalogo> tipos() {
        return repositorio.tipos();
    }

    public List<ItemCatalogo> generos() {
        return repositorio.generos();
    }

    public List<ItemCatalogo> ataques() {
        return repositorio.ataques();
    }
}
