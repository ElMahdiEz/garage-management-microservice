package renault.group.garage_management.infrastructure.persistence.adapter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.port.out.GarageRepositoryPort;
import renault.group.garage_management.infrastructure.persistence.repository.GarageJpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public class GarageRepositoryAdapter implements GarageRepositoryPort {

    private final GarageJpaRepository garageJpaRepository;

    public GarageRepositoryAdapter(GarageJpaRepository garageJpaRepository) {
        this.garageJpaRepository = garageJpaRepository;
    }

    @Override
    public Garage save(Garage garage) {
        return garageJpaRepository.save(garage);
    }

    @Override
    public Optional<Garage> findById(Long id) {
        return garageJpaRepository.findById(id);
    }

    @Override
    public Page<Garage> findAll(Pageable pageable) {
        return garageJpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        garageJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return garageJpaRepository.existsById(id);
    }

    @Override
    public List<Garage> findByVehicleModel(String vehicleModel) {
        return garageJpaRepository.findDistinctByVehicles_ModelIgnoreCase(vehicleModel);
    }

    @Override
    public List<Garage> findByAccessoryName(String accessoryName) {
        return garageJpaRepository.findDistinctByVehicles_Accessories_NameContainingIgnoreCase(accessoryName);
    }
}
