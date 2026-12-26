# Local Setup

StorySphere uses **MongoDB 8**. The backend connects through Spring Data MongoDB and `MongoTemplate`; no MySQL or H2 database is required.

## Recommended: Docker Compose

Requirements: Docker Desktop with Docker Compose v2.

From the project root:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open `http://localhost`. Compose starts MongoDB, the Spring Boot API, and the React/Nginx frontend. The backend connects to `mongodb://mongodb:27017/storysphere` over the Compose network. MongoDB data persists in the `mongodb_data` named volume.

Stop services with `docker compose down`. To also erase the local database volume, use `docker compose down -v` (this deletes local MongoDB data).

## Run locally without Compose

### Requirements
- Node.js 20+ and npm 10+
- JDK 21
- Maven 3.9+
- MongoDB 8+

### MongoDB

MongoDB must run as a replica set (one node is enough); the backend refuses to start against a standalone. For a local installation, set `replication.replSetName: rs0` in `mongod.conf` (or pass `--replSet rs0`), restart, and run `rs.initiate()` once in `mongosh`. Existing data is preserved. You can also use `docker compose up -d mongodb`, or run a container by hand:

```bash
docker run --name storysphere-mongo -p 127.0.0.1:27017:27017 -v storysphere_mongo_data:/data/db -d mongo:8 --replSet rs0 --bind_ip_all
# First run only:
docker exec storysphere-mongo mongosh --quiet --eval "rs.initiate({_id:'rs0',members:[{_id:0,host:'localhost:27017'}]})"
```

Default URI: `mongodb://localhost:27017/storysphere`.

### Backend

```bash
cd backend
mvn spring-boot:run
```

The project does not include a Maven Wrapper, so Maven must be installed. Override the connection with `SPRING_DATA_MONGODB_URI` if necessary.

### Frontend

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to `http://localhost:8080`.

## Environment variables

- `SPRING_DATA_MONGODB_URI`: MongoDB URI (default local URI is in `backend/src/main/resources/application.yml`).
- `STORYSPHERE_JWT_SECRET`: JWT secret; use a private value of at least 32 characters for deployment.
- `STORYSPHERE_JWT_EXPIRATION_MS`: token lifetime in milliseconds.
- `STORYSPHERE_CORS_ORIGINS`: comma-separated allowed browser origins.

Compose reads its settings from the root `.env` file. Create it from `.env.example` and replace the development JWT secret before deployment. Do not commit `.env`.

## Tests

Backend integration tests need the replica set above and use the `storysphere_it` database, which they wipe.

```bash
docker compose up -d mongodb
cd backend
mvn test
```

## Existing data

On startup the backend prepares older databases before creating unique indexes. Run `database/scripts/check-duplicates.js` first to see what it will find, and back up with `mongodump` if the data matters.

```bash
docker compose exec -T mongodb mongosh --quiet storysphere < database/scripts/check-duplicates.js
```

- Duplicate ratings and reviews: the most recently updated one is kept. Likes and comments move to the kept review.
- Duplicate likes, follows and library entries, and likes, comments or items whose parent is gone: removed.
- Every removed document is copied to the `migration_archive` collection first.
- Duplicate usernames or emails are never merged. Startup stops and lists the user ids; rename or remove all but one, then restart.

## What is transactional

Deleting a review (with its likes and comments), deleting a library (with its items), adding a like or comment, and adding a library item run in transactions. Ratings, follows, registration and other single-document writes are atomic without one. These are not atomic as a group:

- A profile update writes bio/avatar and favourite genres separately.
- A review stores the rating that existed when it was created or last edited.
- Sequence ids are allocated outside transactions, so ids can have gaps.
- Startup migration and seeding are not transactional; both are safe to run again.
