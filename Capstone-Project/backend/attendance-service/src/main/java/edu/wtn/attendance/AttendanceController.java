package edu.wtn.attendance;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {
    private final AttendanceService service;
    public AttendanceController(AttendanceService service) { this.service=service; }

    @GetMapping("/me") @PreAuthorize("hasRole('STUDENT')")
    public AttendanceService.Report personal(Authentication auth) { return service.personal(auth.getName()); }

    @GetMapping("/students/{id}") @PreAuthorize("hasRole('ADMIN')")
    public AttendanceService.Report student(@PathVariable long id) { return service.report(id); }

    @GetMapping("/courses/{id}") @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<Attendance> course(@PathVariable long id,@RequestParam(required=false) LocalDate date,Authentication auth) {
        return service.course(id,date,auth);
    }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','FACULTY')") @ResponseStatus(HttpStatus.CREATED)
    public Attendance add(@Valid @RequestBody Entry entry,Authentication auth) {
        return service.add(entry.studentId(),entry.courseId(),entry.sessionDate(),entry.status(),auth);
    }

    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public Attendance edit(@PathVariable long id,@Valid @RequestBody Correction input,Authentication auth) {
        return service.edit(id,input.status(),auth);
    }

    public record Entry(@Positive long studentId,@Positive long courseId,@NotNull @PastOrPresent LocalDate sessionDate,@NotNull Attendance.Status status) {}
    public record Correction(@NotNull Attendance.Status status) {}
}
