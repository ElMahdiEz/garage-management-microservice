package renault.group.garage_management.domain.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import renault.group.garage_management.domain.model.Garage;

import java.util.List;
import java.util.Optional;

public interface GarageRepositoryPort {

    Garage save(Garage garage);

    Optional<Garage> findById(Long id);

    Page<Garage> findAll(Pageable pageable);

    void deleteById(Long id);

    boolean existsById(Long id);

    List<Garage> findByVehicleModel(String vehicleModel);

    List<Garage> findByAccessoryName(String accessoryName);
}

