package renault.group.garage_management.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Accessory;
import renault.group.garage_management.domain.port.in.AccessoryServicePort;
import renault.group.garage_management.infrastructure.web.dto.AccessoryRequest;
import renault.group.garage_management.infrastructure.web.dto.AccessoryResponse;
import renault.group.garage_management.infrastructure.web.exception.GlobalExceptionHandler;
import renault.group.garage_management.infrastructure.web.mapper.AccessoryMapper;

import java.util.List;
import java.util.stream.Collectors;

import static renault.group.garage_management.constants.ConstantUtils.API_ACCESSORIES;

/**
 * REST controller exposing the API used to manage {@link renault.group.garage_management.domain.model.Accessory} resources.
 * <p>
 * Base path: {@code /api/accessories}.
 */
@Tag(name = "Accessories", description = "Endpoints for managing accessories")
@RestController
@RequestMapping(API_ACCESSORIES)
public class AccessoryController {

    private final AccessoryServicePort accessoryService;
    private final AccessoryMapper mapper;

    public AccessoryController(AccessoryServicePort accessoryService, AccessoryMapper mapper) {
        this.accessoryService = accessoryService;
        this.mapper = mapper;
    }

    /**
     * Retrieves an accessory by its identifier.
     *
     * @param id accessory identifier
     * @return 200 with the accessory, or 404 if it doesn't exist
     */
    @Operation(summary = "Get accessory by id", description = "Returns an accessory by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accessory found"),
            @ApiResponse(responseCode = "404", description = "Accessory not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<AccessoryResponse> getAccessoryById(@PathVariable Long id) {
        return accessoryService.getAccessoryById(id)
                .map(acc -> ResponseEntity.ok(mapper.toResponse(acc)))
                .orElseThrow(() -> new ResourceNotFoundException(Accessory.class.getName(), id));
    }

    /**
     * Lists the accessories for a vehicle.
     *
     * @param vehicleId vehicle identifier
     * @return 200 with the list (possibly empty), or 404 if the vehicle doesn't exist
     */
    @Operation(summary = "List accessories for a vehicle", description = "Returns all accessories attached to a vehicle.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accessories returned"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<AccessoryResponse>> getAccessoriesByVehicle(@PathVariable Long vehicleId) {
        List<AccessoryResponse> accessories = accessoryService.getAccessoriesByVehicleId(vehicleId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(accessories);
    }

    /**
     * Creates an accessory attached to a vehicle.
     *
     * @param request creation payload (validated with {@code @Valid})
     * @return 201 with the created accessory
     */
    @Operation(summary = "Create an accessory", description = "Creates an accessory attached to an existing vehicle.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Accessory created"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Vehicle not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<AccessoryResponse> createAccessory(@Valid @RequestBody AccessoryRequest request) {
        Accessory accessory = mapper.toEntity(request);
        Accessory createdAccessory = accessoryService.createAccessory(accessory);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(createdAccessory));
    }

    /**
     * Updates an accessory.
     * <p>
     * If the vehicle changes, the new vehicle must exist.
     *
     * @param id accessory identifier
     * @param request update payload (validated with {@code @Valid})
     * @return 200 with the updated accessory, or 404 if the accessory (or the new vehicle) doesn't exist
     */
    @Operation(summary = "Update an accessory", description = "Updates an accessory. If the vehicle changes, the new vehicle must exist.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accessory updated"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Accessory (or vehicle) not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<AccessoryResponse> updateAccessory(@PathVariable Long id,
                                                             @Valid @RequestBody AccessoryRequest request) {
        Accessory accessory = mapper.toEntity(request);
        Accessory updatedAccessory = accessoryService.updateAccessory(id, accessory);
        return ResponseEntity.ok(mapper.toResponse(updatedAccessory));
    }

    /**
     * Deletes an accessory.
     *
     * @param id accessory identifier
     * @return 204 if deleted, or 404 if it doesn't exist
     */
    @Operation(summary = "Delete an accessory", description = "Deletes an accessory by its identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Accessory deleted"),
            @ApiResponse(responseCode = "404", description = "Accessory not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccessory(@PathVariable Long id) {
        accessoryService.deleteAccessory(id);
        return ResponseEntity.noContent().build();
    }
}

