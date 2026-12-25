package edu.wtn;

import java.util.List;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;

@RestController
public class RegistrationConsumer {
    private final RegistrationRepository registrations;
    public RegistrationConsumer(RegistrationRepository registrations) { this.registrations = registrations; }

    @KafkaListener(topics = "student-events", groupId = "marks-registration")
    public void receive(String payload) {
        String[] values = payload.split(":", 2);
        var registration = new Registration();
        registration.eventId = java.util.UUID.fromString(values[0]).toString();
        registration.studentId = Long.parseLong(values[1]);
        registrations.save(registration);
    }

    @GetMapping("/marks/registrations")
    public List<Registration> registrations() { return registrations.findAll(); }
}
