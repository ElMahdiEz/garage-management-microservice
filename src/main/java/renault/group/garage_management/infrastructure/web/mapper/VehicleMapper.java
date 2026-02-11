package renault.group.garage_management.infrastructure.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.infrastructure.web.dto.VehicleRequest;
import renault.group.garage_management.infrastructure.web.dto.VehicleResponse;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accessories", ignore = true)
    @Mapping(target = "garage", source = "garageId", qualifiedByName = "garageIdToGarage")
    Vehicle toEntity(VehicleRequest request);

    @Mapping(target = "garageId", source = "garage.id")
    VehicleResponse toResponse(Vehicle vehicle);

    @Named("garageIdToGarage")
    default Garage garageIdToGarage(Long garageId) {
        if (garageId == null) {
            return null;
        }
        Garage garage = new Garage();
        garage.setId(garageId);
        return garage;
    }
}
