# Local development

## Prerequisites

- Java 21
- Maven 3.6.3 or later
- Node.js 20.19+ (or 22.12+)
- Docker Compose

## Start the database

From the repository root:

```sh
docker compose up -d postgres
```

The Compose file uses local development credentials. Do not reuse them outside a local environment.

## Start the API

```sh
cd Backend
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. The demo routes are `/health`, `/slow`, and `/fail`.
Project and monitoring routes are under `/api`.

## Start the dashboard

In another terminal:

```sh
cd Frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` calls to the backend. Database connection values can be overridden with `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`.
