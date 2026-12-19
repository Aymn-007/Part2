package ma.alvelys.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Certificat médical (arrêt de travail, certificat de soins…).
 *
 * <p>{@code patientNom}, {@code dentisteNom} et {@code dateConsultation} sont des champs
 * de lecture remplis par les jointures du repository.</p>
 */
public class Certificat {

    private Long id;
    private Long consultationId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String motif;
    private LocalDate dateEmission;

    // Champs de lecture (jointures)
    private String patientNom;
    private String dentisteNom;
    private LocalDateTime dateConsultation;

    public Certificat() {
    }

    public Certificat(Long consultationId, LocalDate dateDebut, LocalDate dateFin,
                      String motif, LocalDate dateEmission) {
        this.consultationId = consultationId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.motif = motif;
        this.dateEmission = dateEmission;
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

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public void setDateEmission(LocalDate dateEmission) {
        this.dateEmission = dateEmission;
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

    /** Nombre de jours couverts par l'arrêt (inclusif), ou 0 si les dates sont absentes. */
    public long getDureeJours() {
        if (dateDebut == null || dateFin == null) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Certificat that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Certificat{n°" + id + ", consultation=" + consultationId
                + ", du " + dateDebut + " au " + dateFin + '}';
    }
}
