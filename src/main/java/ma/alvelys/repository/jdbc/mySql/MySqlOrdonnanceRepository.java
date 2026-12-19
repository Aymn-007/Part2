package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import ma.alvelys.domain.Ordonnance;
import ma.alvelys.domain.StatutOrdonnance;
import ma.alvelys.repository.api.OrdonnanceRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Mappers;

/** Repository JDBC des ordonnances et de leurs jointures d'affichage (Partie 2). */
public class MySqlOrdonnanceRepository extends Part2CrudRepo<Ordonnance> implements OrdonnanceRepository {

    private static final String SELECT_BASE = """
            SELECT o.id, o.consultation_id, o.dentiste_id, o.date_emission, o.statut,
                   o.recommandations,
                   CONCAT(p.prenom, ' ', p.nom) AS patient_nom,
                   CONCAT(u.prenom, ' ', u.nom) AS dentiste_nom,
                   c.date_consultation
              FROM ordonnance o
              JOIN consultation c ON c.id = o.consultation_id
              JOIN patient p      ON p.id = c.patient_id
              JOIN utilisateur u  ON u.id = o.dentiste_id
            """;

    private static final String ORDER_BY = " ORDER BY o.date_emission DESC, o.id DESC";
    private static final String INSERT = """
            INSERT INTO ordonnance (consultation_id, dentiste_id, date_emission, statut, recommandations)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE ordonnance
               SET consultation_id = ?, dentiste_id = ?, date_emission = ?, statut = ?, recommandations = ?
             WHERE id = ?
            """;
    private static final String DELETE = "DELETE FROM ordonnance WHERE id = ?";

    public MySqlOrdonnanceRepository(Connection connection) {
        super(connection, "ordonnance", SELECT_BASE, ORDER_BY, "o.id",
                Part2Mappers::toOrdonnance, Ordonnance::setId,
                INSERT, o -> new Object[]{o.getConsultationId(), o.getDentisteId(),
                        o.getDateEmission(), o.getStatut(), o.getRecommandations()},
                UPDATE, o -> new Object[]{o.getConsultationId(), o.getDentisteId(),
                        o.getDateEmission(), o.getStatut(), o.getRecommandations(), o.getId()},
                DELETE);
    }

    @Override
    public List<Ordonnance> findByConsultationId(Long consultationId) {
        if (consultationId == null) return List.of();
        return lire(SELECT_BASE + " WHERE o.consultation_id = ?" + ORDER_BY, consultationId);
    }

    @Override
    public List<Ordonnance> findByStatut(StatutOrdonnance statut) {
        if (statut == null) return List.of();
        return lire(SELECT_BASE + " WHERE o.statut = ?" + ORDER_BY, statut);
    }
}
