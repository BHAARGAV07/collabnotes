# CollabNotes Phase 3 — Workspace Management

Phase 3 introduces workspaces and membership while preserving the Phase 2 authentication architecture. React communicates with Spring Boot through Axios; it does not access Supabase directly.

## Scope

Implemented:

- Multiple workspaces per user.
- Workspace creation and listing.
- Workspace details and switching.
- Workspace name and description updates.
- Owner-only workspace deletion.
- Members with exactly `OWNER`, `EDITOR`, or `VIEWER` roles.
- Adding existing registered users by normalized email.
- Member role updates and removal.
- Editor/viewer self-removal.
- Backend authorization for every workspace operation.

Deferred:

- Email invitations and delivery.
- Ownership transfer.
- Nested pages, rich-text editing, WebSockets, Yjs, presence, and sharing.

No default workspace is created automatically.

## Database design

Flyway migration `V2__create_workspace_tables.sql` creates:

- `workspaces`, linked to its creator through `created_by`.
- `workspace_members`, with unique `(workspace_id, user_id)` membership records.

Both tables use UUID identifiers and UTC-compatible `TIMESTAMP WITH TIME ZONE` columns. Foreign keys and lookup indexes are included.

The database enforces valid roles with a check constraint and enforces the single-owner invariant with this partial unique index:

```sql
CREATE UNIQUE INDEX workspace_members_one_owner_idx
    ON workspace_members (workspace_id)
    WHERE role = 'OWNER';
```

The application creates the workspace and its owner membership inside one transaction. Therefore creation cannot commit a workspace without its owner membership, while PostgreSQL prevents more than one owner.

## API endpoints

### Workspaces

```text
POST   /api/v1/workspaces
GET    /api/v1/workspaces
GET    /api/v1/workspaces/{workspaceId}
PATCH  /api/v1/workspaces/{workspaceId}
DELETE /api/v1/workspaces/{workspaceId}
```

Only authenticated users can access these endpoints. Workspace details, updates, and deletion require membership or ownership as appropriate. Only `OWNER` can update or delete a workspace.

### Members

```text
GET    /api/v1/workspaces/{workspaceId}/members
POST   /api/v1/workspaces/{workspaceId}/members
PATCH  /api/v1/workspaces/{workspaceId}/members/{memberId}
DELETE /api/v1/workspaces/{workspaceId}/members/{memberId}
DELETE /api/v1/workspaces/{workspaceId}/members/me
```

All member-management operations that receive a `memberId` use a workspace-scoped repository lookup (`findByIdAndWorkspaceId`). A member ID from another workspace cannot be modified or removed through a different workspace URL.

Only owners can manage other members. `OWNER` cannot be assigned through member addition, and the owner cannot be demoted, removed, or leave. Editors and viewers can leave their workspace.

Example add-member request:

```json
{
  "email": "member@example.com",
  "role": "EDITOR"
}
```

## Frontend behavior

The authenticated dashboard lists the user’s workspaces and provides a workspace selector. Users can create a workspace without any automatic workspace being created for them. Selecting a workspace opens `/workspaces/{workspaceId}`.

Owners see workspace settings, update, delete, add-member, role-change, and remove controls. Editors and viewers see workspace information and the member list, and can leave the workspace. UI visibility is only a usability feature; backend authorization remains authoritative.

## Verification

Backend:

```powershell
cd backend
mvn clean verify
```

Frontend:

```powershell
cd frontend
npm run build
```

The live Supabase startup check validated Flyway version 2, Hibernate entity validation, health endpoints, and `401` protection for unauthenticated workspace access.
