package renault.group.garage_management.domain.exception;

/**
 * Exception thrown when an expected resource does not exist.
 * <p>
 * Typically mapped to HTTP 404 by the global exception handler in the web infrastructure layer.
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final Long resourceId;

    public ResourceNotFoundException(String resourceName, Long resourceId) {
        super(String.format("%s avec l'id %d n'existe pas", resourceName, resourceId));
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public Long getResourceId() {
        return resourceId;
    }
}

