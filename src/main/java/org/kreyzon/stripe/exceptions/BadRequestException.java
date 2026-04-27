package org.kreyzon.stripe.exceptions;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String msg) { super(msg); }
}
