package ma.alvelys.repository.api;

import java.util.List;
import java.util.Optional;

/**
 * Contrat CRUD générique partagé par tous les repositories.
 *
 * @param <T> entité du domaine
 * @param <I> type de l'identifiant
 */
public interface CrudRepo<T, I> {
    List<T> findAll();
    Optional<T> findById(I id);
    T save(T entity);            // INSERT, retourne l'entité avec son id généré
    boolean update(T entity);    // UPDATE, true si une ligne a été modifiée
    boolean deleteById(I id);    // DELETE, true si une ligne a été supprimée
}
