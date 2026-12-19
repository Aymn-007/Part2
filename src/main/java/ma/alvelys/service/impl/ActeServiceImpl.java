package ma.alvelys.service.impl;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Acte;
import ma.alvelys.repository.api.ActeRepository;
import ma.alvelys.service.api.ActeService;

/** Implémentation du catalogue des actes : lecture seule pour le formulaire des actes réalisés. */
public class ActeServiceImpl implements ActeService {

    private final ActeRepository repository;

    public ActeServiceImpl(ActeRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Le repository des actes est obligatoire");
        }
        this.repository = repository;
    }

    @Override
    public List<Acte> listerActifs() {
        return repository.findActifs();
    }

    @Override
    public Optional<Acte> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }
}
