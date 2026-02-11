package renault.group.garage_management.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import renault.group.garage_management.domain.model.Garage;

import java.util.List;

public interface GarageJpaRepository extends JpaRepository<Garage, Long> {

    List<Garage> findDistinctByVehicles_ModelIgnoreCase(String model);

    List<Garage> findDistinctByVehicles_Accessories_NameContainingIgnoreCase(String accessoryName);
}
