package ru.idp;

public class NotifyUnavailableException extends RuntimeException {
    public NotifyUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
