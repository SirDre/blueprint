package main.exceptions.checked;

import java.io.IOException;

public class InvalidBuildingException extends IOException {
    public InvalidBuildingException(String msg) {
        super(msg);
    }
}
