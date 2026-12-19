package ma.alvelys.repository.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.LigneOrdonnance;

/** Contrat d'accès aux lignes de prescription d'une ordonnance (Partie 2). */
public interface LigneOrdonnanceRepository {

    List<LigneOrdonnance> findByOrdonnanceId(Long ordonnanceId);

    Optional<LigneOrdonnance> findById(Long id);

    LigneOrdonnance save(LigneOrdonnance ligne);

    boolean update(LigneOrdonnance ligne);

    boolean deleteById(Long id);

    int deleteByOrdonnanceId(Long ordonnanceId);

    int countByOrdonnanceId(Long ordonnanceId);
}
