package ma.alvelys.repository.api;

import java.util.List;
import ma.alvelys.domain.ActeRealise;

/** Contrat de persistance des actes réalisés pendant une consultation (Partie 2). */
public interface ActeRealiseRepository extends CrudRepo<ActeRealise, Long> {

    /** Actes réalisés pour une consultation donnée. */
    List<ActeRealise> findByConsultationId(Long consultationId);
}
