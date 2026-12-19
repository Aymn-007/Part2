package ma.alvelys.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import ma.alvelys.shared.exception.DataAccessException;

/** Opérations techniques communes aux repositories JDBC. */
public final class JdbcUtil {

    private JdbcUtil() {}

    /**
     * Crée un PreparedStatement et affecte les paramètres dans l'ordre des « ? ».
     * Les enums sont envoyés par leur nom (colonnes MySQL ENUM ou VARCHAR).
     */
    public static PreparedStatement prepare(Connection connection, String sql,
                                            boolean returnGeneratedKeys, Object... parameters) throws SQLException {
        var statement = connection.prepareStatement(sql,
                returnGeneratedKeys ? Statement.RETURN_GENERATED_KEYS : Statement.NO_GENERATED_KEYS);
        for (int i = 0; i < parameters.length; i++) {
            var value = parameters[i];
            statement.setObject(i + 1, value instanceof Enum<?> e ? e.name() : value);
        }
        return statement;
    }

    /** Transforme une SQLException en exception de la couche repository. */
    public static DataAccessException dataAccessException(String message, SQLException cause) {
        return new DataAccessException(message, cause);
    }

    /** Ferme une ressource JDBC (ResultSet, PreparedStatement) sans lever d'exception. */
    public static void close(AutoCloseable resource) {
        if (resource == null) return;
        try {
            resource.close();
        } catch (Exception e) {
            System.err.println("[JDBC] Impossible de fermer la ressource : " + e.getMessage());
        }
    }

    public static void logAffectedRows(String operation, int rows) {
        System.out.printf("[JDBC] %s : %d ligne(s) affectée(s).%n", operation, rows);
    }
}
