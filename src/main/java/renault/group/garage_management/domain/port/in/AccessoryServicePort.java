package renault.group.garage_management.domain.port.in;

import renault.group.garage_management.domain.model.Accessory;

import java.util.List;
import java.util.Optional;

public interface AccessoryServicePort {

    Accessory createAccessory(Accessory accessory);

    Accessory updateAccessory(Long id, Accessory accessory);

    void deleteAccessory(Long id);

    Optional<Accessory> getAccessoryById(Long id);

    List<Accessory> getAccessoriesByVehicleId(Long vehicleId);
}

