# IncidentLens Database Design

## Day 1 decisions

- PostgreSQL is the system of record; Neon is the current development provider.
- Keep connection settings outside source control and inject them through environment variables.
- Store normalized log metadata in `JSONB`; keep commonly queried dimensions in typed columns.
- Scope every project-owned table and index by `project_id` where applicable.
- Persist only a hash of each project ingestion key.
- These are planned tables. The Day 1 skeleton does not create domain tables or implement ingestion.

## Entity relationship overview

```mermaid
erDiagram
  USERS ||--o{ PROJECTS : owns
  PROJECTS ||--o{ LOGS : receives
  PROJECTS ||--o{ INCIDENTS : tracks
  LOGS ||--o{ INCIDENT_LOGS : linked
  INCIDENTS ||--o{ INCIDENT_LOGS : groups
  INCIDENTS ||--o{ INVESTIGATIONS : investigated
  INVESTIGATIONS ||--o{ INVESTIGATION_EVIDENCE : cites
  LOGS ||--o{ INVESTIGATION_EVIDENCE : supports
```

## Planned tables

### `users`

`id UUID PK`, `email VARCHAR UNIQUE NOT NULL`, `password_hash VARCHAR NOT NULL`, `created_at TIMESTAMPTZ NOT NULL`.

### `projects`

`id UUID PK`, `owner_id UUID FK users NOT NULL`, `name VARCHAR NOT NULL`, `api_key_hash VARCHAR NOT NULL`, `created_at TIMESTAMPTZ NOT NULL`.

Plaintext ingestion keys are shown once at creation and never stored. Key rotation/revocation is a follow-up requirement.

### `logs`

`id BIGINT PK`, `project_id UUID FK projects NOT NULL`, `service_name VARCHAR`, `environment VARCHAR`, `timestamp TIMESTAMPTZ NOT NULL`, `level VARCHAR NOT NULL`, `message TEXT NOT NULL`, `fingerprint VARCHAR`, `trace_id VARCHAR`, `metadata JSONB`, `created_at TIMESTAMPTZ NOT NULL`.

### `incidents`

`id UUID PK`, `project_id UUID FK projects NOT NULL`, `fingerprint VARCHAR NOT NULL`, `title VARCHAR NOT NULL`, `severity VARCHAR NOT NULL`, `status VARCHAR NOT NULL`, `first_seen_at TIMESTAMPTZ NOT NULL`, `last_seen_at TIMESTAMPTZ NOT NULL`, `occurrence_count BIGINT NOT NULL`.

### `incident_logs`

Join table for the many-to-many relationship between grouped incidents and log records: `incident_id UUID FK incidents`, `log_id BIGINT FK logs`, composite primary key `(incident_id, log_id)`.

### `investigations`

`id UUID PK`, `incident_id UUID FK incidents NOT NULL`, `status VARCHAR NOT NULL`, `summary TEXT`, `root_cause TEXT`, `confidence DECIMAL`, `report JSONB`, `created_at TIMESTAMPTZ NOT NULL`.

### `investigation_evidence`

`id UUID PK`, `investigation_id UUID FK investigations NOT NULL`, `log_id BIGINT FK logs NOT NULL`, `evidence_type VARCHAR`, `explanation TEXT NOT NULL`.

## Initial indexes

```sql
CREATE INDEX idx_logs_project_timestamp ON logs (project_id, timestamp DESC);
CREATE INDEX idx_logs_project_level_timestamp ON logs (project_id, level, timestamp DESC);
CREATE INDEX idx_logs_project_fingerprint ON logs (project_id, fingerprint);
CREATE INDEX idx_logs_project_trace ON logs (project_id, trace_id);
CREATE INDEX idx_incidents_project_status ON incidents (project_id, status);
CREATE INDEX idx_incidents_project_fingerprint ON incidents (project_id, fingerprint);
CREATE INDEX idx_investigations_incident_created ON investigations (incident_id, created_at DESC);
```

Add indexes with the migrations for their tables in the ingestion/incident milestones, then revisit them against actual query plans.
