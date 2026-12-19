package ma.alvelys.repository.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Convertit la ligne courante d'un ResultSet en objet Java (ORM manuel). */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet resultSet) throws SQLException;
}
