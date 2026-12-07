# DevTrack

DevTrack is a full-stack issue and project management application built with React and Spring Boot. It demonstrates JWT authentication, role-based access, project and issue workflows, filtering, pagination, and automated tests.

## Stack

- Frontend: React 18, Vite
- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA
- Database: MySQL (normal profile) or in-memory H2 (`h2` profile)
- API examples: Postman collection at [`DevTrack.postman_collection.json`](DevTrack.postman_collection.json)

## Features

- Register and sign in with JWT authentication
- Role-aware project and issue management (ADMIN, DEVELOPER, TESTER)
- Create projects and issues, assign issues, and update issue statuses
- Dashboard summaries and paginated issue filtering
- Validation, centralized API error responses, and backend tests

## Run locally

### Backend

Requirements: Java 17+, Maven, and MySQL (unless using the H2 profile).

For MySQL, create the database with [`database/setup.sql`](database/setup.sql), then set the backend environment variables in your shell. Use your own database password and a randomly generated JWT secret of at least 32 bytes; do not commit them.

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-local-mysql-password>"
$env:JWT_SECRET = "<your-random-secret-of-at-least-32-bytes>"
cd backend
mvn spring-boot:run
```

To run with the in-memory H2 database instead:

```powershell
$env:JWT_SECRET = "<your-random-secret-of-at-least-32-bytes>"
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

The API is available at `http://localhost:8080/api`.

### Optional demo data

For a local demo with preloaded users, project, and issues, configure unique passwords and explicitly enable seeding before starting the backend:

```powershell
$env:SEED_DATA = "true"
$env:SEED_ADMIN_PASSWORD = "<your-admin-demo-password>"
$env:SEED_DEVELOPER_PASSWORD = "<your-developer-demo-password>"
$env:SEED_TESTER_PASSWORD = "<your-tester-demo-password>"
```

The frontend login screen can fill in the demo account email; enter the matching password you configured. Without seeding, create an account from the registration screen.

### Frontend

Requirements: Node.js 20+ and npm.

```powershell
cd frontend
npm ci
npm run dev
```

The frontend uses `http://localhost:8080/api` by default. To use another API URL, set `VITE_API_URL` in a local `frontend/.env` file; local environment files are ignored by Git.

## Tests and production build

Run backend tests from `backend`:

```powershell
mvn test
```

Build the frontend from `frontend`:

```powershell
npm ci
npm run build
```

## Configuration and security

- Never commit `.env` files, passwords, signing keys, or production credentials.
- `JWT_SECRET` and `DB_PASSWORD` must be configured for the backend; the application does not provide production secrets.
- Demo seeding is off by default. If enabled, all three demo passwords must be supplied through environment variables.
- Use unique demo credentials only for local development. Do not reuse production passwords.
