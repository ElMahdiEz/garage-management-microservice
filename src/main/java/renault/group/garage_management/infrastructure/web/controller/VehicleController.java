package renault.group.garage_management.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.domain.port.in.VehicleServicePort;
import renault.group.garage_management.infrastructure.web.dto.VehicleModelInGaragesRequest;
import renault.group.garage_management.infrastructure.web.dto.VehicleRequest;
import renault.group.garage_management.infrastructure.web.dto.VehicleResponse;
import renault.group.garage_management.infrastructure.web.mapper.VehicleMapper;

import java.util.List;
import java.util.stream.Collectors;

import static renault.group.garage_management.constants.ConstantUtils.API_VEHICLES;

/**
 * REST controller exposing the API used to manage {@link Vehicle} resources.
 * <p>
 * Base path: {@code /api/vehicles}.
 * <p>
 * Error convention:
 * missing resources typically trigger a {@link ResourceNotFoundException},
 * handled by {@link renault.group.garage_management.infrastructure.web.exception.GlobalExceptionHandler}.
 */
@RestController
@RequestMapping(API_VEHICLES)
public class VehicleController {

    private final VehicleServicePort vehicleService;
    private final VehicleMapper mapper;

    public VehicleController(VehicleServicePort vehicleService, VehicleMapper mapper) {
        this.vehicleService = vehicleService;
        this.mapper = mapper;
    }

    /**
     * Retrieves a vehicle by its identifier.
     *
     * @param id vehicle identifier
     * @return 200 with the vehicle, or 404 if it doesn't exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long id) {
        return vehicleService.getVehicleById(id)
                .map(vehicle -> ResponseEntity.ok(mapper.toResponse(vehicle)))
                .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class.getName(), id));
    }

    /**
     * Lists vehicles attached to a garage.
     *
     * @param garageId garage identifier
     * @return 200 with the list (possibly empty), or 404 if the garage doesn't exist
     */
    @GetMapping("/garage/{garageId}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByGarage(@PathVariable Long garageId) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByGarageId(garageId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(vehicles);
    }

    /**
     * Searches vehicles by model within a list of garages.
     *
     * @param request search payload (model required, list of garage IDs required)
     * @return 200 with the list (possibly empty)
     * @throws renault.group.garage_management.domain.exception.BusinessException if the model or garage ID list is invalid
     */
    @PostMapping("/search/model-in-garages")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByModelInGarages(@Valid @RequestBody VehicleModelInGaragesRequest request) {

        List<VehicleResponse> vehicles = vehicleService
                .getVehiclesByModelInGarages(request.model(), request.garageIds())
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(vehicles);
    }

    /**
     * Creates a vehicle.
     * <p>
     * If a garage is provided, the garage existence and capacity are validated.
     *
     * @param request creation payload (validated with {@code @Valid})
     * @return 201 with the created vehicle
     */
    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest request) {
        Vehicle vehicle = mapper.toEntity(request);
        Vehicle createdVehicle = vehicleService.createVehicle(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(createdVehicle));
    }

    /**
     * Updates an existing vehicle.
     *
     * @param id vehicle identifier
     * @param request update payload (validated with {@code @Valid})
     * @return 200 with the updated vehicle, or 404 if it doesn't exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        Vehicle vehicle = mapper.toEntity(request);
        Vehicle updatedVehicle = vehicleService.updateVehicle(id, vehicle);
        return ResponseEntity.ok(mapper.toResponse(updatedVehicle));
    }

    /**
     * Deletes a vehicle.
     *
     * @param id vehicle identifier
     * @return 204 if deleted, or 404 if it doesn't exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }
}
