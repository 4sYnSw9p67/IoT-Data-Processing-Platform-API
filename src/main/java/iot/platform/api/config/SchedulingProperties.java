package iot.platform.api.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.scheduling")
@Validated
@Getter
@Setter
public class SchedulingProperties {

    @NotBlank
    private String forecastRefreshCron = "0 0 */6 * * *";

    @Min(60000)
    private long snapshotPurgeFixedRateMs = 3_600_000L;

    @Min(1)
    private int snapshotRetentionDays = 30;
}
