# Backend

Spring Boot API for StorySphere, organized by Clean Architecture layers under `com.storysphere`.

```
com.storysphere
├── domain/                         # Enterprise rules (no framework deps)
│   ├── model/                      # Entities (User, …)
│   ├── repository/                 # Repository ports (interfaces)
│   └── exception/                  # Domain exceptions
├── application/                    # Use cases
│   ├── service/                    # Services (AuthenticationService, …)
│   ├── dto/                        # Application DTOs / commands
│   └── port/{in,out}/              # Inbound & outbound ports
├── infrastructure/                 # Frameworks & drivers
│   ├── config/                     # Security, web/CORS, persistence
│   ├── security/                   # JWT filter, BCrypt, token provider
│   └── persistence/
│       ├── mongo/                  # MongoDB ID generator and development seed data
│       └── adapter/                # MongoTemplate adapters implementing domain ports
└── presentation/                   # Inbound web adapters
    ├── controller/                 # Controllers (Auth, Health, …)
    ├── dto/                        # Request/response DTOs
    └── advice/                     # Exception handling (@RestControllerAdvice)
```

## Authentication

| Endpoint | Access |
|----------|--------|
| `POST /api/auth/register` | Public — creates user (BCrypt hash) and returns JWT |
| `POST /api/auth/login` | Public — verifies credentials and returns JWT |
| `GET /api/health` | Public |
| `GET /api/genres` | Public — genre options |
| `GET /api/recommendations/discover` | Public — community discovery picks |
| `GET /api/books/{id}`, `/api/movies/{id}` | Public — catalog details |
| `GET /api/reviews` | Public — work reviews |
| `GET /api/watch-parties` | Public — lists upcoming parties |
| `GET /api/users/{userId}/profile` | Public — profile and public libraries |
| `GET /api/users/me/profile` | Authenticated — own profile and private libraries |
| `GET /api/libraries` | Authenticated — list owned libraries |
| `POST /api/libraries` | Authenticated — create a library |
| `PUT /api/libraries/{id}` | Library owner — update |
| `DELETE /api/libraries/{id}` | Library owner — delete |
| `POST /api/libraries/{id}/items` | Library owner — add a book or movie |
| `DELETE /api/libraries/{id}/items/{kind}/{workId}` | Library owner — remove a title |
| `GET /api/users/{userId}/taste-match` | Authenticated — compare highly rated titles |
| `POST /api/watch-parties` | Authenticated — hosts a party |
| `POST /api/watch-parties/{id}/attendees` | Authenticated — joins a party |
| `POST /api/watch-parties/{id}/messages` | Authenticated attendee — posts to the discussion |
All other protected routes require `Authorization: Bearer <token>`.

Watch parties provide scheduling, RSVPs, and an attendee-only discussion. They do not synchronize
video playback; participants use their own streaming service.

Authenticated library routes support listing, creating, editing, and deleting a user's libraries,
as well as adding or removing a book or movie. Taste Match compares two users' 4–5 star ratings
and reports their shared titles and genres.

JWT settings: `storysphere.security.jwt` in `application.yml` (override with `STORYSPHERE_JWT_SECRET`).

## Requested concerns → package

| Concern            | Package(s)                                                            |
|--------------------|----------------------------------------------------------------------|
| Controllers        | `presentation.controller`                                            |
| Services           | `application.service`                                                 |
| Repositories       | `domain.repository` (ports), `infrastructure.persistence.adapter` (MongoDB) |
| Entities           | `domain.model` (domain records)                                        |
| DTOs               | `application.dto`, `presentation.dto`                                 |
| Configurations     | `infrastructure.config`                                              |
| Exception handling | `domain.exception`, `presentation.advice`                            |
| Security           | `infrastructure.security`                                            |

The dependency rule points inward: `presentation` → `application` → `domain`; `infrastructure` implements the ports the inner layers declare.

Run with:

```bash
mvn spring-boot:run
```
