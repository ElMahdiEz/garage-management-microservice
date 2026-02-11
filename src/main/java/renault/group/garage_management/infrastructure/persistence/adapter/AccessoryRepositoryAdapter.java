package renault.group.garage_management.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;
import renault.group.garage_management.domain.model.Accessory;
import renault.group.garage_management.domain.port.out.AccessoryRepositoryPort;
import renault.group.garage_management.infrastructure.persistence.repository.AccessoryJpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccessoryRepositoryAdapter implements AccessoryRepositoryPort {

    private final AccessoryJpaRepository accessoryJpaRepository;

    public AccessoryRepositoryAdapter(AccessoryJpaRepository accessoryJpaRepository) {
        this.accessoryJpaRepository = accessoryJpaRepository;
    }

    @Override
    public Accessory save(Accessory accessory) {
        return accessoryJpaRepository.save(accessory);
    }

    @Override
    public Optional<Accessory> findById(Long id) {
        return accessoryJpaRepository.findById(id);
    }

    @Override
    public List<Accessory> findByVehicleId(Long vehicleId) {
        return accessoryJpaRepository.findByVehicle_Id(vehicleId);
    }

    @Override
    public void deleteById(Long id) {
        accessoryJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return accessoryJpaRepository.existsById(id);
    }
}

