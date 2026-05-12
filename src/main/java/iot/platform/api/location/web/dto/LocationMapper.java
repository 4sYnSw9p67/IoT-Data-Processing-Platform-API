package iot.platform.api.location.web.dto;

import iot.platform.api.location.model.ForecastLocation;

public final class LocationMapper {

    private LocationMapper() {
    }

    public static LocationResponse toResponse(ForecastLocation entity) {
        return LocationResponse.builder()
                .id(entity.getId())
                .ownerUserId(entity.getOwnerUserId())
                .label(entity.getLabel())
                .country(entity.getCountry())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .timezone(entity.getTimezone())
                .lastPulledAt(entity.getLastPulledAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
