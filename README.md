<div align="center">

# 📝 CollabNotes

### A production-oriented collaborative note-taking and knowledge-management application

*Built phase by phase: secure auth, workspaces with roles, nested pages, rich-text editing, and CRDT-based real-time collaboration.*

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.16-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL-3FCF8E?style=for-the-badge&logo=supabase&logoColor=white)

![Phase](https://img.shields.io/badge/Current_Phase-3_Workspace_Management-yellow?style=flat-square)
![Status](https://img.shields.io/badge/Status-In_Development-blue?style=flat-square)

[✨ Overview](#-overview) • [🏗 Architecture](#-architecture) • [🚀 Quick Start](#-quick-start) • [🔐 Auth API](#-authentication-api) • [🗺 Roadmap](#-roadmap)

</div>

---

## ✨ Overview

CollabNotes is a full-stack collaborative notes platform with a **React** frontend, a **Java / Spring Boot** backend, and **Supabase PostgreSQL** as the database. It is being developed in clearly scoped phases, and each phase is verified before the next begins.

| ✅ Available now (Phases 1-3) | 🔜 Coming in later phases |
|---|---|
| 🧱 Project foundation and health APIs | 📄 Nested pages |
| 🔌 Frontend-backend communication (CORS, Axios) | ✍️ Rich-text editor |
| 🗄️ Environment-based database configuration | ⚡ CRDT real-time collaboration (Yjs) |
| 🔐 Registration, login, JWT access tokens | 👀 Presence and live cursors |
| 🍪 HTTP-only refresh cookies with rotation | 🔗 Sharing links and document permissions |
| 🛡️ Protected frontend routes and dashboard | 🚢 Deployment and final documentation |
| 🏢 Workspace management and membership roles | |

---

## 🧰 Tech Stack

| Layer | Technologies |
|---|---|
| 🎨 **Frontend** | React, Vite, JavaScript, Tailwind CSS, React Router, Axios |
| ⚙️ **Backend** | Java 25, Spring Boot 3.5.16, Maven, Spring Web, Spring Data JPA, Spring Security, OAuth2 Resource Server / Jose, Flyway, Bean Validation |
| 🗄️ **Database** | Supabase-managed PostgreSQL, accessed only through the Spring Boot backend |
| 🔮 **Planned** | WebSockets, Yjs, Tiptap |

> [!NOTE]
> Spring Boot 3.5.16 is used because its official system requirements support Java through version 25.

---

## 🏗 Architecture

```mermaid
flowchart TD
    A["⚛️ React + Vite"] -->|HTTP / JSON| B["🍃 Spring Boot REST API"]
    B -->|Spring Data JPA / JDBC| C[("🐘 Supabase PostgreSQL")]
```

> [!IMPORTANT]
> The frontend never connects directly to Supabase and never receives database credentials. Spring Boot remains the single central backend for current REST features and future WebSocket functionality.

<details>
<summary><b>📁 Repository structure</b></summary>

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
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/        # Flyway application migrations
├── database/migrations/         # Reserved for shared database assets
├── docs/
├── .gitignore
└── README.md
```

</details>

---

## 🚀 Quick Start

### 📋 Prerequisites

- ☕ Java 25 JDK
- 📦 Maven 3.6.3 or later
- 🟢 Node.js 20 or later, with npm
- 🐘 A Supabase project (or a local PostgreSQL instance)
- 🔧 Git

### 1️⃣ Configure the environment

The backend reads configuration from the process environment. For local convenience, copy the template; Spring Boot imports it when run from the `backend` directory.

```powershell
Copy-Item backend/.env.example backend/.env
```

**`backend/.env`**
```env
# Database
DB_HOST=your-project.pooler.supabase.com
DB_PORT=5432
DB_NAME=postgres
DB_USERNAME=postgres.your-project-ref
DB_PASSWORD=replace-with-your-password
DB_SSL_MODE=require

# Authentication (Phase 2+)
JWT_SECRET=replace-with-a-long-random-secret-at-least-32-bytes
JWT_ISSUER=collabnotes
JWT_ACCESS_TOKEN_EXPIRATION=900
JWT_REFRESH_TOKEN_EXPIRATION=604800
COOKIE_SECURE=false
```

Optional backend variables: `SERVER_PORT` and `FRONTEND_ORIGIN`.

**`frontend/.env`**
```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

> [!CAUTION]
> Never commit `.env` files or real credentials. Keep the `.env.example` templates committed. `backend/.env` is ignored by Git.

> [!TIP]
> `JWT_SECRET` must be at least 32 bytes. `COOKIE_SECURE=false` is for local HTTP development only. Enable it when serving over HTTPS.

### 2️⃣ Start the backend

```powershell
cd backend
mvn spring-boot:run
```

The API starts on **http://localhost:8080**. Flyway applies database migrations automatically on startup.

### 3️⃣ Start the frontend

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

### 4️⃣ Open the app

Visit **http://localhost:5173** 🎉, register an account, log in, and open the dashboard.

---

## 🩺 API Health Checks

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/health` | Application status, available even without database credentials |
| `GET` | `/api/v1/health/database` | `200` if PostgreSQL is reachable, otherwise `503` |

```json
{
  "status": "UP",
  "application": "CollabNotes",
  "message": "Backend is running successfully"
}
```

---

## 🔐 Authentication API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Creates a user and returns a safe profile |
| `POST` | `/api/v1/auth/login` | Returns a short-lived access token and sets an HTTP-only refresh cookie |
| `POST` | `/api/v1/auth/refresh` | Rotates the refresh cookie and returns a new access token |
| `POST` | `/api/v1/auth/logout` | Revokes the refresh token and clears the cookie |
| `GET` | `/api/v1/users/me` | Returns the authenticated profile (requires `Authorization: Bearer <access-token>`) |

### 🛡️ Security model

- 🔑 Passwords are hashed with **BCrypt**.
- ⏱️ Access tokens are short-lived JWTs, kept **in React memory only**.
- 🍪 Refresh tokens live in an **HTTP-only cookie**, so browser JavaScript cannot read them.
- 🔄 Refresh tokens are **rotated** on every refresh and **revoked** on logout.
- 🚧 Protected frontend routes redirect unauthenticated users to the login page.

See [docs/phase-2-authentication.md](docs/phase-2-authentication.md) for the full security model and testing details.

---

## 🧪 Verification

```powershell
cd backend
mvn clean verify

cd ..\frontend
npm install
npm run build
```

**Phase 3 local verification checklist:**

- [x] Maven backend build and tests pass on Java 25
- [x] Frontend production build passes
- [x] CORS is configured for Vite
- [x] Supabase PostgreSQL health check returns `UP`
- [x] Flyway authentication migration applied successfully
- [x] JWT and refresh-token service tests pass
- [x] Workspace migration applied and Hibernate entity validation passes
- [x] Workspace authorization and membership service tests pass
- [x] Frontend workspace build passes

---

## 🗺 Roadmap

| Phase | Milestone | Status |
|:---:|---|:---:|
| 1 | Foundation and project setup | ✅ Complete |
| 2 | Authentication and user management | ✅ Complete |
| 3 | Workspace management and membership roles | 🟢 Current |
| 4 | Nested pages and rich-text editor | ⚪ Planned |
| 5 | Real-time collaborative editing with Yjs | ⚪ Planned |
| 6 | Presence and collaboration experience | ⚪ Planned |
| 7 | Sharing, permissions and security | ⚪ Planned |
| 8 | Testing, deployment and final documentation | ⚪ Planned |

### 🚧 Scope boundaries

<details>
<summary><b>Phase 2 does not implement</b></summary>

Workspaces, workspace roles, pages, Tiptap, WebSockets, Yjs, presence, sharing links, or document permissions.

</details>

<details>
<summary><b>Phase 3 does not implement</b></summary>

Nested pages, rich-text editing, Tiptap, WebSockets, Yjs, live cursors, presence, public sharing links, email invitation delivery, or ownership transfer.

</details>

---

## 👤 Author

**Bhaargav K C**
B.Tech CSBS, RMK Engineering College, Chennai

[![GitHub](https://img.shields.io/badge/GitHub-BHAARGAV07-181717?style=flat-square&logo=github)](https://github.com/BHAARGAV07)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=flat-square&logo=linkedin)](https://linkedin.com/in/bhaargav-kc-82456b28b)

<div align="center">

⭐ **If you find this project interesting, consider giving it a star!** ⭐

</div>
