package iot.platform.api.forecast.repository;

import iot.platform.api.forecast.model.ForecastSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface ForecastSnapshotRepository extends JpaRepository<ForecastSnapshot, UUID> {

    @Modifying
    @Query("delete from ForecastSnapshot s where s.recordedAt < :cutoff")
    int deleteOlderThan(@Param("cutoff") Instant cutoff);

    @Modifying
    @Query("delete from ForecastSnapshot s where s.locationId = :locationId")
    int deleteByLocation(@Param("locationId") UUID locationId);
}
