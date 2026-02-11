package renault.group.garage_management.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import renault.group.garage_management.domain.model.AccessoryType;

public record AccessoryRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String name,

        @NotBlank(message = "La description est obligatoire")
        String description,

        @NotNull(message = "Le prix est obligatoire")
        @Positive(message = "Le prix doit être positif")
        Double price,

        @NotNull(message = "Le type d'accessoire est obligatoire")
        AccessoryType type,

        Long vehicleId
) {
}
