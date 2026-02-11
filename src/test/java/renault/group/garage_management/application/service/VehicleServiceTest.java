package renault.group.garage_management.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import renault.group.garage_management.domain.event.VehicleCreatedEvent;
import renault.group.garage_management.domain.exception.BusinessException;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.FuelType;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.model.Vehicle;
import renault.group.garage_management.domain.port.out.GarageRepositoryPort;
import renault.group.garage_management.domain.port.out.VehicleEventPublisher;
import renault.group.garage_management.domain.port.out.VehicleRepositoryPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepositoryPort vehicleRepository;

    @Mock
    private GarageRepositoryPort garageRepository;

    @Mock
    private VehicleEventPublisher vehicleEventPublisher;

    @InjectMocks
    private VehicleService vehicleService;

    private Vehicle vehicle;
    private Garage garage;

    @BeforeEach
    void setUp() {
        garage = new Garage();
        garage.setId(1L);
        garage.setName("Garage Test");

        vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setBrand("Renault");
        vehicle.setModel("Clio");
        vehicle.setYear(2023);
        vehicle.setFuelType(FuelType.ESSENCE);
        vehicle.setGarage(garage);
    }

    @Test
    @DisplayName("Doit créer un véhicule et publier un événement")
    void shouldCreateVehicleAndPublishEvent() {
        // Given
        when(garageRepository.existsById(1L)).thenReturn(true);
        when(vehicleRepository.countByGarageId(1L)).thenReturn(10L);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        Garage newGarage = new Garage();
        newGarage.setId(1L);

        Vehicle newVehicle = new Vehicle();
        newVehicle.setBrand("Renault");
        newVehicle.setModel("Clio");
        newVehicle.setYear(2023);
        newVehicle.setFuelType(FuelType.ESSENCE);
        newVehicle.setGarage(newGarage);

        // When
        Vehicle result = vehicleService.createVehicle(newVehicle);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getBrand()).isEqualTo("Renault");

        ArgumentCaptor<VehicleCreatedEvent> eventCaptor = ArgumentCaptor.forClass(VehicleCreatedEvent.class);
        verify(vehicleEventPublisher).publish(eventCaptor.capture());

        VehicleCreatedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getBrand()).isEqualTo("Renault");
        assertThat(capturedEvent.getModel()).isEqualTo("Clio");
    }

    @Test
    @DisplayName("Doit lever une exception si le garage n'existe pas")
    void shouldThrowExceptionWhenGarageNotFound() {
        // Given
        when(garageRepository.existsById(999L)).thenReturn(false);

        Garage newGarage = new Garage();
        newGarage.setId(999L);

        Vehicle newVehicle = new Vehicle();
        newVehicle.setGarage(newGarage);

        // When/Then
        assertThatThrownBy(() -> vehicleService.createVehicle(newVehicle))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Garage");
    }

    @Test
    @DisplayName("Doit lever une exception si la capacité du garage est atteinte")
    void shouldThrowExceptionWhenGarageCapacityExceeded() {
        // Given
        when(garageRepository.existsById(1L)).thenReturn(true);
        when(vehicleRepository.countByGarageId(1L)).thenReturn(50L);

        Garage newGarage = new Garage();
        newGarage.setId(1L);

        Vehicle newVehicle = new Vehicle();
        newVehicle.setGarage(newGarage);

        // When/Then
        assertThatThrownBy(() -> vehicleService.createVehicle(newVehicle))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("capacité maximale");
    }

    @Test
    @DisplayName("Doit récupérer un véhicule par son ID")
    void shouldGetVehicleById() {
        // Given
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        // When
        Optional<Vehicle> result = vehicleService.getVehicleById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getBrand()).isEqualTo("Renault");
    }

    @Test
    @DisplayName("Doit supprimer un véhicule existant")
    void shouldDeleteVehicle() {
        // Given
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(vehicleRepository).deleteById(1L);

        // When
        vehicleService.deleteVehicle(1L);

        // Then
        verify(vehicleRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Doit lever une exception lors de la suppression d'un véhicule inexistant")
    void shouldThrowExceptionWhenDeletingNonExistentVehicle() {
        // Given
        when(vehicleRepository.existsById(999L)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> vehicleService.deleteVehicle(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

