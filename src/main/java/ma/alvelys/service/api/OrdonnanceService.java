package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.domain.Ordonnance;

/** Cas d'utilisation des ordonnances et de leurs lignes de prescription (Partie 2). */
public interface OrdonnanceService {

    List<Ordonnance> lister();

    List<Ordonnance> listerParConsultation(Long consultationId);

    Optional<Ordonnance> trouver(Long id);

    Ordonnance creer(Ordonnance ordonnance);

    Ordonnance modifier(Ordonnance ordonnance);

    /** Passe une ordonnance de BROUILLON à EMISE (au moins une ligne obligatoire). */
    Ordonnance emettre(Long id);

    void supprimer(Long id);

    List<LigneOrdonnance> listerLignes(Long ordonnanceId);

    LigneOrdonnance ajouterLigne(LigneOrdonnance ligne);

    LigneOrdonnance modifierLigne(LigneOrdonnance ligne);

    void supprimerLigne(Long ligneId);
}
