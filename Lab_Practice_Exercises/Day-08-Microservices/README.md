# Day 08 — Microservices

Split the monolith into independently deployed student, course and marks services and database schemas.

## Run

Use Java 17+ and Maven. In separate terminals run mvn spring-boot:run from each project, in this order:

- student-service on port 8081.
- course-service on port 8082.
- marks-service on port 8083.

For MySQL, execute database/init.sql, set MYSQL_USER and MYSQL_PASSWORD, and run each business service with "-Dspring-boot.run.profiles=mysql". H2 is available by default for local exploration. Import the Postman collection and run it in order.

## Execution screenshot

[View the captured execution results](screenshots/execution.png)
