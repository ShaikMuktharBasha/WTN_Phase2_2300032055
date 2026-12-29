# Demonstration and video script

1. Introduce the centralized Student Management System. Show the gateway, service registry, database ownership and Kafka architecture.
2. Sign in as administrator. Create a department, create an instructor with an initial password, create a course and assign that instructor. Show the Swagger contract and the course record.
3. Sign out and register a student in the same department and semester. Sign in and enroll. Explain that eligibility and capacity are checked by CourseService. Refresh the page to show that the HTTP-only session persists.
4. Sign in as the assigned instructor. Open the roster and record one ABSENT and one LATE session on distinct dates. Enter internal 34 and external 51. Leave the result as a draft momentarily, then publish.
5. Return as the student. Show 50% attendance, the 85-point A result, GPA, notifications and a CSV download. Open the result sheet print preview.
6. As administrator, show the departmental analytics. Send a student token to GET /api/students and show HTTP 403.
7. Send GET /api/students/catalogue as an authenticated user. Stop the course service and repeat four times. Show HTTP 503 and the circuit breaker events at http://localhost:8081/actuator/circuitbreakerevents using the admin token. Restart CourseService, wait for it to register and for the cooldown, then send two successful requests. Show OPEN, HALF_OPEN and CLOSED.
8. Show the MySQL records before and after a service restart, the test output, and the project repository. End with the demonstration setup and startup command.

To repeat the workflow without a browser, set DEMO_PASSWORD and run python documentation/smoke.py from Capstone_Project. It creates uniquely named records and waits for the notification consumer to process all four event types.
