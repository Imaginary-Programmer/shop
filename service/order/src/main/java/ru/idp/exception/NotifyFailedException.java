package ru.idp.exception;

public class NotifyFailedException extends RuntimeException {
    public NotifyFailedException(String message) {
        super(message);
    }
}
