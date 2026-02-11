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

@Service
@Transactional
public class GarageService implements GarageServicePort {

    private final GarageRepositoryPort garageRepository;

    public GarageService(GarageRepositoryPort garageRepository) {
        this.garageRepository = garageRepository;
    }

    @Override
    public Garage createGarage(Garage garage) {
        return garageRepository.save(garage);
    }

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

    @Override
    public void deleteGarage(Long id) {
        if (!garageRepository.existsById(id)) {
            throw new ResourceNotFoundException(Garage.class.getName(), id);
        }
        garageRepository.deleteById(id);
    }

    @Override
    public Optional<Garage> getGarageById(Long id) {
        return garageRepository.findById(id);
    }

    @Override
    public Page<Garage> getAllGarages(Pageable pageable) {
        return garageRepository.findAll(pageable);
    }

    @Override
    public List<Garage> findGaragesByVehicleModel(String vehicleModel) {
        return garageRepository.findByVehicleModel(vehicleModel);
    }

    @Override
    public List<Garage> findGaragesByAccessoryName(String accessoryName) {
        return garageRepository.findByAccessoryName(accessoryName);
    }
}

