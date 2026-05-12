package iot.platform.api.forecast.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenMeteoResponse(double latitude, double longitude, String timezone, Daily daily) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Daily(
            List<String> time,
            List<Double> temperature_2m_max,
            List<Double> temperature_2m_min,
            List<Double> relative_humidity_2m_max,
            List<Double> precipitation_sum,
            List<Double> wind_speed_10m_max
    ) {
    }
}
