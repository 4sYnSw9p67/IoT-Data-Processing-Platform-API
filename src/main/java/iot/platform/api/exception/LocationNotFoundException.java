package iot.platform.api.exception;

import java.util.UUID;

public class LocationNotFoundException extends RuntimeException {

    public LocationNotFoundException(UUID id) {
        super("Forecast location not found: " + id);
    }
}
