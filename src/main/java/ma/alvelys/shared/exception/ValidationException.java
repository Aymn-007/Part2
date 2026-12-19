package ma.alvelys.shared.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Erreurs de saisie d'un formulaire, indexées par nom de champ
 * (permet à la vue d'afficher chaque erreur sous le bon champ).
 */
public class ValidationException extends BusinessException {

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super(String.join(" | ", fieldErrors.values()));
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    /** Lève l'exception seulement si la map contient au moins une erreur. */
    public static void throwIfAny(Map<String, String> errors) {
        if (errors != null && !errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
