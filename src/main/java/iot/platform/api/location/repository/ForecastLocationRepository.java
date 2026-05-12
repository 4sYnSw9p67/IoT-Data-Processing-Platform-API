package iot.platform.api.location.repository;

import iot.platform.api.location.model.ForecastLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ForecastLocationRepository extends JpaRepository<ForecastLocation, UUID> {

    List<ForecastLocation> findAllByOwnerUserIdOrderByLabelAsc(UUID ownerUserId);

    boolean existsByOwnerUserIdAndLabel(UUID ownerUserId, String label);
}
