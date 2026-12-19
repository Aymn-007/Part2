package ma.alvelys.repository.api;

import java.util.List;
import ma.alvelys.domain.Antecedent;

/** Contrat d'accès au catalogue des antécédents médicaux (Partie 2). */
public interface AntecedentRepository extends CrudRepo<Antecedent, Long> {

    List<Antecedent> findActifs();

    List<Antecedent> findByCategorie(String categorie);

    /** Recherche libre sur le libellé et la catégorie. */
    List<Antecedent> search(String texte);
}
