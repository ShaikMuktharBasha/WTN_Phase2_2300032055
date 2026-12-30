# Day 11 — Resilience4J

Stop CourseService, call /api/students/catalogue four times, and check /actuator/circuitbreakerevents on port 8081. Expect HTTP 503 during failure and CLOSED → OPEN. Restart CourseService, wait for discovery and the 10-second open interval, then call the endpoint twice to observe HALF_OPEN → CLOSED.

## Run

Use Java 17+ and Maven. In separate terminals run mvn spring-boot:run from each project, in this order:

- discovery on port 8761.
- student-service on port 8081.
- course-service on port 8082.
- marks-service on port 8083.
- gateway on port 8080.

For MySQL, execute database/init.sql, set MYSQL_USER and MYSQL_PASSWORD, and run each business service with "-Dspring-boot.run.profiles=mysql". H2 is available by default for local exploration. Import the Postman collection and run it in order.

Open http://localhost:8761 and confirm that all three business services register before running discovery-dependent requests.

## Execution screenshot

[View the captured execution results](screenshots/execution.png)
