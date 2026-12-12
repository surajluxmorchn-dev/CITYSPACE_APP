package app.exception;

public class DuplicateNotificationMessageTemplateException extends RuntimeException {

    public DuplicateNotificationMessageTemplateException(String message) {
        super(message);
    }
}