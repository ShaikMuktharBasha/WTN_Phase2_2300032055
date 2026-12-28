package edu.wtn.result;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class ResultController {
    private final ResultService service;
    private final ResultRepository results;

    public ResultController(ResultService service,ResultRepository results) { this.service=service;this.results=results; }

    @GetMapping({"/results/me","/reports/me"}) @PreAuthorize("hasRole('STUDENT')")
    public ResultService.Transcript personal(Authentication auth) { return service.personal(auth.getName()); }

    @GetMapping("/results/students/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ResultService.Transcript student(@PathVariable long id) { return service.transcript(id); }

    @GetMapping({"/marks/courses/{id}","/reports/courses/{id}"}) @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<ExamResult> course(@PathVariable long id,Authentication auth) { return service.course(id,auth); }

    @PostMapping("/marks") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ExamResult add(@Valid @RequestBody Entry entry,Authentication auth) {
        return service.add(entry.studentId(),entry.courseId(),entry.internalMarks(),entry.externalMarks(),auth);
    }

    @PutMapping("/marks/{id}") @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ExamResult edit(@PathVariable long id,@Valid @RequestBody Marks input,Authentication auth) {
        return service.edit(id,input.internalMarks(),input.externalMarks(),auth);
    }

    @PostMapping("/results/{id}/publish") @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ExamResult publish(@PathVariable long id,Authentication auth) { return service.publish(id,auth); }

    @GetMapping("/reports/departments") @PreAuthorize("hasRole('ADMIN')")
    public List<ResultService.DepartmentReport> departments() { return service.departments(); }

    @GetMapping("/reports/achievers") @PreAuthorize("hasRole('ADMIN')")
    public List<ExamResult> achievers(@RequestParam(defaultValue="80") double minimum) { return results.findByMarksGreaterThan(minimum); }

    @GetMapping("/reports/me.csv") @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> csv(Authentication auth) {
        var transcript=service.personal(auth.getName());
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=academic-report.csv")
            .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(service.csv(transcript));
    }

    public record Entry(@Positive long studentId,@Positive long courseId,@NotNull Integer internalMarks,@NotNull Integer externalMarks) {}
    public record Marks(@NotNull Integer internalMarks,@NotNull Integer externalMarks) {}
}
