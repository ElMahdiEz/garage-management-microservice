package renault.group.garage_management.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import renault.group.garage_management.domain.model.Vehicle;

import java.util.List;

public interface VehicleJpaRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByGarage_Id(Long garageId);

    List<Vehicle> findByModelIgnoreCaseAndGarage_IdIn(String model, List<Long> garageIds);

    long countByGarage_Id(Long garageId);
}
