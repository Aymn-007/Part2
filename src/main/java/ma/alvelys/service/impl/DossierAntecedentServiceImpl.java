package ma.alvelys.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.alvelys.domain.DossierAntecedent;
import ma.alvelys.domain.NiveauRisque;
import ma.alvelys.repository.api.AntecedentRepository;
import ma.alvelys.repository.api.DossierAntecedentRepository;
import ma.alvelys.service.api.DossierAntecedentService;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Règles métier des antécédents rattachés aux dossiers médicaux :
 * <ul>
 *   <li>le patient doit posséder un dossier médical (Partie 1) ;</li>
 *   <li>l'antécédent doit exister et être actif pour une nouvelle affectation ;</li>
 *   <li>un antécédent n'est enregistré qu'une seule fois par dossier.</li>
 * </ul>
 */
public class DossierAntecedentServiceImpl implements DossierAntecedentService {

    private final DossierAntecedentRepository repository;
    private final AntecedentRepository antecedentRepository;

    public DossierAntecedentServiceImpl(DossierAntecedentRepository repository,
                                        AntecedentRepository antecedentRepository) {
        if (repository == null || antecedentRepository == null) {
            throw new IllegalArgumentException("Les repositories sont obligatoires");
        }
        this.repository = repository;
        this.antecedentRepository = antecedentRepository;
    }

    @Override
    public List<DossierAntecedent> listerParPatient(Long patientId) {
        return repository.findByPatientId(patientId);
    }

    @Override
    public List<DossierAntecedent> listerParDossier(Long dossierId) {
        return repository.findByDossierId(dossierId);
    }

    @Override
    public Optional<DossierAntecedent> trouver(Long dossierId, Long antecedentId) {
        if (dossierId == null || antecedentId == null) return Optional.empty();
        return repository.findByIds(dossierId, antecedentId);
    }

    @Override
    public DossierAntecedent affecterPourPatient(DossierAntecedent dossierAntecedent) {
        if (dossierAntecedent == null) {
            throw new ValidationException(Map.of("dossierAntecedent", "L'antécédent est obligatoire"));
        }

        var errors = new LinkedHashMap<String, String>();
        if (dossierAntecedent.getPatientId() == null || dossierAntecedent.getPatientId() <= 0) {
            errors.put("patientId", "L'identifiant du patient doit être un nombre positif");
        }
        if (dossierAntecedent.getAntecedentId() == null || dossierAntecedent.getAntecedentId() <= 0) {
            errors.put("antecedentId", "Choisissez un antécédent dans le catalogue");
        }
        ValidationException.throwIfAny(errors);

        var dossierId = repository.findDossierIdByPatientId(dossierAntecedent.getPatientId())
                .orElseThrow(() -> new BusinessException(
                        "Aucun dossier médical n'est associé au patient n°" + dossierAntecedent.getPatientId()));
        dossierAntecedent.setDossierId(dossierId);

        var antecedent = antecedentRepository.findById(dossierAntecedent.getAntecedentId())
                .orElseThrow(() -> new BusinessException(
                        "Antécédent introuvable : n°" + dossierAntecedent.getAntecedentId()));
        if (!antecedent.isActif()) {
            throw new BusinessException("L'antécédent « " + antecedent.getLibelle() + " » n'est plus actif");
        }

        normaliser(dossierAntecedent);
        return repository.save(dossierAntecedent);
    }

    @Override
    public DossierAntecedent modifier(DossierAntecedent dossierAntecedent) {
        if (dossierAntecedent == null) {
            throw new ValidationException(Map.of("dossierAntecedent", "L'antécédent est obligatoire"));
        }
        if (dossierAntecedent.getDossierId() == null || dossierAntecedent.getAntecedentId() == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez l'antécédent à modifier"));
        }
        normaliser(dossierAntecedent);
        if (!repository.update(dossierAntecedent)) {
            throw new BusinessException("Antécédent du patient introuvable");
        }
        return dossierAntecedent;
    }

    @Override
    public void retirer(Long dossierId, Long antecedentId) {
        if (dossierId == null || antecedentId == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez l'antécédent à retirer"));
        }
        if (!repository.deleteByIds(dossierId, antecedentId)) {
            throw new BusinessException("Antécédent du patient introuvable");
        }
    }

    @Override
    public Optional<Long> dossierDuPatient(Long patientId) {
        if (patientId == null) return Optional.empty();
        return repository.findDossierIdByPatientId(patientId);
    }

    private static void normaliser(DossierAntecedent dossierAntecedent) {
        if (dossierAntecedent.getNiveauRisque() == null) {
            dossierAntecedent.setNiveauRisque(NiveauRisque.MOYEN);
        }
        var commentaire = dossierAntecedent.getCommentaire();
        dossierAntecedent.setCommentaire(commentaire == null || commentaire.isBlank() ? null : commentaire.trim());
    }
}
