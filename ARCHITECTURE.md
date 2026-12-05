# IncidentLens Architecture

## System shape

Use a modular monolith for the user-facing API and core business workflows, plus a separate Python service for agent investigations. This keeps the core system straightforward to develop and deploy while isolating model and agent dependencies.

```mermaid
flowchart LR
  UI[React + TypeScript dashboard] --> API[Spring Boot API]
  API --> DB[(Neon PostgreSQL)]
  API --> ING[Ingestion and normalization modules]
  ING --> DB
  API --> DET[Deterministic incident detection]
  DET --> DB
  API -->|internal investigation request| AGENT[Python agent service]
  AGENT -->|read-only tools| API
  AGENT --> LLM[LLM provider]
  AGENT -->|structured report| API
```

The diagram shows the planned MVP flow. Day 1 only establishes the service skeleton and database configuration; ingestion, detection, and investigation are future milestones.

## Responsibilities

### Spring Boot API

- User, project, and ingestion-key management
- HTTP and file ingestion endpoints
- Validation, normalization, persistence, and log search
- Deterministic error grouping and incident lifecycle
- Investigation records and internal dispatch to the agent
- Project-scoped authorization and data isolation

### Python agent service

- Investigation orchestration with LangGraph in a later milestone
- Read-only tools for finding logs, related errors, and incident context
- Structured report generation with evidence and limitations
- Bounded execution, timeouts, and model cost limits

The agent service must not become the ingestion path. Log storage and incident detection must continue if the agent or LLM is down.

### React dashboard

- Project dashboard, log explorer, incident views, and investigation reports
- Log upload and project ingestion-key configuration
- Evidence links back to stored log records

### PostgreSQL (Neon during development)

One relational database stores project data, normalized logs, incidents, investigations, and evidence. The app receives connection values from environment variables; the target hosting provider can change to AWS without changing domain code.

## Request and data flow

1. An authenticated user uploads logs or an application posts a batch with a project key.
2. The API validates records, normalizes accepted records, and persists them.
3. Deterministic rules group errors and create or update incidents.
4. The user requests an investigation; the API records it and calls the internal agent service.
5. The agent gathers evidence using read-only tools, forms hypotheses, and returns a structured report.
6. The API persists the report and the dashboard renders its evidence references.

## Decisions

- **Modular monolith first:** clear Java module boundaries without operational cost from many services.
- **Separate Python agent:** use Python/LangGraph where agent workflow tooling belongs, while keeping ingestion in Spring Boot.
- **PostgreSQL first:** relational project and incident data plus JSONB metadata are sufficient for MVP search; no separate search/vector system yet.
- **Database-backed work later:** start asynchronous investigations with persisted jobs if required; defer Kafka and Redis until measured needs justify them.
- **Neon for development:** connection configuration is externalized, allowing migration to AWS-managed PostgreSQL during deployment.
- **Deterministic detection:** rules create incidents; the LLM is reserved for investigation rather than invoked for every log.
- **Evidence-first, read-only agent:** reports cite stored records, and tools cannot mutate infrastructure.
