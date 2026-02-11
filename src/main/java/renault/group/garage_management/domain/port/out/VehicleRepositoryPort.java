package renault.group.garage_management.domain.port.out;

import renault.group.garage_management.domain.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepositoryPort {

    Vehicle save(Vehicle vehicle);

    Optional<Vehicle> findById(Long id);

    List<Vehicle> findByGarageId(Long garageId);

    List<Vehicle> findByModelInGarageIds(String model, List<Long> garageIds);

    void deleteById(Long id);

    boolean existsById(Long id);

    long countByGarageId(Long garageId);
}
