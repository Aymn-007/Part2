package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import ma.alvelys.domain.Medicament;
import ma.alvelys.repository.api.MedicamentRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Mappers;

/** Repository JDBC du catalogue des médicaments prescriptibles (Partie 2). */
public class MySqlMedicamentRepository extends Part2CrudRepo<Medicament> implements MedicamentRepository {

    private static final String SELECT_BASE = """
            SELECT id, nom, forme, dosage_reference, actif
              FROM medicament
            """;
    private static final String ORDER_BY = " ORDER BY nom";
    private static final String INSERT =
            "INSERT INTO medicament (nom, forme, dosage_reference, actif) VALUES (?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE medicament SET nom = ?, forme = ?, dosage_reference = ?, actif = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM medicament WHERE id = ?";

    public MySqlMedicamentRepository(Connection connection) {
        super(connection, "médicament", SELECT_BASE, ORDER_BY, "id",
                Part2Mappers::toMedicament, Medicament::setId,
                INSERT, m -> new Object[]{m.getNom(), m.getForme(), m.getDosageReference(), m.isActif()},
                UPDATE, m -> new Object[]{m.getNom(), m.getForme(), m.getDosageReference(), m.isActif(), m.getId()},
                DELETE);
    }

    @Override
    public List<Medicament> findActifs() {
        return lire(SELECT_BASE + " WHERE actif = TRUE" + ORDER_BY);
    }

    @Override
    public List<Medicament> search(String texte) {
        if (texte == null || texte.isBlank()) return findAll();
        var motif = "%" + texte.trim() + "%";
        return lire(SELECT_BASE
                + " WHERE nom LIKE ? OR forme LIKE ? OR dosage_reference LIKE ?" + ORDER_BY,
                motif, motif, motif);
    }
}
