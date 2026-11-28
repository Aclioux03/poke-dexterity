package co.edu.unbosque.pokedexterity.service;

import co.edu.unbosque.pokedexterity.model.RegistroAuditoria;
import co.edu.unbosque.pokedexterity.repository.AuditoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuditoriaService {

    private final AuditoriaRepository repositorio;

    public AuditoriaService(AuditoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<RegistroAuditoria> ultimos() {
        return repositorio.ultimos(100);
    }
}
