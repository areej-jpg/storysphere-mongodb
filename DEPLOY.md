# StorySphere — Production Deployment

This guide covers running React, Spring Boot, and MongoDB together.

## Architecture

```
Browser -> nginx -> /api/* -> Spring Boot -> MongoDB
```

## Docker Compose

1. Copy the environment file:

```bash
cp .env.example .env
```

2. Set `STORYSPHERE_JWT_SECRET` and `STORYSPHERE_CORS_ORIGINS` in `.env`.

3. Start the stack:

```bash
docker compose up --build -d
```

- Frontend: http://localhost
- Backend: http://localhost:8080/api/health
- MongoDB: localhost:${MONGODB_PORT:-27017}

MongoDB data persists in the `mongodb_data` volume. Reset it with:

```bash
docker compose down -v
```

## Manual deployment

Start MongoDB and set the backend URI:

```bash
export SPRING_PROFILES_ACTIVE=prod
# MongoDB must be a replica set (see docs/setup.md)
export SPRING_DATA_MONGODB_URI='mongodb://localhost:27017/storysphere'
export STORYSPHERE_JWT_SECRET='...'
export STORYSPHERE_CORS_ORIGINS='https://your-frontend.example'
cd backend
mvn -DskipTests package
java -jar target/storysphere-backend-*.jar
```

## Backend environment

| Variable | Required in production | Description |
|----------|------------------------|-------------|
| `SPRING_PROFILES_ACTIVE` | yes | Use `prod` |
| `SPRING_DATA_MONGODB_URI` | yes | MongoDB connection URI |
| `STORYSPHERE_JWT_SECRET` | yes | Unique secret with at least 32 characters |
| `STORYSPHERE_CORS_ORIGINS` | yes | Comma-separated allowed origins |
| `STORYSPHERE_JWT_EXPIRATION_MS` | no | Default `86400000` |
| `SERVER_PORT` | no | Default `8080` |
| `STORYSPHERE_SEED_DEMO_DATA` | recommended | Set `false`: demo accounts have a public password |
