# IncidentLens Product Requirements

## Product summary

IncidentLens helps small engineering teams understand application failures. It ingests application logs, normalizes them into a common format, detects repeated error patterns, and gives a read-only AI investigator tools to gather evidence and produce a report with probable causes and recommended actions.

## Target users

- Backend developers and indie developers
- Small startups without a dedicated SRE team
- Teams running Spring Boot, Node.js, or Python services

## Core workflow

1. A user creates a project.
2. The user uploads `.log` or JSON log files, or sends a batch to the HTTP ingestion API.
3. The platform validates, normalizes, and stores accepted records.
4. Deterministic rules group repeated errors and create or update incidents.
5. A user starts an investigation for an incident.
6. The agent searches related logs and error statistics, then returns hypotheses, evidence references, confidence, limitations, and suggested actions.

## MVP functional scope

### Projects

- Register and authenticate users.
- Create, list, and view projects.
- Issue a project-scoped ingestion key; persist only its hash.

### Log ingestion and exploration

- Accept structured JSON batches over HTTP and `.log` / `.json` / `.jsonl` uploads.
- Validate records and partially accept valid records in a batch.
- Normalize timestamps, severity, message, service, environment, trace ID, and metadata.
- Search project logs by time, severity, service, trace ID, and error fingerprint.

### Incidents

- Group repeated errors using a deterministic fingerprint.
- Create an incident when a configured threshold is reached (initial rule: five matching errors within two minutes).
- Update occurrence count and last-seen time for matching incidents.
- Track incident status and resolve after the matching error has stopped for a configured interval.

### AI investigation

- Allow a user to trigger an investigation for an incident.
- Give a single orchestrator read-only tools for log search, error statistics, related logs, and incident context.
- Produce a structured report with a summary, probable cause, confidence, supporting evidence, alternatives, recommendations, and limitations.
- Bound tool calls, time, and context. Do not execute commands or remediation.

### Dashboard

- Project overview and project settings
- Log explorer
- Incident list and incident details
- Investigation report and evidence references
- Upload logs and manage the ingestion key

## Non-functional requirements

- Log ingestion must remain available when the AI service or model provider is unavailable.
- Every project-owned record and query must be scoped to its project.
- Ingestion keys are stored as hashes and must be revocable.
- Apply limits to upload size and batch size; validate timestamps and severity.
- Treat log contents as untrusted data and protect the agent from prompt injection.
- Investigation tools are read-only and return source evidence for important conclusions.
- Keep ingestion and agent boundaries independently deployable without splitting the core API into microservices.

## Explicitly deferred

Kafka, Redis, Elasticsearch/OpenSearch, vector search, multi-agent collaboration, Kubernetes, automatic remediation, source-code investigation, billing, and enterprise RBAC are not MVP requirements.

## Day 1 acceptance criteria

- Product requirements, architecture, and database design are documented.
- Spring Boot API, React dashboard, and Python agent service foundations exist.
- Docker Compose can run the app services using environment-provided Neon PostgreSQL credentials.
- No ingestion, incident-detection, or AI feature is implemented ahead of its milestone.
