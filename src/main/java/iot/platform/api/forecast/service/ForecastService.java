package iot.platform.api.forecast.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import iot.platform.api.exception.WeatherProviderException;
import iot.platform.api.forecast.client.OpenMeteoClient;
import iot.platform.api.forecast.client.OpenMeteoResponse;
import iot.platform.api.forecast.model.ForecastSnapshot;
import iot.platform.api.forecast.model.WeatherForecast;
import iot.platform.api.forecast.repository.ForecastSnapshotRepository;
import iot.platform.api.forecast.repository.WeatherForecastRepository;
import iot.platform.api.forecast.web.dto.ForecastDay;
import iot.platform.api.forecast.web.dto.LocationForecastResponse;
import iot.platform.api.location.model.ForecastLocation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ForecastService {

    private final OpenMeteoClient openMeteoClient;
    private final WeatherForecastRepository forecastRepository;
    private final ForecastSnapshotRepository snapshotRepository;
    private final ObjectMapper objectMapper;

    @CacheEvict(value = "location-forecast", key = "#location.id")
    @Transactional
    public LocationForecastResponse refresh(ForecastLocation location) {
        OpenMeteoResponse response = openMeteoClient.fetchForecast(location.getLatitude(), location.getLongitude());
        if (response.timezone() != null) {
            location.setTimezone(response.timezone());
        }
        Instant pulledAt = Instant.now();
        location.setLastPulledAt(pulledAt);
        persistSnapshot(location, response, pulledAt);
        List<ForecastDay> days = mergeForecasts(location, response, pulledAt);
        log.info("Refreshed forecast for location={} days={}", location.getId(), days.size());
        return LocationForecastResponse.builder()
                .locationId(location.getId())
                .label(location.getLabel())
                .timezone(location.getTimezone())
                .pulledAt(pulledAt)
                .days(days)
                .build();
    }

    @Cacheable(value = "location-forecast", key = "#location.id")
    @Transactional(readOnly = true)
    public LocationForecastResponse getCurrent(ForecastLocation location) {
        List<WeatherForecast> stored = forecastRepository.findByLocationOrderByForecastDateAsc(location);
        List<ForecastDay> days = stored.stream().map(this::toDay).toList();
        return LocationForecastResponse.builder()
                .locationId(location.getId())
                .label(location.getLabel())
                .timezone(location.getTimezone())
                .pulledAt(location.getLastPulledAt())
                .days(days)
                .build();
    }

    @Transactional
    public void deleteForecastsFor(ForecastLocation location) {
        int forecasts = forecastRepository.deleteByLocation(location);
        int snapshots = snapshotRepository.deleteByLocation(location.getId());
        log.info("Cleared {} forecasts and {} snapshots for location {}",
                forecasts, snapshots, location.getId());
    }

    @Transactional
    public int purgeSnapshotsOlderThan(Instant cutoff) {
        return snapshotRepository.deleteOlderThan(cutoff);
    }

    @Transactional
    public int purgeForecastsOlderThan(LocalDate cutoff) {
        return forecastRepository.deleteOlderThan(cutoff);
    }

    private List<ForecastDay> mergeForecasts(ForecastLocation location, OpenMeteoResponse response, Instant pulledAt) {
        OpenMeteoResponse.Daily daily = response.daily();
        if (daily == null || daily.time() == null) {
            return List.of();
        }
        int count = daily.time().size();
        List<ForecastDay> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            LocalDate date = LocalDate.parse(daily.time().get(i));
            Double tempMin = pick(daily.temperature_2m_min(), i);
            Double tempMax = pick(daily.temperature_2m_max(), i);
            Double humidity = pick(daily.relative_humidity_2m_max(), i);
            Double precipitation = pick(daily.precipitation_sum(), i);
            Double wind = pick(daily.wind_speed_10m_max(), i);
            WeatherForecast entity = forecastRepository
                    .findByLocationAndForecastDate(location, date)
                    .orElseGet(() -> WeatherForecast.builder()
                            .location(location)
                            .forecastDate(date)
                            .build());
            entity.setTempMinC(tempMin);
            entity.setTempMaxC(tempMax);
            entity.setHumidityPct(humidity);
            entity.setPrecipitationMm(precipitation);
            entity.setWindKmh(wind);
            entity.setPulledAt(pulledAt);
            forecastRepository.save(entity);
            result.add(ForecastDay.builder()
                    .date(date)
                    .tempMinC(tempMin)
                    .tempMaxC(tempMax)
                    .humidityPct(humidity)
                    .precipitationMm(precipitation)
                    .windKmh(wind)
                    .build());
        }
        return result;
    }

    private Double pick(List<Double> values, int index) {
        if (values == null || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    private ForecastDay toDay(WeatherForecast entity) {
        return ForecastDay.builder()
                .date(entity.getForecastDate())
                .tempMinC(entity.getTempMinC())
                .tempMaxC(entity.getTempMaxC())
                .humidityPct(entity.getHumidityPct())
                .precipitationMm(entity.getPrecipitationMm())
                .windKmh(entity.getWindKmh())
                .build();
    }

    private void persistSnapshot(ForecastLocation location, OpenMeteoResponse response, Instant pulledAt) {
        try {
            ForecastSnapshot snapshot = ForecastSnapshot.builder()
                    .locationId(location.getId())
                    .recordedAt(pulledAt)
                    .payload(objectMapper.writeValueAsString(response))
                    .build();
            snapshotRepository.save(snapshot);
        } catch (JsonProcessingException ex) {
            throw new WeatherProviderException("Failed to serialise forecast snapshot", ex);
        }
    }
}
