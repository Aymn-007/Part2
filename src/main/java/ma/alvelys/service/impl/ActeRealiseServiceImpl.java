package ma.alvelys.service.impl;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.alvelys.domain.ActeRealise;
import ma.alvelys.repository.api.ActeRealiseRepository;
import ma.alvelys.repository.api.ActeRepository;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.service.api.ActeRealiseService;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Règles métier des actes réalisés :
 * <ul>
 *   <li>la consultation et l'acte doivent exister ;</li>
 *   <li>on ne modifie pas les actes d'une consultation clôturée ;</li>
 *   <li>l'acte doit être actif et la quantité strictement positive ;</li>
 *   <li>le prix appliqué est celui de l'acte si l'utilisateur n'en saisit pas.</li>
 * </ul>
 */
public class ActeRealiseServiceImpl implements ActeRealiseService {

    private final ActeRealiseRepository repository;
    private final ConsultationRepository consultationRepository;
    private final ActeRepository acteRepository;

    public ActeRealiseServiceImpl(ActeRealiseRepository repository,
                                  ConsultationRepository consultationRepository,
                                  ActeRepository acteRepository) {
        if (repository == null || consultationRepository == null || acteRepository == null) {
            throw new IllegalArgumentException("Les repositories sont obligatoires");
        }
        this.repository = repository;
        this.consultationRepository = consultationRepository;
        this.acteRepository = acteRepository;
    }

    @Override
    public List<ActeRealise> lister() {
        return repository.findAll();
    }

    @Override
    public List<ActeRealise> listerParConsultation(Long consultationId) {
        return repository.findByConsultationId(consultationId);
    }

    @Override
    public Optional<ActeRealise> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }

    @Override
    public ActeRealise ajouter(ActeRealise acteRealise) {
        if (acteRealise == null) {
            throw new ValidationException(Map.of("acteRealise", "L'acte réalisé est obligatoire"));
        }
        acteRealise.setId(null);
        valider(acteRealise);
        return repository.save(acteRealise);
    }

    @Override
    public ActeRealise modifier(ActeRealise acteRealise) {
        if (acteRealise == null) {
            throw new ValidationException(Map.of("acteRealise", "L'acte réalisé est obligatoire"));
        }
        if (acteRealise.getId() == null) {
            throw new ValidationException(Map.of("id", "Impossible de modifier un acte réalisé sans identifiant"));
        }
        valider(acteRealise);
        if (!repository.update(acteRealise)) {
            throw new BusinessException("Acte réalisé introuvable : n°" + acteRealise.getId());
        }
        return acteRealise;
    }

    @Override
    public void supprimer(Long id) {
        if (id == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez un acte réalisé à supprimer"));
        }
        if (!repository.deleteById(id)) {
            throw new BusinessException("Acte réalisé introuvable : n°" + id);
        }
    }

    @Override
    public BigDecimal total(Long consultationId) {
        if (consultationId == null) return BigDecimal.ZERO;
        return repository.findByConsultationId(consultationId).stream()
                .map(ActeRealise::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void valider(ActeRealise acteRealise) {
        var errors = new LinkedHashMap<String, String>();

        if (acteRealise.getConsultationId() == null || acteRealise.getConsultationId() <= 0) {
            errors.put("consultationId", "L'identifiant de la consultation doit être un nombre positif");
        }
        if (acteRealise.getActeId() == null || acteRealise.getActeId() <= 0) {
            errors.put("acteId", "Choisissez un acte dans le catalogue");
        }
        if (acteRealise.getQuantite() <= 0) {
            errors.put("quantite", "La quantité doit être supérieure à zéro");
        }
        if (acteRealise.getPrixApplique() != null && acteRealise.getPrixApplique().signum() < 0) {
            errors.put("prixApplique", "Le prix appliqué ne peut pas être négatif");
        }
        if (acteRealise.getDent() != null && acteRealise.getDent().length() > 10) {
            errors.put("dent", "La dent ne doit pas dépasser 10 caractères");
        }
        ValidationException.throwIfAny(errors);

        var consultation = consultationRepository.findById(acteRealise.getConsultationId())
                .orElseThrow(() -> new BusinessException(
                        "Consultation introuvable : n°" + acteRealise.getConsultationId()));
        if (consultation.isCloturee()) {
            throw new BusinessException("Impossible de modifier les actes d'une consultation clôturée");
        }

        var acte = acteRepository.findById(acteRealise.getActeId())
                .orElseThrow(() -> new BusinessException("Acte introuvable : n°" + acteRealise.getActeId()));
        if (!acte.isActif()) {
            throw new BusinessException("L'acte « " + acte.getLibelle() + " » n'est plus proposé");
        }

        if (acteRealise.getPrixApplique() == null) {
            acteRealise.setPrixApplique(acte.getPrixReference());
        }
        if (acteRealise.getPrixApplique() == null) {
            throw new BusinessException("Aucun prix n'est défini pour l'acte « " + acte.getLibelle() + " »");
        }
        var dent = acteRealise.getDent();
        acteRealise.setDent(dent == null || dent.isBlank() ? null : dent.trim());
    }
}
