package edu.wtn.result;


import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service=service; }

    @GetMapping
    public List<Notification> personal(Authentication auth) { return service.personal(auth.getName()); }

    @PutMapping("/{id}/read") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable String id,Authentication auth) { service.markSeen(id,auth.getName()); }
}
