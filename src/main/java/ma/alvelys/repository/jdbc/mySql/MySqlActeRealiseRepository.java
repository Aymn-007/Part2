package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import ma.alvelys.domain.ActeRealise;
import ma.alvelys.repository.api.ActeRealiseRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Mappers;

/** Repository JDBC des actes réalisés pendant une consultation (Partie 2). */
public class MySqlActeRealiseRepository extends Part2CrudRepo<ActeRealise> implements ActeRealiseRepository {

    private static final String SELECT_BASE = """
            SELECT ar.id, ar.consultation_id, ar.acte_id, ar.dent, ar.quantite, ar.prix_applique,
                   a.code AS acte_code, a.libelle AS acte_libelle,
                   CONCAT(p.prenom, ' ', p.nom) AS patient_nom,
                   c.date_consultation
              FROM acte_realise ar
              JOIN acte a         ON a.id = ar.acte_id
              JOIN consultation c ON c.id = ar.consultation_id
              JOIN patient p      ON p.id = c.patient_id
            """;

    private static final String ORDER_BY = " ORDER BY ar.id DESC";
    private static final String INSERT = """
            INSERT INTO acte_realise (consultation_id, acte_id, dent, quantite, prix_applique)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE acte_realise
               SET consultation_id = ?, acte_id = ?, dent = ?, quantite = ?, prix_applique = ?
             WHERE id = ?
            """;
    private static final String DELETE = "DELETE FROM acte_realise WHERE id = ?";

    public MySqlActeRealiseRepository(Connection connection) {
        super(connection, "acte réalisé", SELECT_BASE, ORDER_BY, "ar.id",
                Part2Mappers::toActeRealise, ActeRealise::setId,
                INSERT, a -> new Object[]{a.getConsultationId(), a.getActeId(), a.getDent(),
                        a.getQuantite(), a.getPrixApplique()},
                UPDATE, a -> new Object[]{a.getConsultationId(), a.getActeId(), a.getDent(),
                        a.getQuantite(), a.getPrixApplique(), a.getId()},
                DELETE);
    }

    @Override
    public List<ActeRealise> findByConsultationId(Long consultationId) {
        if (consultationId == null) return List.of();
        return lire(SELECT_BASE + " WHERE ar.consultation_id = ?" + ORDER_BY, consultationId);
    }
}
