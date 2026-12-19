package ma.alvelys.domain;

/** Cycle de vie d'une ordonnance. */
public enum StatutOrdonnance {

    BROUILLON("Brouillon"),
    EMISE("Émise");

    private final String libelle;

    StatutOrdonnance(String libelle) {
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
