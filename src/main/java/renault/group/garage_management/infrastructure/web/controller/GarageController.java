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

import static renault.group.garage_management.constants.ConstantUtils.API_GARAGES;

/**
 * REST controller exposing the API used to manage {@link Garage} resources.
 * <p>
 * Base path: {@code /api/garages}.
 */
@RestController
@RequestMapping(API_GARAGES)
public class GarageController {

    private final GarageServicePort garageService;
    private final GarageMapper mapper;

    public GarageController(GarageServicePort garageService, GarageMapper mapper) {
        this.garageService = garageService;
        this.mapper = mapper;
    }

    /**
     * Retrieves a garage by its identifier.
     *
     * @param id garage identifier
     * @return 200 with the resource, or 404 if the garage doesn't exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<GarageResponse> getGarageById(@PathVariable Long id) {
        return garageService.getGarageById(id)
                .map(garage -> ResponseEntity.ok(mapper.toResponse(garage)))
                .orElseThrow(() -> new ResourceNotFoundException(Garage.class.getName(), id));
    }

    /**
     * Returns a paged list of garages.
     *
     * @param pageable pagination/sorting settings (default: size=10, sort by name)
     * @return 200 with a page of garages
     */
    @GetMapping
    public ResponseEntity<Page<GarageResponse>> getAllGarages(@PageableDefault(size = 10, sort = "name") Pageable pageable) {
        Page<GarageResponse> garages = garageService.getAllGarages(pageable)
                .map(mapper::toResponse);
        return ResponseEntity.ok(garages);
    }

    /**
     * Creates a garage.
     *
     * @param request creation payload (validated with {@code @Valid})
     * @return 201 with the created garage
     */
    @PostMapping
    public ResponseEntity<GarageResponse> createGarage(@Valid @RequestBody GarageRequest request) {
        Garage garage = mapper.toEntity(request);
        Garage createdGarage = garageService.createGarage(garage);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(createdGarage));
    }

    /**
     * Updates an existing garage.
     *
     * @param id garage identifier
     * @param request update payload (validated with {@code @Valid})
     * @return 200 with the updated garage, or 404 if the garage doesn't exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<GarageResponse> updateGarage(@PathVariable Long id, @Valid @RequestBody GarageRequest request) {
        Garage garage = mapper.toEntity(request);
        Garage updatedGarage = garageService.updateGarage(id, garage);
        return ResponseEntity.ok(mapper.toResponse(updatedGarage));
    }

    /**
     * Deletes a garage.
     *
     * @param id garage identifier
     * @return 204 if deleted, or 404 if the garage doesn't exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGarage(@PathVariable Long id) {
        garageService.deleteGarage(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Searches garages that contain at least one vehicle with the given model.
     *
     * @param model vehicle model (query parameter)
     * @return 200 with the list (possibly empty)
     */
    @GetMapping("/search/vehicle-model")
    public ResponseEntity<List<GarageResponse>> searchByVehicleModel(@RequestParam String model) {
        List<GarageResponse> garages = garageService.findGaragesByVehicleModel(model).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(garages);
    }

    /**
     * Searches garages that contain at least one accessory matching the provided name.
     *
     * @param name accessory name (or fragment)
     * @return 200 with the list (possibly empty)
     */
    @GetMapping("/search/accessory")
    public ResponseEntity<List<GarageResponse>> searchByAccessory(@RequestParam String name) {
        List<GarageResponse> garages = garageService.findGaragesByAccessoryName(name).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(garages);
    }
}

