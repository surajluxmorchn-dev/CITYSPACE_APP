package app.exception;

public class InvalidUserActionException extends RuntimeException {

    public InvalidUserActionException(String message) {
        super(message);
    }
}