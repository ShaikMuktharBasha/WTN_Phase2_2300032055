package edu.wtn.student;


import edu.wtn.common.ResourceNotFoundException;
public class StudentNotFoundException extends ResourceNotFoundException {
    public StudentNotFoundException() { super("Student"); }
}
