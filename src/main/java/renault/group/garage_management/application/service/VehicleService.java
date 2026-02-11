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

    @Override
    public Vehicle createVehicle(Vehicle vehicle) {
        Garage associatedGarage = vehicle.getGarage();

        if (associatedGarage != null) {
            validateGarageExists(associatedGarage.getId());
            validateGarageCapacity(associatedGarage.getId());
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Publication de l'événement de création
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

    @Override
    public Vehicle updateVehicle(Long id, Vehicle vehicle) {
        Vehicle existingVehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class.getName(), id));

        Garage existVehicleGarage = existingVehicle.getGarage();
        Garage newGarage = vehicle.getGarage();
        Long newGarageId = newGarage != null ? newGarage.getId() : null;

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

    @Override
    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException(Vehicle.class.getName(), id);
        }
        vehicleRepository.deleteById(id);
    }

    @Override
    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    @Override
    public List<Vehicle> getVehiclesByGarageId(Long garageId) {
        validateGarageExists(garageId);
        return vehicleRepository.findByGarageId(garageId);
    }

    @Override
    public List<Vehicle> getVehiclesByModelInGarages(String model, List<Long> garageIds) {
        if (model == null || model.isBlank()) {
            throw new BusinessException("INVALID_MODEL", "Le modèle est obligatoire");
        }
        if (garageIds == null || garageIds.isEmpty()) {
            throw new BusinessException("INVALID_GARAGE_IDS", "La liste des garages est obligatoire");
        }

        return vehicleRepository.findByModelInGarageIds(model, garageIds);
    }

    private void validateGarageExists(Long garageId) {
        if (!garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException(Garage.class.getName(), garageId);
        }
    }

    private void validateGarageCapacity(Long garageId) {
        long currentCount = vehicleRepository.countByGarageId(garageId);
        if (currentCount >= Garage.MAX_VEHICLE_CAPACITY) {
            throw new BusinessException("GARAGE_CAPACITY_EXCEEDED",
                    String.format("Le garage avec l'id %d a atteint sa capacité maximale de %d véhicules",
                            garageId, Garage.MAX_VEHICLE_CAPACITY));
        }
    }
}
