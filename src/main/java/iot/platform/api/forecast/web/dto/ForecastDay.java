package iot.platform.api.forecast.web.dto;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record ForecastDay(
        LocalDate date,
        Double tempMinC,
        Double tempMaxC,
        Double humidityPct,
        Double precipitationMm,
        Double windKmh
) {
}
