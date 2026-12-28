package fr.coupdepouce.back.exceptions;

public class NotFoundException extends GlobalException {
    public NotFoundException(String message) {
        super(message);
    }
}
