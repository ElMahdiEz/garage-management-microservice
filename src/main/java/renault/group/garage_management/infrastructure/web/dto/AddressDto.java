package renault.group.garage_management.infrastructure.web.dto;

import jakarta.validation.constraints.Pattern;

public record AddressDto(
        String street,

        String city,

        @Pattern(regexp = "^[0-9]{5}$", message = "Le code postal doit contenir 5 chiffres")
        String postalCode
) {
}
