<div align="center">

# 📝 CollabNotes

### A Lightweight, Self-Hosted, Real-Time Collaborative Note-Taking Workspace

*Notion-style nested pages, block-based editing, and live multi-user collaboration — without the bloat, the lock-in, or the AI.*

![React](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Node.js](https://img.shields.io/badge/Node.js-Express-339933?style=for-the-badge&logo=node.js&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-DB-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Yjs](https://img.shields.io/badge/Yjs-CRDT-FF6B6B?style=for-the-badge)
![Tailwind](https://img.shields.io/badge/TailwindCSS-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

</div>

---

## 📖 Table of Contents

- [✨ Overview](#-overview)
- [🎯 Problem & Motivation](#-problem--motivation)
- [🚀 Key Features](#-key-features)
- [🏗️ Tech Stack](#️-tech-stack)
- [🧩 Architecture](#-architecture)
- [🗂️ Database Schema](#️-database-schema)
- [📅 Development Phases](#-development-phases)
- [💻 Run Locally](#-run-locally)
- [🔐 Environment Variables](#-environment-variables)
- [🧪 Testing](#-testing)
- [🗺️ Roadmap](#️-roadmap)
- [🤝 Contributing](#-contributing)
- [📄 License](#-license)
- [👤 Author](#-author)

---

## ✨ Overview

**CollabNotes** is a full-stack, real-time collaborative note-taking and knowledge-management web application inspired by Notion. Users can create nested pages, write in a rich block-based editor, organize content into workspaces, and collaborate with teammates **live** — powered by CRDT-based conflict-free sync, the same class of technology behind Notion, Google Docs, and Figma.

> 🚫 No AI. No vendor lock-in. No bloat. Just a clean, production-grade collaboration engine.

---

## 🎯 Problem & Motivation

| 🏢 Existing Tool | ⚠️ Limitation |
|---|---|
| **Notion** | Closed-source, cloud-only, free tier caps blocks & collaborators |
| **Confluence** | Enterprise pricing, heavy setup — overkill for small teams |
| **Google Docs** | Great real-time editing, but no structured nested-page hierarchy |
| **Obsidian / Logseq** | Local-first notes, weak or plugin-dependent live collaboration |

**CollabNotes** fills the gap: an **open, self-hostable** workspace with genuine real-time editing and a structured page hierarchy — small teams, student clubs, and hobby projects shouldn't need an enterprise budget to collaborate on notes.

---

## 🚀 Key Features

- 🔐 **JWT Auth** with access + refresh tokens
- 🏢 **Workspaces** with role-based access — `Owner` / `Editor` / `Viewer`
- 🌳 **Nested Pages** — infinite sub-pages, just like a real knowledge base
- 🧱 **Block-Based Editor** — headings, lists, checkboxes, code blocks (via Tiptap/ProseMirror)
- ⚡ **Real-Time Collaboration** — conflict-free concurrent editing via **Yjs (CRDT)** over WebSockets
- 👀 **Live Presence** — see collaborators' cursors and names as they type
- 🔗 **Shareable Read-Only Links** — publish a page publicly without granting login access
- 🧭 **Role-Gated UI** — viewers literally cannot see edit controls

---

## 🏗️ Tech Stack

| Layer | Technology |
|---|---|
| 🎨 **Frontend** | React, Tailwind CSS, Tiptap (ProseMirror) |
| 🔄 **Real-Time Sync** | Yjs + y-websocket (CRDT) |
| 🖥️ **Backend** | Node.js, Express |
| 🗄️ **Database** | PostgreSQL |
| 🔑 **Auth** | JWT (access + refresh tokens), bcrypt |
| ☁️ **Deployment** | Vercel (frontend) · Render/Railway (backend + WebSocket) |
| ✅ **CI/CD** | GitHub Actions |

---

## 🧩 Architecture

```
┌─────────────────┐        REST (Auth, Pages, Workspaces)       ┌──────────────────┐
│                  │ ───────────────────────────────────────────▶│                  │
│  React Frontend  │                                              │  Express Backend │
│  (Tiptap Editor) │◀─────────────────────────────────────────── │   (Node.js)      │
│                  │        WebSocket (Yjs Sync + Presence)       │                  │
└─────────────────┘ ◀──────────────────────────────────────────▶ └────────┬─────────┘
                                                                            │
                                                                            ▼
                                                                  ┌──────────────────┐
                                                                  │   PostgreSQL      │
                                                                  │  (Users, Pages,   │
                                                                  │  Workspaces, Yjs  │
                                                                  │  doc snapshots)   │
                                                                  └──────────────────┘
```

---

## 🗂️ Database Schema

```
users               workspaces            workspace_members
─────               ──────────            ─────────────────
id                  id                     workspace_id (FK)
name                name                   user_id (FK)
email                                      role (owner/editor/viewer)
password_hash

pages                          page_content
─────                          ────────────
id                              page_id (FK)
workspace_id (FK)               yjs_doc_state (bytea)
parent_page_id (FK, self-ref)   updated_at
title
icon
```

---

## 📅 Development Phases

<details open>
<summary><b>🟢 Phase 0 — Setup & Architecture</b> (Days 1-2)</summary>

- Initialize `client` (React + Vite + Tailwind) and `server` (Node/Express) repos
- Set up PostgreSQL (Docker locally / Supabase or Neon for hosted)
- Draft schema: `users`, `workspaces`, `workspace_members`, `pages`, `page_content`
- Basic CI: lint + build check on push
- ✅ **Deliverable:** Empty frontend + backend deployed and talking to a live DB

</details>

<details open>
<summary><b>🔵 Phase 1 — Auth & Workspace Foundation</b> (Week 1)</summary>

- User signup/login, bcrypt password hashing
- JWT access + refresh token flow
- `workspaces` + `workspace_members` tables, invite-by-email flow
- Role field (`owner` / `editor` / `viewer`) + middleware enforcing it
- Frontend: signup/login pages, protected routes, workspace switcher, role-gated UI
- ✅ **Deliverable:** Register → create workspace → invite teammate with a role → role-aware UI

</details>

<details>
<summary><b>🟣 Phase 2 — Nested Pages & Static Editor</b> (Week 2)</summary>

- `pages` table with self-referencing `parent_page_id` for nesting
- Sidebar page tree: create / rename / delete / move pages
- Tiptap editor in non-collaborative mode with autosave to `page_content`
- Core blocks: heading, paragraph, bullet list, checkbox, code block
- ✅ **Deliverable:** Full nested-page structure with persisted rich text — a working fallback demo

</details>

<details>
<summary><b>🟠 Phase 3 — Real-Time Collaboration</b> (Week 3-4)</summary>

- Isolated spike: Yjs + y-websocket + Tiptap collaboration extension across two tabs
- Integrate into main app, replacing autosave-only editor
- WebSocket server, Yjs doc persistence (`page_content.yjs_doc_state`) with periodic snapshotting
- Live presence: collaborator cursors + names via Yjs awareness API
- ✅ **Deliverable:** Two users editing the same page live, with no data loss on refresh

</details>

<details>
<summary><b>🔴 Phase 4 — Sharing, Permissions & Polish</b> (Week 4-5)</summary>

- Public read-only shareable page links
- Role enforcement on WebSocket connections (not just REST)
- Optional: slash-command menu, drag-to-reorder pages, page icons
- Backend unit tests (auth, permissions) + GitHub Actions workflow

</details>

<details>
<summary><b>⚪ Phase 5 — Deployment & Demo Prep</b> (Week 5-6)</summary>

- Deploy backend (WebSocket-compatible host) + frontend (Vercel)
- Verify production WebSocket stability
- Finalize README, architecture diagram, screenshots/GIF
- Record a short demo video as a live-deploy backup

</details>

---

## 💻 Run Locally

### 📋 Prerequisites

- [Node.js](https://nodejs.org/) `v18+`
- [PostgreSQL](https://www.postgresql.org/) `v14+` (or Docker)
- [Git](https://git-scm.com/)

### 1️⃣ Clone the repository

```bash
git clone https://github.com/BHAARGAV07/collabnotes.git
cd collabnotes
```

### 2️⃣ Set up the database

**Option A — Docker (recommended):**
```bash
docker run --name collabnotes-db -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=collabnotes -p 5432:5432 -d postgres:15
```

**Option B — Local PostgreSQL:**
```bash
createdb collabnotes
```

### 3️⃣ Configure environment variables

```bash
cd server
cp .env.example .env
# then fill in your values — see the Environment Variables section below
```

### 4️⃣ Install dependencies & run the backend

```bash
cd server
npm install
npm run migrate      # runs DB migrations
npm run dev           # starts Express + WebSocket server on http://localhost:5000
```

### 5️⃣ Install dependencies & run the frontend

```bash
cd ../client
npm install
cp .env.example .env  # set VITE_API_URL and VITE_WS_URL to point to localhost
npm run dev            # starts React app on http://localhost:5173
```

### 6️⃣ Open the app

Visit **[http://localhost:5173](http://localhost:5173)** 🎉 — sign up, create a workspace, and start writing.

> 💡 **Tip:** Open the same page in two browser windows (or two browsers) to test real-time collaboration locally.

---

## 🔐 Environment Variables

**`server/.env`**
```env
PORT=5000
DATABASE_URL=postgresql://postgres:postgres@localhost:5432/collabnotes
JWT_ACCESS_SECRET=your_access_secret_here
JWT_REFRESH_SECRET=your_refresh_secret_here
WS_PORT=1234
```

**`client/.env`**
```env
VITE_API_URL=http://localhost:5000
VITE_WS_URL=ws://localhost:1234
```

---

## 🧪 Testing

```bash
cd server
npm run test          # runs backend unit tests (auth, permissions)
```

CI runs these automatically on every push via **GitHub Actions** (`.github/workflows/ci.yml`).

---

## 🗺️ Roadmap

- [ ] 🗄️ Database/table-style pages (like Notion databases)
- [ ] 🕘 Page version history
- [ ] 💬 Inline comments
- [ ] 📶 Offline-first sync
- [ ] 📱 Mobile-responsive editor improvements

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

1. Fork the repo
2. Create your branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for details.

---

## 👤 Author

**Bhaargav K C**
B.Tech CSBS, RMK Engineering College, Chennai

[![GitHub](https://img.shields.io/badge/GitHub-BHAARGAV07-181717?style=flat-square&logo=github)](https://github.com/BHAARGAV07)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=flat-square&logo=linkedin)](https://linkedin.com/in/bhaargav-kc-82456b28b)

<div align="center">

⭐ **If you find this project interesting, consider giving it a star!** ⭐

</div>
