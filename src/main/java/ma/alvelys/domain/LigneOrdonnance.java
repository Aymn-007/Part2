package ma.alvelys.domain;

import java.util.Objects;

/**
 * Ligne d'ordonnance : un médicament avec sa posologie, sa fréquence et sa durée.
 *
 * <p>{@code medicamentNom}, {@code medicamentForme} et {@code medicamentDosage} sont
 * des champs de lecture remplis par la jointure sur le catalogue.</p>
 */
public class LigneOrdonnance {

    private Long id;
    private Long ordonnanceId;
    private Long medicamentId;
    private String posologie;
    private String frequence;
    private String duree;
    private String instructions;

    // Champs de lecture (jointures)
    private String medicamentNom;
    private String medicamentForme;
    private String medicamentDosage;

    public LigneOrdonnance() {
    }

    public LigneOrdonnance(Long ordonnanceId, Long medicamentId, String posologie,
                           String frequence, String duree, String instructions) {
        this.ordonnanceId = ordonnanceId;
        this.medicamentId = medicamentId;
        this.posologie = posologie;
        this.frequence = frequence;
        this.duree = duree;
        this.instructions = instructions;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrdonnanceId() {
        return ordonnanceId;
    }

    public void setOrdonnanceId(Long ordonnanceId) {
        this.ordonnanceId = ordonnanceId;
    }

    public Long getMedicamentId() {
        return medicamentId;
    }

    public void setMedicamentId(Long medicamentId) {
        this.medicamentId = medicamentId;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

    public String getFrequence() {
        return frequence;
    }

    public void setFrequence(String frequence) {
        this.frequence = frequence;
    }

    public String getDuree() {
        return duree;
    }

    public void setDuree(String duree) {
        this.duree = duree;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getMedicamentNom() {
        return medicamentNom;
    }

    public void setMedicamentNom(String medicamentNom) {
        this.medicamentNom = medicamentNom;
    }

    public String getMedicamentForme() {
        return medicamentForme;
    }

    public void setMedicamentForme(String medicamentForme) {
        this.medicamentForme = medicamentForme;
    }

    public String getMedicamentDosage() {
        return medicamentDosage;
    }

    public void setMedicamentDosage(String medicamentDosage) {
        this.medicamentDosage = medicamentDosage;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof LigneOrdonnance that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }

    @Override
    public String toString() {
        return "LigneOrdonnance{n°" + id + ", médicament=" + medicamentId + ", posologie=" + posologie + '}';
    }
}
