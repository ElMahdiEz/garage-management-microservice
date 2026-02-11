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
import renault.group.garage_management.domain.model.AccessoryType;
import renault.group.garage_management.domain.model.FuelType;
import renault.group.garage_management.infrastructure.web.dto.*;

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
class AccessoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long garageId;
    private Long vehicleId;

    @BeforeEach
    void setUp() throws Exception {
        // Créer un garage
        GarageRequest garageRequest = createGarageRequest();
        String garageResponse = mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(garageRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        garageId = objectMapper.readTree(garageResponse).get("id").asLong();

        // Créer un véhicule
        VehicleRequest vehicleRequest = createVehicleRequest(garageId);
        String vehicleResponse = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        vehicleId = objectMapper.readTree(vehicleResponse).get("id").asLong();
    }

    @Test
    @DisplayName("Doit créer un accessoire via l'API")
    void shouldCreateAccessory() throws Exception {
        AccessoryRequest request = createAccessoryRequest("GPS Intégré", vehicleId);

        mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("GPS Intégré"))
                .andExpect(jsonPath("$.description").value("Système de navigation"))
                .andExpect(jsonPath("$.price").value(599.99))
                .andExpect(jsonPath("$.type").value("CAR_RADIO"));
    }

    @Test
    @DisplayName("Doit récupérer un accessoire par son ID")
    void shouldGetAccessoryById() throws Exception {
        // Créer un accessoire
        AccessoryRequest request = createAccessoryRequest("Tapis de sol", vehicleId);
        String response = mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long accessoryId = objectMapper.readTree(response).get("id").asLong();

        // Récupérer l'accessoire
        mockMvc.perform(get("/api/accessories/{id}", accessoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tapis de sol"));
    }

    @Test
    @DisplayName("Doit retourner 404 pour un accessoire inexistant")
    void shouldReturn404ForNonExistentAccessory() throws Exception {
        mockMvc.perform(get("/api/accessories/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Doit lister les accessoires d'un véhicule")
    void shouldListAccessoriesByVehicle() throws Exception {
        // Créer quelques accessoires
        mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createAccessoryRequest("GPS", vehicleId))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createAccessoryRequest("Tapis", vehicleId))))
                .andExpect(status().isCreated());

        // Lister les accessoires du véhicule
        mockMvc.perform(get("/api/accessories/vehicle/{vehicleId}", vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Doit mettre à jour un accessoire")
    void shouldUpdateAccessory() throws Exception {
        // Créer un accessoire
        AccessoryRequest createRequest = createAccessoryRequest("GPS Basique", vehicleId);
        String response = mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long accessoryId = objectMapper.readTree(response).get("id").asLong();

        // Mettre à jour l'accessoire
        AccessoryRequest updateRequest = new AccessoryRequest(
                "GPS Premium",
                "Système de navigation avancé",
                999.99,
                AccessoryType.CAR_RADIO,
                vehicleId
        );
        mockMvc.perform(put("/api/accessories/{id}", accessoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("GPS Premium"))
                .andExpect(jsonPath("$.description").value("Système de navigation avancé"))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    @DisplayName("Doit supprimer un accessoire")
    void shouldDeleteAccessory() throws Exception {
        // Créer un accessoire
        AccessoryRequest request = createAccessoryRequest("Accessoire à supprimer", vehicleId);
        String response = mockMvc.perform(post("/api/accessories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long accessoryId = objectMapper.readTree(response).get("id").asLong();

        // Supprimer l'accessoire
        mockMvc.perform(delete("/api/accessories/{id}", accessoryId))
                .andExpect(status().isNoContent());

        // Vérifier qu'il n'existe plus
        mockMvc.perform(get("/api/accessories/{id}", accessoryId))
                .andExpect(status().isNotFound());
    }

    private GarageRequest createGarageRequest() {
        OpeningTimeDto openingTime = new OpeningTimeDto(LocalTime.of(9, 0), LocalTime.of(18, 0));
        return new GarageRequest(
                "Garage Test Accessoires",
                new AddressDto("10 Boulevard Mohammed V", "Casablanca", "20000"),
                "0522000000",
                "test@garage.ma",
                Map.of(DayOfWeek.MONDAY, List.of(openingTime))
        );
    }

    private VehicleRequest createVehicleRequest(Long garageId) {
        return new VehicleRequest("Renault", "Clio", 2023, FuelType.ESSENCE, garageId);
    }

    private AccessoryRequest createAccessoryRequest(String name, Long vehicleId) {
        return new AccessoryRequest(
                name,
                "Système de navigation",
                599.99,
                AccessoryType.CAR_RADIO,
                vehicleId
        );
    }
}

