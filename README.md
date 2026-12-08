<div align="center">

# 📝 CollabNotes

**A production-oriented collaborative note-taking and knowledge-management application**

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.16-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL-3FCF8E?style=for-the-badge&logo=supabase&logoColor=white)

![Phase](https://img.shields.io/badge/Phase_1-Foundation_verified-success?style=flat-square)

[Architecture](#-architecture) • [Quick Start](#-quick-start) • [API](#-api-health-checks) • [Roadmap](#-roadmap)

</div>

---

## ✨ Overview

CollabNotes is being built phase by phase with a **React** frontend, a **Java / Spring Boot** backend and **Supabase PostgreSQL**.

| ✅ Available now (Phase 1) | 🔜 Coming in later phases |
|---|---|
| Project foundation | Authentication |
| Backend health API | Workspaces |
| Frontend–backend communication | Nested pages and rich-text editing |
| Environment-based database configuration | CRDT-based real-time collaboration |

## 🧰 Tech Stack

| Layer | Technologies |
|---|---|
| **Frontend** | React, Vite, JavaScript, Tailwind CSS, React Router, Axios |
| **Backend** | Java 25, Spring Boot 3.5.16, Maven, Spring Web, Spring Data JPA, Validation |
| **Database** | Supabase-managed PostgreSQL, accessed through the Spring Boot backend |
| **Planned** | WebSockets and Yjs |

> [!NOTE]
> Spring Boot 3.5.16 is used because its official system requirements support Java through version 25.

## 🏗 Architecture

```mermaid
flowchart TD
    A["⚛️ React + Vite"] -->|HTTP / JSON| B["🍃 Spring Boot REST API"]
    B -->|Spring Data JPA / PostgreSQL JDBC| C[("🐘 Supabase PostgreSQL")]
```

> [!IMPORTANT]
> The frontend never connects directly to Supabase and never receives database credentials. Spring Boot remains the central backend for future REST and WebSocket functionality.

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
│   └── src/main/resources/application.yml
├── database/migrations/
├── docs/
├── .gitignore
└── README.md
```

</details>

## 🚀 Quick Start

### Prerequisites

- Java 25 JDK
- Maven 3.6.3 or later
- Node.js 20 or later, with npm
- A Supabase project for database verification, or a local PostgreSQL instance
- Git

### 1. Configure the environment

The backend reads configuration from the process environment. For local convenience, copy the template. Spring Boot imports it when run from the `backend` directory.

```powershell
Copy-Item backend/.env.example backend/.env
```

```env
# Required (backend)
DB_HOST=your-project.pooler.supabase.com
DB_PORT=5432
DB_NAME=postgres
DB_USERNAME=postgres.your-project-ref
DB_PASSWORD=replace-with-your-password
DB_SSL_MODE=require
```

Optional backend variables: `SERVER_PORT` and `FRONTEND_ORIGIN`.

The frontend uses:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

> [!CAUTION]
> Never commit `.env` files or real credentials. Keep `.env.example` files committed as templates. `backend/.env` is ignored by Git.

### 2. Start the backend

From the repository root:

```powershell
cd backend
mvn spring-boot:run
```

### 3. Start the frontend

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173** 🎉

## 🩺 API Health Checks

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/health` | Application status, available even without database credentials |
| `GET` | `/api/v1/health/database` | `200` if PostgreSQL is reachable, otherwise `503` |

`GET http://localhost:8080/api/v1/health`

```json
{
  "status": "UP",
  "application": "CollabNotes",
  "message": "Backend is running successfully"
}
```

## 🧪 Verification

```powershell
cd backend
mvn clean verify

cd ..\frontend
npm install
npm run build
```

**Phase 1 has been locally verified:**

- [x] Maven backend build and tests pass on Java 25
- [x] Frontend production build passes
- [x] CORS is configured for Vite
- [x] Supabase PostgreSQL health check returns `UP` with the configured environment values

## 🗺 Roadmap

| Phase | Milestone | Status |
|:---:|---|:---:|
| 1 | Foundation and project setup | 🟢 Current |
| 2 | Authentication and user management | ⚪ Planned |
| 3 | Workspace management | ⚪ Planned |
| 4 | Nested pages and rich-text editor | ⚪ Planned |
| 5 | Real-time collaborative editing with Yjs | ⚪ Planned |
| 6 | Presence and collaboration experience | ⚪ Planned |
| 7 | Sharing, permissions and security | ⚪ Planned |
| 8 | Testing, deployment and final documentation | ⚪ Planned |

> [!NOTE]
> **Phase 1 scope boundary:** Spring Security, JWT, users, workspaces, pages, Tiptap, WebSockets, Yjs, presence, sharing and permissions are intentionally not implemented yet.
