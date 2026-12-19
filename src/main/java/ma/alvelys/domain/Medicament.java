package ma.alvelys.domain;

import java.util.Objects;

/** Médicament du catalogue prescriptible (table {@code medicament}). */
public class Medicament {

    private Long id;
    private String nom;
    private String forme;
    private String dosageReference;
    private boolean actif = true;

    public Medicament() {
    }

    public Medicament(String nom, String forme, String dosageReference, boolean actif) {
        this.nom = nom;
        this.forme = forme;
        this.dosageReference = dosageReference;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getForme() {
        return forme;
    }

    public void setForme(String forme) {
        this.forme = forme;
    }

    public String getDosageReference() {
        return dosageReference;
    }

    public void setDosageReference(String dosageReference) {
        this.dosageReference = dosageReference;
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
        if (!(other instanceof Medicament that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        var details = new StringBuilder(nom == null ? "" : nom);
        if (forme != null && !forme.isBlank()) details.append(" — ").append(forme);
        if (dosageReference != null && !dosageReference.isBlank()) details.append(" (").append(dosageReference).append(')');
        return details.toString();
    }
}
