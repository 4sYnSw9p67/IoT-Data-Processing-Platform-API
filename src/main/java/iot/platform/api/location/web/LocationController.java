package iot.platform.api.location.web;

import iot.platform.api.forecast.web.dto.LocationForecastResponse;
import iot.platform.api.location.service.LocationService;
import iot.platform.api.location.web.dto.LocationRequest;
import iot.platform.api.location.web.dto.LocationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping
    public ResponseEntity<List<LocationResponse>> list(@RequestParam UUID ownerUserId) {
        return ResponseEntity.ok(locationService.listForUser(ownerUserId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(locationService.get(id));
    }

    @PostMapping
    public ResponseEntity<LocationResponse> create(@Valid @RequestBody LocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.create(request));
    }

    @PutMapping("/{id}/refresh")
    public ResponseEntity<LocationForecastResponse> refresh(@PathVariable UUID id) {
        return ResponseEntity.ok(locationService.refreshForecast(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        locationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/forecast")
    public ResponseEntity<LocationForecastResponse> forecast(@PathVariable UUID id) {
        return ResponseEntity.ok(locationService.getForecast(id));
    }
}
