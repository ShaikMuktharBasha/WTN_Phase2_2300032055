package edu.wtn.result;


import edu.wtn.common.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class ResultService {
    private final ResultRepository results;
    private final CourseAccess courses;
    private final StudentClient students;
    private final Grading grading;
    private final Outbox events;

    public ResultService(ResultRepository results,CourseAccess courses,StudentClient students,Grading grading,Outbox events) {
        this.results=results;this.courses=courses;this.students=students;this.grading=grading;this.events=events;
    }

    @Transactional
    public ExamResult add(long studentId,long courseId,int internal,int external,Authentication auth) {
        var course=courses.canTeach(courseId,auth);
        courses.requireEnrolled(courseId,studentId);
        if(results.findByStudentIdAndCourseIdAndSemester(studentId,courseId,course.semester()).isPresent()) {
            throw new ResponseStatusException(CONFLICT,"Marks already exist for this course and semester");
        }
        var row=new ExamResult();
        row.studentId=studentId;row.courseId=courseId;row.semester=course.semester();row.credits=course.credits();
        row.departmentId=course.departmentId();row.courseCode=course.code();row.courseName=course.name();
        return save(row,internal,external);
    }

    @Transactional
    public ExamResult edit(long id,int internal,int external,Authentication auth) {
        var row=locked(id);
        courses.canTeach(row.courseId,auth);
        courses.requireEnrolled(row.courseId,row.studentId);
        if(row.published) throw new ResponseStatusException(CONFLICT,"Published results are locked");
        return save(row,internal,external);
    }

    @Transactional
    public ExamResult publish(long id,Authentication auth) {
        var row=locked(id);
        courses.canTeach(row.courseId,auth);
        if (!row.published) {
            courses.requireEnrolled(row.courseId,row.studentId);
            var student=students.get(row.studentId);
            row.published=true;row.publishedAt=Instant.now();
            events.enqueue("result-events","RESULT_PUBLISHED",student.email(),row.studentId,row.courseId,
                row.courseCode+" semester "+row.semester+" result is available.");
        }
        return row;
    }

    ExamResult save(ExamResult row,int internal,int external) {
        var score=grading.score(internal,external);
        row.internalMarks=internal;row.externalMarks=external;
        row.total=score.total();row.percentage=score.percentage();row.grade=score.grade();
        row.points=score.points();row.passed=score.passed();
        return results.save(row);
    }

    List<ExamResult> course(long course,Authentication auth) {
        courses.canTeach(course,auth);
        return results.findByCourseIdOrderByStudentId(course);
    }

    Transcript personal(String email) { return transcript(students.byEmail(email).id()); }

    Transcript transcript(long studentId) {
        var student=students.get(studentId);
        var rows=results.findByStudentIdAndPublishedTrueOrderBySemesterAscCourseCodeAsc(studentId);
        var grouped=rows.stream().collect(Collectors.groupingBy(row -> row.semester,TreeMap::new,Collectors.toList()));
        var semesters=grouped.entrySet().stream().map(group -> new Semester(group.getKey(),Grading.gpa(group.getValue()),group.getValue())).toList();
        return new Transcript(student.id(),student.name(),Grading.gpa(rows),semesters);
    }

    List<DepartmentReport> departments() {
        var grouped=results.findByPublishedTrue().stream().collect(Collectors.groupingBy(row -> row.departmentId,TreeMap::new,Collectors.toList()));
        return grouped.entrySet().stream().map(group -> {
            var rows=group.getValue();
            long passed=rows.stream().filter(row -> row.passed).count();
            double mean=rows.stream().mapToDouble(row -> row.percentage).average().orElse(0);
            return new DepartmentReport(group.getKey(),rows.size(),passed,rows.size()-passed,Grading.round(mean));
        }).toList();
    }

    String csv(Transcript transcript) {
        var text=new StringBuilder("semester,course,internal,external,total,percentage,grade,passed,sgpa,cgpa\r\n");
        for(var semester:transcript.semesters()) for(var row:semester.results()) {
            text.append(semester.semester()).append(',').append(csvCell(row.courseCode)).append(',')
                .append(row.internalMarks).append(',').append(row.externalMarks).append(',').append(row.total).append(',')
                .append(row.percentage).append(',').append(csvCell(row.grade)).append(',').append(row.passed).append(',')
                .append(semester.sgpa()).append(',').append(transcript.cgpa()).append("\r\n");
        }
        return text.toString();
    }

    private String csvCell(String cell) {
        if(cell.matches("^[=+@-].*")) cell="'"+cell;
        return "\""+cell.replace("\"","\"\"")+"\"";
    }

    private ExamResult locked(long id) { return results.lock(id).orElseThrow(() -> new ResourceNotFoundException("Result")); }

    record Semester(int semester,double sgpa,List<ExamResult> results) {}
    record Transcript(long studentId,String studentName,double cgpa,List<Semester> semesters) {}
    record DepartmentReport(long departmentId,long results,long passed,long failed,double averagePercentage) {}
}
