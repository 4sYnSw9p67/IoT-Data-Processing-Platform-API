package iot.platform.api.exception;

public class DuplicateLocationException extends RuntimeException {

    public DuplicateLocationException(String label) {
        super("Forecast location already exists with label: " + label);
    }
}
