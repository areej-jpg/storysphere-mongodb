# API Conventions

Conventions for the StorySphere REST API.

## Base path

All endpoints are prefixed with `/api`.

## Versioning

Use URL path versioning when a breaking change is required, e.g. `/api/v1/...`.

## Request / response

- JSON request and response bodies (`Content-Type: application/json`)
- Use clear resource nouns (`/api/stories`, `/api/users`)
- Prefer plural resource names

## HTTP methods

| Method | Usage                          |
|--------|--------------------------------|
| GET    | Read resources                 |
| POST   | Create resources / actions     |
| PUT    | Full update                    |
| PATCH  | Partial update                 |
| DELETE | Remove resources               |

## Status codes

| Code | Meaning                        |
|------|--------------------------------|
| 200  | Success                        |
| 201  | Created                        |
| 204  | No content                     |
| 400  | Validation / bad request       |
| 401  | Unauthenticated                |
| 403  | Forbidden                      |
| 404  | Not found                      |
| 409  | Conflict                       |
| 500  | Unexpected server error        |

## Error body

```json
{
  "timestamp": "2026-07-17T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/stories"
}
```

## Authentication

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | Public | Create account; returns JWT |
| POST | `/api/auth/login` | Public | Authenticate; returns JWT |
| GET | `/api/health` | Public | Liveness check |
| GET | `/api/search` | Public | Global catalog search |
| GET | `/api/genres` | Public | Genre options for profile preferences |
| GET | `/api/recommendations/discover` | Public | Community discovery picks |
| GET | `/api/books/{id}` | Public | Book details |
| GET | `/api/movies/{id}` | Public | Movie details |
| GET | `/api/reviews` | Public | Reviews for a book or movie |
| GET | `/api/users/{userId}/profile` | Public | Public profile and public libraries |
| GET | `/api/watch-parties` | Public | List upcoming movie watch parties |
| GET | `/api/libraries` | Authenticated | List the current user's libraries |
| POST | `/api/libraries` | Authenticated | Create a library |
| PUT | `/api/libraries/{id}` | Owner | Update a library |
| DELETE | `/api/libraries/{id}` | Owner | Delete a library and its items |
| POST | `/api/libraries/{id}/items` | Owner | Add one book or movie |
| DELETE | `/api/libraries/{id}/items/{kind}/{workId}` | Owner | Remove one book or movie |
| GET | `/api/users/{userId}/taste-match` | Authenticated | Compare highly rated titles with another reader |
| POST | `/api/watch-parties` | Authenticated | Host a movie watch party |
| POST | `/api/watch-parties/{id}/attendees` | Authenticated | RSVP to a party |
| DELETE | `/api/watch-parties/{id}/attendees/me` | Authenticated | Withdraw an RSVP |
| POST | `/api/watch-parties/{id}/messages` | Attendee | Post to the party discussion |
| DELETE | `/api/watch-parties/{id}` | Host | Cancel a hosted party |

Other protected `/api/**` routes require `Authorization: Bearer <token>`.

Library item requests must specify exactly one `bookId` or `movieId`. Taste Match compares the
Jaccard overlap of each user's 4–5 star titles and also returns shared works and genres.

Watch parties schedule an event and provide RSVPs plus an attendee discussion. They do not
provide synchronized video playback; participants use their own streaming service.

### Global search

```http
GET /api/search?q=dune&size=5&booksPage=0&moviesPage=0&authorsPage=0&directorsPage=0
```

| Param | Default | Description |
|-------|---------|-------------|
| `q` | `""` | Search text |
| `size` | `5` | Page size per category (max 50) |
| `booksPage` | `0` | Books page index |
| `moviesPage` | `0` | Movies page index |
| `authorsPage` | `0` | Authors page index |
| `directorsPage` | `0` | Directors page index |

Response categories: `books`, `movies`, `authors`, `directors` — each with `items`, `page`, `size`, `totalElements`, `totalPages`.

## Book & movie details

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/books/{id}` | Public | Book detail (genres, authors, ratings, reviews, adaptations, recommendations) |
| GET | `/api/movies/{id}` | Public | Movie detail (genres, directors, ratings, reviews, adaptations, recommendations) |

Frontend routes: `/dashboard/books/:id`, `/dashboard/movies/:id`.

### Register body

```json
{
  "username": "reader1",
  "email": "reader@example.com",
  "password": "secret123",
  "displayName": "Reader One"
}
```

### Login body

```json
{
  "email": "reader@example.com",
  "password": "secret123"
}
```

### Auth response

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresInMs": 86400000,
  "user": {
    "id": 1,
    "username": "reader1",
    "email": "reader@example.com",
    "displayName": "Reader One"
  }
}
```

Passwords are stored as BCrypt hashes. JWT secret and lifetime are configured under `storysphere.security.jwt` (override with `STORYSPHERE_JWT_SECRET`).

## Controllers

REST controllers live in the backend `presentation` layer and delegate to application use cases. They must not contain business logic or talk to the database directly.
