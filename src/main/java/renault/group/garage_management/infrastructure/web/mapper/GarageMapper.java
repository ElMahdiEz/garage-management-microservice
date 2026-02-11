package renault.group.garage_management.infrastructure.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import renault.group.garage_management.domain.model.Address;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.model.OpeningTime;
import renault.group.garage_management.infrastructure.web.dto.AddressDto;
import renault.group.garage_management.infrastructure.web.dto.GarageRequest;
import renault.group.garage_management.infrastructure.web.dto.GarageResponse;
import renault.group.garage_management.infrastructure.web.dto.OpeningTimeDto;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface GarageMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicles", ignore = true)
    @Mapping(target = "openingHours", source = "openingHours", qualifiedByName = "toOpeningHoursEntity")
    Garage toEntity(GarageRequest request);

    @Mapping(target = "openingHours", source = "openingHours", qualifiedByName = "toOpeningHoursDto")
    @Mapping(target = "address", source = "address")
    GarageResponse toResponse(Garage garage);

    // Address mapping
    default Address toAddress(AddressDto dto) {
        if (dto == null) return null;
        return new Address(dto.street(), dto.city(), dto.postalCode());
    }

    default AddressDto toAddressDto(Address address) {
        if (address == null) return null;
        return new AddressDto(address.getStreet(), address.getCity(), address.getPostalCode());
    }

    // OpeningTime mapping
    default OpeningTime toOpeningTime(OpeningTimeDto dto) {
        if (dto == null) return null;
        return new OpeningTime(dto.startTime(), dto.endTime());
    }

    default OpeningTimeDto toOpeningTimeDto(OpeningTime openingTime) {
        if (openingTime == null) return null;
        return new OpeningTimeDto(openingTime.getStartTime(), openingTime.getEndTime());
    }

    // Map<DayOfWeek, List<OpeningTimeDto>> -> Map<DayOfWeek, List<OpeningTime>>
    @Named("toOpeningHoursEntity")
    default Map<DayOfWeek, List<OpeningTime>> toOpeningHoursEntity(Map<DayOfWeek, List<OpeningTimeDto>> openingHours) {
        if (openingHours == null) return new HashMap<>();
        return openingHours.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(this::toOpeningTime)
                                .collect(Collectors.toList())
                ));
    }

    // Map<DayOfWeek, List<OpeningTime>> -> Map<DayOfWeek, List<OpeningTimeDto>>
    @Named("toOpeningHoursDto")
    default Map<DayOfWeek, List<OpeningTimeDto>> toOpeningHoursDto(Map<DayOfWeek, List<OpeningTime>> openingHours) {
        if (openingHours == null) return new HashMap<>();
        return openingHours.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(this::toOpeningTimeDto)
                                .collect(Collectors.toList())
                ));
    }
}
