# Day 02 — Spring Data JPA

Persist the same Student model with Spring Data JPA and exercise three derived repository queries.

## Run

With Java 17+ and Maven, run mvn spring-boot:run from this directory. Import the Postman collection and run the requests in order.

Default storage is H2. For MySQL run database/init.sql, set MYSQL_USER and MYSQL_PASSWORD, then run mvn spring-boot:run "-Dspring-boot.run.profiles=mysql". Query studentdb.student to check persistence.

## Expected output

Create returns 201, list and update return 200, and delete returns 204. Retrieving a deleted ID returns 404.

## Execution screenshot

[View the captured execution results](screenshots/execution.png)
