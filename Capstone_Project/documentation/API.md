# Gateway API

Base URL is http://localhost:8080/api. Browser access through the frontend proxy uses the session cookie. For Postman send X-Portal-Request: same-origin and X-Portal-Client: cli on login and use the response token as Authorization: Bearer. Replies use 200 for reads and updates, 201 for creation and 204 for deletes. Validation errors include status, message and field details. Access without a valid session returns 401 and missing permissions return 403. Duplicate records and capacity conflicts return 409.

| Paths under /api | Methods and permissions |
| --- | --- |
| /auth/register, /auth/login, /auth/logout | POST public |
| /auth/me | GET session identity |
| /students, /students/{id} | GET list and POST admin, GET record admin or owner, PUT and DELETE admin |
| /students/me | GET and PUT own profile for students |
| /students/catalogue | GET discovery-backed course catalogue |
| /departments/catalogue | GET public registration dropdown |
| /departments, /departments/{id} | GET authenticated, POST, PUT and DELETE admin |
| /courses, /courses/{id} | GET authenticated, POST, PUT and DELETE admin |
| /courses/eligible | GET student |
| /courses/{id}/students | GET admin or assigned faculty |
| /faculty, /faculty/{id} | Admin CRUD, GET record also available to its owner |
| /faculty/me, /faculty/{id}/courses | GET own faculty profile and assigned courses |
| /enrollments, /enrollments/me | GET admin history and student history respectively |
| /enrollments/{courseId} | POST enroll, DELETE drop, student only |
| /attendance, /attendance/{id} | POST attendance, PUT correction, admin or assigned faculty |
| /attendance/courses/{id} | GET course attendance with optional date, admin or assigned faculty |
| /attendance/me, /attendance/students/{id} | GET own student report or admin student report |
| /marks, /marks/{id}, /marks/courses/{id} | POST, PUT, GET, admin or assigned faculty |
| /results/{id}/publish | POST admin or assigned faculty |
| /results/me, /reports/me, /reports/me.csv | GET own published results, report and CSV, student only |
| /results/students/{id} | GET published history, admin |
| /reports/departments, /reports/achievers | GET institutional results, admin |
| /reports/courses/{id} | GET course results, admin or assigned faculty |
| /notifications, /notifications/{id}/read | GET inbox, PUT read receipt, recipient only |

Student-list query parameters are query, department, page, size, sort and direction. Page indexes start at 0. Valid sorts are id, studentName, rollNumber, email and semester.

Each business service exposes Swagger UI on /swagger-ui/index.html and OpenAPI on /v3/api-docs at its direct port. Use the gateway or set a bearer header for protected requests. Internal endpoints are service-only. Refer to the Postman examples for payloads and the full role-to-role workflow.


An authenticated Admin can create a 24-hour, single-use invitation with `POST /api/auth/staff-invitations` and an `email` and `role` of `ADMIN` or `FACULTY`. Provide the returned code privately to the invitee. The registration screen redeems it through `POST /api/auth/register/staff`. The request includes the invited email, role, code, and new password. Faculty also supply `facultyProfile` with `name`, `designation`, and `departmentId`. Student password and Google registration remain available through their existing endpoints.
