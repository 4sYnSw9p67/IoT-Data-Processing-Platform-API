package iot.platform.api.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import iot.platform.api.forecast.client.OpenMeteoClient;
import iot.platform.api.forecast.client.OpenMeteoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LocationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OpenMeteoClient openMeteoClient;

    @BeforeEach
    void prepareMock() {
        when(openMeteoClient.fetchForecast(anyDouble(), anyDouble())).thenReturn(
                new OpenMeteoResponse(42.7, 23.3, "Europe/Sofia",
                        new OpenMeteoResponse.Daily(
                                List.of("2026-05-13", "2026-05-14", "2026-05-15"),
                                List.of(25.0, 26.0, 27.0),
                                List.of(14.0, 15.0, 16.0),
                                List.of(60.0, 65.0, 70.0),
                                List.of(0.0, 1.0, 0.0),
                                List.of(10.0, 12.0, 8.0)
                        )));
    }

    @Test
    void createRefreshGetDeleteFullFlow() throws Exception {
        UUID ownerUserId = UUID.randomUUID();
        String createBody = """
                {
                  "ownerUserId": "%s",
                  "label": "Sofia",
                  "country": "Bulgaria",
                  "latitude": 42.7,
                  "longitude": 23.3
                }
                """.formatted(ownerUserId);

        MvcResult createResult = mockMvc.perform(post("/api/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.label").value("Sofia"))
                .andReturn();
        String locationId = objectMapper.readTree(createResult.getResponse().getContentAsByteArray()).get("id").asText();

        mockMvc.perform(post("/api/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/locations/" + locationId + "/refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days.length()").value(3))
                .andExpect(jsonPath("$.timezone").value("Europe/Sofia"));

        MvcResult forecastResult = mockMvc.perform(get("/api/locations/" + locationId + "/forecast"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode forecast = objectMapper.readTree(forecastResult.getResponse().getContentAsByteArray());
        assertThat(forecast.get("days").size()).isEqualTo(3);

        mockMvc.perform(get("/api/locations").param("ownerUserId", ownerUserId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(delete("/api/locations/" + locationId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/locations/" + locationId))
                .andExpect(status().isNotFound());
    }

    @Test
    void createRejectsInvalidCoordinates() throws Exception {
        String body = """
                {
                  "ownerUserId": "%s",
                  "label": "Bad",
                  "latitude": 200,
                  "longitude": 0
                }
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations").isArray());
    }
}
