package org.example.chargewisebackend.common;

import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleResponseStatus(ResponseStatusException exception) {
        HttpStatusCode status = exception.getStatusCode();
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, exception.getReason());
        detail.setTitle(HttpStatus.valueOf(status.value()).getReasonPhrase());
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }
}
