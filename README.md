# Wipro TalentNext Phase 2

**Roll number 2300032055**

This repository contains **33 hands-on labs** and a **Student Management System** capstone. The labs progress from Spring REST and JPA through microservices, React, TypeScript, and Angular, using student management as the common domain.

[Open the live portal](https://wtn-student-portal-2300032055.vercel.app/) · [Run the capstone locally](Capstone_Project/README.md) · [Browse the 33 labs](#lab-index)

## Try the capstone

1. Open the [live sign-in page](https://wtn-student-portal-2300032055.vercel.app/login).
2. Select **Continue with Google** with a Gmail or Google Workspace account. On your first visit, fill in the student profile and select **Save profile**. New Google users can start without a portal password. You can also [register with email and password](https://wtn-student-portal-2300032055.vercel.app/register).
3. From the student dashboard, browse eligible courses, check attendance, and view published results. The first API request after inactivity may take longer while Render starts the demo backend.

| Role | What you can do |
| --- | --- |
| Student | Manage your profile, enroll in eligible courses, review attendance and published marks, and download academic reports. |
| Faculty | Open assigned course rosters, record attendance, enter marks, and publish results for assigned courses. |
| Administrator | Manage students, faculty, departments, courses, and faculty assignments, and review institutional reports. |

### Live demo accounts

These accounts are for the [live Vercel sign-in page](https://wtn-student-portal-2300032055.vercel.app/login). Request the demo passwords privately from the repository owner. To create a new Admin or Faculty account, an existing Admin can generate a one-time code under **Staff invitations**. On the registration page, select the invited role and enter the code with the associated email.

| Role | Live demo email |
| --- | --- |
| Admin | `admin.demo@talentnext.example.com` |
| Faculty | `faculty.demo@talentnext.example.com` |
| Student | `student.demo@talentnext.example.com` |

### Hosted demo and local microservices

| Edition | How it runs |
| --- | --- |
| **Hosted demo** | React and Vite on Vercel send API requests to a Spring Boot service on Render, backed by a separate PostgreSQL database. [Hosted setup](Capstone_Project/Render_Demo/README.md) |
| **Full capstone** | React and Vite call Spring Cloud Gateway. Eureka discovers six Spring Boot services for authentication, students, faculty, courses, attendance, and results. MySQL stores service data, and Kafka carries academic events. [Architecture and data model](Capstone_Project/documentation/ARCHITECTURE.md) |

## Run locally

### Full capstone with Docker Compose

Install Docker with Compose. From the repository root, copy the environment template.

```powershell
cd Capstone_Project
Copy-Item .env.example .env
```

Set the database passwords, `JWT_SECRET`, and `INTERNAL_SECRET` in `.env` using the [capstone setup guide](Capstone_Project/README.md). Then start the stack.

```powershell
docker compose up --build
```

| Local entry point | URL |
| --- | --- |
| React portal | [localhost:5173](http://localhost:5173) |
| API gateway health | [localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
| Eureka dashboard | [localhost:8761](http://localhost:8761) |

### Local demo logins

**Docker Compose only.** These accounts are created in your local database when `PORTAL_DEMO_SEED=true` (the default in `.env.example`). Use them at [localhost:5173/login](http://localhost:5173/login). On [Vercel](https://wtn-student-portal-2300032055.vercel.app/login), register or use Google for student access. Ask the repository owner privately for hosted Admin or Faculty access.

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@talentnext.test` | `Practice-2026!` |
| Faculty | `faculty@talentnext.test` | `Practice-2026!` |
| Student | `student@talentnext.test` | `Practice-2026!` |

The [capstone setup guide](Capstone_Project/README.md) also covers running without Docker.

### Individual labs

Use **Java 17+ and Maven** for Spring labs and **Node.js 22 and npm** for React, TypeScript, and Angular labs. Open the README for the lab you want to run. It lists commands, expected output, and any MySQL, Kafka, or supporting service requirements. Each lab README also links to its execution screenshot.

## Repository layout

```text
WTN_Phase2_2300032055/
├── Lab_Practice_Exercises/   Day 01–33 source and instructions
├── Capstone_Project/
│   ├── Frontend/             React portal
│   ├── Backend/              Six business services, gateway, and discovery
│   ├── Render_Demo/          Hosted Spring Boot edition
│   ├── database/             MySQL initialization scripts
│   ├── documentation/        Architecture, API, demo, and verification guides
│   └── postman/              API collection and local environment
├── REQUIREMENTS.md           Lab and capstone requirements
└── TASKS.md                  Implementation checklist
```

## Lab index

### Spring Boot and microservices

- [Day 01 · Spring REST](Lab_Practice_Exercises/Day-01-Spring-REST/README.md)
- [Day 02 · Spring Data JPA](Lab_Practice_Exercises/Day-02-Spring-Data-JPA/README.md)
- [Day 03 · JPA Advanced](Lab_Practice_Exercises/Day-03-JPA-Advanced/README.md)
- [Day 04 · Exception Handling](Lab_Practice_Exercises/Day-04-Exception-Handling/README.md)
- [Day 05 · Spring testing with JUnit, Mockito, and MockMvc](Lab_Practice_Exercises/Day-05-Spring-Testing/README.md)
- [Day 06 · OpenAPI and Swagger](Lab_Practice_Exercises/Day-06-OpenAPI-Swagger/README.md)
- [Day 07 · Monolithic Architecture](Lab_Practice_Exercises/Day-07-Monolithic-Architecture/README.md)
- [Day 08 · Microservices](Lab_Practice_Exercises/Day-08-Microservices/README.md)
- [Day 09 · Eureka and OpenFeign](Lab_Practice_Exercises/Day-09-Eureka-OpenFeign/README.md)
- [Day 10 · Spring Cloud Gateway](Lab_Practice_Exercises/Day-10-Spring-Cloud-Gateway/README.md)
- [Day 11 · Resilience4J](Lab_Practice_Exercises/Day-11-Resilience4J/README.md)
- [Day 12 · Apache Kafka](Lab_Practice_Exercises/Day-12-Apache-Kafka/README.md)
- [Day 13 · GenAI-assisted backend development](Lab_Practice_Exercises/Day-13-GenAI-Backend/README.md)

### React and Node.js

- [Day 14 · React Setup](Lab_Practice_Exercises/Day-14-React-Setup/README.md)
- [Day 15 · React Components](Lab_Practice_Exercises/Day-15-React-Components/README.md)
- [Day 16 · React props and state](Lab_Practice_Exercises/Day-16-React-Props-State/README.md)
- [Day 17 · React events, refs, and lifecycle](Lab_Practice_Exercises/Day-17-React-Events-Refs-Lifecycle/README.md)
- [Day 18 · React Forms](Lab_Practice_Exercises/Day-18-React-Forms/README.md)
- [Day 19 · Higher-order components and render props](Lab_Practice_Exercises/Day-19-React-HOC-Render-Props/README.md)
- [Day 20 · React Context and Router](Lab_Practice_Exercises/Day-20-React-Context-Router/README.md)
- [Day 21 · React routing and Node.js](Lab_Practice_Exercises/Day-21-React-Routing-NodeJS/README.md)
- [Day 22 · React API integration](Lab_Practice_Exercises/Day-22-React-Backend-Integration/README.md)
- [Day 23 · React CRUD mini-project](Lab_Practice_Exercises/Day-23-React-Mini-Project/README.md)

### TypeScript and Angular

- [Day 24 · TypeScript](Lab_Practice_Exercises/Day-24-TypeScript/README.md)
- [Day 25 · Angular CLI](Lab_Practice_Exercises/Day-25-Angular-CLI/README.md)
- [Day 26 · Angular data binding](Lab_Practice_Exercises/Day-26-Angular-Data-Binding/README.md)
- [Day 27 · Angular directives and pipes](Lab_Practice_Exercises/Day-27-Angular-Directives-Pipes/README.md)
- [Day 28 · Angular component communication](Lab_Practice_Exercises/Day-28-Angular-Component-Communication/README.md)
- [Day 29 · Angular Lifecycle](Lab_Practice_Exercises/Day-29-Angular-Lifecycle/README.md)
- [Day 30 · Angular services and dependency injection](Lab_Practice_Exercises/Day-30-Angular-Services-DI/README.md)
- [Day 31 · Angular routing and REST](Lab_Practice_Exercises/Day-31-Angular-Routing-REST/README.md)
- [Day 32 · Angular Forms](Lab_Practice_Exercises/Day-32-Angular-Forms/README.md)
- [Day 33 · Angular Material](Lab_Practice_Exercises/Day-33-Angular-Material/README.md)

## Project documentation

- [Requirements](REQUIREMENTS.md) and [implementation checklist](TASKS.md)
- [Architecture, database design, and grading rules](Capstone_Project/documentation/ARCHITECTURE.md)
- [REST API guide](Capstone_Project/documentation/API.md) and [Postman collection](Capstone_Project/postman/portal.postman_collection.json)
- [Demonstration guide](Capstone_Project/documentation/DEMO.md) and [test execution report](Capstone_Project/documentation/TESTS.md)
