package edu.wtn;


import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class StudentErrors {
    @ExceptionHandler(StudentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> missing(StudentNotFoundException e) { return error(e.getMessage()); }

    @ExceptionHandler({DuplicateStudentException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> duplicate() { return error("Email already exists"); }

    @ExceptionHandler(InvalidMarksException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> marks(InvalidMarksException e) { return error(e.getMessage()); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalid(MethodArgumentNotValidException e) {
        var field = e.getBindingResult().getFieldError();
        if (field == null) return error("Invalid student");
        if (field.getField().equals("marks")) return marks(new InvalidMarksException());
        return error(field.getField() + " " + field.getDefaultMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> status(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(error(e.getReason()));
    }

    private Map<String, String> error(String message) { return Map.of("message", message); }
}
