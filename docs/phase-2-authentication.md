# CollabNotes Phase 2 — Authentication and User Management

Phase 2 adds the authentication foundation while keeping Spring Boot as the only application backend. React communicates with REST endpoints through Axios; it never connects directly to Supabase.

## Architecture

```text
React + Axios
    | access token in memory; refresh token in HTTP-only cookie
    v
Spring Security resource server
    v
Auth controllers -> Auth services -> JPA repositories
    v
Supabase PostgreSQL
```

The access token is a short-lived HMAC-SHA256 JWT. Its subject is the user UUID and it contains issuer, issued-at, and expiration claims. The refresh token is a cryptographically random opaque value. Only its SHA-256 hash is stored in PostgreSQL.

## Database tables

Flyway migration `V1__create_authentication_tables.sql` creates:

- `users`: UUID identity, normalized unique email, full name, BCrypt password hash, status, and timestamps.
- `refresh_tokens`: UUID identity, user foreign key, unique SHA-256 token hash, expiration, revocation timestamp, and creation timestamp.

Hibernate uses `ddl-auto: validate`; it does not create or modify production tables.

## API endpoints

| Method | Endpoint | Authentication | Purpose |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/register` | Public | Create a user |
| POST | `/api/v1/auth/login` | Public | Authenticate and issue access/refresh tokens |
| POST | `/api/v1/auth/refresh` | HTTP-only cookie + strict origin | Rotate refresh token and issue an access token |
| POST | `/api/v1/auth/logout` | HTTP-only cookie + strict origin | Revoke refresh token and clear cookie |
| GET | `/api/v1/users/me` | Bearer access token | Return the current safe user profile |

Registration and login errors do not expose password hashes. Login uses the same `Invalid email or password` response for unknown users and incorrect passwords.

## Token and cookie lifecycle

1. Login verifies the BCrypt password, returns a 15-minute access token, and sets a refresh cookie.
2. The refresh cookie is `HttpOnly`, `SameSite=Lax`, scoped to `/api/v1/auth`, and is not readable by JavaScript.
3. Refresh hashes the presented cookie, rejects missing/expired/revoked values, revokes the old database row, and creates a replacement.
4. Logout revokes the presented refresh token and expires the cookie.
5. React stores the access token only in memory. Axios attempts one refresh on a 401 response and never retries authentication endpoints, preventing refresh loops.

For local development, `COOKIE_SECURE=false` is required because the frontend uses HTTP. Set it to `true` behind HTTPS in production.

CSRF is disabled for the stateless bearer API, but the cookie-based refresh and logout endpoints require an exact `Origin` match with `FRONTEND_ORIGIN`. CORS also allows credentials only for that configured origin. This is a deliberate local-development defense for the cookie endpoints; production deployment should additionally use HTTPS and a documented CSRF/origin policy.

## Environment variables

Copy `backend/.env.example` to `backend/.env` and provide the Supabase database values plus:

```env
JWT_SECRET=at-least-32-random-bytes
JWT_ISSUER=collabnotes
JWT_ACCESS_TOKEN_EXPIRATION=900
JWT_REFRESH_TOKEN_EXPIRATION=604800
FRONTEND_ORIGIN=http://localhost:5173
COOKIE_SECURE=false
```

Never commit `backend/.env`, real passwords, or JWT secrets. The `.gitignore` keeps `.env.example` templates while excluding actual environment files.

## Run and test

From `backend/`, with the local environment configured:

```powershell
mvn test
mvn spring-boot:run
```

From `frontend/`:

```powershell
npm install
npm run build
npm run dev
```

On startup, Flyway applies the authentication migration and Hibernate validates the schema. The health endpoints remain available at `/api/v1/health` and `/api/v1/health/database`.

Example registration request (use a local test address):

```json
{
  "fullName": "Example User",
  "email": "user@example.com",
  "password": "StrongPassword123"
}
```

Do not put real passwords or tokens in documentation, source code, or logs.

## Phase 2 boundary

Workspace management, workspace membership and roles, nested pages, rich-text editing, WebSockets, Yjs, presence, sharing, and document authorization remain deferred to later phases.
