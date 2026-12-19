package ma.alvelys.service.impl;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.service.api.ConsultationService;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Règles métier de la Partie 2 : validation des saisies et transitions de statut.
 * <p>Aucune dépendance à JavaFX ni au SQL : la classe est testable avec un faux repository.</p>
 */
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository repository;

    public ConsultationServiceImpl(ConsultationRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Le repository des consultations est obligatoire");
        }
        this.repository = repository;
    }

    @Override
    public List<Consultation> lister() {
        return repository.findAll();
    }

    @Override
    public List<Consultation> listerParPatient(Long patientId) {
        return repository.findByPatientId(patientId);
    }

    @Override
    public List<Consultation> listerParStatut(StatutConsultation statut) {
        return repository.findByStatut(statut);
    }

    @Override
    public Optional<Consultation> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }

    @Override
    public Consultation creer(Consultation consultation) {
        if (consultation == null) {
            throw new ValidationException(Map.of("consultation", "La consultation est obligatoire"));
        }
        consultation.setId(null);
        if (consultation.getDateConsultation() == null) {
            consultation.setDateConsultation(LocalDateTime.now());
        }
        if (consultation.getStatut() == null) {
            consultation.setStatut(StatutConsultation.BROUILLON);
        }
        valider(consultation);
        return repository.save(consultation);
    }

    @Override
    public Consultation modifier(Consultation consultation) {
        if (consultation == null) {
            throw new ValidationException(Map.of("consultation", "La consultation est obligatoire"));
        }
        if (consultation.getId() == null) {
            throw new ValidationException(Map.of("id", "Impossible de modifier une consultation sans identifiant"));
        }
        valider(consultation);
        if (!repository.update(consultation)) {
            throw new BusinessException("Consultation introuvable : n°" + consultation.getId());
        }
        return consultation;
    }

    @Override
    public void supprimer(Long id) {
        if (id == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez une consultation à supprimer"));
        }
        if (!repository.deleteById(id)) {
            throw new BusinessException("Consultation introuvable : n°" + id);
        }
    }

    @Override
    public Consultation cloturer(Long id) {
        var consultation = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Consultation introuvable : n°" + id));
        if (consultation.isCloturee()) {
            throw new BusinessException("La consultation n°" + id + " est déjà clôturée");
        }
        consultation.setStatut(StatutConsultation.CLOTUREE);
        if (!repository.update(consultation)) {
            throw new BusinessException("Impossible de clôturer la consultation n°" + id);
        }
        return consultation;
    }

    /** Vérifie les champs obligatoires et les valeurs métier. */
    private void valider(Consultation consultation) {
        var errors = new LinkedHashMap<String, String>();

        if (consultation.getPatientId() == null || consultation.getPatientId() <= 0) {
            errors.put("patientId", "L'identifiant du patient doit être un nombre positif");
        }
        if (consultation.getDentisteId() == null || consultation.getDentisteId() <= 0) {
            errors.put("dentisteId", "L'identifiant du dentiste doit être un nombre positif");
        }
        if (consultation.getDateConsultation() == null) {
            errors.put("dateConsultation", "La date de la consultation est obligatoire");
        }
        if (consultation.getStatut() == null) {
            errors.put("statut", "Le statut de la consultation est obligatoire");
        }

        ValidationException.throwIfAny(errors);
    }
}
