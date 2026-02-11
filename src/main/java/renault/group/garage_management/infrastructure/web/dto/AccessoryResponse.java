package renault.group.garage_management.infrastructure.web.dto;

import renault.group.garage_management.domain.model.AccessoryType;

public record AccessoryResponse(
        Long id,
        String name,
        String description,
        Double price,
        AccessoryType type,
        Long vehicleId
) {
}
