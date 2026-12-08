# CollabNotes Phase 1 Setup

Phase 1 establishes the React/Vite frontend, Spring Boot REST backend, and environment-based PostgreSQL configuration for Supabase.

## Architecture

The browser communicates only with the Spring Boot API over HTTP/JSON. The backend owns business logic and database access. Supabase is managed PostgreSQL; the React application never receives database credentials and never uses the Supabase JavaScript database client.

## Local startup

1. Copy `backend/.env.example` to `backend/.env` and fill in Supabase PostgreSQL values when available.
2. Copy `frontend/.env.example` to `frontend/.env`.
3. In `backend/`, run `mvn spring-boot:run`.
4. In `frontend/`, run `npm install` once, then `npm run dev`.
5. Open `http://localhost:5173`.

The API health endpoint is `GET http://localhost:8080/api/v1/health`. The database check is `GET http://localhost:8080/api/v1/health/database`.

## Phase 1 verification status

The Phase 1 acceptance checks have been completed locally:

- React dependencies installed and production build completed successfully.
- Vite development server started on port `5173`.
- Maven build and Spring Boot tests completed successfully with Java 25.
- `GET /api/v1/health` returned HTTP `200` with status `UP`.
- CORS was verified for `http://localhost:5173`.
- Supabase PostgreSQL connectivity returned HTTP `200` with status `UP` through `GET /api/v1/health/database`.
- `backend/.env` is excluded from Git; only `backend/.env.example` is committed.

Do not mark future phases complete based on this checklist. Authentication, application tables, pages, editors, real-time synchronization, presence, sharing, and authorization remain out of scope for Phase 1.

## Supabase connection choice

For local development, use Supabase's connection pooler when direct database connectivity is restricted by the local network or when many short-lived development connections are expected. A direct connection is also valid when IPv6/network access is available. In both cases, use the values supplied by Supabase and never commit them.

## Scope boundary

Authentication, authorization, workspaces, pages, rich-text editing, WebSockets, Yjs, presence, and sharing are deferred to later phases.
