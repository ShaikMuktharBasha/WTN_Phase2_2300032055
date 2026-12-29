package edu.wtn;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @InjectMocks StudentService service;

    @Test void createsStudent() {
        when(repository.save(any(Student.class))).thenAnswer(call -> call.getArgument(0));
        assertEquals("Meera", service.create(new StudentInput("Meera", "Computing", "meera@example.edu", 80)).studentName);
        verify(repository).save(any(Student.class));
    }

    @Test void retrievesStudent() {
        var student = new Student();
        when(repository.findById(2L)).thenReturn(Optional.of(student));
        assertSame(student, service.get(2));
    }

    @Test void rejectsMissingStudent() {
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.get(2));
    }

    @Test void deletesStudent() {
        when(repository.findById(2L)).thenReturn(Optional.of(new Student()));
        service.delete(2);
        verify(repository).deleteById(2L);
    }

    @Test void rejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCaseAndStudentIdNot("meera@example.edu", 0L)).thenReturn(true);
        assertThrows(DuplicateStudentException.class,
            () -> service.create(new StudentInput("Meera", "Computing", "meera@example.edu", 80)));
        verify(repository, never()).save(any());
    }
}
