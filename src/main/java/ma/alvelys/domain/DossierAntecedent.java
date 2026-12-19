package ma.alvelys.domain;

import java.util.Objects;

/**
 * Antécédent rattaché au dossier médical d'un patient.
 *
 * <p>La clé métier est le couple {@code (dossierId, antecedentId)} : un même antécédent
 * ne peut être enregistré qu'une seule fois dans un dossier. Les champs {@code patientId},
 * {@code patientNom}, {@code antecedentLibelle} et {@code antecedentCategorie} sont
 * remplis par les jointures du repository pour l'affichage.</p>
 */
public class DossierAntecedent {

    private Long dossierId;
    private Long antecedentId;
    private NiveauRisque niveauRisque = NiveauRisque.MOYEN;
    private String commentaire;

    // Champs de lecture (jointures)
    private Long patientId;
    private String patientNom;
    private String antecedentLibelle;
    private String antecedentCategorie;

    public DossierAntecedent() {
    }

    public DossierAntecedent(Long dossierId, Long antecedentId, NiveauRisque niveauRisque, String commentaire) {
        this.dossierId = dossierId;
        this.antecedentId = antecedentId;
        this.niveauRisque = niveauRisque;
        this.commentaire = commentaire;
    }

    public Long getDossierId() {
        return dossierId;
    }

    public void setDossierId(Long dossierId) {
        this.dossierId = dossierId;
    }

    public Long getAntecedentId() {
        return antecedentId;
    }

    public void setAntecedentId(Long antecedentId) {
        this.antecedentId = antecedentId;
    }

    public NiveauRisque getNiveauRisque() {
        return niveauRisque;
    }

    public void setNiveauRisque(NiveauRisque niveauRisque) {
        this.niveauRisque = niveauRisque;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientNom() {
        return patientNom;
    }

    public void setPatientNom(String patientNom) {
        this.patientNom = patientNom;
    }

    public String getAntecedentLibelle() {
        return antecedentLibelle;
    }

    public void setAntecedentLibelle(String antecedentLibelle) {
        this.antecedentLibelle = antecedentLibelle;
    }

    public String getAntecedentCategorie() {
        return antecedentCategorie;
    }

    public void setAntecedentCategorie(String antecedentCategorie) {
        this.antecedentCategorie = antecedentCategorie;
    }

    public boolean sameKey(DossierAntecedent other) {
        return other != null
                && Objects.equals(dossierId, other.dossierId)
                && Objects.equals(antecedentId, other.antecedentId);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof DossierAntecedent that)) return false;
        return Objects.equals(dossierId, that.dossierId)
                && Objects.equals(antecedentId, that.antecedentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dossierId, antecedentId);
    }

    @Override
    public String toString() {
        return "DossierAntecedent{dossier=" + dossierId + ", antécédent=" + antecedentId
                + ", risque=" + niveauRisque + '}';
    }
}
