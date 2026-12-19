package ma.alvelys.domain;

import java.util.Objects;

/**
 * Antécédent médical du catalogue (allergie, maladie chronique, chirurgie…).
 * Table {@code antecedent} de la base ALVÉLYS (Partie 2).
 */
public class Antecedent {

    private Long id;
    private String libelle;
    private String categorie;
    private boolean actif = true;

    public Antecedent() {
    }

    public Antecedent(String libelle, String categorie, boolean actif) {
        this.libelle = libelle;
        this.categorie = categorie;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Antecedent that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return (categorie == null || categorie.isBlank() ? "" : categorie + " — ") + libelle;
    }
}
