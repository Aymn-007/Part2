package ma.alvelys.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Acte réalisé pendant une consultation, avec le prix appliqué au moment des soins.
 *
 * <p>{@code acteCode}, {@code acteLibelle}, {@code patientNom} et {@code dateConsultation}
 * sont des champs de lecture remplis par les jointures du repository.</p>
 */
public class ActeRealise {

    private Long id;
    private Long consultationId;
    private Long acteId;
    private String dent;
    private int quantite = 1;
    private BigDecimal prixApplique;

    // Champs de lecture (jointures)
    private String acteCode;
    private String acteLibelle;
    private String patientNom;
    private LocalDateTime dateConsultation;

    public ActeRealise() {
    }

    public ActeRealise(Long consultationId, Long acteId, String dent, int quantite, BigDecimal prixApplique) {
        this.consultationId = consultationId;
        this.acteId = acteId;
        this.dent = dent;
        this.quantite = quantite;
        this.prixApplique = prixApplique;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public Long getActeId() {
        return acteId;
    }

    public void setActeId(Long acteId) {
        this.acteId = acteId;
    }

    public String getDent() {
        return dent;
    }

    public void setDent(String dent) {
        this.dent = dent;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixApplique() {
        return prixApplique;
    }

    public void setPrixApplique(BigDecimal prixApplique) {
        this.prixApplique = prixApplique;
    }

    public String getActeCode() {
        return acteCode;
    }

    public void setActeCode(String acteCode) {
        this.acteCode = acteCode;
    }

    public String getActeLibelle() {
        return acteLibelle;
    }

    public void setActeLibelle(String acteLibelle) {
        this.acteLibelle = acteLibelle;
    }

    public String getPatientNom() {
        return patientNom;
    }

    public void setPatientNom(String patientNom) {
        this.patientNom = patientNom;
    }

    public LocalDateTime getDateConsultation() {
        return dateConsultation;
    }

    public void setDateConsultation(LocalDateTime dateConsultation) {
        this.dateConsultation = dateConsultation;
    }

    /** Montant de la ligne : prix appliqué × quantité. */
    public BigDecimal getMontant() {
        if (prixApplique == null) return BigDecimal.ZERO;
        return prixApplique.multiply(BigDecimal.valueOf(Math.max(quantite, 0)));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ActeRealise that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ActeRealise{n°" + id + ", consultation=" + consultationId + ", acte=" + acteId
                + ", dent=" + dent + ", quantité=" + quantite + ", prix=" + prixApplique + '}';
    }
}
