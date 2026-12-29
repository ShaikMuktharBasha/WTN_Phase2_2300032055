package edu.wtn;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @Mock StudentEvents events;
    @InjectMocks StudentService service;

    @Test void producesRegistrationAfterSave() {
        var stored=new Student();
        stored.studentId=3L;
        when(repository.save(any(Student.class))).thenReturn(stored);
        assertEquals(3,service.create(new StudentInput("Diya","Computing","diya@example.edu",84)).studentId);
        verify(events).registered(3);
    }

    @Test void retrievesAndDeletesKnownStudent() {
        var stored=new Student();
        when(repository.findById(4L)).thenReturn(Optional.of(stored));
        assertSame(stored,service.get(4));
        service.delete(4);
        verify(repository).deleteById(4L);
    }

    @Test void unknownStudentReturns404() {
        when(repository.findById(4L)).thenReturn(Optional.empty());
        assertEquals(404,assertThrows(ResponseStatusException.class,()->service.get(4L)).getStatusCode().value());
    }
}
