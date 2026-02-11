package renault.group.garage_management.domain.event;

import java.time.LocalDateTime;

public class VehicleCreatedEvent {

    private final Long vehicleId;
    private final String brand;
    private final String model;
    private final Integer year;
    private final String fuelType;
    private final Long garageId;
    private final LocalDateTime createdAt;

    public VehicleCreatedEvent(Long vehicleId, String brand, String model, Integer year,
                                String fuelType, Long garageId) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.fuelType = fuelType;
        this.garageId = garageId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public Integer getYear() {
        return year;
    }

    public String getFuelType() {
        return fuelType;
    }

    public Long getGarageId() {
        return garageId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "VehicleCreatedEvent{" +
                "vehicleId=" + vehicleId +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", year=" + year +
                ", fuelType='" + fuelType + '\'' +
                ", garageId=" + garageId +
                ", createdAt=" + createdAt +
                '}';
    }
}

