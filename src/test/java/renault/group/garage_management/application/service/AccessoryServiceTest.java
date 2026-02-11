package renault.group.garage_management.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Accessory;
import renault.group.garage_management.domain.model.AccessoryType;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.domain.port.out.AccessoryRepositoryPort;
import renault.group.garage_management.domain.port.out.VehicleRepositoryPort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccessoryServiceTest {

    @Mock
    private AccessoryRepositoryPort accessoryRepository;

    @Mock
    private VehicleRepositoryPort vehicleRepository;

    @InjectMocks
    private AccessoryService accessoryService;

    private Accessory accessory;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setBrand("Renault");

        accessory = new Accessory();
        accessory.setId(1L);
        accessory.setName("GPS");
        accessory.setDescription("Système de navigation");
        accessory.setPrice(299.99);
        accessory.setType(AccessoryType.DASHCAM);
        accessory.setVehicle(vehicle);
    }

    @Test
    @DisplayName("Doit créer un accessoire")
    void shouldCreateAccessory() {
        // Given
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        when(accessoryRepository.save(any(Accessory.class))).thenReturn(accessory);

        Vehicle newVehicle = new Vehicle();
        newVehicle.setId(1L);

        Accessory newAccessory = new Accessory();
        newAccessory.setName("GPS");
        newAccessory.setVehicle(newVehicle);

        // When
        Accessory result = accessoryService.createAccessory(newAccessory);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("GPS");
    }

    @Test
    @DisplayName("Doit lever une exception si le véhicule n'existe pas")
    void shouldThrowExceptionWhenVehicleNotFound() {
        // Given
        when(vehicleRepository.existsById(999L)).thenReturn(false);

        Vehicle newVehicle = new Vehicle();
        newVehicle.setId(999L);

        Accessory newAccessory = new Accessory();
        newAccessory.setVehicle(newVehicle);

        // When/Then
        assertThatThrownBy(() -> accessoryService.createAccessory(newAccessory))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle");
    }

    @Test
    @DisplayName("Doit récupérer les accessoires d'un véhicule")
    void shouldGetAccessoriesByVehicleId() {
        // Given
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        when(accessoryRepository.findByVehicleId(1L)).thenReturn(List.of(accessory));

        // When
        List<Accessory> result = accessoryService.getAccessoriesByVehicleId(1L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("GPS");
    }

    @Test
    @DisplayName("Doit supprimer un accessoire existant")
    void shouldDeleteAccessory() {
        // Given
        when(accessoryRepository.existsById(1L)).thenReturn(true);
        doNothing().when(accessoryRepository).deleteById(1L);

        // When
        accessoryService.deleteAccessory(1L);

        // Then
        verify(accessoryRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Doit lever une exception lors de la suppression d'un accessoire inexistant")
    void shouldThrowExceptionWhenDeletingNonExistentAccessory() {
        // Given
        when(accessoryRepository.existsById(999L)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> accessoryService.deleteAccessory(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

