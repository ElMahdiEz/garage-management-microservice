package renault.group.garage_management.domain.exception;

/**
 * Business exception representing a rule violation or functional validation error.
 * <p>
 * It carries a stable {@link #getCode() code} used to identify the error.
 * In the REST API layer, it is typically mapped to HTTP 400.
 */
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

