package renault.group.garage_management.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.domain.port.out.VehicleRepositoryPort;
import renault.group.garage_management.infrastructure.persistence.repository.VehicleJpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public class VehicleRepositoryAdapter implements VehicleRepositoryPort {

    private final VehicleJpaRepository vehicleJpaRepository;

    public VehicleRepositoryAdapter(VehicleJpaRepository vehicleJpaRepository) {
        this.vehicleJpaRepository = vehicleJpaRepository;
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        return vehicleJpaRepository.save(vehicle);
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        return vehicleJpaRepository.findById(id);
    }

    @Override
    public List<Vehicle> findByGarageId(Long garageId) {
        return vehicleJpaRepository.findByGarage_Id(garageId);
    }

    @Override
    public void deleteById(Long id) {
        vehicleJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return vehicleJpaRepository.existsById(id);
    }

    @Override
    public long countByGarageId(Long garageId) {
        return vehicleJpaRepository.countByGarage_Id(garageId);
    }

    @Override
    public List<Vehicle> findByModelInGarageIds(String model, List<Long> garageIds) {
        return vehicleJpaRepository.findByModelIgnoreCaseAndGarage_IdIn(model, garageIds);
    }
}
