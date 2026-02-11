package renault.group.garage_management.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import renault.group.garage_management.domain.model.Accessory;

import java.util.List;

public interface AccessoryJpaRepository extends JpaRepository<Accessory, Long> {

    List<Accessory> findByVehicle_Id(Long vehicleId);
}

