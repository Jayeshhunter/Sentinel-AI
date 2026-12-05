# Local development

## Prerequisites

- Docker Desktop with Docker Compose
- A Neon PostgreSQL database

The containers include Java 21, Node.js, and Python. For running services directly on the host, install Java 21, Maven 3.9+, Node.js 22+, and Python 3.13+.

## Configure Neon

Copy `.env.example` to `.env`, then fill in the JDBC URL, username, and password from the Neon connection details. The JDBC URL should include `?sslmode=require`. `.env` is ignored by Git.

## Start the app foundation

From the repository root:

```sh
docker compose up --build
```

- Dashboard: `http://localhost:5173`
- Spring Boot API health: `http://localhost:8080/health`
- Python agent health: internal to Compose at `http://agent:8000/health`

The API and dashboard are starter foundations. Log ingestion, incidents, and agent investigation will be added in later milestones. Neon is the development database; connection settings are externalized so the hosted database can move to AWS at deployment.
