package main.exceptions.checked;

public class InvalidPlacementException extends Exception {
    public InvalidPlacementException(String message) {
        super(message);
    }
}