package renault.group.garage_management.infrastructure.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import renault.group.garage_management.domain.model.FuelType;

public record VehicleRequest(
        @NotBlank(message = "La marque est obligatoire")
        String brand,

        String model,

        @NotNull(message = "L'année de fabrication est obligatoire")
        @Min(value = 1900, message = "L'année doit être supérieure à 1900")
        @Max(value = 2100, message = "L'année doit être inférieure à 2100")
        Integer year,

        @NotNull(message = "Le type de carburant est obligatoire")
        FuelType fuelType,

        Long garageId
) {
}
