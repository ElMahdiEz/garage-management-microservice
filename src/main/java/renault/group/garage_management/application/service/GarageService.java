package renault.group.garage_management.application.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.port.in.GarageServicePort;
import renault.group.garage_management.domain.port.out.GarageRepositoryPort;

import java.util.List;
import java.util.Optional;

/**
 * Application service for garage management.
 *
 * <p>Provides CRUD operations and search capabilities (by vehicle model / accessory name).
 * Methods run within a transaction ({@code @Transactional}).</p>
 */
@Service
@Transactional
public class GarageService implements GarageServicePort {

    private final GarageRepositoryPort garageRepository;

    public GarageService(GarageRepositoryPort garageRepository) {
        this.garageRepository = garageRepository;
    }

    /**
     * Creates a new garage.
     *
     * @param garage garage to persist
     * @return persisted garage
     */
    @Override
    public Garage createGarage(Garage garage) {
        return garageRepository.save(garage);
    }

    /**
     * Updates an existing garage.
     *
     * @param id garage identifier
     * @param garage new values
     * @return updated garage
     * @throws ResourceNotFoundException if the garage doesn't exist
     */
    @Override
    public Garage updateGarage(Long id, Garage garage) {
        Garage existingGarage = garageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Garage.class.getName(), id));

        existingGarage.setName(garage.getName());
        existingGarage.setAddress(garage.getAddress());
        existingGarage.setPhoneNumber(garage.getPhoneNumber());
        existingGarage.setEmail(garage.getEmail());
        existingGarage.setOpeningHours(garage.getOpeningHours());

        return garageRepository.save(existingGarage);
    }

    /**
     * Deletes a garage.
     *
     * @param id garage identifier
     * @throws ResourceNotFoundException if the garage doesn't exist
     */
    @Override
    public void deleteGarage(Long id) {
        if (!garageRepository.existsById(id)) {
            throw new ResourceNotFoundException(Garage.class.getName(), id);
        }
        garageRepository.deleteById(id);
    }

    /**
     * Finds a garage by its identifier.
     *
     * @param id garage identifier
     * @return optional garage
     */
    @Override
    public Optional<Garage> getGarageById(Long id) {
        return garageRepository.findById(id);
    }

    /**
     * Lists all garages with pagination and sorting.
     *
     * @param pageable pagination/sorting
     * @return page of garages
     */
    @Override
    public Page<Garage> getAllGarages(Pageable pageable) {
        return garageRepository.findAll(pageable);
    }

    /**
     * Finds garages by vehicle model.
     *
     * @param vehicleModel vehicle model
     * @return list of matching garages
     */
    @Override
    public List<Garage> findGaragesByVehicleModel(String vehicleModel) {
        return garageRepository.findByVehicleModel(vehicleModel);
    }

    /**
     * Finds garages by accessory name.
     *
     * @param accessoryName accessory name
     * @return list of matching garages
     */
    @Override
    public List<Garage> findGaragesByAccessoryName(String accessoryName) {
        return garageRepository.findByAccessoryName(accessoryName);
    }
}

