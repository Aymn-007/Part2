package ma.alvelys.repository.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Acte;

/** Contrat de persistance du catalogue des actes (Partie 2). */
public interface ActeRepository extends CrudRepo<Acte, Long> {

    /** Actes encore proposés au cabinet. */
    List<Acte> findActifs();

    /** Recherche un acte par son code métier (CONS, DETA, COMP…). */
    Optional<Acte> findByCode(String code);
}
