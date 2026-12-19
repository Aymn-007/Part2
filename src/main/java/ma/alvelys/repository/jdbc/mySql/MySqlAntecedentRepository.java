package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import ma.alvelys.domain.Antecedent;
import ma.alvelys.repository.api.AntecedentRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Mappers;

/** Repository JDBC du catalogue des antécédents médicaux (Partie 2). */
public class MySqlAntecedentRepository extends Part2CrudRepo<Antecedent> implements AntecedentRepository {

    private static final String SELECT_BASE = """
            SELECT id, libelle, categorie, actif
              FROM antecedent
            """;
    private static final String ORDER_BY = " ORDER BY categorie, libelle";
    private static final String INSERT =
            "INSERT INTO antecedent (libelle, categorie, actif) VALUES (?, ?, ?)";
    private static final String UPDATE =
            "UPDATE antecedent SET libelle = ?, categorie = ?, actif = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM antecedent WHERE id = ?";

    public MySqlAntecedentRepository(Connection connection) {
        super(connection, "antécédent", SELECT_BASE, ORDER_BY, "id",
                Part2Mappers::toAntecedent, Antecedent::setId,
                INSERT, a -> new Object[]{a.getLibelle(), a.getCategorie(), a.isActif()},
                UPDATE, a -> new Object[]{a.getLibelle(), a.getCategorie(), a.isActif(), a.getId()},
                DELETE);
    }

    @Override
    public List<Antecedent> findActifs() {
        return lire(SELECT_BASE + " WHERE actif = TRUE" + ORDER_BY);
    }

    @Override
    public List<Antecedent> findByCategorie(String categorie) {
        if (categorie == null || categorie.isBlank()) return findAll();
        return lire(SELECT_BASE + " WHERE categorie = ?" + ORDER_BY, categorie.trim());
    }

    @Override
    public List<Antecedent> search(String texte) {
        if (texte == null || texte.isBlank()) return findAll();
        var motif = "%" + texte.trim() + "%";
        return lire(SELECT_BASE + " WHERE libelle LIKE ? OR categorie LIKE ?" + ORDER_BY, motif, motif);
    }
}
