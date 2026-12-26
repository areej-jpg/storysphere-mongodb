# StorySphere backend audit

## Read this first: what is and is not verified

**The Spring Boot backend has not been compiled and none of its tests have been run.** Maven Central was blocked in the environment used for this work. Run `mvn test` (below) before relying on these changes.

| Check | Result |
|---|---|
| Backend compilation (`mvn package`) | **NOT RUN** |
| Backend tests (22 new, plus the existing ones) | **NOT RUN** |
| Java syntax check, all 201 source and test files | Passed (parsing only, no type check) |
| Compile of `application` and `domain` layers (`@Service` stubbed) | Passed |
| Frontend `npm run build` (includes `tsc -b`) | Passed (frontend files are unchanged) |
| Frontend `npm test` | Passed, 3/3 |
| `docker compose config` | Passed |
| `docker compose up` (containers, images) | **NOT RUN**: no Docker daemon |
| Frontend talking to the updated backend | **NOT RUN** |
| Replica-set healthcheck script from Compose, on a local MongoDB 8.3 | Passed |
| 13 database behaviour checks on MongoDB 8.3 | Passed (see below) |

The database checks were a Python script repeating the operations the Java code issues. They show the MongoDB design works; they do **not** test the Java code. They covered: the original `$exists` miscount (reproduced) and the fixed counts; duplicates from check-then-insert (reproduced); creation of the unique indexes; concurrent rating, review, follow, like and registration writes; 100 rounds of delete racing likes and comments (0 orphans); and the orphan lookup.

## The issues and fixes

**1. Profile statistics.** `$exists: true` matched explicit nulls, so one rating counted as both book and movie. Books now require `bookId != null`; movies require `movieId != null` and `bookId == null`.

**2. Races and duplicates.** Unique indexes on ratings, reviews, library items (per book and per movie), likes, follows, usernames and emails (the last two ignore case). Ratings, follows, likes and library items are atomic upserts. Duplicate reviews and registrations return 409 with the same messages as before.

**3. Orphaned likes and comments.** Review deletion runs in one transaction. Adding a like or comment also writes to the parent review inside a transaction, so it conflicts with a concurrent delete instead of slipping in after it. Library deletion and item insertion work the same way.

**4. Seeding.** Each collection is seeded independently with insert-if-absent writes. Existing documents are never overwritten.

**5. Transactions.** The `@Transactional` annotations did nothing (no transaction manager). They are removed, a `MongoTransactionManager` is configured, and only multi-document operations use it, with retry on transient conflicts. MongoDB now runs as a single-node replica set.

## Other problems found and fixed

| Problem | Effect before |
|---|---|
| Book and movie detail pages called `findById(null)` for a review with no rating | Those pages would fail with HTTP 500, including for seeded reviews (found by reading the code; regression test added) |
| Seed data gave `demo_maya` two reviews of one movie | Violates one-review-per-work; the second review now belongs to `demo_noura` |
| Updating a review, comment or library used `save` | A concurrent delete could be undone |
| Updating a review returned `likedByMe: false` | Inconsistent response |
| Unknown favourite genre ids were stored | Invalid references; now rejected with 404 |
| Watch-party message could be accepted after the sender left or the party was cancelled | Lost or unauthorised message |
| MongoDB port published on all interfaces without authentication | Now bound to `127.0.0.1` |

## Behaviour changes to know about

- **MongoDB must be a replica set.** A standalone server is rejected at startup. See `docs/setup.md`.
- **Startup cleans older data** before indexing: duplicates and orphans are copied to `migration_archive`, then removed. Duplicate accounts stop startup for manual resolution. Back up first, and run `database/scripts/check-duplicates.js` to preview duplicates (it does not list orphans).
- New optional setting `STORYSPHERE_SEED_DEMO_DATA` (default `true`, as before).

## Regression tests

In `backend/src/test/java/com/storysphere/integration/`. All **not run**.

| Your requirement | Test |
|---|---|
| 1-3 rating counts and nulls | `ProfileStatsIntegrationTest` |
| 4-9 duplicate ratings, reviews, likes, follows, library entries, registrations (concurrent) | `ConcurrencyIntegrationTest`, `ApiIntegrationTest` |
| 10 cascade delete, plus races | `DeletionIntegrationTest` |
| 11-13 seeding | `SeedingIntegrationTest` |
| 14 transaction rollback | `DeletionIntegrationTest.failedTransactionRollsBackEveryWrite` |
| Data migration | `SchemaMigrationIntegrationTest` |

## Run it

**Docker Compose** (from the project root):

```bash
cp .env.example .env        # PowerShell: Copy-Item .env.example .env
# set STORYSPHERE_JWT_SECRET in .env
docker compose up --build
```

Open http://localhost.

**Tests and local development:**

```bash
docker compose up -d mongodb
cd backend
mvn test                    # wipes only the storysphere_it database
mvn spring-boot:run
# in another terminal
cd frontend && npm ci && npm run dev
```

## Modified files

Paths under `backend/src/main/java/com/storysphere/` unless shown otherwise.

| File | Why |
|---|---|
| `infrastructure/config/MongoTransactionConfig.java` (new) | Transaction manager |
| `infrastructure/persistence/mongo/MongoTransactionRunner.java` (new) | Transactions with conflict retry |
| `infrastructure/persistence/mongo/MongoSchemaInitializer.java` (new) | Replica-set check, data cleanup, indexes, id sequences |
| `infrastructure/persistence/mongo/MongoDataSeeder.java` | Independent, idempotent seeding |
| `infrastructure/persistence/adapter/ProfileRepositoryAdapter.java` | Counts, atomic follow and profile updates, genre check |
| `.../adapter/RatingRepositoryAdapter.java`, `domain/repository/RatingRepository.java`, `domain/model/RatingUpsert.java` (new) | Atomic rating upsert that reports whether it created |
| `.../adapter/ReviewRepositoryAdapter.java` | Unique create, transactional delete, like and comment; non-resurrecting updates |
| `.../adapter/LibraryRepositoryAdapter.java` | Transactional delete and add; non-resurrecting update |
| `.../adapter/UserRepositoryAdapter.java` | Duplicate registration becomes 409 |
| `.../adapter/WatchPartyRepositoryAdapter.java` | Attendee check inside the message write |
| `.../adapter/CatalogDetailRepositoryAdapter.java` | Null rating id crash |
| `domain/repository/ProfileRepository.java` | `genresExist` |
| `application/service/*Service.java` | Removed ineffective `@Transactional`; Rating, Review and Profile use the new operations |
| `presentation/advice/GlobalExceptionHandler.java` | Duplicate key maps to 409 |
| `backend/src/main/resources/application.yml` | Demo-data switch |
| `backend/src/test/java/com/storysphere/integration/` (new) | Tests |
| `docker-compose.yml`, `.env.example` | Replica set, local-only Mongo port, new variables |
| `README.md`, `DEPLOY.md`, `docs/setup.md` | Setup, tests, migration, limits |
| `database/scripts/check-duplicates.js` (new) | Read-only preview |

## Remaining limitations

- **Demo accounts use the password `password`**, and Compose seeds them by default even with the `prod` profile. Set `STORYSPHERE_SEED_DEMO_DATA=false` for any shared deployment. This stops new seeding; it does not delete accounts already created.
- MongoDB has no authentication. Enabling it on a replica set also needs a key file.
- A profile update writes bio/avatar and genres separately.
- A rating added after a review shows on that review only once the review is edited (unchanged behaviour).
- Login has no rate limiting.
- Many simultaneous likes or comments on one review are serialised through retries, which would limit throughput on a very popular review.
- The integration tests need a running replica set, so plain `mvn test` fails without one.
