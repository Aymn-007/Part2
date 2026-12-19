package ma.alvelys.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Consultation d'un patient par un dentiste (Partie 2 — Soins cliniques).
 *
 * <p>Les champs {@code patientNom} et {@code dentisteNom} sont remplis par les jointures
 * du repository : ils servent uniquement à l'affichage et ne sont jamais écrits en base.</p>
 */
public class Consultation {

    private Long id;
    private Long patientId;
    private Long dentisteId;
    private LocalDateTime dateConsultation;
    private StatutConsultation statut;

    // Champs de lecture (issus des jointures patient / utilisateur)
    private String patientNom;
    private String dentisteNom;

    public Consultation() {
    }

    public Consultation(Long patientId, Long dentisteId, LocalDateTime dateConsultation, StatutConsultation statut) {
        this.patientId = patientId;
        this.dentisteId = dentisteId;
        this.dateConsultation = dateConsultation;
        this.statut = statut;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDentisteId() {
        return dentisteId;
    }

    public void setDentisteId(Long dentisteId) {
        this.dentisteId = dentisteId;
    }

    public LocalDateTime getDateConsultation() {
        return dateConsultation;
    }

    public void setDateConsultation(LocalDateTime dateConsultation) {
        this.dateConsultation = dateConsultation;
    }

    public StatutConsultation getStatut() {
        return statut;
    }

    public void setStatut(StatutConsultation statut) {
        this.statut = statut;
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

    public boolean isCloturee() {
        return statut == StatutConsultation.CLOTUREE;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Consultation that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Consultation{n°" + id + ", patient=" + patientId + ", dentiste=" + dentisteId
                + ", date=" + dateConsultation + ", statut=" + statut + '}';
    }
}
