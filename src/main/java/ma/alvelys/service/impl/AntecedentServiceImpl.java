package ma.alvelys.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.alvelys.domain.Antecedent;
import ma.alvelys.repository.api.AntecedentRepository;
import ma.alvelys.service.api.AntecedentService;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/** Règles métier du catalogue des antécédents médicaux. */
public class AntecedentServiceImpl implements AntecedentService {

    private final AntecedentRepository repository;

    public AntecedentServiceImpl(AntecedentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Le repository des antécédents est obligatoire");
        }
        this.repository = repository;
    }

    @Override
    public List<Antecedent> lister() {
        return repository.findAll();
    }

    @Override
    public List<Antecedent> listerActifs() {
        return repository.findActifs();
    }

    @Override
    public Optional<Antecedent> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }

    @Override
    public Antecedent creer(Antecedent antecedent) {
        if (antecedent == null) {
            throw new ValidationException(Map.of("antecedent", "L'antécédent est obligatoire"));
        }
        antecedent.setId(null);
        valider(antecedent);
        return repository.save(antecedent);
    }

    @Override
    public Antecedent modifier(Antecedent antecedent) {
        if (antecedent == null) {
            throw new ValidationException(Map.of("antecedent", "L'antécédent est obligatoire"));
        }
        if (antecedent.getId() == null) {
            throw new ValidationException(Map.of("id", "Impossible de modifier un antécédent sans identifiant"));
        }
        valider(antecedent);
        if (!repository.update(antecedent)) {
            throw new BusinessException("Antécédent introuvable : n°" + antecedent.getId());
        }
        return antecedent;
    }

    @Override
    public void supprimer(Long id) {
        if (id == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez un antécédent à supprimer"));
        }
        if (!repository.deleteById(id)) {
            throw new BusinessException("Antécédent introuvable : n°" + id);
        }
    }

    private static void valider(Antecedent antecedent) {
        var errors = new LinkedHashMap<String, String>();

        var libelle = antecedent.getLibelle() == null ? "" : antecedent.getLibelle().trim();
        if (libelle.isEmpty()) {
            errors.put("libelle", "Le libellé de l'antécédent est obligatoire");
        } else if (libelle.length() > 150) {
            errors.put("libelle", "Le libellé ne doit pas dépasser 150 caractères");
        }

        var categorie = antecedent.getCategorie() == null ? "" : antecedent.getCategorie().trim();
        if (categorie.length() > 80) {
            errors.put("categorie", "La catégorie ne doit pas dépasser 80 caractères");
        }

        ValidationException.throwIfAny(errors);

        antecedent.setLibelle(libelle);
        antecedent.setCategorie(categorie.isEmpty() ? null : categorie);
    }
}
