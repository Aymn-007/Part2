package ma.alvelys.repository.api;

import java.util.List;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;

/** Contrat de persistance des consultations (Partie 2). */
public interface ConsultationRepository extends CrudRepo<Consultation, Long> {

    /** Consultations d'un patient, les plus récentes d'abord. */
    List<Consultation> findByPatientId(Long patientId);

    /** Consultations ayant un statut donné (BROUILLON ou CLOTUREE). */
    List<Consultation> findByStatut(StatutConsultation statut);
}
