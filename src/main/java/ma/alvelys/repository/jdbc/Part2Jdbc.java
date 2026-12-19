package ma.alvelys.repository.jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import ma.alvelys.shared.exception.DataAccessException;

/**
 * Opérations JDBC partagées par les repositories de la Partie 2.
 *
 * <p>Centralise les {@link java.sql.PreparedStatement}, la fermeture des ressources et la
 * traduction des {@link SQLException} en {@link DataAccessException}. Les repositories se
 * limitent ainsi à leur SQL et au choix du mapper, sans répéter dix fois le même code.</p>
 */
public final class Part2Jdbc {

    private Part2Jdbc() {
    }

    /** Liste résultant d'un SELECT, convertie ligne par ligne par {@code mapper}. */
    public static <T> List<T> queryList(Connection connection, String operation, String sql,
                                        RowMapper<T> mapper, Object... parameters) {
        Objects.requireNonNull(connection, "La connexion JDBC est obligatoire");
        try (var statement = JdbcUtil.prepare(connection, sql, false, parameters);
             var resultSet = statement.executeQuery()) {
            var résultats = new ArrayList<T>();
            while (resultSet.next()) {
                résultats.add(mapper.map(resultSet));
            }
            return résultats;
        } catch (SQLException e) {
            throw failure(operation, e);
        }
    }

    /** Première ligne d'un SELECT, ou vide. */
    public static <T> Optional<T> queryOne(Connection connection, String operation, String sql,
                                           RowMapper<T> mapper, Object... parameters) {
        return queryList(connection, operation, sql, mapper, parameters).stream().findFirst();
    }

    /** INSERT avec clé auto-générée : retourne l'identifiant produit par MySQL. */
    public static long insert(Connection connection, String operation, String sql, Object... parameters) {
        Objects.requireNonNull(connection, "La connexion JDBC est obligatoire");
        try (var statement = JdbcUtil.prepare(connection, sql, true, parameters)) {
            JdbcUtil.logAffectedRows(operation, statement.executeUpdate());
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("MySQL n'a retourné aucune clé pour : " + operation);
                }
                return keys.getLong(1);
            }
        } catch (SQLException e) {
            throw failure(operation, e);
        }
    }

    /** UPDATE ou DELETE : nombre de lignes affectées. */
    public static int executeUpdate(Connection connection, String operation, String sql, Object... parameters) {
        Objects.requireNonNull(connection, "La connexion JDBC est obligatoire");
        try (var statement = JdbcUtil.prepare(connection, sql, false, parameters)) {
            int rows = statement.executeUpdate();
            JdbcUtil.logAffectedRows(operation, rows);
            return rows;
        } catch (SQLException e) {
            throw failure(operation, e);
        }
    }

    /** Exécute un SELECT et renvoie vrai s'il retourne au moins une ligne. */
    public static boolean exists(Connection connection, String operation, String sql, Object... parameters) {
        return queryOne(connection, operation, sql, ResultSet::getRow, parameters).isPresent();
    }

    private static DataAccessException failure(String operation, SQLException cause) {
        return JdbcUtil.dataAccessException(operation + " — échec JDBC", cause);
    }
}
