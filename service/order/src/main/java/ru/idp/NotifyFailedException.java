package ru.idp;

public class NotifyFailedException extends RuntimeException {
    public NotifyFailedException(String message) {
        super(message);
    }
}
