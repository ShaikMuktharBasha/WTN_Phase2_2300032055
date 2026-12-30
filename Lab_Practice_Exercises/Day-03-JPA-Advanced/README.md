# Day 03 — JPA Advanced

Page and sort students, filter by department and explore seeded JPA relationships and a JPQL query.

## Run

With Java 17+ and Maven, run mvn spring-boot:run from this directory. Import the Postman collection and run the requests in order.

Default storage is H2. For MySQL run database/init.sql, set MYSQL_USER and MYSQL_PASSWORD, then run mvn spring-boot:run "-Dspring-boot.run.profiles=mysql". Query studentdb.student to check persistence.

Try /students/page?sort=marks&direction=desc and /students/achievers?department=Computing&minimum=70. The seeded student includes an address and course.

## Expected output

Create returns 201, list and update return 200, and delete returns 204. Retrieving a deleted ID returns 404.

## Execution screenshot

[View the captured execution results](screenshots/execution.png)
