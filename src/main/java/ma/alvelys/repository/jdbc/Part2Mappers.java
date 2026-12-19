package ma.alvelys.repository.jdbc;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import ma.alvelys.domain.Acte;
import ma.alvelys.domain.ActeRealise;
import ma.alvelys.domain.Antecedent;
import ma.alvelys.domain.Certificat;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.DossierAntecedent;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.domain.Medicament;
import ma.alvelys.domain.NiveauRisque;
import ma.alvelys.domain.Ordonnance;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.domain.StatutOrdonnance;

/**
 * Mappers JDBC dédiés à la Partie 2 (soins cliniques et documents médicaux).
 *
 * <p>Classe autonome : elle évite de modifier {@link RowMappers}, partagé avec la Partie 3.
 * Chaque méthode correspond à une ligne de résultat SQL et à une entité du domaine.</p>
 */
public final class Part2Mappers {

    private Part2Mappers() {
    }
    // ============================================================ PARTIE 2 : Soins cliniques & Documents

    /**
     * Une ligne consultation + jointures patient / dentiste.
     * Les colonnes {@code patient_nom} et {@code dentiste_nom} sont des alias calculés par le repository.
     */
    public static Consultation toConsultation(ResultSet rs) throws SQLException {
        var consultation = new Consultation();
        consultation.setId(getLong(rs, "id"));
        consultation.setPatientId(getLong(rs, "patient_id"));
        consultation.setDentisteId(getLong(rs, "dentiste_id"));
        consultation.setDateConsultation(getLocalDateTime(rs, "date_consultation"));
        consultation.setStatut(getEnum(rs, "statut", StatutConsultation.class));
        consultation.setPatientNom(rs.getString("patient_nom"));
        consultation.setDentisteNom(rs.getString("dentiste_nom"));
        return consultation;
    }

    /** Acte du catalogue (table {@code acte}). */
    public static Acte toActe(ResultSet rs) throws SQLException {
        var acte = new Acte();
        acte.setId(getLong(rs, "id"));
        acte.setCode(rs.getString("code"));
        acte.setLibelle(rs.getString("libelle"));
        acte.setPrixReference(getMoney(rs, "prix_reference"));
        acte.setActif(rs.getBoolean("actif"));
        return acte;
    }

    /**
     * Acte réalisé + jointures acte / consultation / patient.
     * Le repository fournit les alias {@code acte_code}, {@code acte_libelle} et {@code patient_nom}.
     */
    public static ActeRealise toActeRealise(ResultSet rs) throws SQLException {
        var acteRealise = new ActeRealise();
        acteRealise.setId(getLong(rs, "id"));
        acteRealise.setConsultationId(getLong(rs, "consultation_id"));
        acteRealise.setActeId(getLong(rs, "acte_id"));
        acteRealise.setDent(rs.getString("dent"));
        acteRealise.setQuantite(rs.getInt("quantite"));
        acteRealise.setPrixApplique(getMoney(rs, "prix_applique"));
        acteRealise.setActeCode(rs.getString("acte_code"));
        acteRealise.setActeLibelle(rs.getString("acte_libelle"));
        acteRealise.setPatientNom(rs.getString("patient_nom"));
        acteRealise.setDateConsultation(getLocalDateTime(rs, "date_consultation"));
        return acteRealise;
    }

    /** Antécédent du catalogue (table {@code antecedent}). */
    public static Antecedent toAntecedent(ResultSet rs) throws SQLException {
        var antecedent = new Antecedent();
        antecedent.setId(getLong(rs, "id"));
        antecedent.setLibelle(rs.getString("libelle"));
        antecedent.setCategorie(rs.getString("categorie"));
        antecedent.setActif(rs.getBoolean("actif"));
        return antecedent;
    }

    /**
     * Antécédent rattaché à un dossier + jointures dossier / patient / catalogue.
     * Le repository fournit les alias {@code patient_nom}, {@code antecedent_libelle}
     * et {@code antecedent_categorie}.
     */
    public static DossierAntecedent toDossierAntecedent(ResultSet rs) throws SQLException {
        var dossierAntecedent = new DossierAntecedent();
        dossierAntecedent.setDossierId(getLong(rs, "dossier_id"));
        dossierAntecedent.setAntecedentId(getLong(rs, "antecedent_id"));
        dossierAntecedent.setNiveauRisque(getEnum(rs, "niveau_risque", NiveauRisque.class));
        dossierAntecedent.setCommentaire(rs.getString("commentaire"));
        dossierAntecedent.setPatientId(getLong(rs, "patient_id"));
        dossierAntecedent.setPatientNom(rs.getString("patient_nom"));
        dossierAntecedent.setAntecedentLibelle(rs.getString("antecedent_libelle"));
        dossierAntecedent.setAntecedentCategorie(rs.getString("antecedent_categorie"));
        return dossierAntecedent;
    }

    /** Médicament du catalogue (table {@code medicament}). */
    public static Medicament toMedicament(ResultSet rs) throws SQLException {
        var medicament = new Medicament();
        medicament.setId(getLong(rs, "id"));
        medicament.setNom(rs.getString("nom"));
        medicament.setForme(rs.getString("forme"));
        medicament.setDosageReference(rs.getString("dosage_reference"));
        medicament.setActif(rs.getBoolean("actif"));
        return medicament;
    }

    /**
     * Ordonnance + jointures consultation / patient / dentiste.
     * Alias attendus : {@code patient_nom}, {@code dentiste_nom}, {@code date_consultation}.
     */
    public static Ordonnance toOrdonnance(ResultSet rs) throws SQLException {
        var ordonnance = new Ordonnance();
        ordonnance.setId(getLong(rs, "id"));
        ordonnance.setConsultationId(getLong(rs, "consultation_id"));
        ordonnance.setDentisteId(getLong(rs, "dentiste_id"));
        ordonnance.setDateEmission(getLocalDateTime(rs, "date_emission"));
        ordonnance.setStatut(getEnum(rs, "statut", StatutOrdonnance.class));
        ordonnance.setRecommandations(rs.getString("recommandations"));
        ordonnance.setPatientNom(rs.getString("patient_nom"));
        ordonnance.setDentisteNom(rs.getString("dentiste_nom"));
        ordonnance.setDateConsultation(getLocalDateTime(rs, "date_consultation"));
        return ordonnance;
    }

    /** Ligne d'ordonnance + jointure sur le catalogue des médicaments. */
    public static LigneOrdonnance toLigneOrdonnance(ResultSet rs) throws SQLException {
        var ligne = new LigneOrdonnance();
        ligne.setId(getLong(rs, "id"));
        ligne.setOrdonnanceId(getLong(rs, "ordonnance_id"));
        ligne.setMedicamentId(getLong(rs, "medicament_id"));
        ligne.setPosologie(rs.getString("posologie"));
        ligne.setFrequence(rs.getString("frequence"));
        ligne.setDuree(rs.getString("duree"));
        ligne.setInstructions(rs.getString("instructions"));
        ligne.setMedicamentNom(rs.getString("medicament_nom"));
        ligne.setMedicamentForme(rs.getString("medicament_forme"));
        ligne.setMedicamentDosage(rs.getString("medicament_dosage"));
        return ligne;
    }

    /**
     * Certificat médical + jointures consultation / patient / dentiste.
     * Alias attendus : {@code patient_nom}, {@code dentiste_nom}, {@code date_consultation}.
     */
    public static Certificat toCertificat(ResultSet rs) throws SQLException {
        var certificat = new Certificat();
        certificat.setId(getLong(rs, "id"));
        certificat.setConsultationId(getLong(rs, "consultation_id"));
        certificat.setDateDebut(getLocalDate(rs, "date_debut"));
        certificat.setDateFin(getLocalDate(rs, "date_fin"));
        certificat.setMotif(rs.getString("motif"));
        certificat.setDateEmission(getLocalDate(rs, "date_emission"));
        certificat.setPatientNom(rs.getString("patient_nom"));
        certificat.setDentisteNom(rs.getString("dentiste_nom"));
        certificat.setDateConsultation(getLocalDateTime(rs, "date_consultation"));
        return certificat;
    }
    // ============================================================ helpers NULL-safe

    public static Long getLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    public static Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    public static BigDecimal getMoney(ResultSet rs, String column) throws SQLException {
        var value = rs.getBigDecimal(column);
        return value == null ? BigDecimal.ZERO.setScale(2) : value;
    }

    public static LocalDate getLocalDate(ResultSet rs, String column) throws SQLException {
        var value = rs.getDate(column);
        return value == null ? null : value.toLocalDate();
    }

    public static LocalDateTime getLocalDateTime(ResultSet rs, String column) throws SQLException {
        var value = rs.getTimestamp(column);
        return value == null ? null : value.toLocalDateTime();
    }

    public static <E extends Enum<E>> E getEnum(ResultSet rs, String column, Class<E> type) throws SQLException {
        var value = rs.getString(column);
        return value == null ? null : Enum.valueOf(type, value);
    }
}
