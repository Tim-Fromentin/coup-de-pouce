package fr.coupdepouce.back.exceptions;

public class BadRequestException extends GlobalException {
    public BadRequestException(String message) {
        super(message);
    }
}
