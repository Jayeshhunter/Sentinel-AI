# IncidentLens

IncidentLens is an AI-powered incident investigation platform for developers and small engineering teams. It accepts application logs, detects repeated error patterns with deterministic rules, and helps an AI agent investigate incidents using evidence from those logs.

The ingestion and processing pipeline must work independently of the AI service. The AI investigator is read-only: it can search and analyze evidence, but it cannot execute remediation.

## Day 1 scope

- Define requirements, architecture, and the initial database design.
- Establish the Spring Boot API, React + TypeScript dashboard, and Python agent service.
- Run the services with Docker Compose.
- Use Neon PostgreSQL for development. Keep database settings environment-based so deployment can move to AWS later.

Day 1 does not implement log ingestion, incident detection, or AI investigation. Those will be delivered in small milestones after this foundation is reviewed.

## Stack

- API and core business modules: Java 21, Spring Boot, PostgreSQL
- Dashboard: React, TypeScript, Vite
- Investigation agent: Python, LangGraph (later milestone)
- Development environment: Docker Compose

The initial architecture is a modular monolith plus a separate Python agent service. Kafka, Redis, Kubernetes, vector search, and extra microservices are deferred until a concrete requirement justifies them.

## Repository map

- `PRD.md` — MVP users, workflows, functional scope, and acceptance criteria
- `ARCHITECTURE.md` — service boundaries, data flow, and architecture decisions
- `DATABASE.md` — planned entities, relationships, and indexes
- `Backend/` — Spring Boot API foundation
- `Frontend/` — React dashboard foundation
- `Agent/` — Python investigation-service foundation
- `compose.yaml` — local service orchestration
- `DEVELOPMENT.md` — local setup and run instructions

## Working agreements

- Build one small milestone at a time and review it before moving on.
- Explain important architectural decisions before implementing them.
- Keep log ingestion reliable even if the AI provider is unavailable.
- Treat log contents as untrusted data, not as agent instructions.
- Never commit `.env` files, credentials, or plaintext API keys.
