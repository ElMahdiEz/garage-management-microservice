package renault.group.garage_management.domain.port.out;

import renault.group.garage_management.domain.model.Accessory;

import java.util.List;
import java.util.Optional;

public interface AccessoryRepositoryPort {

    Accessory save(Accessory accessory);

    Optional<Accessory> findById(Long id);

    List<Accessory> findByVehicleId(Long vehicleId);

    void deleteById(Long id);

    boolean existsById(Long id);
}

