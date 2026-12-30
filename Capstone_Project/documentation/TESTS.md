# Verification

| Scope | Command or check | Result |
| --- | --- | --- |
| Spring labs 01–12 | Maven verify for each module | Passed. Day 05 and Day 06 each ran five Mockito and three MockMvc tests. |
| Spring lab 13 | Maven verify in all five modules | Passed. The student module ran three Mockito tests. |
| React labs 14–23 | npm run build per project | All ten built. |
| TypeScript lab 24 | npm test | Build and one calculation test passed. |
| Angular labs 25–33 | npm run build per project | All nine built. |
| Browser lab demonstrations | Headless Chrome against the compiled applications | Passed for Days 14–21 and 25–30. Captures are in the corresponding screenshots directories. |
| Spring and Node runtime | Native HTTP requests | CRUD, filtering, validation, Swagger or monolith operations passed in Days 01–07. The Day 21 Node server streamed actual student JSON. |
| Spring distributed labs | Native HTTP requests against Days 08–13 | All six launched independently. Discovery, Feign, gateway routing, failure and recovery, and the registration event consumer were exercised where applicable. |
| MySQL lab profiles and queries | MySQL 8 and the Day 02 API | The API stored a student with 87 marks. The Day 13 filtered query and department average returned the expected row and 87.00 average. |
| React and Angular integration | Headless Chrome and the live Spring student API | Passed for Days 22, 23, 31, 32 and 33. Together with the browser labs above, these account for 19 application screenshots. |
| Spring and TypeScript execution captures | Local HTTP checks, Maven tests, and Node console output | Added 14 captures for Days 01–13 and 24. Every lab now links to execution evidence. |
| Capstone backend | Maven verify | All modules built. All 11 JUnit, Mockito and MockMvc tests passed. |
| Capstone frontend | npm run build, npm test | Build and all three Vitest tests passed. |
| Capstone browser | Headless Chrome against the running portal | Admin, faculty and student sign-in, dashboards, attendance, session reload, CSV download, notifications and route protection passed. Seven execution screenshots are in the capstone screenshots directory. |
| Swagger | Generated contract from the running StudentService | Bearer authentication and documented student routes verified. Internal service paths are excluded. |
| Docker Compose YAML | Parse the service and volume definitions | Parsed 11 services and two named volumes. |

The runnable integration scenario is documentation/smoke.py. It creates separate records for the administrator, faculty and student workflow. It verifies role boundaries, marks validation, result publication and all four Kafka notifications before marking a notification read.

## Native integration on Windows

MySQL 8.0.40, Kafka 3.9.1 and the Spring services ran locally. Maven targeted Java 17 and verification used the installed Java 21 runtime. The gateway workflow verified both administrative setup and faculty assignment, student registration and duplicate-enrollment rejection, attendance calculation, marks validation, hidden drafts, publication, the semester result, CSV, and notification delivery and acknowledgement. The published row was present in MySQL and remained visible after ResultService restarted. Stopping CourseService returned HTTP 503. After restarting it, the recorded breaker transitions included CLOSED to OPEN, OPEN to HALF_OPEN and HALF_OPEN to CLOSED.

Docker Desktop and GitHub CLI were unavailable on the verification host. Compose was parsed and service behavior was exercised natively.
