package ma.alvelys.domain;

/** Niveau de risque associé à un antécédent dans le dossier médical d'un patient. */
public enum NiveauRisque {

    FAIBLE("Faible"),
    MOYEN("Moyen"),
    ELEVE("Élevé");

    private final String libelle;

    NiveauRisque(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
