package ma.alvelys.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Acte dentaire du catalogue (détartrage, composite, extraction…). */
public class Acte {

    private Long id;
    private String code;
    private String libelle;
    private BigDecimal prixReference;
    private boolean actif = true;

    public Acte() {
    }

    public Acte(String code, String libelle, BigDecimal prixReference, boolean actif) {
        this.code = code;
        this.libelle = libelle;
        this.prixReference = prixReference;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public BigDecimal getPrixReference() {
        return prixReference;
    }

    public void setPrixReference(BigDecimal prixReference) {
        this.prixReference = prixReference;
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
        if (!(other instanceof Acte that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return code + " — " + libelle + " (" + prixReference + " MAD)";
    }
}
