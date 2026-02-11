package renault.group.garage_management.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Accessory;
import renault.group.garage_management.domain.port.in.AccessoryServicePort;
import renault.group.garage_management.infrastructure.web.dto.AccessoryRequest;
import renault.group.garage_management.infrastructure.web.dto.AccessoryResponse;
import renault.group.garage_management.infrastructure.web.mapper.AccessoryMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accessories")
public class AccessoryController {

    private final AccessoryServicePort accessoryService;
    private final AccessoryMapper mapper;

    public AccessoryController(AccessoryServicePort accessoryService, AccessoryMapper mapper) {
        this.accessoryService = accessoryService;
        this.mapper = mapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccessoryResponse> getAccessoryById(@PathVariable Long id) {
        return accessoryService.getAccessoryById(id)
                .map(acc -> ResponseEntity.ok(mapper.toResponse(acc)))
                .orElseThrow(() -> new ResourceNotFoundException(Accessory.class.getName(), id));
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<AccessoryResponse>> getAccessoriesByVehicle(@PathVariable Long vehicleId) {
        List<AccessoryResponse> accessories = accessoryService.getAccessoriesByVehicleId(vehicleId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(accessories);
    }

    @PostMapping
    public ResponseEntity<AccessoryResponse> createAccessory(@Valid @RequestBody AccessoryRequest request) {
        Accessory accessory = mapper.toEntity(request);
        Accessory createdAccessory = accessoryService.createAccessory(accessory);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(createdAccessory));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccessoryResponse> updateAccessory(@PathVariable Long id,
                                                             @Valid @RequestBody AccessoryRequest request) {
        Accessory accessory = mapper.toEntity(request);
        Accessory updatedAccessory = accessoryService.updateAccessory(id, accessory);
        return ResponseEntity.ok(mapper.toResponse(updatedAccessory));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccessory(@PathVariable Long id) {
        accessoryService.deleteAccessory(id);
        return ResponseEntity.noContent().build();
    }
}

