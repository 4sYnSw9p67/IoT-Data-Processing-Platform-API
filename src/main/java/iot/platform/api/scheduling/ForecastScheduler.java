package iot.platform.api.scheduling;

import iot.platform.api.config.SchedulingProperties;
import iot.platform.api.forecast.service.ForecastService;
import iot.platform.api.location.model.ForecastLocation;
import iot.platform.api.location.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class ForecastScheduler {

    private final LocationService locationService;
    private final ForecastService forecastService;
    private final SchedulingProperties schedulingProperties;

    @Scheduled(cron = "${app.scheduling.forecast-refresh-cron:0 0 */6 * * *}")
    public void refreshAllLocations() {
        log.info("Scheduled forecast refresh starting");
        int success = 0;
        int failure = 0;
        for (ForecastLocation location : locationService.findAll()) {
            try {
                forecastService.refresh(location);
                success++;
            } catch (RuntimeException ex) {
                failure++;
                log.warn("Failed to refresh forecast for {}: {}", location.getId(), ex.getMessage());
            }
        }
        log.info("Scheduled forecast refresh complete: {} succeeded, {} failed", success, failure);
    }

    @Scheduled(fixedRateString = "${app.scheduling.snapshot-purge-fixed-rate-ms:3600000}")
    public void purgeOldSnapshots() {
        Instant cutoff = Instant.now().minus(schedulingProperties.getSnapshotRetentionDays(), ChronoUnit.DAYS);
        int removed = forecastService.purgeSnapshotsOlderThan(cutoff);
        if (removed > 0) {
            log.info("Snapshot purge removed {} rows older than {}", removed, cutoff);
        }
    }
}
