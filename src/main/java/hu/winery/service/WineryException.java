package hu.winery.service;

public class WineryException extends Exception {
    public WineryException(String message) {
        super(message);
    }

    public WineryException(String message, Throwable cause) {
        super(message, cause);
    }
}