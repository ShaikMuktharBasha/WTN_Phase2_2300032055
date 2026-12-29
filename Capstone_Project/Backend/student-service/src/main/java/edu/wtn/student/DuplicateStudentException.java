package edu.wtn.student;


import org.springframework.web.server.ResponseStatusException;
public class DuplicateStudentException extends ResponseStatusException {
    public DuplicateStudentException() { super(org.springframework.http.HttpStatus.CONFLICT,"Email or roll number already exists"); }
}
