# Architecture and academic rules

The central portal combines profile, enrollment, attendance and result data while preserving independent database ownership. Functional requirements cover all three user roles. Operational requirements include bounded interservice timeouts, persistent records, role and ownership checks, duplicate protection, and reproducible local startup.

~~~mermaid
flowchart LR
    Browser[React university portal] --> Gateway[Spring Cloud Gateway 8080]
    Gateway --> Auth[Auth 8084]
    Gateway --> Student[Student 8081]
    Gateway --> Faculty[Faculty 8085]
    Gateway --> Courses[Course 8082]
    Gateway --> Attendance[Attendance 8086]
    Gateway --> Results[Result 8083]
    Registry[Eureka 8761] --- Gateway
    Registry --- Auth & Student & Faculty & Courses & Attendance & Results
    Auth --> AuthDB[(authdb)]
    Student --> StudentDB[(studentdb)]
    Faculty --> FacultyDB[(facultydb)]
    Courses --> CourseDB[(coursedb)]
    Attendance --> AttendanceDB[(attendancedb)]
    Results --> ResultDB[(resultdb)]
    Student & Courses & Attendance & Results --> Kafka[(Kafka)]
    Kafka --> Results
~~~

Auth creates the account and calls StudentService through Feign to create the profile, then activates the account. CourseService validates student eligibility and faculty identity through their service APIs. Attendance and Result verify course assignment and enrollment before writing records. StudentService course catalogue calls use a circuit breaker with a four-call window, 50% failure threshold, ten-second open interval and two half-open trial requests. Dependency failure returns HTTP 503.

The gateway strips the /api prefix and uses Eureka to route requests. Business services validate JWT signatures and roles. Cross-service Feign endpoints require a separate service credential and are outside the gateway routes. Browser JWTs use HTTP-only, same-site cookies. Browser writes require a same-origin request header and CORS restricts other origins. CLI clients request a bearer token and pass the same request header for public authentication operations. Use TLS and managed secrets for shared deployment.

## Monolithic comparison

~~~mermaid
flowchart LR
    Client --> Spring[Single Spring process]
    Spring --> Student[Student module]
    Spring --> Course[Course and department modules]
    Spring --> Marks[Marks module]
    Marks --> Student & Course
    Student & Course & Marks --> DB[(Shared database)]
~~~

The Day 07 monolith deploys and changes schema together, with direct relationships and local transactions spanning modules. In the capstone each service deploys independently, uses HTTP and events for cross-service data, and must account for retries and failures.

## Logical ER diagram

~~~mermaid
erDiagram
    USER {
        string email PK
        string password_hash
        string role
        bool active
    }
    ADDRESS {
        long id PK
        string line
    }
    STUDENT {
        long id PK
        string roll_number UK
        string email UK
        long department_id
        long address_id FK
    }
    DEPARTMENT {
        long id PK
        string code UK
        string name UK
    }
    COURSE {
        long id PK
        string code UK
        long department_id FK
        long faculty_id
    }
    FACULTY {
        long id PK
        string email UK
        long department_id
    }
    ENROLLMENT {
        long id PK
        long student_id
        long course_id FK
        bool active
    }
    ATTENDANCE {
        long id PK
        long student_id
        long course_id
        date session_date
    }
    EXAM_RESULT {
        long id PK
        long student_id
        long course_id
        int semester
    }
    NOTIFICATION {
        string event_id PK
        string email
        string type
    }
    USER ||..o| STUDENT : email
    USER ||..o| FACULTY : email
    STUDENT ||--o| ADDRESS : owns
    DEPARTMENT ||--o{ COURSE : offers
    DEPARTMENT ||..o{ STUDENT : includes
    FACULTY |o..o{ COURSE : teaches
    COURSE ||--o{ ENROLLMENT : includes
    STUDENT ||..o{ ENROLLMENT : registers
    STUDENT ||..o{ ATTENDANCE : receives
    COURSE ||..o{ ATTENDANCE : records
    STUDENT ||..o{ EXAM_RESULT : receives
    COURSE ||..o{ EXAM_RESULT : assesses
    USER ||..o{ NOTIFICATION : receives
~~~

Solid relationships are implemented within a service schema. Dashed relationships use service APIs or account identity. Faculty assignments belong to CourseService. The enrollment join records the logical many-to-many relationship. Assessment pairs are unique by student, course and semester. Date-wise attendance is unique by student, course and session date. Existing courses with enrollment history retain their department, semester and credits.

## Registration and notifications

~~~mermaid
sequenceDiagram
    participant Browser
    participant Auth
    participant Student
    participant Kafka
    participant Result
    Browser->>Auth: POST /api/auth/register
    Auth->>Student: Create student profile
    Student->>Student: Store student and outbox message
    Student-->>Auth: Profile created
    Auth-->>Browser: Activate account and return 201
    Student->>Kafka: student-events
    Kafka->>Result: STUDENT_REGISTERED
    Result->>Result: Persist notification by unique event ID
    Browser->>Result: GET /api/notifications via Gateway
~~~

Course, Attendance and Result similarly persist event rows with their business writes. The publisher retries unacknowledged events with backoff. Delivery is at least once and ResultService deduplicates using the notification primary key. Consumer failures retry four times before forwarding to the corresponding dead-letter topic.

## Academic rules

- Enrollment requires a course open for the student's department and current semester. An active enrollment consumes one seat. Dropping releases it and preserves enrollment history. The course row is locked during enrollment and drops.
- PRESENT and LATE count as attended. Percentage is attended sessions divided by recorded sessions times 100. Overall attendance uses all sessions, weighted by session count. The low threshold is 75% by default. An empty history displays zero with no low-attendance flag.
- Marks default to 40 internal and 60 external. Passing requires at least 40% overall and 35% in the external component. Passing grade bands begin at 90 (A+, 10), 80 (A, 9), 70 (B+, 8), 60 (B, 7), 50 (C, 6) and below (D, 5). A failing grade earns 0 points. Configure PORTAL_GRADES_INTERNAL_MAX, PORTAL_GRADES_EXTERNAL_MAX, PORTAL_GRADES_PASSING, PORTAL_GRADES_EXTERNAL_PASSING and PORTAL_GRADES_BANDS when starting ResultService.
- SGPA is sum of credits times grade points divided by credits attempted for the semester. CGPA applies the same calculation to all published semesters. Failed subjects remain in attempted credits. Responses display two-decimal percentages and GPA. Published results are locked.
- ResultService owns all examination marks. Profile academic history reads results from ResultService. The departmental report counts individual published assessments and reports their mean score and pass/fail counts.
