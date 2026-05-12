package iot.platform.api.forecast.web.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record LocationForecastResponse(
        UUID locationId,
        String label,
        String timezone,
        Instant pulledAt,
        List<ForecastDay> days
) {
}
