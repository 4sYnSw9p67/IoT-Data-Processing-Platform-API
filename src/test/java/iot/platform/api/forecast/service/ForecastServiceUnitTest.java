package iot.platform.api.forecast.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import iot.platform.api.forecast.client.OpenMeteoClient;
import iot.platform.api.forecast.client.OpenMeteoResponse;
import iot.platform.api.forecast.model.WeatherForecast;
import iot.platform.api.forecast.repository.ForecastSnapshotRepository;
import iot.platform.api.forecast.repository.WeatherForecastRepository;
import iot.platform.api.forecast.web.dto.LocationForecastResponse;
import iot.platform.api.location.model.ForecastLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ForecastServiceUnitTest {

    @Mock
    private OpenMeteoClient openMeteoClient;

    @Mock
    private WeatherForecastRepository forecastRepository;

    @Mock
    private ForecastSnapshotRepository snapshotRepository;

    @InjectMocks
    private ForecastService forecastService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void refreshPersistsForecastDaysAndReturnsResponse() {
        forecastService = new ForecastService(openMeteoClient, forecastRepository, snapshotRepository, objectMapper);
        ForecastLocation location = ForecastLocation.builder()
                .id(UUID.randomUUID())
                .label("Sofia")
                .latitude(42.7)
                .longitude(23.3)
                .build();

        OpenMeteoResponse mockResponse = new OpenMeteoResponse(42.7, 23.3, "Europe/Sofia",
                new OpenMeteoResponse.Daily(
                        List.of("2026-05-13", "2026-05-14"),
                        List.of(25.0, 26.5),
                        List.of(15.0, 16.0),
                        List.of(60.0, 65.0),
                        List.of(0.0, 2.0),
                        List.of(10.0, 12.0)
                ));

        when(openMeteoClient.fetchForecast(anyDouble(), anyDouble())).thenReturn(mockResponse);
        when(forecastRepository.findByLocationAndForecastDate(eq(location), any())).thenReturn(Optional.empty());
        when(forecastRepository.save(any(WeatherForecast.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LocationForecastResponse response = forecastService.refresh(location);

        assertThat(response.days()).hasSize(2);
        assertThat(response.days().get(0).tempMaxC()).isEqualTo(25.0);
        assertThat(response.timezone()).isEqualTo("Europe/Sofia");
        assertThat(location.getTimezone()).isEqualTo("Europe/Sofia");
        assertThat(location.getLastPulledAt()).isNotNull();
    }
}
