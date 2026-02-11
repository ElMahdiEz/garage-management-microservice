package renault.group.garage_management.domain.port.in;

import renault.group.garage_management.domain.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleServicePort {

    Vehicle createVehicle(Vehicle vehicle);

    Vehicle updateVehicle(Long id, Vehicle vehicle);

    void deleteVehicle(Long id);

    Optional<Vehicle> getVehicleById(Long id);

    List<Vehicle> getVehiclesByGarageId(Long garageId);

    /**
     * Liste tous les véhicules d'un modèle donné présents dans plusieurs garages.
     *
     * @param model le modèle recherché (ignore case)
     * @param garageIds liste des identifiants des garages à prendre en compte
     */
    List<Vehicle> getVehiclesByModelInGarages(String model, List<Long> garageIds);
}
