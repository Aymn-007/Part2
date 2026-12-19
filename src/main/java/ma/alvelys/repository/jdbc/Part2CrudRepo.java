package ma.alvelys.repository.jdbc;

import java.sql.Connection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import ma.alvelys.repository.api.CrudRepo;

/**
 * Socle CRUD partagé par les repositories MySQL de la Partie 2.
 *
 * <p>Chaque sous-classe fournit uniquement ses requêtes, son mapper et ses paramètres :
 * la gestion des {@link java.sql.PreparedStatement}, des clés générées, des ressources et
 * des exceptions est centralisée dans {@link Part2Jdbc}. Les règles métier propres à une
 * entité (ex. consultation liée à un rendez-vous) restent dans la sous-classe.</p>
 *
 * @param <T> entité du domaine gérée par le repository
 */
public abstract class Part2CrudRepo<T> implements CrudRepo<T, Long> {

    protected final Connection connection;

    private final String entite;
    private final String selectBase;
    private final String orderBy;
    private final String idColumn;
    private final RowMapper<T> mapper;
    private final BiConsumer<T, Long> idSetter;
    private final String insertSql;
    private final String updateSql;
    private final String deleteSql;
    private final Function<T, Object[]> insertParams;
    private final Function<T, Object[]> updateParams;

    protected Part2CrudRepo(Connection connection, String entite, String selectBase, String orderBy,
                            String idColumn, RowMapper<T> mapper, BiConsumer<T, Long> idSetter,
                            String insertSql, Function<T, Object[]> insertParams,
                            String updateSql, Function<T, Object[]> updateParams, String deleteSql) {
        this.connection = Objects.requireNonNull(connection, "La connexion JDBC est obligatoire");
        this.entite = Objects.requireNonNull(entite, "Le libellé de l'entité est obligatoire");
        this.selectBase = Objects.requireNonNull(selectBase, "La requête SELECT est obligatoire");
        this.orderBy = orderBy == null ? "" : orderBy;
        this.idColumn = Objects.requireNonNull(idColumn, "La colonne clé est obligatoire");
        this.mapper = Objects.requireNonNull(mapper, "Le mapper est obligatoire");
        this.idSetter = Objects.requireNonNull(idSetter, "Le setter d'identifiant est obligatoire");
        this.insertSql = Objects.requireNonNull(insertSql, "La requête INSERT est obligatoire");
        this.insertParams = Objects.requireNonNull(insertParams, "Les paramètres INSERT sont obligatoires");
        this.updateSql = Objects.requireNonNull(updateSql, "La requête UPDATE est obligatoire");
        this.updateParams = Objects.requireNonNull(updateParams, "Les paramètres UPDATE sont obligatoires");
        this.deleteSql = Objects.requireNonNull(deleteSql, "La requête DELETE est obligatoire");
    }

    @Override
    public List<T> findAll() {
        return lire(selectBase + orderBy);
    }

    @Override
    public Optional<T> findById(Long id) {
        if (id == null) return Optional.empty();
        return Part2Jdbc.queryOne(connection, "Lecture " + entite,
                selectBase + " WHERE " + idColumn + " = ?", mapper, id);
    }

    @Override
    public T save(T entity) {
        long id = Part2Jdbc.insert(connection, "Création " + entite, insertSql, insertParams.apply(entity));
        idSetter.accept(entity, id);
        return findById(id).orElse(entity);
    }

    @Override
    public boolean update(T entity) {
        return Part2Jdbc.executeUpdate(connection, "Mise à jour " + entite,
                updateSql, updateParams.apply(entity)) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) return false;
        return Part2Jdbc.executeUpdate(connection, "Suppression " + entite, deleteSql, id) > 0;
    }

    /** Lecture avec filtre et tri, réservée aux sous-classes. */
    protected List<T> lire(String sql, Object... parameters) {
        return Part2Jdbc.queryList(connection, "Lecture " + entite, sql, mapper, parameters);
    }

    /** Requête de mise à jour spécifique, réservée aux sous-classes (règles métier). */
    protected int ecrire(String operation, String sql, Object... parameters) {
        return Part2Jdbc.executeUpdate(connection, operation, sql, parameters);
    }

    /** Lecture d'un seul enregistrement avec filtre spécifique. */
    protected Optional<T> lireUn(String operation, String sql, Object... parameters) {
        return Part2Jdbc.queryOne(connection, operation, sql, mapper, parameters);
    }
}
