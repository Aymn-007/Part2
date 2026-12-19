package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;

/** Cas d'utilisation de la Partie 2 autour des consultations. */
public interface ConsultationService {

    List<Consultation> lister();

    List<Consultation> listerParPatient(Long patientId);

    List<Consultation> listerParStatut(StatutConsultation statut);

    Optional<Consultation> trouver(Long id);

    /** Crée une consultation après validation (statut BROUILLON et date courante par défaut). */
    Consultation creer(Consultation consultation);

    /** Modifie une consultation existante après validation. */
    Consultation modifier(Consultation consultation);

    /** Supprime une consultation ; échoue si elle n'existe pas. */
    void supprimer(Long id);

    /** Passe une consultation de BROUILLON à CLOTUREE. */
    Consultation cloturer(Long id);
}
