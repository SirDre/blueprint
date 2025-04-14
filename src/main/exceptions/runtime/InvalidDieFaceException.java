package main.exceptions.runtime;

public class InvalidDieFaceException extends RuntimeException {
    public InvalidDieFaceException(String message) {
        super(message);
    }
}