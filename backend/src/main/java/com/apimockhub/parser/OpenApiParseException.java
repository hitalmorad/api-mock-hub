package com.apimockhub.parser;

/**
 * Thrown when an OpenAPI specification cannot be parsed.
 */
public class OpenApiParseException extends RuntimeException {

    public OpenApiParseException(String message) {
        super(message);
    }

    public OpenApiParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
