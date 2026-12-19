package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.DossierAntecedent;
import ma.alvelys.repository.api.DossierAntecedentRepository;
import ma.alvelys.repository.jdbc.Part2Jdbc;
import ma.alvelys.repository.jdbc.Part2Mappers;

/**
 * Repository JDBC des antécédents rattachés au dossier médical d'un patient (Partie 2).
 *
 * <p>La clé métier est le couple {@code (dossier_id, antecedent_id)} : un même antécédent
 * n'est enregistré qu'une fois par dossier. L'enregistrement est idempotent grâce à
 * {@code ON DUPLICATE KEY UPDATE}.</p>
 */
public class MySqlDossierAntecedentRepository implements DossierAntecedentRepository {

    private static final String SELECT_BASE = """
            SELECT da.dossier_id, da.antecedent_id, da.niveau_risque, da.commentaire,
                   dm.patient_id,
                   CONCAT(p.prenom, ' ', p.nom) AS patient_nom,
                   a.libelle   AS antecedent_libelle,
                   a.categorie AS antecedent_categorie
              FROM dossier_antecedent da
              JOIN dossier_medical dm ON dm.id = da.dossier_id
              JOIN patient p          ON p.id = dm.patient_id
              JOIN antecedent a       ON a.id = da.antecedent_id
            """;

    private static final String ORDER_BY = " ORDER BY p.nom, p.prenom, a.libelle";
    private static final String DOSSIER_DU_PATIENT =
            "SELECT id FROM dossier_medical WHERE patient_id = ?";
    private static final String UPSERT = """
            INSERT INTO dossier_antecedent (dossier_id, antecedent_id, niveau_risque, commentaire)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                niveau_risque = VALUES(niveau_risque),
                commentaire   = VALUES(commentaire)
            """;
    private static final String UPDATE = """
            UPDATE dossier_antecedent
               SET niveau_risque = ?, commentaire = ?
             WHERE dossier_id = ? AND antecedent_id = ?
            """;
    private static final String DELETE = """
            DELETE FROM dossier_antecedent
             WHERE dossier_id = ? AND antecedent_id = ?
            """;

    private final Connection connection;

    public MySqlDossierAntecedentRepository(Connection connection) {
        this.connection = java.util.Objects.requireNonNull(connection, "La connexion JDBC est obligatoire");
    }

    @Override
    public List<DossierAntecedent> findAll() {
        return lire(SELECT_BASE + ORDER_BY);
    }

    @Override
    public List<DossierAntecedent> findByDossierId(Long dossierId) {
        if (dossierId == null) return List.of();
        return lire(SELECT_BASE + " WHERE da.dossier_id = ?" + ORDER_BY, dossierId);
    }

    @Override
    public List<DossierAntecedent> findByPatientId(Long patientId) {
        if (patientId == null) return List.of();
        return lire(SELECT_BASE + " WHERE dm.patient_id = ?" + ORDER_BY, patientId);
    }

    @Override
    public Optional<DossierAntecedent> findByIds(Long dossierId, Long antecedentId) {
        if (dossierId == null || antecedentId == null) return Optional.empty();
        return Part2Jdbc.queryOne(connection, "Lecture antécédent du dossier",
                SELECT_BASE + " WHERE da.dossier_id = ? AND da.antecedent_id = ?",
                Part2Mappers::toDossierAntecedent, dossierId, antecedentId);
    }

    @Override
    public Optional<Long> findDossierIdByPatientId(Long patientId) {
        if (patientId == null) return Optional.empty();
        return Part2Jdbc.queryOne(connection, "Lecture dossier médical du patient",
                DOSSIER_DU_PATIENT, resultSet -> resultSet.getLong("id"), patientId);
    }

    @Override
    public DossierAntecedent save(DossierAntecedent lien) {
        Part2Jdbc.executeUpdate(connection, "Enregistrement antécédent patient", UPSERT,
                lien.getDossierId(), lien.getAntecedentId(), lien.getNiveauRisque(), lien.getCommentaire());
        return findByIds(lien.getDossierId(), lien.getAntecedentId()).orElse(lien);
    }

    @Override
    public boolean update(DossierAntecedent lien) {
        return Part2Jdbc.executeUpdate(connection, "Mise à jour antécédent patient", UPDATE,
                lien.getNiveauRisque(), lien.getCommentaire(), lien.getDossierId(), lien.getAntecedentId()) > 0;
    }

    @Override
    public boolean deleteByIds(Long dossierId, Long antecedentId) {
        if (dossierId == null || antecedentId == null) return false;
        return Part2Jdbc.executeUpdate(connection, "Suppression antécédent patient", DELETE,
                dossierId, antecedentId) > 0;
    }

    @Override
    public int deleteByDossierId(Long dossierId) {
        if (dossierId == null) return 0;
        return Part2Jdbc.executeUpdate(connection, "Suppression antécédents du dossier",
                "DELETE FROM dossier_antecedent WHERE dossier_id = ?", dossierId);
    }

    private List<DossierAntecedent> lire(String sql, Object... parameters) {
        return Part2Jdbc.queryList(connection, "Lecture antécédents des patients", sql,
                Part2Mappers::toDossierAntecedent, parameters);
    }
}
