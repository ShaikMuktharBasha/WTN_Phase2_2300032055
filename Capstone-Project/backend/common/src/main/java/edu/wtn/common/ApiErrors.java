package edu.wtn.common;


import feign.FeignException;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorBody> domain(ResponseStatusException e) { return error(e.getStatusCode(), e.getReason(), Map.of()); }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ErrorBody> missing(ResourceNotFoundException e) { return error(HttpStatus.NOT_FOUND,e.getMessage(),Map.of()); }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErrorBody> forbidden() { return error(HttpStatus.FORBIDDEN,"Access denied",Map.of()); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorBody> conflict() {
        return error(HttpStatus.CONFLICT,"The record conflicts with existing data",Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> invalid(MethodArgumentNotValidException e) {
        var fields = new java.util.LinkedHashMap<String,String>();
        e.getBindingResult().getFieldErrors().forEach(field -> fields.putIfAbsent(field.getField(),field.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST,"Check the submitted fields",fields);
    }

    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
        org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
        org.springframework.web.bind.MissingServletRequestParameterException.class})
    ResponseEntity<ErrorBody> malformed() { return error(HttpStatus.BAD_REQUEST,"The request contains invalid or missing data",Map.of()); }

    @ExceptionHandler(FeignException.class)
    ResponseEntity<ErrorBody> dependency(FeignException e) {
        return switch (e.status()) {
            case 400 -> error(HttpStatus.BAD_REQUEST,"A referenced service rejected the submitted data",Map.of());
            case 404 -> error(HttpStatus.NOT_FOUND,"A referenced record was not found",Map.of());
            case 409 -> error(HttpStatus.CONFLICT,"A referenced service already has a conflicting record",Map.of());
            default -> error(HttpStatus.SERVICE_UNAVAILABLE,"A required service is temporarily unavailable",Map.of());
        };
    }

    private ResponseEntity<ErrorBody> error(HttpStatusCode status,String message,Map<String,String> fields) {
        return ResponseEntity.status(status).body(new ErrorBody(status.value(),message,fields));
    }

    public record ErrorBody(int status,String message,Map<String,String> fields) {}
}
