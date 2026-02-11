package renault.group.garage_management.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Accessory;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.domain.port.in.AccessoryServicePort;
import renault.group.garage_management.domain.port.out.AccessoryRepositoryPort;
import renault.group.garage_management.domain.port.out.VehicleRepositoryPort;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AccessoryService implements AccessoryServicePort {

    private final AccessoryRepositoryPort accessoryRepository;
    private final VehicleRepositoryPort vehicleRepository;

    public AccessoryService(AccessoryRepositoryPort accessoryRepository, VehicleRepositoryPort vehicleRepository) {
        this.accessoryRepository = accessoryRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public Accessory createAccessory(Accessory accessory) {
        Vehicle vehicle = accessory.getVehicle();
        Long vehicleId = vehicle != null ? vehicle.getId() : null;
        validateVehicleExists(vehicleId);
        return accessoryRepository.save(accessory);
    }

    @Override
    public Accessory updateAccessory(Long id, Accessory accessory) {
        Accessory existingAccessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Accessory.class.getName(), id));

        Vehicle newVehicle = accessory.getVehicle();
        Long newVehicleId = newVehicle != null ? newVehicle.getId() : null;

        Vehicle existingVehicle = existingAccessory.getVehicle();
        Long existingVehicleId = existingVehicle != null ? existingVehicle.getId() : null;

        if (newVehicleId != null && !newVehicleId.equals(existingVehicleId)) {
            validateVehicleExists(newVehicleId);
            Vehicle loadedVehicle = vehicleRepository.findById(newVehicleId)
                    .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class.getName(), newVehicleId));
            existingAccessory.setVehicle(loadedVehicle);
        }

        existingAccessory.setName(accessory.getName());
        existingAccessory.setDescription(accessory.getDescription());
        existingAccessory.setPrice(accessory.getPrice());
        existingAccessory.setType(accessory.getType());

        return accessoryRepository.save(existingAccessory);
    }

    @Override
    public void deleteAccessory(Long id) {
        if (!accessoryRepository.existsById(id)) {
            throw new ResourceNotFoundException(Accessory.class.getName(), id);
        }
        accessoryRepository.deleteById(id);
    }

    @Override
    public Optional<Accessory> getAccessoryById(Long id) {
        return accessoryRepository.findById(id);
    }

    @Override
    public List<Accessory> getAccessoriesByVehicleId(Long vehicleId) {
        validateVehicleExists(vehicleId);
        return accessoryRepository.findByVehicleId(vehicleId);
    }

    private void validateVehicleExists(Long vehicleId) {
        if (vehicleId == null || !vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException(Vehicle.class.getName(), vehicleId);
        }
    }
}
