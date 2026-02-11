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

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleServicePort vehicleService;
    private final VehicleMapper mapper;

    public VehicleController(VehicleServicePort vehicleService, VehicleMapper mapper) {
        this.vehicleService = vehicleService;
        this.mapper = mapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long id) {
        return vehicleService.getVehicleById(id)
                .map(vehicle -> ResponseEntity.ok(mapper.toResponse(vehicle)))
                .orElseThrow(() -> new ResourceNotFoundException(Vehicle.class.getName(), id));
    }

    @GetMapping("/garage/{garageId}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByGarage(@PathVariable Long garageId) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByGarageId(garageId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(vehicles);
    }

    @PostMapping("/search/model-in-garages")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByModelInGarages(@Valid @RequestBody VehicleModelInGaragesRequest request) {

        List<VehicleResponse> vehicles = vehicleService
                .getVehiclesByModelInGarages(request.model(), request.garageIds())
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(vehicles);
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest request) {
        Vehicle vehicle = mapper.toEntity(request);
        Vehicle createdVehicle = vehicleService.createVehicle(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(createdVehicle));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        Vehicle vehicle = mapper.toEntity(request);
        Vehicle updatedVehicle = vehicleService.updateVehicle(id, vehicle);
        return ResponseEntity.ok(mapper.toResponse(updatedVehicle));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }
}
