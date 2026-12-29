# Student Management System

A university portal for maintaining student and faculty records, registering for courses, tracking attendance, and publishing and sharing examination results. Students see their own academic records. Faculty manage assigned courses. Administrators maintain the catalogue and view institutional reports.

## Docker on Windows

Install Docker Desktop with Linux containers and open a VS Code PowerShell terminal in this directory. Copy .env.example to .env and set the database passwords. The following PowerShell commands generate independent local keys. Paste their output into JWT_SECRET and INTERNAL_SECRET in .env.

    [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
    [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))

Use PowerShell 7 for those key-generation commands.

    docker compose up --build

Open the [student portal](http://localhost:5173) once Eureka shows all six business services at [localhost:8761](http://localhost:8761). The gateway is on [localhost:8080](http://localhost:8080). The default browser origin is http://localhost:5173. The example enables sample accounts only for local use. Change or remove them for any shared deployment.

| Role | Local demo email |
| --- | --- |
| Administrator | admin@talentnext.test |
| Faculty | faculty@talentnext.test |
| Student | student@talentnext.test |

The example demo password is Practice-2026!. The seeded student can enroll in CS101. The seeded faculty member is already assigned to CS101. Public registration creates student accounts. Set PORTAL_COOKIE_SECURE=true behind HTTPS. Browser sessions expire after 30 minutes by default. Logout clears the session cookie.

## Run without Docker

Install Java 17+, Maven, Node 22, MySQL 8 and Kafka 3.9. Start MySQL and Kafka locally, with Kafka listening on 9092, and create the six schemas using database/00-schemas.sql. Give each business service its own schema-limited database account. Use a new development database if enabling the demo seed.

Copy the sample environment file and set values as above. In PowerShell, run the following commands in the capstone directory:

    mvn -f Backend/pom.xml verify
    . .\documentation\load-local-env.ps1

Start each generated JAR in a separate terminal. On Windows, build from a separate directory or stop a service before rebuilding its in-use JAR. Load the same environment file in each terminal and set MYSQL_USER for the service's schema.

    java -jar Backend/eureka-server/target/eureka-server-1.0.0.jar
    java -jar Backend/api-gateway/target/api-gateway-1.0.0.jar

The business module names are auth-service, student-service, course-service, faculty-service, attendance-service and result-service. Start them after Eureka. For example:

    $env:MYSQL_USER = 'portal_student'
    java -jar Backend/student-service/target/student-service-1.0.0.jar

For the frontend:

    cd Frontend
    npm ci
    npm run dev

For a production frontend bundle use npm run build. The Vite and Nginx proxies send /api requests through the gateway, including HTTP-only session cookies.

## Deploy the frontend to Vercel

Import the GitHub repository and set the Vercel root directory to `Capstone_Project/Frontend`. Select the Vite preset. Use `wtn-student-portal-2300032055` as the project name if available.

The React portal calls relative `/api` URLs. Deploy the Spring gateway and its supporting services separately and give the gateway a public HTTPS origin. Add a rewrite from `/api/:path*` to `https://<gateway-host>/api/:path*` before the React rewrite in `Frontend/vercel.json`. Set `FRONTEND_ORIGIN` on Gateway and enable `PORTAL_COOKIE_SECURE=true` on AuthService. Keep database, Kafka, discovery and business services on the backend network. Leave demo seeding disabled for public deployments.

For a hosted Compose stack, set `FRONTEND_ORIGIN=https://wtn-student-portal-2300032055.vercel.app` and `PORTAL_COOKIE_SECURE=true` in the server's `.env`. Set `PORTAL_DEMO_SEED=false` and leave the demo faculty and student emails empty. To create the first administrator on a fresh database, set `DEMO_ADMIN_EMAIL` to the administrator's email and `DEMO_PASSWORD` to a new private password. Store these values on the backend host only.

Use `docker compose up -d --build api-gateway auth-service student-service faculty-service course-service attendance-service result-service` to start the backend and its Compose dependencies without launching the local frontend. Terminate HTTPS at a reverse proxy and forward the gateway's `/api/` routes. Preserve MySQL and Kafka volumes across deployments.

Verify the deployed login page, direct navigation to a React route, and an authenticated API request through the Vercel domain.

## Free Render demo

The [Render demo](Render_Demo/README.md) runs the capstone API in one Spring process using an isolated Postgres database. It shares the frontend and capstone domain code with the microservices edition.

## Verification and submission

- [API guide](documentation/API.md)
- [Architecture, ER diagram and academic rules](documentation/ARCHITECTURE.md)
- [Database initialization and sample records](documentation/seed-database.md)
- [Demonstration and recording script](documentation/DEMO.md)
- [Test execution report](documentation/TESTS.md)
- [Browser screenshots](screenshots/)
- [GenAI-assisted development](documentation/GENAI.md)
- [Postman collection](postman/portal.postman_collection.json) and [local environment](postman/local.postman_environment.json)
