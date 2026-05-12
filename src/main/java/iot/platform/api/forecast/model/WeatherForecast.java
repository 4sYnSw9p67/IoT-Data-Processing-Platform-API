package iot.platform.api.forecast.model;

import iot.platform.api.location.model.ForecastLocation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "weather_forecasts",
        uniqueConstraints = @UniqueConstraint(columnNames = {"location_id", "forecast_date"}),
        indexes = @Index(name = "idx_forecast_location_date", columnList = "location_id, forecast_date")
)
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WeatherForecast {

    @Id
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private ForecastLocation location;

    @Column(name = "forecast_date", nullable = false)
    private LocalDate forecastDate;

    @Column(name = "temp_min_c")
    private Double tempMinC;

    @Column(name = "temp_max_c")
    private Double tempMaxC;

    @Column(name = "humidity_pct")
    private Double humidityPct;

    @Column(name = "precipitation_mm")
    private Double precipitationMm;

    @Column(name = "wind_kmh")
    private Double windKmh;

    @Column(length = 40)
    private String condition;

    @Column(name = "pulled_at", nullable = false)
    private Instant pulledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
