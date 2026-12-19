package ma.alvelys.repository.api;

import java.util.List;
import ma.alvelys.domain.Medicament;

/** Contrat d'accès au catalogue des médicaments prescriptibles (Partie 2). */
public interface MedicamentRepository extends CrudRepo<Medicament, Long> {

    List<Medicament> findActifs();

    /** Recherche libre sur le nom, la forme et le dosage. */
    List<Medicament> search(String texte);
}
