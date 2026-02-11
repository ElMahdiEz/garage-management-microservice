package renault.group.garage_management.infrastructure.web.dto;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

public record GarageResponse(
        Long id,
        String name,
        AddressDto address,
        String phoneNumber,
        String email,
        Map<DayOfWeek, List<OpeningTimeDto>> openingHours
) {
}
