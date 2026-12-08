package com.servicehub.api.exceptions;
import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String typeSuffix;
    public ApiException(HttpStatus status, String typeSuffix, String message) {
        super(message);
        this.status = status;
        this.typeSuffix = typeSuffix;
    }
}