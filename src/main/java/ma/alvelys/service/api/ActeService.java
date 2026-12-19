package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Acte;

/** Lecture du catalogue des actes (Partie 2). */
public interface ActeService {

    /** Actes actifs, triés par libellé, proposés dans le formulaire. */
    List<Acte> listerActifs();

    Optional<Acte> trouver(Long id);
}
