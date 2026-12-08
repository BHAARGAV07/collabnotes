# CollabNotes

CollabNotes is a production-oriented collaborative note-taking and knowledge-management application. It is being built phase by phase with a React frontend, a Java/Spring Boot backend, and Supabase PostgreSQL.

Phase 1 provides the project foundation, a backend health API, frontend-backend communication, and environment-based database configuration. Later phases will add authentication, workspaces, nested pages, rich-text editing, and CRDT-based real-time collaboration.

## Technology stack

- Frontend: React, Vite, JavaScript, Tailwind CSS, React Router, Axios
- Backend: Java 25, Spring Boot 3.5.16, Maven, Spring Web, Spring Data JPA, Validation
- Database: Supabase-managed PostgreSQL through the Spring Boot backend
- Future communication: WebSockets and Yjs, beginning in later phases

Spring Boot 3.5.16 is used because its official system requirements support Java through version 25.

## Architecture

```text
React + Vite
     |
     | HTTP / JSON
     v
Spring Boot REST API
     |
     | Spring Data JPA / PostgreSQL JDBC
     v
Supabase PostgreSQL
```

The frontend does not connect directly to Supabase and never receives database credentials. The Spring Boot application remains the central backend for future REST and WebSocket functionality.

## Repository structure

```text
collabnotes/
├── frontend/
│   ├── src/components/
│   ├── src/pages/
│   ├── src/services/
│   ├── src/hooks/
│   ├── src/layouts/
│   ├── src/assets/
│   ├── src/App.jsx
│   └── src/main.jsx
├── backend/
│   ├── src/main/java/com/collabnotes/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   ├── exception/
│   │   └── CollabNotesApplication.java
│   └── src/main/resources/application.yml
├── database/migrations/
├── docs/
├── .gitignore
└── README.md
```

## Prerequisites

- Java 25 JDK
- Maven 3.6.3 or later
- Node.js 20 or later and npm
- A Supabase project for database verification, or a local PostgreSQL instance
- Git

## Environment variables

Backend configuration is read from the process environment. For local convenience, copy `backend/.env.example` to `backend/.env`; Spring Boot imports it when running from the backend directory. The file is ignored by Git.

Required database variables:

```env
DB_HOST=your-project.pooler.supabase.com
DB_PORT=5432
DB_NAME=postgres
DB_USERNAME=postgres.your-project-ref
DB_PASSWORD=replace-with-your-password
DB_SSL_MODE=require
```

Optional variables are `SERVER_PORT` and `FRONTEND_ORIGIN`. The frontend uses:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

Never commit `.env` files or real credentials. Keep `.env.example` files committed as templates.

## Run locally

From the repository root:

```powershell
cd backend
mvn spring-boot:run
```

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## API health checks

```http
GET http://localhost:8080/api/v1/health
```

Expected response:

```json
{
  "status": "UP",
  "application": "CollabNotes",
  "message": "Backend is running successfully"
}
```

The database check is available at `GET /api/v1/health/database`. It returns `200` when PostgreSQL is reachable and `503` otherwise. The application health endpoint remains available when database credentials have not yet been configured.

Phase 1 has been locally verified: the Maven backend build and tests pass on Java 25, the frontend production build passes, CORS is configured for Vite, and the Supabase PostgreSQL health check returns `UP` with the configured environment values.

## Verification commands

```powershell
cd backend
mvn clean verify

cd ..\frontend
npm install
npm run build
```

## Development roadmap

1. Foundation and project setup — current phase
2. Authentication and user management
3. Workspace management
4. Nested pages and rich-text editor
5. Real-time collaborative editing with Yjs
6. Presence and collaboration experience
7. Sharing, permissions, and security
8. Testing, deployment, and final documentation

## Phase 1 scope boundary

Phase 1 intentionally does not implement Spring Security, JWT, users, workspaces, pages, Tiptap, WebSockets, Yjs, presence, sharing, or permissions.
