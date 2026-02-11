package renault.group.garage_management.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import renault.group.garage_management.domain.model.FuelType;
import renault.group.garage_management.infrastructure.web.dto.AddressDto;
import renault.group.garage_management.infrastructure.web.dto.GarageRequest;
import renault.group.garage_management.infrastructure.web.dto.OpeningTimeDto;
import renault.group.garage_management.infrastructure.web.dto.VehicleRequest;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class VehicleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long garageId;

    @BeforeEach
    void setUp() throws Exception {
        // Créer un garage pour les tests de véhicules
        GarageRequest garageRequest = createGarageRequest();
        String response = mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(garageRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        garageId = objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    @DisplayName("Doit créer un véhicule via l'API")
    void shouldCreateVehicle() throws Exception {
        VehicleRequest request = createVehicleRequest("Renault", "Clio", garageId);

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.brand").value("Renault"))
                .andExpect(jsonPath("$.model").value("Clio"))
                .andExpect(jsonPath("$.year").value(2023))
                .andExpect(jsonPath("$.fuelType").value("ESSENCE"))
                .andExpect(jsonPath("$.garageId").value(garageId));
    }

    @Test
    @DisplayName("Doit récupérer un véhicule par son ID")
    void shouldGetVehicleById() throws Exception {
        // Créer un véhicule
        VehicleRequest request = createVehicleRequest("Renault", "Megane", garageId);
        String response = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long vehicleId = objectMapper.readTree(response).get("id").asLong();

        // Récupérer le véhicule
        mockMvc.perform(get("/api/vehicles/{id}", vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Renault"))
                .andExpect(jsonPath("$.model").value("Megane"));
    }

    @Test
    @DisplayName("Doit retourner 404 pour un véhicule inexistant")
    void shouldReturn404ForNonExistentVehicle() throws Exception {
        mockMvc.perform(get("/api/vehicles/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Doit retourner une erreur si le garage n'existe pas")
    void shouldReturnErrorForNonExistentGarage() throws Exception {
        VehicleRequest request = createVehicleRequest("Renault", "Clio", 9999L);

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Doit lister les véhicules d'un garage")
    void shouldListVehiclesByGarage() throws Exception {
        // Créer quelques véhicules
        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createVehicleRequest("Renault", "Clio", garageId))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createVehicleRequest("Renault", "Megane", garageId))))
                .andExpect(status().isCreated());

        // Lister les véhicules du garage
        mockMvc.perform(get("/api/vehicles/garage/{garageId}", garageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Doit mettre à jour un véhicule")
    void shouldUpdateVehicle() throws Exception {
        // Créer un véhicule
        VehicleRequest createRequest = createVehicleRequest("Renault", "Clio", garageId);
        String response = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long vehicleId = objectMapper.readTree(response).get("id").asLong();

        // Mettre à jour le véhicule
        VehicleRequest updateRequest = new VehicleRequest("Dacia", "Duster", 2024, FuelType.DIESEL, garageId);
        mockMvc.perform(put("/api/vehicles/{id}", vehicleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Dacia"))
                .andExpect(jsonPath("$.model").value("Duster"))
                .andExpect(jsonPath("$.year").value(2024))
                .andExpect(jsonPath("$.fuelType").value("DIESEL"));
    }

    @Test
    @DisplayName("Doit supprimer un véhicule")
    void shouldDeleteVehicle() throws Exception {
        // Créer un véhicule
        VehicleRequest request = createVehicleRequest("Renault", "Twingo", garageId);
        String response = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long vehicleId = objectMapper.readTree(response).get("id").asLong();

        // Supprimer le véhicule
        mockMvc.perform(delete("/api/vehicles/{id}", vehicleId))
                .andExpect(status().isNoContent());

        // Vérifier qu'il n'existe plus
        mockMvc.perform(get("/api/vehicles/{id}", vehicleId))
                .andExpect(status().isNotFound());
    }

    private GarageRequest createGarageRequest() {
        OpeningTimeDto openingTime = new OpeningTimeDto(LocalTime.of(9, 0), LocalTime.of(18, 0));
        return new GarageRequest(
                "Garage Test Véhicules",
                new AddressDto("10 Boulevard Mohammed V", "Casablanca", "20000"),
                "0522000000",
                "test@garage.ma",
                Map.of(DayOfWeek.MONDAY, List.of(openingTime))
        );
    }

    private VehicleRequest createVehicleRequest(String brand, String model, Long garageId) {
        return new VehicleRequest(brand, model, 2023, FuelType.ESSENCE, garageId);
    }
}

