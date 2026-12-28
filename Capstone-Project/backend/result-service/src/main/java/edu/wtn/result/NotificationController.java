package edu.wtn.result;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name="Notifications",description="Marks, publication, academic reports and event notifications")
@RestController
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service=service; }

    @io.swagger.v3.oas.annotations.Operation(summary="GET /notifications")
    @GetMapping
    public List<Notification> personal(Authentication auth) { return service.personal(auth.getName()); }

    @io.swagger.v3.oas.annotations.Operation(summary="PUT /{id}/read")
    @PutMapping("/{id}/read") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable String id,Authentication auth) { service.markSeen(id,auth.getName()); }
}
