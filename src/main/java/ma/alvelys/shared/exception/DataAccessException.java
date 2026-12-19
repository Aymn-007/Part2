package ma.alvelys.shared.exception;

/**
 * Erreur de la couche repository (JDBC / SQL).
 * <p>Masque {@link java.sql.SQLException} aux couches supérieures tout en gardant la cause d'origine.
 * Hérite de RuntimeException pour ne pas polluer les interfaces avec des "throws".</p>
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Message court pour l'affichage (sans pile d'exécution). */
    public String getSummary() {
        var cause = getCause() == null ? "Cause technique non disponible" : getCause().getMessage();
        return "[%s] %s — Cause : %s".formatted(getClass().getSimpleName(), getMessage(), cause);
    }
}
