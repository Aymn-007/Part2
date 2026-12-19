package ma.alvelys.service.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.ActeRealise;

/** Cas d'utilisation des actes réalisés pendant une consultation (Partie 2). */
public interface ActeRealiseService {

    List<ActeRealise> lister();

    List<ActeRealise> listerParConsultation(Long consultationId);

    Optional<ActeRealise> trouver(Long id);

    /** Ajoute un acte réalisé ; le prix de référence de l'acte est utilisé si aucun prix n'est saisi. */
    ActeRealise ajouter(ActeRealise acteRealise);

    ActeRealise modifier(ActeRealise acteRealise);

    void supprimer(Long id);

    /** Somme des montants (prix × quantité) des actes d'une consultation. */
    BigDecimal total(Long consultationId);
}
