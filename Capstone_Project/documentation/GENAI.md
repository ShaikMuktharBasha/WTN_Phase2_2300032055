# GenAI-assisted engineering

The lab document and submitted requirements drove feature traceability. GenAI assisted with API test boundaries, checking Angular template errors against the compiler output, and reviewing Spring registration and event delivery.

- Test design included invalid and duplicate registrations, role and ownership checks, course capacity, invalid marks, hidden draft results, attendance thresholds and GPA weighting. The suites use Mockito, MockMvc and Vitest. The smoke script checks the actual gateway and services.
- A review of direct Kafka publication identified the JDBC/Kafka commit window. The capstone commits a durable outbox record with the business operation and lets the poller dispatch it after commit. Consumer retries are safe because recipients key notifications by event ID.
- An Angular build diagnosed a required outputPath property in the CLI configuration. The list/detail build also identified an unsupported alias on the secondary conditional branch. The subsequent build validated both corrections.
- The API and architecture guides describe the service boundaries, role access, event contracts and verification steps alongside the executable Postman collection.
