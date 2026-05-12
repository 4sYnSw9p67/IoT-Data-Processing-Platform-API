package iot.platform.api.forecast.client;

import iot.platform.api.config.WeatherProperties;
import iot.platform.api.exception.WeatherProviderException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Slf4j
@Component
public class OpenMeteoClient {

    private static final String DAILY_PARAMS =
            "temperature_2m_max,temperature_2m_min,relative_humidity_2m_max,precipitation_sum,wind_speed_10m_max";

    private final RestClient restClient;

    public OpenMeteoClient(WeatherProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(properties.getReadTimeoutMs()));
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(factory)
                .build();
    }

    public OpenMeteoResponse fetchForecast(double latitude, double longitude) {
        try {
            OpenMeteoResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("daily", DAILY_PARAMS)
                            .queryParam("timezone", "auto")
                            .queryParam("forecast_days", 7)
                            .build())
                    .retrieve()
                    .body(OpenMeteoResponse.class);
            if (response == null || response.daily() == null) {
                throw new WeatherProviderException("Open-Meteo returned an empty payload");
            }
            log.debug("Fetched forecast for lat={} lng={} days={}", latitude, longitude,
                    response.daily().time() == null ? 0 : response.daily().time().size());
            return response;
        } catch (RestClientException ex) {
            throw new WeatherProviderException("Open-Meteo request failed: " + ex.getMessage(), ex);
        }
    }
}
