package edu.wtn.result;


import com.fasterxml.jackson.databind.ObjectMapper;
import edu.wtn.common.Contracts.*;
import edu.wtn.common.Outbox;
import jakarta.persistence.EntityManager;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcademicTest {
    private final Grading grading=new Grading(40,60,40,35,"90:A+:10,80:A:9,70:B+:8,60:B:7,50:C:6,0:D:5");

    @Test void validatesMarksGradesAndWeightsGpaByCredits() {
        assertThrows(InvalidMarksException.class,()->grading.score(41,32));
        assertFalse(grading.score(40,20).passed());
        var score=grading.score(34,51);
        assertEquals(85,score.total());
        assertEquals("A",score.grade());
        var pass=new ExamResult();pass.credits=4;pass.points=score.points();
        var fail=new ExamResult();fail.credits=2;
        assertEquals(6,Grading.gpa(List.of(pass,fail)));
    }

    @Test void publishesAResultOnce() {
        var repository=mock(ResultRepository.class);
        var access=mock(CourseAccess.class);
        var students=mock(StudentClient.class);
        var events=mock(Outbox.class);
        var auth=mock(Authentication.class);
        var result=new ExamResult();result.courseId=2;result.studentId=1;result.semester=1;result.courseCode="CS101";
        when(repository.lock(3)).thenReturn(Optional.of(result));
        when(students.get(1)).thenReturn(new StudentReference(1,"student@example.edu",1,1,"Diya"));
        var service=new ResultService(repository,access,students,grading,events);
        assertNotNull(service.publish(3,auth).publishedAt);
        assertTrue(service.publish(3,auth).published);
        verify(access,times(2)).canTeach(2,auth);
        verify(events).enqueue("result-events","RESULT_PUBLISHED","student@example.edu",1,2,"CS101 semester 1 result is available.");
    }

    @Test void consumesStudentEventAndIgnoresDuplicateId() throws Exception {
        var repository=mock(NotificationRepository.class);
        var entities=mock(EntityManager.class);
        var json=new ObjectMapper();
        var service=new NotificationService(repository,json,entities);
        String id=UUID.randomUUID().toString();
        when(repository.existsById(id)).thenReturn(false,true);
        var payload=json.writeValueAsString(new Event(id,"STUDENT_REGISTERED","student@example.edu",1,0,"Welcome"));
        service.receive(payload);
        service.receive(payload);
        var saved=org.mockito.ArgumentCaptor.forClass(Notification.class);
        verify(entities).persist(saved.capture());
        assertEquals(id,saved.getValue().id);
        assertEquals("student@example.edu",saved.getValue().email);
    }
}
