package edu.wtn;

public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException() { super("Email already exists"); }
}
