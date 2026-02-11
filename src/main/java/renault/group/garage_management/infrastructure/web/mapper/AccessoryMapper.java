package renault.group.garage_management.infrastructure.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import renault.group.garage_management.domain.model.Accessory;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.infrastructure.web.dto.AccessoryRequest;
import renault.group.garage_management.infrastructure.web.dto.AccessoryResponse;

@Mapper(componentModel = "spring")
public interface AccessoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", source = "vehicleId", qualifiedByName = "vehicleIdToVehicle")
    Accessory toEntity(AccessoryRequest request);

    @Mapping(target = "vehicleId", source = "vehicle.id")
    AccessoryResponse toResponse(Accessory accessory);

    @Named("vehicleIdToVehicle")
    default Vehicle vehicleIdToVehicle(Long vehicleId) {
        if (vehicleId == null) {
            return null;
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setId(vehicleId);
        return vehicle;
    }
}
