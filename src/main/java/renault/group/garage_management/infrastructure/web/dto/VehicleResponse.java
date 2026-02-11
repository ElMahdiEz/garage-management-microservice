package renault.group.garage_management.infrastructure.web.dto;

import renault.group.garage_management.domain.model.FuelType;

public record VehicleResponse(
        Long id,
        String brand,
        String model,
        Integer year,
        FuelType fuelType,
        Long garageId
) {
}
