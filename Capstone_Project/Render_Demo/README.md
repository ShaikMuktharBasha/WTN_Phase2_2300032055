# Capstone Render demo

This edition runs the capstone's Spring controllers and domain services in one JVM. The service adapters call the original contracts in process, and notifications are saved in the same Postgres transaction as the underlying change. The full deployment in Backend continues to use its six microservices, MySQL and Kafka.

## Render configuration

Create one free Docker web service from this repository. Use Capstone_Project as the root directory and Docker context, Render_Demo/Dockerfile as the Dockerfile, and /api/actuator/health as the health check. Give this demo its own Postgres database.

Set JDBC_DATABASE_URL to a JDBC URL with TLS enabled, DATABASE_USERNAME and DATABASE_PASSWORD to that database's credentials, and JWT_SECRET to a base64-encoded random value with at least 32 bytes. Store values in Render's environment settings. The default FRONTEND_ORIGIN is the existing capstone Vercel site and secure cookies are enabled.

Students use the registration link to create their own demo account. The server seeds a Computer Science department and a semester-one course. To bootstrap an administrator, set DEMO_ADMIN_EMAIL and DEMO_PASSWORD to a private email and a new strong password before deploying. Omit the faculty and student bootstrap settings so shared demo passwords do not reach the public instance.

## Hosted demo

The [Vercel portal](https://wtn-student-portal-2300032055.vercel.app/login) sends its API requests to the [free Render service](https://dashboard.render.com/web/srv-dcpjjdm8bjmc73equ2a0). The demo uses a separate free Neon Postgres project in Singapore. The original capstone microservices and their local data are separate from this deployment.

A first request after inactivity may need time to wake the free service. Student registration is available in the portal. The administrator password is stored as DEMO_PASSWORD in the Render service settings.

## Verify

Build with mvn -f Capstone_Project/Render_Demo/pom.xml package. Check the service's health endpoint, then register, sign in and read the student profile through the Vercel URL. Use fictitious student information for this demo.
