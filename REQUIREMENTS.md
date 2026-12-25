# Requirements

Primary source: HANDS-ON LAB EXERCISES.docx. The day numbers below preserve the document's examples and use the requested sequence for the remaining topics.

- Day-01-Spring-REST: Spring REST CRUD and Postman.
- Day-02-Spring-Data-JPA: MySQL studentdb, JpaRepository CRUD and findByDepartment, findByStudentName, findByMarksGreaterThan.
- Day-03-JPA-Advanced: Pagination, name/marks sorting, department filter, Student–Address, Department–Student, Student–Course and JPQL.
- Day-04-Exception-Handling: Bean Validation, StudentNotFoundException, DuplicateStudentException, InvalidMarksException and controller advice.
- Day-05-Spring-Testing: JUnit, Mockito service tests and MockMvc integration.
- Day-06-OpenAPI-Swagger: Springdoc operations, parameters, response codes, schemas and interactive Swagger UI.
- Day-07-Monolithic-Architecture: Student, course, marks and department modules and architecture comparison.
- Day-08-Microservices: Independent student, course and marks services on 8081–8083 with separate databases and Postman.
- Day-09-Eureka-OpenFeign: Eureka registration, OpenFeign and LoadBalancer.
- Day-10-Spring-Cloud-Gateway: Discovery routing for students, courses and marks and direct-access comparison.
- Day-11-Resilience4J: Failure simulation, fallback and CLOSED, OPEN and HALF_OPEN states.
- Day-12-Apache-Kafka: student-events producer, marks-service consumer and registration workflow.
- Day-13-GenAI-Backend: Backend mini-project and GenAI tests, exception debugging, verified SQL and service review.
- Day-14-React-Setup: Vite and JSX Welcome component.
- Day-15-React-Components: Header, Footer, StudentList, StudentDetails and reusable cards for five students.
- Day-16-React-Props-State: Props, counter, total and average marks, pass/fail and search.
- Day-17-React-Events-Refs-Lifecycle: Click, change and submit events, DOM refs, class lifecycle and useEffect.
- Day-18-React-Forms: Controlled and uncontrolled registration, required/email/roll validation and results.
- Day-19-React-HOC-Render-Props: withLogger for student/course lists and render props.
- Day-20-React-Context-Router: Home, Student, Courses and About routes, auth context and protected dashboard.
- Day-21-React-Routing-NodeJS: Nested and student ID routes, HTTP JSON server, modules, buffers, streams and files.
- Day-22-React-Backend-Integration: Spring REST registration, list, update, delete, search, loading and errors.
- Day-23-React-Mini-Project: Completed React Student Management CRUD mini-project.
- Day-24-TypeScript: Primitive types, arrays, functions, loops, conditions, student class, inheritance and interfaces.
- Day-25-Angular-CLI: CLI workspace, Header, Footer, Home and Student.
- Day-26-Angular-Data-Binding: Student profile, interpolation, property, event and ngModel binding.
- Day-27-Angular-Directives-Pipes: Modern and traditional control flow, ngClass, ngStyle, five built-in pipes and department filtering.
- Day-28-Angular-Component-Communication: Parent, reusable child cards, Input and Output with EventEmitter.
- Day-29-Angular-Lifecycle: All eight hooks, record loading, input changes, logging and cleanup.
- Day-30-Angular-Services-DI: Injected StudentService with CRUD.
- Day-31-Angular-Routing-REST: RouterLink, RouterOutlet, home/list/details/add routes, HttpClient, MySQL, loading and errors.
- Day-32-Angular-Forms: Template and reactive forms, required/minlength/email/pattern/min/max and REST submission.
- Day-33-Angular-Material: Student dashboard and CRUD with toolbar, sidenav, sortable paginated table, fields, buttons and dialogs.
 
## Capstone

- Build a React/Vite/Tailwind university portal. Protect and scope every API with Spring Security, JWT and BCrypt. Public registration creates students only.
- Deploy six Java 17 Spring Boot services and their MySQL 8 schemas: auth (8084), student (8081), faculty (8085), course (8082), attendance (8086) and result (8083). Eureka (8761) and Gateway (8080) support discovery and routing. React uses port 5173.
- Support student profiles and history, department/course/faculty CRUD and faculty assignment, eligible capacity-limited enrollment, date-wise attendance, marks and publication, semester grades/GPA, institutional and personal reporting, CSV, printing and notifications.
- Maintain unique identities, local foreign keys and ID-based cross-service relationships. Results own marks. Document academic calculations and configure grading, passing and attendance thresholds.
- Use Feign, load balancing, bounded timeouts and Resilience4J unavailable responses. Publish registration, enrollment, attendance and result events through Kafka with idempotent consumers.
- Verify admin setup, student registration/enrollment and reports, faculty attendance/marks/publication, Kafka notifications, failure recovery, access controls, persistence and independent daily execution.
- Supply Compose, initialization/seed SQL, Windows and VS Code instructions, demo accounts, OpenAPI, Postman, diagrams, tests and real evidence, GenAI review, demonstration guide and script.
- Use a main-branch repository with individual daily commits and logical capstone commits. Publish when GitHub tooling, authentication and authorization are available.
