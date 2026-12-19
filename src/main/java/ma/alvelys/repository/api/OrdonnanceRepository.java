package ma.alvelys.repository.api;

import java.util.List;
import ma.alvelys.domain.Ordonnance;

/** Contrat d'accès aux ordonnances (Partie 2). */
public interface OrdonnanceRepository extends CrudRepo<Ordonnance, Long> {

    List<Ordonnance> findByConsultationId(Long consultationId);

    List<Ordonnance> findByStatut(ma.alvelys.domain.StatutOrdonnance statut);
}
