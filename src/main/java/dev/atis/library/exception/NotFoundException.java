package dev.atis.library.exception;

// Thrown when something that was asked for does not exist
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
