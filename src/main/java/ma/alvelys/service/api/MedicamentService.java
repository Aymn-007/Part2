package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Medicament;

/** Cas d'utilisation du catalogue des médicaments prescriptibles (Partie 2). */
public interface MedicamentService {

    List<Medicament> lister();

    List<Medicament> listerActifs();

    Optional<Medicament> trouver(Long id);
}
