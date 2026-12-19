package ma.alvelys.service.impl;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Medicament;
import ma.alvelys.repository.api.MedicamentRepository;
import ma.alvelys.service.api.MedicamentService;

/** Implémentation du catalogue des médicaments : lecture pour les ordonnances. */
public class MedicamentServiceImpl implements MedicamentService {

    private final MedicamentRepository repository;

    public MedicamentServiceImpl(MedicamentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Le repository des médicaments est obligatoire");
        }
        this.repository = repository;
    }

    @Override
    public List<Medicament> lister() {
        return repository.findAll();
    }

    @Override
    public List<Medicament> listerActifs() {
        return repository.findActifs();
    }

    @Override
    public Optional<Medicament> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }
}
