package ma.alvelys.service.impl;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.domain.Ordonnance;
import ma.alvelys.domain.StatutOrdonnance;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.repository.api.LigneOrdonnanceRepository;
import ma.alvelys.repository.api.MedicamentRepository;
import ma.alvelys.repository.api.OrdonnanceRepository;
import ma.alvelys.service.api.OrdonnanceService;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Règles métier des ordonnances :
 * <ul>
 *   <li>la consultation doit exister et le dentiste être renseigné ;</li>
 *   <li>une ordonnance est créée en BROUILLON ;</li>
 *   <li>seul un brouillon peut être modifié, complété ou supprimé ;</li>
 *   <li>l'émission exige au moins une ligne de prescription.</li>
 * </ul>
 */
public class OrdonnanceServiceImpl implements OrdonnanceService {

    private final OrdonnanceRepository repository;
    private final LigneOrdonnanceRepository ligneRepository;
    private final ConsultationRepository consultationRepository;
    private final MedicamentRepository medicamentRepository;

    public OrdonnanceServiceImpl(OrdonnanceRepository repository,
                                 LigneOrdonnanceRepository ligneRepository,
                                 ConsultationRepository consultationRepository,
                                 MedicamentRepository medicamentRepository) {
        if (repository == null || ligneRepository == null
                || consultationRepository == null || medicamentRepository == null) {
            throw new IllegalArgumentException("Les repositories sont obligatoires");
        }
        this.repository = repository;
        this.ligneRepository = ligneRepository;
        this.consultationRepository = consultationRepository;
        this.medicamentRepository = medicamentRepository;
    }

    @Override
    public List<Ordonnance> lister() {
        return repository.findAll();
    }

    @Override
    public List<Ordonnance> listerParConsultation(Long consultationId) {
        return repository.findByConsultationId(consultationId);
    }

    @Override
    public Optional<Ordonnance> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }

    @Override
    public Ordonnance creer(Ordonnance ordonnance) {
        if (ordonnance == null) {
            throw new ValidationException(Map.of("ordonnance", "L'ordonnance est obligatoire"));
        }
        ordonnance.setId(null);
        ordonnance.setStatut(StatutOrdonnance.BROUILLON);
        validerEntete(ordonnance);
        if (ordonnance.getDateEmission() == null) {
            ordonnance.setDateEmission(LocalDateTime.now());
        }
        return repository.save(ordonnance);
    }

    @Override
    public Ordonnance modifier(Ordonnance ordonnance) {
        if (ordonnance == null || ordonnance.getId() == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez l'ordonnance à modifier"));
        }
        var existante = repository.findById(ordonnance.getId())
                .orElseThrow(() -> new BusinessException("Ordonnance introuvable : n°" + ordonnance.getId()));
        if (!existante.isBrouillon()) {
            throw new BusinessException("Une ordonnance émise ne peut plus être modifiée");
        }
        ordonnance.setStatut(StatutOrdonnance.BROUILLON);
        validerEntete(ordonnance);
        if (!repository.update(ordonnance)) {
            throw new BusinessException("Ordonnance introuvable : n°" + ordonnance.getId());
        }
        return repository.findById(ordonnance.getId()).orElse(ordonnance);
    }

    @Override
    public Ordonnance emettre(Long id) {
        if (id == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez l'ordonnance à émettre"));
        }
        var ordonnance = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Ordonnance introuvable : n°" + id));
        if (!ordonnance.isBrouillon()) {
            throw new BusinessException("Cette ordonnance est déjà émise");
        }
        if (ligneRepository.countByOrdonnanceId(id) == 0) {
            throw new BusinessException("Ajoutez au moins un médicament avant d'émettre l'ordonnance");
        }
        ordonnance.setStatut(StatutOrdonnance.EMISE);
        ordonnance.setDateEmission(LocalDateTime.now());
        if (!repository.update(ordonnance)) {
            throw new BusinessException("Ordonnance introuvable : n°" + id);
        }
        return repository.findById(id).orElse(ordonnance);
    }

    @Override
    public void supprimer(Long id) {
        if (id == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez une ordonnance à supprimer"));
        }
        var ordonnance = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Ordonnance introuvable : n°" + id));
        if (!ordonnance.isBrouillon()) {
            throw new BusinessException("Une ordonnance émise ne peut pas être supprimée");
        }
        ligneRepository.deleteByOrdonnanceId(id);
        if (!repository.deleteById(id)) {
            throw new BusinessException("Ordonnance introuvable : n°" + id);
        }
    }

    @Override
    public List<LigneOrdonnance> listerLignes(Long ordonnanceId) {
        return ligneRepository.findByOrdonnanceId(ordonnanceId);
    }

    @Override
    public LigneOrdonnance ajouterLigne(LigneOrdonnance ligne) {
        if (ligne == null) {
            throw new ValidationException(Map.of("ligne", "La ligne de prescription est obligatoire"));
        }
        var ordonnance = ordonnanceBrouillon(ligne.getOrdonnanceId());
        ligne.setId(null);
        validerLigne(ligne, ordonnance);
        return ligneRepository.save(ligne);
    }

    @Override
    public LigneOrdonnance modifierLigne(LigneOrdonnance ligne) {
        if (ligne == null || ligne.getId() == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez une ligne de prescription à modifier"));
        }
        var existante = ligneRepository.findById(ligne.getId())
                .orElseThrow(() -> new BusinessException("Ligne d'ordonnance introuvable : n°" + ligne.getId()));
        var ordonnance = ordonnanceBrouillon(existante.getOrdonnanceId());
        ligne.setOrdonnanceId(ordonnance.getId());
        validerLigne(ligne, ordonnance);
        if (!ligneRepository.update(ligne)) {
            throw new BusinessException("Ligne d'ordonnance introuvable : n°" + ligne.getId());
        }
        return ligneRepository.findById(ligne.getId()).orElse(ligne);
    }

    @Override
    public void supprimerLigne(Long ligneId) {
        if (ligneId == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez une ligne de prescription à supprimer"));
        }
        var existante = ligneRepository.findById(ligneId)
                .orElseThrow(() -> new BusinessException("Ligne d'ordonnance introuvable : n°" + ligneId));
        ordonnanceBrouillon(existante.getOrdonnanceId());
        if (!ligneRepository.deleteById(ligneId)) {
            throw new BusinessException("Ligne d'ordonnance introuvable : n°" + ligneId);
        }
    }

    // ------------------------------------------------------------------ validation

    private void validerEntete(Ordonnance ordonnance) {
        var errors = new LinkedHashMap<String, String>();

        if (ordonnance.getConsultationId() == null || ordonnance.getConsultationId() <= 0) {
            errors.put("consultationId", "L'identifiant de la consultation doit être un nombre positif");
        }
        if (ordonnance.getDentisteId() == null || ordonnance.getDentisteId() <= 0) {
            errors.put("dentisteId", "L'identifiant du dentiste doit être un nombre positif");
        }
        ValidationException.throwIfAny(errors);

        consultationRepository.findById(ordonnance.getConsultationId())
                .orElseThrow(() -> new BusinessException(
                        "Consultation introuvable : n°" + ordonnance.getConsultationId()));

        var recommandations = ordonnance.getRecommandations();
        ordonnance.setRecommandations(recommandations == null || recommandations.isBlank()
                ? null : recommandations.trim());
    }

    private void validerLigne(LigneOrdonnance ligne, Ordonnance ordonnance) {
        var errors = new LinkedHashMap<String, String>();

        if (ligne.getMedicamentId() == null || ligne.getMedicamentId() <= 0) {
            errors.put("medicamentId", "Choisissez un médicament dans le catalogue");
        }
        var posologie = ligne.getPosologie() == null ? "" : ligne.getPosologie().trim();
        if (posologie.isEmpty()) {
            errors.put("posologie", "La posologie est obligatoire");
        } else if (posologie.length() > 255) {
            errors.put("posologie", "La posologie ne doit pas dépasser 255 caractères");
        }
        var frequence = ligne.getFrequence() == null ? "" : ligne.getFrequence().trim();
        if (frequence.length() > 100) {
            errors.put("frequence", "La fréquence ne doit pas dépasser 100 caractères");
        }
        var duree = ligne.getDuree() == null ? "" : ligne.getDuree().trim();
        if (duree.length() > 100) {
            errors.put("duree", "La durée ne doit pas dépasser 100 caractères");
        }
        ValidationException.throwIfAny(errors);

        if (!ordonnance.isBrouillon()) {
            throw new BusinessException("Une ordonnance émise ne peut plus être modifiée");
        }

        var medicament = medicamentRepository.findById(ligne.getMedicamentId())
                .orElseThrow(() -> new BusinessException(
                        "Médicament introuvable : n°" + ligne.getMedicamentId()));
        if (!medicament.isActif()) {
            throw new BusinessException("Le médicament « " + medicament.getNom() + " » n'est plus actif");
        }

        ligne.setPosologie(posologie);
        ligne.setFrequence(frequence.isEmpty() ? null : frequence);
        ligne.setDuree(duree.isEmpty() ? null : duree);
        var instructions = ligne.getInstructions();
        ligne.setInstructions(instructions == null || instructions.isBlank() ? null : instructions.trim());
    }

    private Ordonnance ordonnanceBrouillon(Long ordonnanceId) {
        if (ordonnanceId == null) {
            throw new ValidationException(Map.of("ordonnanceId", "L'ordonnance est obligatoire"));
        }
        var ordonnance = repository.findById(ordonnanceId)
                .orElseThrow(() -> new BusinessException("Ordonnance introuvable : n°" + ordonnanceId));
        if (!ordonnance.isBrouillon()) {
            throw new BusinessException("Une ordonnance émise ne peut plus être modifiée");
        }
        return ordonnance;
    }
}
