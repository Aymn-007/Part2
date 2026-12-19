package ma.alvelys.shared.exception;

/** Violation d'une règle métier détectée par un service (ex : paiement supérieur au reste à payer). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
