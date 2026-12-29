package edu.wtn.attendance;


import edu.wtn.common.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class AttendanceService {
    private final AttendanceRepository records;
    private final StudentClient students;
    private final CourseAccess courses;
    private final Outbox events;
    private final double threshold;

    public AttendanceService(AttendanceRepository records,StudentClient students,CourseAccess courses,Outbox events,
        @Value("${portal.attendance.threshold:75}") double threshold) {
        if (!Double.isFinite(threshold) || threshold<0 || threshold>100) throw new IllegalArgumentException("Attendance threshold must be 0–100");
        this.records=records;this.students=students;this.courses=courses;this.events=events;this.threshold=threshold;
    }

    @Transactional
    public Attendance add(long studentId,long courseId,LocalDate date,Attendance.Status status,Authentication auth) {
        var course=courses.canTeach(courseId,auth);
        courses.requireEnrolled(courseId,studentId);
        if (records.existsByStudentIdAndCourseIdAndSessionDate(studentId,courseId,date)) {
            throw new ResponseStatusException(CONFLICT,"Attendance already exists for this date");
        }
        var row=new Attendance();
        row.studentId=studentId;row.courseId=courseId;row.courseCode=course.code();row.sessionDate=date;
        return save(row,status);
    }

    @Transactional
    public Attendance edit(long id,Attendance.Status status,Authentication auth) {
        var row=records.findById(id).orElseThrow(() -> new ResourceNotFoundException("Attendance record"));
        courses.canTeach(row.courseId,auth);
        if (row.status==status) return row;
        return save(row,status);
    }

    private Attendance save(Attendance row,Attendance.Status status) {
        row.status=status;
        records.saveAndFlush(row);
        var summary=summarize(records.findByStudentIdAndCourseId(row.studentId,row.courseId),threshold);
        if (summary.low()) {
            var student=students.get(row.studentId);
            events.enqueue("attendance-events","LOW_ATTENDANCE",student.email(),student.id(),row.courseId,
                row.courseCode+" attendance is "+summary.percentage()+"%.");
        }
        return row;
    }

    List<Attendance> course(long id,LocalDate date,Authentication auth) {
        courses.canTeach(id,auth);
        return date==null?records.findByCourseIdOrderBySessionDateDesc(id):records.findByCourseIdAndSessionDateOrderByStudentId(id,date);
    }

    Report report(long id) {
        var history=records.findByStudentIdOrderBySessionDateDesc(id);
        var grouped=history.stream().collect(Collectors.groupingBy(row -> row.courseId,TreeMap::new,Collectors.toList()));
        var sections=grouped.entrySet().stream().map(group ->
            new CourseReport(group.getKey(),group.getValue().get(0).courseCode,summarize(group.getValue(),threshold))).toList();
        return new Report(summarize(history,threshold),sections,history,threshold);
    }

    Report personal(String email) { return report(students.byEmail(email).id()); }

    static Summary summarize(List<Attendance> rows,double threshold) {
        long attended=rows.stream().filter(row -> row.status!=Attendance.Status.ABSENT).count();
        double percentage=rows.isEmpty()?0:Math.round(10000.0*attended/rows.size())/100.0;
        return new Summary(rows.size(),attended,percentage,!rows.isEmpty() && 100.0*attended/rows.size()<threshold);
    }

    record Summary(long sessions,long attended,double percentage,boolean low) {}
    record CourseReport(long courseId,String courseCode,Summary summary) {}
    record Report(Summary overall,List<CourseReport> courses,List<Attendance> history,double threshold) {}
}
