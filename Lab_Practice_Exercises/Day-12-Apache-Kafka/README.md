# Day 12 — Apache-Kafka

Publish student registrations to student-events and read received registration IDs through GET /api/marks/registrations. Kafka sends use acknowledgement and a bounded wait. This lab demonstrates direct publication, with a transaction around student persistence.

## Run

Use Java 17+ and Maven. In separate terminals run mvn spring-boot:run from each project, in this order:

- discovery on port 8761.
- student-service on port 8081.
- course-service on port 8082.
- marks-service on port 8083.
- gateway on port 8080.

For MySQL, execute database/init.sql, set MYSQL_USER and MYSQL_PASSWORD, and run each business service with "-Dspring-boot.run.profiles=mysql". H2 is available by default for local exploration. Import the Postman collection and run it in order.

Open http://localhost:8761 and confirm that all three business services register before running discovery-dependent requests.

Start Kafka with docker compose up -d before the services. It listens on localhost:9092.

## Execution screenshot

[View the captured execution results](screenshots/execution.png)
