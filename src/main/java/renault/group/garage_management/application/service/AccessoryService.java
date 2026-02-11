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

/**
 * Application service for accessory management.
 *
 * <p>Key rule: an accessory is always attached to an existing vehicle.</p>
 */
@Service
@Transactional
public class AccessoryService implements AccessoryServicePort {

    private final AccessoryRepositoryPort accessoryRepository;
    private final VehicleRepositoryPort vehicleRepository;

    public AccessoryService(AccessoryRepositoryPort accessoryRepository, VehicleRepositoryPort vehicleRepository) {
        this.accessoryRepository = accessoryRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Creates an accessory.
     *
     * @param accessory accessory to persist (must reference an existing vehicle)
     * @return persisted accessory
     * @throws ResourceNotFoundException if the referenced vehicle doesn't exist
     */
    @Override
    public Accessory createAccessory(Accessory accessory) {
        Vehicle vehicle = accessory.getVehicle();
        Long vehicleId = vehicle != null ? vehicle.getId() : null;
        validateVehicleExists(vehicleId);
        return accessoryRepository.save(accessory);
    }

    /**
     * Updates an accessory.
     *
     * <p>If the vehicle changes, the new vehicle must exist.</p>
     *
     * @param id accessory identifier
     * @param accessory new values
     * @return updated accessory
     * @throws ResourceNotFoundException if the accessory (or the referenced vehicle) doesn't exist
     */
    @Override
    public Accessory updateAccessory(Long id, Accessory accessory) {
        Accessory existingAccessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Accessory.class.getName(), id));

        Vehicle newVehicle = accessory.getVehicle();
        Long newVehicleId = newVehicle != null ? newVehicle.getId() : null;

        Vehicle existingVehicle = existingAccessory.getVehicle();
        Long existingVehicleId = existingVehicle != null ? existingVehicle.getId() : null;

        // If the vehicle is changed, validate the new one exists and update the association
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

    /**
     * Deletes an accessory.
     *
     * @param id accessory identifier
     * @throws ResourceNotFoundException if the accessory doesn't exist
     */
    @Override
    public void deleteAccessory(Long id) {
        if (!accessoryRepository.existsById(id)) {
            throw new ResourceNotFoundException(Accessory.class.getName(), id);
        }
        accessoryRepository.deleteById(id);
    }

    /**
     * Gets an accessory by its identifier.
     *
     * @param id accessory identifier
     * @return optional accessory
     */
    @Override
    public Optional<Accessory> getAccessoryById(Long id) {
        return accessoryRepository.findById(id);
    }

    /**
     * Gets the list of accessories for a given vehicle.
     *
     * @param vehicleId vehicle identifier
     * @return accessory list for the vehicle
     * @throws ResourceNotFoundException if the vehicle doesn't exist
     */
    @Override
    public List<Accessory> getAccessoriesByVehicleId(Long vehicleId) {
        validateVehicleExists(vehicleId);
        return accessoryRepository.findByVehicleId(vehicleId);
    }

    /**
     * Validates that a vehicle with the given identifier exists.
     *
     * @param vehicleId vehicle identifier
     * @throws ResourceNotFoundException if the vehicle doesn't exist
     */
    private void validateVehicleExists(Long vehicleId) {
        if (vehicleId == null || !vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException(Vehicle.class.getName(), vehicleId);
        }
    }
}
