# LAERVIK: Learning Management System

A learning platform where verified tutors publish courses, students learn and are assessed, and finished courses earn a verifiable certificate.

**Stack:** React, Vite, Tailwind · Spring Boot 3, Spring Security (JWT), JPA · MySQL

## Design decisions
- Access rules live on the server: role checks plus course ownership.
- Enrollment locks the course row, so the last seat cannot be sold twice.
- Module locks and completion are computed from submissions, not set by hand.
- Issued certificates survive course deletion so they stay verifiable.

## Run locally
Set `DB_PASSWORD`, `JWT_SECRET`, `MAIL_USERNAME`, `MAIL_PASSWORD` and `GEMINI_API_KEY`, start the backend, then run `npm install` and `npm run dev` in `lms-frontend`.

## Test
`cd lms-backend` then `./mvnw test`

## Deploy
Backend: build `lms-backend/Dockerfile`, add a MySQL database and a disk at `/app/uploads`. Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, the variables above, `APP_SITE_URL` (frontend address) and optionally `APP_DEMO_PASSWORD`.

Frontend: deploy `lms-frontend` with `VITE_API_URL=https://<backend>/api`.

## Screenshots
_Add screenshots here._
