package iot.platform.api.forecast.repository;

import iot.platform.api.forecast.model.WeatherForecast;
import iot.platform.api.location.model.ForecastLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WeatherForecastRepository extends JpaRepository<WeatherForecast, UUID> {

    List<WeatherForecast> findByLocationOrderByForecastDateAsc(ForecastLocation location);

    Optional<WeatherForecast> findByLocationAndForecastDate(ForecastLocation location, LocalDate forecastDate);

    @Modifying
    @Query("delete from WeatherForecast f where f.location = :location")
    int deleteByLocation(@Param("location") ForecastLocation location);

    @Modifying
    @Query("delete from WeatherForecast f where f.forecastDate < :cutoff")
    int deleteOlderThan(@Param("cutoff") LocalDate cutoff);
}
