package renault.group.garage_management.constants;

/**
 * Centralized application constants.
 * <p>
 * This class groups stable identifiers (API base paths, error codes, messaging keys)
 * to avoid duplication across layers.
 */
public final class ConstantUtils {

    private ConstantUtils() {
    }

    // API paths
    public static final String API_BASE = "/api";
    public static final String API_VEHICLES = API_BASE + "/vehicles";
    public static final String API_GARAGES = API_BASE + "/garages";
    public static final String API_ACCESSORIES = API_BASE + "/accessories";

    // Error codes
    public static final String ERROR_INVALID_MODEL = "INVALID_MODEL";
    public static final String ERROR_INVALID_GARAGE_IDS = "INVALID_GARAGE_IDS";
    public static final String ERROR_GARAGE_CAPACITY_EXCEEDED = "GARAGE_CAPACITY_EXCEEDED";

    // Messaging (RabbitMQ)
    public static final String VEHICLE_EXCHANGE = "vehicle.exchange";
    public static final String VEHICLE_CREATED_QUEUE = "vehicle.created.queue";
    public static final String VEHICLE_CREATED_ROUTING_KEY = "vehicle.created";
}

