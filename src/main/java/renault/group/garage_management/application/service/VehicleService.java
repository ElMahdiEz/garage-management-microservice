package renault.group.garage_management.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import renault.group.garage_management.domain.event.VehicleCreatedEvent;
import renault.group.garage_management.domain.exception.BusinessException;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.domain.port.in.VehicleServicePort;
import renault.group.garage_management.domain.port.out.GarageRepositoryPort;
import renault.group.garage_management.domain.port.out.VehicleEventPublisher;
import renault.group.garage_management.domain.port.out.VehicleRepositoryPort;

import java.util.List;
import java.util.Optional;

import static renault.group.garage_management.constants.ConstantUtils.ERROR_GARAGE_CAPACITY_EXCEEDED;
import static renault.group.garage_management.constants.ConstantUtils.ERROR_INVALID_GARAGE_IDS;
import static renault.group.garage_management.constants.ConstantUtils.ERROR_INVALID_MODEL;

/**
 * Application service implementing the "vehicle management" use cases.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Create / update / delete vehicles</li>
 *   <li>Enforce garage-related business rules (existence, capacity)</li>
 *   <li>Publish a creation event ({@link VehicleCreatedEvent})</li>
 * </ul>
 *
 * Transactions: the class is annotated with {@code @Transactional}; methods run within a transaction.
 */
@Service
@Transactional
public class VehicleService implements VehicleServicePort {

    private final VehicleRepositoryPort vehicleRepository;
    private final GarageRepositoryPort garageRepository;
    private final VehicleEventPublisher vehicleEventPublisher;

    public VehicleService(VehicleRepositoryPort vehicleRepository,
                          GarageRepositoryPort garageRepository,
                          VehicleEventPublisher vehicleEventPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.garageRepository = garageRepository;
        this.vehicleEventPublisher = vehicleEventPublisher;
    }

    /**
     * Creates a vehicle.
     * <p>
     * Rules: if a garage is associated, it must exist and must not exceed
     * {@link Garage#MAX_VEHICLE_CAPACITY}.
     * <p>
     * Side effect: publishes a {@link VehicleCreatedEvent}.
     *
     * @param vehicle vehicle to create
     * @return persisted vehicle
     * @throws ResourceNotFoundException if the associated garage doesn't exist
     * @throws BusinessException if the garage maximum capacity is reached
     */
    @Override
    public Vehicle createVehicle(Vehicle vehicle) {
        Garage associatedGarage = vehicle.getGarage();

        if (associatedGarage != null) {
            validateGarageExists(associatedGarage.getId());
            validateGarageCapacity(associatedGarage.getId());
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Publish creation event
        VehicleCreatedEvent event = new VehicleCreatedEvent(
                savedVehicle.getId(),
                savedVehicle.getBrand(),
                savedVehicle.getModel(),
                savedVehicle.getYear(),
                savedVehicle.getFuelType().name(),
                savedVehicle.getGarage() != null ? savedVehicle.getGarage().getId() : null
        );
        vehicleEventPublisher.publish(event);

        return savedVehicle;
    }

    /**
     * Updates an existing vehicle.
     * <p>
     * If the garage changes, the new garage must exist and have available capacity.
     *
     * @param id vehicle identifier
     * @param vehicle new representation (business fields)
     * @return persisted vehicle after update
     * @throws ResourceNotFoundException if the vehicle (or the new garage) doesn't exist
     * @throws BusinessException if the new garage maximum capacity is reached
     */
    @Override
    public Vehicle updateVehicle(Long id, Vehicle vehicle) {
        Vehicle existingVehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class.getName(), id));

        Garage existVehicleGarage = existingVehicle.getGarage();
        Garage newGarage = vehicle.getGarage();
        Long newGarageId = newGarage != null ? newGarage.getId() : null;

        // If the garage is changed, validate the new garage and update the association
        if (newGarageId != null && existVehicleGarage != null && !newGarageId.equals(existVehicleGarage.getId())) {
            validateGarageExists(newGarageId);
            validateGarageCapacity(newGarageId);
            Garage savedGarage = garageRepository.findById(newGarageId)
                    .orElseThrow(() -> new ResourceNotFoundException(Garage.class.getName(), newGarageId));
            existingVehicle.setGarage(savedGarage);
        }

        existingVehicle.setBrand(vehicle.getBrand());
        existingVehicle.setModel(vehicle.getModel());
        existingVehicle.setYear(vehicle.getYear());
        existingVehicle.setFuelType(vehicle.getFuelType());

        return vehicleRepository.save(existingVehicle);
    }

    /**
     * Deletes a vehicle.
     *
     * @param id vehicle identifier
     * @throws ResourceNotFoundException if the vehicle doesn't exist
     */
    @Override
    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException(Vehicle.class.getName(), id);
        }
        vehicleRepository.deleteById(id);
    }

    /**
     * Gets a vehicle by its identifier.
     *
     * @param id vehicle identifier
     * @return optional vehicle
     */
    @Override
    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    /**
     * Lists the vehicles of a garage.
     *
     * @param garageId garage identifier
     * @return list (possibly empty)
     * @throws ResourceNotFoundException if the garage doesn't exist
     */
    @Override
    public List<Vehicle> getVehiclesByGarageId(Long garageId) {
        validateGarageExists(garageId);
        return vehicleRepository.findByGarageId(garageId);
    }

    /**
     * Searches vehicles by model within a list of garages.
     *
     * @param model vehicle model (required)
     * @param garageIds garage identifiers (required)
     * @return list (possibly empty)
     * @throws BusinessException if parameters are invalid
     */
    @Override
    public List<Vehicle> getVehiclesByModelInGarages(String model, List<Long> garageIds) {
        if (model == null || model.isBlank()) {
            throw new BusinessException(ERROR_INVALID_MODEL, "Le modèle est obligatoire");
        }
        if (garageIds == null || garageIds.isEmpty()) {
            throw new BusinessException(ERROR_INVALID_GARAGE_IDS, "La liste des garages est obligatoire");
        }

        return vehicleRepository.findByModelInGarageIds(model, garageIds);
    }

    /**
     * Validates that a garage exists by its identifier.
     *
     * @param garageId garage identifier
     */
    private void validateGarageExists(Long garageId) {
        if (!garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException(Garage.class.getName(), garageId);
        }
    }

    /**
     * Validates that a garage has not reached its maximum vehicle capacity.
     *
     * @param garageId garage identifier
     * @throws BusinessException if the garage has reached its maximum capacity
     */
    private void validateGarageCapacity(Long garageId) {
        long currentCount = vehicleRepository.countByGarageId(garageId);
        if (currentCount >= Garage.MAX_VEHICLE_CAPACITY) {
            throw new BusinessException(ERROR_GARAGE_CAPACITY_EXCEEDED,
                    String.format("Le garage avec l'id %d a atteint sa capacité maximale de %d véhicules",
                            garageId, Garage.MAX_VEHICLE_CAPACITY));
        }
    }
}
