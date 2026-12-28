package fr.coupdepouce.back.exceptions;

public class TooManyRequestsException extends GlobalException {
    public TooManyRequestsException(String message) {
        super(message);
    }
}
