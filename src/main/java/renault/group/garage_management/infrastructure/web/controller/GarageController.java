package renault.group.garage_management.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import renault.group.garage_management.infrastructure.web.exception.GlobalExceptionHandler;
import renault.group.garage_management.infrastructure.web.mapper.GarageMapper;

import java.util.List;
import java.util.stream.Collectors;

import static renault.group.garage_management.constants.ConstantUtils.API_GARAGES;

/**
 * REST controller exposing the API used to manage {@link Garage} resources.
 * <p>
 * Base path: {@code /api/garages}.
 */
@Tag(name = "Garages", description = "Endpoints for managing garages")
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
    @Operation(summary = "Get garage by id", description = "Returns a garage by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garage found"),
            @ApiResponse(responseCode = "404", description = "Garage not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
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
    @Operation(summary = "List garages (paged)", description = "Returns a paged list of garages.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garages returned"),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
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
    @Operation(summary = "Create a garage", description = "Creates a new garage.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Garage created"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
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
    @Operation(summary = "Update a garage", description = "Updates a garage by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garage updated"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Garage not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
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
    @Operation(summary = "Delete a garage", description = "Deletes a garage by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Garage deleted"),
            @ApiResponse(responseCode = "404", description = "Garage not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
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
    @Operation(summary = "Search garages by vehicle model", description = "Find garages that contain at least one vehicle with the given model.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garages returned"),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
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
    @Operation(summary = "Search garages by accessory name", description = "Find garages that contain at least one accessory matching the provided name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Garages returned"),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @GetMapping("/search/accessory")
    public ResponseEntity<List<GarageResponse>> searchByAccessory(@RequestParam String name) {
        List<GarageResponse> garages = garageService.findGaragesByAccessoryName(name).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(garages);
    }
}

