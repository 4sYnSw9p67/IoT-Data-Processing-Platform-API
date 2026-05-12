package iot.platform.api.location.web.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record LocationResponse(
        UUID id,
        UUID ownerUserId,
        String label,
        String country,
        double latitude,
        double longitude,
        String timezone,
        Instant lastPulledAt,
        Instant createdAt,
        Instant updatedAt
) {
}
