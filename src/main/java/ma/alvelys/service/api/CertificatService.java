package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Certificat;

/** Cas d'utilisation des certificats médicaux (Partie 2). */
public interface CertificatService {

    List<Certificat> lister();

    List<Certificat> listerParConsultation(Long consultationId);

    Optional<Certificat> trouver(Long id);

    Certificat creer(Certificat certificat);

    Certificat modifier(Certificat certificat);

    void supprimer(Long id);
}
