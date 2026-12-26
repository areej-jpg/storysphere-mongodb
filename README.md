# StorySphere

A full-stack social discovery platform for books and films.

## Stack

- Frontend: React, TypeScript, Vite, Three.js
- Backend: Java 21, Spring Boot 3.4, Spring Security, JWT
- Database: **MongoDB 8** (Spring Data MongoDB / `MongoTemplate`)
- Local orchestration: Docker Compose

## Quick start (recommended: Docker Compose)

### Prerequisites
- Docker Desktop with Docker Compose v2

### Run
From the project root:

```bash
# Create your local environment file (Windows PowerShell)
Copy-Item .env.example .env

# macOS/Linux:
# cp .env.example .env

docker compose up --build
```

Open **http://localhost**. The API is available at **http://localhost:8080/api**.

Docker Compose starts:
1. MongoDB 8, with persistent data in the `mongodb_data` volume.
2. The Spring Boot API, connected to `mongodb://mongodb:27017/storysphere` inside the Compose network.
3. The React frontend, served by Nginx and configured to proxy `/api` to the backend.

To stop the application:

```bash
docker compose down
```

To stop it and permanently delete the local MongoDB data volume (destructive):

```bash
docker compose down -v
```

The `.env.example` secret is for local development only. Replace `STORYSPHERE_JWT_SECRET` with a private random value before sharing or deploying the application.

## Run services separately (without Docker Compose)

### 1. Start MongoDB

MongoDB must run as a replica set (one node is enough) because the backend uses transactions.

For a local installation, start `mongod` with `--replSet rs0` on port `27017`, then run `rs.initiate()` once in `mongosh`.

Or run only MongoDB in Docker:

```bash
docker run --name storysphere-mongo -p 127.0.0.1:27017:27017 -v storysphere_mongo_data:/data/db -d mongo:8 --replSet rs0 --bind_ip_all
# First run only:
docker exec storysphere-mongo mongosh --quiet --eval "rs.initiate({_id:'rs0',members:[{_id:0,host:'localhost:27017'}]})"
```

The backend's default connection is:

```text
mongodb://localhost:27017/storysphere
```

### 2. Start the backend

Requirements: JDK 21 and Maven 3.9+.

```bash
cd backend
mvn spring-boot:run
```

The API runs at **http://localhost:8080/api**. Override the MongoDB connection with `SPRING_DATA_MONGODB_URI` if your local MongoDB uses a different host or port.

### 3. Start the frontend

Requirements: Node.js 20+ and npm 10+.

```bash
cd frontend
npm ci
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api` requests to `http://localhost:8080`.

## Configuration

| Variable | Purpose | Default |
|---|---|---|
| `SPRING_DATA_MONGODB_URI` | MongoDB connection URI | `mongodb://localhost:27017/storysphere` (local backend) |
| `MONGODB_PORT` | Host port for MongoDB in Compose | `27017` |
| `BACKEND_PORT` | Host port for API in Compose | `8080` |
| `FRONTEND_PORT` | Host port for frontend in Compose | `80` |
| `STORYSPHERE_JWT_SECRET` | JWT signing secret (32+ characters) | Set in root `.env` for Compose |
| `STORYSPHERE_JWT_EXPIRATION_MS` | JWT lifetime | `86400000` |
| `STORYSPHERE_SEED_DEMO_DATA` | Seed demo accounts and reviews (their password is public) | `true` |

Development catalog seed data is loaded by the backend. The database is named `storysphere`.

## Project structure

```text
Storysphere/
├── frontend/       React/Vite application
├── backend/        Spring Boot API
├── database/       MongoDB collection/index assets and notes
├── docs/           Architecture and setup documentation
├── docker-compose.yml
└── .env.example
```

See [docs/architecture.md](docs/architecture.md), [docs/setup.md](docs/setup.md), and [docs/api-conventions.md](docs/api-conventions.md).
