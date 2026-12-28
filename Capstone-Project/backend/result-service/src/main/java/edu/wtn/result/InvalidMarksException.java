package edu.wtn.result;


import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class InvalidMarksException extends ResponseStatusException {
    public InvalidMarksException(String message) { super(HttpStatus.BAD_REQUEST,message); }
}
