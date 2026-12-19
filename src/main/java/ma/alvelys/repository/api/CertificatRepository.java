package ma.alvelys.repository.api;

import java.util.List;
import ma.alvelys.domain.Certificat;

/** Contrat d'accès aux certificats médicaux (Partie 2). */
public interface CertificatRepository extends CrudRepo<Certificat, Long> {

    List<Certificat> findByConsultationId(Long consultationId);
}
