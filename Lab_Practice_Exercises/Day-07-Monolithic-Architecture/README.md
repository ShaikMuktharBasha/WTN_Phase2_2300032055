# Day 07 — Student Management monolith

The student, department, course and marks modules share one process, transaction manager and database. Marks depend on an existing student and course. Students own their addresses and reference their departments and courses through JPA.

Run mvn spring-boot:run with Java 17+. The fixture exposes student and course IDs through GET /students and GET /courses. POST /marks accepts {"studentId":1,"courseId":1,"score":84}. GET /marks returns that assessment. GET and POST are also available for /departments and /courses. The student Postman collection exercises CRUD. For MySQL, initialize database/init.sql and activate the mysql profile with MYSQL_USER and MYSQL_PASSWORD.

## Architecture

~~~mermaid
flowchart LR
    Client --> Monolith[Single Spring Boot process]
    Monolith --> Students[Student]
    Monolith --> Department[Department]
    Monolith --> Course[Course]
    Monolith --> Marks[Marks]
    Marks --> Students & Course
    Students & Department & Course & Marks --> Database[(Shared database)]
~~~

The monolith deploys as one artifact and joins records in one transaction. The microservices exercise deploys each service independently with its own database and exchanges IDs over HTTP or Kafka.

## Execution screenshot

[View the captured execution results](screenshots/execution.png)
