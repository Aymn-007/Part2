package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Jdbc;
import ma.alvelys.repository.jdbc.Part2Mappers;
import ma.alvelys.shared.exception.BusinessException;

/**
 * Repository JDBC des consultations (Partie 2).
 *
 * <p>Les jointures patient / utilisateur fournissent les noms affichés dans les tableaux.
 * La règle d'intégrité avec l'agenda est défendue ici : une consultation liée à un
 * rendez-vous ne peut ni changer de patient / dentiste, ni être réouverte ou supprimée.</p>
 */
public class MySqlConsultationRepository extends Part2CrudRepo<Consultation> implements ConsultationRepository {

    private static final String SELECT_BASE = """
            SELECT c.id, c.patient_id, c.dentiste_id, c.date_consultation, c.statut,
                   CONCAT(p.prenom, ' ', p.nom) AS patient_nom,
                   CONCAT(u.prenom, ' ', u.nom) AS dentiste_nom
              FROM consultation c
              JOIN patient p     ON p.id = c.patient_id
              JOIN utilisateur u ON u.id = c.dentiste_id
            """;

    private static final String ORDER_BY = " ORDER BY c.date_consultation DESC, c.id DESC";

    private static final String INSERT = """
            INSERT INTO consultation (patient_id, dentiste_id, date_consultation, statut)
            VALUES (?, ?, ?, ?)
            """;

    private static final String UPDATE = """
            UPDATE consultation
               SET patient_id = ?, dentiste_id = ?, date_consultation = ?, statut = ?
             WHERE id = ?
               AND (rendez_vous_id IS NULL OR
                   (patient_id = ? AND dentiste_id = ? AND (statut <> 'CLOTUREE' OR ? = 'CLOTUREE')))
            """;

    private static final String DELETE = "DELETE FROM consultation WHERE id = ? AND rendez_vous_id IS NULL";

    public MySqlConsultationRepository(Connection connection) {
        super(connection, "consultation", SELECT_BASE, ORDER_BY, "c.id",
                Part2Mappers::toConsultation, Consultation::setId,
                INSERT, c -> new Object[]{c.getPatientId(), c.getDentisteId(),
                        c.getDateConsultation(), c.getStatut()},
                UPDATE, c -> new Object[]{c.getPatientId(), c.getDentisteId(),
                        c.getDateConsultation(), c.getStatut(), c.getId(),
                        c.getPatientId(), c.getDentisteId(), c.getStatut()},
                DELETE);
    }

    @Override
    public List<Consultation> findByPatientId(Long patientId) {
        if (patientId == null) return List.of();
        return lire(SELECT_BASE + " WHERE c.patient_id = ?" + ORDER_BY, patientId);
    }

    @Override
    public List<Consultation> findByStatut(StatutConsultation statut) {
        if (statut == null) return List.of();
        return lire(SELECT_BASE + " WHERE c.statut = ?" + ORDER_BY, statut);
    }

    @Override
    public boolean update(Consultation consultation) {
        int rows = ecrire("Mise à jour consultation", UPDATE,
                consultation.getPatientId(), consultation.getDentisteId(),
                consultation.getDateConsultation(), consultation.getStatut(), consultation.getId(),
                consultation.getPatientId(), consultation.getDentisteId(), consultation.getStatut());
        if (rows == 0) verifierLien(consultation.getId());
        return rows > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) return false;
        int rows = ecrire("Suppression consultation", DELETE, id);
        if (rows == 0) verifierLien(id);
        return rows > 0;
    }

    /** Vérifie qu'une consultation non modifiable est bien liée à un rendez-vous. */
    private void verifierLien(Long id) {
        if (id == null) return;
        boolean liée = Part2Jdbc.queryOne(connection, "Vérification lien consultation",
                "SELECT 1 FROM consultation WHERE id = ? AND rendez_vous_id IS NOT NULL",
                resultSet -> resultSet.getRow(), id).isPresent();
        if (liée) {
            throw new BusinessException("Consultation liée à un rendez-vous. Suppression, "
                    + "changement de patient ou de dentiste et réouverture interdits.");
        }
    }
}
