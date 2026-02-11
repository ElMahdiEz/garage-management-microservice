package renault.group.garage_management.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.port.in.GarageServicePort;
import renault.group.garage_management.infrastructure.web.dto.GarageRequest;
import renault.group.garage_management.infrastructure.web.dto.GarageResponse;
import renault.group.garage_management.infrastructure.web.mapper.GarageMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/garages")
public class GarageController {

    private final GarageServicePort garageService;
    private final GarageMapper mapper;

    public GarageController(GarageServicePort garageService, GarageMapper mapper) {
        this.garageService = garageService;
        this.mapper = mapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<GarageResponse> getGarageById(@PathVariable Long id) {
        return garageService.getGarageById(id)
                .map(garage -> ResponseEntity.ok(mapper.toResponse(garage)))
                .orElseThrow(() -> new ResourceNotFoundException(Garage.class.getName(), id));
    }

    @GetMapping
    public ResponseEntity<Page<GarageResponse>> getAllGarages(@PageableDefault(size = 10, sort = "name") Pageable pageable) {
        Page<GarageResponse> garages = garageService.getAllGarages(pageable)
                .map(mapper::toResponse);
        return ResponseEntity.ok(garages);
    }

    @PostMapping
    public ResponseEntity<GarageResponse> createGarage(@Valid @RequestBody GarageRequest request) {
        Garage garage = mapper.toEntity(request);
        Garage createdGarage = garageService.createGarage(garage);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(createdGarage));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GarageResponse> updateGarage(@PathVariable Long id, @Valid @RequestBody GarageRequest request) {
        Garage garage = mapper.toEntity(request);
        Garage updatedGarage = garageService.updateGarage(id, garage);
        return ResponseEntity.ok(mapper.toResponse(updatedGarage));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGarage(@PathVariable Long id) {
        garageService.deleteGarage(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/vehicle-model")
    public ResponseEntity<List<GarageResponse>> searchByVehicleModel(@RequestParam String model) {
        List<GarageResponse> garages = garageService.findGaragesByVehicleModel(model).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(garages);
    }

    @GetMapping("/search/accessory")
    public ResponseEntity<List<GarageResponse>> searchByAccessory(@RequestParam String name) {
        List<GarageResponse> garages = garageService.findGaragesByAccessoryName(name).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(garages);
    }
}

