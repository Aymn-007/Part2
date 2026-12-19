package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.Acte;
import ma.alvelys.repository.api.ActeRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Mappers;

/** Repository JDBC du catalogue des actes dentaires (Partie 2). */
public class MySqlActeRepository extends Part2CrudRepo<Acte> implements ActeRepository {

    private static final String SELECT_BASE =
            "SELECT id, code, libelle, prix_reference, actif FROM acte";
    private static final String ORDER_BY = " ORDER BY libelle";
    private static final String INSERT =
            "INSERT INTO acte (code, libelle, prix_reference, actif) VALUES (?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE acte SET code = ?, libelle = ?, prix_reference = ?, actif = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM acte WHERE id = ?";

    public MySqlActeRepository(Connection connection) {
        super(connection, "acte", SELECT_BASE, ORDER_BY, "id",
                Part2Mappers::toActe, Acte::setId,
                INSERT, a -> new Object[]{a.getCode(), a.getLibelle(), a.getPrixReference(), a.isActif()},
                UPDATE, a -> new Object[]{a.getCode(), a.getLibelle(), a.getPrixReference(), a.isActif(), a.getId()},
                DELETE);
    }

    @Override
    public List<Acte> findActifs() {
        return lire(SELECT_BASE + " WHERE actif = TRUE" + ORDER_BY);
    }

    @Override
    public Optional<Acte> findByCode(String code) {
        if (code == null || code.isBlank()) return Optional.empty();
        return lireUn("Lecture acte par code", SELECT_BASE + " WHERE code = ?", code.trim());
    }
}
