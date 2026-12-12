package app.exception;

public class NotificationMessageTemplateNotFoundException extends RuntimeException {

    public NotificationMessageTemplateNotFoundException(String message) {
        super(message);
    }
}