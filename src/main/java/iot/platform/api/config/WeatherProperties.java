package iot.platform.api.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.weather")
@Validated
@Getter
@Setter
public class WeatherProperties {

    @NotBlank
    private String baseUrl;

    @Min(100)
    private int connectTimeoutMs = 5000;

    @Min(100)
    private int readTimeoutMs = 5000;
}
