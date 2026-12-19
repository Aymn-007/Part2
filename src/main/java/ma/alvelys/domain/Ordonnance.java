package ma.alvelys.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Ordonnance rattachée à une consultation.
 *
 * <p>{@code patientNom}, {@code dentisteNom} et {@code dateConsultation} sont des champs
 * de lecture remplis par les jointures du repository.</p>
 */
public class Ordonnance {

    private Long id;
    private Long consultationId;
    private Long dentisteId;
    private LocalDateTime dateEmission;
    private StatutOrdonnance statut = StatutOrdonnance.BROUILLON;
    private String recommandations;

    // Champs de lecture (jointures)
    private String patientNom;
    private String dentisteNom;
    private LocalDateTime dateConsultation;

    public Ordonnance() {
    }

    public Ordonnance(Long consultationId, Long dentisteId, LocalDateTime dateEmission,
                      StatutOrdonnance statut, String recommandations) {
        this.consultationId = consultationId;
        this.dentisteId = dentisteId;
        this.dateEmission = dateEmission;
        this.statut = statut;
        this.recommandations = recommandations;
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

    public Long getDentisteId() {
        return dentisteId;
    }

    public void setDentisteId(Long dentisteId) {
        this.dentisteId = dentisteId;
    }

    public LocalDateTime getDateEmission() {
        return dateEmission;
    }

    public void setDateEmission(LocalDateTime dateEmission) {
        this.dateEmission = dateEmission;
    }

    public StatutOrdonnance getStatut() {
        return statut;
    }

    public void setStatut(StatutOrdonnance statut) {
        this.statut = statut;
    }

    public String getRecommandations() {
        return recommandations;
    }

    public void setRecommandations(String recommandations) {
        this.recommandations = recommandations;
    }

    public String getPatientNom() {
        return patientNom;
    }

    public void setPatientNom(String patientNom) {
        this.patientNom = patientNom;
    }

    public String getDentisteNom() {
        return dentisteNom;
    }

    public void setDentisteNom(String dentisteNom) {
        this.dentisteNom = dentisteNom;
    }

    public LocalDateTime getDateConsultation() {
        return dateConsultation;
    }

    public void setDateConsultation(LocalDateTime dateConsultation) {
        this.dateConsultation = dateConsultation;
    }

    public boolean isBrouillon() {
        return statut == StatutOrdonnance.BROUILLON;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Ordonnance that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Ordonnance{n°" + id + ", consultation=" + consultationId + ", statut=" + statut + '}';
    }
}
