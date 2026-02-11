package renault.group.garage_management.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

public record GarageRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String name,

        @NotNull(message = "L'adresse est obligatoire")
        @Valid
        AddressDto address,

        @NotBlank(message = "Le numéro de téléphone est obligatoire")
        @Pattern(regexp = "^(?:\\+?[1-9]\\d{8}|0[1-9]\\d{8})$", message = "Le numéro de téléphone n'est pas valide")
        String phoneNumber,

        @NotBlank(message = "L'email est obligatoire")
        @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "L'email n'est pas valide")
        String email,

        Map<DayOfWeek, List<OpeningTimeDto>> openingHours
) {
}
