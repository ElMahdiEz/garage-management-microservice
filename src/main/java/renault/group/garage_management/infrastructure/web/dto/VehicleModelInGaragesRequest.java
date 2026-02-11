package renault.group.garage_management.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record VehicleModelInGaragesRequest(
        @NotBlank(message = "Le modèle est obligatoire")
        String model,

        @NotEmpty(message = "La liste des identifiants des garages est obligatoire")
        List<Long> garageIds
) {
}
