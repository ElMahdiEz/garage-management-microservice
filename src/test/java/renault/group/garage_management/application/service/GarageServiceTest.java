package renault.group.garage_management.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;
import renault.group.garage_management.domain.model.Address;
import renault.group.garage_management.domain.model.Garage;
import renault.group.garage_management.domain.port.out.GarageRepositoryPort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GarageServiceTest {

    @Mock
    private GarageRepositoryPort garageRepository;

    @InjectMocks
    private GarageService garageService;

    private Garage garage;

    @BeforeEach
    void setUp() {
        garage = new Garage();
        garage.setId(1L);
        garage.setName("Garage Central");
        garage.setAddress(new Address("10 rue de Paris", "Paris", "75001"));
        garage.setPhoneNumber("0123456789");
        garage.setEmail("contact@garage.fr");
    }

    @Test
    @DisplayName("Doit créer un garage")
    void shouldCreateGarage() {
        // Given
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        // When
        Garage result = garageService.createGarage(garage);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Garage Central");
        verify(garageRepository).save(garage);
    }

    @Test
    @DisplayName("Doit récupérer un garage par son ID")
    void shouldGetGarageById() {
        // Given
        when(garageRepository.findById(1L)).thenReturn(Optional.of(garage));

        // When
        Optional<Garage> result = garageService.getGarageById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Garage Central");
    }

    @Test
    @DisplayName("Doit retourner une liste paginée de garages")
    void shouldGetAllGaragesPaginated() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Garage> garagePage = new PageImpl<>(List.of(garage));
        when(garageRepository.findAll(pageable)).thenReturn(garagePage);

        // When
        Page<Garage> result = garageService.getAllGarages(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Garage Central");
    }

    @Test
    @DisplayName("Doit mettre à jour un garage existant")
    void shouldUpdateGarage() {
        // Given
        when(garageRepository.findById(1L)).thenReturn(Optional.of(garage));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        Garage updatedGarage = new Garage();
        updatedGarage.setName("Nouveau Nom");
        updatedGarage.setAddress(new Address("20 avenue des Champs", "Paris", "75008"));
        updatedGarage.setPhoneNumber("0987654321");
        updatedGarage.setEmail("nouveau@garage.fr");

        // When
        Garage result = garageService.updateGarage(1L, updatedGarage);

        // Then
        assertThat(result).isNotNull();
        verify(garageRepository).save(any(Garage.class));
    }

    @Test
    @DisplayName("Doit lever une exception lors de la mise à jour d'un garage inexistant")
    void shouldThrowExceptionWhenUpdatingNonExistentGarage() {
        // Given
        when(garageRepository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> garageService.updateGarage(999L, garage))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Doit supprimer un garage existant")
    void shouldDeleteGarage() {
        // Given
        when(garageRepository.existsById(1L)).thenReturn(true);
        doNothing().when(garageRepository).deleteById(1L);

        // When
        garageService.deleteGarage(1L);

        // Then
        verify(garageRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Doit lever une exception lors de la suppression d'un garage inexistant")
    void shouldThrowExceptionWhenDeletingNonExistentGarage() {
        // Given
        when(garageRepository.existsById(999L)).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> garageService.deleteGarage(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

