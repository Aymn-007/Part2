package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Antecedent;

/** Cas d'utilisation du catalogue des antécédents médicaux (Partie 2). */
public interface AntecedentService {

    List<Antecedent> lister();

    List<Antecedent> listerActifs();

    Optional<Antecedent> trouver(Long id);

    Antecedent creer(Antecedent antecedent);

    Antecedent modifier(Antecedent antecedent);

    void supprimer(Long id);
}
