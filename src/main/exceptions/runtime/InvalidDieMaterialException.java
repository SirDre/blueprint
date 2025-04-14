package main.exceptions.runtime;

public class InvalidDieMaterialException extends RuntimeException {
    public InvalidDieMaterialException(String message) {
        super(message);
    }
}