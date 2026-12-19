package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.repository.api.LigneOrdonnanceRepository;
import ma.alvelys.repository.jdbc.Part2Jdbc;
import ma.alvelys.repository.jdbc.Part2Mappers;

/**
 * Repository JDBC des lignes de prescription d'une ordonnance (Partie 2).
 *
 * <p>La jointure avec {@code medicament} fournit les libellés affichés dans le PDF et dans
 * le tableau de l'écran Ordonnances. Les lignes sont rattachées à une ordonnance par
 * {@code ordonnance_id} : la suppression en masse sert au nettoyage d'un brouillon.</p>
 */
public class MySqlLigneOrdonnanceRepository implements LigneOrdonnanceRepository {

    private static final String SELECT_BASE = """
            SELECT lo.id, lo.ordonnance_id, lo.medicament_id, lo.posologie,
                   lo.frequence, lo.duree, lo.instructions,
                   m.nom              AS medicament_nom,
                   m.forme            AS medicament_forme,
                   m.dosage_reference AS medicament_dosage
              FROM ligne_ordonnance lo
              JOIN medicament m ON m.id = lo.medicament_id
            """;

    private static final String ORDER_BY = " ORDER BY lo.id";
    private static final String INSERT = """
            INSERT INTO ligne_ordonnance
                (ordonnance_id, medicament_id, posologie, frequence, duree, instructions)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE ligne_ordonnance
               SET medicament_id = ?, posologie = ?, frequence = ?, duree = ?, instructions = ?
             WHERE id = ?
            """;
    private static final String DELETE = "DELETE FROM ligne_ordonnance WHERE id = ?";

    private final Connection connection;

    public MySqlLigneOrdonnanceRepository(Connection connection) {
        this.connection = java.util.Objects.requireNonNull(connection, "La connexion JDBC est obligatoire");
    }

    @Override
    public List<LigneOrdonnance> findByOrdonnanceId(Long ordonnanceId) {
        if (ordonnanceId == null) return List.of();
        return lire(SELECT_BASE + " WHERE lo.ordonnance_id = ?" + ORDER_BY, ordonnanceId);
    }

    @Override
    public Optional<LigneOrdonnance> findById(Long id) {
        if (id == null) return Optional.empty();
        return Part2Jdbc.queryOne(connection, "Lecture ligne d'ordonnance",
                SELECT_BASE + " WHERE lo.id = ?", Part2Mappers::toLigneOrdonnance, id);
    }

    @Override
    public LigneOrdonnance save(LigneOrdonnance ligne) {
        long id = Part2Jdbc.insert(connection, "Ajout ligne d'ordonnance", INSERT,
                ligne.getOrdonnanceId(), ligne.getMedicamentId(), ligne.getPosologie(),
                ligne.getFrequence(), ligne.getDuree(), ligne.getInstructions());
        ligne.setId(id);
        return findById(id).orElse(ligne);
    }

    @Override
    public boolean update(LigneOrdonnance ligne) {
        return Part2Jdbc.executeUpdate(connection, "Mise à jour ligne d'ordonnance", UPDATE,
                ligne.getMedicamentId(), ligne.getPosologie(), ligne.getFrequence(),
                ligne.getDuree(), ligne.getInstructions(), ligne.getId()) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) return false;
        return Part2Jdbc.executeUpdate(connection, "Suppression ligne d'ordonnance", DELETE, id) > 0;
    }

    @Override
    public int deleteByOrdonnanceId(Long ordonnanceId) {
        if (ordonnanceId == null) return 0;
        return Part2Jdbc.executeUpdate(connection, "Suppression des lignes d'ordonnance",
                "DELETE FROM ligne_ordonnance WHERE ordonnance_id = ?", ordonnanceId);
    }

    @Override
    public int countByOrdonnanceId(Long ordonnanceId) {
        if (ordonnanceId == null) return 0;
        return Part2Jdbc.queryOne(connection, "Comptage des lignes d'ordonnance",
                "SELECT COUNT(*) AS total FROM ligne_ordonnance WHERE ordonnance_id = ?",
                resultSet -> resultSet.getInt("total"), ordonnanceId).orElse(0);
    }

    private List<LigneOrdonnance> lire(String sql, Object... parameters) {
        return Part2Jdbc.queryList(connection, "Lecture lignes d'ordonnance", sql,
                Part2Mappers::toLigneOrdonnance, parameters);
    }
}
