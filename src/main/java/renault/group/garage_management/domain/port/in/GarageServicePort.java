package renault.group.garage_management.domain.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import renault.group.garage_management.domain.model.Garage;

import java.util.List;
import java.util.Optional;

public interface GarageServicePort {

    Garage createGarage(Garage garage);

    Garage updateGarage(Long id, Garage garage);

    void deleteGarage(Long id);

    Optional<Garage> getGarageById(Long id);

    Page<Garage> getAllGarages(Pageable pageable);

    List<Garage> findGaragesByVehicleModel(String vehicleModel);

    List<Garage> findGaragesByAccessoryName(String accessoryName);
}

