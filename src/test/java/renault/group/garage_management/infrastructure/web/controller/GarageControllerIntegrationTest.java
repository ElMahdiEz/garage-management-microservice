package renault.group.garage_management.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import renault.group.garage_management.infrastructure.web.dto.AddressDto;
import renault.group.garage_management.infrastructure.web.dto.GarageRequest;
import renault.group.garage_management.infrastructure.web.dto.OpeningTimeDto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GarageControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Doit créer un garage via l'API")
    void shouldCreateGarage() throws Exception {
        GarageRequest request = createGarageRequest("Garage Test", "Casablanca");

        mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Garage Test"))
                .andExpect(jsonPath("$.address.city").value("Casablanca"));
    }

    @Test
    @DisplayName("Doit récupérer un garage par son ID")
    void shouldGetGarageById() throws Exception {
        // Créer un garage d'abord
        GarageRequest request = createGarageRequest("Garage Central", "Lyon");
        String response = mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long garageId = objectMapper.readTree(response).get("id").asLong();

        // Récupérer le garage
        mockMvc.perform(get("/api/garages/{id}", garageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Garage Central"));
    }

    @Test
    @DisplayName("Doit retourner 404 pour un garage inexistant")
    void shouldReturn404ForNonExistentGarage() throws Exception {
        mockMvc.perform(get("/api/garages/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Doit lister les garages avec pagination")
    void shouldListGaragesWithPagination() throws Exception {
        // Créer quelques garages
        mockMvc.perform(post("/api/garages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createGarageRequest("Garage 1", "Paris"))));

        mockMvc.perform(post("/api/garages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createGarageRequest("Garage 2", "Lyon"))));

        // Lister avec pagination
        mockMvc.perform(get("/api/garages")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("Doit mettre à jour un garage")
    void shouldUpdateGarage() throws Exception {
        // Créer un garage
        GarageRequest createRequest = createGarageRequest("Ancien Nom", "Paris");
        String response = mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn().getResponse().getContentAsString();

        Long garageId = objectMapper.readTree(response).get("id").asLong();

        // Mettre à jour
        GarageRequest updateRequest = createGarageRequest("Nouveau Nom", "Marseille");
        mockMvc.perform(put("/api/garages/{id}", garageId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nouveau Nom"))
                .andExpect(jsonPath("$.address.city").value("Marseille"));
    }

    @Test
    @DisplayName("Doit supprimer un garage")
    void shouldDeleteGarage() throws Exception {
        // Créer un garage
        GarageRequest request = createGarageRequest("Garage à supprimer", "Nice");
        String response = mockMvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getContentAsString();

        Long garageId = objectMapper.readTree(response).get("id").asLong();

        // Supprimer
        mockMvc.perform(delete("/api/garages/{id}", garageId))
                .andExpect(status().isNoContent());

        // Vérifier qu'il n'existe plus
        mockMvc.perform(get("/api/garages/{id}", garageId))
                .andExpect(status().isNotFound());
    }

    private GarageRequest createGarageRequest(String name, String city) {
        OpeningTimeDto openingTime = new OpeningTimeDto(LocalTime.of(9, 0), LocalTime.of(18, 0));
        GarageRequest request = new GarageRequest(
                name,
                new AddressDto("10 Boulevard Mohammed V", city, "20000"),
                "0522000000",
                "test@garage.ma",
                Map.of(DayOfWeek.MONDAY, List.of(openingTime))
        );
        return request;
    }
}
