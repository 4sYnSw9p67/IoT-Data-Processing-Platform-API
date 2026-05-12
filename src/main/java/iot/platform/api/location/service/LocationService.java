package iot.platform.api.location.service;

import iot.platform.api.exception.DuplicateLocationException;
import iot.platform.api.exception.LocationNotFoundException;
import iot.platform.api.forecast.service.ForecastService;
import iot.platform.api.forecast.web.dto.LocationForecastResponse;
import iot.platform.api.location.model.ForecastLocation;
import iot.platform.api.location.repository.ForecastLocationRepository;
import iot.platform.api.location.web.dto.LocationMapper;
import iot.platform.api.location.web.dto.LocationRequest;
import iot.platform.api.location.web.dto.LocationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final ForecastLocationRepository repository;
    private final ForecastService forecastService;

    @Transactional(readOnly = true)
    public List<LocationResponse> listForUser(UUID ownerUserId) {
        return repository.findAllByOwnerUserIdOrderByLabelAsc(ownerUserId).stream()
                .map(LocationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LocationResponse get(UUID id) {
        return LocationMapper.toResponse(load(id));
    }

    @Transactional
    public LocationResponse create(LocationRequest request) {
        if (repository.existsByOwnerUserIdAndLabel(request.ownerUserId(), request.label())) {
            throw new DuplicateLocationException(request.label());
        }
        ForecastLocation entity = ForecastLocation.builder()
                .ownerUserId(request.ownerUserId())
                .label(request.label())
                .country(request.country())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build();
        ForecastLocation saved = repository.save(entity);
        log.info("Created forecast location id={} label={} owner={}", saved.getId(), saved.getLabel(), saved.getOwnerUserId());
        return LocationMapper.toResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "location-forecast", key = "#id")
    public LocationForecastResponse refreshForecast(UUID id) {
        ForecastLocation location = load(id);
        return forecastService.refresh(location);
    }

    @Transactional
    @CacheEvict(value = "location-forecast", key = "#id")
    public void delete(UUID id) {
        ForecastLocation location = load(id);
        forecastService.deleteForecastsFor(location);
        repository.delete(location);
        log.info("Deleted forecast location id={} owner={}", id, location.getOwnerUserId());
    }

    @Transactional(readOnly = true)
    public LocationForecastResponse getForecast(UUID id) {
        return forecastService.getCurrent(load(id));
    }

    @Transactional(readOnly = true)
    public List<ForecastLocation> findAll() {
        return repository.findAll();
    }

    private ForecastLocation load(UUID id) {
        return repository.findById(id).orElseThrow(() -> new LocationNotFoundException(id));
    }
}
