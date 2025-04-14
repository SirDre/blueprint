package main.exceptions.runtime;

public class InvalidBlueprintTemplateException extends RuntimeException {
    public InvalidBlueprintTemplateException(String message) {
        super(message);
    }
}
